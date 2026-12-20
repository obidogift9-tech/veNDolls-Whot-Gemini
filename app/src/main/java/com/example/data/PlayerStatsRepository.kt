package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AvatarGender
import com.example.model.DailyChallengeCatalog
import com.example.model.FunModeCoins
import com.example.model.GameId
import com.example.model.HairStyle
import com.example.model.HubStats
import com.example.model.HustleAvatarConfig
import com.example.model.HustleContent
import com.example.model.HustleProperty
import com.example.model.HustleUpgrade
import com.example.model.LudoColor
import com.example.model.MatchResult
import com.example.model.OutfitColor
import com.example.model.PenaltyTournamentLevel
import com.example.model.PlayerStats
import com.example.model.SkinTone
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.whotDataStore: DataStore<Preferences> by preferencesDataStore(name = "vendolls_whot_fun_prefs")

data class DailyBonusOutcome(
  val updatedStats: HubStats,
  val bonusCoinsAwarded: Int,
)

class PlayerStatsRepository(private val context: Context) {

  private object Keys {
    val WINS = intPreferencesKey("wins")
    val GAMES = intPreferencesKey("games")
    val COINS = intPreferencesKey("virtual_coins")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")

    val WHOT_WINS = intPreferencesKey("whot_wins")
    val BUS_BEST_SCORE = intPreferencesKey("bus_best_score")
    val PENALTY_BEST_GOALS = intPreferencesKey("penalty_best_goals")
    val PENALTY_BEST_LEVEL = intPreferencesKey("penalty_best_level")
    val PENALTY_TOTAL_GOALS = intPreferencesKey("penalty_total_goals")
    val LUDO_WINS = intPreferencesKey("ludo_wins")
    val LUDO_COLOR = stringPreferencesKey("ludo_color")

    val HUSTLE_LEVEL = intPreferencesKey("hustle_level")
    val HUSTLE_XP = intPreferencesKey("hustle_xp")
    val HUSTLE_HEALTH = intPreferencesKey("hustle_health")
    val HUSTLE_ENERGY = intPreferencesKey("hustle_energy")
    val HUSTLE_MISSIONS_DONE = intPreferencesKey("hustle_missions_done")
    val HUSTLE_SHOP_LEVEL = intPreferencesKey("hustle_shop_level")
    val HUSTLE_ROOM = booleanPreferencesKey("hustle_owned_room")
    val HUSTLE_SHOP = booleanPreferencesKey("hustle_owned_shop")
    val HUSTLE_BIKE = booleanPreferencesKey("hustle_owned_bike")
    val HUSTLE_DANFO = booleanPreferencesKey("hustle_owned_danfo")
    val HUSTLE_CAR = booleanPreferencesKey("hustle_owned_car")
    val HUSTLE_HOUSE = booleanPreferencesKey("hustle_owned_house")

    val HUSTLE_AVATAR_GENDER = stringPreferencesKey("hustle_avatar_gender")
    val HUSTLE_SKIN_TONE = stringPreferencesKey("hustle_skin_tone")
    val HUSTLE_HAIR_STYLE = stringPreferencesKey("hustle_hair_style")
    val HUSTLE_OUTFIT_COLOR = stringPreferencesKey("hustle_outfit_color")
    val HUSTLE_AVATAR_CONFIGURED = booleanPreferencesKey("hustle_avatar_configured")

    val DAILY_DATE = stringPreferencesKey("daily_date")
    val DAILY_COMPLETED = stringSetPreferencesKey("daily_completed_games")
  }

