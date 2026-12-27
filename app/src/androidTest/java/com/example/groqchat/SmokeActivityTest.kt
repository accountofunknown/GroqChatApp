package com.example.groqchat

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Emulator smoke: app launches without crashing.
 * With a blank API key the UI opens LPU Precision Onboarding (or Settings/empty chat).
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class SmokeActivityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunches_showsOnboardingSettingsOrChatChrome() {
        composeRule.waitForIdle()
        val apiKeyVisible = runCatching {
            composeRule.onNodeWithText("API key", substring = true, ignoreCase = true).assertIsDisplayed()
            true
        }.getOrDefault(false)
        val onboardingVisible = runCatching {
            composeRule.onNodeWithText("Start chatting", substring = true, ignoreCase = true).assertIsDisplayed()
            true
        }.getOrDefault(false)
        val doneVisible = runCatching {
            composeRule.onNodeWithText("Done", ignoreCase = true).assertIsDisplayed()
            true
        }.getOrDefault(false)
        val chatVisible = runCatching {
            composeRule.onNodeWithText("LPU READY", substring = true, ignoreCase = true).assertIsDisplayed()
            true
        }.getOrDefault(false)
        assertTrue(
            "Expected Onboarding, Settings, or chat empty state after launch",
            apiKeyVisible || onboardingVisible || doneVisible || chatVisible
        )
    }
}
