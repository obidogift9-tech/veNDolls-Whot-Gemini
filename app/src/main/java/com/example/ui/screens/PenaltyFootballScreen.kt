package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ads.WhotAdManager
import com.example.ads.findActivity
import com.example.audio.WhotSoundManager
import com.example.data.PlayerStatsRepository
import com.example.model.HubStats
import com.example.model.JerseyColor
import com.example.model.KeeperLane
import com.example.model.PenaltyTournamentLevel
import com.example.model.ShotOutcome
import com.example.ui.components.NaijaFeltBackdrop
import com.example.ui.components.SoundToggleIconButton
import com.example.ui.components.VendollsTopBar
import com.example.ui.theme.AlertRed
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SuccessGreen
import com.example.util.ShareScoreHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

private const val TOTAL_PENALTIES = 5

@Composable
fun PenaltyFootballScreen(
  hubStats: HubStats,
  repository: PlayerStatsRepository,
  soundManager: WhotSoundManager,
  soundEnabled: Boolean,
  onToggleSound: () -> Unit,
  onBackClick: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var currentLevel by remember {
    mutableStateOf(PenaltyTournamentLevel.byLevelNumber(hubStats.penaltyBestLevel))
  }
  var selectedJersey by remember { mutableStateOf(JerseyColor.NAIJA_GREEN) }
  val kickResults = remember { mutableStateListOf<ShotOutcome>() }

  var isKicking by remember { mutableStateOf(false) }
  var isDragging by remember { mutableStateOf(false) }
  var isRoundDone by remember { mutableStateOf(false) }
  var bannerText by remember { mutableStateOf("Swipe up on the ball toward the goal to shoot!") }
  var dailyBonusEarned by remember { mutableIntStateOf(0) }

  var dragStart by remember { mutableStateOf(Offset.Zero) }
  var dragCurrent by remember { mutableStateOf(Offset.Zero) }
  var aimTargetX by remember { mutableFloatStateOf(0.5f) } // 0..1 across goal frame
  var aimTargetY by remember { mutableFloatStateOf(0.35f) } // 0..1 from crossbar to ground
  var shotPower by remember { mutableFloatStateOf(0f) }

  var keeperTargetLane by remember { mutableStateOf(KeeperLane.CENTER) }
  var strikerKickPhase by remember { mutableFloatStateOf(0f) }
  var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

  val ballProgress = remember { Animatable(0f) }
  val keeperDiveProgress = remember { Animatable(0f) }
  val netShake = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    soundManager.speak("Stadium ready! Swipe up to aim and shoot! ${currentLevel.displayName}!")
  }

  fun resetRound(level: PenaltyTournamentLevel = currentLevel) {
    currentLevel = level
    kickResults.clear()
    isKicking = false
    isDragging = false
    isRoundDone = false
    dailyBonusEarned = 0
    shotPower = 0f
    strikerKickPhase = 0f
    keeperTargetLane = KeeperLane.CENTER
    bannerText = "${level.displayName}: ${level.unlockMessage}"
    scope.launch {
      ballProgress.snapTo(0f)
      keeperDiveProgress.snapTo(0f)
      netShake.snapTo(0f)
    }
  }

  fun executeShot(normX: Float, normY: Float, power: Float) {
    if (isKicking || isRoundDone || kickResults.size >= TOTAL_PENALTIES) return
    isKicking = true
    isDragging = false
    aimTargetX = normX.coerceIn(-0.08f, 1.08f)
    aimTargetY = normY.coerceIn(0.0f, 0.92f)
    shotPower = power.coerceIn(0.25f, 1f)

    // Determine player target lane
    val targetLane = when {
      aimTargetX < 0.36f -> KeeperLane.LEFT
      aimTargetX > 0.64f -> KeeperLane.RIGHT
      else -> KeeperLane.CENTER
    }

    // Smarter keeper as tournament level climbs
    val keeperGuessedRight = Random.nextFloat() < currentLevel.keeperSmartSaveChance
    val keeperLane = if (keeperGuessedRight) {
      targetLane
    } else {
      KeeperLane.entries.random()
    }
    keeperTargetLane = keeperLane

    // Post check for shots right near the outer frame posts
    val nearPost = abs(aimTargetX - 0.0f) < 0.06f || abs(aimTargetX - 1.0f) < 0.06f || aimTargetY < 0.06f
    val outWide = aimTargetX < -0.02f || aimTargetX > 1.02f

    val outcome = when {
      outWide -> ShotOutcome.WIDE
      nearPost && Random.nextFloat() < 0.58f -> ShotOutcome.POST
      keeperLane == targetLane && (power < 0.88f || Random.nextFloat() < 0.72f) -> ShotOutcome.SAVED
      else -> ShotOutcome.GOAL
    }

    soundManager.playGoalWhistle()
    scope.launch {
      strikerKickPhase = 1f
      ballProgress.snapTo(0f)
      keeperDiveProgress.snapTo(0f)
      val flightMs = (420 - (shotPower * 160)).toInt().coerceIn(220, 420)
      launch { ballProgress.animateTo(1f, tween(flightMs, easing = FastOutSlowInEasing)) }
      launch { keeperDiveProgress.animateTo(1f, tween(currentLevel.keeperDiveSpeedMs, easing = FastOutSlowInEasing)) }
      delay((flightMs + 40).toLong())

      kickResults.add(outcome)
      when (outcome) {
        ShotOutcome.GOAL -> {
          bannerText = "GOAAAL! Proper Naija thunderbolt!"
          soundManager.playCrowdRoar()
          soundManager.playCoinChime()
          soundManager.speak("GOAL! Crowd go crazy! What a finish!")
          launch {
            netShake.snapTo(1f)
            netShake.animateTo(0f, tween(450))
          }
        }
        ShotOutcome.SAVED -> {
          bannerText = "SAVED! Keeper don catch am!"
          soundManager.playCrashThud()
          soundManager.speak("Keeper don catch am! Try another corner!")
        }
        ShotOutcome.POST -> {
          bannerText = "POST! Omo, woodwork shake!"
          soundManager.playPostClang()
          soundManager.speak("Post! Omo, so close!")
        }
        ShotOutcome.WIDE -> {
          bannerText = "WIDE! Ball fly over crowd!"
          soundManager.playCrashThud()
          soundManager.speak("Ah! Shot go wide! Aim inside goal!")
        }
      }

      delay(760L)
      strikerKickPhase = 0f
      if (kickResults.size >= TOTAL_PENALTIES) {
        val goals = kickResults.count { it == ShotOutcome.GOAL }
        val res = repository.recordPenaltyRoundFinish(goals, currentLevel)
        dailyBonusEarned = res.bonusCoinsAwarded
        isRoundDone = true
        if (goals >= 3 && currentLevel.levelNumber < 5) {
          soundManager.playFanfare()
          soundManager.speak("Full time! $goals goals! You qualify for ${PenaltyTournamentLevel.byLevelNumber(currentLevel.levelNumber + 1).displayName}!")
        } else {
          soundManager.speak("Full time! You scored $goals out of 5 goals!")
        }
      } else {
        ballProgress.snapTo(0f)
        keeperDiveProgress.snapTo(0f)
        keeperTargetLane = KeeperLane.CENTER
        shotPower = 0f
      }
      isKicking = false
    }
  }

  val goalsScored = kickResults.count { it == ShotOutcome.GOAL }
  val roundCoins = goalsScored * currentLevel.coinPerGoal + if (goalsScored == 5) currentLevel.perfectBonus else 0
  val qualifiedNext = goalsScored >= 3 && currentLevel.levelNumber < 5

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      VendollsTopBar(
        title = "Penalty Football",
        onBackClick = onBackClick,
        actions = {
          SoundToggleIconButton(soundEnabled = soundEnabled, onToggle = onToggleSound)
          IconButton(
            onClick = {
              ShareScoreHelper.shareScore(
                context = context,
                gameName = "Penalty Football",
                scoreSummary = "${currentLevel.displayName}: Scored $goalsScored/5 (Best Level: ${PenaltyTournamentLevel.byLevelNumber(hubStats.penaltyBestLevel).displayName})",
                totalCoins = hubStats.coins,
              )
            },
            modifier = Modifier.testTag("penalty_share_button"),
          ) {
            Icon(Icons.Filled.Share, contentDescription = "Share My Score", tint = NaijaGold)
          }
        },
      )
    },
  ) { innerPadding ->
    NaijaFeltBackdrop {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 620.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          // Tournament Level Strip
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            PenaltyTournamentLevel.entries.forEach { lvl ->
              val unlocked = lvl.levelNumber <= hubStats.penaltyBestLevel
              val selected = currentLevel == lvl
              Surface(
                modifier = Modifier
                  .height(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable(enabled = unlocked && !isKicking) { resetRound(lvl) },
                color = when {
                  selected -> NaijaGold
                  unlocked -> RoyalPurple
                  else -> RoyalPurpleDeep.copy(alpha = 0.65f)
                },
                border = BorderStroke(1.dp, if (selected) CrispWhite else NaijaGold.copy(alpha = 0.4f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  if (!unlocked) {
                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                  } else if (selected) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = RoyalPurpleDeep, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                  }
                  Text(
                    text = lvl.shortName,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = when {
                      selected -> RoyalPurpleDeep
                      unlocked -> CrispWhite
                      else -> Color.White.copy(alpha = 0.5f)
                    },
                  )
                }
              }
            }
          }

          // Scoreboard + 5 Kicks + Jersey Color Selector
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = RoyalPurple,
            border = BorderStroke(1.2.dp, NaijaGold.copy(alpha = 0.55f)),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "$goalsScored / $TOTAL_PENALTIES GOALS",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.Black,
                  color = NaijaGold,
                  fontSize = 14.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  repeat(TOTAL_PENALTIES) { idx ->
                    val res = kickResults.getOrNull(idx)
                    val dotColor = when (res) {
                      ShotOutcome.GOAL -> SuccessGreen
                      ShotOutcome.POST -> NaijaGold
                      ShotOutcome.SAVED, ShotOutcome.WIDE -> AlertRed
                      null -> CrispWhite.copy(alpha = 0.25f)
                    }
                    Box(
                      modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                        .border(1.dp, CrispWhite.copy(alpha = 0.7f), CircleShape),
                    )
                  }
                }
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "JERSEY:",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Black,
                  color = CrispWhite.copy(alpha = 0.8f),
                )
                Row(
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  JerseyColor.entries.forEach { jersey ->
                    val chosen = selectedJersey == jersey
                    Box(
                      modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(jersey.primary)
                        .border(
                          width = if (chosen) 3.dp else 1.dp,
                          color = if (chosen) NaijaGold else CrispWhite.copy(alpha = 0.6f),
                          shape = CircleShape,
                        )
                        .clickable { selectedJersey = jersey },
                    )
                  }
                }
              }
            }
          }

          // Commentary Banner
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = currentLevel.crowdBannerColor,
            border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.55f)),
          ) {
            Text(
              text = bannerText,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.ExtraBold,
              color = CrispWhite,
              textAlign = TextAlign.Center,
              modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 7.dp)
                .testTag("penalty_status_banner"),
            )
          }

          // Power Bar
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text("POWER", fontSize = 11.sp, fontWeight = FontWeight.Black, color = NaijaGold)
            LinearProgressIndicator(
              progress = { shotPower.coerceIn(0f, 1f) },
              modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(RoundedCornerShape(6.dp)),
              color = when {
                shotPower > 0.85f -> AlertRed
                shotPower > 0.55f -> NaijaGold
                else -> SuccessGreen
              },
              trackColor = RoyalPurpleDeep,
            )
            Text(
              text = "${(shotPower * 100).toInt()}%",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = CrispWhite,
            )
          }

          // BIG INTERACTIVE STADIUM (Swipe / Drag to Aim & Shoot!)
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f)
              .clip(RoundedCornerShape(20.dp))
              .border(2.dp, NaijaGold.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
              .onSizeChanged { canvasSize = it }
              .pointerInput(isKicking, isRoundDone) {
                if (isKicking || isRoundDone) return@pointerInput
                detectDragGestures(
                  onDragStart = { start ->
                    isDragging = true
                    dragStart = start
                    dragCurrent = start
                    shotPower = 0.2f
                  },
                  onDrag = { change, dragAmount ->
                    change.consume()
                    dragCurrent += dragAmount
                    val dist = hypot(dragCurrent.x - dragStart.x, dragCurrent.y - dragStart.y)
                    shotPower = (dist / (canvasSize.height * 0.42f).coerceAtLeast(120f)).coerceIn(0.2f, 1f)
                    val goalLeft = canvasSize.width * 0.08f
                    val goalRight = canvasSize.width * 0.92f
                    val goalTop = canvasSize.height * 0.26f
                    val goalBottom = canvasSize.height * 0.58f
                    // Project drag direction forward to goal line
                    val dx = dragCurrent.x - dragStart.x
                    val dy = (dragCurrent.y - dragStart.y).coerceAtMost(-30f)
                    val spotX = canvasSize.width * 0.5f
                    val projectedX = spotX + dx * 1.45f
                    val projectedY = goalBottom + dy * 0.85f
                    aimTargetX = ((projectedX - goalLeft) / (goalRight - goalLeft).coerceAtLeast(1f)).coerceIn(-0.08f, 1.08f)
                    aimTargetY = ((projectedY - goalTop) / (goalBottom - goalTop).coerceAtLeast(1f)).coerceIn(0.0f, 0.92f)
                  },
                  onDragCancel = {
                    isDragging = false
                    shotPower = 0f
                  },
                  onDragEnd = {
                    val swipeUp = dragStart.y - dragCurrent.y
                    if (swipeUp > 36f) {
                      executeShot(aimTargetX, aimTargetY, shotPower.coerceAtLeast(0.45f))
                    } else {
                      isDragging = false
                      shotPower = 0f
                      bannerText = "Swipe UP harder toward the goal to shoot!"
                    }
                  },
                )
              }
              .testTag("penalty_pitch"),
          ) {
            // Real Photorealistic Night Stadium Crowd Backdrop
            Image(
              painter = painterResource(id = R.drawable.img_penalty_stadium_bg_1797757845240),
              contentDescription = "Packed football stadium crowd",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.TopCenter),
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
              val w = size.width
              val h = size.height
              val horizonY = h * 0.44f

              // Pitch grass gradient fading smoothly into stadium backdrop
              drawRect(
                brush = Brush.verticalGradient(
                  colors = listOf(
                    Color.Transparent,
                    Color(0xFF14532D).copy(alpha = 0.82f),
                    Color(0xFF15803D),
                    Color(0xFF166534),
                  ),
                  startY = horizonY * 0.65f,
                  endY = h,
                ),
              )
              // Alternating mowed turf stripes
              for (i in 0..6) {
                if (i % 2 == 0) {
                  drawRect(
                    color = Color.White.copy(alpha = 0.06f),
                    topLeft = Offset(0f, horizonY + i * (h * 0.09f)),
                    size = Size(w, h * 0.09f),
                  )
                }
              }

              // Penalty box white markings
              drawRect(
                color = CrispWhite.copy(alpha = 0.65f),
                topLeft = Offset(w * 0.03f, h * 0.56f),
                size = Size(w * 0.94f, h * 0.36f),
                style = Stroke(width = 3.5f),
              )
              drawRect(
                color = CrispWhite.copy(alpha = 0.65f),
                topLeft = Offset(w * 0.22f, h * 0.56f),
                size = Size(w * 0.56f, h * 0.14f),
                style = Stroke(width = 3f),
              )

              // Goal frame with slight shake on goal!
              val shakeOff = kotlin.math.sin(netShake.value * 40f) * netShake.value * 9f
              val goalLeft = w * 0.08f + shakeOff
              val goalRight = w * 0.92f + shakeOff
              val goalTop = h * 0.26f
              val goalBottom = h * 0.57f
              val goalW = goalRight - goalLeft
              val goalH = goalBottom - goalTop

              drawRect(Color.Black.copy(alpha = 0.24f), Offset(goalLeft, goalTop), Size(goalW, goalH))
              // Crisp Net Mesh
              for (c in 1..14) {
                val x = goalLeft + goalW * c / 15f
                drawLine(Color.White.copy(alpha = 0.35f), Offset(x, goalTop), Offset(x, goalBottom), 1.4f)
              }
              for (r in 1..7) {
                val y = goalTop + goalH * r / 8f
                drawLine(Color.White.copy(alpha = 0.35f), Offset(goalLeft, y), Offset(goalRight, y), 1.4f)
              }
              // White goalposts & crossbar
              val postStroke = (w * 0.015f).coerceIn(8f, 18f)
              drawLine(CrispWhite, Offset(goalLeft, goalBottom), Offset(goalLeft, goalTop), postStroke, StrokeCap.Round)
              drawLine(CrispWhite, Offset(goalRight, goalBottom), Offset(goalRight, goalTop), postStroke, StrokeCap.Round)
              drawLine(CrispWhite, Offset(goalLeft, goalTop), Offset(goalRight, goalTop), postStroke, StrokeCap.Round)

              // Keeper Character (scaled to stadium canvas!)
              val charScale = (w / 720f).coerceIn(0.8f, 2.0f)
              val idleKeeperX = w * 0.5f
              val targetKeeperX = when (keeperTargetLane) {
                KeeperLane.LEFT -> goalLeft + goalW * 0.18f
                KeeperLane.CENTER -> w * 0.5f
                KeeperLane.RIGHT -> goalRight - goalW * 0.18f
              }
              val kp = keeperDiveProgress.value
              val keeperX = idleKeeperX + (targetKeeperX - idleKeeperX) * kp
              val keeperY = goalBottom - goalH * 0.26f - (kp * 14f * charScale)
              val keeperLean = when (keeperTargetLane) {
                KeeperLane.LEFT -> -kp * 28f * charScale
                KeeperLane.CENTER -> 0f
                KeeperLane.RIGHT -> kp * 28f * charScale
              }
              drawKeeperCharacter(Offset(keeperX, keeperY), keeperLean, charScale)

              // Penalty spot
              val spot = Offset(w * 0.5f, h * 0.78f)
              drawCircle(CrispWhite, 6f * charScale, spot)

              // Aiming dashed line & target crosshair while dragging
              if (isDragging && !isKicking) {
                val aimPt = Offset(
                  goalLeft + goalW * aimTargetX.coerceIn(0f, 1f),
                  goalTop + goalH * aimTargetY.coerceIn(0f, 1f),
                )
                drawLine(
                  color = NaijaGold,
                  start = spot,
                  end = aimPt,
                  strokeWidth = 5f * charScale,
                  pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f * charScale, 12f * charScale)),
                )
                drawCircle(NaijaGold.copy(alpha = 0.28f), 26f * charScale, aimPt)
                drawCircle(NaijaGold, 18f * charScale, aimPt, style = Stroke(width = 3.5f * charScale))
                drawCircle(CrispWhite, 5f * charScale, aimPt)
              }

              // Animated Soccer Ball flying with perspective & arc
              val bp = ballProgress.value
              val ballEndX = goalLeft + goalW * aimTargetX
              val ballEndY = goalTop + goalH * aimTargetY
              val ballArcLift = kotlin.math.sin(bp * Math.PI).toFloat() * (h * 0.085f) * shotPower
              val bx = spot.x + (ballEndX - spot.x) * bp
              val by = spot.y + (ballEndY - spot.y) * bp - ballArcLift
              val ballR = (w * 0.036f) - (bp * w * 0.016f)
              drawCircle(Color.Black.copy(alpha = 0.28f), ballR, Offset(bx + 3f, by + 6f + ballArcLift * 0.35f))
              drawCircle(CrispWhite, ballR, Offset(bx, by))
              drawCircle(Color(0xFF111827), ballR * 0.42f, Offset(bx, by))

              // Player Striker Character behind ball (in selectable Naija jersey!)
              drawStrikerCharacter(
                footAnchor = Offset(w * 0.43f + strikerKickPhase * 14f * charScale, h * 0.90f - strikerKickPhase * 10f * charScale),
                jersey = selectedJersey,
                kickPhase = strikerKickPhase,
                scale = charScale,
              )
            }

            if (!isDragging && !isKicking && !isRoundDone) {
              Surface(
                modifier = Modifier
                  .align(Alignment.BottomCenter)
                  .padding(bottom = 10.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color.Black.copy(alpha = 0.65f),
              ) {
                Text(
                  text = "↑ Swipe UP anywhere to aim & shoot",
                  color = NaijaGold,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Black,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
              }
            }
          }

          // Quick corner shot tap buttons as accessible fallback
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              "Left" to (0.16f to 0.30f),
              "Center" to (0.50f to 0.28f),
              "Right" to (0.84f to 0.30f),
            ).forEach { (label, target) ->
              Button(
                onClick = { executeShot(target.first, target.second, 0.78f) },
                enabled = !isKicking && !isRoundDone,
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("penalty_quick_${label.lowercase()}"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = NaijaGold,
                  contentColor = RoyalPurpleDeep,
                ),
              ) {
                Text("Shoot $label", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
              }
            }
          }
        }
      }
    }
  }

  if (isRoundDone) {
    AlertDialog(
      onDismissRequest = {},
      containerColor = RoyalPurple,
      title = {
        Text(
          text = if (qualifiedNext) "QUALIFIED! $goalsScored / 5" else "FULL TIME! $goalsScored / 5",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Black,
          color = NaijaGold,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Tournament: ${currentLevel.displayName}\nGoals Scored: $goalsScored / 5\nVirtual Coins Earned: +${roundCoins + dailyBonusEarned}",
            style = MaterialTheme.typography.bodyLarge,
            color = CrispWhite,
          )
          if (qualifiedNext) {
            val next = PenaltyTournamentLevel.byLevelNumber(currentLevel.levelNumber + 1)
            Text(
              text = "Unlocked ${next.displayName}! Faster keeper ahead!",
              color = SuccessGreen,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
            )
          }
          if (dailyBonusEarned > 0) {
            Text("Daily Challenge Bonus: +$dailyBonusEarned coins!", color = NaijaGoldSoft, fontSize = 12.sp)
          }
          OutlinedButton(
            onClick = {
              ShareScoreHelper.shareScore(
                context = context,
                gameName = "Penalty Football",
                scoreSummary = "Scored $goalsScored/5 in ${currentLevel.displayName}!",
                totalCoins = hubStats.coins + roundCoins + dailyBonusEarned,
              )
            },
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, NaijaGold),
          ) {
            Icon(Icons.Filled.Share, contentDescription = null, tint = NaijaGold, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Share My Score", color = NaijaGold, fontWeight = FontWeight.Bold)
          }
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            WhotAdManager.showInterstitialAfterGameOver(
              activity = context.findActivity(),
              onComplete = { resetRound(currentLevel) },
            )
          },
        ) {
          Text("Retry Level", color = CrispWhite)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            WhotAdManager.showInterstitialAfterGameOver(
              activity = context.findActivity(),
              onComplete = {
                if (qualifiedNext) {
                  resetRound(PenaltyTournamentLevel.byLevelNumber(currentLevel.levelNumber + 1))
                } else {
                  onBackClick()
                }
              },
            )
          },
          colors = ButtonDefaults.buttonColors(containerColor = NaijaGold, contentColor = RoyalPurpleDeep),
        ) {
          Text(if (qualifiedNext) "Next Level" else "Back Home", fontWeight = FontWeight.Bold)
        }
      },
    )
  }
}

