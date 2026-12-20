package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.WhotAdManager
import com.example.ads.findActivity
import com.example.audio.WhotSoundManager
import com.example.data.PlayerStatsRepository
import com.example.model.HubStats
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
import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random

private enum class RoadEntityType {
  CAR,
  OKADA,
  PASSENGER,
  COIN,
}

private data class RoadEntity(
  val id: Int,
  val lane: Int, // 0, 1, 2
  val yFraction: Float, // -0.1f .. 1.15f
  val type: RoadEntityType,
  val bodyColor: Color,
)

@Composable
fun NaijaBusRunScreen(
  hubStats: HubStats,
  repository: PlayerStatsRepository,
  soundManager: WhotSoundManager,
  soundEnabled: Boolean,
  onToggleSound: () -> Unit,
  onBackClick: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var playerLane by remember { mutableIntStateOf(1) }
  var isGameOver by remember { mutableStateOf(false) }
  var score by remember { mutableIntStateOf(0) }
  var passengersPicked by remember { mutableIntStateOf(0) }
  var coinsPicked by remember { mutableIntStateOf(0) }
  var speedMultiplier by remember { mutableFloatStateOf(1.0f) }
  var stripeOffset by remember { mutableFloatStateOf(0f) }
  var dailyBonusEarned by remember { mutableIntStateOf(0) }
  var runId by remember { mutableIntStateOf(0) }
  var entityIdCounter by remember { mutableIntStateOf(0) }
  var dragAccumulator by remember { mutableFloatStateOf(0f) }

  val entities = remember { mutableStateListOf<RoadEntity>() }
  val playerY = 0.80f

  LaunchedEffect(runId) {
    playerLane = 1
    isGameOver = false
    score = 0
    passengersPicked = 0
    coinsPicked = 0
    speedMultiplier = 1.0f
    dailyBonusEarned = 0
    entities.clear()
    soundManager.speak("Danfo ready! Dodge okada and cars, carry passengers!")

    var tick = 0
    while (!isGameOver) {
      delay(32L)
      tick++
      speedMultiplier = (1.0f + (score / 180f)).coerceAtMost(2.5f)
      val step = 0.017f * speedMultiplier
      stripeOffset = (stripeOffset + step * 1.4f) % 0.14f

      if (tick % 8 == 0) {
        score += 1
      }

      val spawnEvery = (28 - (speedMultiplier * 5).toInt()).coerceAtLeast(13)
      if (tick % spawnEvery == 0) {
        val lane = Random.nextInt(3)
        // Avoid impossible wall across all 3 lanes at the same height
        val occupiedNearTop = entities.filter { it.yFraction < 0.22f && (it.type == RoadEntityType.CAR || it.type == RoadEntityType.OKADA) }
          .map { it.lane }.toSet()
        val roll = Random.nextFloat()
        val type = when {
          occupiedNearTop.size >= 2 -> if (Random.nextBoolean()) RoadEntityType.COIN else RoadEntityType.PASSENGER
          roll < 0.34f -> RoadEntityType.CAR
          roll < 0.62f -> RoadEntityType.OKADA
          roll < 0.80f -> RoadEntityType.PASSENGER
          else -> RoadEntityType.COIN
        }
        val color = when (type) {
          RoadEntityType.CAR -> listOf(Color(0xFFEF4444), Color(0xFF3B82F6), Color(0xFF94A3B8)).random()
          RoadEntityType.OKADA -> listOf(Color(0xFFF97316), Color(0xFFDC2626)).random()
          RoadEntityType.PASSENGER -> Color(0xFF22C55E)
          RoadEntityType.COIN -> NaijaGold
        }
        entities.add(RoadEntity(id = entityIdCounter++, lane = lane, yFraction = -0.10f, type = type, bodyColor = color))
      }

      val toRemove = mutableListOf<RoadEntity>()
      for (i in entities.indices) {
        val e = entities[i]
        val nextY = e.yFraction + step
        val moved = e.copy(yFraction = nextY)
        entities[i] = moved

        val sameLane = moved.lane == playerLane
        val hitWindow = abs(moved.yFraction - playerY) < 0.085f
        if (sameLane && hitWindow) {
          when (moved.type) {
            RoadEntityType.CAR, RoadEntityType.OKADA -> {
              isGameOver = true
              soundManager.playCrashThud()
              soundManager.speak("Wetin happen? Danfo don jam! Game over!")
              val totalCoinsReward = coinsPicked + (passengersPicked * 4) + (score / 15)
              scope.launch {
                val res = repository.recordBusRunFinish(
                  score = score,
                  coinsCollected = totalCoinsReward,
                )
                dailyBonusEarned = res.bonusCoinsAwarded
              }
              break
            }
            RoadEntityType.PASSENGER -> {
              passengersPicked++
              score += 12
              soundManager.playCoinChime()
              toRemove.add(moved)
            }
            RoadEntityType.COIN -> {
              coinsPicked += 5
              score += 6
              soundManager.playCoinChime()
              toRemove.add(moved)
            }
          }
        } else if (nextY > 1.15f) {
          toRemove.add(moved)
        }
      }
      if (toRemove.isNotEmpty()) {
        entities.removeAll(toRemove.toSet())
      }
    }
  }

  val totalRunCoins = coinsPicked + (passengersPicked * 4) + (score / 15)

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      VendollsTopBar(
        title = "Naija Bus Run",
        onBackClick = onBackClick,
        actions = {
          SoundToggleIconButton(soundEnabled = soundEnabled, onToggle = onToggleSound)
        },
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      // Top HUD Bar
      Surface(
        color = RoyalPurpleDeep,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          HudChip("SCORE", "$score", NaijaGold)
          HudChip("PAX", "$passengersPicked", SuccessGreen)
          HudChip("COINS", "+$totalRunCoins", NaijaGoldSoft)
          HudChip("SPEED", "${String.format(Locale.US, "%.1f", speedMultiplier)}x", CrispWhite)
        }
      }

      // Highway Canvas
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .pointerInput(Unit) {
            detectHorizontalDragGestures(
              onDragStart = { dragAccumulator = 0f },
              onHorizontalDrag = { _, dragAmount ->
                dragAccumulator += dragAmount
                if (dragAccumulator > 55f && !isGameOver) {
                  playerLane = (playerLane + 1).coerceAtMost(2)
                  dragAccumulator = 0f
                } else if (dragAccumulator < -55f && !isGameOver) {
                  playerLane = (playerLane - 1).coerceAtLeast(0)
                  dragAccumulator = 0f
                }
              },
            )
          }
          .testTag("bus_run_canvas"),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          val shoulder = w * 0.11f
          val roadWidth = w - shoulder * 2
          val laneWidth = roadWidth / 3f

          // Green roadside grass
          drawRect(color = Color(0xFF0E4D2F), size = size)
          // Road shoulders
          drawRect(color = Color(0xFFD97706), topLeft = Offset(shoulder - 6f, 0f), size = Size(6f, h))
          drawRect(color = Color(0xFFD97706), topLeft = Offset(shoulder + roadWidth, 0f), size = Size(6f, h))
          // Asphalt road
          drawRect(color = Color(0xFF1F2937), topLeft = Offset(shoulder, 0f), size = Size(roadWidth, h))

          // Animated lane divider dashes
          val dashLen = h * 0.06f
          val dashGap = h * 0.08f
          val cycle = dashLen + dashGap
          var y = (stripeOffset * h) % cycle - cycle
          while (y < h) {
            drawRect(
              color = CrispWhite.copy(alpha = 0.72f),
              topLeft = Offset(shoulder + laneWidth - 4f, y),
              size = Size(8f, dashLen),
            )
            drawRect(
              color = CrispWhite.copy(alpha = 0.72f),
              topLeft = Offset(shoulder + laneWidth * 2 - 4f, y),
              size = Size(8f, dashLen),
            )
            y += cycle
          }

          fun laneCenterX(lane: Int): Float = shoulder + laneWidth * lane + laneWidth / 2f

          // Draw obstacles & pickups
          entities.forEach { entity ->
            val cx = laneCenterX(entity.lane)
            val cy = entity.yFraction * h
            when (entity.type) {
              RoadEntityType.CAR -> {
                val cw = laneWidth * 0.56f
                val ch = h * 0.095f
                drawRoundRect(
                  color = entity.bodyColor,
                  topLeft = Offset(cx - cw / 2f, cy - ch / 2f),
                  size = Size(cw, ch),
                  cornerRadius = CornerRadius(14f, 14f),
                )
                // Windshield
                drawRoundRect(
                  color = Color(0xFF93C5FD),
                  topLeft = Offset(cx - cw * 0.36f, cy - ch * 0.25f),
                  size = Size(cw * 0.72f, ch * 0.3f),
                  cornerRadius = CornerRadius(6f, 6f),
                )
              }
              RoadEntityType.OKADA -> {
                val ow = laneWidth * 0.28f
                val oh = h * 0.075f
                // Motorcycle frame
                drawRoundRect(
                  color = entity.bodyColor,
                  topLeft = Offset(cx - ow / 2f, cy - oh / 2f),
                  size = Size(ow, oh),
                  cornerRadius = CornerRadius(10f, 10f),
                )
                // Handlebar
                drawLine(
                  color = CrispWhite,
                  start = Offset(cx - ow * 0.9f, cy - oh * 0.1f),
                  end = Offset(cx + ow * 0.9f, cy - oh * 0.1f),
                  strokeWidth = 6f,
                )
                // Rider helmet
                drawCircle(color = Color(0xFFFDE047), radius = ow * 0.42f, center = Offset(cx, cy + oh * 0.05f))
              }
              RoadEntityType.PASSENGER -> {
                // Waiting passenger icon (bright green circle + head)
                val r = laneWidth * 0.22f
                drawCircle(color = SuccessGreen, radius = r, center = Offset(cx, cy))
                drawCircle(color = CrispWhite, radius = r * 0.42f, center = Offset(cx, cy - r * 0.22f))
                drawRoundRect(
                  color = CrispWhite,
                  topLeft = Offset(cx - r * 0.42f, cy + r * 0.2f),
                  size = Size(r * 0.84f, r * 0.45f),
                  cornerRadius = CornerRadius(8f, 8f),
                )
              }
              RoadEntityType.COIN -> {
                val r = laneWidth * 0.20f
                drawCircle(color = NaijaGold, radius = r, center = Offset(cx, cy))
                drawCircle(color = Color(0xFFFFF59D), radius = r * 0.62f, center = Offset(cx, cy))
              }
            }
          }

          // Draw Player's Yellow Lagos Danfo Bus
          val bx = laneCenterX(playerLane)
          val by = playerY * h
          val bw = laneWidth * 0.64f
          val bh = h * 0.135f
          // Shadow
          drawRoundRect(
            color = Color.Black.copy(alpha = 0.35f),
            topLeft = Offset(bx - bw / 2f + 6f, by - bh / 2f + 8f),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(18f, 18f),
          )
          // Yellow body
          drawRoundRect(
            color = Color(0xFFFACC15),
            topLeft = Offset(bx - bw / 2f, by - bh / 2f),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(16f, 16f),
          )
          // Black iconic Danfo stripes
          drawRect(
            color = Color.Black,
            topLeft = Offset(bx - bw / 2f, by - bh * 0.08f),
            size = Size(bw, 7f),
          )
          drawRect(
            color = Color.Black,
            topLeft = Offset(bx - bw / 2f, by + bh * 0.08f),
            size = Size(bw, 7f),
          )
          // Front windshield
          drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(bx - bw * 0.38f, by - bh * 0.42f),
            size = Size(bw * 0.76f, bh * 0.22f),
            cornerRadius = CornerRadius(8f, 8f),
          )
          // Headlights glow
          val beam = Path().apply {
            moveTo(bx - bw * 0.3f, by - bh / 2f)
            lineTo(bx - bw * 0.55f, by - bh * 0.9f)
            lineTo(bx + bw * 0.55f, by - bh * 0.9f)
            lineTo(bx + bw * 0.3f, by - bh / 2f)
            close()
          }
          drawPath(beam, color = Color(0x33FEF08A))
        }
      }

      // Large Responsive Left / Right Steering Controls
      Surface(
        color = RoyalPurpleDeep,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Button(
            onClick = { if (!isGameOver) playerLane = (playerLane - 1).coerceAtLeast(0) },
            modifier = Modifier
              .weight(1f)
              .height(60.dp)
              .testTag("bus_left_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = NaijaGold,
              contentColor = RoyalPurpleDeep,
            ),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
              contentDescription = "Move Left",
              modifier = Modifier.size(30.dp),
            )
            Text("LEFT", fontWeight = FontWeight.Black, fontSize = 18.sp)
          }
          Button(
            onClick = { if (!isGameOver) playerLane = (playerLane + 1).coerceAtMost(2) },
            modifier = Modifier
              .weight(1f)
              .height(60.dp)
              .testTag("bus_right_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = NaijaGold,
              contentColor = RoyalPurpleDeep,
            ),
          ) {
            Text("RIGHT", fontWeight = FontWeight.Black, fontSize = 18.sp)
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = "Move Right",
              modifier = Modifier.size(30.dp),
            )
          }
        }
      }
    }
  }

  if (isGameOver) {
    val isNewBest = score >= hubStats.busBestScore && score > 0
    AlertDialog(
      onDismissRequest = {},
      containerColor = RoyalPurple,
      title = {
        Text(
          text = if (isNewBest) "CRASH! NEW BEST!" else "DANFO CRASH!",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Black,
          color = if (isNewBest) NaijaGold else AlertRed,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = EmeraldFeltDark,
            border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("Score: $score (Best: ${maxOf(score, hubStats.busBestScore)})", color = CrispWhite, fontWeight = FontWeight.Bold)
              Text("Passengers Carried: $passengersPicked", color = SuccessGreen, fontWeight = FontWeight.SemiBold)
              Text("Virtual Coins Earned: +${totalRunCoins + dailyBonusEarned}", color = NaijaGold, fontWeight = FontWeight.Bold)
              if (dailyBonusEarned > 0) {
                Text("Daily Challenge Bonus: +$dailyBonusEarned coins!", color = NaijaGoldSoft, style = MaterialTheme.typography.bodySmall)
              }
            }
          }
          OutlinedButton(
            onClick = {
              ShareScoreHelper.shareScore(
                context = context,
                gameName = "Naija Bus Run",
                scoreSummary = "Scored $score driving Danfo with $passengersPicked passengers picked!",
                totalCoins = hubStats.coins + totalRunCoins + dailyBonusEarned,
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
              onComplete = { runId++ },
            )
          },
          modifier = Modifier.testTag("bus_play_again_button"),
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
private fun HudChip(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = CrispWhite.copy(alpha = 0.7f), fontSize = 10.sp)
    Text(text = value, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.ExtraBold, color = color, fontSize = 15.sp)
  }
}
