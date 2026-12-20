package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.WhotAdManager
import com.example.ads.findActivity
import com.example.audio.WhotSoundManager
import com.example.data.PlayerStatsRepository
import com.example.model.HubStats
import com.example.model.PenaltyZone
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

  val kickResults = remember { mutableStateListOf<Boolean>() }
  var isKicking by remember { mutableStateOf(false) }
  var keeperZone by remember { mutableStateOf(PenaltyZone.TOP_CENTER) }
  var shotZone by remember { mutableStateOf<PenaltyZone?>(null) }
  var bannerText by remember { mutableStateOf("Pick where to shoot! 5 penalties per round.") }
  var isRoundDone by remember { mutableStateOf(false) }
  var dailyBonusEarned by remember { mutableIntStateOf(0) }

  val ballProgress = remember { Animatable(0f) }
  val keeperDiveProgress = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    soundManager.speak("Penalty shootout! Five kicks. Choose your corner!")
  }

  fun resetRound() {
    kickResults.clear()
    isKicking = false
    shotZone = null
    keeperZone = PenaltyZone.TOP_CENTER
    bannerText = "Pick where to shoot! 5 penalties per round."
    isRoundDone = false
    dailyBonusEarned = 0
    scope.launch {
      ballProgress.snapTo(0f)
      keeperDiveProgress.snapTo(0f)
    }
  }

  fun shoot(target: PenaltyZone) {
    if (isKicking || isRoundDone || kickResults.size >= TOTAL_PENALTIES) return
    isKicking = true
    shotZone = target
    // Fair random keeper dive (~68% chance to score if aiming corners well)
    val allZones = PenaltyZone.entries
    val guessedKeeper = allZones.random()
    keeperZone = guessedKeeper
    val isGoal = target != guessedKeeper

    soundManager.playGoalWhistle()
    scope.launch {
      ballProgress.snapTo(0f)
      keeperDiveProgress.snapTo(0f)
      launch { ballProgress.animateTo(1f, tween(340)) }
      launch { keeperDiveProgress.animateTo(1f, tween(320)) }
      delay(390L)

      kickResults.add(isGoal)
      if (isGoal) {
        bannerText = "GOAAAL! Proper baller! (${target.label})"
        soundManager.playCoinChime()
        soundManager.speak("Goal! Proper baller!")
      } else {
        bannerText = "SAVED! Keeper catch am! Try another corner."
        soundManager.playCrashThud()
        soundManager.speak("Saved! Keeper catch am!")
      }

      delay(580L)
      if (kickResults.size >= TOTAL_PENALTIES) {
        val goals = kickResults.count { it }
        val res = repository.recordPenaltyRoundFinish(goals)
        dailyBonusEarned = res.bonusCoinsAwarded
        isRoundDone = true
        soundManager.speak("Full time! You scored $goals out of 5 penalties!")
      } else {
        shotZone = null
        ballProgress.snapTo(0f)
        keeperDiveProgress.snapTo(0f)
        keeperZone = PenaltyZone.TOP_CENTER
      }
      isKicking = false
    }
  }

  val goalsScored = kickResults.count { it }
  val coinsWon = goalsScored * 12 + if (goalsScored == 5) 25 else 0

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      VendollsTopBar(
        title = "Penalty Football",
        onBackClick = onBackClick,
        actions = {
          SoundToggleIconButton(soundEnabled = soundEnabled, onToggle = onToggleSound)
        },
      )
    },
  ) { innerPadding ->
    NaijaFeltBackdrop {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // 5-Kick Scoreboard
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = RoyalPurple,
            border = BorderStroke(1.2.dp, NaijaGold.copy(alpha = 0.5f)),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "GOALS: $goalsScored / $TOTAL_PENALTIES",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Black,
                color = NaijaGold,
                fontSize = 15.sp,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(TOTAL_PENALTIES) { idx ->
                  val color = when {
                    idx >= kickResults.size -> CrispWhite.copy(alpha = 0.25f)
                    kickResults[idx] -> SuccessGreen
                    else -> AlertRed
                  }
                  Box(
                    modifier = Modifier
                      .size(20.dp)
                      .clip(CircleShape)
                      .background(color)
                      .border(1.5.dp, CrispWhite.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (idx < kickResults.size) {
                      Text(
                        text = if (kickResults[idx]) "G" else "X",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = RoyalPurpleDeep,
                      )
                    }
                  }
                }
              }
            }
          }

          // Banner
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = EmeraldFeltDark,
            border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.35f)),
          ) {
            Text(
              text = bannerText,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Bold,
              color = CrispWhite,
              textAlign = TextAlign.Center,
              modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("penalty_status_banner"),
            )
          }

          // Interactive Stadium Goal Canvas
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f)
              .clip(RoundedCornerShape(20.dp))
              .border(2.dp, NaijaGold.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
              .testTag("penalty_pitch"),
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val w = size.width
              val h = size.height

              // Sky / stadium glow top
              drawRect(
                brush = Brush.verticalGradient(
                  colors = listOf(Color(0xFF0A1F38), Color(0xFF14532D), Color(0xFF15803D)),
                ),
                size = size,
              )
              // Alternating pitch stripes
              val stripeTop = h * 0.56f
              for (i in 0..5) {
                if (i % 2 == 0) {
                  drawRect(
                    color = Color.White.copy(alpha = 0.05f),
                    topLeft = Offset(0f, stripeTop + i * (h * 0.08f)),
                    size = Size(w, h * 0.08f),
                  )
                }
              }

              // Goal net dimensions
              val goalLeft = w * 0.08f
              val goalRight = w * 0.92f
              val goalTop = h * 0.14f
              val goalBottom = h * 0.56f
              val goalW = goalRight - goalLeft
              val goalH = goalBottom - goalTop

              drawRect(
                color = Color.White.copy(alpha = 0.09f),
                topLeft = Offset(goalLeft, goalTop),
                size = Size(goalW, goalH),
              )
              // Net mesh
              val cols = 12
              for (c in 1 until cols) {
                val x = goalLeft + goalW * c / cols
                drawLine(Color.White.copy(alpha = 0.28f), Offset(x, goalTop), Offset(x, goalBottom), 1.5f)
              }
              val rows = 6
              for (r in 1 until rows) {
                val y = goalTop + goalH * r / rows
                drawLine(Color.White.copy(alpha = 0.28f), Offset(goalLeft, y), Offset(goalRight, y), 1.5f)
              }

              // Goalposts
              drawRect(
                color = CrispWhite,
                topLeft = Offset(goalLeft, goalTop),
                size = Size(goalW, goalH),
                style = Stroke(width = 10f),
              )

              fun zonePoint(z: PenaltyZone): Offset {
                val x = goalLeft + goalW * (z.col + 0.5f) / 3f
                val y = goalTop + goalH * (z.row + 0.5f) / 2f
                return Offset(x, y)
              }

              // Animated Keeper
              val idlePos = Offset(w / 2f, goalBottom - goalH * 0.26f)
              val targetKeeper = zonePoint(keeperZone)
              val kp = keeperDiveProgress.value
              val keeperCenter = Offset(
                idlePos.x + (targetKeeper.x - idlePos.x) * kp,
                idlePos.y + (targetKeeper.y - idlePos.y) * kp,
              )
              // Keeper jersey + gloves
              drawCircle(color = Color(0xFF2563EB), radius = 26f, center = keeperCenter)
              drawCircle(color = Color(0xFFFDE68A), radius = 14f, center = Offset(keeperCenter.x, keeperCenter.y - 24f))
              drawCircle(color = NaijaGold, radius = 10f, center = Offset(keeperCenter.x - 32f, keeperCenter.y - 4f))
              drawCircle(color = NaijaGold, radius = 10f, center = Offset(keeperCenter.x + 32f, keeperCenter.y - 4f))

              // Penalty spot
              val spot = Offset(w / 2f, h * 0.85f)
              drawCircle(color = CrispWhite, radius = 6f, center = spot)

              // Animated Soccer Ball
              val targetBall = shotZone?.let { zonePoint(it) } ?: spot
              val bp = ballProgress.value
              val ballPos = Offset(
                spot.x + (targetBall.x - spot.x) * bp,
                spot.y + (targetBall.y - spot.y) * bp,
              )
              val ballRadius = 24f - (bp * 10f)
              drawCircle(color = Color.Black.copy(alpha = 0.28f), radius = ballRadius + 2f, center = Offset(ballPos.x + 4f, ballPos.y + 6f))
              drawCircle(color = CrispWhite, radius = ballRadius, center = ballPos)
              drawCircle(color = Color.Black, radius = ballRadius * 0.42f, center = ballPos)
            }
          }

          // 6 Target Zone Shoot Buttons
          Text(
            text = "TAP YOUR SHOT CORNER",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = NaijaGold,
          )
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(PenaltyZone.TOP_LEFT, PenaltyZone.TOP_CENTER, PenaltyZone.TOP_RIGHT).forEach { zone ->
                ShootZoneButton(
                  zone = zone,
                  enabled = !isKicking && !isRoundDone,
                  modifier = Modifier.weight(1f),
                  onClick = { shoot(zone) },
                )
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(PenaltyZone.BOTTOM_LEFT, PenaltyZone.BOTTOM_CENTER, PenaltyZone.BOTTOM_RIGHT).forEach { zone ->
                ShootZoneButton(
                  zone = zone,
                  enabled = !isKicking && !isRoundDone,
                  modifier = Modifier.weight(1f),
                  onClick = { shoot(zone) },
                )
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
          text = "FULL TIME! $goalsScored / $TOTAL_PENALTIES",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Black,
          color = NaijaGold,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Goals Scored: $goalsScored / 5 (Best: ${maxOf(goalsScored, hubStats.penaltyBestGoals)}/5)\nVirtual Coins Earned: +${coinsWon + dailyBonusEarned}",
            style = MaterialTheme.typography.bodyLarge,
            color = CrispWhite,
          )
          if (dailyBonusEarned > 0) {
            Text(
              text = "Daily Challenge Bonus: +$dailyBonusEarned coins!",
              style = MaterialTheme.typography.bodySmall,
              color = NaijaGoldSoft,
            )
          }
          OutlinedButton(
            onClick = {
              ShareScoreHelper.shareScore(
                context = context,
                gameName = "Penalty Football",
                scoreSummary = "Scored $goalsScored / 5 penalties against the keeper!",
                totalCoins = hubStats.coins + coinsWon + dailyBonusEarned,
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
              onComplete = { resetRound() },
            )
          },
          modifier = Modifier.testTag("penalty_play_again_button"),
        ) {
          Text("Play Again", color = CrispWhite)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            WhotAdManager.showInterstitialAfterGameOver(
              activity = context.findActivity(),
              onComplete = { onBackClick() },
            )
          },
          colors = ButtonDefaults.buttonColors(containerColor = NaijaGold, contentColor = RoyalPurpleDeep),
        ) {
          Text("Back Home", fontWeight = FontWeight.Bold)
        }
      },
    )
  }
}

@Composable
private fun ShootZoneButton(
  zone: PenaltyZone,
  enabled: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    modifier = modifier
      .height(50.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable(enabled = enabled, onClick = onClick)
      .testTag("shoot_${zone.name.lowercase()}"),
    shape = RoundedCornerShape(12.dp),
    color = if (enabled) NaijaGold else NaijaGold.copy(alpha = 0.35f),
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.SportsSoccer,
        contentDescription = zone.label,
        tint = RoyalPurpleDeep,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = zone.label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.ExtraBold,
        color = RoyalPurpleDeep,
        maxLines = 1,
      )
    }
  }
}