private fun DrawScope.drawKeeperCharacter(center: Offset, leanPx: Float, scale: Float) {
  // Torso (blue keeper jersey)
  drawRoundRect(
    color = Color(0xFF2563EB),
    topLeft = Offset(center.x - 18f * scale + leanPx * 0.3f, center.y - 20f * scale),
    size = Size(36f * scale, 42f * scale),
    cornerRadius = CornerRadius(10f * scale, 10f * scale),
  )
  // Shorts
  drawRect(Color(0xFF1E293B), Offset(center.x - 15f * scale, center.y + 18f * scale), Size(30f * scale, 18f * scale))
  // Head
  drawCircle(Color(0xFF6B3E26), 13f * scale, Offset(center.x + leanPx * 0.4f, center.y - 31f * scale))
  // Stretched arms + bright gold gloves
  drawLine(Color(0xFF2563EB), Offset(center.x - 14f * scale, center.y - 10f * scale), Offset(center.x - 42f * scale + leanPx, center.y - 20f * scale), 9f * scale, StrokeCap.Round)
  drawLine(Color(0xFF2563EB), Offset(center.x + 14f * scale, center.y - 10f * scale), Offset(center.x + 42f * scale + leanPx, center.y - 20f * scale), 9f * scale, StrokeCap.Round)
  drawCircle(NaijaGold, 9f * scale, Offset(center.x - 44f * scale + leanPx, center.y - 20f * scale))
  drawCircle(NaijaGold, 9f * scale, Offset(center.x + 44f * scale + leanPx, center.y - 20f * scale))
}

