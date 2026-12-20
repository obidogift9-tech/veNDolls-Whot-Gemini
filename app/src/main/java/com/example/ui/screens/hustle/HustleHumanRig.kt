package com.example.ui.screens.hustle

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
import com.example.model.AvatarGender
import com.example.model.HairStyle
import com.example.model.HustleAvatarConfig
import com.example.model.HustleCapStyle
import com.example.model.HustleGlassesStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Articulated multi-joint human character rig (hips -> knees -> ankles/shoes,
 * shoulders -> elbows -> hands, torso -> neck -> head, black suit & gold tie).
 *
 * Smoothly blends between:
 *  - Back view (facingAngle = 0, walking up/away into the Lagos street)
 *  - Right profile (facingAngle = +PI/2, turning & walking right)
 *  - Left profile (facingAngle = -PI/2, turning & walking left)
 *  - Front view (facingAngle = PI, walking down toward camera)
 *
 * Walk & Run cycles use true opposite arm/leg motion, knee bends, foot lift,
 * natural body bob per step, jump tuck + landing knee cushion, and subtle idle breathing.
 */
fun DrawScope.drawLiveHumanRig(
  cx: Float,
  feetY: Float,
  scaleHeight: Float,
  avatar: HustleAvatarConfig,
  facingAngle: Float,
  stridePhase: Float,
  moveBlend: Float,
  isRunning: Boolean,
  jumpLift: Float,
  jumpVz: Float,
  landingSquash: Float,
  idleTime: Float,
  showShadow: Boolean = true,
) {
  val h = scaleHeight
  val skin = avatar.skinTone.hex
  val shirt = avatar.shirtStyle
  val trousers = avatar.trouserColor.color
  val shoes = avatar.shoeColor.color
  val isWoman = avatar.gender == AvatarGender.WOMAN

  // Direction projection: cosF=+1 (back), cosF=-1 (front), sinF=+1 (facing right), sinF=-1 (facing left)
  val sinF = sin(facingAngle)
  val cosF = cos(facingAngle)
  val sideAmount = abs(sinF) // 0 = pure back/front, 1 = pure side profile
  val isFrontView = cosF < -0.10f
  val facingSign = if (sinF >= 0f) 1f else -1f

  // Width narrows naturally when turning sideways into profile
  val baseWidth = h * (if (isWoman) 0.34f else 0.39f)
  val profileWidth = baseWidth * (1f - sideAmount * 0.44f)

  // Contact shadow shrinks as player jumps higher
  if (showShadow) {
    val shadowScale = (1f - (jumpLift / (h * 0.72f))).coerceIn(0.42f, 1.05f)
    drawOval(
      color = Color.Black.copy(alpha = 0.40f * shadowScale),
      topLeft = Offset(cx - baseWidth * 0.70f * shadowScale, feetY - h * 0.035f),
      size = Size(baseWidth * 1.40f * shadowScale, h * 0.07f * shadowScale),
    )
  }

  val blend = moveBlend.coerceIn(0f, 1f)
  val runFactor = if (isRunning) 1f else 0f
  val breath = sin(idleTime * 2.4f) * h * 0.008f * (1f - blend * 0.6f)
  val stepBob = abs(sin(stridePhase)) * h * (0.022f + runFactor * 0.022f) * blend

  // Jump tuck & landing knee bend squash
  val airFactor = (jumpLift / (h * 0.14f)).coerceIn(0f, 1f)
  val squashDrop = (landingSquash * h * 0.065f) + (airFactor * h * 0.04f)
  val groundBaseY = feetY - jumpLift

  // Hip / shoulder / head heights (with natural bob, breathing, and knee-bend drop!)
  val legLength = h * 0.43f - squashDrop * 0.6f
  val hipY = groundBaseY - legLength - stepBob
  val torsoLeanX = if (isRunning) {
    sinF * h * 0.045f * blend
  } else {
    sinF * h * 0.015f * blend
  }
  val shoulderTwist = sin(stridePhase) * (0.08f + runFactor * 0.06f) * blend * (1f - sideAmount * 0.5f)
  val shoulderY = hipY - h * 0.285f + squashDrop * 0.25f + breath
  val shoulderCx = cx + torsoLeanX
  val headCx = shoulderCx + torsoLeanX * 0.25f
  val headCy = shoulderY - h * 0.135f + breath * 0.4f

  // Compute articulated left/right leg kinematics (hip -> knee -> ankle)
  val leftLegPhase = stridePhase
  val rightLegPhase = stridePhase + PI.toFloat()

  fun legPose(phase: Float, isLeft: Boolean): LegPose {
    val sideOffset = if (isLeft) -1f else 1f
    val hipX = cx + sideOffset * (profileWidth * 0.26f)
    val swing = sin(phase) * blend // -1 (back) .. +1 (forward)
    val strideX = (0.14f + runFactor * 0.09f) * h
    val strideDepthLift = (0.048f + runFactor * 0.052f) * h
    val kneeBendBase = (maxOf(0f, cos(phase)) * (0.05f + runFactor * 0.045f) * h * blend) +
      (landingSquash * h * 0.05f) +
      (airFactor * (if (jumpVz > 0f) 0.08f else 0.05f) * h)

    // In profile view, legs swing clearly left/right horizontally!
    // In front/back view, legs step vertically (lift/plant) with small width sway!
    val footX = hipX + sinF * (swing * strideX)
    val depthSwingLift = if (cosF >= 0f) maxOf(0f, swing) else maxOf(0f, -swing)
    val footLiftY = (depthSwingLift * strideDepthLift * (1f - sideAmount * 0.4f)) +
      (maxOf(0f, sin(phase)) * sideAmount * h * (0.036f + runFactor * 0.03f) * blend) +
      (airFactor * h * (if (isLeft) 0.075f else 0.055f))
    val footY = groundBaseY - footLiftY

    // Knee bends naturally forward in the direction of facing!
    val kneeForwardX = (if (sideAmount > 0.25f) facingSign * 0.035f * h else 0f) +
      sinF * (swing * strideX * 0.55f + 0.025f * h)
    val kneeX = (hipX + footX) * 0.5f + kneeForwardX * (0.35f + blend * 0.65f + airFactor * 0.8f)
    val kneeY = (hipY + footY) * 0.5f - kneeBendBase * 0.45f
    return LegPose(Offset(hipX, hipY), Offset(kneeX, kneeY), Offset(footX, footY), isLeft, footLiftY)
  }

  val leftLeg = legPose(leftLegPhase, true)
  val rightLeg = legPose(rightLegPhase, false)

  // Compute opposite articulated arm kinematics (shoulder -> elbow -> hand)
  // Left arm swings WITH right leg; right arm swings WITH left leg!
  fun armPose(phase: Float, isLeft: Boolean): ArmPose {
    val sideOffset = if (isLeft) -1f else 1f
    val shX = shoulderCx + sideOffset * (profileWidth * 0.50f)
    val shY = shoulderY + h * 0.025f
    val swing = sin(phase) * blend
    val armReach = (0.085f + runFactor * 0.065f) * h
    val upperLen = h * 0.135f
    val foreLen = h * 0.125f

    val elbowX = shX + sideOffset * (if (sideAmount < 0.35f) h * 0.02f else 0f) + sinF * (swing * armReach * 0.55f)
    val elbowY = shY + upperLen - abs(swing) * h * 0.025f - runFactor * blend * h * 0.015f

    // Elbow bends forward while swinging (stronger during Run!)
    val handX = elbowX + sinF * (swing * armReach * 0.72f + (0.02f + runFactor * 0.03f) * h * blend)
    val handLift = maxOf(0f, swing) * h * (0.04f + runFactor * 0.04f) * blend + (runFactor * blend * h * 0.035f)
    val handY = elbowY + foreLen - handLift - (airFactor * h * 0.055f)
    return ArmPose(Offset(shX, shY), Offset(elbowX, elbowY), Offset(handX, handY), isLeft)
  }

  val leftArm = armPose(rightLegPhase, true)
  val rightArm = armPose(leftLegPhase, false)

  val legStroke = baseWidth * (if (isWoman) 0.22f else 0.26f)
  val armStroke = baseWidth * 0.19f
  val legColor = if (isWoman && shirt.isStriped) skin else trousers
  val sleeveColor = if (shirt.isStriped) shirt.accent else shirt.primary

  // Draw order for proper depth occlusion when turning in profile!
  val drawLeftFirst = facingSign > 0f // if facing right, left arm/leg are behind body
  val backArm = if (drawLeftFirst) leftArm else rightArm
  val frontArm = if (drawLeftFirst) rightArm else leftArm
  val backLeg = if (drawLeftFirst) leftLeg else rightLeg
  val frontLeg = if (drawLeftFirst) rightLeg else leftLeg

  // 1. Back Arm (when walking sideways)
  if (sideAmount > 0.2f || !isFrontView) {
    drawArticulatedArm(backArm, armStroke, sleeveColor, skin, shirt.isSuit, shirt.accent)
  }

  // 2. Back Leg + Shoe
  drawArticulatedLeg(backLeg, legStroke, legColor, shoes, facingSign, sideAmount, h)

  // 3. Front Leg + Shoe
  drawArticulatedLeg(frontLeg, legStroke, legColor, shoes, facingSign, sideAmount, h)

  // 4. Tailored Torso (with Suit Gold Trim & Gold Tie OR Stripes OR Shirt!)
  val shW = profileWidth * (if (isWoman) 0.92f else 1.08f) * (1f + shoulderTwist * 0.08f)
  val waistW = profileWidth * (if (isWoman) 0.72f else 0.84f)
  val torsoBottomY = if (isWoman && shirt.isStriped) hipY + h * 0.16f else hipY + h * 0.03f

  val torsoPath = Path().apply {
    moveTo(shoulderCx - shW * 0.5f, shoulderY)
    lineTo(shoulderCx + shW * 0.5f, shoulderY)
    lineTo(cx + waistW * 0.5f, torsoBottomY)
    lineTo(cx - waistW * 0.5f, torsoBottomY)
    close()
  }
  drawPath(torsoPath, shirt.primary)

  // Subtle shading for depth on suit/shirt
  drawPath(
    torsoPath,
    Brush.horizontalGradient(
      listOf(Color.Black.copy(alpha = 0.20f), Color.Transparent, Color.White.copy(alpha = 0.08f))
    ),
  )

  if (shirt.isStriped) {
    clipPath(torsoPath) {
      val totalH = torsoBottomY - shoulderY
      for (i in 0..10) {
        if (i % 2 == 0) {
          drawRect(shirt.accent, Offset(shoulderCx - shW * 0.7f, shoulderY + i * (totalH / 10.5f)), Size(shW * 1.4f, totalH / 19f))
        }
      }
    }
  } else if (shirt.isSuit) {
    if (isFrontView) {
      // Crisp white shirt V + SHINING GOLD TIE + gold lapel piping!
      val vPath = Path().apply {
        moveTo(shoulderCx - shW * 0.22f, shoulderY)
        lineTo(shoulderCx, shoulderY + h * 0.155f)
        lineTo(shoulderCx + shW * 0.22f, shoulderY)
        close()
      }
      drawPath(vPath, Color(0xFFF8FAFC))
      // Gold necktie knot + blade
      val tiePath = Path().apply {
        moveTo(shoulderCx - shW * 0.055f, shoulderY + h * 0.01f)
        lineTo(shoulderCx + shW * 0.055f, shoulderY + h * 0.01f)
        lineTo(shoulderCx + shW * 0.045f, shoulderY + h * 0.045f)
        lineTo(shoulderCx + shW * 0.075f, shoulderY + h * 0.165f)
        lineTo(shoulderCx, shoulderY + h * 0.20f)
        lineTo(shoulderCx - shW * 0.075f, shoulderY + h * 0.165f)
        lineTo(shoulderCx - shW * 0.045f, shoulderY + h * 0.045f)
        close()
      }
      drawPath(tiePath, Color(0xFFFACC15))
      drawPath(tiePath, Color(0xFF854D0E), style = Stroke(width = 1.6f))
      // Gold lapel trim
      drawLine(shirt.accent, Offset(shoulderCx - shW * 0.24f, shoulderY), Offset(shoulderCx - shW * 0.05f, shoulderY + h * 0.165f), strokeWidth = 3.2f)
      drawLine(shirt.accent, Offset(shoulderCx + shW * 0.24f, shoulderY), Offset(shoulderCx + shW * 0.05f, shoulderY + h * 0.165f), strokeWidth = 3.2f)
      drawLine(Color(0xFF09090B), Offset(shoulderCx, shoulderY + h * 0.165f), Offset(cx, torsoBottomY), strokeWidth = 2.4f)
    } else if (sideAmount > 0.35f) {
      // Side profile view: hint of crisp white collar + shining GOLD TIE peeking from chest!
      val chestX = shoulderCx + facingSign * shW * 0.42f
      drawLine(Color(0xFFF8FAFC), Offset(chestX, shoulderY + 2f), Offset(chestX + facingSign * 5f, shoulderY + h * 0.08f), strokeWidth = 6f, cap = StrokeCap.Round)
      drawLine(Color(0xFFFACC15), Offset(chestX + facingSign * 3f, shoulderY + h * 0.02f), Offset(chestX + facingSign * 8f, shoulderY + h * 0.16f), strokeWidth = 6f, cap = StrokeCap.Round)
      drawLine(shirt.accent, Offset(shoulderCx + facingSign * shW * 0.15f, shoulderY + 2f), Offset(chestX, shoulderY + h * 0.10f), strokeWidth = 2.8f)
    } else {
      // Back view: sharp tailored black suit with signature GOLD shoulder/center seam + gold tie wrap collar!
      drawLine(shirt.accent, Offset(shoulderCx - shW * 0.46f, shoulderY + 4f), Offset(shoulderCx, shoulderY + h * 0.095f), strokeWidth = 3.4f)
      drawLine(shirt.accent, Offset(shoulderCx + shW * 0.46f, shoulderY + 4f), Offset(shoulderCx, shoulderY + h * 0.095f), strokeWidth = 3.4f)
      drawLine(shirt.accent.copy(alpha = 0.8f), Offset(shoulderCx, shoulderY + h * 0.095f), Offset(cx, torsoBottomY - h * 0.02f), strokeWidth = 2.4f)
      drawLine(Color(0xFF09090B), Offset(cx - waistW * 0.5f, torsoBottomY - 2f), Offset(cx + waistW * 0.5f, torsoBottomY - 2f), strokeWidth = 3f)
    }
  } else {
    drawLine(shirt.accent, Offset(shoulderCx, shoulderY + 4f), Offset(cx, torsoBottomY - 2f), strokeWidth = 2.2f)
  }

  // Belt
  if (!(isWoman && shirt.isStriped)) {
    drawRect(Color(0xFF18181B), Offset(cx - waistW * 0.50f, hipY - h * 0.012f), Size(waistW, h * 0.024f))
    if (isFrontView) {
      drawRect(Color(0xFFEAB308), Offset(cx - waistW * 0.11f, hipY - h * 0.013f), Size(waistW * 0.22f, h * 0.026f))
    }
  }

  // 5. Front Arm (always drawn cleanly over torso!)
  drawArticulatedArm(frontArm, armStroke, sleeveColor, skin, shirt.isSuit, shirt.accent)
  if (sideAmount <= 0.2f && isFrontView) {
    drawArticulatedArm(backArm, armStroke, sleeveColor, skin, shirt.isSuit, shirt.accent)
  }

  // 6. Neck + Head + Hair/Cap/Eyes/Glasses
  val headR = baseWidth * 0.255f
  drawRect(lerp(skin, Color.Black, 0.12f), Offset(headCx - headR * 0.42f, shoulderY - h * 0.048f), Size(headR * 0.84f, h * 0.062f))
  if (shirt.isSuit) {
    // Crisp white shirt collar peeking above jacket
    drawLine(Color(0xFFF8FAFC), Offset(headCx - headR * 0.65f, shoulderY + 1f), Offset(headCx + headR * 0.65f, shoulderY + 1f), strokeWidth = 5f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFACC15), Offset(headCx - headR * 0.2f, shoulderY + 3f), Offset(headCx + headR * 0.2f, shoulderY + 3f), strokeWidth = 3f)
  }

  // Ears
  if (sideAmount < 0.7f) {
    drawCircle(skin, radius = headR * 0.22f, center = Offset(headCx - headR * 0.94f, headCy + headR * 0.08f))
    drawCircle(skin, radius = headR * 0.22f, center = Offset(headCx + headR * 0.94f, headCy + headR * 0.08f))
  } else {
    drawCircle(lerp(skin, Color.Black, 0.08f), radius = headR * 0.22f, center = Offset(headCx - facingSign * headR * 0.20f, headCy + headR * 0.08f))
  }

  // Head Oval
  drawOval(skin, Offset(headCx - headR * (1f - sideAmount * 0.08f), headCy - headR * 1.12f), Size(headR * 2f * (1f - sideAmount * 0.08f), headR * 2.18f))

  // Hair / Cap / Facial Details based on smooth facing direction!
  val hairColor = Color(0xFF1A1412)
  when {
    isFrontView -> {
      drawArc(hairColor, 180f, 180f, true, Offset(headCx - headR, headCy - headR * 1.16f), Size(headR * 2f, headR * 1.18f))
      if (avatar.hairStyle == HairStyle.BRAIDS || avatar.hairStyle == HairStyle.DREADS) {
        for (dx in listOf(-0.92f, -0.68f, 0.68f, 0.92f)) {
          drawLine(hairColor, Offset(headCx + headR * dx, headCy - headR * 0.5f), Offset(headCx + headR * dx * 1.05f, headCy + headR * 1.25f), strokeWidth = headR * 0.22f, cap = StrokeCap.Round)
        }
      }
      if (avatar.glassesStyle != HustleGlassesStyle.NONE) {
        val frame = if (avatar.glassesStyle == HustleGlassesStyle.GOLD_FRAMES) Color(0xFFEAB308) else Color(0xFF111827)
        drawRoundRect(Color(0xFF09090B), Offset(headCx - headR * 0.78f, headCy - headR * 0.24f), Size(headR * 0.68f, headR * 0.36f), CornerRadius(8f))
        drawRoundRect(Color(0xFF09090B), Offset(headCx + headR * 0.10f, headCy - headR * 0.24f), Size(headR * 0.68f, headR * 0.36f), CornerRadius(8f))
        drawLine(frame, Offset(headCx - headR * 0.10f, headCy - headR * 0.08f), Offset(headCx + headR * 0.10f, headCy - headR * 0.08f), strokeWidth = 2.8f)
      } else {
        drawCircle(Color(0xFF111827), radius = headR * 0.13f, center = Offset(headCx - headR * 0.36f, headCy - headR * 0.06f))
        drawCircle(Color(0xFF111827), radius = headR * 0.13f, center = Offset(headCx + headR * 0.36f, headCy - headR * 0.06f))
      }
      val smile = Path().apply {
        moveTo(headCx - headR * 0.34f, headCy + headR * 0.42f)
        quadraticTo(headCx, headCy + headR * 0.68f, headCx + headR * 0.34f, headCy + headR * 0.42f)
      }
      drawPath(smile, Color.White, style = Stroke(width = 2.4f, cap = StrokeCap.Round))
    }
    sideAmount > 0.35f -> {
      // Side profile hair + nose/brow/glasses silhouette!
      drawArc(hairColor, 175f, 190f, true, Offset(headCx - headR * 0.96f, headCy - headR * 1.15f), Size(headR * 1.92f, headR * 1.25f))
      drawOval(hairColor, Offset(headCx - facingSign * headR * 0.45f - headR * 0.42f, headCy - headR * 0.80f), Size(headR * 0.90f, headR * 1.15f))
      // Nose & eye
      val eyeX = headCx + facingSign * headR * 0.46f
      drawCircle(Color(0xFF111827), radius = headR * 0.12f, center = Offset(eyeX, headCy - headR * 0.06f))
      drawLine(lerp(skin, Color.Black, 0.2f), Offset(headCx + facingSign * headR * 0.82f, headCy - headR * 0.02f), Offset(headCx + facingSign * headR * 0.98f, headCy + headR * 0.20f), strokeWidth = 3f, cap = StrokeCap.Round)
      if (avatar.glassesStyle != HustleGlassesStyle.NONE) {
        drawRoundRect(Color(0xFF09090B), Offset(eyeX - headR * 0.25f, headCy - headR * 0.22f), Size(headR * 0.56f, headR * 0.32f), CornerRadius(6f))
      }
    }
    else -> {
      // Crisp back-of-head view walking straight down the Lagos street!
      drawOval(hairColor, Offset(headCx - headR * 0.96f, headCy - headR * 1.10f), Size(headR * 1.92f, headR * 1.48f))
      if (avatar.hairStyle == HairStyle.BRAIDS || avatar.hairStyle == HairStyle.DREADS) {
        for (i in -3..3) {
          val x = headCx + i * headR * 0.27f
          drawLine(hairColor, Offset(x, headCy - headR * 0.30f), Offset(x, headCy + headR * 1.42f), strokeWidth = headR * 0.21f, cap = StrokeCap.Round)
        }
      } else if (avatar.hairStyle == HairStyle.AFRO) {
        drawCircle(hairColor, radius = headR * 1.22f, center = Offset(headCx, headCy - headR * 0.26f))
      }
    }
  }

  // Cap on top if equipped
  if (avatar.capStyle != HustleCapStyle.NONE) {
    drawArc(avatar.capStyle.color, 180f, 180f, true, Offset(headCx - headR * 1.06f, headCy - headR * 1.20f), Size(headR * 2.12f, headR * 1.62f))
    if (sideAmount > 0.35f) {
      drawLine(lerp(avatar.capStyle.color, Color.Black, 0.25f), Offset(headCx + facingSign * headR * 0.3f, headCy - headR * 0.32f), Offset(headCx + facingSign * headR * 1.35f, headCy - headR * 0.28f), strokeWidth = headR * 0.28f, cap = StrokeCap.Round)
    }
  }
}

