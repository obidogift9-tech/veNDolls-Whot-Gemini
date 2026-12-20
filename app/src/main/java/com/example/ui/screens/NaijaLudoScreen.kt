package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.graphics.Color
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
import com.example.model.ClassicLudoRules
import com.example.model.HubStats
import com.example.model.LudoColor
import com.example.ui.components.NaijaFeltBackdrop
import com.example.ui.components.SoundToggleIconButton
import com.example.ui.components.VendollsTopBar
import com.example.ui.screens.ludo.AnimatedDiceFace
import com.example.ui.screens.ludo.ClassicLudoBoard
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.MutedWhite
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDeep
import com.example.util.ShareScoreHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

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

  var playerColor by remember(hubStats.ludoColorName) {
    mutableStateOf(LudoColor.fromNameOrDefault(hubStats.ludoColorName))
  }
  val computerColor = playerColor.oppositeColor()

  // Full 4 tokens each!
  val playerTokens = remember { mutableStateListOf(-1, -1, -1, -1) }
  val computerTokens = remember { mutableStateListOf(-1, -1, -1, -1) }

  var isPlayerTurn by remember { mutableStateOf(true) }
  var diceValue by remember { mutableIntStateOf(6) }
  var awaitingMove by remember { mutableStateOf(false) }
  var isRolling by remember { mutableStateOf(false) }
  var winnerIsPlayer by remember { mutableStateOf<Boolean?>(null) }
  var statusLine by remember { mutableStateOf("Pick your colour & roll 6 to enter the board!") }
  var dailyBonusEarned by remember { mutableIntStateOf(0) }
  var pulsePhase by remember { mutableFloatStateOf(0f) }
  var matchGeneration by remember { mutableIntStateOf(0) }

  val diceSpin = remember { Animatable(0f) }
  val diceScale = remember { Animatable(1f) }

  val matchStarted = playerTokens.any { it != -1 } || computerTokens.any { it != -1 }

  LaunchedEffect(Unit) {
    soundManager.speak("Naija Ludo! Full board, four tokens! Roll six to come out!")
  }

  // Smooth glowing pulse for movable tokens
  LaunchedEffect(awaitingMove) {
    while (awaitingMove) {
      delay(32L)
      pulsePhase += 0.2f
    }
  }

  suspend fun animateDiceRoll(finalRoll: Int) {
    soundManager.playDiceRoll()
    launchRollFrames@ for (frame in 1..6) {
      diceValue = Random.nextInt(1, 7)
      diceSpin.snapTo(frame * 45f)
      diceScale.snapTo(if (frame % 2 == 0) 1.15f else 0.92f)
      delay(48L)
    }
    diceValue = finalRoll
    diceSpin.animateTo(360f, tween(120))
    diceSpin.snapTo(0f)
    diceScale.animateTo(1f, tween(100))
  }

  fun resetMatch() {
    matchGeneration++
    for (i in 0..3) {
      playerTokens[i] = -1
      computerTokens[i] = -1
    }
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
    if (playerWon) {
      soundManager.playFanfare()
      soundManager.speak("Winner! All four tokens don reach house!")
    } else {
      soundManager.playCrashThud()
      soundManager.speak("Computer wins this Ludo match! Try again!")
    }
    scope.launch {
      val res = repository.recordLudoFinish(playerWon)
      dailyBonusEarned = res.bonusCoinsAwarded
    }
  }

  fun runComputerTurn() {
    if (winnerIsPlayer != null) return
    val gen = matchGeneration
    scope.launch {
      delay(580L)
      if (gen != matchGeneration || winnerIsPlayer != null) return@launch
      val rolled = Random.nextInt(1, 7)
      animateDiceRoll(rolled)
      if (gen != matchGeneration || winnerIsPlayer != null) return@launch
      if (rolled == 6) {
        soundManager.speak("Six don come for computer!")
      }
      val movable = computerTokens.indices.filter { ClassicLudoRules.canMoveToken(computerTokens[it], rolled) }
      if (movable.isEmpty()) {
        statusLine = "Computer rolled $rolled — no move. Your turn!"
        isPlayerTurn = true
        return@launch
      }

      // Smart AI priority: capture player > finish home > exit base > stay safe > furthest progress
      val chosenIdx = movable.maxByOrNull { idx ->
        val next = ClassicLudoRules.nextProgress(computerTokens[idx], rolled)
        val captures = playerTokens.any { p ->
          ClassicLudoRules.didCaptureOpponent(next, computerColor, p, playerColor)
        }
        val entersSafe = ClassicLudoRules.isSafeProgress(next, computerColor)
        when {
          captures -> 1500
          next == ClassicLudoRules.FINISH_PROGRESS -> 1200
          computerTokens[idx] == -1 -> 900
          next >= ClassicLudoRules.OUTER_STEPS_BEFORE_HOME -> 700 + next
          entersSafe -> 500 + next
          else -> next
        }
      } ?: movable.first()

      val nextProg = ClassicLudoRules.nextProgress(computerTokens[chosenIdx], rolled)
      computerTokens[chosenIdx] = nextProg
      soundManager.playCardDrop()

      var captured = false
      for (pIdx in playerTokens.indices) {
        if (ClassicLudoRules.didCaptureOpponent(nextProg, computerColor, playerTokens[pIdx], playerColor)) {
          playerTokens[pIdx] = -1
          captured = true
        }
      }

      if (computerTokens.all { it >= ClassicLudoRules.FINISH_PROGRESS }) {
        finishMatch(playerWon = false)
        return@launch
      }

      when {
        captured -> {
          soundManager.playCrashThud()
          soundManager.speak("Oh no! Computer capture am back to base!")
          statusLine = "Computer rolled $rolled & captured your token!"
        }
        nextProg == ClassicLudoRules.FINISH_PROGRESS -> {
          soundManager.speak("Computer reach house!")
          statusLine = "Computer rolled $rolled & reached HOME!"
        }
        else -> {
          statusLine = "Computer rolled $rolled and moved token ${chosenIdx + 1}."
        }
      }

      if (rolled == 6) {
        statusLine += " Computer gets extra roll!"
        runComputerTurn()
      } else {
        isPlayerTurn = true
      }
    }
  }

  fun movePlayerToken(tokenIdx: Int) {
    if (!isPlayerTurn || !awaitingMove || winnerIsPlayer != null) return
    val current = playerTokens[tokenIdx]
    if (!ClassicLudoRules.canMoveToken(current, diceValue)) return

    val nextProg = ClassicLudoRules.nextProgress(current, diceValue)
    playerTokens[tokenIdx] = nextProg
    awaitingMove = false
    soundManager.playCardDrop()

    var captured = false
    for (cIdx in computerTokens.indices) {
      if (ClassicLudoRules.didCaptureOpponent(nextProg, playerColor, computerTokens[cIdx], computerColor)) {
        computerTokens[cIdx] = -1
        captured = true
      }
    }

    if (playerTokens.all { it >= ClassicLudoRules.FINISH_PROGRESS }) {
      finishMatch(playerWon = true)
      return
    }

    when {
      captured -> {
        soundManager.playCoinChime()
        soundManager.speak("Capture am! Back to base!")
        statusLine = "Gbam! Capture am! Computer token sent back to base!"
      }
      nextProg == ClassicLudoRules.FINISH_PROGRESS -> {
        soundManager.playFanfare()
        soundManager.speak("I don reach house!")
        statusLine = "Token ${tokenIdx + 1} don reach HOUSE!"
      }
      else -> {
        statusLine = "Moved Token ${tokenIdx + 1} ($diceValue steps)."
      }
    }

    if (diceValue == 6) {
      statusLine += " Extra turn on 6 — roll again!"
    } else {
      isPlayerTurn = false
      runComputerTurn()
    }
  }

  fun rollPlayerDice() {
    if (!isPlayerTurn || awaitingMove || isRolling || winnerIsPlayer != null) return
    isRolling = true
    val gen = matchGeneration
    scope.launch {
      val rolled = Random.nextInt(1, 7)
      animateDiceRoll(rolled)
      if (gen != matchGeneration || winnerIsPlayer != null) return@launch
      isRolling = false
      val movable = playerTokens.indices.filter { ClassicLudoRules.canMoveToken(playerTokens[it], rolled) }
      if (movable.isEmpty()) {
        statusLine = "You rolled $rolled — no token can move. Computer turn!"
        isPlayerTurn = false
        runComputerTurn()
      } else {
        awaitingMove = true
        statusLine = "You rolled $rolled! Tap a glowing token to move."
        if (rolled == 6) {
          soundManager.speak("Six don come!")
        }
      }
    }
  }

  val movableTokens = if (isPlayerTurn && awaitingMove) {
    playerTokens.indices.filter { ClassicLudoRules.canMoveToken(playerTokens[it], diceValue) }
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
          .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          // Player Color Picker + Home Counters
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = RoyalPurple,
            border = BorderStroke(1.2.dp, NaijaGold.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "YOU (${playerColor.displayName}): ${playerTokens.count { it == ClassicLudoRules.FINISH_PROGRESS }}/4 HOME",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Black,
                  color = playerColor.primary,
                )
                Text(
                  text = "CPU (${computerColor.displayName}): ${computerTokens.count { it == ClassicLudoRules.FINISH_PROGRESS }}/4 HOME",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = CrispWhite.copy(alpha = 0.85f),
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = if (matchStarted) "COLOUR LOCKED" else "PICK COLOUR:",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Black,
                  color = CrispWhite.copy(alpha = 0.78f),
                )
                Row(
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  LudoColor.entries.forEach { color ->
                    val chosen = playerColor == color
                    Box(
                      modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(color.primary)
                        .border(
                          width = if (chosen) 3.dp else 1.dp,
                          color = if (chosen) NaijaGold else CrispWhite.copy(alpha = 0.5f),
                          shape = CircleShape,
                        )
                        .clickable(enabled = !matchStarted) {
                          playerColor = color
                          scope.launch { repository.setLudoColor(color) }
                          statusLine = "Color set to ${color.displayName}! Roll dice to play!"
                        }
                        .testTag("ludo_color_${color.name.lowercase()}"),
                      contentAlignment = Alignment.Center,
                    ) {
                      if (chosen) {
                        Icon(Icons.Filled.Check, contentDescription = color.displayName, tint = CrispWhite, modifier = Modifier.size(16.dp))
                      }
                    }
                  }
                }
              }
            }
          }

          // Status Banner
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = EmeraldFeltDark,
            border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.45f)),
          ) {
            Text(
              text = statusLine,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Bold,
              color = CrispWhite,
              textAlign = TextAlign.Center,
              modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 7.dp)
                .testTag("ludo_status_banner"),
            )
          }

          // FULL 15x15 CLASSIC LUDO BOARD (direct tap on tokens!)
          ClassicLudoBoard(
            playerColor = playerColor,
            computerColor = computerColor,
            playerTokens = playerTokens,
            computerTokens = computerTokens,
            movableTokenIndices = movableTokens,
            pulsePhase = pulsePhase,
            onTokenTapped = { idx -> movePlayerToken(idx) },
          )

          // Animated Dice + Roll Button
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AnimatedDiceFace(
              value = diceValue,
              rotationDeg = diceSpin.value,
              scale = diceScale.value,
              borderColor = if (diceValue == 6) Color(0xFFDC2626) else NaijaGold,
            )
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
                text = when {
                  isRolling -> "ROLLING..."
                  awaitingMove -> "TAP TOKEN"
                  isPlayerTurn -> "ROLL DICE"
                  else -> "CPU TURN..."
                },
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
              )
            }
          }

          // 4 Clear Token Quick-Tap Buttons (easy backup for small phones)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            repeat(ClassicLudoRules.TOKENS_PER_PLAYER) { idx ->
              val prog = playerTokens[idx]
              val canMove = idx in movableTokens
              val stateText = when {
                prog == -1 -> "Base"
                prog >= ClassicLudoRules.FINISH_PROGRESS -> "HOME"
                else -> "$prog/56"
              }
              Button(
                onClick = { movePlayerToken(idx) },
                enabled = canMove,
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("ludo_token_${idx}_button"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = playerColor.primary,
                  contentColor = CrispWhite,
                  disabledContainerColor = RoyalPurple.copy(alpha = 0.7f),
                  disabledContentColor = MutedWhite,
                ),
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text("T${idx + 1}", fontSize = 11.sp, fontWeight = FontWeight.Black)
                  Text(stateText, fontSize = 9.sp)
                }
              }
            }
          }
        }
      }
    }
  }

  winnerIsPlayer?.let { playerWon ->
    val earned = (if (playerWon) 90 else 15) + dailyBonusEarned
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
            text = "All 4 tokens finished!\nVirtual Coins Earned: +$earned\nTotal Ludo Wins: ${hubStats.ludoWins + if (playerWon) 1 else 0}",
            style = MaterialTheme.typography.bodyLarge,
            color = CrispWhite,
          )
          if (dailyBonusEarned > 0) {
            Text("Daily Challenge Bonus: +$dailyBonusEarned coins!", color = NaijaGoldSoft, fontSize = 12.sp)
          }
          OutlinedButton(
            onClick = {
              ShareScoreHelper.shareScore(
                context = context,
                gameName = "Naija Ludo",
                scoreSummary = if (playerWon) "Won full 4-token Naija Ludo! (${hubStats.ludoWins + 1} wins)" else "Played full 4-token Naija Ludo!",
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
