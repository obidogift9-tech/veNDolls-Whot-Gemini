package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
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

  private fun scrollHomeTo(tag: String) {
    composeRule.onNodeWithTag("home_scroll_list")
      .performScrollToNode(hasTestTag(tag))
  }

  @Test
  fun splashAndAllFiveGamesOpenWithoutCrashing() {
    composeRule.onNodeWithTag("splash_screen").assertIsDisplayed()
    composeRule.onNodeWithTag("splash_screen").performClick()
    composeRule.waitForIdle()

    // Home 5-games menu
    composeRule.onNodeWithTag("vendolls_big_brand").assertIsDisplayed()
    scrollHomeTo("daily_challenge_card")
    composeRule.onNodeWithTag("daily_challenge_card").assertIsDisplayed()

    // Verify all 5 game cards and PLAY buttons are reachable by scrolling
    listOf(
      "game_card_whot",
      "game_card_hustle",
      "game_card_bus_run",
      "game_card_penalty",
      "game_card_ludo",
    ).forEach { tag ->
      scrollHomeTo(tag)
      composeRule.onNodeWithTag(tag).assertIsDisplayed()
      scrollHomeTo("${tag}_play_button")
      composeRule.onNodeWithTag("${tag}_play_button").assertIsDisplayed()
    }

    // Open Whot via PLAY button
    scrollHomeTo("game_card_whot_play_button")
    composeRule.onNodeWithTag("game_card_whot_play_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()

    // Open Hustle 2D City Life via PLAY button -> Main Menu (New Game, Continue, Settings)
    scrollHomeTo("game_card_hustle_play_button")
    composeRule.onNodeWithTag("game_card_hustle_play_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("hustle_menu_new_game_button").assertIsDisplayed()
    composeRule.onNodeWithTag("hustle_menu_settings_button").assertIsDisplayed()
    composeRule.onNodeWithTag("hustle_menu_continue_button").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("hustle_start_city_button").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("hustle_city_canvas").assertIsDisplayed()
    composeRule.onNodeWithTag("hustle_joystick").assertIsDisplayed()
    composeRule.onNodeWithTag("hustle_map_button").assertIsDisplayed()
    composeRule.onNodeWithTag("hustle_interact_button").assertIsDisplayed()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("hustle_menu_continue_button").assertIsDisplayed()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()

    // Open Bus Run via PLAY button
    scrollHomeTo("game_card_bus_run_play_button")
    composeRule.onNodeWithTag("game_card_bus_run_play_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("bus_run_canvas").assertIsDisplayed()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()

    // Open Penalty Football via PLAY button
    scrollHomeTo("game_card_penalty_play_button")
    composeRule.onNodeWithTag("game_card_penalty_play_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("penalty_pitch").assertIsDisplayed()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()

    // Open Naija Ludo via PLAY button
    scrollHomeTo("game_card_ludo_play_button")
    composeRule.onNodeWithTag("game_card_ludo_play_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("ludo_board").assertIsDisplayed()
    composeRule.onNodeWithTag("ludo_roll_button").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()

    // Open Leaderboard & Rules & Privacy
    scrollHomeTo("leaderboard_button")
    composeRule.onNodeWithTag("leaderboard_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()

    scrollHomeTo("rules_button")
    composeRule.onNodeWithTag("rules_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("top_bar_back_button").performClick()
    composeRule.waitForIdle()

    scrollHomeTo("privacy_button")
    composeRule.onNodeWithTag("privacy_button").performClick()
    composeRule.waitForIdle()
  }
}
