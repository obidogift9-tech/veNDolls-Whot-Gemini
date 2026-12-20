package com.example.ui.screens.hustle

import com.example.model.HustleCharacterPreset
import com.example.model.HustleMission
import com.example.model.HustleVehicleId
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Axis-aligned world collision box matching visible street obstacles
 * (Danfo bus, parked sports car, market stalls, roadside buildings).
 */
data class HustleObstacleBox(
  val id: String,
  val label: String,
  val minX: Float,
  val maxX: Float,
  val minY: Float,
  val maxY: Float,
)

/**
 * Street citizen placed in world coordinates (separate from background photo).
 */
data class HustleWorldNpc(
  val name: String,
  val shortName: String,
  val preset: HustleCharacterPreset,
  val worldX: Float,
  val worldY: Float,
  val slang: String,
  val coinTip: Int,
)

/**
 * Parked interactable vehicle on the Lagos street.
 */
data class HustleParkedVehicle(
  val id: String,
  val vehicle: HustleVehicleId,
  val worldX: Float,
  val worldY: Float,
)

/**
 * World target point for an active mission (shown on mini-map + auto-completes on arrival).
 */
data class HustleMissionMarker(
  val worldX: Float,
  val worldY: Float,
  val label: String,
)

/**
 * Pure Kotlin 3D-style Character Controller for Naija Hustle Life:
 * - Analog joystick direction + magnitude speed (small push = slow walk, full push = fast walk)
 * - Step-by-step stride phase synced to actual velocity (freezes on release)
 * - Run speed boost with light energy drain
 * - Jump upward velocity + gravity landing
 * - Smooth lerp camera follow (background scrolls opposite direction)
 * - Axis-separated sliding collision against Danfo, cars, market stalls, and buildings
 */
data class HustleControllerState(
  val x: Float = 0f,
  val y: Float = 0.08f,
  val z: Float = 0f, // height above street (jump altitude)
  val vz: Float = 0f, // vertical velocity
  val vx: Float = 0f,
  val vy: Float = 0f,
  val facingAngle: Float = 0f, // 0 = away (back), +PI/2 = right, -PI/2 = left, PI = toward camera (front)
  val turnLean: Float = 0f,
  val stridePhase: Float = 0f,
  val moveBlend: Float = 0f, // 0 = idle breathing stand, 1 = full active walk/run cycle
  val landingSquash: Float = 0f, // knee-bend cushion when landing from jump
  val idleTime: Float = 0f, // continuous clock for alive breathing & street NPCs
  val cameraX: Float = 0f,
  val cameraY: Float = 0.08f,
  val cameraBob: Float = 0f, // subtle live camera step cadence matching footsteps
  val roadScroll: Float = 0f,
  val energy: Float = 100f,
  val stamina: Float = 100f,
  val speedRatio: Float = 0f,
  val dustPulse: Float = 0f, // 0..1 triggers subtle street dust puff on landing / footsteps
)

object HustleCharacterController {
  const val PLAYER_HALF_W = 0.07f
  const val PLAYER_HALF_H = 0.045f
  const val WALK_MAX_SPEED_X = 0.036f
  const val WALK_MAX_SPEED_Y = 0.025f
  const val RUN_MULTIPLIER = 1.85f
  const val GRAVITY = 0.021f
  const val JUMP_IMPULSE = 0.148f
  const val NPC_INTERACT_RADIUS = 0.30f
  const val VEHICLE_INTERACT_RADIUS = 0.34f
  const val MISSION_COMPLETE_RADIUS = 0.15f

  // Visible Lagos street collision boxes (character stops or slides around them)
  val obstacles: List<HustleObstacleBox> = listOf(
    HustleObstacleBox("danfo_left", "Yellow Danfo", -0.96f, -0.44f, 0.25f, 0.50f),
    HustleObstacleBox("red_car_right", "Red Sports Car", 0.34f, 0.64f, 0.43f, 0.64f),
    HustleObstacleBox("market_stalls", "Market Stalls", 0.86f, 1.30f, 0.00f, 1.10f),
    HustleObstacleBox("left_buildings", "Roadside Buildings", -1.30f, -0.92f, 0.00f, 1.10f),
  )

