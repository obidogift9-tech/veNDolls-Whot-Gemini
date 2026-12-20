package com.example.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class GameId(val displayName: String) {
  WHOT("Whot"),
  HUSTLE("Naija Hustle Life"),
  BUS_RUN("Naija Bus Run"),
  PENALTY("Penalty Football"),
  LUDO("Naija Ludo"),
}

data class DailyChallenge(
  val gameId: GameId,
  val title: String,
  val rewardCoins: Int = 40,
  val isCompleted: Boolean = false,
)

object DailyChallengeCatalog {
  fun todayKey(millis: Long = System.currentTimeMillis()): String {
    return SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(millis))
  }

  fun challengesForDate(
    dateKey: String,
    completedIds: Set<String>,
  ): List<DailyChallenge> {
    val seed = dateKey.hashCode()
    val dayIndex = (seed and Int.MAX_VALUE) % 5
    val pool = listOf(
      DailyChallenge(
        gameId = GameId.WHOT,
        title = "Finish 1 Whot game vs Computer",
        rewardCoins = 40,
      ),
      DailyChallenge(
        gameId = GameId.HUSTLE,
        title = "Complete 1 Naija Hustle shift",
        rewardCoins = 35,
      ),
      DailyChallenge(
        gameId = GameId.BUS_RUN,
        title = "Score 80+ in Naija Bus Run",
        rewardCoins = 45,
      ),
      DailyChallenge(
        gameId = GameId.PENALTY,
        title = "Score 3+ goals in Penalty Football",
        rewardCoins = 40,
      ),
      DailyChallenge(
        gameId = GameId.LUDO,
        title = "Finish 1 Naija Ludo match",
        rewardCoins = 45,
      ),
    )
    // Pick 3 rotating daily challenges every day
    return listOf(0, 2, 3).map { offset ->
      val item = pool[(dayIndex + offset) % pool.size]
      item.copy(isCompleted = item.gameId.name in completedIds)
    }
  }
}

enum class HustleUpgrade(
  val title: String,
  val subtitle: String,
  val cost: Int,
  val tapBonus: Int,
  val xpBonus: Int,
  val slangOnBuy: String,
) {
  SHOP(
    title = "Mama Put Shop",
    subtitle = "+6 coins/tap • Corner food & POS kiosk",
    cost = 180,
    tapBonus = 6,
    xpBonus = 40,
    slangOnBuy = "Shop don open! Customers dey queue!",
  ),
  BIKE(
    title = "Dispatch Bike",
    subtitle = "+12 coins/tap • Fast okada delivery",
    cost = 420,
    tapBonus = 12,
    xpBonus = 70,
    slangOnBuy = "Okada don land! Speed money!",
  ),
  CAR(
    title = "Lagos Ride Car",
    subtitle = "+22 coins/tap • Smooth AC cab hustle",
    cost = 900,
    tapBonus = 22,
    xpBonus = 110,
    slangOnBuy = "Omo! New motor don enter garage!",
  ),
  HOUSE(
    title = "Lekki Duplex",
    subtitle = "+40 coins/tap • Landlord level unlocked!",
    cost = 1800,
    tapBonus = 40,
    xpBonus = 180,
    slangOnBuy = "Big landlord! House don set properly!",
  ),
}

data class HustleChoiceEvent(
  val prompt: String,
  val optionATitle: String,
  val optionAResultText: String,
  val optionACoinsDelta: Int,
  val optionAXp: Int,
  val optionBTitle: String,
  val optionBResultText: String,
  val optionBCoinsDelta: Int,
  val optionBXp: Int,
)

object HustleContent {
  val hustleSlangs = listOf(
    "No dulling! Bag secured!",
    "Sharp guy! Hustle pay!",
    "Omo, alert just enter!",
    "We move! No time to waste!",
    "Steady ginger, steady coins!",
    "E choke! Customer tip big!",
    "Level dey go up small small!",
    "Keep pushing, landlord soon!",
  )

  val levelTitles = listOf(
    "Beginner",
    "Street Hustler",
    "Small Business Owner",
    "Entrepreneur",
    "Business Tycoon",
    "Naija Millionaire",
  )

