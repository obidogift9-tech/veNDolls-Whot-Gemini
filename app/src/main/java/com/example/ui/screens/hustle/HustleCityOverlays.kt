package com.example.ui.screens.hustle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.HubStats
import com.example.model.HustleDistrict
import com.example.model.HustleMission
import com.example.model.MarketGood
import com.example.model.NaijaCityWorld
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreen

@Composable
fun HustleMissionsDialog(
  activeMission: HustleMission,
  hubStats: HubStats,
  onSelectMission: (HustleMission) -> Unit,
  onCompleteMissionNow: (HustleMission) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      color = Color(0xFF14111E),
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.5.dp, NaijaGold.copy(alpha = 0.7f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Flag, contentDescription = null, tint = NaijaGold)
            Spacer(modifier = Modifier.width(8.dp))
            Text("CITY MISSIONS", color = CrispWhite, fontSize = 16.sp, fontWeight = FontWeight.Black)
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = CrispWhite)
          }
        }
        Text(
          text = "Completed: ${hubStats.hustleMissionsDone} • Bonus: +${hubStats.hustleMissionBonus} Coins",
          color = Color(0xFFCBD5E1),
          fontSize = 11.sp,
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
          modifier = Modifier.height(330.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(NaijaCityWorld.missionPool) { mission ->
            val isActive = mission.id == activeMission.id
            val payout = mission.coinReward + hubStats.hustleMissionBonus
            Surface(
              color = if (isActive) Color(0xFF2E1065) else Color(0xFF1E293B),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(if (isActive) 1.5.dp else 1.dp, if (isActive) NaijaGold else Color(0xFF334155)),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelectMission(mission) },
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(mission.title, color = CrispWhite, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                  Text("+$payout Coins", color = NaijaGold, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Text(mission.instruction, color = Color(0xFFCBD5E1), fontSize = 11.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text("Energy: -${mission.energyCost}", color = Color(0xFF94A3B8), fontSize = 11.sp)
                  Button(
                    onClick = { onCompleteMissionNow(mission) },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color(0xFF052E16)),
                    shape = RoundedCornerShape(10.dp),
                  ) {
                    Text(if (isActive) "Do Mission" else "Start & Go", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun HustleDistrictsMapDialog(
  hubStats: HubStats,
  onSelectDistrict: (HustleDistrict) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      color = Color(0xFF0B1F2E),
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.5.dp, NaijaGold.copy(alpha = 0.7f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = NaijaGold)
            Spacer(modifier = Modifier.width(8.dp))
            Text("LAGOS DISTRICTS MAP", color = CrispWhite, fontSize = 15.sp, fontWeight = FontWeight.Black)
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = CrispWhite)
          }
        }
        Text(
          text = "Current: ${hubStats.activeDistrict.displayName} • Level ${hubStats.hustleLevel}",
          color = Color(0xFFBAE6FD),
          fontSize = 11.sp,
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
          modifier = Modifier.height(340.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(HustleDistrict.entries) { district ->
            val unlocked = hubStats.hustleLevel >= district.unlockLevel
            val active = hubStats.activeDistrict == district
            Surface(
              color = if (active) Color(0xFF0F766E) else if (unlocked) Color(0xFF1E293B) else Color(0xFF111827),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, if (active) NaijaGold else Color(0xFF334155)),
              modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = unlocked) { onSelectDistrict(district) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(district.displayName, color = CrispWhite, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                  Text(
                    text = if (unlocked) "+${district.missionBonus} Coins mission bonus" else "Unlocks at Level ${district.unlockLevel}",
                    color = if (unlocked) NaijaGold else Color(0xFF94A3B8),
                    fontSize = 11.sp,
                  )
                }
                if (active) {
                  Icon(Icons.Default.CheckCircle, contentDescription = "Here", tint = NaijaGold)
                } else if (!unlocked) {
                  Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color(0xFF64748B))
                } else {
                  Text("GO →", color = Color(0xFF38BDF8), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun HustleMarketBuySellDialog(
  coins: Int,
  energy: Int,
  onTrade: (MarketGood) -> Unit,
  onOpenMamaShop: () -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      color = EmeraldFeltDark,
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.5.dp, NaijaGold),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = NaijaGold)
            Spacer(modifier = Modifier.width(8.dp))
            Text("LAGOS MARKET • BUY/SELL", color = CrispWhite, fontSize = 14.sp, fontWeight = FontWeight.Black)
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = CrispWhite)
          }
        }
        Text("Coins: $coins • Energy: $energy/100", color = NaijaGold, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
        NaijaCityWorld.marketGoods.forEach { good ->
          val profit = good.sellValue - good.cost
          Surface(
            color = Color.Black.copy(alpha = 0.28f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(good.name, color = CrispWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Buy ${good.cost} • Sell ${good.sellValue} (+$profit profit)", color = Color(0xFF86EFAC), fontSize = 11.sp)
              }
              Button(
                onClick = { onTrade(good) },
                enabled = coins >= good.cost && energy >= good.energyCost,
                colors = ButtonDefaults.buttonColors(containerColor = NaijaGold, contentColor = Color(0xFF18181B)),
                shape = RoundedCornerShape(10.dp),
              ) {
                Text("Trade", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
              }
            }
          }
        }
        Button(
          onClick = {
            onDismiss()
            onOpenMamaShop()
          },
          colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = CrispWhite),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Open My Mama Shop Business", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
      }
    }
  }
}

@Composable
fun HustleTalkDialog(
  npcName: String,
  line: String,
  onAcceptQuickTip: () -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      color = Color(0xFF1E1B4B),
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.5.dp, NaijaGold),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = NaijaGold, modifier = Modifier.size(22.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(npcName, color = NaijaGold, fontSize = 16.sp, fontWeight = FontWeight.Black)
        }
        Text(
          text = "\"$line\"",
          color = CrispWhite,
          fontSize = 14.sp,
          lineHeight = 20.sp,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onAcceptQuickTip,
            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color(0xFF052E16)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            Text("Collect +15 Coins", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
          }
          Button(
            onClick = onDismiss,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155), contentColor = CrispWhite),
            shape = RoundedCornerShape(12.dp),
          ) {
            Text("Later", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
