package com.bavya.learninghub.models

enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED_WAITING_READY, // Sent asrStart, waiting for asrMetadata
    READY_TO_STREAM,         // Received asrMetadata, ready to send audio
    STREAMING_AUDIO,
    RECEIVING_TRANSCRIPTION,
    SESSION_ENDED,           // Final transcription received
    ERROR
}

data class TranscriptionUiState(
    val currentDisplayChunk: String = "",
    val accumulatedPreviousText: String = "",
    val connectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val isButtonEnabled: Boolean = true,
    val isStreamingActive: Boolean = false,
    val errorMessage: String? = null,
    val unitId: String = "",
    val dayId: String = "",
)