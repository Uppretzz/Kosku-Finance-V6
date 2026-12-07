package com.example

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class KosKuStartupAndUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @After
    fun cleanUpPrefs() {
        val app = ApplicationProvider.getApplicationContext<KosKuApplication>()
        runBlocking {
            app.preferencesRepository.setOnboardingCompleted(false)
            app.preferencesRepository.setLanguage(com.example.ui.theme.AppLanguage.INDONESIAN)
            app.preferencesRepository.resetAllGlass()
            app.preferencesRepository.resetSplashSettings()
            app.preferencesRepository.clearPin()
            app.preferencesRepository.clearCelebratedMilestones()
            app.preferencesRepository.setConfettiEnabled(true)
            app.preferencesRepository.setConfettiIntensity(0.75f)
        }
    }

    @Test
    fun `cold startup passes splash onboarding dashboard all tabs settings and liquid glass without crash`() {
        // 1. Wait for DataStore hydration (BOOTING -> SPLASH) and verify Splash renders cleanly on cold startup
        composeTestRule.waitUntil(timeoutMillis = 8_000L) {
            composeTestRule.onAllNodesWithTag("splash_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("splash_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("splash_logo").assertIsDisplayed()

        // 2. Advance Compose clock through splash animation (4.0s default + 1.2s fadeout)
        composeTestRule.mainClock.advanceTimeBy(6000L)
        composeTestRule.waitUntil(timeoutMillis = 10_000L) {
            composeTestRule.mainClock.advanceTimeBy(150L)
            composeTestRule.onAllNodesWithTag("onboarding_start_button").fetchSemanticsNodes().isNotEmpty()
        }

        // 3a. Verify START button sits proportionally below welcome text (not pinned to bottom edge)
        val rootBounds = composeTestRule.onRoot().fetchSemanticsNode().boundsInRoot
        val welcomeBounds = composeTestRule.onNodeWithTag("onboarding_welcome_text").fetchSemanticsNode().boundsInRoot
        val startBounds = composeTestRule.onNodeWithTag("onboarding_start_button").fetchSemanticsNode().boundsInRoot
        assertTrue(
            "START button should sit below welcome text",
            startBounds.top > welcomeBounds.bottom,
        )
        assertTrue(
            "START button should NOT be pinned to the bottom edge (bottom=${startBounds.bottom}, root=${rootBounds.bottom})",
            startBounds.bottom < rootBounds.bottom * 0.85f,
        )
        assertTrue(
            "START button should be horizontally centered",
            abs(startBounds.center.x - rootBounds.center.x) < 40f,
        )

        // 3b. Multi-directional free drag (up, down, left, right, diagonal, far outside bounds) cancels click when released far away
        composeTestRule.onNodeWithTag("onboarding_start_button").performTouchInput {
            down(center)
            moveBy(Offset(0f, -140f)) // up
            moveBy(Offset(140f, 140f)) // diagonal down-right
            moveBy(Offset(-280f, 0f)) // left across center
            moveBy(Offset(0f, 220f)) // far down outside bounds
            up()
        }
        composeTestRule.waitForIdle()
        assertEquals(
            "Dragging START far outside bounds must cancel unintended navigation cleanly",
            1,
            composeTestRule.onAllNodesWithTag("onboarding_start_button").fetchSemanticsNodes().size,
        )

        // 3c. Gentle downward finger drift inside grace margin navigates cleanly to Data Diri
        composeTestRule.onNodeWithTag("onboarding_start_button").performTouchInput {
            down(center)
            moveBy(Offset(0f, 24f))
            up()
        }
        composeTestRule.waitForIdle()

        // Verify Data Diri KONFIRMASI button is horizontally centered and NOT pinned to bottom edge
        val profileConfirmBounds = composeTestRule.onNodeWithTag("onboarding_profile_confirm_button").fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Data Diri KONFIRMASI should NOT be pinned to bottom edge (bottom=${profileConfirmBounds.bottom}, root=${rootBounds.bottom})",
            profileConfirmBounds.bottom < rootBounds.bottom * 0.85f,
        )
        assertTrue(
            "Data Diri KONFIRMASI should be horizontally centered",
            abs(profileConfirmBounds.center.x - rootBounds.center.x) < 40f,
        )

        composeTestRule.onNodeWithTag("onboarding_name_input").performTextInput("Rizky")
        composeTestRule.onNodeWithTag("onboarding_age_input").performTextInput("20")
        composeTestRule.onNodeWithTag("onboarding_profile_confirm_button").performTouchInput {
            down(center)
            moveBy(Offset(18f, 18f))
            up()
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("onboarding_cash_input").performScrollTo().performTextInput("500000")
        composeTestRule.onNodeWithTag("onboarding_bank_input").performScrollTo().performTextInput("1500000")
        composeTestRule.onNodeWithTag("onboarding_summary_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_balance_confirm_button").performTouchInput {
            down(center)
            moveBy(Offset(0f, 20f))
            up()
        }

        // 4. Verify Dashboard renders safely with Liquid Glass UI (no milestone popup from onboarding)
        composeTestRule.waitUntil(timeoutMillis = 10_000L) {
            composeTestRule.mainClock.advanceTimeBy(100L)
            composeTestRule.onAllNodesWithTag("home_total_balance_value").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("home_total_balance_value").assertIsDisplayed()
        composeTestRule.onNodeWithTag("global_add_tx_fab").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("celebration_dialog").fetchSemanticsNodes().size)

        // 4b. Verify multi-directional drag on a button inside scrollable HomeScreen (see_all_details_button) & FAB
        composeTestRule.onNodeWithTag("see_all_details_button").performTouchInput {
            down(center)
            moveBy(Offset(0f, -150f))
            moveBy(Offset(-160f, 180f))
            moveBy(Offset(160f, 180f))
            up()
        }
        composeTestRule.waitForIdle()
        // Should stay on HomeScreen after far outside release
        composeTestRule.onNodeWithTag("home_total_balance_value").assertIsDisplayed()

        // Normal tap on see_all_details_button opens BalanceDetailsScreen, then go back
        composeTestRule.onNodeWithTag("see_all_details_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("wallets_back_button").performClick()
        composeTestRule.waitForIdle()

        // Scrolling HomeScreen still works cleanly
        composeTestRule.onRoot().performTouchInput { swipeUp() }
        composeTestRule.waitForIdle()

        // 5. Navigate across all 5 primary tabs without crash
        composeTestRule.onNodeWithTag("nav_transactions").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tx_search_input").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_calendar").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calendar_grid_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_reports").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("report_summary_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_profile").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_user_card").assertIsDisplayed()

        // 6. Open Settings -> Splash Screen Settings (toggle, sliders, live preview returning cleanly to Settings, reset dialog) -> Confetti -> Liquid Glass Customizer -> Back -> Home
        composeTestRule.onNodeWithTag("profile_settings_gear_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_splash_card"))
        composeTestRule.onNodeWithTag("settings_show_splash_switch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("slider_splash_duration").assertIsDisplayed()
        composeTestRule.onNodeWithTag("slider_splash_transition_duration").assertIsDisplayed()
        composeTestRule.onNodeWithTag("preview_splash_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("reset_splash_settings_button").assertIsDisplayed()

        // Test live preview returns directly to Settings without modifying user data
        composeTestRule.onNodeWithTag("preview_splash_button").performScrollTo().assertIsDisplayed()
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.onNodeWithTag("preview_splash_button").performClick()
        composeTestRule.mainClock.advanceTimeBy(350L)
        composeTestRule.waitUntil(timeoutMillis = 5_000L) {
            composeTestRule.mainClock.advanceTimeBy(50L)
            composeTestRule.onAllNodesWithTag("splash_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("splash_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("splash_logo").assertIsDisplayed()

        // Advance past 4.0s logo duration + 1.2s smooth fade-out
        composeTestRule.mainClock.advanceTimeBy(6000L)
        composeTestRule.waitUntil(timeoutMillis = 10_000L) {
            composeTestRule.mainClock.advanceTimeBy(150L)
            composeTestRule.onAllNodesWithTag("splash_screen").fetchSemanticsNodes().isEmpty()
        }
        composeTestRule.mainClock.autoAdvance = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_splash_card").assertIsDisplayed()

        // Test Reset to Default dialog
        composeTestRule.onNodeWithTag("reset_splash_settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_reset_splash_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_celebration_card"))
        composeTestRule.onNodeWithTag("settings_confetti_switch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("slider_confetti_intensity").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_liquid_glass"))
        composeTestRule.onNodeWithTag("settings_liquid_glass").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("live_preview_surface_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_preview_primary_button").assertIsDisplayed()
        // Test free 360-degree drag on Liquid Glass live preview button
        composeTestRule.onNodeWithTag("live_preview_primary_button").performTouchInput {
            down(center)
            moveBy(Offset(-120f, -120f))
            moveBy(Offset(240f, 160f))
            up()
        }
        composeTestRule.waitForIdle()

        // Scroll down to Section C: Page Indicator Liquid Glass live preview & 6 sliders
        composeTestRule.onNodeWithTag("liquid_glass_settings_list")
            .performScrollToNode(hasTestTag("live_indicator_preview_card"))
        composeTestRule.onNodeWithTag("live_indicator_preview_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_preview_indicator_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ind_preview_tab_2").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("liquid_glass_settings_list")
            .performScrollToNode(hasTestTag("indicator_glass_editor_card"))
        composeTestRule.onNodeWithTag("indicator_glass_enabled_switch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("indicator_glass_transparency_slider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("indicator_glass_blur_slider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("indicator_glass_refraction_slider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("indicator_glass_reflection_slider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("indicator_glass_depth_slider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("indicator_glass_border_slider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("indicator_glass_reset_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("glass_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_back_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_total_balance_value").assertIsDisplayed()

        // 7. Verify onboarding completion, profile persistence & PIN verification
        val app = ApplicationProvider.getApplicationContext<KosKuApplication>()
        val profile = runBlocking { app.preferencesRepository.userProfileFlow.first() }
        assertTrue(profile.onboardingCompleted)
        assertEquals("Rizky", profile.name)
        assertEquals(20, profile.age)

        runBlocking {
            app.preferencesRepository.setPin("1234")
            assertTrue(app.preferencesRepository.isPinEnabledFlow.first())
            assertTrue(app.preferencesRepository.verifyPin("1234"))
            assertFalse(app.preferencesRepository.verifyPin("0000"))
        }
    }
}
