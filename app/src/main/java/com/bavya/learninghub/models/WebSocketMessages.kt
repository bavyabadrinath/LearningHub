package com.bavya.learninghub.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// --- Client to Server Messages ---
@Serializable
sealed class ClientMessage

@Serializable
@SerialName("asrStart") // Value for the 'type' discriminator field
data class AsrStartRequest(
    val lessonId: String = "lessonId",
    val learningLocale: String = "en-US",
    val metadata: AsrStartMetadata
) : ClientMessage()

@Serializable
data class AsrStartMetadata(
    val recording: RecordingMetadata,
    @SerialName("deviceAudio")
    val deviceAudio: DeviceAudioMetadata
)

@Serializable
data class RecordingMetadata(
    val lessonId: String = "lessonId",
    val lineId: String = "lineId"
)

@Serializable
data class DeviceAudioMetadata(
    val inputSampleRate: Int = 16000
)

@Serializable
@SerialName("asrStream")
data class AsrStreamRequest(
    val chunk: String,
    val isFinal: Boolean = false
): ClientMessage()

// --- Server to Client Messages ---
@Serializable
sealed class ServerMessage  {
    @SerialName("type") abstract val type: String
}

@Serializable
@SerialName("asrMetadata")
data class AsrMetadataResponse(
    override val type: String,
    val id: String,
    val recordingId: String
) : ServerMessage()

@Serializable
@SerialName("asrResult")
data class AsrResultResponse(
    override val type: String,
    val id: String,
    val text: String,
    val isFinal: Boolean = false
) : ServerMessage()

@Serializable
@SerialName("asrError")
data class AsrErrorResponse(
    override val type: String,
    val message: String? = null
) : ServerMessage()

@Serializable
@SerialName("asrClosed")
data class AsrClosedResponse(
    override val type: String,
    val message: String? = null
) : ServerMessage()

// For parsing the mock audio JSON
@Serializable
data class MockAudioChunk(
    val type: String,
    val chunk: String,
    val isFinal: Boolean = false
)
