package com.bavya.learninghub.data.repository

import android.content.Context
import com.bavya.learninghub.di.IoDispatcher
import com.bavya.learninghub.models.AsrResultResponse
import com.bavya.learninghub.models.ConnectionStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

// Mock response data classes
@kotlinx.serialization.Serializable
data class MockTranscriptionResponses(
    val responses: Map<String, MockLessonResponse>
)

@kotlinx.serialization.Serializable
data class MockLessonResponse(
    val transcriptionResults: List<MockAsrResult>
)

@kotlinx.serialization.Serializable
data class MockAsrResult(
    val id: String,
    val type: String,
    val text: String,
    val isFinal: Boolean,
    val delayMs: Int
)

@Singleton
class MockTranscriptionRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : TranscriptionRepository {

    private val repositoryScope = CoroutineScope(ioDispatcher + SupervisorJob())
    
    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    override fun getConnectionStatus(): Flow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _transcriptionUpdates = MutableSharedFlow<AsrResultResponse>(
        extraBufferCapacity = 5,
    )
    override fun getTranscriptionUpdates(): Flow<AsrResultResponse> = _transcriptionUpdates.asSharedFlow()

    private var currentSessionJob: kotlinx.coroutines.Job? = null

    override suspend fun startTranscriptionSession() {
        if (_connectionStatus.value != ConnectionStatus.DISCONNECTED
            && _connectionStatus.value != ConnectionStatus.SESSION_ENDED
            && _connectionStatus.value != ConnectionStatus.ERROR
        ) {
            Timber.w("Mock session already active. Current status: ${_connectionStatus.value}")
            return
        }

        // Cancel any existing session
        currentSessionJob?.cancel()

        currentSessionJob = repositoryScope.launch {
            try {
                Timber.d("Starting mock transcription session")
                
                // Step 1: Simulate WebSocket connection
                _connectionStatus.value = ConnectionStatus.CONNECTING
                delay(300) // Connection delay
                
                // Step 2: Simulate connection established, waiting for asrStart
                _connectionStatus.value = ConnectionStatus.CONNECTED_WAITING_READY
                Timber.i("Mock WebSocket connected. Sending asrStart...")
                delay(200) // Processing asrStart
                
                // Step 3: Simulate receiving asrMetadata response
                _connectionStatus.value = ConnectionStatus.READY_TO_STREAM
                Timber.i("Mock asrMetadata received. Ready to stream audio.")
                delay(300) // Brief delay before streaming
                
                // Step 4: Simulate streaming audio chunks
                _connectionStatus.value = ConnectionStatus.STREAMING_AUDIO
                Timber.i("Mock audio streaming started...")
                delay(800) // Simulate audio streaming time
                
                // Step 5: Start receiving progressive transcription
                _connectionStatus.value = ConnectionStatus.RECEIVING_TRANSCRIPTION
                startProgressiveTranscription()
                
            } catch (e: Exception) {
                Timber.e(e, "Error in mock transcription session")
                _connectionStatus.value = ConnectionStatus.ERROR
                _transcriptionUpdates.tryEmit(
                    AsrResultResponse(
                        type = "asrResult",
                        id = "error-${System.currentTimeMillis()}",
                        text = "Error: Mock transcription failed",
                        isFinal = true
                    )
                )
            }
        }
    }

    private suspend fun startProgressiveTranscription() {
        try {
            // Load mock response - you can randomize this or make it lesson-specific
            val lessonId = getRandomLessonId()
            val mockResponse = loadMockResponse(lessonId)
            
            Timber.i("Starting progressive transcription for lesson: $lessonId")
            
            var cumulativeDelay = 0
            
            mockResponse.transcriptionResults.forEach { mockResult ->
                // Add delay between each message
                delay(mockResult.delayMs.toLong())
                cumulativeDelay += mockResult.delayMs
                
                val asrResult = AsrResultResponse(
                    type = mockResult.type,
                    id = "${mockResult.id}-${System.currentTimeMillis()}",
                    text = mockResult.text,
                    isFinal = mockResult.isFinal
                )
                
                Timber.i("Mock WebSocket Message [+${cumulativeDelay}ms]: '${asrResult.text}' (isFinal: ${asrResult.isFinal})")
                _transcriptionUpdates.tryEmit(asrResult)
                
                if (mockResult.isFinal) {
                    Timber.i("Mock final transcription received. Session completed.")
                    delay(500) // Brief delay before ending session
                    _connectionStatus.value = ConnectionStatus.SESSION_ENDED
                    return
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error in progressive transcription")
            _connectionStatus.value = ConnectionStatus.ERROR
        }
    }

    private fun getRandomLessonId(): String {
        // Rotate through different lessons for variety
        val lessons = listOf("day_0", "day_1", "day_2", "day_3")
        return lessons.random()
    }

    private fun loadMockResponse(lessonId: String): MockLessonResponse {
        return try {
            val jsonString = context.assets.open("mock-transcription-response.json")
                .bufferedReader().use { it.readText() }
            val allResponses = json.decodeFromString(MockTranscriptionResponses.serializer(), jsonString)
            
            // Try to get specific lesson response, fallback to default
            val response = allResponses.responses[lessonId] ?: allResponses.responses["default"] 
            ?: createFallbackResponse()
            
            Timber.d("Loaded mock response for '$lessonId': ${response.transcriptionResults.size} messages")
            response
            
        } catch (e: Exception) {
            Timber.e(e, "Error loading mock response from JSON, using fallback")
            createFallbackResponse()
        }
    }

    private fun createFallbackResponse(): MockLessonResponse {
        return MockLessonResponse(
            transcriptionResults = listOf(
                MockAsrResult(
                    id = "fallback-1",
                    type = "asrResult", 
                    text = "Hola",
                    isFinal = false,
                    delayMs = 500
                ),
                MockAsrResult(
                    id = "fallback-2",
                    type = "asrResult", 
                    text = "Hola, ¿cómo",
                    isFinal = false,
                    delayMs = 600
                ),
                MockAsrResult(
                    id = "fallback-3",
                    type = "asrResult", 
                    text = "Hola, ¿cómo está?",
                    isFinal = true,
                    delayMs = 500
                )
            )
        )
    }

    override suspend fun stopTranscriptionSession() {
        Timber.i("Stopping mock transcription session")
        currentSessionJob?.cancel()
        _connectionStatus.value = ConnectionStatus.SESSION_ENDED
    }

    fun onCleared() {
        Timber.i("MockTranscriptionRepository onCleared")
        currentSessionJob?.cancel()
        repositoryScope.cancel()
    }
}