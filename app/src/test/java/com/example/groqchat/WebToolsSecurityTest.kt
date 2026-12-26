package com.example.groqchat

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebToolsSecurityTest {

    @Test
    fun blocksLocalAndPrivateHosts() {
        assertFalse(WebTools.isPublicHost("https://localhost/admin"))
        assertFalse(WebTools.isPublicHost("https://127.0.0.1:8080/secret"))
        assertFalse(WebTools.isPublicHost("https://10.0.0.1/router"))
        assertFalse(WebTools.isPublicHost("https://192.168.1.1/status"))
        assertFalse(WebTools.isPublicHost("https://169.254.169.254/latest/meta-data/"))
        assertFalse(WebTools.isPublicHost("https://service.internal/api"))
    }

    @Test
    fun redactsCommonApiKeysAndTokens() {
        val sample = "Key gsk_abcdefghijklmnopqrstuvwxyz1234 and ghp_abcdefghijklmnopqrstuvwxyz1234"
        assertTrue(SecretRedaction.containsSecret(sample))
        val redacted = SecretRedaction.redact(sample)
        assertFalse(redacted.contains("gsk_"))
        assertFalse(redacted.contains("ghp_"))
        assertTrue(redacted.contains("REDACTED"))
    }

    @Test
    fun customWebhookRequiresHttpsAndValidName() {
        assertTrue(CustomTools.valid(CustomTool(name = "get_weather", description = "Weather", kind = "webhook", url = "https://example.com/hook")))
        assertFalse(CustomTools.valid(CustomTool(name = "get_weather", description = "Weather", kind = "webhook", url = "http://example.com/hook")))
        assertFalse(CustomTools.valid(CustomTool(name = "bad name!", description = "Weather", kind = "static", response = "ok")))
    }
}
