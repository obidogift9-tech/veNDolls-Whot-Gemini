package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ads.WhotAdManager
import com.example.ads.findActivity
import com.example.game.MatchOutcome
import com.example.game.WhotGameViewModel
import com.example.model.MatchResult
import com.example.model.WhotShape
import com.example.ui.components.NaijaFeltBackdrop
import com.example.ui.components.SoundToggleIconButton
import com.example.ui.components.VendollsTopBar
import com.example.ui.components.WhotCardBack
import com.example.ui.components.WhotPlayingCard
import com.example.ui.components.WhotShapeGlyph
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedWhite
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SoftWhite
import com.example.util.ShareScoreHelper

@Composable
fun GameScreen(
  viewModel: WhotGameViewModel,
  soundEnabled: Boolean = true,
  onToggleSound: () -> Unit = {},
  onBackClick: () -> Unit,
  onRulesClick: () -> Unit,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      VendollsTopBar(
        title = "Play vs Computer",
        onBackClick = onBackClick,
        actions = {
          SoundToggleIconButton(
            soundEnabled = soundEnabled,
            onToggle = onToggleSound,
          )
          IconButton(
            onClick = onRulesClick,
            modifier = Modifier.testTag("game_rules_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.MenuBook,
              contentDescription = "Rules",
              tint = CrispWhite,
            )
          }
          IconButton(
            onClick = { viewModel.startNewGame() },
            modifier = Modifier.testTag("game_restart_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = "Restart Game",
              tint = NaijaGold,
            )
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
            .widthIn(max = 640.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          // Score & Pile Strip
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "WINS: ${state.playerWinsCount} • COINS: ${state.playerCoinsCount}",
              style = MaterialTheme.typography.labelLarge,
              color = CrispWhite,
            )
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = RoyalPurple,
              border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.5f)),
            ) {
              Text(
                text = "PILE: ${state.drawPileCount}",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = NaijaGold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          // Computer Hand Section
          Text(
            text = "COMPUTER - ${state.computerHandSize} cards",
            style = MaterialTheme.typography.labelMedium,
            color = MutedWhite,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy((-14).dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            val visibleBacks = state.computerHandSize.coerceAtMost(8)
            repeat(visibleBacks) {
              WhotCardBack(width = 48.dp, height = 68.dp)
            }
            if (state.computerHandSize > 8) {
              Spacer(modifier = Modifier.width(18.dp))
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = RoyalPurple,
                border = BorderStroke(1.dp, NaijaGold),
              ) {
                Text(
                  text = "+${state.computerHandSize - 8}",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.Bold,
                  color = NaijaGold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Center Table: Draw Pile + Top Card
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "DRAW PILE",
                style = MaterialTheme.typography.labelSmall,
                color = MutedWhite,
              )
              Spacer(modifier = Modifier.height(4.dp))
              WhotCardBack(
                width = 82.dp,
                height = 116.dp,
                badgeText = "DRAW\n(${state.drawPileCount})",
                onClick = if (state.isPlayerTurn && !state.isFinished) {
                  { viewModel.drawForPlayer() }
                } else {
                  null
                },
                modifier = Modifier.testTag("draw_pile_card"),
              )
            }

            Spacer(modifier = Modifier.width(24.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "TOP CARD - TABLE",
                style = MaterialTheme.typography.labelSmall,
                color = MutedWhite,
              )
              Spacer(modifier = Modifier.height(4.dp))
              AnimatedContent(
                targetState = state.topCard,
                transitionSpec = {
                  (fadeIn() + scaleIn(initialScale = 0.88f)) togetherWith fadeOut()
                },
                label = "topCardTransition",
              ) { currentTop ->
                if (currentTop != null) {
                  WhotPlayingCard(
                    card = currentTop,
                    playable = true,
                    highlighted = false,
                    width = 86.dp,
                    height = 116.dp,
                    modifier = Modifier.testTag("top_table_card"),
                  )
                } else {
                  Box(
                    modifier = Modifier
                      .size(width = 86.dp, height = 116.dp)
                      .background(EmeraldFeltDark, RoundedCornerShape(14.dp)),
                  )
                }
              }
            }
          }

          // Active Called Shape indicator
          state.calledShape?.let { activeShape ->
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = NaijaGold,
              shadowElevation = 4.dp,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                WhotShapeGlyph(
                  shape = activeShape,
                  color = RoyalPurpleDeep,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Called Shape: ${activeShape.displayName}",
                  style = MaterialTheme.typography.labelLarge,
                  color = RoyalPurpleDeep,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Status Message Banner
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = EmeraldFeltDark.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.35f)),
          ) {
            Text(
              text = state.statusMessage,
              style = MaterialTheme.typography.bodyMedium,
              color = SoftWhite,
              textAlign = TextAlign.Center,
              modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("game_status_message"),
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Draw Button + Hand Header
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "YOUR CARDS (${state.playerHand.size})",
              style = MaterialTheme.typography.titleMedium,
              color = CrispWhite,
            )
            Button(
              onClick = { viewModel.drawForPlayer() },
              enabled = state.isPlayerTurn && !state.isFinished && !state.awaitingShapeChoice,
              modifier = Modifier
                .height(48.dp)
                .testTag("draw_card_button"),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = NaijaGold,
                contentColor = RoyalPurpleDeep,
                disabledContainerColor = NaijaGold.copy(alpha = 0.35f),
                disabledContentColor = RoyalPurpleDeep.copy(alpha = 0.5f),
              ),
            ) {
              Text(
                text = "DRAW - Tap Here",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          // Player Hand Grid
          LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 98.dp),
            contentPadding = PaddingValues(top = 6.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f),
          ) {
            itemsIndexed(
              items = state.playerHand,
              key = { _, card -> card.instanceId },
            ) { idx, card ->
              val isPlayable = state.isPlayerTurn && !state.isFinished && viewModel.canPlay(card)
              Box(contentAlignment = Alignment.Center) {
                WhotPlayingCard(
                  card = card,
                  playable = isPlayable,
                  highlighted = isPlayable,
                  width = 96.dp,
                  height = 132.dp,
                  onClick = { viewModel.playPlayerCard(idx) },
                  modifier = Modifier.testTag("player_card_$idx"),
                )
              }
            }
          }
        }
      }
    }
  }

  // WHOT 20 Shape Picker Dialog
  if (state.awaitingShapeChoice) {
    WhotShapePickerDialog(
      onSelectShape = { shape -> viewModel.selectWhotShape(shape) },
    )
  }

  // Win / Loss Outcome Dialog — Interstitial shows ONLY when leaving after a full game finishes
  state.outcome?.let { outcome ->
    MatchOutcomeDialog(
      outcome = outcome,
      onPlayAgain = {
        WhotAdManager.showInterstitialAfterGameOver(
          activity = context.findActivity(),
          onComplete = { viewModel.startNewGame() },
        )
      },
      onBackToHome = {
        WhotAdManager.showInterstitialAfterGameOver(
          activity = context.findActivity(),
          onComplete = { onBackClick() },
        )
      },
    )
  }
}

