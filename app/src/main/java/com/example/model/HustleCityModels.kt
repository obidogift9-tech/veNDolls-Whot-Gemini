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
  FADE("Clean Fade"),
}

enum class HustleCharacterPreset(
  val displayName: String,
  val subtitle: String,
  val gender: AvatarGender,
  val defaultSkin: SkinTone,
  val defaultHair: HairStyle,
  val defaultCap: HustleCapStyle,
  val defaultShirt: HustleShirtStyle,
  val defaultTrousers: HustleTrouserColor,
  val defaultShoes: HustleShoeColor,
  val defaultGlasses: HustleGlassesStyle,
) {
  SUIT_BOSS(
    displayName = "Suit Boss",
    subtitle = "Black Suit & Gold Trim",
    gender = AvatarGender.MAN,
    defaultSkin = SkinTone.COCOA,
    defaultHair = HairStyle.LOW_CUT,
    defaultCap = HustleCapStyle.NONE,
    defaultShirt = HustleShirtStyle.BLACK_SUIT_GOLD,
    defaultTrousers = HustleTrouserColor.CHARCOAL,
    defaultShoes = HustleShoeColor.DRESS_BLACK,
    defaultGlasses = HustleGlassesStyle.NONE,
  ),
  STRIPE_LADY(
    displayName = "Stripe Chic",
    subtitle = "Black & White Stripes",
    gender = AvatarGender.WOMAN,
    defaultSkin = SkinTone.CARAMEL,
    defaultHair = HairStyle.BRAIDS,
    defaultCap = HustleCapStyle.NONE,
    defaultShirt = HustleShirtStyle.BW_STRIPES,
    defaultTrousers = HustleTrouserColor.BLACK,
    defaultShoes = HustleShoeColor.WHITE_SNEAKER,
    defaultGlasses = HustleGlassesStyle.NONE,
  ),
  SUNGLASS_GUY(
    displayName = "Fresh Guy",
    subtitle = "White Shirt & Shades",
    gender = AvatarGender.MAN,
    defaultSkin = SkinTone.CARAMEL,
    defaultHair = HairStyle.FADE,
    defaultCap = HustleCapStyle.NONE,
    defaultShirt = HustleShirtStyle.CRISP_WHITE,
    defaultTrousers = HustleTrouserColor.BLACK,
    defaultShoes = HustleShoeColor.WHITE_SNEAKER,
    defaultGlasses = HustleGlassesStyle.SUNGLASSES,
  ),
  DENIM_MAN(
    displayName = "Denim Oga",
    subtitle = "Blue Denim Shirt",
    gender = AvatarGender.MAN,
    defaultSkin = SkinTone.DEEP,
    defaultHair = HairStyle.LOW_CUT,
    defaultCap = HustleCapStyle.NONE,
    defaultShirt = HustleShirtStyle.DENIM_BLUE,
    defaultTrousers = HustleTrouserColor.JEANS,
    defaultShoes = HustleShoeColor.BROWN_LOAFER,
    defaultGlasses = HustleGlassesStyle.NONE,
  ),
}

enum class HustleCapStyle(val label: String, val color: Color) {
  NONE("No Cap", Color.Transparent),
  BLACK_CAP("Black Cap", Color(0xFF18181B)),
  NAIJA_CAP("Green Cap", Color(0xFF15803D)),
  BEANIE("Beanie", Color(0xFF334155)),
  GOLD_CAP("Gold Cap", Color(0xFFEAB308)),
}

enum class HustleShirtStyle(
  val label: String,
  val primary: Color,
  val accent: Color,
  val isStriped: Boolean = false,
  val isSuit: Boolean = false,
) {
  BLACK_SUIT_GOLD("Black Suit", Color(0xFF18181B), Color(0xFFEAB308), isSuit = true),
  BW_STRIPES("B&W Stripes", Color(0xFFF8FAFC), Color(0xFF111827), isStriped = true),
  CRISP_WHITE("White Shirt", Color(0xFFF8FAFC), Color(0xFFCBD5E1)),
  DENIM_BLUE("Blue Denim", Color(0xFF2563EB), Color(0xFF93C5FD)),
  NAIJA_GREEN("Naija Green", Color(0xFF15803D), Color(0xFFFFFFFF)),
  GOLD_NATIVE("Gold Native", Color(0xFFEAB308), Color(0xFF422006)),
}

