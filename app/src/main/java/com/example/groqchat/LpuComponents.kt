package com.example.groqchat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Uppercase IBM Plex Mono datasheet eyebrow. */
@Composable
fun LpuEyebrow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Text(
        text = text.uppercase(),
        style = LpuTextStyles.eyebrow,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** Flat tonal 10dp container with 1dp outline-variant hairline and zero drop shadow. */
@Composable
fun LpuCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val border = BorderStroke(1.dp, borderColor)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = LpuCardShape,
            color = containerColor,
            border = border,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Column(Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = LpuCardShape,
            color = containerColor,
            border = border,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Column(Modifier.padding(contentPadding), content = content)
        }
    }
}

/** Primary pill CTA in Groq orange. */
@Composable
fun LpuPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 42.dp),
        shape = LpuPillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Secondary outlined pill button with 1dp hairline border. */
@Composable
fun LpuOutlinedPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val cs = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 42.dp),
        shape = LpuPillShape,
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.8f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = cs.onSurface),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Pill filter or action chip following the strict pill rule for tappables. */
@Composable
fun LpuPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val cs = MaterialTheme.colorScheme
    val bg = if (selected) cs.primary else cs.surfaceContainerLow
    val fg = if (selected) cs.onPrimary else cs.onSurface
    val border = if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.55f)
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = LpuPillShape,
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (icon != null) Icon(icon, null, Modifier.size(15.dp), tint = fg)
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Crisp 5dp inline badge for model capabilities, tool kinds, or encryption labels. */
@Composable
fun LpuBadge(
    text: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    containerColor: Color = if (accent) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    else MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = if (accent) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Surface(
        modifier = modifier,
        shape = LpuBadgeShape,
        color = containerColor,
    ) {
        Text(
            text = text,
            style = LpuTextStyles.telemetry,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}

/** Status pill with a live indicator dot (e.g., "Key active", "2 connected"). */
@Composable
fun LpuStatusPill(
    text: String,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val dotColor = if (active) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.5f)
    Surface(
        modifier = modifier,
        shape = LpuPillShape,
        color = if (active) cs.primary.copy(alpha = 0.11f) else cs.surfaceContainerHigh,
        border = BorderStroke(1.dp, if (active) cs.primary.copy(alpha = 0.3f) else cs.outlineVariant.copy(alpha = 0.5f)),
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(dotColor))
            Text(
                text = text,
                style = LpuTextStyles.telemetry,
                color = if (active) cs.primary else cs.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

/** Segmented control: 10dp outer track with 5dp selected segment. */
@Composable
fun <T> LpuSegmentedBar(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(LpuCardShape)
            .background(cs.surfaceContainerLow)
            .border(1.dp, cs.outlineVariant.copy(alpha = 0.55f), LpuCardShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        options.forEach { (value, label) ->
            val picked = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(LpuBadgeShape)
                    .background(if (picked) cs.surfaceContainerLowest else Color.Transparent)
                    .then(
                        if (picked) Modifier.border(1.dp, cs.outlineVariant.copy(alpha = 0.5f), LpuBadgeShape)
                        else Modifier
                    )
                    .clickable { onSelect(value) }
                    .padding(vertical = 8.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (picked) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (picked) cs.primary else cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Thin 1dp outline-variant hairline divider. */
@Composable
fun LpuDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.dp,
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = thickness,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
    )
}

/** Section header row with uppercase mono eyebrow and optional trailing action or badge. */
@Composable
fun LpuSectionHeader(
    eyebrow: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        LpuEyebrow(eyebrow)
        if (trailing != null) trailing()
    }
}

/** Tabular-numerals linear progress bar inside a crisp 5dp track. */
@Composable
fun LpuQuotaBar(
    progress: Float,
    modifier: Modifier = Modifier,
    warning: Boolean = progress >= 0.85f,
) {
    val cs = MaterialTheme.colorScheme
    val fill = if (warning) cs.error else cs.primary
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(LpuBadgeShape)
            .background(cs.surfaceContainerHighest),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .clip(LpuBadgeShape)
                .background(fill),
        )
    }
}
