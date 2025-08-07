package com.bavya.learninghub.ui.transcription

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bavya.learninghub.data.repository.TranscriptionRepository
import com.bavya.learninghub.di.MainDispatcher
import com.bavya.learninghub.models.ConnectionStatus
import com.bavya.learninghub.models.TranscriptionUiState
import com.bavya.learninghub.utils.getSplitTranscribedString
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class TranscriptionViewModel @Inject constructor(
    private val repository: TranscriptionRepository,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    /*//Not used in the screen now, but might be useful in the future.
    private val unitId: String = savedStateHandle.get<String>("unitId")!!
    private val dayId: String = savedStateHandle.get<String>("dayId")!!*/

    private val _uiState = MutableStateFlow(TranscriptionUiState())
    val uiState: StateFlow<TranscriptionUiState> = _uiState.asStateFlow()

    private var fullPreviousTranscriptForDiffing: String = ""

    init {
        Timber.d("VM_LIFECYCLE: ViewModel init - STARTING collection of transcription updates.")
        collectRepositoryStatus()
        collectTranscriptionResults()
        //startServer()
    }

    private fun collectRepositoryStatus() {
        viewModelScope.launch {
            repository.getConnectionStatus()
                .distinctUntilChanged()
                .collect { status ->
                    Timber.d("VM: Connection Status: $status")
                    _uiState.update { currentState ->
                        currentState.copy(
                            connectionStatus = status,
                            isButtonEnabled = status == ConnectionStatus.DISCONNECTED ||
                                    status == ConnectionStatus.SESSION_ENDED ||
                                    status == ConnectionStatus.ERROR,
                            isStreamingActive = status != ConnectionStatus.DISCONNECTED &&
                                    status != ConnectionStatus.SESSION_ENDED &&
                                    status != ConnectionStatus.ERROR,
                            errorMessage = if (status == ConnectionStatus.ERROR) "An error occurred" else null
                        )
                    }
                }
        }
    }

    private fun collectTranscriptionResults() {
        viewModelScope.launch {
            repository.getTranscriptionUpdates()
                .collect { asrResult ->
                    Timber.d("VM: ASR Result: '${asrResult.text}', isFinal: ${asrResult.isFinal}")
                    _uiState.update { currentState ->
                        val splitTranscript = getSplitTranscribedString(asrResult.text, fullPreviousTranscriptForDiffing)
                        val updatedState = currentState.copy(
                            currentDisplayChunk = splitTranscript.first,
                            accumulatedPreviousText = splitTranscript.second
                        )
                        fullPreviousTranscriptForDiffing = asrResult.text.trim()
                        updatedState
                    }
                    if (asrResult.text.startsWith("Error:")) { // Handle error messages from repo
                        _uiState.update { it.copy(errorMessage = asrResult.text) }
                    }
                }
        }
    }

    fun onStartStopClick() {
        val currentStatus = _uiState.value.connectionStatus
        viewModelScope.launch {
            if (currentStatus == ConnectionStatus.DISCONNECTED ||
                currentStatus == ConnectionStatus.SESSION_ENDED ||
                currentStatus == ConnectionStatus.ERROR
            ) {
                _uiState.update {
                    it.copy(
                        currentDisplayChunk = "",
                        accumulatedPreviousText = "",
                        errorMessage = null
                    )
                }
                fullPreviousTranscriptForDiffing = ""
                // Clear text on new start
                repository.startTranscriptionSession()
            } else {
                repository.stopTranscriptionSession()
            }
        }
    }

    /*override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            repository.closeConnection()
        }
    }*/
}