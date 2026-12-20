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

  val pointValue: Int
    get() = number

  val isSpecial: Boolean
    get() = number in SPECIAL_NUMBERS

  companion object {
    val NAIJA_NUMBERS = listOf(1, 2, 3, 4, 5, 7, 8, 10, 11, 12, 13, 14)
    val SPECIAL_NUMBERS = setOf(1, 2, 5, 8, 14, 20)

    fun countHandPoints(cards: List<WhotCard>): Int = cards.sumOf { it.pointValue }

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

object FunModeCoins {
  const val STARTING_COINS = 500
  const val WIN_REWARD = 50
  const val DRAW_REWARD = 20
  const val LOSS_REWARD = 0
  const val REWARDED_AD_COINS = 100

  fun rewardForResult(result: MatchResult): Int = when (result) {
    MatchResult.PLAYER_WIN -> WIN_REWARD
    MatchResult.DRAW -> DRAW_REWARD
    MatchResult.HOUSE_WIN -> LOSS_REWARD
  }
}

data class PlayerStats(
  val wins: Int = 0,
  val games: Int = 0,
  val coins: Int = FunModeCoins.STARTING_COINS,
)

data class LeaderboardPlayer(
  val rankLabel: String,
  val name: String,
  val wins: Int,
  val isCurrentUser: Boolean = false,
)

enum class MatchResult {
  PLAYER_WIN,
  HOUSE_WIN,
  DRAW,
}