  fun titleForLevel(level: Int): String {
    return levelTitles.getOrElse((level - 1).coerceAtLeast(0)) { "Naija Millionaire" }
  }

  fun xpNeededForLevel(level: Int): Int = 100 + ((level - 1).coerceAtLeast(0) * 60)

  val choiceEvents = listOf(
    HustleChoiceEvent(
      prompt = "Customer wan buy goods on credit for evening.",
      optionATitle = "Trust & Give Credit",
      optionAResultText = "Customer pay back with extra tip! +45 coins.",
      optionACoinsDelta = 45,
      optionAXp = 20,
      optionBTitle = "Cash Only No Story",
      optionBResultText = "Safe play! Quick cash sale. +20 coins.",
      optionBCoinsDelta = 20,
      optionBXp = 10,
    ),
    HustleChoiceEvent(
      prompt = "Heavy rain start, people dey rush for delivery!",
      optionATitle = "Enter Rain & Deliver",
      optionAResultText = "Surge fee enter well well! +60 coins.",
      optionACoinsDelta = 60,
      optionAXp = 28,
      optionBTitle = "Chill Under Shade",
      optionBResultText = "You save energy and sell snacks nearby. +18 coins.",
      optionBCoinsDelta = 18,
      optionBXp = 10,
    ),
    HustleChoiceEvent(
      prompt = "Friend invite you for weekend pop-up market stall.",
      optionATitle = "Grab Big Table",
      optionAResultText = "Sell out early! Big profit +55 coins.",
      optionACoinsDelta = 55,
      optionAXp = 25,
      optionBTitle = "Small Display Only",
      optionBResultText = "Steady sales, zero stress. +25 coins.",
      optionBCoinsDelta = 25,
      optionBXp = 12,
    ),
    HustleChoiceEvent(
      prompt = "Fuel queue long — generator almost off!",
      optionATitle = "Buy Power Bank Solar",
      optionAResultText = "Smart move! Customers love cold drinks. +50 coins.",
      optionACoinsDelta = 50,
      optionAXp = 24,
      optionBTitle = "Close Early Today",
      optionBResultText = "You rest well and make small change. +12 coins.",
      optionBCoinsDelta = 12,
      optionBXp = 8,
    ),
    HustleChoiceEvent(
      prompt = "Influencer stop by your spot for quick shoutout!",
      optionATitle = "Dash Free Sample",
      optionAResultText = "Viral video! Orders scatter everywhere! +75 coins.",
      optionACoinsDelta = 75,
      optionAXp = 32,
      optionBTitle = "Charge Full Price",
      optionBResultText = "Quick normal sale. +22 coins.",
      optionBCoinsDelta = 22,
      optionBXp = 10,
    ),
  )
}

enum class PenaltyZone(val label: String, val col: Int, val row: Int) {
  TOP_LEFT("Top Left", 0, 0),
  TOP_CENTER("Top Center", 1, 0),
  TOP_RIGHT("Top Right", 2, 0),
  BOTTOM_LEFT("Low Left", 0, 1),
  BOTTOM_CENTER("Low Center", 1, 1),
  BOTTOM_RIGHT("Low Right", 2, 1),
}

object LudoRules {
  // Compact 28-step outer loop (7 steps per side) + 4-step home stretch = 31 total progress to HOME
  // Positions: -1 = inside home base, 0..27 = shared outer loop progress relative to player's start,
  // 28..30 = private colored home stretch, 31 = FINISHED HOME!
  const val TRACK_LENGTH = 28
  const val HOME_STRETCH_LENGTH = 3
  const val FINISH_PROGRESS = TRACK_LENGTH + HOME_STRETCH_LENGTH // 31

  const val PLAYER_START_OFFSET = 0
  const val COMPUTER_START_OFFSET = 14

  // Safe star indices on the global 0..27 outer track
  val SAFE_GLOBAL_INDICES = setOf(0, 7, 14, 21)

  fun globalIndex(progress: Int, startOffset: Int): Int? {
    if (progress !in 0 until TRACK_LENGTH) return null
    return (progress + startOffset) % TRACK_LENGTH
  }

