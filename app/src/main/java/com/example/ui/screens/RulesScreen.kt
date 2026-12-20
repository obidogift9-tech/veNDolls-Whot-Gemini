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
          RuleSectionCard(title = "1. WHOT — REAL NAIJA 64 CARDS") {
            WhotShape.playableShapes.forEach { shape ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 3.dp),
              ) {
                WhotShapeGlyph(
                  shape = shape,
                  color = NaijaGold,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "${shape.displayName}: 1,2,3,4,5,7,8,10,11,12,13,14",
                  style = MaterialTheme.typography.bodySmall,
                  color = CrispWhite,
                )
              }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Plus 4 Whot 20 cards (no 6, no 9). Special cards: 1 Hold On, 2 Pick Two, 5 Pick Three, 8 Suspension, 14 General Market, 20 Whot (call shape).",
              style = MaterialTheme.typography.bodySmall,
              color = NaijaGoldSoft,
            )
          }

          RuleSectionCard(title = "2. NAIJA HUSTLE LIFE") {
            Text(
              text = "Create your Naija character (man/woman, skin tone, hairstyle & outfit). Walk around the 2D city with the joystick, visit Balogun Market, Motor Park, Mama Put, your Shop, Fuel Station, Yaba Houses, Lekki Estate & Beach Side. Complete missions, eat for energy, buy & upgrade your shop, bike, Danfo, car & duplex, and climb from Beginner to Naija Millionaire!",
              style = MaterialTheme.typography.bodyMedium,
              color = SoftWhite,
            )
          }

          RuleSectionCard(title = "3. NAIJA BUS RUN") {
            Text(
              text = "Drive your yellow Danfo bus! Swipe left/right or tap LEFT & RIGHT buttons to dodge oncoming cars and okadas while collecting green passengers and gold coins. Speed rises as your score climbs — crash ends the run.",
              style = MaterialTheme.typography.bodyMedium,
              color = SoftWhite,
            )
          }

          RuleSectionCard(title = "4. PENALTY FOOTBALL") {
            Text(
              text = "Swipe up on the stadium pitch to aim and control power (or tap quick corners). Pick your jersey colour and play 5 penalties per round across 5 tournament levels: Street, Local League, Naija Cup, Africa Cup & World Final! Score 3/5 to unlock faster, smarter keepers!",
              style = MaterialTheme.typography.bodyMedium,
              color = SoftWhite,
            )
          }

          RuleSectionCard(title = "5. NAIJA LUDO") {
            Text(
              text = "Full classic 15×15 Ludo board with 4 tokens per player! Choose your colour, roll the animated dice (roll 6 to leave base & earn an extra turn), tap glowing tokens to move, land on golden Safe Star squares for protection, capture opponent tokens back to base, and roll the exact number to finish all 4 tokens home!",
              style = MaterialTheme.typography.bodyMedium,
              color = SoftWhite,
            )
          }

          RuleSectionCard(title = "VIRTUAL COINS & DAILY CHALLENGE") {
            Text(
              text = "All 5 games use FREE virtual coins only — no cash value, no account needed.\nComplete the rotating Daily Challenge cards on Home for bonus virtual coins every day, or tap Watch Ad for +100 free coins anytime!",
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
