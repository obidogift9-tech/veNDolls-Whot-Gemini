package com.example.model

import androidx.compose.ui.graphics.Color

enum class AvatarGender(val label: String) {
  MAN("Man"),
  WOMAN("Woman"),
}

enum class SkinTone(val label: String, val hex: Color) {
  DEEP("Deep", Color(0xFF4A2B18)),
  COCOA("Cocoa", Color(0xFF6B3E26)),
  CARAMEL("Caramel", Color(0xFF8D5524)),
  WARM("Warm", Color(0xFFB57845)),
}

enum class HairStyle(val label: String) {
  LOW_CUT("Low Cut"),
  AFRO("Afro"),
  BRAIDS("Braids"),
  DREADS("Locs"),
}

enum class OutfitColor(val label: String, val hex: Color, val accent: Color) {
  GREEN("Naija Green", Color(0xFF15803D), Color(0xFFFFFFFF)),
  GOLD("Lagos Gold", Color(0xFFEAB308), Color(0xFF3B0764)),
  ROYAL_BLUE("Royal Blue", Color(0xFF1D4ED8), Color(0xFF93C5FD)),
  CRIMSON("Pepper Red", Color(0xFFDC2626), Color(0xFFFDE047)),
  PURPLE("Royal Purple", Color(0xFF7E22CE), Color(0xFFFACC15)),
  CORAL("Sunset Orange", Color(0xFFEA580C), Color(0xFFFFFBEB)),
}

data class HustleAvatarConfig(
  val gender: AvatarGender = AvatarGender.MAN,
  val skinTone: SkinTone = SkinTone.COCOA,
  val hairStyle: HairStyle = HairStyle.LOW_CUT,
  val outfitColor: OutfitColor = OutfitColor.GREEN,
  val isConfigured: Boolean = false,
)

enum class CityLocationId(val displayName: String) {
  STREET("Broad Street"),
  MARKET("Balogun Market"),
  MOTOR_PARK("Oshodi Motor Park"),
  MAMA_PUT("Mama Put Buka"),
  SHOP("My Hustle Shop"),
  FUEL_STATION("Fuel Station"),
  HOUSES("Yaba Houses"),
  ESTATE("Lekki Estate"),
  BEACH("Elegushi Beach"),
}

data class CityBuilding(
  val id: CityLocationId,
  val title: String,
  val subtitle: String,
  val x: Float,
  val y: Float,
  val width: Float,
  val height: Float,
  val doorX: Float,
  val doorY: Float,
  val roofColor: Color,
  val wallColor: Color,
  val actionLabel: String,
  val badgeText: String,
)

enum class HustleMissionType {
  DELIVER_GOODS,
  TRANSPORT_PASSENGER,
  SELL_MARKET,
  HELP_PERSON,
}

data class HustleMission(
  val id: String,
  val type: HustleMissionType,
  val title: String,
  val instruction: String,
  val targetLocation: CityLocationId,
  val coinReward: Int,
  val xpReward: Int,
  val energyCost: Int,
)

enum class HustleProperty(
  val title: String,
  val shortName: String,
  val subtitle: String,
  val cost: Int,
  val xpBonus: Int,
  val missionCoinBonus: Int,
  val slangOnBuy: String,
) {
  ROOM(
    title = "Rent Yaba Room",
    shortName = "Room",
    subtitle = "Rest here to refill Health & Energy!",
    cost = 120,
    xpBonus = 30,
    missionCoinBonus = 10,
    slangOnBuy = "Room don secure! No more sleeping outside!",
  ),
  SHOP(
    title = "Corner Shop",
    shortName = "Shop",
    subtitle = "+20 coins/mission • Upgradeable stock!",
    cost = 180,
    xpBonus = 45,
    missionCoinBonus = 20,
    slangOnBuy = "Shop don open! Customers dey queue!",
  ),
  BIKE(
    title = "Dispatch Bike",
    shortName = "Bike",
    subtitle = "Faster city speed + delivery bonus!",
    cost = 420,
    xpBonus = 75,
    missionCoinBonus = 32,
    slangOnBuy = "Okada don land! Sharp sharp delivery!",
  ),
  DANFO(
    title = "Yellow Danfo",
    shortName = "Danfo",
    subtitle = "+45 coins on passenger runs!",
    cost = 680,
    xpBonus = 100,
    missionCoinBonus = 45,
    slangOnBuy = "Hold your change! Yellow Danfo don land!",
  ),
  CAR(
    title = "AC Ride Car",
    shortName = "Car",
    subtitle = "+65 coins/mission • VIP Island trips!",
    cost = 950,
    xpBonus = 130,
    missionCoinBonus = 65,
    slangOnBuy = "Omo! AC motor don enter garage!",
  ),
  DUPLEX(
    title = "Lekki Duplex",
    shortName = "Duplex",
    subtitle = "+100 coins/mission • Big Landlord status!",
    cost = 1800,
    xpBonus = 220,
    missionCoinBonus = 100,
    slangOnBuy = "Naija Millionaire! Duplex don set properly!",
  ),
}

