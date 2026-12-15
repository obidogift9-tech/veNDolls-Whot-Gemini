package com.example.model

enum class WhotShape(val displayName: String) {
  CIRCLE("CIRCLE"),
  TRIANGLE("TRIANGLE"),
  CROSS("CROSS"),
  STAR("STAR"),
  SQUARE("SQUARE"),
  WHOT("WHOT");

  companion object {
    val playableShapes: List<WhotShape> = listOf(CIRCLE, TRIANGLE, CROSS, STAR, SQUARE)
  }
}

data class WhotCard(
  val number: Int,
  val shape: WhotShape,
  val instanceId: Int = 0,
) {
  val label: String
    get() = if (number == 20) "WHOT 20" else "$number ${shape.displayName}"

  val isSpecial: Boolean
    get() = number in SPECIAL_NUMBERS

  companion object {
    val NAIJA_NUMBERS = listOf(1, 2, 3, 4, 5, 7, 8, 10, 11, 12, 13, 14)
    val SPECIAL_NUMBERS = setOf(1, 2, 5, 8, 14, 20)

    fun createNaijaDeck(): List<WhotCard> {
      val cards = mutableListOf<WhotCard>()
      var idCounter = 0
      for (shape in WhotShape.playableShapes) {
        for (num in NAIJA_NUMBERS) {
          cards.add(WhotCard(number = num, shape = shape, instanceId = idCounter++))
        }
      }
      repeat(4) {
        cards.add(WhotCard(number = 20, shape = WhotShape.WHOT, instanceId = idCounter++))
      }
      return cards
    }
  }
}

data class PlayerStats(
  val wins: Int = 0,
  val games: Int = 0,
  val balance: Int = 0,
  val ownerEarnings: Int = 0,
)

data class StakeTier(
  val amount: Int,
) {
  val pot: Int get() = amount * 2
  val ownerCommission: Int get() = (pot * 0.1).toInt()
  val winnerPayout: Int get() = (pot * 0.9).toInt()
  val isFree: Boolean get() = amount == 0
}

data class LeaderboardPlayer(
  val rankLabel: String,
  val name: String,
  val wins: Int,
  val isCurrentUser: Boolean = false,
)
