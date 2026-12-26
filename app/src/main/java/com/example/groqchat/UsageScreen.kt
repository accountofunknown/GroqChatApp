package com.example.groqchat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private fun formatCompactTokens(n: Long): String = when {
    n >= 1_000_000L -> String.format(java.util.Locale.US, "%.1fM", n / 1_000_000.0)
    n >= 1_000L -> String.format(java.util.Locale.US, "%.1fk", n / 1_000.0)
    else -> n.toString()
}

private fun formatCommaCount(n: Long): String = String.format(java.util.Locale.US, "%,d", n)

/**
 * LPU Precision Usage & Rate Limits sheet.
 * 2-column KPI summary + per-model 10dp quota cards with tabular numerals.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsageSheet(vm: ChatViewModel, onDismiss: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    var range by remember { mutableStateOf(0) }
    var rows by remember { mutableStateOf<List<UsageRow>>(emptyList()) }
    var reload by remember { mutableStateOf(0) }

    LaunchedEffect(range, reload) {
        val now = System.currentTimeMillis()
        val midnight = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
        rows = vm.usage(
            when (range) {
                0 -> midnight
                1 -> now - 7L * 86_400_000L
                else -> 0L
            }
        )
    }

    val totalTokens = rows.sumOf { it.prompt + it.completion }
    val totalRequests = rows.sumOf { it.requests }
    val totalCompletion = rows.sumOf { it.completion }
    val totalMs = rows.sumOf { it.ms }
    val meanSpeed = if (totalMs > 0L && totalCompletion > 0L) (totalCompletion * 1000.0 / totalMs).roundToInt() else 0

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
                    LpuEyebrow("TELEMETRY")
                    Text("Usage & limits", style = MaterialTheme.typography.headlineMedium)
                }
                LpuBadge(
                    text = when (range) {
                        0 -> "TODAY"
                        1 -> "7 DAYS"
                        else -> "ALL TIME"
                    },
                    accent = true,
                )
            }

            LpuSegmentedBar(
                options = listOf(0 to "Today", 1 to "7 days", 2 to "All time"),
                selected = range,
                onSelect = { range = it },
            )

            // 2-column KPI cards
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LpuCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    LpuEyebrow("TOKENS PROCESSED")
                    Spacer(Modifier.height(6.dp))
                    Text(formatCommaCount(totalTokens), style = LpuTextStyles.kpiValue, color = cs.onSurface)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "$totalRequests requests",
                        style = LpuTextStyles.telemetry,
                        color = cs.onSurfaceVariant,
                    )
                }
                LpuCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    LpuEyebrow("MEAN THROUGHPUT")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (meanSpeed > 0) "$meanSpeed tok/s" else "–",
                        style = LpuTextStyles.kpiValue,
                        color = cs.primary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "${formatCompactTokens(totalCompletion)} out tokens",
                        style = LpuTextStyles.telemetry,
                        color = cs.onSurfaceVariant,
                    )
                }
            }

            // Live rate-limit header card from last Groq API response
            vm.lastRate?.let { rate ->
                LpuCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = cs.surfaceContainerLow,
                    contentPadding = PaddingValues(12.dp),
                ) {
                    LpuEyebrow("LAST GROQ RATE-LIMIT HEADER", color = cs.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(rate, style = LpuTextStyles.monoSm, color = cs.onSurface)
                }
            }

            LpuSectionHeader(eyebrow = "PER-MODEL BREAKDOWN")

            if (rows.isEmpty()) {
                LpuCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = cs.surfaceContainerLow,
                ) {
                    Text(
                        "No usage recorded for this period yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                    )
                }
            } else {
                rows.forEach { r ->
                    val t = r.prompt + r.completion
                    val share = if (totalTokens > 0L) t.toFloat() / totalTokens.toFloat() else 0f
                    val speed = if (r.ms > 0L && r.completion > 0L) {
                        "${(r.completion * 1000.0 / r.ms).roundToInt()} tok/s"
                    } else "–"
                    LpuCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                r.model.substringAfterLast('/'),
                                style = LpuTextStyles.monoSm,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            LpuBadge(text = speed, accent = true)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Share of tokens", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            Text(
                                "${formatCompactTokens(t)} tok (${(share * 100).roundToInt()}%)",
                                style = LpuTextStyles.telemetry,
                                color = cs.onSurface,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LpuQuotaBar(progress = share, warning = false)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "${r.requests} req · ${formatCompactTokens(r.prompt)} in · ${formatCompactTokens(r.completion)} out",
                            style = LpuTextStyles.telemetry,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
            }

            LpuOutlinedPillButton(
                text = "Clear usage history",
                icon = Icons.Default.DeleteOutline,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    vm.clearUsage()
                    rows = emptyList()
                    reload++
                },
            )
            Spacer(Modifier.height(14.dp))
        }
    }
}
