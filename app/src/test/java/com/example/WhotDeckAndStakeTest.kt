package com.example

import com.example.ads.WhotAdManager
import com.example.model.FunModeCoins
import com.example.model.MatchResult
import com.example.model.WhotCard
import com.example.model.WhotShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class WhotDeckAndStakeTest {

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
  fun countHandPointsCalculatesNumberSpecialAndWhot20Values() {
    val hand = listOf(
      WhotCard(number = 4, shape = WhotShape.CIRCLE),   // 4
      WhotCard(number = 10, shape = WhotShape.TRIANGLE), // 10
      WhotCard(number = 2, shape = WhotShape.CROSS),    // Pick Two = 2
      WhotCard(number = 5, shape = WhotShape.STAR),     // Pick Three = 5
      WhotCard(number = 1, shape = WhotShape.SQUARE),   // Hold On = 1
      WhotCard(number = 8, shape = WhotShape.CIRCLE),   // Suspension = 8
      WhotCard(number = 14, shape = WhotShape.STAR),    // General Market = 14
      WhotCard(number = 20, shape = WhotShape.WHOT),    // Whot 20 = 20
    )
    assertEquals(64, WhotCard.countHandPoints(hand))
    assertEquals(0, WhotCard.countHandPoints(emptyList()))
  }
}
