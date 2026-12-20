package com.example.ui.screens.hustle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.HustleAvatarConfig
import com.example.model.HustleCharacterPreset
import com.example.model.HustleDistrict
import com.example.model.HustleVehicleColor
import com.example.model.HustleVehicleId
import kotlin.math.hypot

data class HustleStreetTraffic(
  val id: Int,
  val laneFraction: Float, // 0.14..0.46 road lane
  val depth: Float, // 0 (horizon) .. 1 (near camera)
  val speed: Float, // positive = toward camera, negative = away toward Victoria Island
  val kind: Int, // 0 = Yellow Danfo, 1 = Blue Sedan, 2 = Okada, 3 = Yellow Keke Napep, 4 = White SUV
)

data class HustleStreetNpc(
  val name: String,
  val preset: HustleCharacterPreset,
  val slang: String,
  val coinTip: Int = 15,
)

@Composable
fun HustleCityCanvas(
  avatar: HustleAvatarConfig,
  district: HustleDistrict,
  playerWorldX: Float, // -1 (left road) .. +1 (right sidewalk)
  playerDepth: Float, // 0 (near camera) .. 1 (further down street)
  cameraX: Float, // smoothed camera X
  cameraY: Float, // smoothed camera Y
  facingAngle: Float, // smooth 360/4-way facing angle (0=back, +PI/2=right, -PI/2=left, PI=front)
  turnLean: Float, // -1 .. +1
  walkPhase: Float,
  moveBlend: Float, // 0 (idle breathing stand) .. 1 (full walk/run stride)
  isRunning: Boolean,
  jumpLiftRatio: Float, // 0..1
  jumpVz: Float,
  landingSquash: Float,
  idleTime: Float,
  roadScroll: Float,
  traffic: List<HustleStreetTraffic>,
  missionMarker: HustleMissionMarker,
  drivingVehicle: HustleVehicleId?,
  drivingColor: HustleVehicleColor,
  cameraBob: Float = 0f,
  speedRatio: Float = 0f,
  dustPulse: Float = 0f,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .clipToBounds()
      .background(Color(0xFF0B192C))
      .testTag("hustle_city_canvas")
  ) {
    val boxW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
    val boxH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

    // Smooth third-person camera follows character & scrolls Lagos street OPPOSITE player motion + live step cadence bob!
    val cameraZoom = 1.12f + (cameraY * 0.28f) + (if (isRunning && moveBlend > 0.2f) 0.035f else 0f) + (if (drivingVehicle != null && speedRatio > 0.1f) 0.028f else 0f)
    val maxPanX = boxW * 0.14f
    val cameraPanX = (-cameraX * maxPanX).coerceIn(-maxPanX, maxPanX)
    val bobPx = cameraBob * boxH * 0.011f
    val cameraPanY = (cameraY * boxH * 0.088f) + bobPx

    // 1. Clean Realistic Lagos Street Background (NO baked UI, NO baked main character, Victoria Island fixed!)
    Box(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          scaleX = cameraZoom
          scaleY = cameraZoom
          translationX = cameraPanX
          translationY = cameraPanY
        }
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_hustle_city_clean),
        contentDescription = "Clean Lagos Street with Danfo, Market, Stadium, and Citizens",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      if (district != HustleDistrict.LAGOS_MAINLAND) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(district.skyTint.copy(alpha = 0.07f))
        )
      }
    }

    // 2. Alive Moving Street Layer: Scrolling dashes + Traffic + Mission Beacon + Live Human NPCs + BIG Player Rig!
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val horizonY = h * 0.44f

      // Subtle flying birds across Lagos sky & warm sunlit afternoon dust motes
      for (b in 0..2) {
        val bx = ((idleTime * (18f + b * 7f) + b * 240f) % (w + 160f)) - 80f
        val by = h * (0.11f + b * 0.045f) + kotlin.math.sin(idleTime * 2.1f + b * 1.4f) * 8f
        val flap = kotlin.math.sin(idleTime * (7.5f + b * 1.2f) + b) * 6f
        val birdPath = Path().apply {
          moveTo(bx - 11f, by + flap)
          quadraticTo(bx - 4f, by - 5f, bx, by)
          quadraticTo(bx + 4f, by - 5f, bx + 11f, by + flap)
        }
        drawPath(birdPath, Color(0xFF1E293B).copy(alpha = 0.42f), style = Stroke(width = 2f))
      }

      // Scrolling road dashes synced directly with player's footsteps forward/backward
      val dashPhase = ((roadScroll * 240f) % 64f + 64f) % 64f
      val laneTopX = w * 0.43f - cameraX * w * 0.06f
      val laneBotX = w * 0.40f - cameraX * w * 0.11f
      for (i in 0..5) {
        val t0 = ((i * 64f + dashPhase) / 384f).coerceIn(0f, 1f)
        val t1 = ((i * 64f + dashPhase + 28f) / 384f).coerceIn(0f, 1f)
        val p0 = t0 * t0
        val p1 = t1 * t1
        val y0 = horizonY + (h - horizonY) * (0.08f + p0 * 0.90f)
        val y1 = horizonY + (h - horizonY) * (0.08f + p1 * 0.90f)
        val x0 = laneTopX + (laneBotX - laneTopX) * p0
        val x1 = laneTopX + (laneBotX - laneTopX) * p1
        drawLine(
          color = Color.White.copy(alpha = (0.16f + p0 * 0.28f)),
          start = Offset(x0, y0),
          end = Offset(x1, y1),
          strokeWidth = 2f + p0 * 5f,
        )
      }

      // Subtle speed streaks along edges when sprinting or cruising fast in a vehicle!
      val fastRatio = if (drivingVehicle != null) speedRatio else if (isRunning) speedRatio * 0.85f else 0f
      if (fastRatio > 0.35f) {
        val streakAlpha = (fastRatio - 0.35f) * 0.34f
        for (i in 0..5) {
          val sideX = if (i % 2 == 0) w * (0.04f + (i * 0.015f)) else w * (0.96f - (i * 0.015f))
          val sPhase = ((idleTime * 4.5f + i * 0.31f) % 1f)
          val sy = horizonY + sPhase * (h - horizonY)
          drawLine(
            color = Color.White.copy(alpha = streakAlpha * (1f - sPhase)),
            start = Offset(sideX, sy),
            end = Offset(sideX, sy + 26f + fastRatio * 24f),
            strokeWidth = 2.4f,
          )
        }
      }

      // World-space Mission Target Beacon on street floor (walk here to auto-complete!)
      val mScreenX = w * 0.46f + (missionMarker.worldX - cameraX * 0.42f) * (w * 0.25f)
      val mScreenY = h * (0.95f - missionMarker.worldY * 0.22f)
      val pulse = 0.72f + 0.28f * kotlin.math.sin(idleTime * 5.2f)
      drawOval(
        color = Color(0xFFFACC15).copy(alpha = 0.26f * pulse),
        topLeft = Offset(mScreenX - 36f * pulse, mScreenY - 12f * pulse),
        size = Size(72f * pulse, 24f * pulse),
      )
      drawOval(
        color = Color(0xFFFACC15),
        topLeft = Offset(mScreenX - 24f, mScreenY - 8f),
        size = Size(48f, 16f),
        style = Stroke(width = 3f),
      )
      drawCircle(Color(0xFFFACC15).copy(alpha = 0.9f), radius = 5.5f, center = Offset(mScreenX, mScreenY - 26f - 6f * pulse))

      // Alive two-way Lagos traffic: Danfos, Okadas, Keke Napep, Sedans & SUVs with lights & exhaust puffs!
      traffic.sortedBy { it.depth }.forEach { car ->
        val p = car.depth * car.depth
        val roadBob = kotlin.math.sin(idleTime * 11f + car.id * 1.7f) * (1.2f + p * 2.4f)
        val laneWeave = if (car.kind == 2) kotlin.math.sin(idleTime * 2.2f + car.id) * 0.025f else 0f
        val y = horizonY + (h - horizonY) * (0.05f + p * 0.56f) + roadBob
        val x = w * (0.37f - p * 0.14f) + ((car.laneFraction + laneWeave) - 0.28f) * w * (0.16f + p * 0.22f) - cameraX * w * 0.06f
        val carW = w * (0.032f + p * 0.125f)
        drawMiniStreetVehicle(x, y, carW, car.kind, comingTowardCamera = car.speed >= 0f, time = idleTime + car.id * 0.9f)
      }

      // Live walking distant pedestrians & Lagos street hawker (swinging legs, arms & carried tray!)
      val p1Pos = (idleTime * 0.035f) % 0.18f
      val p2Pos = (0.18f - ((idleTime * 0.028f) % 0.18f))
      val p3Pos = (idleTime * 0.022f + 0.09f) % 0.18f
      drawMiniPedestrian(
        cx = w * (0.50f + p1Pos) - cameraX * w * 0.06f,
        feetY = h * 0.565f,
        h = h * 0.095f,
        shirtColor = Color(0xFF2563EB),
        walkPhase = idleTime * 5.2f,
        carryTray = false,
      )
      drawMiniPedestrian(
        cx = w * (0.52f + p2Pos) - cameraX * w * 0.07f,
        feetY = h * 0.605f,
        h = h * 0.112f,
        shirtColor = Color(0xFFD97706),
        walkPhase = idleTime * 4.6f + 1.1f,
        carryTray = true, // classic Lagos street hawker carrying Gala/water tray!
      )
      drawMiniPedestrian(
        cx = w * (0.63f + p3Pos * 0.5f) - cameraX * w * 0.07f,
        feetY = h * 0.585f,
        h = h * 0.102f,
        shirtColor = Color(0xFF059669),
        walkPhase = idleTime * 4.9f + 2.4f,
        carryTray = false,
      )

      // 3 ALIVE PATROLLING STREET CITIZENS (walk, turn left/right smoothly, pause & breathe naturally!)
      val npcConfigs = listOf(
        Triple(HustleCharacterPreset.DENIM_MAN, 0.72f to 0.68f, 0.24f), // Chuka (further up right)
        Triple(HustleCharacterPreset.SUNGLASS_GUY, 0.65f to 0.44f, 0.30f), // Tobi (mid right)
        Triple(HustleCharacterPreset.STRIPE_LADY, 0.79f to 0.08f, 0.45f), // Ada (foreground right)
      )
      npcConfigs.forEachIndexed { idx, (preset, pos, baseHFrac) ->
        val npcAvatar = HustleAvatarConfig(
          preset = preset,
          gender = preset.gender,
          skinTone = preset.defaultSkin,
          hairStyle = preset.defaultHair,
          shirtStyle = preset.defaultShirt,
          trouserColor = preset.defaultTrousers,
          shoeColor = preset.defaultShoes,
          glassesStyle = preset.defaultGlasses,
        )
        val patrolRate = 0.52f + idx * 0.12f
        val patrolWave = kotlin.math.sin(idleTime * patrolRate + idx * 1.9f)
        val patrolVel = kotlin.math.cos(idleTime * patrolRate + idx * 1.9f)
        val isPaused = kotlin.math.abs(patrolVel) < 0.22f
        val strollBlend = if (isPaused) 0.08f else (0.55f + kotlin.math.abs(patrolVel) * 0.35f).coerceIn(0f, 0.90f)
        val npcX = w * pos.first + patrolWave * (w * 0.048f) - cameraX * (w * (0.07f + idx * 0.015f))
        val npcY = h * (0.96f - pos.second * 0.18f)
        val npcFacing = when {
          isPaused -> Math.PI.toFloat() - 0.15f
          patrolVel >= 0f -> (Math.PI / 2.0).toFloat() * 0.85f
          else -> -(Math.PI / 2.0).toFloat() * 0.85f
        }
        drawLiveHumanRig(
          cx = npcX,
          feetY = npcY,
          scaleHeight = h * (baseHFrac + cameraY * 0.04f),
          avatar = npcAvatar,
          facingAngle = npcFacing,
          stridePhase = idleTime * (if (isPaused) 0.2f else 3.8f + idx * 0.35f) + idx,
          moveBlend = strollBlend,
          isRunning = false,
          jumpLift = 0f,
          jumpVz = 0f,
          landingSquash = 0f,
          idleTime = idleTime + idx * 1.3f,
          showShadow = true,
        )
      }

      // Warm golden Lagos sunlight dust motes floating slowly
      for (m in 0..7) {
        val mx = ((m * 173f + idleTime * (12f + m * 2f)) % w)
        val my = ((m * 97f + kotlin.math.sin(idleTime * 0.9f + m) * 28f) % (h * 0.72f)).coerceAtLeast(10f)
        drawCircle(
          color = Color(0xFFFEF08A).copy(alpha = 0.22f + 0.12f * kotlin.math.sin(idleTime * 2f + m)),
          radius = 2f + (m % 3),
          center = Offset(mx, my),
        )
      }

      // 4. BIG & CLEAR Separate Main Player Character (Articulated Multi-Joint Rig w/ Suit & Gold Tie!)
      val playerScreenX = w * 0.47f + (playerWorldX - cameraX * 0.45f) * (w * 0.27f)
      val playerFeetY = h * (0.97f - playerDepth * 0.17f)
      val depthScale = (1f - playerDepth * 0.20f).coerceIn(0.74f, 1.04f)
      val jumpLiftPx = jumpLiftRatio * h * 0.19f

      // Subtle Lagos footstep / jump-landing dust puff under player shoes
      if (dustPulse > 0.04f && drivingVehicle == null) {
        val ringW = w * (0.04f + (1f - dustPulse) * 0.07f) * depthScale
        drawOval(
          color = Color(0xFFE7E5E4).copy(alpha = dustPulse * 0.42f),
          topLeft = Offset(playerScreenX - ringW, playerFeetY - 12f * depthScale),
          size = Size(ringW * 2f, 20f * depthScale),
        )
      }

      if (drivingVehicle != null) {
        drawPlayerVehicleRear(
          cx = playerScreenX,
          groundY = playerFeetY,
          scaleW = minOf(w, h) * (if (drivingVehicle == HustleVehicleId.DANFO) 0.56f else 0.48f) * depthScale,
          vehicle = drivingVehicle,
          paintColor = drivingColor,
          avatar = avatar,
          jumpLift = jumpLiftPx * 0.35f,
          turnLean = turnLean,
          moveTime = idleTime,
          speedRatio = speedRatio,
        )
      } else {
        drawLiveHumanRig(
          cx = playerScreenX,
          feetY = playerFeetY,
          scaleHeight = h * 0.62f * depthScale,
          avatar = avatar,
          facingAngle = facingAngle,
          stridePhase = walkPhase,
          moveBlend = moveBlend,
          isRunning = isRunning,
          jumpLift = jumpLiftPx,
          jumpVz = jumpVz,
          landingSquash = landingSquash,
          idleTime = idleTime,
          showShadow = true,
        )
      }
    }
  }
}