data class MamaPutMeal(
  val name: String,
  val slang: String,
  val cost: Int,
  val energyRestore: Int,
  val healthRestore: Int,
)

data class MarketGood(
  val name: String,
  val cost: Int,
  val sellValue: Int,
  val xpGain: Int,
  val energyCost: Int,
)

object NaijaCityWorld {
  const val WORLD_WIDTH = 1600f
  const val WORLD_HEIGHT = 1220f

  val levelNames = listOf(
    "Beginner",
    "Street Hustler",
    "Small Business Owner",
    "Entrepreneur",
    "Business Tycoon",
    "Naija Millionaire",
  )

  fun titleForLevel(level: Int): String {
    return levelNames.getOrElse((level - 1).coerceAtLeast(0)) { "Naija Millionaire" }
  }

  val buildings: List<CityBuilding> = listOf(
    CityBuilding(
      id = CityLocationId.MARKET,
      title = "Balogun Market",
      subtitle = "Buy & sell goods for quick coins",
      x = 90f, y = 90f, width = 330f, height = 220f,
      doorX = 255f, doorY = 338f,
      roofColor = Color(0xFFB45309),
      wallColor = Color(0xFFFDE68A),
      actionLabel = "Enter Market",
      badgeText = "BUY/SELL",
    ),
    CityBuilding(
      id = CityLocationId.MOTOR_PARK,
      title = "Motor Park",
      subtitle = "Danfo & Okada passenger runs",
      x = 570f, y = 80f, width = 380f, height = 210f,
      doorX = 760f, doorY = 320f,
      roofColor = Color(0xFFCA8A04),
      wallColor = Color(0xFFFEF08A),
      actionLabel = "Enter Park",
      badgeText = "DANFO",
    ),
    CityBuilding(
      id = CityLocationId.ESTATE,
      title = "Lekki Estate",
      subtitle = "Buy your dream Duplex & rest",
      x = 1130f, y = 80f, width = 380f, height = 230f,
      doorX = 1320f, doorY = 340f,
      roofColor = Color(0xFF0F766E),
      wallColor = Color(0xFFCCFBF1),
      actionLabel = "Visit Estate",
      badgeText = "DUPLEX",
    ),
    CityBuilding(
      id = CityLocationId.MAMA_PUT,
      title = "Mama Put",
      subtitle = "Hot Jollof, Amala & energy",
      x = 90f, y = 460f, width = 270f, height = 190f,
      doorX = 225f, doorY = 678f,
      roofColor = Color(0xFFDC2626),
      wallColor = Color(0xFFFECACA),
      actionLabel = "Eat Food",
      badgeText = "ENERGY",
    ),
    CityBuilding(
      id = CityLocationId.SHOP,
      title = "My Hustle Shop",
      subtitle = "Open, upgrade & run business",
      x = 590f, y = 465f, width = 290f, height = 185f,
      doorX = 735f, doorY = 678f,
      roofColor = Color(0xFF6D28D9),
      wallColor = Color(0xFFDDD6FE),
      actionLabel = "Open Shop",
      badgeText = "BUSINESS",
    ),
    CityBuilding(
      id = CityLocationId.FUEL_STATION,
      title = "Fuel Station",
      subtitle = "Fuel Bike/Danfo & quick help job",
      x = 1150f, y = 465f, width = 350f, height = 185f,
      doorX = 1325f, doorY = 678f,
      roofColor = Color(0xFF15803D),
      wallColor = Color(0xFFDCFCE7),
      actionLabel = "Fuel Spot",
      badgeText = "SERVICE",
    ),
    CityBuilding(
      id = CityLocationId.HOUSES,
      title = "Yaba Houses",
      subtitle = "Rent room, buy rides & rest",
      x = 90f, y = 840f, width = 340f, height = 220f,
      doorX = 260f, doorY = 815f,
      roofColor = Color(0xFF1D4ED8),
      wallColor = Color(0xFFDBEAFE),
      actionLabel = "Home & Rides",
      badgeText = "HOME",
    ),
    CityBuilding(
      id = CityLocationId.STREET,
      title = "Broad Street",
      subtitle = "Meet customers & start hustles",
      x = 590f, y = 850f, width = 300f, height = 190f,
      doorX = 740f, doorY = 825f,
      roofColor = Color(0xFF475569),
      wallColor = Color(0xFFE2E8F0),
      actionLabel = "Street Jobs",
      badgeText = "JOBS",
    ),
    CityBuilding(
      id = CityLocationId.BEACH,
      title = "Beach Side",
      subtitle = "Relax, boost Health & help tourists",
      x = 1090f, y = 830f, width = 440f, height = 290f,
      doorX = 1230f, doorY = 810f,
      roofColor = Color(0xFF0284C7),
      wallColor = Color(0xFFFDE68A),
      actionLabel = "Beach Chill",
      badgeText = "BEACH",
    ),
  )