private fun DrawScope.drawStrikerCharacter(
  footAnchor: Offset,
  jersey: JerseyColor,
  kickPhase: Float,
  scale: Float,
) {
  val cx = footAnchor.x
  val cy = footAnchor.y
  // Legs (animated right leg kick swing)
  drawLine(Color(0xFF6B3E26), Offset(cx - 10f * scale, cy - 16f * scale), Offset(cx - 14f * scale, cy + 16f * scale), 11f * scale, StrokeCap.Round)
  drawLine(Color(0xFF6B3E26), Offset(cx + 10f * scale, cy - 16f * scale), Offset(cx + (14f + kickPhase * 18f) * scale, cy + (14f - kickPhase * 22f) * scale), 11f * scale, StrokeCap.Round)
  // Shorts
  drawRoundRect(jersey.secondary, Offset(cx - 22f * scale, cy - 30f * scale), Size(44f * scale, 22f * scale), CornerRadius(6f * scale, 6f * scale))
  // Jersey body (seen from behind aiming at goal!)
  drawRoundRect(jersey.primary, Offset(cx - 24f * scale, cy - 72f * scale), Size(48f * scale, 46f * scale), CornerRadius(12f * scale, 12f * scale))
  drawRoundRect(jersey.secondary.copy(alpha = 0.35f), Offset(cx - 24f * scale, cy - 72f * scale), Size(48f * scale, 46f * scale), CornerRadius(12f * scale, 12f * scale), style = Stroke(width = 2.5f * scale))
  // Collar stripe
  drawLine(jersey.secondary, Offset(cx - 18f * scale, cy - 66f * scale), Offset(cx + 18f * scale, cy - 66f * scale), 4f * scale)
  // Head (dark hair back view)
  drawCircle(Color(0xFF1E1B18), 16f * scale, Offset(cx, cy - 88f * scale))
  // Arms out while kicking
  drawLine(jersey.primary, Offset(cx - 22f * scale, cy - 62f * scale), Offset(cx - 42f * scale, cy - 42f * scale), 10f * scale, StrokeCap.Round)
  drawLine(jersey.primary, Offset(cx + 22f * scale, cy - 62f * scale), Offset(cx + 42f * scale, cy - (44f + kickPhase * 14f) * scale), 10f * scale, StrokeCap.Round)
}
