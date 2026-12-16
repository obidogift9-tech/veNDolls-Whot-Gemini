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

data class PlayerStats(
  val wins: Int = 0,
  val games: Int = 0,
  val balance: Int = 0,
  val ownerEarnings: Int = 0,
)

data class UserAccount(
  val fullName: String,
  val phone: String,
  val pinHash: String,
  val playerId: String,
  val wins: Int = 0,
  val games: Int = 0,
  val balance: Int = 0,
  val ownerEarnings: Int = 0,
  val verifiedRefs: Set<String> = emptySet(),
)

data class AuthState(
  val isLoaded: Boolean = false,
  val hasRegisteredAccount: Boolean = false,
  val isLoggedIn: Boolean = false,
  val currentAccount: UserAccount? = null,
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

enum class MatchResult {
  PLAYER_WIN,
  HOUSE_WIN,
  DRAW,
}

data class MatchSettlement(
  val pot: Int,
  val playerPayout: Int,
  val ownerEarningsAdded: Int,
  val nextBalance: Int,
  val nextOwnerEarnings: Int,
) {
  companion object {
    fun calculate(
      currentBalance: Int,
      currentOwnerEarnings: Int,
      stake: Int,
      result: MatchResult,
    ): MatchSettlement {
      if (stake <= 0) {
        return MatchSettlement(
          pot = 0,
          playerPayout = 0,
          ownerEarningsAdded = 0,
          nextBalance = currentBalance,
          nextOwnerEarnings = currentOwnerEarnings,
        )
      }
      val pot = stake * 2
      return when (result) {
        MatchResult.PLAYER_WIN -> {
          val ownerShare = (pot * 0.1).toInt()
          val playerGets = pot - ownerShare
          val balAfterStake = (currentBalance - stake).coerceAtLeast(0)
          MatchSettlement(
            pot = pot,
            playerPayout = playerGets,
            ownerEarningsAdded = ownerShare,
            nextBalance = balAfterStake + playerGets,
            nextOwnerEarnings = currentOwnerEarnings + ownerShare,
          )
        }
        MatchResult.HOUSE_WIN -> {
          val balAfterStake = (currentBalance - stake).coerceAtLeast(0)
          MatchSettlement(
            pot = pot,
            playerPayout = 0,
            ownerEarningsAdded = pot,
            nextBalance = balAfterStake,
            nextOwnerEarnings = currentOwnerEarnings + pot,
          )
        }
        MatchResult.DRAW -> {
          MatchSettlement(
            pot = pot,
            playerPayout = stake,
            ownerEarningsAdded = 0,
            nextBalance = currentBalance,
            nextOwnerEarnings = currentOwnerEarnings,
          )
        }
      }
    }
  }
}
