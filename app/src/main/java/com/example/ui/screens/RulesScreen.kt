package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.WhotShape
import com.example.ui.components.NaijaFeltBackdrop
import com.example.ui.components.VendollsTopBar
import com.example.ui.components.WhotShapeGlyph
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SoftWhite

@Composable
fun RulesScreen(
  onBackClick: () -> Unit,
) {
  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      VendollsTopBar(
        title = stringResource(R.string.rules_title),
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
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          RuleSectionCard(title = "REAL NAIJA WHOT - 64 CARDS") {
            WhotShape.playableShapes.forEach { shape ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp),
              ) {
                WhotShapeGlyph(
                  shape = shape,
                  color = NaijaGold,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "${shape.displayName}: 1,2,3,4,5,7,8,10,11,12,13,14",
                  style = MaterialTheme.typography.bodyMedium,
                  color = CrispWhite,
                )
              }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Whot: 20, 20, 20, 20\nNo 6, No 9 - like real market pack",
              style = MaterialTheme.typography.bodyMedium,
              color = NaijaGoldSoft,
            )
          }

          RuleSectionCard(title = "DEAL, PLAY & DRAW") {
            Text(
              text = "DEAL: Shuffle full pack. You get 5 cards, Computer gets 5 cards, 1 Top Open, rest is Draw Pile.\n\n" +
                "PLAY: Match Top Card by SHAPE OR NUMBER. Whot 20 can play on anything, then YOU call shape.\n\n" +
                "DRAW: No matching card? Tap DRAW - pick 1 real card.\n\n" +
                "WIN: First to finish all cards WINS.",
              style = MaterialTheme.typography.bodyMedium,
              color = SoftWhite,
            )
          }

          RuleSectionCard(title = "SPECIAL CARDS") {
            val specials = listOf(
              "1" to "Hold On - play again",
              "2" to "Pick Two - opponent pick 2, miss turn",
              "5" to "Pick Three - opponent pick 3, miss turn",
              "8" to "Suspension - opponent miss turn",
              "14" to "General Market - everybody pick 1",
              "20" to "Whot - call any shape",
            )
            specials.forEach { (num, desc) ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = CardIvory,
                ) {
                  Text(
                    text = num,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = RoyalPurpleDeep,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                  text = desc,
                  style = MaterialTheme.typography.bodyMedium,
                  color = CrispWhite,
                )
              }
            }
          }

          RuleSectionCard(title = "VIRTUAL COINS (FUN MODE)") {
            Text(
              text = "Start with 500 free virtual coins.\n" +
                "Win a game: +50 virtual coins.\n" +
                "Draw game: +20 virtual coins.\n" +
                "Watch an optional ad on Home: +100 free virtual coins.\n\n" +
                "Virtual coins have no real money value and are for entertainment only.",
              style = MaterialTheme.typography.bodyMedium,
              color = NaijaGoldSoft,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun RuleSectionCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = RoyalPurple,
    border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.35f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = NaijaGold,
      )
      Spacer(modifier = Modifier.height(8.dp))
      content()
    }
  }
}
