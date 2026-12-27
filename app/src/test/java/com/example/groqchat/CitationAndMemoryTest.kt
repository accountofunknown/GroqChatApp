package com.example.groqchat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CitationAndMemoryTest {

    @Test
    fun extractsMarkdownAndBareUrlsWithoutDuplicates() {
        val text = "See [Groq Docs](https://console.groq.com/docs) and also https://console.groq.com/docs. Plus https://example.com/guide,"
        val citations = CitationParser.fromText(text)
        assertEquals(2, citations.size)
        assertEquals("Groq Docs", citations[0].title)
        assertEquals("https://console.groq.com/docs", citations[0].url)
        assertEquals("https://example.com/guide", citations[1].url)
    }

    @Test
    fun filtersToolResultsToWebToolsOnly() {
        val calc = CitationParser.fromToolResult("calculate", "https://example.com/ignored")
        assertTrue(calc.isEmpty())
        val web = CitationParser.fromToolResult("web_search", "Result: https://example.com/result")
        assertEquals(1, web.size)
    }

    @Test
    fun buildsSystemBlockFromMemoryFacts() {
        assertEquals("", MemoryStore.systemBlock(emptyList()))
        val block = MemoryStore.systemBlock(listOf(MemoryFact(id = "1", text = "Prefers Kotlin")))
        assertTrue(block.contains("- Prefers Kotlin"))
    }
}
