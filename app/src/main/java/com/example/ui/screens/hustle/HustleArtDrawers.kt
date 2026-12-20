package com.example.ui.screens.hustle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.example.model.AvatarGender
import com.example.model.HairStyle
import com.example.model.HustleAvatarConfig
import com.example.model.HustleCapStyle
import com.example.model.HustleGlassesStyle
import com.example.model.HustleShirtStyle
import com.example.model.HustleVehicleColor
import com.example.model.HustleVehicleId
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun HustleProfileFacePortrait(
  avatar: HustleAvatarConfig,
  modifier: Modifier = Modifier,
) {
  Canvas(
    modifier = modifier
      .clip(CircleShape)
      .background(
        Brush.verticalGradient(
          listOf(Color(0xFFBAE6FD), Color(0xFFE0F2FE), Color(0xFFCBD5E1))
        )
      )
      .border(2.5.dp, Color(0xFFFFC107), CircleShape)
  ) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val skin = avatar.skinTone.hex
    val shirt = avatar.shirtStyle

    // Shoulders & collar
    drawOval(
      color = shirt.primary,
      topLeft = Offset(cx - w * 0.44f, h * 0.66f),
      size = Size(w * 0.88f, h * 0.56f),
    )
    if (shirt.isStriped) {
      for (i in 0..4) {
        val y = h * (0.72f + i * 0.065f)
        drawLine(shirt.accent, Offset(cx - w * 0.36f, y), Offset(cx + w * 0.36f, y), strokeWidth = h * 0.025f)
      }
    }
    if (shirt.isSuit) {
      // Crisp white shirt V and gold lapel trim
      val vPath = Path().apply {
        moveTo(cx - w * 0.14f, h * 0.68f)
        lineTo(cx, h * 0.98f)
        lineTo(cx + w * 0.14f, h * 0.68f)
        close()
      }
      drawPath(vPath, Color(0xFFF8FAFC))
      drawLine(shirt.accent, Offset(cx - w * 0.16f, h * 0.69f), Offset(cx - w * 0.02f, h * 0.98f), strokeWidth = 2.5f)
      drawLine(shirt.accent, Offset(cx + w * 0.16f, h * 0.69f), Offset(cx + w * 0.02f, h * 0.98f), strokeWidth = 2.5f)
      drawLine(Color(0xFF334155), Offset(cx, h * 0.78f), Offset(cx, h * 0.96f), strokeWidth = w * 0.055f)
    }

    // Neck
    drawRect(
      color = lerp(skin, Color.Black, 0.12f),
      topLeft = Offset(cx - w * 0.10f, h * 0.56f),
      size = Size(w * 0.20f, h * 0.18f),
    )

    // Head
    drawOval(
      color = skin,
      topLeft = Offset(cx - w * 0.23f, h * 0.17f),
      size = Size(w * 0.46f, h * 0.48f),
    )
    // Ears
    drawCircle(skin, radius = w * 0.045f, center = Offset(cx - w * 0.23f, h * 0.41f))
    drawCircle(skin, radius = w * 0.045f, center = Offset(cx + w * 0.23f, h * 0.41f))

    // Hair / Cap
    drawHairFront(cx, h * 0.29f, w * 0.24f, avatar.hairStyle, avatar.gender)
    if (avatar.capStyle != HustleCapStyle.NONE) {
      drawCapFront(cx, h * 0.23f, w * 0.25f, avatar.capStyle)
    }

    // Brows
    val eyeY = h * 0.39f
    drawLine(Color(0xFF1C1917), Offset(cx - w * 0.13f, eyeY - h * 0.045f), Offset(cx - w * 0.04f, eyeY - h * 0.052f), strokeWidth = 2.8f, cap = StrokeCap.Round)
    drawLine(Color(0xFF1C1917), Offset(cx + w * 0.04f, eyeY - h * 0.052f), Offset(cx + w * 0.13f, eyeY - h * 0.045f), strokeWidth = 2.8f, cap = StrokeCap.Round)

    // Eyes or Glasses
    if (avatar.glassesStyle != HustleGlassesStyle.NONE) {
      drawGlassesFront(cx, eyeY, w * 0.21f, avatar.glassesStyle)
    } else {
      drawCircle(Color.White, radius = w * 0.036f, center = Offset(cx - w * 0.085f, eyeY))
      drawCircle(Color.White, radius = w * 0.036f, center = Offset(cx + w * 0.085f, eyeY))
      drawCircle(Color(0xFF111827), radius = w * 0.021f, center = Offset(cx - w * 0.085f, eyeY))
      drawCircle(Color(0xFF111827), radius = w * 0.021f, center = Offset(cx + w * 0.085f, eyeY))
    }

    // Nose & Confident Smile
    drawLine(lerp(skin, Color.Black, 0.28f), Offset(cx, eyeY + h * 0.02f), Offset(cx, h * 0.49f), strokeWidth = 2.2f, cap = StrokeCap.Round)
    val smilePath = Path().apply {
      moveTo(cx - w * 0.095f, h * 0.525f)
      quadraticTo(cx, h * 0.60f, cx + w * 0.095f, h * 0.525f)
      close()
    }
    drawPath(smilePath, Color(0xFFFFFFFF))
    drawPath(smilePath, Color(0xFF4A1D1F), style = Stroke(width = 1.6f))
  }
}

