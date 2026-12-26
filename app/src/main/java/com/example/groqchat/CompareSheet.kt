package com.example.groqchat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Dedicated Model Comparison sheet showing the prompt and stacked model variant cards.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareModelsSheet(
    vm: ChatViewModel,
    message: Msg,
    promptText: String?,
    onDismiss: () -> Unit,
    onPickAnotherModel: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val entries = remember(message) {
        if (message.variants.isNotEmpty()) {
            message.variants.mapIndexed { idx, alt ->
                if (idx == message.variant) message.toAlt() else alt
            }
        } else {
            listOf(message.toAlt())
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = LpuSheetShape,
        containerColor = cs.background,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    LpuEyebrow("SIDE-BY-SIDE VARIANTS")
                    Text("Compare models", style = MaterialTheme.typography.headlineMedium)
                }
                LpuOutlinedPillButton(
                    text = "Add model",
                    icon = Icons.Default.AutoAwesome,
                    onClick = {
                        onDismiss()
                        onPickAnotherModel()
                    },
                )
            }

            if (!promptText.isNullOrBlank()) {
                LpuCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = cs.surfaceContainerLow,
                    contentPadding = PaddingValues(12.dp),
                ) {
                    LpuEyebrow("PROMPT")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        promptText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurface,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            entries.forEachIndexed { idx, alt ->
                val isSelected = idx == message.variant
                LpuCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (isSelected) cs.primary.copy(alpha = 0.05f) else cs.surfaceContainerLowest,
                    borderColor = if (isSelected) cs.primary else cs.outlineVariant.copy(alpha = 0.55f),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            (alt.model ?: vm.activeModel).substringAfterLast('/'),
                            style = LpuTextStyles.monoSm,
                            color = cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        LpuBadge(text = "v${idx + 1}/${entries.size}", accent = isSelected)
                    }
                    alt.usage?.takeIf { it.isNotBlank() }?.let { u ->
                        Spacer(Modifier.height(4.dp))
                        Text(u, style = LpuTextStyles.telemetry, color = cs.primary)
                    }
                    LpuDivider(Modifier.padding(vertical = 10.dp))
                    Text(
                        alt.text.ifBlank { "(empty response)" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurface,
                        maxLines = 10,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isSelected) {
                            LpuStatusPill(text = "Active response", active = true)
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }
                        if (!isSelected) {
                            LpuPillButton(
                                text = "Use response",
                                icon = Icons.Default.Check,
                                onClick = {
                                    vm.selectVariant(message.id, idx)
                                    onDismiss()
                                },
                            )
                        } else {
                            LpuOutlinedPillButton(
                                text = "Re-run",
                                icon = Icons.Default.Refresh,
                                onClick = {
                                    onDismiss()
                                    vm.regenerate(alt.model)
                                },
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}