private fun DrawScope.drawMiniStreetVehicle(
  cx: Float,
  groundY: Float,
  w: Float,
  kind: Int,
  comingTowardCamera: Boolean,
  time: Float,
) {
  drawOval(Color.Black.copy(alpha = 0.28f), Offset(cx - w * 0.5f, groundY - w * 0.08f), Size(w, w * 0.14f))
  // Exhaust puff trailing vehicle
  val puff = (time * 2.2f) % 1f
  drawCircle(
    color = Color(0xFFE2E8F0).copy(alpha = (1f - puff) * 0.18f),
    radius = w * (0.05f + puff * 0.09f),
    center = Offset(cx - w * 0.22f, groundY - w * 0.09f - puff * w * 0.10f),
  )

  val lightColor = if (comingTowardCamera) Color(0xFFFEF08A) else Color(0xFFEF4444)
  when (kind) {
    0 -> { // Iconic Lagos Yellow Danfo
      val h = w * 0.85f
      drawRoundRect(Color(0xFFFACC15), Offset(cx - w * 0.45f, groundY - h), Size(w * 0.90f, h * 0.86f), CornerRadius(6f))
      drawRect(Color(0xFF111827), Offset(cx - w * 0.45f, groundY - h * 0.42f), Size(w * 0.90f, h * 0.08f))
      drawRect(Color(0xFF111827), Offset(cx - w * 0.45f, groundY - h * 0.31f), Size(w * 0.90f, h * 0.05f))
      drawRoundRect(Color(0xFF0F172A), Offset(cx - w * 0.35f, groundY - h * 0.86f), Size(w * 0.70f, h * 0.34f), CornerRadius(4f))
      drawCircle(lightColor.copy(alpha = 0.85f), radius = w * 0.065f, center = Offset(cx - w * 0.28f, groundY - h * 0.18f))
      drawCircle(lightColor.copy(alpha = 0.85f), radius = w * 0.065f, center = Offset(cx + w * 0.28f, groundY - h * 0.18f))
    }
    1 -> { // Blue Private Sedan
      val h = w * 0.50f
      drawRoundRect(Color(0xFF2563EB), Offset(cx - w * 0.45f, groundY - h * 0.65f), Size(w * 0.90f, h * 0.52f), CornerRadius(6f))
      drawRoundRect(Color(0xFF1E3A8A), Offset(cx - w * 0.32f, groundY - h), Size(w * 0.64f, h * 0.44f), CornerRadius(6f))
      drawCircle(lightColor.copy(alpha = 0.82f), radius = w * 0.055f, center = Offset(cx - w * 0.28f, groundY - h * 0.35f))
      drawCircle(lightColor.copy(alpha = 0.82f), radius = w * 0.055f, center = Offset(cx + w * 0.28f, groundY - h * 0.35f))
    }
    2 -> { // Okada Bike with rider bob
      val h = w * 0.88f
      val bob = kotlin.math.sin(time * 9f) * w * 0.025f
      drawRoundRect(Color(0xFF18181B), Offset(cx - w * 0.16f, groundY - h * 0.40f), Size(w * 0.32f, h * 0.40f), CornerRadius(5f))
      drawRoundRect(Color(0xFF16A34A), Offset(cx - w * 0.24f, groundY - h * 0.76f + bob), Size(w * 0.48f, h * 0.38f), CornerRadius(6f))
      drawCircle(Color(0xFF4A2B18), radius = w * 0.16f, center = Offset(cx, groundY - h * 0.88f + bob))
      drawCircle(lightColor.copy(alpha = 0.85f), radius = w * 0.06f, center = Offset(cx, groundY - h * 0.28f))
    }
    3 -> { // Classic Yellow Keke Napep Tricycle
      val h = w * 0.72f
      drawRoundRect(Color(0xFF18181B), Offset(cx - w * 0.38f, groundY - h * 0.26f), Size(w * 0.76f, h * 0.26f), CornerRadius(5f))
      drawRoundRect(Color(0xFFEAB308), Offset(cx - w * 0.42f, groundY - h * 0.72f), Size(w * 0.84f, h * 0.50f), CornerRadius(8f))
      drawRoundRect(Color(0xFF1E293B), Offset(cx - w * 0.34f, groundY - h * 0.96f), Size(w * 0.68f, h * 0.28f), CornerRadius(8f))
      drawCircle(lightColor.copy(alpha = 0.85f), radius = w * 0.06f, center = Offset(cx, groundY - h * 0.44f))
    }
    else -> { // White Lagos SUV
      val h = w * 0.66f
      drawRoundRect(Color(0xFFF1F5F9), Offset(cx - w * 0.46f, groundY - h * 0.70f), Size(w * 0.92f, h * 0.56f), CornerRadius(7f))
      drawRoundRect(Color(0xFF334155), Offset(cx - w * 0.36f, groundY - h), Size(w * 0.72f, h * 0.36f), CornerRadius(6f))
      drawCircle(lightColor.copy(alpha = 0.85f), radius = w * 0.06f, center = Offset(cx - w * 0.30f, groundY - h * 0.38f))
      drawCircle(lightColor.copy(alpha = 0.85f), radius = w * 0.06f, center = Offset(cx + w * 0.30f, groundY - h * 0.38f))
    }
  }
}