fun DrawScope.drawHustleCharacterFront(
  cx: Float,
  feetY: Float,
  scaleHeight: Float,
  avatar: HustleAvatarConfig,
  walkPhase: Float = 0f,
  showShadow: Boolean = true,
) {
  val h = scaleHeight
  val w = h * 0.34f
  val skin = avatar.skinTone.hex
  val shirt = avatar.shirtStyle
  val trousers = avatar.trouserColor.color
  val shoes = avatar.shoeColor.color
  val bob = abs(sin(walkPhase)) * (h * 0.015f)
  val sway = sin(walkPhase) * (h * 0.035f)
  val isWoman = avatar.gender == AvatarGender.WOMAN

  if (showShadow) {
    drawOval(
      color = Color.Black.copy(alpha = 0.24f),
      topLeft = Offset(cx - w * 0.62f, feetY - h * 0.028f),
      size = Size(w * 1.24f, h * 0.056f),
    )
  }

  val hipY = feetY - h * 0.44f - bob
  val shoulderY = feetY - h * 0.72f - bob
  val headCenterY = feetY - h * 0.855f - bob
  val legW = w * 0.24f
  val waistW = if (isWoman) w * 0.58f else w * 0.68f
  val shoulderW = if (isWoman) w * 0.72f else w * 0.86f

  // Legs
  val leftFootOffset = sway * 0.45f
  val rightFootOffset = -sway * 0.45f
  if (isWoman && shirt.isStriped) {
    // Stylish black & white striped dress / skirt
    val legSkin = skin
    drawRoundRect(legSkin, Offset(cx - legW * 1.15f, hipY + h * 0.08f), Size(legW * 0.82f, h * 0.34f - leftFootOffset * 0.4f), CornerRadius(12f))
    drawRoundRect(legSkin, Offset(cx + legW * 0.33f, hipY + h * 0.08f), Size(legW * 0.82f, h * 0.34f - rightFootOffset * 0.4f), CornerRadius(12f))
  } else {
    drawRoundRect(trousers, Offset(cx - legW * 1.18f, hipY), Size(legW, h * 0.42f - leftFootOffset * 0.3f), CornerRadius(10f))
    drawRoundRect(trousers, Offset(cx + legW * 0.18f, hipY), Size(legW, h * 0.42f - rightFootOffset * 0.3f), CornerRadius(10f))
  }

  // Shoes
  drawRoundRect(shoes, Offset(cx - legW * 1.30f, feetY - h * 0.052f - leftFootOffset * 0.3f), Size(legW * 1.20f, h * 0.052f), CornerRadius(12f))
  drawRoundRect(shoes, Offset(cx + legW * 0.10f, feetY - h * 0.052f - rightFootOffset * 0.3f), Size(legW * 1.20f, h * 0.052f), CornerRadius(12f))
  // Shoe sole accent
  drawLine(Color.White.copy(alpha = 0.65f), Offset(cx - legW * 1.25f, feetY - h * 0.008f), Offset(cx - legW * 0.15f, feetY - h * 0.008f), strokeWidth = 2.5f)
  drawLine(Color.White.copy(alpha = 0.65f), Offset(cx + legW * 0.15f, feetY - h * 0.008f), Offset(cx + legW * 1.25f, feetY - h * 0.008f), strokeWidth = 2.5f)

  // Arms behind/side
  val armW = w * 0.18f
  val armLen = h * 0.28f
  drawRoundRect(skin, Offset(cx - shoulderW * 0.56f, shoulderY + h * 0.04f), Size(armW, armLen + sway * 0.35f), CornerRadius(14f))
  drawRoundRect(skin, Offset(cx + shoulderW * 0.56f - armW, shoulderY + h * 0.04f), Size(armW, armLen - sway * 0.35f), CornerRadius(14f))
  // Sleeves
  val sleeveColor = if (shirt.isStriped) shirt.accent else shirt.primary
  drawRoundRect(sleeveColor, Offset(cx - shoulderW * 0.57f, shoulderY + h * 0.01f), Size(armW * 1.08f, if (shirt.isSuit) armLen * 0.85f else h * 0.11f), CornerRadius(12f))
  drawRoundRect(sleeveColor, Offset(cx + shoulderW * 0.57f - armW * 1.08f, shoulderY + h * 0.01f), Size(armW * 1.08f, if (shirt.isSuit) armLen * 0.85f else h * 0.11f), CornerRadius(12f))

  // Torso path
  val torsoPath = Path().apply {
    moveTo(cx - shoulderW * 0.5f, shoulderY)
    lineTo(cx + shoulderW * 0.5f, shoulderY)
    lineTo(cx + waistW * 0.5f, hipY + if (isWoman && shirt.isStriped) h * 0.14f else h * 0.02f)
    lineTo(cx - waistW * 0.5f, hipY + if (isWoman && shirt.isStriped) h * 0.14f else h * 0.02f)
    close()
  }
  drawPath(torsoPath, shirt.primary)
  if (shirt.isStriped) {
    clipPath(torsoPath) {
      val stripeCount = 11
      val topY = shoulderY
      val totalH = (hipY + h * 0.14f) - topY
      for (i in 0 until stripeCount) {
        if (i % 2 == 0) {
          drawRect(shirt.accent, Offset(cx - shoulderW * 0.6f, topY + i * (totalH / stripeCount)), Size(shoulderW * 1.2f, totalH / (stripeCount * 1.9f)))
        }
      }
    }
  } else if (shirt.isSuit) {
    // Crisp white inner shirt + gold trim lapels
    val inner = Path().apply {
      moveTo(cx - shoulderW * 0.14f, shoulderY)
      lineTo(cx, shoulderY + h * 0.14f)
      lineTo(cx + shoulderW * 0.14f, shoulderY)
      close()
    }
    drawPath(inner, Color(0xFFF8FAFC))
    drawLine(shirt.accent, Offset(cx - shoulderW * 0.17f, shoulderY), Offset(cx - shoulderW * 0.03f, shoulderY + h * 0.18f), strokeWidth = 3f)
    drawLine(shirt.accent, Offset(cx + shoulderW * 0.17f, shoulderY), Offset(cx + shoulderW * 0.03f, shoulderY + h * 0.18f), strokeWidth = 3f)
    drawLine(shirt.accent, Offset(cx, shoulderY + h * 0.18f), Offset(cx, hipY + h * 0.01f), strokeWidth = 2f)
  } else {
    // Collar detail & subtle pocket
    drawLine(shirt.accent, Offset(cx - shoulderW * 0.14f, shoulderY + 4f), Offset(cx, shoulderY + h * 0.045f), strokeWidth = 3f)
    drawLine(shirt.accent, Offset(cx + shoulderW * 0.14f, shoulderY + 4f), Offset(cx, shoulderY + h * 0.045f), strokeWidth = 3f)
    drawLine(shirt.accent.copy(alpha = 0.7f), Offset(cx, shoulderY + h * 0.045f), Offset(cx, hipY), strokeWidth = 2f)
  }

  // Belt for trousers
  if (!(isWoman && shirt.isStriped)) {
    drawRect(Color(0xFF1C1917), Offset(cx - waistW * 0.5f, hipY - h * 0.01f), Size(waistW, h * 0.024f))
    drawRect(Color(0xFFEAB308), Offset(cx - w * 0.055f, hipY - h * 0.011f), Size(w * 0.11f, h * 0.026f))
  }

  // Neck
  drawRect(lerp(skin, Color.Black, 0.12f), Offset(cx - w * 0.09f, shoulderY - h * 0.042f), Size(w * 0.18f, h * 0.055f))

  // Head
  val headR = w * 0.25f
  drawOval(skin, Offset(cx - headR, headCenterY - headR * 1.15f), Size(headR * 2f, headR * 2.25f))
  drawHairFront(cx, headCenterY - headR * 0.45f, headR * 1.05f, avatar.hairStyle, avatar.gender)
  if (avatar.capStyle != HustleCapStyle.NONE) {
    drawCapFront(cx, headCenterY - headR * 0.75f, headR * 1.08f, avatar.capStyle)
  }
  if (avatar.glassesStyle != HustleGlassesStyle.NONE) {
    drawGlassesFront(cx, headCenterY - headR * 0.08f, headR * 0.92f, avatar.glassesStyle)
  } else {
    drawCircle(Color(0xFF111827), radius = headR * 0.14f, center = Offset(cx - headR * 0.36f, headCenterY - headR * 0.08f))
    drawCircle(Color(0xFF111827), radius = headR * 0.14f, center = Offset(cx + headR * 0.36f, headCenterY - headR * 0.08f))
  }
  // Smile
  val smile = Path().apply {
    moveTo(cx - headR * 0.36f, headCenterY + headR * 0.45f)
    quadraticTo(cx, headCenterY + headR * 0.72f, cx + headR * 0.36f, headCenterY + headR * 0.45f)
  }
  drawPath(smile, Color.White, style = Stroke(width = 2.6f, cap = StrokeCap.Round))
}