enum class HustleTrouserColor(val label: String, val color: Color) {
  CHARCOAL("Charcoal", Color(0xFF1F2937)),
  BLACK("Black", Color(0xFF0F172A)),
  JEANS("Blue Jeans", Color(0xFF1E3A8A)),
  KHAKI("Khaki", Color(0xFFB45309)),
  WHITE("White", Color(0xFFE2E8F0)),
}

enum class HustleShoeColor(val label: String, val color: Color) {
  DRESS_BLACK("Black Shoe", Color(0xFF111827)),
  WHITE_SNEAKER("White Kick", Color(0xFFF8FAFC)),
  RED_KICKS("Red Kick", Color(0xFFDC2626)),
  BROWN_LOAFER("Loafer", Color(0xFF78350F)),
  GOLD_SLIDES("Gold Drip", Color(0xFFEAB308)),
}

enum class HustleGlassesStyle(val label: String) {
  NONE("None"),
  SUNGLASSES("Shades"),
  AVIATORS("Aviators"),
  GOLD_FRAMES("Gold Frames"),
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
  val preset: HustleCharacterPreset = HustleCharacterPreset.SUIT_BOSS,
  val gender: AvatarGender = AvatarGender.MAN,
  val skinTone: SkinTone = SkinTone.COCOA,
  val hairStyle: HairStyle = HairStyle.LOW_CUT,
  val capStyle: HustleCapStyle = HustleCapStyle.NONE,
  val shirtStyle: HustleShirtStyle = HustleShirtStyle.BLACK_SUIT_GOLD,
  val trouserColor: HustleTrouserColor = HustleTrouserColor.CHARCOAL,
  val shoeColor: HustleShoeColor = HustleShoeColor.DRESS_BLACK,
  val glassesStyle: HustleGlassesStyle = HustleGlassesStyle.NONE,
  val outfitColor: OutfitColor = OutfitColor.GREEN,
  val isConfigured: Boolean = false,
)

enum class HustleVehicleCategory(val label: String) {
  ALL("ALL"),
  BIKE("BIKE"),
  CAR("CAR"),
}

enum class HustleVehicleColor(val label: String, val hex: Color) {
  YELLOW("Danfo Yellow", Color(0xFFFACC15)),
  RED("Sport Red", Color(0xFFDC2626)),
  BLACK("Obsidian", Color(0xFF1E293B)),
  WHITE("Pearl White", Color(0xFFF1F5F9)),
  GREEN("Emerald", Color(0xFF16A34A)),
  BLUE("Royal Blue", Color(0xFF2563EB)),
  ORANGE("Sunset", Color(0xFFEA580C)),
  PURPLE("Royal", Color(0xFF7E22CE)),
}

enum class HustleVehicleId(
  val displayName: String,
  val category: HustleVehicleCategory,
  val cost: Int,
  val maxSpeedStat: Float, // 0..1
  val seats: Int,
  val handlingStat: Float, // 0..1
  val brakingStat: Float, // 0..1
  val speedBoost: Float,
  val passengerPay: Int,
  val defaultColor: HustleVehicleColor,
) {
  OKADA(
    displayName = "Street Okada",
    category = HustleVehicleCategory.BIKE,
    cost = 180,
    maxSpeedStat = 0.56f,
    seats = 2,
    handlingStat = 0.90f,
    brakingStat = 0.72f,
    speedBoost = 1.45f,
    passengerPay = 38,
    defaultColor = HustleVehicleColor.RED,
  ),
  DISPATCH_BIKE(
    displayName = "Dispatch Bike",
    category = HustleVehicleCategory.BIKE,
    cost = 420,
    maxSpeedStat = 0.68f,
    seats = 2,
    handlingStat = 0.94f,
    brakingStat = 0.80f,
    speedBoost = 1.65f,
    passengerPay = 58,
    defaultColor = HustleVehicleColor.ORANGE,
  ),
  DANFO(
    displayName = "Danfo Bus",
    category = HustleVehicleCategory.CAR,
    cost = 680,
    maxSpeedStat = 0.62f,
    seats = 14,
    handlingStat = 0.68f,
    brakingStat = 0.65f,
    speedBoost = 1.55f,
    passengerPay = 95,
    defaultColor = HustleVehicleColor.YELLOW,
  ),
  SMALL_CAR(
    displayName = "City Small Car",
    category = HustleVehicleCategory.CAR,
    cost = 950,
    maxSpeedStat = 0.74f,
    seats = 4,
    handlingStat = 0.82f,
    brakingStat = 0.80f,
    speedBoost = 1.80f,
    passengerPay = 82,
    defaultColor = HustleVehicleColor.WHITE,
  ),
  SUV(
    displayName = "Lagos SUV",
    category = HustleVehicleCategory.CAR,
    cost = 1650,
    maxSpeedStat = 0.84f,
    seats = 6,
    handlingStat = 0.85f,
    brakingStat = 0.88f,
    speedBoost = 2.00f,
    passengerPay = 125,
    defaultColor = HustleVehicleColor.BLACK,
  ),
  LUXURY_CAR(
    displayName = "Luxury Sports Car",
    category = HustleVehicleCategory.CAR,
    cost = 2800,
    maxSpeedStat = 0.98f,
    seats = 2,
    handlingStat = 0.96f,
    brakingStat = 0.95f,
    speedBoost = 2.35f,
    passengerPay = 175,
    defaultColor = HustleVehicleColor.RED,
  ),
}

