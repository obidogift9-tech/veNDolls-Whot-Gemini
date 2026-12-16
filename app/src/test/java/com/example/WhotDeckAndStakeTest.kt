package com.example

import com.example.model.MatchResult
import com.example.model.MatchSettlement
import com.example.model.StakeTier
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
  fun stakeTierCommissionIsExactly10Percent() {
    val tier100 = StakeTier(100)
    assertEquals(200, tier100.pot)
    assertEquals(20, tier100.ownerCommission)
    assertEquals(180, tier100.winnerPayout)

    val tier500 = StakeTier(500)
    assertEquals(1000, tier500.pot)
    assertEquals(100, tier500.ownerCommission)
    assertEquals(900, tier500.winnerPayout)
  }

  @Test
  fun matchSettlementDistributesPotCorrectlyForWinHouseAndDraw() {
    // Player wins ₦100 stake: Pot = ₦200, Player gets ₦180 (90%), Owner gets ₦20 (10%)
    val playerWin = MatchSettlement.calculate(
      currentBalance = 500,
      currentOwnerEarnings = 50,
      stake = 100,
      result = MatchResult.PLAYER_WIN,
    )
    assertEquals(200, playerWin.pot)
    assertEquals(180, playerWin.playerPayout)
    assertEquals(20, playerWin.ownerEarningsAdded)
    assertEquals(580, playerWin.nextBalance)
    assertEquals(70, playerWin.nextOwnerEarnings)

    // House (Computer) wins ₦100 stake: Pot = ₦200, 100% goes to Owner Earnings
    val houseWin = MatchSettlement.calculate(
      currentBalance = 500,
      currentOwnerEarnings = 50,
      stake = 100,
      result = MatchResult.HOUSE_WIN,
    )
    assertEquals(200, houseWin.pot)
    assertEquals(0, houseWin.playerPayout)
    assertEquals(200, houseWin.ownerEarningsAdded)
    assertEquals(400, houseWin.nextBalance)
    assertEquals(250, houseWin.nextOwnerEarnings)

    // Draw ₦100 stake: Stake returned to Player, 0 Owner Earnings
    val draw = MatchSettlement.calculate(
      currentBalance = 500,
      currentOwnerEarnings = 50,
      stake = 100,
      result = MatchResult.DRAW,
    )
    assertEquals(200, draw.pot)
    assertEquals(100, draw.playerPayout)
    assertEquals(0, draw.ownerEarningsAdded)
    assertEquals(500, draw.nextBalance)
    assertEquals(50, draw.nextOwnerEarnings)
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
