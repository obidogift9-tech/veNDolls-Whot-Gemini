package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.example.model.LudoRules
import com.example.ui.components.NaijaFeltBackdrop
import com.example.ui.components.SoundToggleIconButton
import com.example.ui.components.VendollsTopBar
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedWhite
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SuccessGreen
import com.example.util.ShareScoreHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

// Outer 28-cell ring on an 8x8 grid for crisp, readable mobile Ludo board
private val LUDO_OUTER_COORDS: List<Pair<Int, Int>> = listOf(
  // Player starts at (0,0) and travels clockwise around perimeter 28 cells:
  0 to 0, 1 to 0, 2 to 0, 3 to 0, 4 to 0, 5 to 0, 6 to 0, // 0..6
  7 to 0, 7 to 1, 7 to 2, 7 to 3, 7 to 4, 7 to 5, 7 to 6, // 7..13
  7 to 7, 6 to 7, 5 to 7, 4 to 7, 3 to 7, 2 to 7, 1 to 7, // 14..20 (Computer starts at 14!)
  0 to 7, 0 to 6, 0 to 5, 0 to 4, 0 to 3, 0 to 2, 0 to 1, // 21..27
)

private val PLAYER_HOME_STRETCH = listOf(1 to 1, 2 to 2, 3 to 3) // 28, 29, 30 -> 31 = center (4,4)
private val COMPUTER_HOME_STRETCH = listOf(6 to 6, 5 to 5, 4 to 5)