  val worldNpcs: List<HustleWorldNpc> = listOf(
    HustleWorldNpc(
      name = "Ada (Stripe Chic)",
      shortName = "Ada",
      preset = HustleCharacterPreset.STRIPE_LADY,
      worldX = 0.72f,
      worldY = 0.24f,
      slang = "How far! Buy Plantain & Ankara at market, sell from Inventory for profit!",
      coinTip = 20,
    ),
    HustleWorldNpc(
      name = "Tobi (Fresh Guy)",
      shortName = "Tobi",
      preset = HustleCharacterPreset.SUNGLASS_GUY,
      worldX = 0.54f,
      worldY = 0.40f,
      slang = "Victoria Island & Lekki missions pay massive Coins once you level up!",
      coinTip = 25,
    ),
    HustleWorldNpc(
      name = "Chuka (Denim Oga)",
      shortName = "Chuka",
      preset = HustleCharacterPreset.DENIM_MAN,
      worldX = 0.74f,
      worldY = 0.66f,
      slang = "Keep restocking Mama Shop and upgrade to Grand Supermarket!",
      coinTip = 18,
    ),
    HustleWorldNpc(
      name = "Market Trader",
      shortName = "Trader",
      preset = HustleCharacterPreset.STRIPE_LADY,
      worldX = 0.74f,
      worldY = 0.82f,
      slang = "Fresh goods just land! Walk to the gold beacon to complete your mission!",
      coinTip = 15,
    ),
  )

  val parkedVehicles: List<HustleParkedVehicle> = listOf(
    HustleParkedVehicle("street_danfo", HustleVehicleId.DANFO, -0.32f, 0.36f),
    HustleParkedVehicle("street_okada", HustleVehicleId.OKADA, -0.18f, 0.60f),
  )

  fun markerForMission(mission: HustleMission): HustleMissionMarker = when (mission.id) {
    "del_market" -> HustleMissionMarker(0.70f, 0.76f, "Market")
    "pax_park" -> HustleMissionMarker(-0.20f, 0.58f, "Motor Park")
    "sell_shop" -> HustleMissionMarker(0.68f, 0.28f, "Shop")
    "help_vi" -> HustleMissionMarker(0.05f, 0.88f, "Victoria Island")
    "job_ikeja" -> HustleMissionMarker(0.48f, 0.36f, "Parcel")
    else -> HustleMissionMarker(-0.08f, 0.78f, "Tourist")
  }

  fun nearestNpc(x: Float, y: Float): HustleWorldNpc? {
    return worldNpcs.minByOrNull { hypot(it.worldX - x, it.worldY - y) }
      ?.takeIf { hypot(it.worldX - x, it.worldY - y) <= NPC_INTERACT_RADIUS }
  }

  fun nearestVehicle(x: Float, y: Float): HustleParkedVehicle? {
    return parkedVehicles.minByOrNull { hypot(it.worldX - x, it.worldY - y) }
      ?.takeIf { hypot(it.worldX - x, it.worldY - y) <= VEHICLE_INTERACT_RADIUS }
  }

  fun isNearMission(x: Float, y: Float, marker: HustleMissionMarker): Boolean {
    return hypot(marker.worldX - x, marker.worldY - y) <= MISSION_COMPLETE_RADIUS
  }