@Composable
private fun WhotShapePickerDialog(
  onSelectShape: (WhotShape) -> Unit,
) {
  AlertDialog(
    onDismissRequest = {},
    containerColor = RoyalPurple,
    titleContentColor = NaijaGold,
    textContentColor = CrispWhite,
    title = {
      Text(
        text = "WHOT 20! Call Shape",
        style = MaterialTheme.typography.headlineMedium,
        color = NaijaGold,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WhotShape.playableShapes.forEach { shape ->
          Surface(
            onClick = { onSelectShape(shape) },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("whot_shape_option_${shape.displayName.lowercase()}"),
            shape = RoundedCornerShape(12.dp),
            color = CardIvory,
          ) {
            Row(
              modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              WhotShapeGlyph(
                shape = shape,
                color = RoyalPurpleDeep,
                modifier = Modifier.size(22.dp),
              )
              Spacer(modifier = Modifier.width(14.dp))
              Text(
                text = shape.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = RoyalPurpleDeep,
              )
            }
          }
        }
      }
    },
    confirmButton = {},
  )
}

@Composable
private fun MatchOutcomeDialog(
  outcome: MatchOutcome,
  onPlayAgain: () -> Unit,
  onBackToHome: () -> Unit,
) {
  val context = LocalContext.current
  val winnerLine = when (outcome.result) {
    MatchResult.PLAYER_WIN -> "Winner: You"
    MatchResult.HOUSE_WIN -> "Winner: Computer"
    MatchResult.DRAW -> "Winner: Draw"
  }

  val cardsLeftLine = when (outcome.result) {
    MatchResult.PLAYER_WIN -> "Cards Left: Computer has ${outcome.remainingCardsCount} cards"
    MatchResult.HOUSE_WIN -> "Cards Left: You have ${outcome.remainingCardsCount} cards"
    MatchResult.DRAW -> "Cards Left: You ${outcome.playerDrawCardsCount} • Computer ${outcome.computerDrawCardsCount}"
  }

  val pointsCountLine = "Total Points Counted: ${outcome.totalPointsCounted} points"

  val coinsHeadline = when (outcome.result) {
    MatchResult.PLAYER_WIN -> "You Won +${outcome.coinsEarned} Virtual Coins!"
    MatchResult.HOUSE_WIN -> "Computer Won This Round"
    MatchResult.DRAW -> "Draw Game (+${outcome.coinsEarned} Virtual Coins)"
  }

  val summaryDetails = "Wins: ${outcome.newWins} • Virtual Coins: ${outcome.newCoins}\n" +
    "Fun Mode only — coins have no cash value."

  val cardBreakdown = if (outcome.remainingCards.isNotEmpty()) {
    outcome.remainingCards.joinToString(", ") { "${it.label} (${it.pointValue})" }
  } else {
    ""
  }

  AlertDialog(
    onDismissRequest = {},
    containerColor = RoyalPurple,
    title = {
      Column {
        Text(
          text = "GAME OVER",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.ExtraBold,
          color = NaijaGold,
          modifier = Modifier.testTag("game_over_title"),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = winnerLine,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = CrispWhite,
          modifier = Modifier.testTag("game_over_winner"),
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = EmeraldFeltDark.copy(alpha = 0.85f),
          border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.4f)),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = cardsLeftLine,
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.SemiBold,
              color = CrispWhite,
              modifier = Modifier.testTag("game_over_cards_left"),
            )
            Text(
              text = pointsCountLine,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = NaijaGold,
              modifier = Modifier.testTag("game_over_points_counted"),
            )
            if (cardBreakdown.isNotEmpty()) {
              Text(
                text = "Cards: $cardBreakdown",
                style = MaterialTheme.typography.bodySmall,
                color = MutedWhite,
              )
            }
          }
        }

        Text(
          text = coinsHeadline,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.ExtraBold,
          color = if (outcome.result == MatchResult.PLAYER_WIN) NaijaGold else CrispWhite,
          modifier = Modifier.testTag("game_over_coins"),
        )

        Text(
          text = summaryDetails,
          style = MaterialTheme.typography.bodyMedium,
          color = NaijaGoldSoft,
        )

        OutlinedButton(
          onClick = {
            ShareScoreHelper.shareScore(
              context = context,
              gameName = "Whot (64 Cards)",
              scoreSummary = "$winnerLine • Counted ${outcome.totalPointsCounted} pts • Wins: ${outcome.newWins}",
              totalCoins = outcome.newCoins,
            )
          },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("whot_share_score_button"),
          border = BorderStroke(1.dp, NaijaGold),
        ) {
          Icon(
            imageVector = Icons.Filled.Share,
            contentDescription = null,
            tint = NaijaGold,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Share My Score",
            color = NaijaGold,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    },
    dismissButton = {
      TextButton(
        onClick = onPlayAgain,
        modifier = Modifier.testTag("outcome_play_again_button"),
      ) {
        Text(
          text = "Play Again",
          color = CrispWhite,
          style = MaterialTheme.typography.labelLarge,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onBackToHome,
        colors = ButtonDefaults.buttonColors(
          containerColor = NaijaGold,
          contentColor = RoyalPurpleDeep,
        ),
        modifier = Modifier.testTag("outcome_back_dashboard_button"),
      ) {
        Text(
          text = "Back To Home",
          style = MaterialTheme.typography.labelLarge,
        )
      }
    },
  )
}