@Composable
fun NaijaLudoScreen(
  hubStats: HubStats,
  repository: PlayerStatsRepository,
  soundManager: WhotSoundManager,
  soundEnabled: Boolean,
  onToggleSound: () -> Unit,
  onBackClick: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  // 2 fast, exciting tokens per player
  val playerTokens = remember { mutableStateListOf(-1, -1) }
  val computerTokens = remember { mutableStateListOf(-1, -1) }

  var isPlayerTurn by remember { mutableStateOf(true) }
  var diceValue by remember { mutableIntStateOf(6) }
  var awaitingMove by remember { mutableStateOf(false) }
  var isRolling by remember { mutableStateOf(false) }
  var winnerIsPlayer by remember { mutableStateOf<Boolean?>(null) }
  var statusLine by remember { mutableStateOf("Roll the dice! Roll 6 to enter the board.") }
  var dailyBonusEarned by remember { mutableIntStateOf(0) }

  LaunchedEffect(Unit) {
    soundManager.speak("Naija Ludo! Roll six to bring your token out!")
  }

  fun resetMatch() {
    playerTokens[0] = -1
    playerTokens[1] = -1
    computerTokens[0] = -1
    computerTokens[1] = -1
    isPlayerTurn = true
    diceValue = 6
    awaitingMove = false
    isRolling = false
    winnerIsPlayer = null
    dailyBonusEarned = 0
    statusLine = "New match! Roll the dice!"
  }

  fun finishMatch(playerWon: Boolean) {
    winnerIsPlayer = playerWon
    awaitingMove = false
    isRolling = false
    soundManager.speak(if (playerWon) "Winner! You bring all tokens home!" else "Computer wins this Ludo match!")
    scope.launch {
      val res = repository.recordLudoFinish(playerWon)
      dailyBonusEarned = res.bonusCoinsAwarded
    }
  }

  fun runComputerTurn() {
    if (winnerIsPlayer != null) return
    scope.launch {
      delay(650L)
      soundManager.playDiceRoll()
      val rolled = Random.nextInt(1, 7)
      diceValue = rolled
      val movable = computerTokens.indices.filter { LudoRules.canMoveToken(computerTokens[it], rolled) }
      if (movable.isEmpty()) {
        statusLine = "Computer rolled $rolled — no move. Your turn!"
        isPlayerTurn = true
        return@launch
      }

      // Prefer capturing player, else advancing furthest token
      val chosenIdx = movable.maxByOrNull { idx ->
        val next = LudoRules.nextProgress(computerTokens[idx], rolled)
        val captures = playerTokens.any { p ->
          LudoRules.didCaptureOpponent(next, LudoRules.COMPUTER_START_OFFSET, p, LudoRules.PLAYER_START_OFFSET)
        }
        when {
          captures -> 1000
          next == LudoRules.FINISH_PROGRESS -> 900
          computerTokens[idx] == -1 -> 500
          else -> next
        }
      } ?: movable.first()

      val nextProg = LudoRules.nextProgress(computerTokens[chosenIdx], rolled)
      computerTokens[chosenIdx] = nextProg

      var captured = false
      for (pIdx in playerTokens.indices) {
        if (LudoRules.didCaptureOpponent(nextProg, LudoRules.COMPUTER_START_OFFSET, playerTokens[pIdx], LudoRules.PLAYER_START_OFFSET)) {
          playerTokens[pIdx] = -1
          captured = true
        }
      }

      if (computerTokens.all { it >= LudoRules.FINISH_PROGRESS }) {
        finishMatch(playerWon = false)
        return@launch
      }

      if (captured) {
        soundManager.playCrashThud()
        soundManager.speak("Oh no! Computer cut your token!")
        statusLine = "Computer rolled $rolled & captured your token!"
      } else if (nextProg == LudoRules.FINISH_PROGRESS) {
        statusLine = "Computer rolled $rolled & reached HOME!"
      } else {
        statusLine = "Computer rolled $rolled and moved token ${chosenIdx + 1}."
      }

      if (rolled == 6) {
        statusLine += " Computer rolls again..."
        runComputerTurn()
      } else {
        isPlayerTurn = true
      }
    }
  }

  fun movePlayerToken(tokenIdx: Int) {
    if (!isPlayerTurn || !awaitingMove || winnerIsPlayer != null) return
    val current = playerTokens[tokenIdx]
    if (!LudoRules.canMoveToken(current, diceValue)) return

    val nextProg = LudoRules.nextProgress(current, diceValue)
    playerTokens[tokenIdx] = nextProg
    awaitingMove = false
    soundManager.playCardDrop()

    var captured = false
    for (cIdx in computerTokens.indices) {
      if (LudoRules.didCaptureOpponent(nextProg, LudoRules.PLAYER_START_OFFSET, computerTokens[cIdx], LudoRules.COMPUTER_START_OFFSET)) {
        computerTokens[cIdx] = -1
        captured = true
      }
    }

    if (playerTokens.all { it >= LudoRules.FINISH_PROGRESS }) {
      finishMatch(playerWon = true)
      return
    }

    if (captured) {
      soundManager.playCoinChime()
      soundManager.speak("Cut am! Back to base!")
      statusLine = "Gbam! You captured Computer's token!"
    } else if (nextProg == LudoRules.FINISH_PROGRESS) {
      soundManager.playCoinChime()
      soundManager.speak("Home! Sharp move!")
      statusLine = "Token ${tokenIdx + 1} reached HOME!"
    } else {
      statusLine = "Moved Token ${tokenIdx + 1} with dice $diceValue."
    }

    if (diceValue == 6) {
      statusLine += " You rolled 6 — roll again!"
    } else {
      isPlayerTurn = false
      runComputerTurn()
    }
  }

  fun rollPlayerDice() {
    if (!isPlayerTurn || awaitingMove || isRolling || winnerIsPlayer != null) return
    isRolling = true
    soundManager.playDiceRoll()
    scope.launch {
      delay(260L)
      val rolled = Random.nextInt(1, 7)
      diceValue = rolled
      isRolling = false
      val movable = playerTokens.indices.filter { LudoRules.canMoveToken(playerTokens[it], rolled) }
      if (movable.isEmpty()) {
        statusLine = "You rolled $rolled — no token can move. Computer turn!"
        isPlayerTurn = false
        runComputerTurn()
      } else {
        awaitingMove = true
        statusLine = "You rolled $rolled! Tap a token button to move."
        if (rolled == 6) {
          soundManager.speak("Six! Sweet roll!")
        }
      }
    }
  }

  val movableTokens = if (isPlayerTurn && awaitingMove) {
    playerTokens.indices.filter { LudoRules.canMoveToken(playerTokens[it], diceValue) }
  } else {
    emptyList()
  }

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      VendollsTopBar(
        title = "Naija Ludo",
        onBackClick = onBackClick,
        actions = {
          SoundToggleIconButton(soundEnabled = soundEnabled, onToggle = onToggleSound)
          IconButton(onClick = { resetMatch() }) {
            Icon(Icons.Filled.Refresh, contentDescription = "Restart Ludo", tint = NaijaGold)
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
          .verticalScroll(rememberScrollState())
          .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // Turn & Score Strip
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "YOU (GREEN): ${playerTokens.count { it == LudoRules.FINISH_PROGRESS }}/2 HOME",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = SuccessGreen,
            )
            Text(
              text = "CPU (RED): ${computerTokens.count { it == LudoRules.FINISH_PROGRESS }}/2 HOME",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFFB7185),
            )
          }

          // Status Banner
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = EmeraldFeltDark,
            border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.4f)),
          ) {
            Text(
              text = statusLine,
              style = MaterialTheme.typography.bodyMedium,
              color = CrispWhite,
              textAlign = TextAlign.Center,
              modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 9.dp)
                .testTag("ludo_status_banner"),
            )
          }

          // Crisp 8x8 Perimeter Ludo Board
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = CardIvory,
            border = BorderStroke(3.dp, NaijaGold),
            shadowElevation = 8.dp,
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(1f)
              .testTag("ludo_board"),
          ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
              val cell = size.width / 8f

              // Draw inner decorative felt area
              drawRoundRect(
                color = Color(0xFFECFDF5),
                topLeft = Offset(cell, cell),
                size = Size(cell * 6, cell * 6),
                cornerRadius = CornerRadius(12f, 12f),
              )

              // Draw outer 28 track cells
              LUDO_OUTER_COORDS.forEachIndexed { idx, (gx, gy) ->
                val bg = when (idx) {
                  LudoRules.PLAYER_START_OFFSET -> SuccessGreen.copy(alpha = 0.45f)
                  LudoRules.COMPUTER_START_OFFSET -> Color(0xFFFB7185).copy(alpha = 0.45f)
                  in LudoRules.SAFE_GLOBAL_INDICES -> NaijaGold.copy(alpha = 0.35f)
                  else -> Color.White
                }
                drawRoundRect(
                  color = bg,
                  topLeft = Offset(gx * cell + 2f, gy * cell + 2f),
                  size = Size(cell - 4f, cell - 4f),
                  cornerRadius = CornerRadius(6f, 6f),
                )
                drawRoundRect(
                  color = Color(0xFF334155).copy(alpha = 0.3f),
                  topLeft = Offset(gx * cell + 2f, gy * cell + 2f),
                  size = Size(cell - 4f, cell - 4f),
                  cornerRadius = CornerRadius(6f, 6f),
                  style = Stroke(width = 1.5f),
                )
                if (idx in LudoRules.SAFE_GLOBAL_INDICES) {
                  drawCircle(
                    color = NaijaGold,
                    radius = cell * 0.14f,
                    center = Offset((gx + 0.5f) * cell, (gy + 0.5f) * cell),
                  )
                }
              }

              // Draw home stretch cells
              PLAYER_HOME_STRETCH.forEach { (gx, gy) ->
                drawRoundRect(
                  color = SuccessGreen.copy(alpha = 0.5f),
                  topLeft = Offset(gx * cell + 3f, gy * cell + 3f),
                  size = Size(cell - 6f, cell - 6f),
                  cornerRadius = CornerRadius(8f, 8f),
                )
              }
              COMPUTER_HOME_STRETCH.forEach { (gx, gy) ->
                drawRoundRect(
                  color = Color(0xFFFB7185).copy(alpha = 0.5f),
                  topLeft = Offset(gx * cell + 3f, gy * cell + 3f),
                  size = Size(cell - 6f, cell - 6f),
                  cornerRadius = CornerRadius(8f, 8f),
                )
              }

              // Center HOME target
              drawCircle(
                color = NaijaGold,
                radius = cell * 0.72f,
                center = Offset(size.width / 2f, size.height / 2f),
              )
              drawCircle(
                color = RoyalPurple,
                radius = cell * 0.48f,
                center = Offset(size.width / 2f, size.height / 2f),
              )

              fun drawTokenAt(center: Offset, color: Color, highlight: Boolean, labelOffset: Float = 0f) {
                val c = Offset(center.x + labelOffset, center.y)
                if (highlight) {
                  drawCircle(color = NaijaGold, radius = cell * 0.37f, center = c)
                }
                drawCircle(color = Color.Black.copy(alpha = 0.28f), radius = cell * 0.28f, center = Offset(c.x + 2f, c.y + 3f))
                drawCircle(color = color, radius = cell * 0.28f, center = c)
                drawCircle(color = CrispWhite, radius = cell * 0.28f, center = c, style = Stroke(width = 3f))
              }

              fun cellCenter(gx: Int, gy: Int): Offset = Offset((gx + 0.5f) * cell, (gy + 0.5f) * cell)

              // Draw Player tokens (Green)
              playerTokens.forEachIndexed { idx, prog ->
                val pt = when {
                  prog == -1 -> cellCenter(1 + idx, 5)
                  prog < LudoRules.TRACK_LENGTH -> {
                    val g = LudoRules.globalIndex(prog, LudoRules.PLAYER_START_OFFSET) ?: 0
                    cellCenter(LUDO_OUTER_COORDS[g].first, LUDO_OUTER_COORDS[g].second)
                  }
                  prog < LudoRules.FINISH_PROGRESS -> {
                    val s = (prog - LudoRules.TRACK_LENGTH).coerceIn(0, 2)
                    cellCenter(PLAYER_HOME_STRETCH[s].first, PLAYER_HOME_STRETCH[s].second)
                  }
                  else -> Offset(size.width / 2f - 10f + idx * 20f, size.height / 2f - 10f)
                }
                drawTokenAt(
                  center = pt,
                  color = Color(0xFF16A34A),
                  highlight = idx in movableTokens,
                  labelOffset = if (idx == 0) -5f else 5f,
                )
              }

              // Draw Computer tokens (Red)
              computerTokens.forEachIndexed { idx, prog ->
                val pt = when {
                  prog == -1 -> cellCenter(5 + idx, 2)
                  prog < LudoRules.TRACK_LENGTH -> {
                    val g = LudoRules.globalIndex(prog, LudoRules.COMPUTER_START_OFFSET) ?: 0
                    cellCenter(LUDO_OUTER_COORDS[g].first, LUDO_OUTER_COORDS[g].second)
                  }
                  prog < LudoRules.FINISH_PROGRESS -> {
                    val s = (prog - LudoRules.TRACK_LENGTH).coerceIn(0, 2)
                    cellCenter(COMPUTER_HOME_STRETCH[s].first, COMPUTER_HOME_STRETCH[s].second)
                  }
                  else -> Offset(size.width / 2f - 10f + idx * 20f, size.height / 2f + 12f)
                }
                drawTokenAt(
                  center = pt,
                  color = Color(0xFFDC2626),
                  highlight = false,
                  labelOffset = if (idx == 0) -5f else 5f,
                )
              }
            }
          }

          // Dice Roll + Token Select Controls
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = CrispWhite,
              border = BorderStroke(2.dp, NaijaGold),
              modifier = Modifier.size(64.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = "$diceValue",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.Black,
                  fontSize = 30.sp,
                  color = RoyalPurpleDeep,
                )
              }
            }
            Button(
              onClick = { rollPlayerDice() },
              enabled = isPlayerTurn && !awaitingMove && !isRolling && winnerIsPlayer == null,
              modifier = Modifier
                .weight(1f)
                .height(60.dp)
                .testTag("ludo_roll_button"),
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = NaijaGold,
                contentColor = RoyalPurpleDeep,
              ),
            ) {
              Icon(Icons.Filled.Casino, contentDescription = "Roll Dice", modifier = Modifier.size(24.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = if (isPlayerTurn) "ROLL DICE" else "CPU TURN...",
                fontWeight = FontWeight.Black,
                fontSize = 17.sp,
              )
            }
          }

          // Clear large token action buttons so small phone taps never miss
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            repeat(2) { idx ->
              val prog = playerTokens[idx]
              val canMove = idx in movableTokens
              val stateText = when {
                prog == -1 -> "In Base"
                prog >= LudoRules.FINISH_PROGRESS -> "HOME!"
                else -> "Step $prog/31"
              }
              Button(
                onClick = { movePlayerToken(idx) },
                enabled = canMove,
                modifier = Modifier
                  .weight(1f)
                  .height(52.dp)
                  .testTag("ludo_token_${idx}_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = SuccessGreen,
                  contentColor = RoyalPurpleDeep,
                  disabledContainerColor = RoyalPurple.copy(alpha = 0.7f),
                  disabledContentColor = MutedWhite,
                ),
              ) {
                Text(
                  text = "Token ${idx + 1} ($stateText)",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }
    }
  }

  winnerIsPlayer?.let { playerWon ->
    val earned = (if (playerWon) 60 else 10) + dailyBonusEarned
    AlertDialog(
      onDismissRequest = {},
      containerColor = RoyalPurple,
      title = {
        Text(
          text = if (playerWon) "YOU WIN LUDO!" else "COMPUTER WINS!",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Black,
          color = NaijaGold,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Virtual Coins Earned: +$earned\nLudo Wins: ${hubStats.ludoWins + if (playerWon) 1 else 0}",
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
                gameName = "Naija Ludo",
                scoreSummary = if (playerWon) "Beat the computer at Naija Ludo!" else "Just played Naija Ludo!",
                totalCoins = hubStats.coins + earned,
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
              onComplete = { resetMatch() },
            )
          },
          modifier = Modifier.testTag("ludo_play_again_button"),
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
