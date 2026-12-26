package com.example.groqchat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalToolsTest {

    @Test
    fun evaluatesBasicAndScientificMath() {
        assertEquals("14", LocalTools.evaluateMath("2 + 3 * 4"))
        assertEquals("8", LocalTools.evaluateMath("2^3"))
        assertEquals("5", LocalTools.evaluateMath("sqrt(25)"))
    }

    @Test
    fun guardsAgainstDeepRecursion() {
        val deep = "(".repeat(100) + "1" + ")".repeat(100)
        val res = LocalTools.evaluateMath(deep)
        assertTrue(res.startsWith("Error:"))
    }

    @Test
    fun returnsCurrentTimeForValidZone() {
        val res = LocalTools.formatCurrentTime("UTC")
        assertTrue(res.contains("UTC"))
    }
}
