package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.ui.i18n.EnglishStrings
import com.example.ui.i18n.IndonesianStrings
import com.example.ui.theme.AppLanguage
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
class KosKuV6GlobalUiFixTest {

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
            app.preferencesRepository.setShowSplashScreen(false)
            app.preferencesRepository.setAnimationsEnabled(true)
            app.preferencesRepository.clearPin()
            app.preferencesRepository.resetAllGlass()
        }
    }

    @After
    fun tearDown() {
        runBlocking {
            app.preferencesRepository.setOnboardingCompleted(false)
            app.preferencesRepository.saveUserProfile("", 0)
            app.preferencesRepository.setLanguage(AppLanguage.INDONESIAN)
            app.preferencesRepository.resetSplashSettings()
            app.preferencesRepository.setAnimationsEnabled(true)
            app.preferencesRepository.clearPin()
            app.preferencesRepository.resetAllGlass()
        }
    }

    @Test
    fun `profile name placeholder removes Rizky and onboarding starts empty`() {
        val idStrings = IndonesianStrings
        val enStrings = EnglishStrings
        assertEquals("Masukkan nama kamu", idStrings.userNamePlaceholder)
        assertEquals("Enter your name", enStrings.userNamePlaceholder)
        assertFalse(idStrings.userNamePlaceholder.contains("Rizky", ignoreCase = true))
        assertFalse(enStrings.userNamePlaceholder.contains("Rizky", ignoreCase = true))

        ActivityScenario.launch(MainActivity::class.java).use {
            composeTestRule.waitUntil(timeoutMillis = 8_000L) {
                composeTestRule.onAllNodesWithTag("onboarding_start_button").fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("onboarding_start_button").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("onboarding_name_input").assertIsDisplayed()
            composeTestRule.onNodeWithTag("onboarding_name_input").performClick()
            composeTestRule.waitForIdle()
            assertEquals(0, composeTestRule.onAllNodesWithText("Rizky", substring = true, ignoreCase = true, useUnmergedTree = true).fetchSemanticsNodes().size)
            assertTrue(
                composeTestRule.onAllNodesWithText("Masukkan nama kamu", substring = false, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
            )
        }
    }

    @Test
    fun `calendar 5 second long press is removed while date tap continues working`() {
        runBlocking {
            app.preferencesRepository.saveUserProfile("Alya", 21)
            app.preferencesRepository.setOnboardingCompleted(true)
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            composeTestRule.waitUntil(timeoutMillis = 8_000L) {
                composeTestRule.onAllNodesWithTag("nav_calendar").fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("nav_calendar").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("calendar_grid_card").assertIsDisplayed()
            assertEquals(0, composeTestRule.onAllNodesWithText("5 detik", substring = true, ignoreCase = true).fetchSemanticsNodes().size)

            // Normal tap selects date and updates daily summary card
            composeTestRule.onNodeWithTag("calendar_day_15").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("calendar_selected_day_summary").assertIsDisplayed()

            // Holding a date cell >5 seconds must NOT trigger hold progress or 5s popup
            composeTestRule.onNodeWithTag("calendar_day_15").performTouchInput {
                down(center)
            }
            composeTestRule.mainClock.advanceTimeBy(5_600L)
            composeTestRule.waitForIdle()
            assertEquals(0, composeTestRule.onAllNodesWithTag("calendar_hold_progress_label").fetchSemanticsNodes().size)
            assertEquals(0, composeTestRule.onAllNodesWithTag("calendar_5sec_popup_content").fetchSemanticsNodes().size)
            composeTestRule.onNodeWithTag("calendar_day_15").performTouchInput {
                up()
            }
            composeTestRule.waitForIdle()
            assertEquals(0, composeTestRule.onAllNodesWithTag("calendar_5sec_popup_content").fetchSemanticsNodes().size)
        }
    }

    @Test
    fun `transaction bottom sheet and glass dialog play spring exit animation before unmounting`() {
        runBlocking {
            app.preferencesRepository.saveUserProfile("Alya", 21)
            app.preferencesRepository.setOnboardingCompleted(true)
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            composeTestRule.waitUntil(timeoutMillis = 8_000L) {
                composeTestRule.onAllNodesWithTag("global_add_tx_fab").fetchSemanticsNodes().isNotEmpty()
            }

            // 1. Open TransactionFormSheet and verify spring exit stays mounted briefly before disappearing
            composeTestRule.onNodeWithTag("global_add_tx_fab").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("tx_amount_input").assertIsDisplayed()
            composeTestRule.onNodeWithTag("modal_close_button").assertIsDisplayed()

            composeTestRule.mainClock.autoAdvance = false
            composeTestRule.onNodeWithTag("modal_close_button").performClick()
            composeTestRule.mainClock.advanceTimeBy(50L)
            assertTrue(
                "Sheet should remain mounted mid-exit while spring bounce exit animation runs",
                composeTestRule.onAllNodesWithTag("tx_amount_input").fetchSemanticsNodes().isNotEmpty(),
            )
            composeTestRule.mainClock.advanceTimeBy(500L)
            composeTestRule.mainClock.autoAdvance = true
            composeTestRule.waitForIdle()
            assertEquals(0, composeTestRule.onAllNodesWithTag("tx_amount_input").fetchSemanticsNodes().size)

            // 2. Open Profile Edit GlassDialog and verify smooth spring exit before unmounting
            composeTestRule.onNodeWithTag("nav_profile").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("edit_profile_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("profile_edit_name_input").assertIsDisplayed()

            composeTestRule.mainClock.autoAdvance = false
            composeTestRule.onNodeWithTag("modal_close_button").performClick()
            composeTestRule.mainClock.advanceTimeBy(50L)
            assertTrue(
                "Dialog should remain mounted mid-exit while spring bounce exit animation runs",
                composeTestRule.onAllNodesWithTag("profile_edit_name_input").fetchSemanticsNodes().isNotEmpty(),
            )
            composeTestRule.mainClock.advanceTimeBy(500L)
            composeTestRule.mainClock.autoAdvance = true
            composeTestRule.waitForIdle()
            assertEquals(0, composeTestRule.onAllNodesWithTag("profile_edit_name_input").fetchSemanticsNodes().size)
        }
    }
}