  fun step(
    state: HustleControllerState,
    joyX: Float,
    joyY: Float,
    isRunning: Boolean,
    drivingVehicle: HustleVehicleId?,
  ): HustleControllerState {
    val rawMag = hypot(joyX, joyY).coerceIn(0f, 1f)
    val moving = rawMag > 0.08f

    // Analog deadzone & normalized direction vector scaled by push magnitude
    val nx = if (moving) joyX else 0f
    val ny = if (moving) -joyY else 0f // joystick UP (negative screen Y) = forward (+world Y)

    val canSprint = isRunning && moving && (drivingVehicle != null || state.energy > 3f)
    val speedMult = when {
      drivingVehicle != null -> drivingVehicle.speedBoost * (if (isRunning) 1.32f else 1.0f)
      canSprint -> RUN_MULTIPLIER
      else -> 1.0f
    }

    // Leg stride animates strictly proportional to push speed & freezes cleanly when released!
    val nextStride = if (moving) {
      val stepRate = (0.18f + rawMag * 0.24f) * (if (canSprint) 1.55f else 1.0f)
      state.stridePhase + stepRate
    } else {
      state.stridePhase
    }

    // Planted-foot propulsion curve so motion feels pushed forward by steps (no ice sliding!)
    val stepPush = if (drivingVehicle != null) 1.0f else (0.76f + 0.24f * abs(kotlin.math.sin(nextStride)))
    val desiredVx = nx * WALK_MAX_SPEED_X * speedMult * stepPush
    val desiredVy = ny * WALK_MAX_SPEED_Y * speedMult * stepPush

    // Driving vehicles coast & accelerate smoothly; on foot, releasing joystick stops cleanly with zero sliding!
    val targetVx: Float
    val targetVy: Float
    if (drivingVehicle != null) {
      val accelRate = if (moving) 0.18f else 0.22f
      val blendedVx = state.vx + (desiredVx - state.vx) * accelRate
      val blendedVy = state.vy + (desiredVy - state.vy) * accelRate
      targetVx = if (!moving && abs(blendedVx) < 0.0008f) 0f else blendedVx
      targetVy = if (!moving && abs(blendedVy) < 0.0008f) 0f else blendedVy
    } else {
      targetVx = desiredVx
      targetVy = desiredVy
    }

    // Axis-separated sliding collision resolution (character stops or slides around obstacles!)
    val resolvedX = resolveAxisX(state.x, state.y, targetVx)
    val resolvedY = resolveAxisY(resolvedX, state.y, targetVy)

    val actualDx = resolvedX - state.x
    val actualDy = resolvedY - state.y
    val actualMoving = moving && (abs(actualDx) > 0.0005f || abs(actualDy) > 0.0005f)
    val actualSpeedRatio = if (actualMoving) rawMag else 0f

    // Smooth shortest-arc turning (0 = Back/Up, +PI/2 = Right, -PI/2 = Left, PI = Front/Down)
    val nextFacing = if (moving) {
      val targetAngle = kotlin.math.atan2(nx, ny)
      var diff = targetAngle - state.facingAngle
      while (diff > Math.PI.toFloat()) diff -= (Math.PI * 2.0).toFloat()
      while (diff < -Math.PI.toFloat()) diff += (Math.PI * 2.0).toFloat()
      state.facingAngle + diff * 0.24f
    } else {
      state.facingAngle
    }

    // Smooth turn lean follows horizontal steering input
    val nextLean = if (abs(nx) > 0.05f) {
      state.turnLean + (nx - state.turnLean) * 0.24f
    } else {
      state.turnLean * 0.78f
    }

    // Blend smoothly between live walk cycle (1) and natural breathing stand (0)
    val targetBlend = if (actualMoving) rawMag.coerceIn(0.35f, 1f) else 0f
    val nextBlend = state.moveBlend + (targetBlend - state.moveBlend) * 0.26f

    // Energy drains lightly when running on foot
    val nextEnergy = if (canSprint && drivingVehicle == null) {
      (state.energy - 0.14f).coerceAtLeast(0f)
    } else {
      state.energy
    }
    val nextStamina = if (canSprint && drivingVehicle == null) {
      (state.stamina - 0.55f).coerceAtLeast(0f)
    } else {
      (state.stamina + 0.40f).coerceAtMost(100f)
    }

    // Jump + gravity physics with soft knee-bend cushion & dust ring on landing!
    var nextZ = state.z + state.vz
    var nextVz = state.vz
    var nextSquash = state.landingSquash * 0.78f
    var nextDust = (state.dustPulse * 0.86f).coerceAtLeast(0f)
    if (nextZ > 0f || nextVz != 0f) {
      nextVz -= GRAVITY
      if (nextZ <= 0f) {
        nextZ = 0f
        nextVz = 0f
        nextSquash = 1.0f // trigger knee-bend landing cushion!
        nextDust = 1.0f // crisp Lagos street landing dust ring!
      }
    } else if (actualMoving && drivingVehicle == null) {
      val prevStepCross = kotlin.math.sin(state.stridePhase)
      val curStepCross = kotlin.math.sin(nextStride)
      if ((prevStepCross < 0f && curStepCross >= 0f) || (prevStepCross > 0f && curStepCross <= 0f)) {
        nextDust = if (canSprint) 0.72f else 0.36f
      }
    }

    // Smooth third-person camera follow with subtle look-ahead & walking step cadence bob!
    val lookAheadX = actualDx * 2.2f
    val lookAheadY = actualDy * 1.8f
    val nextCamX = state.cameraX + ((resolvedX + lookAheadX) - state.cameraX) * 0.13f
    val nextCamY = state.cameraY + ((resolvedY + lookAheadY) - state.cameraY) * 0.13f
    val targetBob = if (actualMoving && drivingVehicle == null && nextZ <= 0.005f) {
      abs(kotlin.math.sin(nextStride)) * (if (canSprint) 1.0f else 0.52f) * rawMag
    } else {
      0f
    }
    val nextCamBob = state.cameraBob + (targetBob - state.cameraBob) * 0.25f
    val nextScroll = state.roadScroll + actualDy * 3.0f

    return state.copy(
      x = resolvedX,
      y = resolvedY,
      z = nextZ,
      vz = nextVz,
      vx = actualDx,
      vy = actualDy,
      facingAngle = nextFacing,
      turnLean = nextLean,
      stridePhase = nextStride,
      moveBlend = nextBlend,
      landingSquash = nextSquash,
      idleTime = state.idleTime + 0.032f,
      cameraX = nextCamX,
      cameraY = nextCamY,
      cameraBob = nextCamBob,
      roadScroll = nextScroll,
      energy = nextEnergy,
      stamina = nextStamina,
      speedRatio = actualSpeedRatio,
      dustPulse = nextDust,
    )
  }

