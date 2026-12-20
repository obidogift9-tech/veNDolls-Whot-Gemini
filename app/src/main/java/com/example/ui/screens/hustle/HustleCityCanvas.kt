package com.example.ui.screens.hustle

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CityBuilding
import com.example.model.CityLocationId
import com.example.model.HairStyle
import com.example.model.HustleAvatarConfig
import com.example.model.HustleMission
import com.example.model.NaijaCityWorld
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDeep
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class CityNpc(
  val x: Float,
  val y: Float,
  val color: Color,
)

@Composable
fun HustleCityCanvas(
  playerX: Float,
  playerY: Float,
  walkCycle: Float,
  facingAngle: Float,
  avatar: HustleAvatarConfig,
  hasBike: Boolean,
  hasDanfo: Boolean,
  hasCar: Boolean,
  activeMission: HustleMission?,
  nearestBuilding: CityBuilding?,
  pulsePhase: Float,
  wavePhase: Float,
  npcs: List<CityNpc>,
  modifier: Modifier = Modifier,
) {
  val labelPaint = remember {
    Paint().apply {
      isAntiAlias = true
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
  }
  val badgePaint = remember {
    Paint().apply {
      isAntiAlias = true
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
  }

  Canvas(modifier = modifier.fillMaxSize()) {
    val vw = size.width
    val vh = size.height

    // Smooth camera centered on player, clamped inside the world bounds
    val camX = (playerX - vw / 2f).coerceIn(0f, (NaijaCityWorld.WORLD_WIDTH - vw).coerceAtLeast(0f))
    val camY = (playerY - vh / 2f).coerceIn(0f, (NaijaCityWorld.WORLD_HEIGHT - vh).coerceAtLeast(0f))

    // Center world nicely on wide tablets larger than WORLD_WIDTH
    val offsetX = if (vw > NaijaCityWorld.WORLD_WIDTH) (vw - NaijaCityWorld.WORLD_WIDTH) / 2f else -camX
    val offsetY = if (vh > NaijaCityWorld.WORLD_HEIGHT) (vh - NaijaCityWorld.WORLD_HEIGHT) / 2f else -camY

    fun sx(wx: Float) = wx + offsetX
    fun sy(wy: Float) = wy + offsetY

    // Base vibrant grass / warm tropical ground
    drawRect(color = Color(0xFF3F8F4D), size = size)

    // Sandy Beach apron + Ocean waves in bottom-right corner
    drawRoundRect(
      color = Color(0xFFF6D58E),
      topLeft = Offset(sx(1035f), sy(785f)),
      size = Size(565f, 435f),
      cornerRadius = CornerRadius(48f, 48f),
    )
    drawRect(
      color = Color(0xFF0284C7),
      topLeft = Offset(sx(1235f), sy(855f)),
      size = Size(365f, 365f),
    )
    for (w in 0..3) {
      val waveX = sx(1250f + w * 28f + sin(wavePhase + w) * 14f)
      drawLine(
        color = Color.White.copy(alpha = 0.55f),
        start = Offset(waveX, sy(875f)),
        end = Offset(waveX, sy(1185f)),
        strokeWidth = 6f,
      )
    }

    // Main asphalt road grid
    val roadColor = Color(0xFF334155)
    val sidewalkColor = Color(0xFFCBD5E1)
    // Horizontal roads
    drawRect(sidewalkColor, Offset(sx(0f), sy(335f)), Size(NaijaCityWorld.WORLD_WIDTH, 118f))
    drawRect(roadColor, Offset(sx(0f), sy(350f)), Size(NaijaCityWorld.WORLD_WIDTH, 88f))
    drawRect(sidewalkColor, Offset(sx(0f), sy(685f)), Size(NaijaCityWorld.WORLD_WIDTH, 118f))
    drawRect(roadColor, Offset(sx(0f), sy(700f)), Size(NaijaCityWorld.WORLD_WIDTH, 88f))
    // Vertical roads
    drawRect(sidewalkColor, Offset(sx(435f), sy(0f)), Size(134f, NaijaCityWorld.WORLD_HEIGHT))
    drawRect(roadColor, Offset(sx(452f), sy(0f)), Size(100f, NaijaCityWorld.WORLD_HEIGHT))
    drawRect(sidewalkColor, Offset(sx(965f), sy(0f)), Size(134f, NaijaCityWorld.WORLD_HEIGHT))
    drawRect(roadColor, Offset(sx(982f), sy(0f)), Size(100f, NaijaCityWorld.WORLD_HEIGHT))

    // Yellow road dashes
    val dashColor = Color(0xFFFACC15)
    var x = 20f
    while (x < NaijaCityWorld.WORLD_WIDTH) {
      drawLine(dashColor, Offset(sx(x), sy(394f)), Offset(sx(x + 34f), sy(394f)), 4f)
      drawLine(dashColor, Offset(sx(x), sy(744f)), Offset(sx(x + 34f), sy(744f)), 4f)
      x += 68f
    }
    var y = 20f
    while (y < NaijaCityWorld.WORLD_HEIGHT) {
      drawLine(dashColor, Offset(sx(502f), sy(y)), Offset(sx(502f), sy(y + 34f)), 4f)
      drawLine(dashColor, Offset(sx(1032f), sy(y)), Offset(sx(1032f), sy(y + 34f)), 4f)
      y += 68f
    }

    // Palm trees & tropical bushes for lush Naija atmosphere
    val palmSpots = listOf(
      60f to 310f, 395f to 480f, 920f to 480f, 1105f to 325f,
      1155f to 930f, 1140f to 1060f, 55f to 1090f, 925f to 1060f,
      410f to 120f, 935f to 120f,
    )
    palmSpots.forEach { (px, py) ->
      val tx = sx(px)
      val ty = sy(py)
      drawCircle(Color.Black.copy(alpha = 0.2f), 26f, Offset(tx + 6f, ty + 8f))
      drawCircle(Color(0xFF14532D), 25f, Offset(tx, ty))
      drawCircle(Color(0xFF22C55E), 16f, Offset(tx - 4f, ty - 4f))
      drawCircle(Color(0xFF4ADE80), 8f, Offset(tx + 5f, ty - 5f))
    }

    // Parked yellow Danfo & okada visual details at Motor Park
    drawRoundRect(Color(0xFFFACC15), Offset(sx(610f), sy(235f)), Size(86f, 40f), CornerRadius(10f, 10f))
    drawRect(Color(0xFF1E293B), Offset(sx(620f), sy(248f)), Size(66f, 6f))
    drawRoundRect(Color(0xFFEF4444), Offset(sx(855f), sy(244f)), Size(48f, 22f), CornerRadius(8f, 8f))

    // Colorful market umbrellas at Balogun Market
    listOf(Color(0xFFDC2626), Color(0xFF2563EB), Color(0xFFEAB308), Color(0xFF16A34A)).forEachIndexed { idx, c ->
      val ux = sx(140f + idx * 72f)
      val uy = sy(245f)
      drawCircle(c, 22f, Offset(ux, uy))
      drawCircle(Color.White.copy(alpha = 0.7f), 5f, Offset(ux, uy))
    }

    // All 9 City Buildings
    NaijaCityWorld.buildings.forEach { b ->
      val bx = sx(b.x)
      val by = sy(b.y)
      val isMissionTarget = activeMission?.targetLocation == b.id
      val isNearest = nearestBuilding?.id == b.id

      // Shadow
      drawRoundRect(
        color = Color.Black.copy(alpha = 0.28f),
        topLeft = Offset(bx + 8f, by + 10f),
        size = Size(b.width, b.height),
        cornerRadius = CornerRadius(18f, 18f),
      )
      // Building Wall
      drawRoundRect(
        color = if (b.id == CityLocationId.BEACH) Color.Transparent else b.wallColor,
        topLeft = Offset(bx, by),
        size = Size(b.width, b.height),
        cornerRadius = CornerRadius(18f, 18f),
      )
      // Roof
      if (b.id != CityLocationId.BEACH) {
        drawRoundRect(
          color = b.roofColor,
          topLeft = Offset(bx, by),
          size = Size(b.width, b.height * 0.62f),
          cornerRadius = CornerRadius(18f, 18f),
        )
        drawRoundRect(
          color = CrispWhite.copy(alpha = 0.28f),
          topLeft = Offset(bx + 6f, by + 6f),
          size = Size(b.width - 12f, b.height * 0.50f),
          cornerRadius = CornerRadius(14f, 14f),
          style = Stroke(width = 2f),
        )
      } else {
        // Beach umbrellas & boardwalk hut
        drawRoundRect(
          color = Color(0xFFB45309),
          topLeft = Offset(bx + 20f, by + 20f),
          size = Size(110f, 80f),
          cornerRadius = CornerRadius(12f, 12f),
        )
        drawCircle(Color(0xFFEF4444), 26f, Offset(bx + 70f, by + 170f))
        drawCircle(Color(0xFFFACC15), 24f, Offset(bx + 120f, by + 230f))
      }

      // Highlight border when near or mission target
      if (isNearest || isMissionTarget) {
        drawRoundRect(
          color = if (isNearest) NaijaGold else Color(0xFF38BDF8),
          topLeft = Offset(bx - 4f, by - 4f),
          size = Size(b.width + 8f, b.height + 8f),
          cornerRadius = CornerRadius(20f, 20f),
          style = Stroke(width = 5f),
        )
      }

      // Door mat + pulsing beacon
      val dx = sx(b.doorX)
      val dy = sy(b.doorY)
      val pulseRadius = 24f + sin(pulsePhase) * 6f
      drawCircle(
        color = when {
          isNearest -> NaijaGold.copy(alpha = 0.55f)
          isMissionTarget -> Color(0xFF38BDF8).copy(alpha = 0.52f)
          else -> Color.White.copy(alpha = 0.26f)
        },
        radius = if (isNearest || isMissionTarget) pulseRadius else 18f,
        center = Offset(dx, dy),
      )
      drawCircle(
        color = when {
          isNearest -> NaijaGold
          isMissionTarget -> Color(0xFF0EA5E9)
          else -> CrispWhite
        },
        radius = 10f,
        center = Offset(dx, dy),
      )

      // Crisp building title & badge
      drawContext.canvas.nativeCanvas.apply {
        labelPaint.color = android.graphics.Color.WHITE
        labelPaint.textSize = 32f
        labelPaint.setShadowLayer(5f, 0f, 2f, android.graphics.Color.BLACK)
        drawText(b.title, bx + b.width / 2f, by + 62f, labelPaint)

        badgePaint.color = android.graphics.Color.rgb(250, 204, 21)
        badgePaint.textSize = 23f
        badgePaint.setShadowLayer(4f, 0f, 1f, android.graphics.Color.BLACK)
        drawText(if (isMissionTarget) "★ MISSION HERE" else b.badgeText, bx + b.width / 2f, by + 98f, badgePaint)
      }
    }

    // Small NPCs walking in the city
    npcs.forEach { npc ->
      val nx = sx(npc.x)
      val ny = sy(npc.y)
      drawCircle(Color.Black.copy(alpha = 0.22f), 11f, Offset(nx + 2f, ny + 4f))
      drawCircle(npc.color, 11f, Offset(nx, ny))
      drawCircle(Color(0xFF6B3E26), 6.5f, Offset(nx, ny - 10f))
    }

    // Player Character Sprite
    val px = sx(playerX)
    val py = sy(playerY)
    drawPlayerCharacter(
      center = Offset(px, py),
      avatar = avatar,
      walkCycle = walkCycle,
      hasBike = hasBike,
      hasDanfo = hasDanfo,
      hasCar = hasCar,
    )

    // Directional golden arrow pointing toward active mission location
    activeMission?.let { mission ->
      val target = NaijaCityWorld.buildings.firstOrNull { it.id == mission.targetLocation }
      if (target != null) {
        val distX = target.doorX - playerX
        val distY = target.doorY - playerY
        val dist = hypot(distX, distY)
        if (dist > 110f) {
          val angle = atan2(distY, distX)
          val ax = px + cos(angle) * 56f
          val ay = py + sin(angle) * 56f
          drawCircle(NaijaGold, 11f, Offset(ax, ay))
          drawCircle(RoyalPurpleDeep, 11f, Offset(ax, ay), style = Stroke(width = 2.5f))
          drawLine(
            color = NaijaGold,
            start = Offset(px + cos(angle) * 38f, py + sin(angle) * 38f),
            end = Offset(ax, ay),
            strokeWidth = 4f,
          )
        }
      }
    }
    // Touching facingAngle cleanly to avoid unused warning
    if (facingAngle.isNaN()) return@Canvas
  }
}

private fun DrawScope.drawPlayerCharacter(
  center: Offset,
  avatar: HustleAvatarConfig,
  walkCycle: Float,
  hasBike: Boolean,
  hasDanfo: Boolean,
  hasCar: Boolean,
) {
  val bob = sin(walkCycle * 2f) * 2.5f
  val legSwing = sin(walkCycle) * 7f

  // Owned vehicle subtle ring badge beneath feet
  if (hasBike || hasDanfo || hasCar) {
    drawCircle(
      color = NaijaGold.copy(alpha = 0.25f),
      radius = 30f,
      center = Offset(center.x, center.y + 4f),
    )
    drawCircle(
      color = NaijaGold,
      radius = 30f,
      center = Offset(center.x, center.y + 4f),
      style = Stroke(width = 2f),
    )
  }

  // Ground shadow
  drawOval(
    color = Color.Black.copy(alpha = 0.30f),
    topLeft = Offset(center.x - 16f, center.y + 12f),
    size = Size(32f, 12f),
  )
  // Animated legs
  drawCircle(Color(0xFF1E293B), 6f, Offset(center.x - 7f, center.y + 10f + legSwing * 0.45f))
  drawCircle(Color(0xFF1E293B), 6f, Offset(center.x + 7f, center.y + 10f - legSwing * 0.45f))

  // Torso / Outfit
  drawRoundRect(
    color = avatar.outfitColor.hex,
    topLeft = Offset(center.x - 14f, center.y - 12f + bob),
    size = Size(28f, 24f),
    cornerRadius = CornerRadius(10f, 10f),
  )
  drawRoundRect(
    color = avatar.outfitColor.accent,
    topLeft = Offset(center.x - 5f, center.y - 8f + bob),
    size = Size(10f, 14f),
    cornerRadius = CornerRadius(4f, 4f),
  )

  // Head
  val headY = center.y - 20f + bob
  drawCircle(avatar.skinTone.hex, 12f, Offset(center.x, headY))
  // Hair
  val hairR = if (avatar.hairStyle == HairStyle.AFRO) 13.5f else 11.5f
  drawArc(
    color = Color(0xFF18181B),
    startAngle = 180f,
    sweepAngle = 180f,
    useCenter = true,
    topLeft = Offset(center.x - hairR, headY - hairR * 1.05f),
    size = Size(hairR * 2f, hairR * 1.3f),
  )
  // Crisp highlight ring so player always pops on screen
  drawCircle(CrispWhite.copy(alpha = 0.85f), 26f, center, style = Stroke(width = 1.5f))
}

@Composable
fun VirtualJoystick(
  onVectorChanged: (Offset) -> Unit,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val maxRadius = remember(density) { with(density) { 36.dp.toPx() } }
  var knobOffset by remember { mutableStateOf(Offset.Zero) }

  Box(
    modifier = modifier
      .size(118.dp)
      .clip(CircleShape)
      .background(RoyalPurpleDeep.copy(alpha = 0.72f))
      .border(2.5.dp, NaijaGold.copy(alpha = 0.8f), CircleShape)
      .pointerInput(maxRadius) {
        detectDragGestures(
          onDragEnd = {
            knobOffset = Offset.Zero
            onVectorChanged(Offset.Zero)
          },
          onDragCancel = {
            knobOffset = Offset.Zero
            onVectorChanged(Offset.Zero)
          },
          onDrag = { change, dragAmount ->
            change.consume()
            val candidate = knobOffset + dragAmount
            val dist = hypot(candidate.x, candidate.y)
            val clamped = if (dist > maxRadius) {
              Offset(candidate.x / dist * maxRadius, candidate.y / dist * maxRadius)
            } else {
              candidate
            }
            knobOffset = clamped
            onVectorChanged(Offset(clamped.x / maxRadius, clamped.y / maxRadius))
          },
        )
      }
      .testTag("hustle_joystick"),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val tickDist = size.minDimension * 0.34f
      val tickR = size.minDimension * 0.036f
      val knobR = size.minDimension * 0.21f
      // Directional ticks
      drawCircle(CrispWhite.copy(alpha = 0.32f), tickR, Offset(cx, cy - tickDist))
      drawCircle(CrispWhite.copy(alpha = 0.32f), tickR, Offset(cx, cy + tickDist))
      drawCircle(CrispWhite.copy(alpha = 0.32f), tickR, Offset(cx - tickDist, cy))
      drawCircle(CrispWhite.copy(alpha = 0.32f), tickR, Offset(cx + tickDist, cy))
      // Thumbstick knob
      drawCircle(Color.Black.copy(alpha = 0.3f), knobR, Offset(cx + knobOffset.x + 2f, cy + knobOffset.y + 4f))
      drawCircle(NaijaGold, knobR, Offset(cx + knobOffset.x, cy + knobOffset.y))
      drawCircle(RoyalPurpleDeep, knobR * 0.42f, Offset(cx + knobOffset.x, cy + knobOffset.y))
    }
  }
}

@Composable
fun HustleCityMapDialog(
  playerX: Float,
  playerY: Float,
  activeMission: HustleMission?,
  onFastTravel: (CityBuilding) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = RoyalPurple,
    title = {
      Text(
        text = "NAIJA CITY MAP",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Black,
        color = NaijaGold,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Tap any location below to go straight there!",
          style = MaterialTheme.typography.bodySmall,
          color = CrispWhite,
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(NaijaCityWorld.WORLD_WIDTH / NaijaCityWorld.WORLD_HEIGHT)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF14532D))
            .border(1.5.dp, NaijaGold, RoundedCornerShape(14.dp)),
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / NaijaCityWorld.WORLD_WIDTH
            val sy = size.height / NaijaCityWorld.WORLD_HEIGHT
            NaijaCityWorld.buildings.forEach { b ->
              val isMission = activeMission?.targetLocation == b.id
              drawRoundRect(
                color = if (isMission) NaijaGold else b.roofColor,
                topLeft = Offset(b.x * sx, b.y * sy),
                size = Size(b.width * sx, b.height * sy),
                cornerRadius = CornerRadius(6f, 6f),
              )
            }
            // Player marker
            drawCircle(CrispWhite, 8f, Offset(playerX * sx, playerY * sy))
            drawCircle(Color(0xFFEF4444), 5f, Offset(playerX * sx, playerY * sy))
          }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          NaijaCityWorld.buildings.chunked(3).forEach { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              rowItems.forEach { b ->
                val isMission = activeMission?.targetLocation == b.id
                Surface(
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onFastTravel(b) },
                  color = if (isMission) NaijaGold else EmeraldFeltDark,
                  border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.45f)),
                ) {
                  Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                    Text(
                      text = b.title.substringBefore(" "),
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (isMission) RoyalPurpleDeep else CrispWhite,
                      maxLines = 1,
                    )
                  }
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        colors = ButtonDefaults.buttonColors(containerColor = NaijaGold, contentColor = RoyalPurpleDeep),
      ) {
        Text("Close", fontWeight = FontWeight.Bold)
      }
    },
  )
}
