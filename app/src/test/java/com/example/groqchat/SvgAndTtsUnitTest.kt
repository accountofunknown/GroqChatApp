package com.example.groqchat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SvgAndTtsUnitTest {

    @Test
    fun sanitizeSvgStripsScriptsEventHandlersAndForeignObject() {
        val hostile = "<svg onload=alert(1) onclick=\"evil()\"><script>alert(1)</script><foreignObject><b>x</b></foreignObject><a href=\"javascript:alert(2)\">ok</a></svg>"
        val cleaned = sanitizeSvg(hostile)
        assertFalse(cleaned.contains("<script", ignoreCase = true))
        assertFalse(cleaned.contains("foreignObject", ignoreCase = true))
        assertFalse(cleaned.contains("onload", ignoreCase = true))
        assertFalse(cleaned.contains("onclick", ignoreCase = true))
        assertFalse(cleaned.contains("javascript:", ignoreCase = true))
    }

    @Test
    fun svgAspectParsesViewBoxAndBounds() {
        val svg = "<svg viewBox=\"0 0 800 400\"></svg>"
        assertEquals(2.0f, svgAspect(svg), 0.01f)
    }

    @Test
    fun ttsChunksRespectsMaxLengthAndStripsCodeBlocks() {
        val input = "Hello world. ```kotlin\nval x = 1\n``` Second sentence here."
        val chunks = TtsText.chunks(input, max = 40)
        assertTrue(chunks.isNotEmpty())
        assertTrue(chunks.all { it.length <= 40 })
        assertTrue(chunks.none { it.contains("val x") })
    }
}