private data class LegPose(val hip: Offset, val knee: Offset, val foot: Offset, val isLeft: Boolean, val liftY: Float)
private data class ArmPose(val shoulder: Offset, val elbow: Offset, val hand: Offset, val isLeft: Boolean)

private fun DrawScope.drawArticulatedLeg(
  pose: LegPose,
  thickness: Float,
  legColor: Color,
  shoeColor: Color,
  facingSign: Float,
  sideAmount: Float,
  charH: Float,
) {
  val shade = if (pose.isLeft) lerp(legColor, Color.Black, 0.08f) else legColor
  // Thigh: hip -> knee
  drawLine(shade, pose.hip, pose.knee, strokeWidth = thickness, cap = StrokeCap.Round)
  // Shin: knee -> ankle/foot
  drawLine(shade, pose.knee, Offset(pose.foot.x, pose.foot.y - charH * 0.025f), strokeWidth = thickness * 0.90f, cap = StrokeCap.Round)
  // Subtle pant crease highlight
  drawLine(Color.White.copy(alpha = 0.14f), pose.hip, pose.knee, strokeWidth = 2f)

  // Shoe planted/tilted at ankle!
  val shoeLen = thickness * (1.28f + sideAmount * 0.38f)
  val shoeH = charH * 0.052f
  val toeShift = if (sideAmount > 0.2f) facingSign * shoeLen * 0.22f else 0f
  drawRoundRect(
    color = shoeColor,
    topLeft = Offset(pose.foot.x - shoeLen * 0.45f + toeShift, pose.foot.y - shoeH * 0.92f),
    size = Size(shoeLen, shoeH),
    cornerRadius = CornerRadius(12f),
  )
  // Crisp white sole line so ground contact & step lift are unmistakable!
  drawLine(
    color = Color.White.copy(alpha = 0.72f),
    start = Offset(pose.foot.x - shoeLen * 0.42f + toeShift, pose.foot.y - 2f),
    end = Offset(pose.foot.x + shoeLen * 0.50f + toeShift, pose.foot.y - 2f),
    strokeWidth = 2.6f,
    cap = StrokeCap.Round,
  )
}

private fun DrawScope.drawArticulatedArm(
  pose: ArmPose,
  thickness: Float,
  sleeveColor: Color,
  skinColor: Color,
  isSuit: Boolean,
  suitAccent: Color,
) {
  // Upper arm
  drawLine(sleeveColor, pose.shoulder, pose.elbow, strokeWidth = thickness, cap = StrokeCap.Round)
  // Forearm (suit keeps jacket sleeve down to wrist; short-sleeve shows skin!)
  val foreColor = if (isSuit) sleeveColor else skinColor
  drawLine(foreColor, pose.elbow, pose.hand, strokeWidth = thickness * 0.88f, cap = StrokeCap.Round)
  if (isSuit) {
    drawLine(suitAccent.copy(alpha = 0.7f), pose.shoulder, pose.elbow, strokeWidth = 2f)
  }
  // Skin hand at wrist
  drawCircle(skinColor, radius = thickness * 0.46f, center = pose.hand)
}