  val meals = listOf(
    MamaPutMeal("Smoky Jollof + Chicken", "Sweet Jollof! Energy full!", 18, 42, 16),
    MamaPutMeal("Amala & Ewedu", "Gbegiri slap! Belle full well!", 22, 55, 22),
    MamaPutMeal("Meat Pie + Cold Drink", "Quick sharp energy boost!", 10, 26, 8),
  )

  val marketGoods = listOf(
    MarketGood("Plantain Basket", cost = 20, sellValue = 48, xpGain = 22, energyCost = 10),
    MarketGood("Ankara Fabric Bundle", cost = 45, sellValue = 98, xpGain = 34, energyCost = 14),
    MarketGood("Phone Accessories", cost = 70, sellValue = 152, xpGain = 48, energyCost = 18),
  )

  val missionPool = listOf(
    HustleMission(
      id = "del_market_shop",
      type = HustleMissionType.DELIVER_GOODS,
      title = "Deliver Goods",
      instruction = "Go to Balogun Market & deliver goods!",
      targetLocation = CityLocationId.MARKET,
      coinReward = 65,
      xpReward = 38,
      energyCost = 14,
    ),
    HustleMission(
      id = "pax_motor_park",
      type = HustleMissionType.TRANSPORT_PASSENGER,
      title = "Carry Passenger",
      instruction = "Head to Motor Park to carry passengers!",
      targetLocation = CityLocationId.MOTOR_PARK,
      coinReward = 80,
      xpReward = 45,
      energyCost = 16,
    ),
    HustleMission(
      id = "sell_shop",
      type = HustleMissionType.SELL_MARKET,
      title = "Sell at Shop",
      instruction = "Run your Hustle Shop & serve customers!",
      targetLocation = CityLocationId.SHOP,
      coinReward = 70,
      xpReward = 42,
      energyCost = 14,
    ),
    HustleMission(
      id = "help_fuel",
      type = HustleMissionType.HELP_PERSON,
      title = "Help at Fuel Station",
      instruction = "Help attendant at Fuel Station!",
      targetLocation = CityLocationId.FUEL_STATION,
      coinReward = 60,
      xpReward = 35,
      energyCost = 12,
    ),
    HustleMission(
      id = "help_beach",
      type = HustleMissionType.HELP_PERSON,
      title = "Guide Beach Guest",
      instruction = "Go to Beach Side & help a visitor!",
      targetLocation = CityLocationId.BEACH,
      coinReward = 75,
      xpReward = 40,
      energyCost = 10,
    ),
    HustleMission(
      id = "deliver_estate",
      type = HustleMissionType.DELIVER_GOODS,
      title = "VIP Estate Delivery",
      instruction = "Deliver parcel to Lekki Estate!",
      targetLocation = CityLocationId.ESTATE,
      coinReward = 95,
      xpReward = 55,
      energyCost = 18,
    ),
    HustleMission(
      id = "street_hustle",
      type = HustleMissionType.SELL_MARKET,
      title = "Broad Street Sale",
      instruction = "Close a quick deal on Broad Street!",
      targetLocation = CityLocationId.STREET,
      coinReward = 55,
      xpReward = 32,
      energyCost = 12,
    ),
  )

  fun findNearestInteractable(px: Float, py: Float, maxDistance: Float = 120f): CityBuilding? {
    return buildings.minByOrNull { b ->
      val dx = px - b.doorX
      val dy = py - b.doorY
      dx * dx + dy * dy
    }?.takeIf { b ->
      val dx = px - b.doorX
      val dy = py - b.doorY
      kotlin.math.sqrt(dx * dx + dy * dy) <= maxDistance
    }
  }
}