fun DrawScope.drawHustleCharacterBack(
  cx: Float,
  feetY: Float,
  scaleHeight: Float,
  avatar: HustleAvatarConfig,
  walkPhase: Float,
  isRunning: Boolean,
  jumpLift: Float,
  turnLean: Float = 0f,
) {
  val h = scaleHeight
  val w = h * 0.38f
  val skin = avatar.skinTone.hex
  val shirt = avatar.shirtStyle
  val trousers = avatar.trouserColor.color
  val shoes = avatar.shoeColor.color
  val stride = if (isRunning) h * 0.088f else h * 0.056f
  val legSwing = sin(walkPhase) * stride
  val bob = abs(sin(walkPhase)) * (if (isRunning) h * 0.030f else h * 0.017f)
  val armSwing = -sin(walkPhase) * (if (isRunning) h * 0.062f else h * 0.034f)
  val shoulderShift = turnLean * (w * 0.14f)

  // Ground shadow shrinks as player jumps higher
  val shadowScale = (1f - (jumpLift / (h * 0.9f))).coerceIn(0.45f, 1f)
  drawOval(
    color = Color.Black.copy(alpha = 0.42f * shadowScale),
    topLeft = Offset(cx - w * 0.68f * shadowScale, feetY - h * 0.032f),
    size = Size(w * 1.36f * shadowScale, h * 0.066f * shadowScale),
  )

  val bodyBottomY = feetY - jumpLift - bob
  val hipY = bodyBottomY - h * 0.44f
  val shoulderY = bodyBottomY - h * 0.73f
  val headCenterY = bodyBottomY - h * 0.865f
  val bodyCx = cx + shoulderShift
  val shoulderW = if (avatar.gender == AvatarGender.WOMAN) w * 0.76f else w * 0.92f
  val waistW = if (avatar.gender == AvatarGender.WOMAN) w * 0.60f else w * 0.68f
  val legW = w * 0.25f

  // Left & Right Legs (with unmistakable dynamic stride lift)
  val leftLift = legSwing.coerceAtLeast(0f)
  val rightLift = (-legSwing).coerceAtLeast(0f)
  val legColor = if (avatar.gender == AvatarGender.WOMAN && shirt.isStriped) skin else trousers
  drawRoundRect(legColor, Offset(cx - legW * 1.18f + shoulderShift * 0.3f, hipY), Size(legW, h * 0.41f - leftLift), CornerRadius(12f))
  drawRoundRect(legColor, Offset(cx + legW * 0.18f + shoulderShift * 0.3f, hipY), Size(legW, h * 0.41f - rightLift), CornerRadius(12f))

  // Trousers subtle crease highlight
  if (!shirt.isStriped || avatar.gender == AvatarGender.MAN) {
    drawLine(Color.White.copy(alpha = 0.12f), Offset(cx - legW * 0.68f + shoulderShift * 0.3f, hipY + h * 0.06f), Offset(cx - legW * 0.68f + shoulderShift * 0.3f, bodyBottomY - h * 0.07f - leftLift), strokeWidth = 2f)
    drawLine(Color.White.copy(alpha = 0.12f), Offset(cx + legW * 0.68f + shoulderShift * 0.3f, hipY + h * 0.06f), Offset(cx + legW * 0.68f + shoulderShift * 0.3f, bodyBottomY - h * 0.07f - rightLift), strokeWidth = 2f)
  }

  // Shoes from behind
  drawRoundRect(shoes, Offset(cx - legW * 1.24f + shoulderShift * 0.3f, bodyBottomY - h * 0.056f - leftLift), Size(legW * 1.12f, h * 0.056f), CornerRadius(12f))
  drawRoundRect(shoes, Offset(cx + legW * 0.12f + shoulderShift * 0.3f, bodyBottomY - h * 0.056f - rightLift), Size(legW * 1.12f, h * 0.056f), CornerRadius(12f))

  // Back arms
  val armW = w * 0.19f
  val sleeveColor = if (shirt.isStriped) shirt.accent else shirt.primary
  drawRoundRect(skin, Offset(bodyCx - shoulderW * 0.59f, shoulderY + h * 0.10f + armSwing * 0.45f), Size(armW, h * 0.22f), CornerRadius(14f))
  drawRoundRect(skin, Offset(bodyCx + shoulderW * 0.59f - armW, shoulderY + h * 0.10f - armSwing * 0.45f), Size(armW, h * 0.22f), CornerRadius(14f))
  drawRoundRect(
    sleeveColor,
    Offset(bodyCx - shoulderW * 0.61f, shoulderY + h * 0.01f + armSwing * 0.25f),
    Size(armW * 1.12f, if (shirt.isSuit) h * 0.26f else h * 0.13f),
    CornerRadius(14f),
  )
  drawRoundRect(
    sleeveColor,
    Offset(bodyCx + shoulderW * 0.61f - armW * 1.12f, shoulderY + h * 0.01f - armSwing * 0.25f),
    Size(armW * 1.12f, if (shirt.isSuit) h * 0.26f else h * 0.13f),
    CornerRadius(14f),
  )
  if (shirt.isSuit) {
    drawLine(
      shirt.accent,
      Offset(bodyCx - shoulderW * 0.52f, shoulderY + h * 0.02f),
      Offset(bodyCx - shoulderW * 0.42f, shoulderY + h * 0.22f),
      strokeWidth = 3f,
    )
    drawLine(
      shirt.accent,
      Offset(bodyCx + shoulderW * 0.52f, shoulderY + h * 0.02f),
      Offset(bodyCx + shoulderW * 0.42f, shoulderY + h * 0.22f),
      strokeWidth = 3f,
    )
  }

  // Back Torso
  val torsoPath = Path().apply {
    moveTo(bodyCx - shoulderW * 0.5f, shoulderY)
    lineTo(bodyCx + shoulderW * 0.5f, shoulderY)
    lineTo(cx + waistW * 0.5f + shoulderShift * 0.4f, hipY + if (avatar.gender == AvatarGender.WOMAN && shirt.isStriped) h * 0.15f else h * 0.03f)
    lineTo(cx - waistW * 0.5f + shoulderShift * 0.4f, hipY + if (avatar.gender == AvatarGender.WOMAN && shirt.isStriped) h * 0.15f else h * 0.03f)
    close()
  }
  drawPath(torsoPath, shirt.primary)
  if (shirt.isStriped) {
    clipPath(torsoPath) {
      val totalH = (hipY + h * 0.15f) - shoulderY
      for (i in 0..9) {
        if (i % 2 == 0) {
          drawRect(shirt.accent, Offset(bodyCx - shoulderW * 0.6f, shoulderY + i * (totalH / 10f)), Size(shoulderW * 1.2f, totalH / 19f))
        }
      }
    }
  } else if (shirt.isSuit) {
    drawLine(shirt.accent, Offset(bodyCx - shoulderW * 0.46f, shoulderY + 4f), Offset(bodyCx, shoulderY + h * 0.10f), strokeWidth = 3.2f)
    drawLine(shirt.accent, Offset(bodyCx + shoulderW * 0.46f, shoulderY + 4f), Offset(bodyCx, shoulderY + h * 0.10f), strokeWidth = 3.2f)
    drawLine(shirt.accent.copy(alpha = 0.72f), Offset(bodyCx, shoulderY + h * 0.10f), Offset(cx + shoulderShift * 0.4f, hipY + h * 0.01f), strokeWidth = 2.4f)
    drawLine(Color(0xFF09090B), Offset(cx - waistW * 0.50f + shoulderShift * 0.4f, hipY + h * 0.02f), Offset(cx + waistW * 0.50f + shoulderShift * 0.4f, hipY + h * 0.02f), strokeWidth = 3f)
  } else {
    drawLine(Color.Black.copy(alpha = 0.18f), Offset(bodyCx, shoulderY + h * 0.03f), Offset(cx + shoulderShift * 0.4f, hipY), strokeWidth = 2f)
  }

  // Neck & back of ears
  drawRect(lerp(skin, Color.Black, 0.10f), Offset(bodyCx - w * 0.095f, shoulderY - h * 0.048f), Size(w * 0.19f, h * 0.06f))
  val headR = w * 0.245f
  drawCircle(skin, radius = headR * 0.24f, center = Offset(bodyCx - headR * 0.96f, headCenterY + headR * 0.1f))
  drawCircle(skin, radius = headR * 0.24f, center = Offset(bodyCx + headR * 0.96f, headCenterY + headR * 0.1f))

  // Head from behind
  drawOval(skin, Offset(bodyCx - headR, headCenterY - headR * 1.12f), Size(headR * 2f, headR * 2.18f))
  drawHairBack(bodyCx, headCenterY, headR, avatar.hairStyle, avatar.gender)
  if (avatar.capStyle != HustleCapStyle.NONE) {
    drawArc(
      color = avatar.capStyle.color,
      startAngle = 180f,
      sweepAngle = 180f,
      useCenter = true,
      topLeft = Offset(bodyCx - headR * 1.06f, headCenterY - headR * 1.18f),
      size = Size(headR * 2.12f, headR * 1.65f),
    )
    drawLine(Color.Black.copy(alpha = 0.35f), Offset(bodyCx - headR * 0.85f, headCenterY - headR * 0.28f), Offset(bodyCx + headR * 0.85f, headCenterY - headR * 0.28f), strokeWidth = 4f)
  }
}