private fun DrawScope.drawMiniPedestrian(
  cx: Float,
  feetY: Float,
  h: Float,
  shirtColor: Color,
  walkPhase: Float,
  carryTray: Boolean,
) {
  val w = h * 0.34f
  val swing = kotlin.math.sin(walkPhase) * w * 0.26f
  val bob = kotlin.math.abs(kotlin.math.sin(walkPhase)) * h * 0.032f
  val baseY = feetY - bob
  drawOval(Color.Black.copy(alpha = 0.25f), Offset(cx - w * 0.6f, feetY - h * 0.04f), Size(w * 1.2f, h * 0.08f))
  // Swinging legs
  drawLine(
    Color(0xFF1E293B),
    Offset(cx - w * 0.20f, baseY - h * 0.40f),
    Offset(cx - w * 0.20f + swing, baseY),
    strokeWidth = w * 0.28f,
  )
  drawLine(
    Color(0xFF0F172A),
    Offset(cx + w * 0.20f, baseY - h * 0.40f),
    Offset(cx + w * 0.20f - swing, baseY),
    strokeWidth = w * 0.28f,
  )
  // Swinging arms
  drawLine(
    shirtColor,
    Offset(cx - w * 0.48f, baseY - h * 0.72f),
    Offset(cx - w * 0.56f - swing * 0.8f, baseY - h * 0.44f),
    strokeWidth = w * 0.18f,
  )
  drawLine(
    shirtColor,
    Offset(cx + w * 0.48f, baseY - h * 0.72f),
    Offset(cx + w * 0.56f + swing * 0.8f, baseY - h * 0.44f),
    strokeWidth = w * 0.18f,
  )
  // Torso & Head
  drawRoundRect(shirtColor, Offset(cx - w * 0.48f, baseY - h * 0.76f), Size(w * 0.96f, h * 0.38f), CornerRadius(6f))
  drawCircle(Color(0xFF5C341E), radius = w * 0.36f, center = Offset(cx, baseY - h * 0.88f))
  // Optional street hawker tray on head (classic Lagos street vibe!)
  if (carryTray) {
    drawRoundRect(Color(0xFFFACC15), Offset(cx - w * 0.68f, baseY - h * 1.07f), Size(w * 1.36f, h * 0.09f), CornerRadius(4f))
    drawRoundRect(Color(0xFFF8FAFC), Offset(cx - w * 0.48f, baseY - h * 1.15f), Size(w * 0.96f, h * 0.08f), CornerRadius(3f))
  }
}

