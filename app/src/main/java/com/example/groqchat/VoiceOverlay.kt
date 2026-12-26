package com.example.groqchat

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Full-screen Hands-Free Voice Mode overlay (Whisper + Orpheus) in LPU Precision styling.
 */
@Composable
fun VoiceOverlay(vm: ChatViewModel) {
    val cs = MaterialTheme.colorScheme
    var elapsedSec by remember { mutableStateOf(0) }

    LaunchedEffect(vm.voiceMode) {
        elapsedSec = 0
        while (vm.voiceMode) {
            delay(1000)
            elapsedSec++
        }
    }

    val timerText = remember(elapsedSec) {
        val m = elapsedSec / 60
        val s = elapsedSec % 60
        String.format(java.util.Locale.US, "%02d:%02d", m, s)
    }

    val outerPulse by animateDpAsState(
        targetValue = (132 + (vm.voiceLevel * 52f)).dp,
        animationSpec = tween(durationMillis = 100),
        label = "voiceOuterPulse",
    )
    val midPulse by animateDpAsState(
        targetValue = (98 + (vm.voiceLevel * 28f)).dp,
        animationSpec = tween(durationMillis = 100),
        label = "voiceMidPulse",
    )

    val lastUserOrAssistant = vm.messages.lastOrNull {
        (it.role == Role.USER || it.role == Role.ASSISTANT) && it.text.isNotBlank()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = cs.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar: Whisper + Orpheus eyebrow + elapsed timer + close
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    LpuEyebrow("WHISPER + ORPHEUS", color = cs.primary)
                    Text(
                        vm.activeModel.substringAfterLast('/'),
                        style = LpuTextStyles.monoSm,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LpuBadge(text = timerText, accent = true)
                    Surface(
                        onClick = { vm.stopVoiceMode() },
                        shape = LpuPillShape,
                        color = cs.surfaceContainerLow,
                        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.55f)),
                    ) {
                        Icon(
                            Icons.Default.Close,
                            "Close voice mode",
                            modifier = Modifier.padding(8.dp).size(18.dp),
                            tint = cs.onSurface,
                        )
                    }
                }
            }

            // Center LPU orange amplitude visualizer
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Box(Modifier.size(196.dp), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier
                            .size(outerPulse)
                            .clip(CircleShape)
                            .background(cs.primary.copy(alpha = 0.10f))
                    )
                    Box(
                        Modifier
                            .size(midPulse)
                            .clip(CircleShape)
                            .background(cs.primary.copy(alpha = 0.20f))
                    )
                    Box(
                        Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(cs.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (vm.voiceState.contains("Speak", ignoreCase = true)) Icons.Default.GraphicEq else Icons.Default.Mic,
                            null,
                            tint = cs.onPrimary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        vm.voiceState.ifBlank { "Listening · Hands-free" },
                        style = MaterialTheme.typography.headlineMedium,
                        color = cs.onBackground,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        "Speak naturally — pause to send and hear the reply aloud.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Live transcript card + bottom pill controls
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                LpuCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = cs.surfaceContainerLow,
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LpuEyebrow(
                            if (lastUserOrAssistant?.role == Role.ASSISTANT) "LATEST REPLY" else "LIVE TRANSCRIPT"
                        )
                        LpuBadge(text = "${vm.settings.ttsVoice} · 1.0x")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = lastUserOrAssistant?.text?.take(220)
                            ?: "Listening for your prompt…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (lastUserOrAssistant != null) cs.onSurface else cs.onSurfaceVariant,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LpuPillButton(
                        text = "End voice mode",
                        icon = Icons.Default.Stop,
                        containerColor = cs.error,
                        contentColor = cs.onError,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { vm.stopVoiceMode() },
                    )
                }
            }
        }
    }
}