private fun DrawScope.drawHairFront(cx: Float, topY: Float, radius: Float, hair: HairStyle, gender: AvatarGender) {
  val hairColor = Color(0xFF1A1412)
  when (hair) {
    HairStyle.LOW_CUT, HairStyle.FADE -> {
      drawArc(hairColor, 180f, 180f, true, Offset(cx - radius, topY - radius * 0.42f), Size(radius * 2f, radius * 1.1f))
    }
    HairStyle.AFRO -> {
      drawCircle(hairColor, radius = radius * 1.18f, center = Offset(cx, topY - radius * 0.08f))
    }
    HairStyle.BRAIDS -> {
      drawArc(hairColor, 180f, 180f, true, Offset(cx - radius * 1.05f, topY - radius * 0.45f), Size(radius * 2.1f, radius * 1.25f))
      for (dx in listOf(-0.95f, -0.7f, 0.7f, 0.95f)) {
        drawLine(hairColor, Offset(cx + radius * dx, topY), Offset(cx + radius * dx * 1.05f, topY + radius * 1.75f), strokeWidth = radius * 0.22f, cap = StrokeCap.Round)
      }
    }
    HairStyle.DREADS -> {
      drawArc(hairColor, 180f, 180f, true, Offset(cx - radius * 1.08f, topY - radius * 0.48f), Size(radius * 2.16f, radius * 1.2f))
      for (i in -3..3) {
        val x = cx + i * radius * 0.29f
        if (abs(i) >= 2 || gender == AvatarGender.MAN) {
          drawLine(hairColor, Offset(x, topY - radius * 0.12f), Offset(x * 1.0f + i * 2f, topY + radius * (if (abs(i) >= 2) 1.3f else 0.15f)), strokeWidth = radius * 0.20f, cap = StrokeCap.Round)
        }
      }
    }
  }
}

