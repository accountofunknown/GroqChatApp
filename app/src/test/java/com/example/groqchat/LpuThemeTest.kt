package com.example.groqchat

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class LpuThemeTest {

    @Test
    fun lightSchemeUsesBoneAndGroqOrange() {
        val scheme = lpuColorScheme(dark = false, pureBlack = false)
        assertEquals(Color(0xFFFAF9F6), scheme.background)
        assertEquals(Color(0xFFAE2900), scheme.primary)
        assertEquals(Color(0xFF1B1C1A), scheme.onBackground)
    }

    @Test
    fun darkSchemeUsesCharcoalAndCoralHighlight() {
        val scheme = lpuColorScheme(dark = true, pureBlack = false)
        assertEquals(Color(0xFF121412), scheme.background)
        assertEquals(Color(0xFFFFB4A1), scheme.primary)
        assertEquals(Color(0xFFE3E2DF), scheme.onBackground)
    }

    @Test
    fun pureBlackOverridesDarkBackgroundOnly() {
        val pure = lpuColorScheme(dark = true, pureBlack = true)
        assertEquals(Color(0xFF000000), pure.background)
        assertEquals(Color(0xFF000000), pure.surface)

        val lightIgnored = lpuColorScheme(dark = false, pureBlack = true)
        assertEquals(Color(0xFFFAF9F6), lightIgnored.background)
    }
}
