package com.example.model

import androidx.compose.ui.graphics.Color

enum class PenaltyTournamentLevel(
  val levelNumber: Int,
  val displayName: String,
  val shortName: String,
  val keeperDiveSpeedMs: Int,
  val keeperSmartSaveChance: Float,
  val coinPerGoal: Int,
  val perfectBonus: Int,
  val crowdBannerColor: Color,
  val unlockMessage: String,
) {
  STREET(
    levelNumber = 1,
    displayName = "Street Pitch",
    shortName = "Street",
    keeperDiveSpeedMs = 420,
    keeperSmartSaveChance = 0.14f,
    coinPerGoal = 12,
    perfectBonus = 25,
    crowdBannerColor = Color(0xFF15803D),
    unlockMessage = "Warm up! Score 3/5 to reach Local League!",
  ),
  LOCAL_LEAGUE(
    levelNumber = 2,
    displayName = "Local League",
    shortName = "Local",
    keeperDiveSpeedMs = 365,
    keeperSmartSaveChance = 0.24f,
    coinPerGoal = 16,
    perfectBonus = 35,
    crowdBannerColor = Color(0xFF0369A1),
    unlockMessage = "Keeper sharp now! Score 3/5 to reach Naija Cup!",
  ),
  NAIJA_CUP(
    levelNumber = 3,
    displayName = "Naija Cup",
    shortName = "Naija Cup",
    keeperDiveSpeedMs = 320,
    keeperSmartSaveChance = 0.34f,
    coinPerGoal = 22,
    perfectBonus = 50,
    crowdBannerColor = Color(0xFF166534),
    unlockMessage = "Big crowd! Score 3/5 to reach Africa Cup!",
  ),
  AFRICA_CUP(
    levelNumber = 4,
    displayName = "Africa Cup",
    shortName = "Africa Cup",
    keeperDiveSpeedMs = 285,
    keeperSmartSaveChance = 0.43f,
    coinPerGoal = 28,
    perfectBonus = 70,
    crowdBannerColor = Color(0xFFB45309),
    unlockMessage = "Fast keeper! Score 3/5 to reach World Final!",
  ),
  WORLD_FINAL(
    levelNumber = 5,
    displayName = "World Final",
    shortName = "World Final",
    keeperDiveSpeedMs = 250,
    keeperSmartSaveChance = 0.52f,
    coinPerGoal = 40,
    perfectBonus = 100,
    crowdBannerColor = Color(0xFF7E22CE),
    unlockMessage = "World Final! Show the world Naija football!",
  );

  companion object {
    fun byLevelNumber(level: Int): PenaltyTournamentLevel {
      return entries.getOrElse((level - 1).coerceIn(0, entries.lastIndex)) { STREET }
    }
  }
}

enum class JerseyColor(
  val label: String,
  val primary: Color,
  val secondary: Color,
  val numberColor: Color,
) {
  NAIJA_GREEN("Green", Color(0xFF16A34A), Color(0xFFFFFFFF), Color(0xFFFFFFFF)),
  SUPER_GOLD("Gold", Color(0xFFEAB308), Color(0xFF14532D), Color(0xFF14532D)),
  BLUE_EAGLE("Blue", Color(0xFF2563EB), Color(0xFFFFFFFF), Color(0xFFFFFFFF)),
  PEPPER_RED("Red", Color(0xFFDC2626), Color(0xFFFDE047), Color(0xFFFFFFFF)),
  ROYAL_WHITE("White", Color(0xFFF8FAFC), Color(0xFF15803D), Color(0xFF15803D)),
}

enum class KeeperLane {
  LEFT,
  CENTER,
  RIGHT,
}

enum class ShotOutcome {
  GOAL,
  SAVED,
  POST,
  WIDE,
}

data class PenaltyShotResult(
  val outcome: ShotOutcome,
  val targetX: Float, // normalized 0..1 across goal frame
  val targetY: Float, // normalized 0..1 from top crossbar to ground
  val keeperLane: KeeperLane,
  val power: Float, // 0..1
  val message: String,
  val voiceLine: String,
)