private fun DrawScope.drawHairBack(cx: Float, headCy: Float, r: Float, hair: HairStyle, gender: AvatarGender) {
  val hairColor = Color(0xFF1A1412)
  when (hair) {
    HairStyle.LOW_CUT -> drawOval(hairColor, Offset(cx - r * 0.98f, headCy - r * 1.08f), Size(r * 1.96f, r * 1.45f))
    HairStyle.FADE -> {
      drawOval(hairColor, Offset(cx - r * 0.92f, headCy - r * 1.08f), Size(r * 1.84f, r * 1.05f))
      drawOval(hairColor.copy(alpha = 0.55f), Offset(cx - r * 0.96f, headCy - r * 0.3f), Size(r * 1.92f, r * 0.55f))
    }
    HairStyle.AFRO -> drawCircle(hairColor, radius = r * 1.22f, center = Offset(cx, headCy - r * 0.28f))
    HairStyle.BRAIDS -> {
      drawOval(hairColor, Offset(cx - r * 1.05f, headCy - r * 1.08f), Size(r * 2.1f, r * 1.3f))
      for (i in -3..3) {
        val x = cx + i * r * 0.27f
        drawLine(hairColor, Offset(x, headCy - r * 0.35f), Offset(x, headCy + r * 1.55f), strokeWidth = r * 0.22f, cap = StrokeCap.Round)
      }
    }
    HairStyle.DREADS -> {
      drawOval(hairColor, Offset(cx - r * 1.06f, headCy - r * 1.1f), Size(r * 2.12f, r * 1.25f))
      val len = if (gender == AvatarGender.WOMAN) 1.5f else 1.1f
      for (i in -3..3) {
        val x = cx + i * r * 0.28f
        drawLine(hairColor, Offset(x, headCy - r * 0.35f), Offset(x, headCy + r * len), strokeWidth = r * 0.23f, cap = StrokeCap.Round)
      }
    }
  }
}

private fun DrawScope.drawCapFront(cx: Float, capY: Float, radius: Float, cap: HustleCapStyle) {
  drawArc(cap.color, 180f, 180f, true, Offset(cx - radius, capY - radius * 0.7f), Size(radius * 2f, radius * 1.35f))
  if (cap != HustleCapStyle.BEANIE) {
    drawOval(lerp(cap.color, Color.Black, 0.25f), Offset(cx - radius * 0.92f, capY - radius * 0.1f), Size(radius * 1.84f, radius * 0.34f))
  }
}

private fun DrawScope.drawGlassesFront(cx: Float, eyeY: Float, span: Float, style: HustleGlassesStyle) {
  val frame = if (style == HustleGlassesStyle.GOLD_FRAMES) Color(0xFFEAB308) else Color(0xFF111827)
  val lens = if (style == HustleGlassesStyle.GOLD_FRAMES) Color(0xFF1E293B).copy(alpha = 0.45f) else Color(0xFF09090B).copy(alpha = 0.88f)
  drawRoundRect(lens, Offset(cx - span * 0.96f, eyeY - span * 0.24f), Size(span * 0.82f, span * 0.48f), CornerRadius(10f))
  drawRoundRect(lens, Offset(cx + span * 0.14f, eyeY - span * 0.24f), Size(span * 0.82f, span * 0.48f), CornerRadius(10f))
  drawRoundRect(frame, Offset(cx - span * 0.96f, eyeY - span * 0.24f), Size(span * 0.82f, span * 0.48f), CornerRadius(10f), style = Stroke(3f))
  drawRoundRect(frame, Offset(cx + span * 0.14f, eyeY - span * 0.24f), Size(span * 0.82f, span * 0.48f), CornerRadius(10f), style = Stroke(3f))
  drawLine(frame, Offset(cx - span * 0.14f, eyeY - span * 0.05f), Offset(cx + span * 0.14f, eyeY - span * 0.05f), strokeWidth = 3f)
}

