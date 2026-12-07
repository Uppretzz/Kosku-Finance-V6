package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.ui.theme.AppLanguage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class KosKuSplashScreenTest {

    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    private lateinit var app: KosKuApplication

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        runBlocking {
            app.preferencesRepository.setOnboardingCompleted(false)
            app.preferencesRepository.saveUserProfile("", 0)
            app.preferencesRepository.setLanguage(AppLanguage.INDONESIAN)
            app.preferencesRepository.resetSplashSettings()
            app.preferencesRepository.clearPin()
        }
    }

    @After
    fun tearDown() {
        runBlocking {
            app.preferencesRepository.setOnboardingCompleted(false)
            app.preferencesRepository.saveUserProfile("", 0)
            app.preferencesRepository.setLanguage(AppLanguage.INDONESIAN)
            app.preferencesRepository.resetSplashSettings()
            app.preferencesRepository.clearPin()
        }
    }

    @Test
    fun `new user with splash disabled skips splash and opens onboarding directly`() {
        runBlocking {
            app.preferencesRepository.setOnboardingCompleted(false)
            app.preferencesRepository.setShowSplashScreen(false)
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            composeTestRule.waitUntil(timeoutMillis = 8_000L) {
                composeTestRule.onAllNodesWithTag("onboarding_start_button").fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("onboarding_start_button").assertIsDisplayed()
            assertEquals(0, composeTestRule.onAllNodesWithTag("splash_screen").fetchSemanticsNodes().size)
        }
    }

    @Test
    fun `returning user with splash enabled respects custom duration and fades directly to dashboard`() {
        runBlocking {
            app.preferencesRepository.saveUserProfile("Rizky", 21)
            app.preferencesRepository.setOnboardingCompleted(true)
            app.preferencesRepository.setShowSplashScreen(true)
            app.preferencesRepository.setSplashDurationSeconds(5.0f)
            app.preferencesRepository.setSplashTransitionDurationMs(1600)
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            composeTestRule.mainClock.autoAdvance = false
            composeTestRule.waitUntil(timeoutMillis = 8_000L) {
                composeTestRule.mainClock.advanceTimeBy(50L)
                composeTestRule.onAllNodesWithTag("splash_screen").fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("splash_screen").assertIsDisplayed()
            composeTestRule.onNodeWithTag("splash_logo").assertIsDisplayed()

            // Halfway through 5.0s splash duration -> splash MUST still be visible
            composeTestRule.mainClock.advanceTimeBy(2500L)
            composeTestRule.onNodeWithTag("splash_screen").assertIsDisplayed()

            // Advance past remaining 2.5s + 1.6s smooth fade -> lands directly on Dashboard (never Onboarding)
            composeTestRule.mainClock.advanceTimeBy(4500L)
            composeTestRule.waitUntil(timeoutMillis = 10_000L) {
                composeTestRule.mainClock.advanceTimeBy(150L)
                composeTestRule.onAllNodesWithTag("home_total_balance_value").fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.mainClock.autoAdvance = true
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("home_total_balance_value").assertIsDisplayed()
            assertEquals(0, composeTestRule.onAllNodesWithTag("onboarding_start_button").fetchSemanticsNodes().size)

            val profile = runBlocking { app.preferencesRepository.userProfileFlow.first() }
            assertTrue(profile.onboardingCompleted)
            assertEquals("Rizky", profile.name)
        }
    }

    @Test
    fun `returning user with splash disabled lands directly on dashboard without showing splash`() {
        runBlocking {
            app.preferencesRepository.saveUserProfile("Budi", 22)
            app.preferencesRepository.setOnboardingCompleted(true)
            app.preferencesRepository.setShowSplashScreen(false)
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            composeTestRule.waitUntil(timeoutMillis = 8_000L) {
                composeTestRule.onAllNodesWithTag("home_total_balance_value").fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("home_total_balance_value").assertIsDisplayed()
            assertEquals(0, composeTestRule.onAllNodesWithTag("splash_screen").fetchSemanticsNodes().size)
            assertEquals(0, composeTestRule.onAllNodesWithTag("onboarding_start_button").fetchSemanticsNodes().size)
        }
    }

    @Test
    fun `splash settings toggle reset and bilingual labels work end to end`() {
        runBlocking {
            app.preferencesRepository.saveUserProfile("Sinta", 20)
            app.preferencesRepository.setOnboardingCompleted(true)
            app.preferencesRepository.setShowSplashScreen(false)
            app.preferencesRepository.setSplashDurationSeconds(5.5f)
            app.preferencesRepository.setSplashTransitionDurationMs(1800)
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            composeTestRule.waitUntil(timeoutMillis = 8_000L) {
                composeTestRule.onAllNodesWithTag("nav_profile").fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("nav_profile").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("profile_settings_gear_button").performClick()
            composeTestRule.waitForIdle()

            // Verify Indonesian labels in Splash Screen settings card
            composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_splash_card"))
            composeTestRule.onNode(hasText("Layar Pembuka")).assertIsDisplayed()
            composeTestRule.onNode(hasText("Tampilkan Splash Screen")).assertIsDisplayed()
            composeTestRule.onNode(hasText("5.5 detik")).assertIsDisplayed()

            // Toggle Show Splash ON -> persists immediately
            composeTestRule.onNodeWithTag("settings_show_splash_switch").performClick()
            composeTestRule.waitForIdle()
            assertTrue(runBlocking { app.preferencesRepository.appearanceFlow.first().showSplashScreen })

            // Toggle back OFF, then test Reset to Default dialog
            composeTestRule.onNodeWithTag("settings_show_splash_switch").performClick()
            composeTestRule.waitForIdle()
            assertFalse(runBlocking { app.preferencesRepository.appearanceFlow.first().showSplashScreen })

            composeTestRule.onNodeWithTag("reset_splash_settings_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("confirm_reset_splash_button").performClick()
            composeTestRule.waitForIdle()

            val resetAppearance = runBlocking { app.preferencesRepository.appearanceFlow.first() }
            assertTrue(resetAppearance.showSplashScreen)
            assertEquals(4.0f, resetAppearance.splashDurationSeconds, 0.001f)
            assertEquals(1200, resetAppearance.splashTransitionDurationMs)

            // Switch language to English and confirm labels update live
            composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_language_card"))
            composeTestRule.onNodeWithTag("lang_option_en").performClick()
            composeTestRule.waitUntil(timeoutMillis = 5_000L) {
                composeTestRule.onAllNodesWithText("Splash Screen").fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_splash_card"))
            composeTestRule.onNode(hasText("Splash Screen")).assertIsDisplayed()
            composeTestRule.onNode(hasText("Show Splash Screen")).assertIsDisplayed()
            composeTestRule.onNode(hasText("Preview Splash Screen")).assertIsDisplayed()
            composeTestRule.onNode(hasText("Reset to Default")).assertIsDisplayed()
        }
    }
}
