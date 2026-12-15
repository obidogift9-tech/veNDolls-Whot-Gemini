package com.example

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
}
