package com.bavya.learninghub.data.network

import com.bavya.learninghub.di.ApplicationScope
import com.bavya.learninghub.models.ClientMessage
import com.bavya.learninghub.models.WebSocketEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

interface WebSocketClient {
    val events: Flow<WebSocketEvent>
    fun connect(url: String, headers: Map<String, String>)
    fun sendMessage(message: ClientMessage)
    fun sendString(text: String)
    fun disconnect(code: Int = 1000, reason: String = "Client disconnected")
    fun isConnected(): Boolean
}

@Singleton
class AppWebSocketClient @Inject constructor(
    private val okHttpClient: OkHttpClient,
    @ApplicationScope private val applicationScope: CoroutineScope,
    private val json: Json
) : WebSocketClient {

    private var webSocket: WebSocket? = null
    private val _events = MutableSharedFlow<WebSocketEvent>(replay = 0, extraBufferCapacity = 64)
    override val events: Flow<WebSocketEvent> = _events.asSharedFlow()

    private val webSocketListener = object : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            Timber.d("WebSocket Opened: ${response.message}")
            this@AppWebSocketClient.webSocket = webSocket
            applicationScope.launch {
                _events.tryEmit(WebSocketEvent.OnOpen(webSocket, response))
            }
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            Timber.d("WebSocket OnMessageString: $text")
            applicationScope.launch {
                _events.tryEmit(WebSocketEvent.OnMessageString(text))
            }
        }

        override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
            Timber.d("WebSocket OnMessageByteString: ${bytes.hex()}")
            applicationScope.launch {
                _events.tryEmit(WebSocketEvent.OnMessageByteString(bytes))
            }
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            Timber.d("WebSocket OnClosing: $code, $reason")
            applicationScope.launch {
                _events.tryEmit(WebSocketEvent.OnClosing(code, reason))
            }
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            Timber.d("WebSocket OnClosed: $code, $reason")
            this@AppWebSocketClient.webSocket = null
            applicationScope.launch {
                _events.tryEmit(WebSocketEvent.OnClosed(code, reason))
            }
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            this@AppWebSocketClient.webSocket = null
            val errorMessage = response?.message ?: t.localizedMessage ?: "Unknown error"
            applicationScope.launch {
                    _events.tryEmit(WebSocketEvent.OnFailure(t, response))
                }
            Timber.e(t, "WebSocket OnFailure: $errorMessage")
        }
    }

    override fun connect(url: String, headers: Map<String, String>) {
        if (webSocket != null &&
            webSocket?.close(1000, "New connection requested") == true
            || webSocket?.close(1000, "New connection requested") == false) {
            Timber.w("WebSocket already connected or connecting.")
            return
        }
        Timber.d("Attempting to connect to: $url")
        val requestBuilder = Request.Builder().url(url)
        headers.forEach { (key, value) ->
            requestBuilder.addHeader(key, value)
        }
        this.webSocket = okHttpClient.newWebSocket(requestBuilder.build(), webSocketListener)
    }

    override fun sendMessage(message: ClientMessage) {
        //Timber.i("Message from repo: $message")
        val jsonString = json.encodeToString(message)
        sendString(jsonString)
    }

    override fun sendString(text: String) {
        //Timber.d("WebSocket Sending: $text")
        webSocket?.send(text) ?: Timber.e("WebSocket not connected, cannot send message.")
    }

    override fun disconnect(code: Int, reason: String) {
        Timber.d("WebSocket disconnecting...")
        val didClose = webSocket?.close(code, reason)
        if (didClose == false) {
            Timber.w("WebSocket.close() returned false, socket might already be closing or closed")
        }
    }

    override fun isConnected(): Boolean {
        return webSocket != null
    }
}