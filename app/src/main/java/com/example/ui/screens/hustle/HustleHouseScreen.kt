package com.example.ui.screens.hustle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KingBed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HubStats
import com.example.model.HustleHouseTier
import com.example.model.NaijaCityWorld
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.SuccessGreen

@Composable
fun HustleHouseScreen(
  hubStats: HubStats,
  onBuyOrRent: (HustleHouseTier) -> Unit,
  onUpgradeFurniture: () -> Unit,
  onRestHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val furnCost = 150 + hubStats.hustleFurnitureLevel * 120
  val furnName = NaijaCityWorld.furnitureTierNames.getOrElse(hubStats.hustleFurnitureLevel) { "Royal Penthouse Trim" }
  val isMaxFurn = hubStats.hustleFurnitureLevel >= 5

  Box(modifier = modifier.fillMaxSize()) {
    // Luxury Lagos Duplex living interior (Picture #5!)
    Image(
      painter = painterResource(id = R.drawable.img_hustle_duplex_living),
      contentDescription = "Luxury Lagos Duplex Interior",
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    // Strong top/bottom scrims hide any tiny corner text/monogram cleanly
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colorStops = arrayOf(
              0.0f to Color(0xF509080E),
              0.18f to Color(0x4409080E),
              0.70f to Color(0x2209080E),
              0.88f to Color(0xE609080E),
              1.0f to Color(0xF809080E),
            )
          )
        )
    )

    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.Bottom,
    ) {
      // Left-bottom status & Rest/Furniture panel (leaves chandelier center wide open!)
      Surface(
        color = Color(0xEE18181B),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.2.dp, NaijaGold.copy(alpha = 0.7f)),
        modifier = Modifier.width(250.dp),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("MY HOME", color = NaijaGold, fontSize = 14.sp, fontWeight = FontWeight.Black)
            Text("${hubStats.coins} Coins", color = CrispWhite, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
          val activeHome = HustleHouseTier.entries.firstOrNull { it.tier == hubStats.hustleHouseTier }?.displayName ?: "No Home Yet"
          Text("Current: $activeHome", color = CrispWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Chair, contentDescription = null, tint = NaijaGold, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Decor Lv ${hubStats.hustleFurnitureLevel}/5 • $furnName", color = Color(0xFFE4E4E7), fontSize = 10.sp)
          }
          LinearProgressIndicator(
            progress = { (hubStats.hustleFurnitureLevel / 5f).coerceIn(0f, 1f) },
            color = NaijaGold,
            trackColor = Color.White.copy(alpha = 0.2f),
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(99.dp)),
          )
          Button(
            onClick = onRestHome,
            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color(0xFF052E16)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp),
          ) {
            Icon(Icons.Default.KingBed, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Rest & Refill Vitals", fontSize = 12.sp, fontWeight = FontWeight.Black)
          }
          Button(
            onClick = onUpgradeFurniture,
            enabled = !isMaxFurn && hubStats.coins >= furnCost,
            colors = ButtonDefaults.buttonColors(containerColor = NaijaGold, contentColor = Color(0xFF18181B)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp),
          ) {
            Text(
              text = if (isMaxFurn) "Max Furniture Decor" else "Upgrade Decor ($furnCost)",
              fontSize = 11.sp,
              fontWeight = FontWeight.Black,
            )
          }
        }
      }

      Spacer(modifier = Modifier.weight(1f))

      // Right Properties List: Room, 2-Bed Flat, Luxury Duplex, Island Mansion
      Column(
        modifier = Modifier
          .width(340.dp)
          .fillMaxHeight()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom),
      ) {
        HustleHouseTier.entries.forEach { tier ->
          val owned = hubStats.hustleHouseTier >= tier.tier
          val affordable = hubStats.coins >= tier.cost
          Surface(
            color = if (owned) Color(0xEE064E3B) else Color(0xEE18181B),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(if (owned) 1.6.dp else 1.dp, if (owned) SuccessGreen else Color(0xFF52525B)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Home, contentDescription = null, tint = if (owned) SuccessGreen else NaijaGold, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(tier.displayName, color = CrispWhite, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                  Text(tier.subtitle, color = Color(0xFFD4D4D8), fontSize = 10.sp, maxLines = 1)
                }
              }
              if (owned) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Owned", tint = SuccessGreen)
              } else {
                Button(
                  onClick = { onBuyOrRent(tier) },
                  enabled = affordable,
                  colors = ButtonDefaults.buttonColors(containerColor = NaijaGold, contentColor = Color(0xFF18181B)),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.height(48.dp),
                ) {
                  Text("${tier.actionVerb}\n${tier.cost}", fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
              }
            }
          }
        }
      }
    }
  }
}
