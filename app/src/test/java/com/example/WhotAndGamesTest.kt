package com.example

import com.example.ads.WhotAdManager
import com.example.model.ClassicLudoRules
import com.example.model.DailyChallengeCatalog
import com.example.model.FunModeCoins
import com.example.model.HubStats
import com.example.model.HustleContent
import com.example.model.HustleUpgrade
import com.example.model.LudoColor
import com.example.model.LudoRules
import com.example.model.MatchResult
import com.example.model.NaijaCityWorld
import com.example.model.PenaltyTournamentLevel
import com.example.model.WhotCard
import com.example.model.WhotShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WhotAndGamesTest {

  @Test
  fun naijaDeckHasExact64CardsWithout6Or9() {
    val deck = WhotCard.createNaijaDeck()
    assertEquals(64, deck.size)
    assertFalse(deck.any { it.number == 6 || it.number == 9 })
    assertEquals(4, deck.count { it.number == 20 && it.shape == WhotShape.WHOT })
    for (shape in WhotShape.playableShapes) {
      val nums = deck.filter { it.shape == shape }.map { it.number }.sorted()
      assertEquals(listOf(1, 2, 3, 4, 5, 7, 8, 10, 11, 12, 13, 14), nums)
    }
  }

  @Test
  fun funModeVirtualCoinRewardsMatchRules() {
    assertEquals(500, FunModeCoins.STARTING_COINS)
    assertEquals(50, FunModeCoins.rewardForResult(MatchResult.PLAYER_WIN))
    assertEquals(20, FunModeCoins.rewardForResult(MatchResult.DRAW))
    assertEquals(0, FunModeCoins.rewardForResult(MatchResult.HOUSE_WIN))
    assertEquals(100, FunModeCoins.REWARDED_AD_COINS)
  }

  @Test
  fun adUnitIdsMatchConfiguredLiveIdsExactly() {
    assertEquals("ca-app-pub-2915550937953858~5512696333", WhotAdManager.APP_ID)
    assertEquals("ca-app-pub-2915550937953858/9738203182", WhotAdManager.BANNER_HOME_AD_UNIT_ID)
    assertEquals("ca-app-pub-2915550937953858/7850406442", WhotAdManager.INTERSTITIAL_GAME_OVER_AD_UNIT_ID)
    assertEquals("ca-app-pub-2915550937953858/3283962127", WhotAdManager.REWARDED_COINS_AD_UNIT_ID)
  }

  @Test
  fun ludoRulesHandleBaseExitExactHomeAndCaptures() {
    assertFalse(LudoRules.canMoveToken(-1, 4))
    assertTrue(LudoRules.canMoveToken(-1, 6))
    assertEquals(0, LudoRules.nextProgress(-1, 6))

    assertTrue(LudoRules.canMoveToken(29, 2))
    assertFalse(LudoRules.canMoveToken(29, 3))
    assertEquals(LudoRules.FINISH_PROGRESS, LudoRules.nextProgress(29, 2))

    assertTrue(
      LudoRules.didCaptureOpponent(
        moverNewProgress = 16,
        moverStartOffset = LudoRules.PLAYER_START_OFFSET,
        opponentProgress = 2,
        opponentStartOffset = LudoRules.COMPUTER_START_OFFSET,
      )
    )
    assertFalse(
      LudoRules.didCaptureOpponent(
        moverNewProgress = 14,
        moverStartOffset = LudoRules.PLAYER_START_OFFSET,
        opponentProgress = 0,
        opponentStartOffset = LudoRules.COMPUTER_START_OFFSET,
      )
    )
  }

  @Test
  fun dailyChallengesAndHustleUpgradesWork() {
    val challenges = DailyChallengeCatalog.challengesForDate("20261219", emptySet())
    assertEquals(3, challenges.size)

    val starter = HubStats(hustleLevel = 1)
    assertEquals(8, starter.tapCoinValue)

    val upgraded = starter.copy(hustleShopOwned = true, hustleBikeOwned = true, hustleLevel = 2)
    assertEquals(8 + HustleUpgrade.SHOP.tapBonus + HustleUpgrade.BIKE.tapBonus + 2, upgraded.tapCoinValue)
  }

  @Test
  fun countHandPointsCalculatesNumberSpecialAndWhot20Values() {
    val hand = listOf(
      WhotCard(number = 4, shape = WhotShape.CIRCLE),
      WhotCard(number = 10, shape = WhotShape.TRIANGLE),
      WhotCard(number = 2, shape = WhotShape.CROSS),
      WhotCard(number = 5, shape = WhotShape.STAR),
      WhotCard(number = 1, shape = WhotShape.SQUARE),
      WhotCard(number = 8, shape = WhotShape.CIRCLE),
      WhotCard(number = 14, shape = WhotShape.STAR),
      WhotCard(number = 20, shape = WhotShape.WHOT),
    )
    assertEquals(64, WhotCard.countHandPoints(hand))
    assertEquals(0, WhotCard.countHandPoints(emptyList()))
  }

  @Test
  fun classicFullLudoHas52Track8SafeSquaresAndExact56Finish() {
    assertEquals(52, ClassicLudoRules.OUTER_COORDS_52.size)
    assertEquals(8, ClassicLudoRules.SAFE_GLOBAL_INDICES.size)
    assertEquals(56, ClassicLudoRules.FINISH_PROGRESS)
    assertFalse(ClassicLudoRules.canMoveToken(-1, 5))
    assertTrue(ClassicLudoRules.canMoveToken(-1, 6))
    assertEquals(0, ClassicLudoRules.nextProgress(-1, 6))
    assertTrue(ClassicLudoRules.canMoveToken(53, 3))
    assertFalse(ClassicLudoRules.canMoveToken(53, 4))
    assertEquals(56, ClassicLudoRules.nextProgress(53, 3))
    // Capture outside safe square: Green start=13, Blue start=39 -> Green prog 29 = global 42, Blue prog 3 = global 42
    assertTrue(ClassicLudoRules.didCaptureOpponent(29, LudoColor.GREEN, 3, LudoColor.BLUE))
    // Safe square cannot be captured: Blue start global 39 (Green prog 26)
    assertFalse(ClassicLudoRules.didCaptureOpponent(26, LudoColor.GREEN, 0, LudoColor.BLUE))
  }

  @Test
  fun hustleCityAndPenaltyTournamentsMatchRequiredStructure() {
    assertEquals(9, NaijaCityWorld.buildings.size)
    assertEquals(
      listOf(
        "Beginner",
        "Street Hustler",
        "Small Business Owner",
        "Entrepreneur",
        "Business Tycoon",
        "Naija Millionaire",
      ),
      HustleContent.levelTitles,
    )
    assertEquals(5, PenaltyTournamentLevel.entries.size)
    assertEquals("World Final", PenaltyTournamentLevel.WORLD_FINAL.displayName)
    assertTrue(PenaltyTournamentLevel.WORLD_FINAL.keeperSmartSaveChance > PenaltyTournamentLevel.STREET.keeperSmartSaveChance)
  }

  @Test
  fun hustleUpgradedScreensHaveRequiredPresetsVehiclesDistrictsAndSpelling() {
    assertEquals(4, com.example.model.HustleCharacterPreset.entries.size)
    assertEquals(6, com.example.model.HustleVehicleId.entries.size)
    assertEquals(8, com.example.model.HustleDistrict.entries.size)
    assertEquals("Victoria Island", com.example.model.HustleDistrict.VICTORIA_ISLAND.displayName)
    assertFalse(com.example.model.HustleDistrict.entries.any { it.displayName.contains("Victorio", ignoreCase = true) })
    assertEquals(4, com.example.model.HustleHouseTier.entries.size)
    assertEquals("Nigerian Millionaire", NaijaCityWorld.titleForLevel(6))
  }
}
