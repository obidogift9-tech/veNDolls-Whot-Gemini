package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainLaunchSmokeTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun splashAndAllFiveGamesOpenWithoutCrashing() {
    composeRule.onNodeWithTag("splash_screen").assertIsDisplayed()
    composeRule.onNodeWithTag("splash_screen").performClick()
    composeRule.waitForIdle()

    // Home 5-games menu
    composeRule.onNodeWithTag("vendolls_big_brand").assertIsDisplayed()
    composeRule.onNodeWithTag("daily_challenge_card").performScrollTo().assertIsDisplayed()

    // Verify all 5 game cards render
    listOf(
      "game_card_whot",
      "game_card_hustle",
      "game_card_bus_run",
      "game_card_penalty",
      "game_card_ludo",
    ).forEach { tag ->
      composeRule.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
    }

    // Open Whot
    composeRule.onNodeWithTag("game_card_whot").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()

    // Open Hustle 2D City Life
    composeRule.onNodeWithTag("game_card_hustle").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("hustle_start_city_button").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("hustle_city_canvas").assertIsDisplayed()
    composeRule.onNodeWithTag("hustle_joystick").assertIsDisplayed()
    composeRule.onNodeWithTag("hustle_map_button").assertIsDisplayed()
    composeRule.onNodeWithTag("hustle_interact_button").assertIsDisplayed()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()

    // Open Bus Run
    composeRule.onNodeWithTag("game_card_bus_run").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("bus_run_canvas").assertIsDisplayed()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()

    // Open Penalty Football
    composeRule.onNodeWithTag("game_card_penalty").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("penalty_pitch").assertIsDisplayed()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()

    // Open Naija Ludo
    composeRule.onNodeWithTag("game_card_ludo").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("ludo_board").assertIsDisplayed()
    composeRule.onNodeWithTag("ludo_roll_button").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()

    // Open Leaderboard & Rules & Privacy
    composeRule.onNodeWithTag("leaderboard_button").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("rules_button").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("privacy_button").performScrollTo().performClick()
    composeRule.waitForIdle()
  }
}