  fun triggerJump(state: HustleControllerState): HustleControllerState {
    return if (state.z <= 0.005f) state.copy(vz = JUMP_IMPULSE) else state
  }

  private fun resolveAxisX(curX: Float, curY: Float, dx: Float): Float {
    val candidate = (curX + dx).coerceIn(-0.88f, 0.84f)
    for (box in obstacles) {
      val overlapsY = (curY + PLAYER_HALF_H > box.minY) && (curY - PLAYER_HALF_H < box.maxY)
      if (!overlapsY) continue
      val overlapsX = (candidate + PLAYER_HALF_W > box.minX) && (candidate - PLAYER_HALF_W < box.maxX)
      if (overlapsX) {
        return if (dx > 0f) (box.minX - PLAYER_HALF_W).coerceAtMost(curX)
        else (box.maxX + PLAYER_HALF_W).coerceAtLeast(curX)
      }
    }
    return candidate
  }

  private fun resolveAxisY(curX: Float, curY: Float, dy: Float): Float {
    val candidate = (curY + dy).coerceIn(0f, 0.96f)
    for (box in obstacles) {
      val overlapsX = (curX + PLAYER_HALF_W > box.minX) && (curX - PLAYER_HALF_W < box.maxX)
      if (!overlapsX) continue
      val overlapsY = (candidate + PLAYER_HALF_H > box.minY) && (candidate - PLAYER_HALF_H < box.maxY)
      if (overlapsY) {
        return if (dy > 0f) (box.minY - PLAYER_HALF_H).coerceAtMost(curY)
        else (box.maxY + PLAYER_HALF_H).coerceAtLeast(curY)
      }
    }
    return candidate
  }
}
