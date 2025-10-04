package com.hraj9258.microphonetoggle

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun MicrophoneToggleScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var isRecording by remember { mutableStateOf(false) }

    fun startRecording(type: String = "Short Press") {
        if (!isRecording) {
            isRecording = true
            Toast.makeText(context, "$type : Recording started", Toast.LENGTH_SHORT).show()
        }
    }

    fun stopRecording(type: String = "Short Press") {
        if (isRecording) {
            isRecording = false
            Toast.makeText(context, "$type : Recording stopped", Toast.LENGTH_SHORT).show()
        }
    }

    val viewConfig = LocalViewConfiguration.current

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val bgColor: Color =
            if (isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        val contentColor: Color =
            if (isRecording) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary

        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(bgColor)
                .semantics { contentDescription = "Microphone Button" }
                .pointerInput(viewConfig) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val longPress = awaitLongPressOrCancellation(down.id)
                        if (longPress != null) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            startRecording("Long Press")
                            waitForUpOrCancellation()
                            stopRecording("Long Press")
                        } else {
                            if (isRecording) stopRecording() else startRecording()
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Mic,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(Modifier.height(12.dp))
        Text(if (isRecording) "Recording…" else "Idle", style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview
@Composable
private fun MicrophoneToggleScreenPreview() {
    MaterialTheme {
        MicrophoneToggleScreen(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
        )
    }
}