  val soundEnabledFlow: Flow<Boolean> = context.whotDataStore.data.map { prefs ->
    prefs[Keys.SOUND_ENABLED] ?: true
  }

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.whotDataStore.edit { prefs ->
      prefs[Keys.SOUND_ENABLED] = enabled
    }
  }

  val playerStatsFlow: Flow<PlayerStats> = context.whotDataStore.data.map { prefs ->
    PlayerStats(
      wins = prefs[Keys.WINS] ?: 0,
      games = prefs[Keys.GAMES] ?: 0,
      coins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS,
    )
  }

  val hubStatsFlow: Flow<HubStats> = context.whotDataStore.data.map { prefs ->
    readHubStats(prefs)
  }

  suspend fun addRewardCoins(amount: Int): Int {
    if (amount <= 0) return FunModeCoins.STARTING_COINS
    var updatedCoins = FunModeCoins.STARTING_COINS
    context.whotDataStore.edit { prefs ->
      val currentCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS
      val nextCoins = currentCoins + amount
      prefs[Keys.COINS] = nextCoins
      updatedCoins = nextCoins
    }
    return updatedCoins
  }

  suspend fun recordMatchResult(result: MatchResult): PlayerStats {
    var updated = PlayerStats()
    context.whotDataStore.edit { prefs ->
      val curWins = prefs[Keys.WINS] ?: 0
      val curWhotWins = prefs[Keys.WHOT_WINS] ?: curWins
      val curGames = prefs[Keys.GAMES] ?: 0
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS

      val nextWins = curWins + if (result == MatchResult.PLAYER_WIN) 1 else 0
      val nextWhotWins = curWhotWins + if (result == MatchResult.PLAYER_WIN) 1 else 0
      val nextGames = curGames + 1
      val coinsEarned = FunModeCoins.rewardForResult(result)
      val dailyBonus = maybeAwardDailyChallengeLocked(prefs, GameId.WHOT)
      val nextCoins = curCoins + coinsEarned + dailyBonus

      prefs[Keys.WINS] = nextWins
      prefs[Keys.WHOT_WINS] = nextWhotWins
      prefs[Keys.GAMES] = nextGames
      prefs[Keys.COINS] = nextCoins

      updated = PlayerStats(
        wins = nextWins,
        games = nextGames,
        coins = nextCoins,
      )
    }
    return updated
  }

  suspend fun recordHustleProgress(
    coinsDelta: Int,
    xpDelta: Int,
    shiftCompleted: Boolean = false,
  ): Pair<HubStats, Boolean> {
    var leveledUp = false
    var resultStats = HubStats()
    context.whotDataStore.edit { prefs ->
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS
      var curLevel = (prefs[Keys.HUSTLE_LEVEL] ?: 1).coerceAtLeast(1)
      var curXp = prefs[Keys.HUSTLE_XP] ?: 0
      curXp += xpDelta.coerceAtLeast(0)

      while (curXp >= HustleContent.xpNeededForLevel(curLevel)) {
        curXp -= HustleContent.xpNeededForLevel(curLevel)
        curLevel++
        leveledUp = true
      }

      var bonus = if (leveledUp) 30 else 0
      if (shiftCompleted || leveledUp) {
        prefs[Keys.GAMES] = (prefs[Keys.GAMES] ?: 0) + 1
        if (leveledUp) prefs[Keys.WINS] = (prefs[Keys.WINS] ?: 0) + 1
        bonus += maybeAwardDailyChallengeLocked(prefs, GameId.HUSTLE)
      }

      val nextCoins = (curCoins + coinsDelta + bonus).coerceAtLeast(0)
      prefs[Keys.COINS] = nextCoins
      prefs[Keys.HUSTLE_LEVEL] = curLevel
      prefs[Keys.HUSTLE_XP] = curXp
      resultStats = readHubStats(prefs)
    }
    return resultStats to leveledUp
  }

  suspend fun buyHustleUpgrade(upgrade: HustleUpgrade): Boolean {
    var bought = false
    context.whotDataStore.edit { prefs ->
      val owned = when (upgrade) {
        HustleUpgrade.SHOP -> prefs[Keys.HUSTLE_SHOP] ?: false
        HustleUpgrade.BIKE -> prefs[Keys.HUSTLE_BIKE] ?: false
        HustleUpgrade.CAR -> prefs[Keys.HUSTLE_CAR] ?: false
        HustleUpgrade.HOUSE -> prefs[Keys.HUSTLE_HOUSE] ?: false
      }
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS
      if (!owned && curCoins >= upgrade.cost) {
        prefs[Keys.COINS] = curCoins - upgrade.cost
        when (upgrade) {
          HustleUpgrade.SHOP -> prefs[Keys.HUSTLE_SHOP] = true
          HustleUpgrade.BIKE -> prefs[Keys.HUSTLE_BIKE] = true
          HustleUpgrade.CAR -> prefs[Keys.HUSTLE_CAR] = true
          HustleUpgrade.HOUSE -> prefs[Keys.HUSTLE_HOUSE] = true
        }
        var curLevel = (prefs[Keys.HUSTLE_LEVEL] ?: 1).coerceAtLeast(1)
        var curXp = (prefs[Keys.HUSTLE_XP] ?: 0) + upgrade.xpBonus
        while (curXp >= HustleContent.xpNeededForLevel(curLevel)) {
          curXp -= HustleContent.xpNeededForLevel(curLevel)
          curLevel++
        }
        prefs[Keys.HUSTLE_LEVEL] = curLevel
        prefs[Keys.HUSTLE_XP] = curXp
        bought = true
      }
    }
    return bought
  }

  suspend fun saveHustleAvatar(config: HustleAvatarConfig) {
    context.whotDataStore.edit { prefs ->
      prefs[Keys.HUSTLE_AVATAR_GENDER] = config.gender.name
      prefs[Keys.HUSTLE_SKIN_TONE] = config.skinTone.name
      prefs[Keys.HUSTLE_HAIR_STYLE] = config.hairStyle.name
      prefs[Keys.HUSTLE_OUTFIT_COLOR] = config.outfitColor.name
      prefs[Keys.HUSTLE_AVATAR_CONFIGURED] = true
    }
  }

  suspend fun updateHustleVitalsAndCoins(
    coinsDelta: Int = 0,
    xpDelta: Int = 0,
    healthDelta: Int = 0,
    energyDelta: Int = 0,
    missionCompleted: Boolean = false,
  ): Pair<HubStats, Boolean> {
    var leveledUp = false
    var resultStats = HubStats()
    context.whotDataStore.edit { prefs ->
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS
      val curHealth = prefs[Keys.HUSTLE_HEALTH] ?: 100
      val curEnergy = prefs[Keys.HUSTLE_ENERGY] ?: 100
      var curLevel = (prefs[Keys.HUSTLE_LEVEL] ?: 1).coerceIn(1, 6)
      var curXp = (prefs[Keys.HUSTLE_XP] ?: 0) + xpDelta.coerceAtLeast(0)

      while (curLevel < 6 && curXp >= HustleContent.xpNeededForLevel(curLevel)) {
        curXp -= HustleContent.xpNeededForLevel(curLevel)
        curLevel++
        leveledUp = true
      }

      var bonus = if (leveledUp) 50 else 0
      if (missionCompleted) {
        prefs[Keys.HUSTLE_MISSIONS_DONE] = (prefs[Keys.HUSTLE_MISSIONS_DONE] ?: 0) + 1
        prefs[Keys.GAMES] = (prefs[Keys.GAMES] ?: 0) + 1
        bonus += maybeAwardDailyChallengeLocked(prefs, GameId.HUSTLE)
      }
      if (leveledUp) {
        prefs[Keys.WINS] = (prefs[Keys.WINS] ?: 0) + 1
      }

      prefs[Keys.COINS] = (curCoins + coinsDelta + bonus).coerceAtLeast(0)
      prefs[Keys.HUSTLE_HEALTH] = (curHealth + healthDelta).coerceIn(10, 100)
      prefs[Keys.HUSTLE_ENERGY] = (curEnergy + energyDelta).coerceIn(0, 100)
      prefs[Keys.HUSTLE_LEVEL] = curLevel
      prefs[Keys.HUSTLE_XP] = curXp
      resultStats = readHubStats(prefs)
    }
    return resultStats to leveledUp
  }

  suspend fun buyHustleProperty(property: HustleProperty): Boolean {
    var bought = false
    context.whotDataStore.edit { prefs ->
      val owned = when (property) {
        HustleProperty.ROOM -> prefs[Keys.HUSTLE_ROOM] ?: false
        HustleProperty.SHOP -> prefs[Keys.HUSTLE_SHOP] ?: false
        HustleProperty.BIKE -> prefs[Keys.HUSTLE_BIKE] ?: false
        HustleProperty.DANFO -> prefs[Keys.HUSTLE_DANFO] ?: false
        HustleProperty.CAR -> prefs[Keys.HUSTLE_CAR] ?: false
        HustleProperty.DUPLEX -> prefs[Keys.HUSTLE_HOUSE] ?: false
      }
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS
      if (!owned && curCoins >= property.cost) {
        prefs[Keys.COINS] = curCoins - property.cost
        when (property) {
          HustleProperty.ROOM -> prefs[Keys.HUSTLE_ROOM] = true
          HustleProperty.SHOP -> {
            prefs[Keys.HUSTLE_SHOP] = true
            if ((prefs[Keys.HUSTLE_SHOP_LEVEL] ?: 0) == 0) {
              prefs[Keys.HUSTLE_SHOP_LEVEL] = 1
            }
          }
          HustleProperty.BIKE -> prefs[Keys.HUSTLE_BIKE] = true
          HustleProperty.DANFO -> prefs[Keys.HUSTLE_DANFO] = true
          HustleProperty.CAR -> prefs[Keys.HUSTLE_CAR] = true
          HustleProperty.DUPLEX -> {
            prefs[Keys.HUSTLE_HOUSE] = true
            prefs[Keys.HUSTLE_HEALTH] = 100
            prefs[Keys.HUSTLE_ENERGY] = 100
          }
        }
        var curLevel = (prefs[Keys.HUSTLE_LEVEL] ?: 1).coerceIn(1, 6)
        var curXp = (prefs[Keys.HUSTLE_XP] ?: 0) + property.xpBonus
        while (curLevel < 6 && curXp >= HustleContent.xpNeededForLevel(curLevel)) {
          curXp -= HustleContent.xpNeededForLevel(curLevel)
          curLevel++
        }
        prefs[Keys.HUSTLE_LEVEL] = curLevel
        prefs[Keys.HUSTLE_XP] = curXp
        bought = true
      }
    }
    return bought
  }

  suspend fun upgradeHustleShop(): Boolean {
    var upgraded = false
    context.whotDataStore.edit { prefs ->
      val shopOwned = prefs[Keys.HUSTLE_SHOP] ?: false
      val curShopLevel = prefs[Keys.HUSTLE_SHOP_LEVEL] ?: 0
      val upgradeCost = 140 + curShopLevel * 90
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS
      if (shopOwned && curShopLevel < 5 && curCoins >= upgradeCost) {
        prefs[Keys.COINS] = curCoins - upgradeCost
        prefs[Keys.HUSTLE_SHOP_LEVEL] = curShopLevel + 1
        var curLevel = (prefs[Keys.HUSTLE_LEVEL] ?: 1).coerceIn(1, 6)
        var curXp = (prefs[Keys.HUSTLE_XP] ?: 0) + 40
        while (curLevel < 6 && curXp >= HustleContent.xpNeededForLevel(curLevel)) {
          curXp -= HustleContent.xpNeededForLevel(curLevel)
          curLevel++
        }
        prefs[Keys.HUSTLE_LEVEL] = curLevel
        prefs[Keys.HUSTLE_XP] = curXp
        upgraded = true
      }
    }
    return upgraded
  }

  suspend fun recordBusRunFinish(
    score: Int,
    coinsCollected: Int,
  ): DailyBonusOutcome {
    var outcome = DailyBonusOutcome(HubStats(), 0)
    context.whotDataStore.edit { prefs ->
      val curGames = prefs[Keys.GAMES] ?: 0
      val curWins = prefs[Keys.WINS] ?: 0
      val curBest = prefs[Keys.BUS_BEST_SCORE] ?: 0
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS

      val isNewBest = score > curBest
      if (isNewBest) prefs[Keys.BUS_BEST_SCORE] = score
      prefs[Keys.GAMES] = curGames + 1
      if (score >= 80) {
        prefs[Keys.WINS] = curWins + 1
      }

      val dailyBonus = if (score >= 80) {
        maybeAwardDailyChallengeLocked(prefs, GameId.BUS_RUN)
      } else {
        0
      }

      val nextCoins = curCoins + coinsCollected.coerceAtLeast(0) + dailyBonus
      prefs[Keys.COINS] = nextCoins
      outcome = DailyBonusOutcome(readHubStats(prefs), dailyBonus)
    }
    return outcome
  }

  suspend fun recordPenaltyRoundFinish(
    goals: Int,
    level: PenaltyTournamentLevel = PenaltyTournamentLevel.STREET,
  ): DailyBonusOutcome {
    var outcome = DailyBonusOutcome(HubStats(), 0)
    context.whotDataStore.edit { prefs ->
      val curGames = prefs[Keys.GAMES] ?: 0
      val curWins = prefs[Keys.WINS] ?: 0
      val curBest = prefs[Keys.PENALTY_BEST_GOALS] ?: 0
      val curBestLevel = prefs[Keys.PENALTY_BEST_LEVEL] ?: 1
      val curTotalGoals = prefs[Keys.PENALTY_TOTAL_GOALS] ?: 0
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS

      if (goals > curBest) prefs[Keys.PENALTY_BEST_GOALS] = goals
      prefs[Keys.PENALTY_TOTAL_GOALS] = curTotalGoals + goals
      val unlockedNext = if (goals >= 3) (level.levelNumber + 1).coerceAtMost(5) else level.levelNumber
      if (unlockedNext > curBestLevel) {
        prefs[Keys.PENALTY_BEST_LEVEL] = unlockedNext
      }
      prefs[Keys.GAMES] = curGames + 1
      if (goals >= 3) prefs[Keys.WINS] = curWins + 1

      val roundCoins = goals * level.coinPerGoal + if (goals == 5) level.perfectBonus else 0
      val dailyBonus = if (goals >= 3) {
        maybeAwardDailyChallengeLocked(prefs, GameId.PENALTY)
      } else {
        0
      }
      prefs[Keys.COINS] = curCoins + roundCoins + dailyBonus
      outcome = DailyBonusOutcome(readHubStats(prefs), dailyBonus)
    }
    return outcome
  }

  suspend fun setLudoColor(color: LudoColor) {
    context.whotDataStore.edit { prefs ->
      prefs[Keys.LUDO_COLOR] = color.name
    }
  }

  suspend fun recordLudoFinish(playerWon: Boolean): DailyBonusOutcome {
    var outcome = DailyBonusOutcome(HubStats(), 0)
    context.whotDataStore.edit { prefs ->
      val curGames = prefs[Keys.GAMES] ?: 0
      val curWins = prefs[Keys.WINS] ?: 0
      val curLudoWins = prefs[Keys.LUDO_WINS] ?: 0
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS

      prefs[Keys.GAMES] = curGames + 1
      if (playerWon) {
        prefs[Keys.WINS] = curWins + 1
        prefs[Keys.LUDO_WINS] = curLudoWins + 1
      }

      val matchCoins = if (playerWon) 90 else 15
      val dailyBonus = maybeAwardDailyChallengeLocked(prefs, GameId.LUDO)
      prefs[Keys.COINS] = curCoins + matchCoins + dailyBonus
      outcome = DailyBonusOutcome(readHubStats(prefs), dailyBonus)
    }
    return outcome
  }

  private fun maybeAwardDailyChallengeLocked(
    prefs: androidx.datastore.preferences.core.MutablePreferences,
    gameId: GameId,
  ): Int {
    val today = DailyChallengeCatalog.todayKey()
    val savedDate = prefs[Keys.DAILY_DATE].orEmpty()
    val completed = if (savedDate == today) {
      (prefs[Keys.DAILY_COMPLETED] ?: emptySet()).toMutableSet()
    } else {
      mutableSetOf()
    }
    val todaysChallenges = DailyChallengeCatalog.challengesForDate(today, completed)
    val matching = todaysChallenges.firstOrNull { it.gameId == gameId && !it.isCompleted }
    prefs[Keys.DAILY_DATE] = today
    if (matching != null) {
      completed.add(gameId.name)
      prefs[Keys.DAILY_COMPLETED] = completed
      return matching.rewardCoins
    }
    prefs[Keys.DAILY_COMPLETED] = completed
    return 0
  }

  private fun readHubStats(prefs: Preferences): HubStats {
    val today = DailyChallengeCatalog.todayKey()
    val savedDate = prefs[Keys.DAILY_DATE].orEmpty()
    val completed = if (savedDate == today) prefs[Keys.DAILY_COMPLETED] ?: emptySet() else emptySet()
    return HubStats(
      wins = prefs[Keys.WINS] ?: 0,
      games = prefs[Keys.GAMES] ?: 0,
      coins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS,
      whotWins = prefs[Keys.WHOT_WINS] ?: (prefs[Keys.WINS] ?: 0),
      busBestScore = prefs[Keys.BUS_BEST_SCORE] ?: 0,
      penaltyBestGoals = prefs[Keys.PENALTY_BEST_GOALS] ?: 0,
      penaltyBestLevel = (prefs[Keys.PENALTY_BEST_LEVEL] ?: 1).coerceIn(1, 5),
      penaltyTotalGoals = prefs[Keys.PENALTY_TOTAL_GOALS] ?: 0,
      ludoWins = prefs[Keys.LUDO_WINS] ?: 0,
      ludoColorName = prefs[Keys.LUDO_COLOR] ?: LudoColor.GREEN.name,
      hustleLevel = (prefs[Keys.HUSTLE_LEVEL] ?: 1).coerceIn(1, 6),
      hustleXp = prefs[Keys.HUSTLE_XP] ?: 0,
      hustleHealth = (prefs[Keys.HUSTLE_HEALTH] ?: 100).coerceIn(0, 100),
      hustleEnergy = (prefs[Keys.HUSTLE_ENERGY] ?: 100).coerceIn(0, 100),
      hustleMissionsDone = prefs[Keys.HUSTLE_MISSIONS_DONE] ?: 0,
      hustleShopLevel = prefs[Keys.HUSTLE_SHOP_LEVEL] ?: 0,
      hustleRoomOwned = prefs[Keys.HUSTLE_ROOM] ?: false,
      hustleShopOwned = prefs[Keys.HUSTLE_SHOP] ?: false,
      hustleBikeOwned = prefs[Keys.HUSTLE_BIKE] ?: false,
      hustleDanfoOwned = prefs[Keys.HUSTLE_DANFO] ?: false,
      hustleCarOwned = prefs[Keys.HUSTLE_CAR] ?: false,
      hustleHouseOwned = prefs[Keys.HUSTLE_HOUSE] ?: false,
      hustleAvatarGender = prefs[Keys.HUSTLE_AVATAR_GENDER] ?: AvatarGender.MAN.name,
      hustleSkinTone = prefs[Keys.HUSTLE_SKIN_TONE] ?: SkinTone.COCOA.name,
      hustleHairStyle = prefs[Keys.HUSTLE_HAIR_STYLE] ?: HairStyle.LOW_CUT.name,
      hustleOutfitColor = prefs[Keys.HUSTLE_OUTFIT_COLOR] ?: OutfitColor.GREEN.name,
      hustleAvatarConfigured = prefs[Keys.HUSTLE_AVATAR_CONFIGURED] ?: false,
      dailyDate = today,
      dailyCompletedIds = completed,
    )
  }
}
