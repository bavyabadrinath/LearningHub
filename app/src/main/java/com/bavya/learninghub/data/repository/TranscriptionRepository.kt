package com.bavya.learninghub.data.repository

import com.bavya.learninghub.models.ConnectionStatus
import com.bavya.learninghub.models.AsrResultResponse
import kotlinx.coroutines.flow.Flow

interface TranscriptionRepository {
    fun getTranscriptionUpdates(): Flow<AsrResultResponse>
    fun getConnectionStatus(): Flow<ConnectionStatus>
    suspend fun startTranscriptionSession()
    suspend fun stopTranscriptionSession()
}