@Composable
fun VirtualJoystick(
  onMove: (Offset) -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 104.dp,
) {
  val density = LocalDensity.current
  val maxRadiusPx = remember(density, size) { with(density) { (size * 0.36f).toPx() } }
  var knobOffset by remember { mutableStateOf(Offset.Zero) }

  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(Color(0xAA0F172A))
      .border(2.5.dp, Color.White.copy(alpha = 0.86f), CircleShape)
      .pointerInput(maxRadiusPx) {
        detectDragGestures(
          onDragEnd = {
            knobOffset = Offset.Zero
            onMove(Offset.Zero)
          },
          onDragCancel = {
            knobOffset = Offset.Zero
            onMove(Offset.Zero)
          },
          onDrag = { change, dragAmount ->
            change.consume()
            val candidate = knobOffset + dragAmount
            val dist = hypot(candidate.x, candidate.y)
            val clamped = if (dist > maxRadiusPx && dist > 0f) {
              Offset(candidate.x / dist * maxRadiusPx, candidate.y / dist * maxRadiusPx)
            } else {
              candidate
            }
            knobOffset = clamped
            onMove(Offset(clamped.x / maxRadiusPx, clamped.y / maxRadiusPx))
          },
        )
      }
      .testTag("hustle_joystick")
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val center = Offset(this.size.width / 2f, this.size.height / 2f)
      val r = this.size.minDimension * 0.40f
      val triColor = Color.White.copy(alpha = 0.78f)
      for (dir in listOf(Offset(0f, -r), Offset(0f, r), Offset(-r, 0f), Offset(r, 0f))) {
        drawCircle(triColor, radius = 4f, center = center + dir)
      }
      drawCircle(Color.White.copy(alpha = 0.32f), radius = r * 0.66f, center = center, style = Stroke(2f))
      drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8))),
        radius = this.size.minDimension * 0.23f,
        center = center + knobOffset,
      )
      drawCircle(Color.White, radius = this.size.minDimension * 0.23f, center = center + knobOffset, style = Stroke(2f))
    }
  }
}