fun DrawScope.drawHustleVehicleShowroom(
  cx: Float,
  groundY: Float,
  width: Float,
  vehicle: HustleVehicleId,
  paintColor: HustleVehicleColor,
) {
  val bodyColor = paintColor.hex
  val bodyDark = lerp(bodyColor, Color.Black, 0.28f)
  val bodyLight = lerp(bodyColor, Color.White, 0.26f)

  // Showroom contact shadow & subtle reflection
  drawOval(
    color = Color.Black.copy(alpha = 0.52f),
    topLeft = Offset(cx - width * 0.54f, groundY - width * 0.06f),
    size = Size(width * 1.08f, width * 0.13f),
  )

  when (vehicle) {
    HustleVehicleId.OKADA, HustleVehicleId.DISPATCH_BIKE -> {
      val wheelR = width * 0.145f
      val rearX = cx - width * 0.29f
      val frontX = cx + width * 0.29f
      val wheelY = groundY - wheelR
      // Wheels
      for (wx in listOf(rearX, frontX)) {
        drawCircle(Color(0xFF0F172A), radius = wheelR, center = Offset(wx, wheelY))
        drawCircle(Color(0xFF94A3B8), radius = wheelR * 0.58f, center = Offset(wx, wheelY), style = Stroke(width * 0.022f))
        drawCircle(Color(0xFF334155), radius = wheelR * 0.22f, center = Offset(wx, wheelY))
      }
      // Frame & Tank
      val frame = Path().apply {
        moveTo(rearX, wheelY - wheelR * 0.35f)
        lineTo(cx - width * 0.04f, wheelY - width * 0.25f)
        lineTo(cx + width * 0.16f, wheelY - width * 0.24f)
        lineTo(frontX, wheelY)
        lineTo(cx + width * 0.12f, wheelY - width * 0.04f)
        lineTo(cx - width * 0.12f, wheelY - width * 0.04f)
        close()
      }
      drawPath(frame, bodyColor)
      drawPath(frame, bodyDark, style = Stroke(3f))
      // Seat
      drawRoundRect(Color(0xFF18181B), Offset(cx - width * 0.26f, wheelY - width * 0.27f), Size(width * 0.32f, width * 0.075f), CornerRadius(14f))
      // Handlebar & Headlight
      drawLine(Color(0xFFCBD5E1), Offset(cx + width * 0.16f, wheelY - width * 0.24f), Offset(cx + width * 0.14f, wheelY - width * 0.42f), strokeWidth = width * 0.03f, cap = StrokeCap.Round)
      drawCircle(Color(0xFFFEF08A), radius = width * 0.042f, center = Offset(cx + width * 0.22f, wheelY - width * 0.31f))
      // Delivery box for Dispatch Bike
      if (vehicle == HustleVehicleId.DISPATCH_BIKE) {
        drawRoundRect(Color(0xFF16A34A), Offset(cx - width * 0.42f, wheelY - width * 0.47f), Size(width * 0.23f, width * 0.22f), CornerRadius(12f))
        drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(cx - width * 0.38f, wheelY - width * 0.42f), Size(width * 0.15f, width * 0.06f), CornerRadius(4f))
      }
    }

    HustleVehicleId.DANFO -> {
      val boxW = width * 0.90f
      val boxH = width * 0.44f
      val left = cx - boxW * 0.5f
      val top = groundY - boxH - width * 0.06f
      drawRoundRect(Brush.verticalGradient(listOf(bodyLight, bodyColor, bodyDark)), Offset(left, top), Size(boxW, boxH), CornerRadius(22f))
      // Iconic twin black stripes
      drawRect(Color(0xFF111827), Offset(left, top + boxH * 0.56f), Size(boxW, boxH * 0.075f))
      drawRect(Color(0xFF111827), Offset(left, top + boxH * 0.67f), Size(boxW, boxH * 0.055f))
      // Windows
      for (i in 0..2) {
        val wx = left + boxW * (0.08f + i * 0.22f)
        drawRoundRect(Color(0xFF0F172A), Offset(wx, top + boxH * 0.13f), Size(boxW * 0.19f, boxH * 0.32f), CornerRadius(10f))
        drawRoundRect(Color(0xFF38BDF8).copy(alpha = 0.30f), Offset(wx + 4f, top + boxH * 0.15f), Size(boxW * 0.08f, boxH * 0.22f), CornerRadius(6f))
      }
      // Windshield
      drawRoundRect(Color(0xFF1E293B), Offset(left + boxW * 0.74f, top + boxH * 0.13f), Size(boxW * 0.21f, boxH * 0.34f), CornerRadius(10f))
      // Roof rack
      drawLine(Color(0xFF94A3B8), Offset(left + boxW * 0.10f, top - width * 0.02f), Offset(left + boxW * 0.72f, top - width * 0.02f), strokeWidth = 5f)
      // Headlight & bumper
      drawRoundRect(Color(0xFFFEF08A), Offset(left + boxW * 0.90f, top + boxH * 0.60f), Size(boxW * 0.08f, boxH * 0.16f), CornerRadius(6f))
      drawRoundRect(Color(0xFF1E293B), Offset(left + boxW * 0.88f, top + boxH * 0.86f), Size(boxW * 0.14f, boxH * 0.14f), CornerRadius(8f))
      drawWheelsPair(cx - width * 0.28f, cx + width * 0.28f, groundY - width * 0.085f, width * 0.085f)
    }

    HustleVehicleId.SMALL_CAR, HustleVehicleId.SUV, HustleVehicleId.LUXURY_CAR -> {
      val carW = width * 0.94f
      val isSuv = vehicle == HustleVehicleId.SUV
      val isLux = vehicle == HustleVehicleId.LUXURY_CAR
      val bodyH = width * (if (isSuv) 0.26f else if (isLux) 0.19f else 0.22f)
      val cabinH = width * (if (isSuv) 0.18f else if (isLux) 0.11f else 0.14f)
      val left = cx - carW * 0.5f
      val bodyTop = groundY - bodyH - width * 0.07f

      // Cabin silhouette
      val cabin = Path().apply {
        moveTo(left + carW * 0.14f, bodyTop)
        lineTo(left + carW * (if (isSuv) 0.20f else 0.30f), bodyTop - cabinH)
        lineTo(left + carW * (if (isSuv) 0.74f else 0.66f), bodyTop - cabinH)
        lineTo(left + carW * 0.82f, bodyTop)
        close()
      }
      drawPath(cabin, Brush.verticalGradient(listOf(bodyLight, bodyColor)))
      // Windows
      val glass = Path().apply {
        moveTo(left + carW * 0.19f, bodyTop - 3f)
        lineTo(left + carW * (if (isSuv) 0.23f else 0.32f), bodyTop - cabinH + 8f)
        lineTo(left + carW * (if (isSuv) 0.71f else 0.63f), bodyTop - cabinH + 8f)
        lineTo(left + carW * 0.77f, bodyTop - 3f)
        close()
      }
      drawPath(glass, Color(0xFF0F172A))
      drawLine(Color(0xFF38BDF8).copy(alpha = 0.28f), Offset(left + carW * 0.45f, bodyTop - cabinH + 10f), Offset(left + carW * 0.56f, bodyTop - 6f), strokeWidth = 10f)

      // Main chassis
      drawRoundRect(
        Brush.verticalGradient(listOf(bodyLight, bodyColor, bodyDark)),
        Offset(left, bodyTop),
        Size(carW, bodyH),
        CornerRadius(if (isLux) 28f else 18f),
      )
      // Side crease & glow headlights
      drawLine(Color.White.copy(alpha = 0.35f), Offset(left + carW * 0.08f, bodyTop + bodyH * 0.45f), Offset(left + carW * 0.90f, bodyTop + bodyH * 0.45f), strokeWidth = 3f)
      drawRoundRect(Color(0xFFFEF08A), Offset(left + carW * 0.88f, bodyTop + bodyH * 0.22f), Size(carW * 0.10f, bodyH * 0.22f), CornerRadius(8f))
      drawRoundRect(Color(0xFFEF4444), Offset(left + carW * 0.01f, bodyTop + bodyH * 0.22f), Size(carW * 0.07f, bodyH * 0.24f), CornerRadius(6f))
      if (isLux) {
        // Sport spoiler
        drawLine(bodyDark, Offset(left + carW * 0.04f, bodyTop - width * 0.04f), Offset(left + carW * 0.14f, bodyTop - width * 0.04f), strokeWidth = 8f, cap = StrokeCap.Round)
      }
      drawWheelsPair(cx - carW * 0.30f, cx + carW * 0.30f, groundY - width * 0.085f, width * (if (isSuv) 0.095f else 0.085f))
    }
  }
}

