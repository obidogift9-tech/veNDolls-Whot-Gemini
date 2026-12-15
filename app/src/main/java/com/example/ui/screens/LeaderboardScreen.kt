package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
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

@Composable
fun LeaderboardScreen(
  entries: List<LeaderboardPlayer>,
  onBackClick: () -> Unit,
  onCurrentUserClick: () -> Unit,
) {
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
                onClick = onCurrentUserClick,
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
                    badgeBg = badgeBg,
                    badgeFg = badgeFg,
                    fgColor = fgColor,
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Tap YOU row to go PLAY NOW. Win to enter Leaderboard. Wins are saved automatically.",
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
        text = "${player.wins} wins",
        style = MaterialTheme.typography.bodyMedium,
        color = fgColor.copy(alpha = 0.8f),
      )
    }
  }
}
