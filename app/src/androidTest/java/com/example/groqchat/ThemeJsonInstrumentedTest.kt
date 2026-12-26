package com.example.groqchat

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThemeJsonInstrumentedTest {

    @Test
    fun exportImportRoundTrip() {
        val original = Settings(
            theme = "dark",
            amoled = true,
            fontScale = 1.1f,
            compact = true,
        )
        val json = original.exportThemeJson()
        val restored = Settings().importThemeJson(json)
        assertNotNull(restored)
        assertEquals("dark", restored!!.theme)
        assertTrue(restored.amoled)
        assertEquals(1.1f, restored.fontScale, 0.001f)
        assertTrue(restored.compact)
    }

    @Test
    fun legacyThemeJsonImportsCleanly() {
        val legacy = """{"theme":"dark","accent":"blue","dynamicColor":true,"bubbleRadius":16,"amoled":true,"fontScale":1.05,"compact":false}"""
        val restored = Settings().importThemeJson(legacy)
        assertNotNull(restored)
        assertEquals("dark", restored!!.theme)
        assertTrue(restored.amoled)
        assertEquals(1.05f, restored.fontScale, 0.001f)
    }

    @Test
    fun invalidJsonReturnsNull() {
        assertNull(Settings().importThemeJson("not json {{{"))
        assertNull(Settings().importThemeJson(""))
    }

    @Test
    fun previewLinesNonEmpty() {
        val json = Settings(theme = "light").exportThemeJson()
        val lines = themePreviewLines(json)
        assertNotNull(lines)
        assertTrue(lines!!.isNotEmpty())
        assertTrue(lines.any { it.contains("LPU Precision") })
    }
}
