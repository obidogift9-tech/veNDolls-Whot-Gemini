package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GameId
import com.example.model.HubStats
import com.example.model.LeaderboardPlayer
import com.example.ui.components.NaijaFeltBackdrop
import com.example.ui.components.VendollsTopBar
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedWhite
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.RoyalPurpleSoft
import com.example.util.ShareScoreHelper

@Composable
fun LeaderboardScreen(
  hubStats: HubStats,
  entriesProvider: (GameId?) -> List<LeaderboardPlayer>,
  onBackClick: () -> Unit,
  onPlayGameClick: (GameId) -> Unit,
) {
  var selectedGame by remember { mutableStateOf<GameId?>(null) }
  val entries = entriesProvider(selectedGame)
  val context = LocalContext.current

  val scoreUnit = when (selectedGame) {
    GameId.HUSTLE -> "Lv."
    GameId.BUS_RUN -> "pts"
    GameId.PENALTY -> "/5 goals"
    else -> "wins"
  }

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      VendollsTopBar(
        title = stringResource(R.string.leaderboard_title),
        onBackClick = onBackClick,
      )
    },
  ) { innerPadding ->
    NaijaFeltBackdrop {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          // Game Filter Chips
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            val filters = listOf<Pair<GameId?, String>>(
              null to "All Games",
              GameId.WHOT to "Whot",
              GameId.HUSTLE to "Hustle",
              GameId.BUS_RUN to "Bus Run",
              GameId.PENALTY to "Penalty",
              GameId.LUDO to "Ludo",
            )
            filters.forEach { (id, label) ->
              FilterChip(
                selected = selectedGame == id,
                onClick = { selectedGame = id },
                label = { Text(label, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = NaijaGold,
                  selectedLabelColor = RoyalPurpleDeep,
                  containerColor = RoyalPurple,
                  labelColor = CrispWhite,
                ),
                border = FilterChipDefaults.filterChipBorder(
                  enabled = true,
                  selected = selectedGame == id,
                  borderColor = NaijaGold.copy(alpha = 0.5f),
                ),
                modifier = Modifier.height(48.dp),
              )
            }
          }

          entries.forEach { player ->
            val bgColor = when {
              player.rankLabel == "1" -> NaijaGold
              player.isCurrentUser -> RoyalPurpleSoft
              else -> CrispWhite
            }
            val fgColor = if (player.rankLabel == "1") RoyalPurpleDeep else RoyalPurple
            val badgeBg = if (player.rankLabel == "1") RoyalPurpleDeep else RoyalPurple
            val badgeFg = if (player.rankLabel == "1") NaijaGold else CrispWhite

            if (player.isCurrentUser) {
              ElevatedButton(
                onClick = { onPlayGameClick(selectedGame ?: GameId.WHOT) },
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("leaderboard_row_you"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.elevatedButtonColors(
                  containerColor = bgColor,
                  contentColor = fgColor,
                ),
                border = BorderStroke(2.dp, NaijaGold),
                contentPadding = PaddingValues(14.dp),
              ) {
                LeaderboardRowContent(
                  player = player,
                  unitLabel = scoreUnit,
                  badgeBg = badgeBg,
                  badgeFg = badgeFg,
                  fgColor = fgColor,
                )
              }
            } else {
              Surface(
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("leaderboard_row_${player.rankLabel.lowercase()}"),
                shape = RoundedCornerShape(14.dp),
                color = bgColor,
                shadowElevation = 4.dp,
              ) {
                Box(modifier = Modifier.padding(14.dp)) {
                  LeaderboardRowContent(
                    player = player,
                    unitLabel = scoreUnit,
                    badgeBg = badgeBg,
                    badgeFg = badgeFg,
                    fgColor = fgColor,
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          OutlinedButton(
            onClick = {
              val gameLabel = selectedGame?.displayName ?: "5 Naija Games"
              val myEntry = entries.firstOrNull { it.isCurrentUser }?.wins ?: hubStats.wins
              ShareScoreHelper.shareScore(
                context = context,
                gameName = gameLabel,
                scoreSummary = "My Leaderboard Score: $myEntry $scoreUnit!",
                totalCoins = hubStats.coins,
              )
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("leaderboard_share_button"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, NaijaGold),
          ) {
            Icon(Icons.Filled.Share, contentDescription = null, tint = NaijaGold, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Share My Score", color = NaijaGold, fontWeight = FontWeight.Bold)
          }

          Text(
            text = "Tap the YOU row to jump straight into that game. All scores are saved locally on your device.",
            style = MaterialTheme.typography.bodySmall,
            color = MutedWhite,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}

@Composable
private fun LeaderboardRowContent(
  player: LeaderboardPlayer,
  unitLabel: String,
  badgeBg: Color,
  badgeFg: Color,
  fgColor: Color,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(44.dp)
        .clip(CircleShape)
        .background(badgeBg),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = player.rankLabel,
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        color = badgeFg,
      )
    }
    Spacer(modifier = Modifier.width(14.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = player.name,
        style = MaterialTheme.typography.titleMedium,
        color = fgColor,
      )
      Text(
        text = if (unitLabel == "Lv.") "Level ${player.wins}" else "${player.wins} $unitLabel",
        style = MaterialTheme.typography.bodyMedium,
        color = fgColor.copy(alpha = 0.8f),
      )
    }
  }
}
