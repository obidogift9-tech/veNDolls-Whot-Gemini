package com.example.ui.screens.hustle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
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
import com.example.model.NaijaCityWorld
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreen

@Composable
fun HustleBusinessScreen(
  hubStats: HubStats,
  onBuyStock: (crates: Int, cost: Int) -> Unit,
  onSellToCustomer: () -> Unit,
  onCollectEarnings: () -> Unit,
  onUpgradeShop: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val shopLv = hubStats.hustleShopLevel.coerceAtLeast(1)
  val shopTitle = NaijaCityWorld.shopTierName(shopLv)
  val nextUpgradeCost = 140 + hubStats.hustleShopLevel * 90
  val isMaxTier = hubStats.hustleShopLevel >= 5
  val saleValuePerCustomer = 34 + shopLv * 22

  Box(modifier = modifier.fillMaxSize()) {
    // Full warm Nigerian Mama Shop photo backdrop (Picture #4!)
    Image(
      painter = painterResource(id = R.drawable.img_hustle_mama_shop),
      contentDescription = "Mama Shop Provision Store Interior",
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colorStops = arrayOf(
              0.0f to Color(0xCC1C1917),
              0.24f to Color(0x221C1917),
              0.56f to Color(0x221C1917),
              0.78f to Color(0xDD14100C),
              1.0f to Color(0xF5120E0B),
            )
          )
        )
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top Shop Header & Live Metrics
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = Color(0xDD14100C),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.2.dp, NaijaGold.copy(alpha = 0.7f)),
        ) {
          Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            Text(
              text = shopTitle.uppercase(),
              color = NaijaGold,
              fontSize = 15.sp,
              fontWeight = FontWeight.Black,
            )
            LinearProgressIndicator(
              progress = { (shopLv / 5f).coerceIn(0f, 1f) },
              color = NaijaGold,
              trackColor = Color.White.copy(alpha = 0.25f),
              modifier = Modifier
                .width(190.dp)
                .padding(top = 4.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp)),
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ShopMetricPill("Stock", "${hubStats.hustleShopStock}", Color(0xFF38BDF8))
          ShopMetricPill("Till", "${hubStats.hustleShopPendingEarnings}", SuccessGreen)
          ShopMetricPill("Coins", "${hubStats.coins}", NaijaGold)
        }
      }

      // Bottom Big Clear Action Buttons over Mama Shop Counter
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Button(
          onClick = { onBuyStock(4, 50) },
          enabled = hubStats.coins >= 50,
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706), contentColor = CrispWhite),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .height(58.dp),
        ) {
          Icon(Icons.Default.Inventory2, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Buy Stock\n+4 (50)", fontSize = 11.sp, fontWeight = FontWeight.Black)
        }
        Button(
          onClick = onSellToCustomer,
          enabled = hubStats.hustleShopStock > 0,
          colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color(0xFF052E16)),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .height(58.dp),
        ) {
          Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Sell Item\n+$saleValuePerCustomer", fontSize = 11.sp, fontWeight = FontWeight.Black)
        }
        Button(
          onClick = onCollectEarnings,
          enabled = hubStats.hustleShopPendingEarnings > 0,
          colors = ButtonDefaults.buttonColors(containerColor = NaijaGold, contentColor = Color(0xFF18181B)),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .height(58.dp),
        ) {
          Icon(Icons.Default.MonetizationOn, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Collect\nCoins", fontSize = 11.sp, fontWeight = FontWeight.Black)
        }
        Button(
          onClick = onUpgradeShop,
          enabled = !isMaxTier && hubStats.coins >= nextUpgradeCost,
          colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = CrispWhite),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1.25f)
            .height(58.dp),
        ) {
          Icon(Icons.Default.TrendingUp, contentDescription = null, tint = NaijaGold, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isMaxTier) "Grand\nSupermarket" else "Upgrade Shop\n($nextUpgradeCost Coins)",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
          )
        }
      }
    }
  }
}

@Composable
private fun ShopMetricPill(
  label: String,
  value: String,
  accent: Color,
) {
  Surface(
    color = Color(0xE609090B),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.75f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(label, color = Color(0xFFCBD5E1), fontSize = 9.sp, fontWeight = FontWeight.Bold)
      Text(value, color = accent, fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Black)
    }
  }
}