@Composable
fun HustleMiniMap(
  playerWorldX: Float,
  playerDepth: Float,
  missionMarker: HustleMissionMarker,
  modifier: Modifier = Modifier,
) {
  Canvas(
    modifier = modifier
      .size(68.dp)
      .clip(CircleShape)
      .background(Color(0xFF1F2937))
      .border(2.5.dp, Color(0xFFFFC107), CircleShape)
  ) {
    val w = size.width
    val h = size.height
    val scrollShift = (playerDepth * 18f) % 24f

    drawRect(Color(0xFF14532D), Offset(0f, 0f), Size(w * 0.32f, h))
    drawRect(Color(0xFF166534), Offset(w * 0.68f, h * 0.1f), Size(w * 0.34f, h * 0.85f))

    drawRect(Color(0xFF475569), Offset(w * 0.32f, 0f), Size(w * 0.28f, h))
    for (i in -1..4) {
      val ry = i * 24f + scrollShift
      drawRect(Color(0xFF64748B), Offset(0f, ry), Size(w, 6f))
    }

    // Player & mission positions mapped onto mini-map
    val px = w * (0.50f + playerWorldX * 0.34f)
    val py = h * (0.82f - playerDepth * 0.62f)
    val mx = w * (0.50f + missionMarker.worldX * 0.34f)
    val my = h * (0.82f - missionMarker.worldY * 0.62f)

    // Direction guide line from player to mission target
    drawLine(
      color = Color(0xFFFACC15).copy(alpha = 0.72f),
      start = Offset(px, py),
      end = Offset(mx, my),
      strokeWidth = 2f,
    )

    // Static street dots (Danfo/Shop/Market)
    drawCircle(Color(0xFFEF4444), radius = 3f, center = Offset(w * 0.66f, h * 0.50f))
    drawCircle(Color(0xFF38BDF8), radius = 3f, center = Offset(w * 0.28f, h * 0.58f))

    // Gold Mission Target marker
    drawCircle(Color(0xFFFACC15).copy(alpha = 0.35f), radius = 7f, center = Offset(mx, my))
    drawCircle(Color(0xFFFACC15), radius = 4f, center = Offset(mx, my))

    // Player arrow
    val tri = Path().apply {
      moveTo(px, py - 8f)
      lineTo(px - 6f, py + 6f)
      lineTo(px + 6f, py + 6f)
      close()
    }
    drawPath(tri, Color(0xFF22C55E))
    drawPath(tri, Color.White, style = Stroke(1.5f))
  }
}