  fun isSafeProgress(progress: Int, startOffset: Int): Boolean {
    val g = globalIndex(progress, startOffset) ?: return true
    return g in SAFE_GLOBAL_INDICES
  }

  fun canMoveToken(currentProgress: Int, dice: Int): Boolean {
    if (currentProgress >= FINISH_PROGRESS) return false
    if (currentProgress == -1) return dice == 6
    return currentProgress + dice <= FINISH_PROGRESS
  }

  fun nextProgress(currentProgress: Int, dice: Int): Int {
    if (currentProgress == -1) return if (dice == 6) 0 else -1
    val candidate = currentProgress + dice
    return if (candidate <= FINISH_PROGRESS) candidate else currentProgress
  }

  fun didCaptureOpponent(
    moverNewProgress: Int,
    moverStartOffset: Int,
    opponentProgress: Int,
    opponentStartOffset: Int,
  ): Boolean {
    val moverGlobal = globalIndex(moverNewProgress, moverStartOffset) ?: return false
    val oppGlobal = globalIndex(opponentProgress, opponentStartOffset) ?: return false
    if (moverGlobal in SAFE_GLOBAL_INDICES) return false
    return moverGlobal == oppGlobal
  }
}

data class HubStats(
  val wins: Int = 0,
  val games: Int = 0,
  val coins: Int = FunModeCoins.STARTING_COINS,
  val whotWins: Int = 0,
  val busBestScore: Int = 0,
  val penaltyBestGoals: Int = 0,
  val penaltyBestLevel: Int = 1,
  val penaltyTotalGoals: Int = 0,
  val ludoWins: Int = 0,
  val ludoColorName: String = LudoColor.GREEN.name,
  val hustleLevel: Int = 1,
  val hustleXp: Int = 0,
  val hustleHealth: Int = 100,
  val hustleEnergy: Int = 100,
  val hustleStamina: Int = 100,
  val hustleMissionsDone: Int = 0,
  val hustleShopLevel: Int = 0,
  val hustleShopStock: Int = 6,
  val hustleShopPendingEarnings: Int = 0,
  val hustleInvPlantain: Int = 0,
  val hustleInvAnkara: Int = 0,
  val hustleInvAccessories: Int = 0,
  val hustleHouseTier: Int = 0,
  val hustleFurnitureLevel: Int = 0,
  val hustleDistrictName: String = HustleDistrict.LAGOS_MAINLAND.name,
  val hustlePosX: Float = 0f,
  val hustlePosY: Float = 0.08f,
  val hustleRoomOwned: Boolean = false,
  val hustleShopOwned: Boolean = false,
  val hustleBikeOwned: Boolean = false,
  val hustleDanfoOwned: Boolean = false,
  val hustleCarOwned: Boolean = false,
  val hustleHouseOwned: Boolean = false,
  val hustleOwnedVehicles: Set<String> = emptySet(),
  val hustleActiveVehicleName: String = "",
  val hustleVehicleColorName: String = HustleVehicleColor.YELLOW.name,
  val hustlePresetName: String = HustleCharacterPreset.SUIT_BOSS.name,
  val hustleAvatarGender: String = AvatarGender.MAN.name,
  val hustleSkinTone: String = SkinTone.COCOA.name,
  val hustleHairStyle: String = HairStyle.LOW_CUT.name,
  val hustleCapStyle: String = HustleCapStyle.NONE.name,
  val hustleShirtStyle: String = HustleShirtStyle.BLACK_SUIT_GOLD.name,
  val hustleTrouserColor: String = HustleTrouserColor.CHARCOAL.name,
  val hustleShoeColor: String = HustleShoeColor.DRESS_BLACK.name,
  val hustleGlassesStyle: String = HustleGlassesStyle.NONE.name,
  val hustleOutfitColor: String = OutfitColor.GREEN.name,
  val hustleAvatarConfigured: Boolean = false,
  val dailyDate: String = "",
  val dailyCompletedIds: Set<String> = emptySet(),
) {
  val ownedUpgrades: Set<HustleUpgrade>
    get() = buildSet {
      if (hustleShopOwned) add(HustleUpgrade.SHOP)
      if (hustleBikeOwned) add(HustleUpgrade.BIKE)
      if (hustleCarOwned) add(HustleUpgrade.CAR)
      if (hustleHouseOwned) add(HustleUpgrade.HOUSE)
    }

  val ownedProperties: Set<HustleProperty>
    get() = buildSet {
      if (hustleRoomOwned || hustleHouseTier >= 1) add(HustleProperty.ROOM)
      if (hustleShopOwned || hustleShopLevel >= 1) add(HustleProperty.SHOP)
      if (hustleBikeOwned || HustleVehicleId.DISPATCH_BIKE.name in hustleOwnedVehicles) add(HustleProperty.BIKE)
      if (hustleDanfoOwned || HustleVehicleId.DANFO.name in hustleOwnedVehicles) add(HustleProperty.DANFO)
      if (hustleCarOwned || HustleVehicleId.SMALL_CAR.name in hustleOwnedVehicles) add(HustleProperty.CAR)
      if (hustleHouseOwned || hustleHouseTier >= 3) add(HustleProperty.DUPLEX)
    }

  val ownedVehicleIds: Set<HustleVehicleId>
    get() = buildSet {
      hustleOwnedVehicles.forEach { name ->
        HustleVehicleId.entries.firstOrNull { it.name == name }?.let { add(it) }
      }
      if (hustleBikeOwned) add(HustleVehicleId.DISPATCH_BIKE)
      if (hustleDanfoOwned) add(HustleVehicleId.DANFO)
      if (hustleCarOwned) add(HustleVehicleId.SMALL_CAR)
    }

  val activeVehicle: HustleVehicleId?
    get() = HustleVehicleId.entries.firstOrNull { it.name == hustleActiveVehicleName }

  val activeVehicleColor: HustleVehicleColor
    get() = HustleVehicleColor.entries.firstOrNull { it.name == hustleVehicleColorName } ?: HustleVehicleColor.YELLOW

  val activeDistrict: HustleDistrict
    get() = HustleDistrict.entries.firstOrNull { it.name == hustleDistrictName } ?: HustleDistrict.LAGOS_MAINLAND

  val hustleAvatar: HustleAvatarConfig
    get() = HustleAvatarConfig(
      preset = HustleCharacterPreset.entries.firstOrNull { it.name == hustlePresetName } ?: HustleCharacterPreset.SUIT_BOSS,
      gender = AvatarGender.entries.firstOrNull { it.name == hustleAvatarGender } ?: AvatarGender.MAN,
      skinTone = SkinTone.entries.firstOrNull { it.name == hustleSkinTone } ?: SkinTone.COCOA,
      hairStyle = HairStyle.entries.firstOrNull { it.name == hustleHairStyle } ?: HairStyle.LOW_CUT,
      capStyle = HustleCapStyle.entries.firstOrNull { it.name == hustleCapStyle } ?: HustleCapStyle.NONE,
      shirtStyle = HustleShirtStyle.entries.firstOrNull { it.name == hustleShirtStyle } ?: HustleShirtStyle.BLACK_SUIT_GOLD,
      trouserColor = HustleTrouserColor.entries.firstOrNull { it.name == hustleTrouserColor } ?: HustleTrouserColor.CHARCOAL,
      shoeColor = HustleShoeColor.entries.firstOrNull { it.name == hustleShoeColor } ?: HustleShoeColor.DRESS_BLACK,
      glassesStyle = HustleGlassesStyle.entries.firstOrNull { it.name == hustleGlassesStyle } ?: HustleGlassesStyle.NONE,
      outfitColor = OutfitColor.entries.firstOrNull { it.name == hustleOutfitColor } ?: OutfitColor.GREEN,
      isConfigured = hustleAvatarConfigured,
    )

  val hustleMissionBonus: Int
    get() = ownedProperties.sumOf { it.missionCoinBonus } + (hustleShopLevel * 12) + activeDistrict.missionBonus

  val tapCoinValue: Int
    get() = 8 + ownedUpgrades.sumOf { it.tapBonus } + ((hustleLevel - 1) * 2)
}
