package com.example.groqchat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalToolsTest {

    @Test
    fun evaluatesBasicAndScientificMath() {
        assertEquals("14", LocalTools.run("calculate", """{"expression":"2 + 3 * 4"}"""))
        assertEquals("8", LocalTools.run("calculate", """{"expression":"2^3"}"""))
        assertEquals("5", LocalTools.run("calculate", """{"expression":"sqrt(25)"}"""))
    }

    @Test
    fun guardsAgainstDeepRecursion() {
        val deep = "(".repeat(100) + "1" + ")".repeat(100)
        val res = LocalTools.run("calculate", """{"expression":"$deep"}""")
        assertTrue(res.startsWith("Error:"))
    }

    @Test
    fun returnsCurrentTimeForValidZone() {
        val res = LocalTools.run("get_current_time", """{"timezone":"UTC"}""")
        assertTrue(res.contains("UTC"))
    }
}
