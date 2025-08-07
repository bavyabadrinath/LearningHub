package com.bavya.learninghub.models

import okhttp3.Response
import okhttp3.WebSocket
import okio.ByteString

sealed class WebSocketEvent {
    data class OnOpen(val webSocket: WebSocket, val response: Response) : WebSocketEvent()
    data class OnMessageString(val text: String) : WebSocketEvent()
    data class OnMessageByteString(val bytes: ByteString) : WebSocketEvent()
    data class OnClosing(val code: Int, val reason: String) : WebSocketEvent()
    data class OnClosed(val code: Int, val reason: String) : WebSocketEvent()
    data class OnFailure(val t: Throwable, val response: Response?) : WebSocketEvent()
}