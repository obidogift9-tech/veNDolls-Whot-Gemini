package com.example.model

import androidx.compose.ui.graphics.Color

enum class LudoColor(
  val displayName: String,
  val primary: Color,
  val lightTint: Color,
  val darkBorder: Color,
  val startGlobalIndex: Int,
  val homeBaseCoords: List<Pair<Int, Int>>,
  val homeColumnCoords: List<Pair<Int, Int>>,
  val finishCornerIndex: Int, // 0=Left(Red), 1=Top(Green), 2=Right(Yellow), 3=Bottom(Blue)
) {
  GREEN(
    displayName = "Green",
    primary = Color(0xFF16A34A),
    lightTint = Color(0xFFDCFCE7),
    darkBorder = Color(0xFF14532D),
    startGlobalIndex = 13,
    homeBaseCoords = listOf(10 to 1, 13 to 1, 10 to 4, 13 to 4),
    homeColumnCoords = listOf(7 to 1, 7 to 2, 7 to 3, 7 to 4, 7 to 5),
    finishCornerIndex = 1,
  ),
  RED(
    displayName = "Red",
    primary = Color(0xFFDC2626),
    lightTint = Color(0xFFFEE2E2),
    darkBorder = Color(0xFF7F1D1D),
    startGlobalIndex = 0,
    homeBaseCoords = listOf(1 to 1, 4 to 1, 1 to 4, 4 to 4),
    homeColumnCoords = listOf(1 to 7, 2 to 7, 3 to 7, 4 to 7, 5 to 7),
    finishCornerIndex = 0,
  ),
  YELLOW(
    displayName = "Yellow",
    primary = Color(0xFFEAB308),
    lightTint = Color(0xFFFEF9C3),
    darkBorder = Color(0xFF713F12),
    startGlobalIndex = 26,
    homeBaseCoords = listOf(10 to 10, 13 to 10, 10 to 13, 13 to 13),
    homeColumnCoords = listOf(13 to 7, 12 to 7, 11 to 7, 10 to 7, 9 to 7),
    finishCornerIndex = 2,
  ),
  BLUE(
    displayName = "Blue",
    primary = Color(0xFF2563EB),
    lightTint = Color(0xFFDBEAFE),
    darkBorder = Color(0xFF1E3A8A),
    startGlobalIndex = 39,
    homeBaseCoords = listOf(1 to 10, 4 to 10, 1 to 13, 4 to 13),
    homeColumnCoords = listOf(7 to 13, 7 to 12, 7 to 11, 7 to 10, 7 to 9),
    finishCornerIndex = 3,
  );

  fun oppositeColor(): LudoColor = when (this) {
    GREEN -> BLUE
    BLUE -> GREEN
    RED -> YELLOW
    YELLOW -> RED
  }

  companion object {
    fun fromNameOrDefault(name: String): LudoColor {
      return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: GREEN
    }
  }
}

object ClassicLudoRules {
  // Full standard 15x15 Ludo board:
  // -1 = in base yard
  // 0..50 = shared 52-cell outer loop (51 squares walked before entering home column)
  // 51..55 = 5-cell colored home column
  // 56 = FINISHED HOME!
  const val TRACK_LENGTH = 52
  const val OUTER_STEPS_BEFORE_HOME = 51
  const val HOME_COLUMN_LENGTH = 5
  const val FINISH_PROGRESS = OUTER_STEPS_BEFORE_HOME + HOME_COLUMN_LENGTH // 56
  const val TOKENS_PER_PLAYER = 4

  // All 4 start squares + 4 safe star squares on the 52-cell global track
  val SAFE_GLOBAL_INDICES = setOf(0, 8, 13, 21, 26, 34, 39, 47)

  // Clockwise 52-square outer track on the 15x15 grid
  val OUTER_COORDS_52: List<Pair<Int, Int>> = listOf(
    // Red arm (moving right) 0..4
    1 to 6, 2 to 6, 3 to 6, 4 to 6, 5 to 6,
    // Green arm (moving up) 5..10
    6 to 5, 6 to 4, 6 to 3, 6 to 2, 6 to 1, 6 to 0,
    // Top turn 11..12
    7 to 0, 8 to 0,
    // Green arm (moving down) 13..17 (13 = GREEN start)
    8 to 1, 8 to 2, 8 to 3, 8 to 4, 8 to 5,
    // Yellow arm (moving right) 18..23
    9 to 6, 10 to 6, 11 to 6, 12 to 6, 13 to 6, 14 to 6,
    // Right turn 24..25
    14 to 7, 14 to 8,
    // Yellow arm (moving left) 26..30 (26 = YELLOW start)
    13 to 8, 12 to 8, 11 to 8, 10 to 8, 9 to 8,
    // Blue arm (moving down) 31..36
    8 to 9, 8 to 10, 8 to 11, 8 to 12, 8 to 13, 8 to 14,
    // Bottom turn 37..38
    7 to 14, 6 to 14,
    // Blue arm (moving up) 39..43 (39 = BLUE start)
    6 to 13, 6 to 12, 6 to 11, 6 to 10, 6 to 9,
    // Red arm (moving left) 44..49
    5 to 8, 4 to 8, 3 to 8, 2 to 8, 1 to 8, 0 to 8,
    // Left turn 50..51
    0 to 7, 0 to 6,
  )

  fun globalIndex(progress: Int, color: LudoColor): Int? {
    if (progress !in 0 until OUTER_STEPS_BEFORE_HOME) return null
    return (progress + color.startGlobalIndex) % TRACK_LENGTH
  }

  fun isSafeProgress(progress: Int, color: LudoColor): Boolean {
    val g = globalIndex(progress, color) ?: return true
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
    moverColor: LudoColor,
    opponentProgress: Int,
    opponentColor: LudoColor,
  ): Boolean {
    val moverGlobal = globalIndex(moverNewProgress, moverColor) ?: return false
    val oppGlobal = globalIndex(opponentProgress, opponentColor) ?: return false
    if (moverGlobal in SAFE_GLOBAL_INDICES) return false
    return moverGlobal == oppGlobal
  }

  fun gridPosition(progress: Int, tokenIdx: Int, color: LudoColor): Pair<Float, Float> {
    return when {
      progress == -1 -> {
        val base = color.homeBaseCoords[tokenIdx.coerceIn(0, 3)]
        (base.first + 0.5f) to (base.second + 0.5f)
      }
      progress < OUTER_STEPS_BEFORE_HOME -> {
        val g = globalIndex(progress, color) ?: color.startGlobalIndex
        val cell = OUTER_COORDS_52[g]
        (cell.first + 0.5f) to (cell.second + 0.5f)
      }
      progress < FINISH_PROGRESS -> {
        val idx = (progress - OUTER_STEPS_BEFORE_HOME).coerceIn(0, HOME_COLUMN_LENGTH - 1)
        val cell = color.homeColumnCoords[idx]
        (cell.first + 0.5f) to (cell.second + 0.5f)
      }
      else -> {
        // Neat mini cluster inside the winning color's center triangle
        val slot = tokenIdx.coerceIn(0, 3)
        val off = (slot - 1.5f) * 0.28f
        when (color.finishCornerIndex) {
          0 -> (6.55f) to (7.5f + off)
          1 -> (7.5f + off) to (6.55f)
          2 -> (8.45f) to (7.5f + off)
          else -> (7.5f + off) to (8.45f)
        }
      }
    }
  }
}