enum class HustleHouseTier(
  val tier: Int,
  val displayName: String,
  val actionVerb: String,
  val cost: Int,
  val subtitle: String,
  val restHp: Int,
  val restEnergy: Int,
) {
  ROOM(1, "Rent Room", "Rent", 120, "Cosy Yaba room • Rest & save coins", 40, 65),
  FLAT(2, "2-Bed Flat", "Rent", 520, "Surulere flat • Big energy recovery", 65, 85),
  DUPLEX(3, "Luxury Duplex", "Buy", 1450, "Lekki duplex • Marble lounge & chandelier", 90, 95),
  MANSION(4, "Island Mansion", "Buy", 3200, "Victoria Island mansion • Millionaire life!", 100, 100),
}

enum class HustleDistrict(
  val displayName: String,
  val unlockLevel: Int,
  val signShort: String,
  val skyTint: Color,
  val missionBonus: Int,
) {
  LAGOS_MAINLAND("Lagos Mainland", 1, "Mainland", Color(0xFF0EA5E9), 0),
  IKEJA("Ikeja", 1, "Ikeja", Color(0xFF0284C7), 15),
  LAGOS_ISLAND("Lagos Island", 2, "Lagos Island", Color(0xFF0D9488), 25),
  SURULERE("Surulere", 2, "Surulere", Color(0xFF0369A1), 30),
  COMPUTER_VILLAGE("Computer Village", 2, "Comp. Village", Color(0xFF1D4ED8), 45),
  MARKET_DISTRICT("Market District", 3, "Market Dist.", Color(0xFFD97706), 60),
  VICTORIA_ISLAND("Victoria Island", 4, "Victoria Island", Color(0xFF0F766E), 90),
  LEKKI("Lekki", 5, "Lekki", Color(0xFF4338CA), 120),
  RESIDENTIAL_ESTATE("Residential Estate", 6, "Estate", Color(0xFF6D28D9), 160),
}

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
  ROOM("Rent Room", "Room", "Rest here to refill Health & Energy!", 120, 30, 10, "Room don secure!"),
  SHOP("Mama Shop", "Shop", "+20 coins/mission • Upgrade to Supermarket!", 180, 45, 20, "Shop don open!"),
  BIKE("Dispatch Bike", "Bike", "Faster city speed + delivery bonus!", 420, 75, 32, "Dispatch Bike don land!"),
  DANFO("Yellow Danfo", "Danfo", "+45 coins on passenger runs!", 680, 100, 45, "Yellow Danfo don land!"),
  CAR("City Small Car", "Car", "+65 coins/mission • Smooth rides!", 950, 130, 65, "New car don enter garage!"),
  DUPLEX("Luxury Duplex", "Duplex", "+100 coins/mission • Landlord life!", 1450, 220, 100, "Duplex don set properly!"),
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

  val shopTierNames = listOf(
    "Corner Kiosk",
    "Mama Provision Shop",
    "Neighborhood Mini-Mart",
    "Lagos Mega Mart",
    "Grand Supermarket",
  )

  val furnitureTierNames = listOf(
    "Basic Room",
    "Sofa & Ceiling Fan",
    "Smart TV & AC",
    "Marble Lounge Set",
    "Ring Chandelier Suite",
    "Royal Penthouse Trim",
  )

  val levelNames = listOf(
    "Beginner",
    "Street Hustler",
    "Small Business Owner",
    "Entrepreneur",
    "Business Tycoon",
    "Nigerian Millionaire",
  )

  fun titleForLevel(level: Int): String {
    return levelNames.getOrElse((level - 1).coerceAtLeast(0)) { "Nigerian Millionaire" }
  }

  fun shopTierName(level: Int): String {
    return shopTierNames.getOrElse((level - 1).coerceIn(0, shopTierNames.lastIndex)) { "Grand Supermarket" }
  }

  val buildings: List<CityBuilding> = listOf(
    CityBuilding(CityLocationId.MARKET, "Main Market", "Buy & sell goods", 90f, 90f, 330f, 220f, 255f, 338f, Color(0xFFB45309), Color(0xFFFDE68A), "Buy/Sell", "MARKET"),
    CityBuilding(CityLocationId.MOTOR_PARK, "Motor Park", "Danfo & Okada runs", 570f, 80f, 380f, 210f, 760f, 320f, Color(0xFFCA8A04), Color(0xFFFEF08A), "Vehicles", "DANFO"),
    CityBuilding(CityLocationId.ESTATE, "Victoria Island", "Luxury Duplex & Mansion", 1130f, 80f, 380f, 230f, 1320f, 340f, Color(0xFF0F766E), Color(0xFFCCFBF1), "Houses", "DUPLEX"),
    CityBuilding(CityLocationId.MAMA_PUT, "Mama Put", "Hot food & energy", 90f, 460f, 270f, 190f, 225f, 678f, Color(0xFFDC2626), Color(0xFFFECACA), "Eat Food", "ENERGY"),
    CityBuilding(CityLocationId.SHOP, "Mama Shop", "Stock, sell & upgrade", 590f, 465f, 290f, 185f, 735f, 678f, Color(0xFF6D28D9), Color(0xFFDDD6FE), "Business", "SHOP"),
    CityBuilding(CityLocationId.FUEL_STATION, "Fuel Station", "Jobs & quick service", 1150f, 465f, 350f, 185f, 1325f, 678f, Color(0xFF15803D), Color(0xFFDCFCE7), "Work", "SERVICE"),
    CityBuilding(CityLocationId.HOUSES, "Yaba Houses", "Rent room & upgrade", 90f, 840f, 340f, 220f, 260f, 815f, Color(0xFF1D4ED8), Color(0xFFDBEAFE), "House", "HOME"),
    CityBuilding(CityLocationId.STREET, "Ikeja Plaza", "Street deals & jobs", 590f, 850f, 300f, 190f, 740f, 825f, Color(0xFF475569), Color(0xFFE2E8F0), "Jobs", "JOBS"),
    CityBuilding(CityLocationId.BEACH, "Lekki Beach", "Rest & guide visitors", 1090f, 830f, 440f, 290f, 1230f, 810f, Color(0xFF0284C7), Color(0xFFFDE68A), "Chill", "BEACH"),
  )

  val meals = listOf(
    MamaPutMeal("Smoky Jollof & Chicken", "Sweet Jollof! Energy full!", 20, 42, 16),
    MamaPutMeal("Amala & Ewedu", "Belle full well well!", 25, 55, 22),
    MamaPutMeal("Meat Pie & Drink", "Sharp quick energy boost!", 12, 26, 8),
  )

  val marketGoods = listOf(
    MarketGood("Plantain Basket", 20, 50, 22, 10),
    MarketGood("Ankara Fabric", 45, 105, 34, 14),
    MarketGood("Phone Accessories", 75, 165, 48, 18),
  )

  val missionPool = listOf(
    HustleMission("del_market", HustleMissionType.DELIVER_GOODS, "Deliver Goods", "Deliver goods to the market trader.", CityLocationId.MARKET, 250, 55, 12),
    HustleMission("pax_park", HustleMissionType.TRANSPORT_PASSENGER, "Carry Passenger", "Pick up passengers at Motor Park.", CityLocationId.MOTOR_PARK, 180, 48, 14),
    HustleMission("sell_shop", HustleMissionType.SELL_MARKET, "Run Mama Shop", "Sell stock to customers at your shop.", CityLocationId.SHOP, 190, 50, 12),
    HustleMission("help_vi", HustleMissionType.HELP_PERSON, "Victoria Island Trip", "Complete delivery in Victoria Island.", CityLocationId.ESTATE, 280, 62, 15),
    HustleMission("job_ikeja", HustleMissionType.DELIVER_GOODS, "Tech Parcel Job", "Deliver parcel near Computer Village.", CityLocationId.STREET, 160, 45, 10),
    HustleMission("help_beach", HustleMissionType.HELP_PERSON, "Guide Tourist", "Help a visitor along Lekki Beach.", CityLocationId.BEACH, 200, 48, 10),
  )

  fun findNearestInteractable(px: Float, py: Float, maxDistance: Float = 128f): CityBuilding? {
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
