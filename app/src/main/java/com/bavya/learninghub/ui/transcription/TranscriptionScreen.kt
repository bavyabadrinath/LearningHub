package com.bavya.learninghub.ui.transcription

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bavya.learninghub.R
import com.bavya.learninghub.models.ConnectionStatus
import com.bavya.learninghub.models.TranscriptionUiState
import com.bavya.learninghub.ui.theme.LearningHubTheme
import com.bavya.learninghub.ui.theme.appSpecificColors

@Composable
fun TranscriptionScreen( // Entry point used by NavGraph
    viewModel: TranscriptionViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TranscriptionScreenContent(
        uiState = uiState,
        onToggleRecording = { viewModel.onStartStopClick() },
        onNavigateBack = onNavigateBack
    )
}

@Composable
fun TranscriptionScreenContent(
    uiState: TranscriptionUiState,
    onToggleRecording: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(appSpecificColors.recordScreenBackground)
            .padding(16.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
        ) {

            val annotatedString = buildAnnotatedString {
                if (uiState.accumulatedPreviousText.isNotEmpty()) {
                    withStyle(style = SpanStyle(fontSize = MaterialTheme.typography.titleLarge.fontSize)) {
                        append(uiState.accumulatedPreviousText)
                        if (uiState.accumulatedPreviousText.isNotEmpty() && uiState.currentDisplayChunk.isNotEmpty()) {
                            if(!uiState.accumulatedPreviousText.endsWith(" ")) {
                                append(" ")
                            }
                        }
                    }
                }
                if (uiState.currentDisplayChunk.isNotEmpty()) {
                    withStyle(style = SpanStyle(color = appSpecificColors.currentTextColor)) {
                        append(uiState.currentDisplayChunk)
                    }
                }
            }

            // Current Transcription Text / Initial Prompt
            Text(
                text = annotatedString,
                color = appSpecificColors.currentTextColor,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )

        }

        val fabHelperString = if (uiState.isStreamingActive) {
            stringResource(R.string.listening)
        } else {
            stringResource(R.string.press_upload_button_to_start)
        }

        val fabBottomPadding = 32.dp
        val fabHeight = 56.dp
        val spaceAboveFab = 16.dp

        Text(
            text = fabHelperString,
            color = appSpecificColors.currentTextColor,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = fabBottomPadding + fabHeight + spaceAboveFab)
        )

        val infiniteTransition = rememberInfiniteTransition(label = "fabPulse")
        val pulseScale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 700, delayMillis = 100),
                repeatMode = RepeatMode.Reverse
            ),
            label = "fabScaleAnimation"
        )

        val currentFabScale = if (uiState.isStreamingActive) pulseScale else 1f

        FloatingActionButton(
            onClick = {
                onToggleRecording()
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .scale(currentFabScale),
            shape = CircleShape,
            containerColor = if (uiState.isStreamingActive) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                appSpecificColors.idleButtonBackground
            },
            contentColor = if (uiState.isStreamingActive) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                appSpecificColors.idleButtonIconColor
            }
        ) {
            Icon(
                imageVector = if (uiState.isStreamingActive) Icons.Filled.Stop else Icons.Filled.ArrowUpward,
                contentDescription =
                if (uiState.isStreamingActive)
                    "Start transcription"
                else
                    "Stop transcription"
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TranscriptionScreenContentPreview() {
    LearningHubTheme {
        TranscriptionScreenContent(
            uiState = TranscriptionUiState(
                isStreamingActive = false,
                currentDisplayChunk = "This is a test",
                accumulatedPreviousText = "Previous text",
                connectionStatus = ConnectionStatus.RECEIVING_TRANSCRIPTION,
                isButtonEnabled = true,
                errorMessage = null
            ),
            onToggleRecording = {},
            onNavigateBack = {}
        )
    }
}