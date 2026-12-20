package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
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
import com.example.model.HustleCapStyle
import com.example.model.HustleCharacterPreset
import com.example.model.HustleContent
import com.example.model.HustleDistrict
import com.example.model.HustleGlassesStyle
import com.example.model.HustleHouseTier
import com.example.model.HustleProperty
import com.example.model.HustleShirtStyle
import com.example.model.HustleShoeColor
import com.example.model.HustleTrouserColor
import com.example.model.HustleUpgrade
import com.example.model.HustleVehicleColor
import com.example.model.HustleVehicleId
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
    val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")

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
    val HUSTLE_STAMINA = intPreferencesKey("hustle_stamina")
    val HUSTLE_MISSIONS_DONE = intPreferencesKey("hustle_missions_done")
    val HUSTLE_SHOP_LEVEL = intPreferencesKey("hustle_shop_level")
    val HUSTLE_SHOP_STOCK = intPreferencesKey("hustle_shop_stock")
    val HUSTLE_SHOP_PENDING = intPreferencesKey("hustle_shop_pending_earnings")
    val HUSTLE_INV_PLANTAIN = intPreferencesKey("hustle_inv_plantain")
    val HUSTLE_INV_ANKARA = intPreferencesKey("hustle_inv_ankara")
    val HUSTLE_INV_ACCESSORIES = intPreferencesKey("hustle_inv_accessories")
    val HUSTLE_HOUSE_TIER = intPreferencesKey("hustle_house_tier")
    val HUSTLE_FURNITURE_LEVEL = intPreferencesKey("hustle_furniture_level")
    val HUSTLE_DISTRICT = stringPreferencesKey("hustle_district")
    val HUSTLE_POS_X = floatPreferencesKey("hustle_pos_x")
    val HUSTLE_POS_Y = floatPreferencesKey("hustle_pos_y")
    val HUSTLE_ROOM = booleanPreferencesKey("hustle_owned_room")
    val HUSTLE_SHOP = booleanPreferencesKey("hustle_owned_shop")
    val HUSTLE_BIKE = booleanPreferencesKey("hustle_owned_bike")
    val HUSTLE_DANFO = booleanPreferencesKey("hustle_owned_danfo")
    val HUSTLE_CAR = booleanPreferencesKey("hustle_owned_car")
    val HUSTLE_HOUSE = booleanPreferencesKey("hustle_owned_house")
    val HUSTLE_OWNED_VEHICLES = stringSetPreferencesKey("hustle_owned_vehicles")
    val HUSTLE_ACTIVE_VEHICLE = stringPreferencesKey("hustle_active_vehicle")
    val HUSTLE_VEHICLE_COLOR = stringPreferencesKey("hustle_vehicle_color")

    val HUSTLE_PRESET = stringPreferencesKey("hustle_preset")
    val HUSTLE_AVATAR_GENDER = stringPreferencesKey("hustle_avatar_gender")
    val HUSTLE_SKIN_TONE = stringPreferencesKey("hustle_skin_tone")
    val HUSTLE_HAIR_STYLE = stringPreferencesKey("hustle_hair_style")
    val HUSTLE_CAP_STYLE = stringPreferencesKey("hustle_cap_style")
    val HUSTLE_SHIRT_STYLE = stringPreferencesKey("hustle_shirt_style")
    val HUSTLE_TROUSER_COLOR = stringPreferencesKey("hustle_trouser_color")
    val HUSTLE_SHOE_COLOR = stringPreferencesKey("hustle_shoe_color")
    val HUSTLE_GLASSES_STYLE = stringPreferencesKey("hustle_glasses_style")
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

  val vibrationEnabledFlow: Flow<Boolean> = context.whotDataStore.data.map { prefs ->
    prefs[Keys.VIBRATION_ENABLED] ?: true
  }

  suspend fun setVibrationEnabled(enabled: Boolean) {
    context.whotDataStore.edit { prefs ->
      prefs[Keys.VIBRATION_ENABLED] = enabled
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
      prefs[Keys.HUSTLE_PRESET] = config.preset.name
      prefs[Keys.HUSTLE_AVATAR_GENDER] = config.gender.name
      prefs[Keys.HUSTLE_SKIN_TONE] = config.skinTone.name
      prefs[Keys.HUSTLE_HAIR_STYLE] = config.hairStyle.name
      prefs[Keys.HUSTLE_CAP_STYLE] = config.capStyle.name
      prefs[Keys.HUSTLE_SHIRT_STYLE] = config.shirtStyle.name
      prefs[Keys.HUSTLE_TROUSER_COLOR] = config.trouserColor.name
      prefs[Keys.HUSTLE_SHOE_COLOR] = config.shoeColor.name
      prefs[Keys.HUSTLE_GLASSES_STYLE] = config.glassesStyle.name
      prefs[Keys.HUSTLE_OUTFIT_COLOR] = config.outfitColor.name
      prefs[Keys.HUSTLE_AVATAR_CONFIGURED] = true
    }
  }

  suspend fun buyOrSelectVehicle(
    vehicle: HustleVehicleId,
    color: HustleVehicleColor,
  ): Boolean {
    var success = false
    context.whotDataStore.edit { prefs ->
      val owned = (prefs[Keys.HUSTLE_OWNED_VEHICLES] ?: emptySet()).toMutableSet()
      if (prefs[Keys.HUSTLE_BIKE] == true) owned.add(HustleVehicleId.DISPATCH_BIKE.name)
      if (prefs[Keys.HUSTLE_DANFO] == true) owned.add(HustleVehicleId.DANFO.name)
      if (prefs[Keys.HUSTLE_CAR] == true) owned.add(HustleVehicleId.SMALL_CAR.name)
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS

      if (vehicle.name in owned) {
        prefs[Keys.HUSTLE_ACTIVE_VEHICLE] = vehicle.name
        prefs[Keys.HUSTLE_VEHICLE_COLOR] = color.name
        success = true
      } else if (curCoins >= vehicle.cost) {
        prefs[Keys.COINS] = curCoins - vehicle.cost
        owned.add(vehicle.name)
        prefs[Keys.HUSTLE_OWNED_VEHICLES] = owned
        prefs[Keys.HUSTLE_ACTIVE_VEHICLE] = vehicle.name
        prefs[Keys.HUSTLE_VEHICLE_COLOR] = color.name
        if (vehicle == HustleVehicleId.DISPATCH_BIKE) prefs[Keys.HUSTLE_BIKE] = true
        if (vehicle == HustleVehicleId.DANFO) prefs[Keys.HUSTLE_DANFO] = true
        if (vehicle == HustleVehicleId.SMALL_CAR) prefs[Keys.HUSTLE_CAR] = true
        prefs[Keys.HUSTLE_XP] = (prefs[Keys.HUSTLE_XP] ?: 0) + 60
        success = true
      }
    }
    return success
  }

  suspend fun setActiveVehicle(vehicle: HustleVehicleId?) {
    context.whotDataStore.edit { prefs ->
      prefs[Keys.HUSTLE_ACTIVE_VEHICLE] = vehicle?.name.orEmpty()
    }
  }

  suspend fun setHustleDistrict(district: HustleDistrict) {
    context.whotDataStore.edit { prefs ->
      prefs[Keys.HUSTLE_DISTRICT] = district.name
    }
  }

  suspend fun saveHustlePositionAndEnergy(posX: Float, posY: Float, energy: Int, stamina: Int) {
    context.whotDataStore.edit { prefs ->
      prefs[Keys.HUSTLE_POS_X] = posX.coerceIn(-0.92f, 0.92f)
      prefs[Keys.HUSTLE_POS_Y] = posY.coerceIn(0f, 1f)
      prefs[Keys.HUSTLE_ENERGY] = energy.coerceIn(0, 100)
      prefs[Keys.HUSTLE_STAMINA] = stamina.coerceIn(0, 100)
    }
  }

  suspend fun buyShopStock(crates: Int, cost: Int): Boolean {
    var ok = false
    context.whotDataStore.edit { prefs ->
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS
      if (curCoins >= cost) {
        prefs[Keys.COINS] = curCoins - cost
        prefs[Keys.HUSTLE_SHOP_STOCK] = ((prefs[Keys.HUSTLE_SHOP_STOCK] ?: 6) + crates).coerceAtMost(99)
        prefs[Keys.HUSTLE_SHOP] = true
        if ((prefs[Keys.HUSTLE_SHOP_LEVEL] ?: 0) == 0) prefs[Keys.HUSTLE_SHOP_LEVEL] = 1
        ok = true
      }
    }
    return ok
  }

  suspend fun sellShopToCustomer(): Pair<Boolean, Int> {
    var earned = 0
    var sold = false
    context.whotDataStore.edit { prefs ->
      val stock = prefs[Keys.HUSTLE_SHOP_STOCK] ?: 6
      val shopLv = (prefs[Keys.HUSTLE_SHOP_LEVEL] ?: 1).coerceAtLeast(1)
      if (stock > 0) {
        earned = 34 + shopLv * 22
        prefs[Keys.HUSTLE_SHOP_STOCK] = stock - 1
        prefs[Keys.HUSTLE_SHOP_PENDING] = (prefs[Keys.HUSTLE_SHOP_PENDING] ?: 0) + earned
        prefs[Keys.HUSTLE_XP] = (prefs[Keys.HUSTLE_XP] ?: 0) + 18
        prefs[Keys.HUSTLE_ENERGY] = ((prefs[Keys.HUSTLE_ENERGY] ?: 100) - 5).coerceAtLeast(0)
        sold = true
      }
    }
    return sold to earned
  }

  suspend fun collectShopEarnings(): Int {
    var collected = 0
    context.whotDataStore.edit { prefs ->
      val pending = prefs[Keys.HUSTLE_SHOP_PENDING] ?: 0
      if (pending > 0) {
        prefs[Keys.COINS] = (prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS) + pending
        prefs[Keys.HUSTLE_SHOP_PENDING] = 0
        collected = pending
      }
    }
    return collected
  }

  suspend fun buyMarketInventoryGood(goodName: String, cost: Int): Boolean {
    var ok = false
    context.whotDataStore.edit { prefs ->
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS
      if (curCoins >= cost) {
        prefs[Keys.COINS] = curCoins - cost
        when {
          goodName.contains("Plantain", ignoreCase = true) ->
            prefs[Keys.HUSTLE_INV_PLANTAIN] = (prefs[Keys.HUSTLE_INV_PLANTAIN] ?: 0) + 1
          goodName.contains("Ankara", ignoreCase = true) ->
            prefs[Keys.HUSTLE_INV_ANKARA] = (prefs[Keys.HUSTLE_INV_ANKARA] ?: 0) + 1
          else ->
            prefs[Keys.HUSTLE_INV_ACCESSORIES] = (prefs[Keys.HUSTLE_INV_ACCESSORIES] ?: 0) + 1
        }
        prefs[Keys.HUSTLE_XP] = (prefs[Keys.HUSTLE_XP] ?: 0) + 8
        ok = true
      }
    }
    return ok
  }

  suspend fun sellMarketInventoryGood(goodName: String, sellValue: Int, xpGain: Int): Boolean {
    var ok = false
    context.whotDataStore.edit { prefs ->
      val key = when {
        goodName.contains("Plantain", ignoreCase = true) -> Keys.HUSTLE_INV_PLANTAIN
        goodName.contains("Ankara", ignoreCase = true) -> Keys.HUSTLE_INV_ANKARA
        else -> Keys.HUSTLE_INV_ACCESSORIES
      }
      val qty = prefs[key] ?: 0
      if (qty > 0) {
        prefs[key] = qty - 1
        prefs[Keys.COINS] = (prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS) + sellValue
        prefs[Keys.HUSTLE_XP] = (prefs[Keys.HUSTLE_XP] ?: 0) + xpGain
        ok = true
      }
    }
    return ok
  }

  suspend fun resetHustleNewGame() {
    context.whotDataStore.edit { prefs ->
      prefs[Keys.HUSTLE_LEVEL] = 1
      prefs[Keys.HUSTLE_XP] = 0
      prefs[Keys.HUSTLE_HEALTH] = 100
      prefs[Keys.HUSTLE_ENERGY] = 100
      prefs[Keys.HUSTLE_STAMINA] = 100
      prefs[Keys.HUSTLE_MISSIONS_DONE] = 0
      prefs[Keys.HUSTLE_SHOP_LEVEL] = 0
      prefs[Keys.HUSTLE_SHOP_STOCK] = 6
      prefs[Keys.HUSTLE_SHOP_PENDING] = 0
      prefs[Keys.HUSTLE_INV_PLANTAIN] = 0
      prefs[Keys.HUSTLE_INV_ANKARA] = 0
      prefs[Keys.HUSTLE_INV_ACCESSORIES] = 0
      prefs[Keys.HUSTLE_HOUSE_TIER] = 0
      prefs[Keys.HUSTLE_FURNITURE_LEVEL] = 0
      prefs[Keys.HUSTLE_DISTRICT] = HustleDistrict.LAGOS_MAINLAND.name
      prefs[Keys.HUSTLE_POS_X] = 0f
      prefs[Keys.HUSTLE_POS_Y] = 0.08f
      prefs[Keys.HUSTLE_ROOM] = false
      prefs[Keys.HUSTLE_SHOP] = false
      prefs[Keys.HUSTLE_BIKE] = false
      prefs[Keys.HUSTLE_DANFO] = false
      prefs[Keys.HUSTLE_CAR] = false
      prefs[Keys.HUSTLE_HOUSE] = false
      prefs[Keys.HUSTLE_OWNED_VEHICLES] = emptySet()
      prefs[Keys.HUSTLE_ACTIVE_VEHICLE] = ""
      prefs[Keys.HUSTLE_AVATAR_CONFIGURED] = false
    }
  }

  suspend fun buyOrRentHouse(tier: HustleHouseTier): Boolean {
    var ok = false
    context.whotDataStore.edit { prefs ->
      val curTier = prefs[Keys.HUSTLE_HOUSE_TIER] ?: 0
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS
      if (curTier >= tier.tier) {
        ok = true
      } else if (curCoins >= tier.cost) {
        prefs[Keys.COINS] = curCoins - tier.cost
        prefs[Keys.HUSTLE_HOUSE_TIER] = tier.tier
        if (tier.tier >= 1) prefs[Keys.HUSTLE_ROOM] = true
        if (tier.tier >= 3) prefs[Keys.HUSTLE_HOUSE] = true
        prefs[Keys.HUSTLE_HEALTH] = 100
        prefs[Keys.HUSTLE_ENERGY] = 100
        prefs[Keys.HUSTLE_STAMINA] = 100
        prefs[Keys.HUSTLE_XP] = (prefs[Keys.HUSTLE_XP] ?: 0) + 85
        ok = true
      }
    }
    return ok
  }

  suspend fun upgradeHouseFurniture(): Boolean {
    var ok = false
    context.whotDataStore.edit { prefs ->
      val furnLv = prefs[Keys.HUSTLE_FURNITURE_LEVEL] ?: 0
      val cost = 150 + furnLv * 120
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS
      if (furnLv < 5 && curCoins >= cost) {
        prefs[Keys.COINS] = curCoins - cost
        prefs[Keys.HUSTLE_FURNITURE_LEVEL] = furnLv + 1
        prefs[Keys.HUSTLE_XP] = (prefs[Keys.HUSTLE_XP] ?: 0) + 40
        ok = true
      }
    }
    return ok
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
      hustleStamina = (prefs[Keys.HUSTLE_STAMINA] ?: 100).coerceIn(0, 100),
      hustleMissionsDone = prefs[Keys.HUSTLE_MISSIONS_DONE] ?: 0,
      hustleShopLevel = prefs[Keys.HUSTLE_SHOP_LEVEL] ?: 0,
      hustleShopStock = (prefs[Keys.HUSTLE_SHOP_STOCK] ?: 6).coerceAtLeast(0),
      hustleShopPendingEarnings = (prefs[Keys.HUSTLE_SHOP_PENDING] ?: 0).coerceAtLeast(0),
      hustleInvPlantain = (prefs[Keys.HUSTLE_INV_PLANTAIN] ?: 0).coerceAtLeast(0),
      hustleInvAnkara = (prefs[Keys.HUSTLE_INV_ANKARA] ?: 0).coerceAtLeast(0),
      hustleInvAccessories = (prefs[Keys.HUSTLE_INV_ACCESSORIES] ?: 0).coerceAtLeast(0),
      hustleHouseTier = (prefs[Keys.HUSTLE_HOUSE_TIER] ?: 0).coerceIn(0, 4),
      hustleFurnitureLevel = (prefs[Keys.HUSTLE_FURNITURE_LEVEL] ?: 0).coerceIn(0, 5),
      hustleDistrictName = prefs[Keys.HUSTLE_DISTRICT] ?: HustleDistrict.LAGOS_MAINLAND.name,
      hustlePosX = (prefs[Keys.HUSTLE_POS_X] ?: 0f).coerceIn(-0.92f, 0.92f),
      hustlePosY = (prefs[Keys.HUSTLE_POS_Y] ?: 0.08f).coerceIn(0f, 1f),
      hustleRoomOwned = prefs[Keys.HUSTLE_ROOM] ?: false,
      hustleShopOwned = prefs[Keys.HUSTLE_SHOP] ?: false,
      hustleBikeOwned = prefs[Keys.HUSTLE_BIKE] ?: false,
      hustleDanfoOwned = prefs[Keys.HUSTLE_DANFO] ?: false,
      hustleCarOwned = prefs[Keys.HUSTLE_CAR] ?: false,
      hustleHouseOwned = prefs[Keys.HUSTLE_HOUSE] ?: false,
      hustleOwnedVehicles = prefs[Keys.HUSTLE_OWNED_VEHICLES] ?: emptySet(),
      hustleActiveVehicleName = prefs[Keys.HUSTLE_ACTIVE_VEHICLE].orEmpty(),
      hustleVehicleColorName = prefs[Keys.HUSTLE_VEHICLE_COLOR] ?: HustleVehicleColor.YELLOW.name,
      hustlePresetName = prefs[Keys.HUSTLE_PRESET] ?: HustleCharacterPreset.SUIT_BOSS.name,
      hustleAvatarGender = prefs[Keys.HUSTLE_AVATAR_GENDER] ?: AvatarGender.MAN.name,
      hustleSkinTone = prefs[Keys.HUSTLE_SKIN_TONE] ?: SkinTone.COCOA.name,
      hustleHairStyle = prefs[Keys.HUSTLE_HAIR_STYLE] ?: HairStyle.LOW_CUT.name,
      hustleCapStyle = prefs[Keys.HUSTLE_CAP_STYLE] ?: HustleCapStyle.NONE.name,
      hustleShirtStyle = prefs[Keys.HUSTLE_SHIRT_STYLE] ?: HustleShirtStyle.BLACK_SUIT_GOLD.name,
      hustleTrouserColor = prefs[Keys.HUSTLE_TROUSER_COLOR] ?: HustleTrouserColor.CHARCOAL.name,
      hustleShoeColor = prefs[Keys.HUSTLE_SHOE_COLOR] ?: HustleShoeColor.DRESS_BLACK.name,
      hustleGlassesStyle = prefs[Keys.HUSTLE_GLASSES_STYLE] ?: HustleGlassesStyle.NONE.name,
      hustleOutfitColor = prefs[Keys.HUSTLE_OUTFIT_COLOR] ?: OutfitColor.GREEN.name,
      hustleAvatarConfigured = prefs[Keys.HUSTLE_AVATAR_CONFIGURED] ?: false,
      dailyDate = today,
      dailyCompletedIds = completed,
    )
  }
}
