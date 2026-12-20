package com.example.ui.screens.hustle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HustleAvatarConfig
import com.example.model.HustleCapStyle
import com.example.model.HustleCharacterPreset
import com.example.model.HustleDistrict
import com.example.model.HustleGlassesStyle
import com.example.model.HustleShirtStyle
import com.example.model.HustleShoeColor
import com.example.model.HustleTrouserColor
import com.example.model.HustleVehicleColor
import com.example.model.HustleVehicleId
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

data class HustleStreetNpc(
  val name: String,
  val preset: HustleCharacterPreset,
  val slang: String,
)

@Composable
fun HustleCityCanvas(
  avatar: HustleAvatarConfig,
  district: HustleDistrict,
  playerLaneX: Float, // -1 .. +1
  roadScroll: Float,
  walkPhase: Float,
  isRunning: Boolean,
  jumpLiftRatio: Float, // 0..1
  drivingVehicle: HustleVehicleId?,
  drivingColor: HustleVehicleColor,
  modifier: Modifier = Modifier,
) {
  val isDefaultSuit = remember(avatar) {
    avatar.preset == HustleCharacterPreset.SUIT_BOSS &&
      avatar.capStyle == HustleCapStyle.NONE &&
      avatar.shirtStyle == HustleShirtStyle.BLACK_SUIT_GOLD &&
      avatar.trouserColor == HustleTrouserColor.CHARCOAL &&
      avatar.shoeColor == HustleShoeColor.DRESS_BLACK &&
      avatar.glassesStyle == HustleGlassesStyle.NONE
  }

  val bobPx = abs(sin(walkPhase)) * (if (isRunning) 7f else 3.5f)
  val cameraZoom = 1.12f + (if (isRunning) 0.03f else 0f) + ((sin(roadScroll * 0.6f) * 0.015f))

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .clipToBounds()
      .background(Color(0xFF0B192C))
      .testTag("hustle_city_canvas")
  ) {
    val boxW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
    val boxH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
    val density = LocalDensity.current

    // Gentle camera pan following player joystick movement
    val maxPanX = boxW * 0.055f
    val maxPanY = boxH * 0.03f
    val panX = (playerLaneX * maxPanX).coerceIn(-maxPanX, maxPanX)
    val panY = (bobPx + jumpLiftRatio * 14f).coerceIn(-maxPanY, maxPanY)

    // Compute exact rendered bounds of ContentScale.Crop for the 16:9 Lagos street photo
    val photoAspect = 16f / 9f
    val viewAspect = boxW / boxH
    val renderW: Float
    val renderH: Float
    val baseLeft: Float
    val baseTop: Float
    if (viewAspect > photoAspect) {
      renderW = boxW
      renderH = boxW / photoAspect
      baseLeft = 0f
      baseTop = (boxH - renderH) * 0.5f
    } else {
      renderH = boxH
      renderW = boxH * photoAspect
      baseLeft = (boxW - renderW) * 0.5f
      baseTop = 0f
    }

    // 1. Real Lagos Street Background Picture (pans subtly with joystick!)
    Box(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          scaleX = cameraZoom
          scaleY = cameraZoom
          translationX = -panX
          translationY = panY
        }
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_hustle_city_bg),
        contentDescription = "Realistic Lagos Street with Danfo, Market, and Citizens",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )

      // World-anchored green Nigerian highway sign patch fixing "Victorio Island" -> "Victoria Island"
      val signLeftPx = baseLeft + renderW * 0.304f
      val signTopPx = baseTop + renderH * 0.197f
      val signWidthDp = with(density) { (renderW * 0.106f).toDp() }
      val signHeightDp = with(density) { (renderH * 0.088f).toDp() }
      if (signWidthDp > 36.dp) {
        Surface(
          color = Color(0xFF06845F),
          shape = RoundedCornerShape(4.dp),
          border = BorderStroke(1.5.dp, Color.White),
          modifier = Modifier
            .offset { IntOffset(signLeftPx.roundToInt(), signTopPx.roundToInt()) }
            .size(width = signWidthDp, height = signHeightDp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 3.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "Victoria Island ↑",
              color = Color.White,
              fontSize = (signHeightDp.value * 0.25f).coerceIn(7f, 13f).sp,
              fontWeight = FontWeight.ExtraBold,
              maxLines = 1,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Lekki ↑",
              color = Color.White,
              fontSize = (signHeightDp.value * 0.24f).coerceIn(6f, 12f).sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      // Subtle atmospheric district tint (keeps photo crisp & natural!)
      if (district != HustleDistrict.LAGOS_MAINLAND) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(district.skyTint.copy(alpha = 0.08f))
        )
      }
    }

    // 2. Soft edge scrims so old mock HUD corners are completely masked cleanly by our live HUD
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colorStops = arrayOf(
              0.0f to Color(0xE80A1220),
              0.18f to Color(0x550A1220),
              0.24f to Color.Transparent,
              0.84f to Color.Transparent,
              1.0f to Color(0xCC0A1220),
            )
          )
        )
    )
    // Soft left & right edge shading covering old baked corner buttons cleanly
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.horizontalGradient(
            colorStops = arrayOf(
              0.0f to Color(0xBB0A1220),
              0.18f to Color(0x330A1220),
              0.26f to Color.Transparent,
              0.80f to Color.Transparent,
              0.92f to Color(0x660A1220),
              1.0f to Color(0xCC0A1220),
            )
          )
        )
    )

    // 3. Large interactive Player Character / Owned Vehicle overlay when walking/jumping/driving or wearing custom outfit
    val showCustomOverlay = !isDefaultSuit || drivingVehicle != null || jumpLiftRatio > 0.02f || abs(playerLaneX) > 0.28f
    if (showCustomOverlay) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val px = w * 0.46f + playerLaneX * (w * 0.22f)
        val feetY = h * 0.96f
        val jumpLiftPx = jumpLiftRatio * h * 0.16f
        if (drivingVehicle != null) {
          drawPlayerVehicleRear(
            cx = px,
            groundY = feetY,
            scaleW = (minOf(w, h) * (if (drivingVehicle == HustleVehicleId.DANFO) 0.56f else 0.48f)),
            vehicle = drivingVehicle,
            paintColor = drivingColor,
            avatar = avatar,
            jumpLift = jumpLiftPx * 0.35f,
          )
        } else {
          drawHustleCharacterBack(
            cx = px,
            feetY = feetY,
            scaleHeight = h * 0.54f,
            avatar = avatar,
            walkPhase = walkPhase,
            isRunning = isRunning,
            jumpLift = jumpLiftPx,
          )
        }
      }
    }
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
      .background(Color(0xBB0F172A))
      .border(2.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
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
      val triColor = Color.White.copy(alpha = 0.72f)
      for (dir in listOf(Offset(0f, -r), Offset(0f, r), Offset(-r, 0f), Offset(r, 0f))) {
        drawCircle(triColor, radius = 4f, center = center + dir)
      }
      drawCircle(Color.White.copy(alpha = 0.30f), radius = r * 0.66f, center = center, style = Stroke(2f))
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
  playerLaneX: Float,
  roadScroll: Float,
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
    val scrollShift = ((roadScroll * 12f) % 24f)

    drawRect(Color(0xFF14532D), Offset(0f, 0f), androidx.compose.ui.geometry.Size(w * 0.34f, h))
    drawRect(Color(0xFF166534), Offset(w * 0.68f, h * 0.1f), androidx.compose.ui.geometry.Size(w * 0.34f, h * 0.85f))

    drawRect(Color(0xFF475569), Offset(w * 0.34f, 0f), androidx.compose.ui.geometry.Size(w * 0.24f, h))
    for (i in -1..4) {
      val ry = i * 24f + scrollShift
      drawRect(Color(0xFF64748B), Offset(0f, ry), androidx.compose.ui.geometry.Size(w, 6f))
    }

    drawCircle(Color(0xFFEF4444), radius = 4f, center = Offset(w * 0.72f, h * 0.30f))
    drawCircle(Color(0xFF22C55E), radius = 4f, center = Offset(w * 0.24f, h * 0.65f))
    drawCircle(Color(0xFF38BDF8), radius = 4f, center = Offset(w * 0.76f, h * 0.72f))

    val px = w * 0.46f + playerLaneX * (w * 0.12f)
    val py = h * 0.54f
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
