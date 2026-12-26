package com.example.groqchat

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * GroqChat — LPU Precision color schemes.
 * Bone-and-charcoal surfaces with hot Groq orange (#AE2900 / #DA3600) as the
 * single chromatic voltage. Locked to Light, Dark, and Pure Black (OLED).
 */
val LpuLightColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFFAE2900),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDA3600),
    onPrimaryContainer = Color(0xFFFFFBFF),
    secondary = Color(0xFF5E5E67),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE0DEE9),
    onSecondaryContainer = Color(0xFF62626B),
    tertiary = Color(0xFF005AB4),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF0073E1),
    onTertiaryContainer = Color(0xFFFEFCFF),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFFAF9F6),
    onBackground = Color(0xFF1B1C1A),
    surface = Color(0xFFFAF9F6),
    onSurface = Color(0xFF1B1C1A),
    surfaceVariant = Color(0xFFFFDBD2),
    onSurfaceVariant = Color(0xFF5D4038),
    surfaceDim = Color(0xFFDBDAD7),
    surfaceBright = Color(0xFFFAF9F6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F3F0),
    surfaceContainer = Color(0xFFEFEEEB),
    surfaceContainerHigh = Color(0xFFE9E8E5),
    surfaceContainerHighest = Color(0xFFE3E2DF),
    outline = Color(0xFF926F66),
    outlineVariant = Color(0xFFE7BDB3),
    inverseSurface = Color(0xFF2F312F),
    inverseOnSurface = Color(0xFFF2F1EE),
    inversePrimary = Color(0xFFFFB4A1),
)

val LpuDarkColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFFFB4A1),
    onPrimary = Color(0xFF611300),
    primaryContainer = Color(0xFFFF5629),
    onPrimaryContainer = Color(0xFF3B0800),
    secondary = Color(0xFFC7C5D0),
    onSecondary = Color(0xFF2F3038),
    secondaryContainer = Color(0xFF46464F),
    onSecondaryContainer = Color(0xFFB5B4BE),
    tertiary = Color(0xFFAAC7FF),
    onTertiary = Color(0xFF002F64),
    tertiaryContainer = Color(0xFF3F90FF),
    onTertiaryContainer = Color(0xFF001B3D),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF121412),
    onBackground = Color(0xFFE3E2DF),
    surface = Color(0xFF121412),
    onSurface = Color(0xFFE3E2DF),
    surfaceVariant = Color(0xFF5D4038),
    onSurfaceVariant = Color(0xFFE7BDB3),
    surfaceDim = Color(0xFF121412),
    surfaceBright = Color(0xFF383938),
    surfaceContainerLowest = Color(0xFF0D0F0D),
    surfaceContainerLow = Color(0xFF1B1C1A),
    surfaceContainer = Color(0xFF1F201E),
    surfaceContainerHigh = Color(0xFF292A29),
    surfaceContainerHighest = Color(0xFF343533),
    outline = Color(0xFFAD887F),
    outlineVariant = Color(0xFF5D4038),
    inverseSurface = Color(0xFFE3E2DF),
    inverseOnSurface = Color(0xFF2F312F),
    inversePrimary = Color(0xFFB32B00),
)

/** True-black OLED variant of LPU Precision Dark. */
val LpuPureBlackColorScheme: ColorScheme = LpuDarkColorScheme.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceDim = Color(0xFF000000),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0D0E0D),
    surfaceContainer = Color(0xFF141514),
    surfaceContainerHigh = Color(0xFF1C1D1C),
    surfaceContainerHighest = Color(0xFF252625),
    outlineVariant = Color(0xFF3D2B26),
)

/** Accent orange voltage used consistently for primary CTAs and active indicators. */
val LpuOrangeLight = Color(0xFFAE2900)
val LpuOrangeBright = Color(0xFFDA3600)
val LpuOrangeDarkVoltage = Color(0xFFFF5629)
val LpuStatusGreen = Color(0xFF1B7F4C)
val LpuStatusGreenDark = Color(0xFF6DD58C)

fun lpuColorScheme(dark: Boolean, pureBlack: Boolean): ColorScheme = when {
    !dark -> LpuLightColorScheme
    pureBlack -> LpuPureBlackColorScheme
    else -> LpuDarkColorScheme
}

@Composable
fun LpuPrecisionTheme(
    darkTheme: Boolean,
    pureBlack: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = lpuColorScheme(dark = darkTheme, pureBlack = pureBlack),
        typography = LpuTypography,
        shapes = LpuShapes,
        content = content,
    )
}
