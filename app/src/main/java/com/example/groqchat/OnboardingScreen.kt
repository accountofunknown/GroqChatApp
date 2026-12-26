package com.example.groqchat

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Full-screen LPU Precision API Key Onboarding.
 * Keeps "API key" visible in copy/labels so instrumented smoke tests remain green.
 */
@Composable
fun OnboardingScreen(
    vm: ChatViewModel,
    onContinue: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var keyDraft by remember { mutableStateOf(vm.apiKey) }
    var showKey by remember { mutableStateOf(false) }
    var selectedModel by remember(vm.settings.chatModel) { mutableStateOf(vm.settings.chatModel) }
    var keyError by remember { mutableStateOf<String?>(null) }

    val quickModels = remember(vm.chatModels) {
        if (vm.chatModels.isNotEmpty()) {
            vm.chatModels.take(3).map { it.id to "${if (it.ctx > 0) "${it.ctx / 1000}k ctx" else "Groq"} · ${it.owner.ifBlank { "LPU" }}" }
        } else {
            listOf(
                "llama-3.3-70b-versatile" to "128k ctx · ~410 tok/s · General",
                "deepseek-r1-distill-llama-70b" to "128k ctx · ~260 tok/s · Reasoning",
                "qwen/qwen3.8-27b" to "128k ctx · Vision + Text",
            )
        }
    }

    Scaffold(
        containerColor = cs.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        Modifier.size(28.dp).clip(CircleShape).background(cs.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Bolt, null, tint = cs.onPrimary, modifier = Modifier.size(17.dp))
                    }
                    Text("GroqChat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                LpuBadge(text = "STEP 1 OF 2")
            }
        },
        bottomBar = {
            Surface(
                color = cs.background,
                border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.35f)),
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LpuPillButton(
                        text = "Start chatting",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val trimmed = keyDraft.trim()
                            if (trimmed.isBlank()) {
                                keyError = "Paste your Groq API key to continue, or skip for now."
                            } else {
                                keyError = null
                                vm.saveKey(trimmed)
                                if (selectedModel.isNotBlank() && selectedModel != vm.settings.chatModel) {
                                    vm.update(vm.settings.copy(chatModel = selectedModel))
                                }
                                vm.completeOnboarding()
                                onContinue()
                            }
                        },
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = {
                            vm.completeOnboarding()
                            onOpenSettings()
                        }) {
                            Text("All settings", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                        }
                        TextButton(onClick = {
                            vm.completeOnboarding()
                            onContinue()
                        }) {
                            Text("Skip for now", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                        }
                    }
                }
            }
        },
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LpuEyebrow("LPU DIRECT INFERENCE", color = cs.primary)
                Text(
                    "Connect your Groq API key",
                    style = MaterialTheme.typography.displayMedium,
                    color = cs.onBackground,
                )
                Text(
                    "Your key stays on-device inside Android Keystore and talks directly to Groq Cloud with zero telemetry.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant,
                )
            }

            // API key card
            LpuCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LpuEyebrow("GROQ API KEY")
                    TextButton(
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        onClick = {
                            runCatching {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://console.groq.com/keys")))
                            }
                        },
                    ) {
                        Text("Get key", style = MaterialTheme.typography.labelMedium, color = cs.primary)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, null, Modifier.size(14.dp), tint = cs.primary)
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = keyDraft,
                    onValueChange = {
                        keyDraft = it
                        keyError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = LpuCardShape,
                    textStyle = LpuTextStyles.monoMd,
                    placeholder = { Text("gsk_...", style = LpuTextStyles.monoMd, color = cs.onSurfaceVariant.copy(alpha = 0.6f)) },
                    leadingIcon = { Icon(Icons.Default.Key, null, Modifier.size(18.dp), tint = cs.onSurfaceVariant) },
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                if (showKey) "Hide key" else "Show key",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    },
                )
                keyError?.let { err ->
                    Spacer(Modifier.height(6.dp))
                    Text(err, style = MaterialTheme.typography.bodySmall, color = cs.error)
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LpuOutlinedPillButton(
                        text = "Paste",
                        icon = Icons.Default.ContentPaste,
                        onClick = {
                            val pasted = clipboard.getText()?.text?.trim().orEmpty()
                            if (pasted.isNotEmpty()) {
                                keyDraft = pasted
                                keyError = null
                                vm.saveKey(pasted)
                            }
                        },
                    )
                    if (vm.loadingModels) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = cs.primary)
                        Text("Verifying…", style = LpuTextStyles.telemetry, color = cs.onSurfaceVariant)
                    } else if (vm.chatModels.isNotEmpty() && keyDraft.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Default.CheckCircle, null, Modifier.size(16.dp), tint = cs.primary)
                            Text(
                                "Verified · ${vm.chatModels.size} models",
                                style = LpuTextStyles.telemetry,
                                color = cs.primary,
                            )
                        }
                    } else if (keyDraft.trim().startsWith("gsk_")) {
                        LpuOutlinedPillButton(
                            text = "Verify key",
                            onClick = { vm.saveKey(keyDraft.trim()) },
                        )
                    }
                }
            }

            // Default model selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LpuEyebrow("DEFAULT MODEL")
                quickModels.forEach { (id, subtitle) ->
                    val picked = selectedModel == id
                    LpuCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = if (picked) cs.primary.copy(alpha = 0.06f) else cs.surfaceContainerLowest,
                        borderColor = if (picked) cs.primary else cs.outlineVariant.copy(alpha = 0.55f),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        onClick = { selectedModel = id },
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    id,
                                    style = LpuTextStyles.monoSm,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            RadioButton(selected = picked, onClick = { selectedModel = id })
                        }
                    }
                }
            }

            // Local encryption note card
            LpuCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = cs.surfaceContainerLow,
                contentPadding = PaddingValues(14.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Default.Lock, null, tint = cs.primary, modifier = Modifier.size(20.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Local vault encrypted", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Chats, attachments, and keys use AES-256-GCM via Android Keystore.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                    LpuBadge(text = "AES-256-GCM", accent = true)
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}