private fun DrawScope.drawWheelsPair(leftX: Float, rightX: Float, cy: Float, r: Float) {
  for (wx in listOf(leftX, rightX)) {
    drawCircle(Color(0xFF09090B), radius = r, center = Offset(wx, cy))
    drawCircle(Color(0xFFCBD5E1), radius = r * 0.62f, center = Offset(wx, cy))
    drawCircle(Color(0xFF334155), radius = r * 0.42f, center = Offset(wx, cy))
    drawCircle(Color(0xFFE2E8F0), radius = r * 0.15f, center = Offset(wx, cy))
  }
}

fun DrawScope.drawPlayerVehicleRear(
  cx: Float,
  groundY: Float,
  scaleW: Float,
  vehicle: HustleVehicleId,
  paintColor: HustleVehicleColor,
  avatar: HustleAvatarConfig,
  jumpLift: Float,
  turnLean: Float = 0f,
  moveTime: Float = 0f,
  speedRatio: Float = 0f,
) {
  val body = paintColor.hex
  val dark = lerp(body, Color.Black, 0.26f)
  val bounce = if (speedRatio > 0.08f) kotlin.math.abs(sin(moveTime * 14f)) * scaleW * 0.018f * speedRatio else kotlin.math.sin(moveTime * 6f) * scaleW * 0.004f
  val tiltShift = turnLean * scaleW * 0.055f
  val topY = groundY - jumpLift - bounce
  drawOval(Color.Black.copy(alpha = 0.44f), Offset(cx - scaleW * 0.56f, groundY - scaleW * 0.07f), Size(scaleW * 1.12f, scaleW * 0.15f))

  // Subtle live exhaust puff behind moving vehicle
  if (speedRatio > 0.05f || kotlin.math.sin(moveTime * 4f) > 0.2f) {
    val puffPhase = (moveTime * (2.6f + speedRatio * 3.8f)) % 1f
    val puffX = cx - scaleW * 0.28f - tiltShift * 0.5f - puffPhase * scaleW * 0.08f
    val puffY = groundY - scaleW * 0.08f + puffPhase * scaleW * 0.04f
    drawCircle(
      color = Color(0xFFE2E8F0).copy(alpha = (1f - puffPhase) * (0.18f + speedRatio * 0.22f)),
      radius = scaleW * (0.04f + puffPhase * 0.08f),
      center = Offset(puffX, puffY),
    )
  }

  when (vehicle) {
    HustleVehicleId.OKADA, HustleVehicleId.DISPATCH_BIKE -> {
      drawRoundRect(Color(0xFF0F172A), Offset(cx - scaleW * 0.09f + tiltShift * 0.4f, topY - scaleW * 0.38f), Size(scaleW * 0.18f, scaleW * 0.38f), CornerRadius(14f))
      drawRoundRect(body, Offset(cx - scaleW * 0.20f + tiltShift * 0.7f, topY - scaleW * 0.48f), Size(scaleW * 0.40f, scaleW * 0.24f), CornerRadius(16f))
      val tailAlpha = if (speedRatio > 0.08f) 0.95f else 0.70f
      drawCircle(Color(0xFFEF4444).copy(alpha = tailAlpha), radius = scaleW * 0.055f, center = Offset(cx + tiltShift * 0.7f, topY - scaleW * 0.36f))
      if (vehicle == HustleVehicleId.DISPATCH_BIKE) {
        drawRoundRect(Color(0xFF16A34A), Offset(cx - scaleW * 0.24f + tiltShift * 0.8f, topY - scaleW * 0.70f), Size(scaleW * 0.48f, scaleW * 0.26f), CornerRadius(10f))
      }
      drawHustleCharacterBack(
        cx = cx + tiltShift * 0.6f,
        feetY = topY - scaleW * 0.12f,
        scaleHeight = scaleW * 1.05f,
        avatar = avatar,
        walkPhase = moveTime * (if (speedRatio > 0.1f) 3.5f else 0f),
        isRunning = false,
        jumpLift = 0f,
        turnLean = turnLean,
      )
    }
    HustleVehicleId.DANFO -> {
      val h = scaleW * 0.96f
      drawRoundRect(body, Offset(cx - scaleW * 0.48f + tiltShift, topY - h), Size(scaleW * 0.96f, h * 0.92f), CornerRadius(18f))
      drawRect(Color(0xFF111827), Offset(cx - scaleW * 0.48f + tiltShift, topY - h * 0.40f), Size(scaleW * 0.96f, h * 0.08f))
      drawRect(Color(0xFF111827), Offset(cx - scaleW * 0.48f + tiltShift, topY - h * 0.28f), Size(scaleW * 0.96f, h * 0.05f))
      drawRoundRect(Color(0xFF0F172A), Offset(cx - scaleW * 0.39f + tiltShift, topY - h * 0.88f), Size(scaleW * 0.78f, h * 0.34f), CornerRadius(10f))
      // Windshield moving street reflection glint
      val glintX = cx - scaleW * 0.28f + tiltShift + ((moveTime * 48f) % (scaleW * 0.56f))
      drawLine(Color.White.copy(alpha = 0.20f), Offset(glintX, topY - h * 0.85f), Offset(glintX + scaleW * 0.08f, topY - h * 0.58f), strokeWidth = 4f)
      // Taillight glow
      val glow = if (speedRatio < 0.08f) 0.45f else 0.18f
      drawCircle(Color(0xFFEF4444).copy(alpha = glow), radius = scaleW * 0.11f, center = Offset(cx - scaleW * 0.33f + tiltShift, topY - h * 0.17f))
      drawCircle(Color(0xFFEF4444).copy(alpha = glow), radius = scaleW * 0.11f, center = Offset(cx + scaleW * 0.33f + tiltShift, topY - h * 0.17f))
      drawRoundRect(Color(0xFFEF4444), Offset(cx - scaleW * 0.42f + tiltShift, topY - h * 0.22f), Size(scaleW * 0.18f, h * 0.10f), CornerRadius(6f))
      drawRoundRect(Color(0xFFEF4444), Offset(cx + scaleW * 0.24f + tiltShift, topY - h * 0.22f), Size(scaleW * 0.18f, h * 0.10f), CornerRadius(6f))
      drawRoundRect(Color(0xFFF8FAFC), Offset(cx - scaleW * 0.14f + tiltShift, topY - h * 0.20f), Size(scaleW * 0.28f, h * 0.08f), CornerRadius(4f))
    }
    else -> {
      val h = scaleW * (if (vehicle == HustleVehicleId.SUV) 0.72f else 0.56f)
      drawRoundRect(dark, Offset(cx - scaleW * 0.50f + tiltShift, topY - h * 0.28f), Size(scaleW * 1.0f, h * 0.26f), CornerRadius(10f))
      drawRoundRect(body, Offset(cx - scaleW * 0.48f + tiltShift, topY - h * 0.68f), Size(scaleW * 0.96f, h * 0.48f), CornerRadius(18f))
      drawRoundRect(body, Offset(cx - scaleW * 0.38f + tiltShift, topY - h), Size(scaleW * 0.76f, h * 0.42f), CornerRadius(18f))
      drawRoundRect(Color(0xFF0F172A), Offset(cx - scaleW * 0.31f + tiltShift, topY - h * 0.93f), Size(scaleW * 0.62f, h * 0.28f), CornerRadius(10f))
      val glow = if (speedRatio < 0.08f) 0.45f else 0.18f
      drawCircle(Color(0xFFEF4444).copy(alpha = glow), radius = scaleW * 0.11f, center = Offset(cx - scaleW * 0.33f + tiltShift, topY - h * 0.45f))
      drawCircle(Color(0xFFEF4444).copy(alpha = glow), radius = scaleW * 0.11f, center = Offset(cx + scaleW * 0.33f + tiltShift, topY - h * 0.45f))
      drawRoundRect(Color(0xFFEF4444), Offset(cx - scaleW * 0.43f + tiltShift, topY - h * 0.52f), Size(scaleW * 0.20f, h * 0.14f), CornerRadius(6f))
      drawRoundRect(Color(0xFFEF4444), Offset(cx + scaleW * 0.23f + tiltShift, topY - h * 0.52f), Size(scaleW * 0.20f, h * 0.14f), CornerRadius(6f))
      drawRoundRect(Color(0xFFF8FAFC), Offset(cx - scaleW * 0.12f + tiltShift, topY - h * 0.36f), Size(scaleW * 0.24f, h * 0.10f), CornerRadius(4f))
    }
  }
}
