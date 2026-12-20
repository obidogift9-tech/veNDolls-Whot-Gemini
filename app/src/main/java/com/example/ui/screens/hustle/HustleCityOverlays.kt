package com.example.ui.screens.hustle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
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
fun HustleMainMenuOverlay(
  hubStats: HubStats,
  onContinue: () -> Unit,
  onNewGame: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize()) {
    Image(
      painter = painterResource(id = R.drawable.img_hustle_city_clean),
      contentDescription = "Lagos Open World Backdrop",
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(Color(0xAA06101B), Color(0x6606101B), Color(0xDD06101B))
          )
        )
    )

    Column(
      modifier = Modifier
        .align(Alignment.Center)
        .width(340.dp)
        .background(Color(0xE80F172A), RoundedCornerShape(24.dp))
        .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "NAIJA HUSTLE LIFE",
        color = NaijaGold,
        fontSize = 22.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 1.sp,
      )
      Text(
        text = "Lv ${hubStats.hustleLevel} ${NaijaCityWorld.titleForLevel(hubStats.hustleLevel)} • ${hubStats.activeDistrict.displayName} • ${hubStats.coins} Coins",
        color = Color(0xFFE2E8F0),
        fontSize = 11.sp,
      )

      Button(
        onClick = onContinue,
        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color(0xFF052E16)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("hustle_menu_continue_button"),
      ) {
        Icon(Icons.Default.PlayArrow, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (hubStats.hustleAvatarConfigured) "CONTINUE GAME" else "PLAY NOW",
          fontSize = 14.sp,
          fontWeight = FontWeight.Black,
        )
      }

      Button(
        onClick = onNewGame,
        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = CrispWhite),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("hustle_menu_new_game_button"),
      ) {
        Icon(Icons.Default.Refresh, contentDescription = null, tint = NaijaGold)
        Spacer(modifier = Modifier.width(8.dp))
        Text("NEW GAME", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
      }

      Button(
        onClick = onOpenSettings,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155), contentColor = CrispWhite),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("hustle_menu_settings_button"),
      ) {
        Icon(Icons.Default.Settings, contentDescription = null, tint = NaijaGold)
        Spacer(modifier = Modifier.width(8.dp))
        Text("SETTINGS", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
      }
    }
  }
}

@Composable
fun HustleInventoryDialog(
  hubStats: HubStats,
  onSellItem: (goodName: String, sellValue: Int, xpGain: Int) -> Unit,
  onOpenMarket: () -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      color = Color(0xFF14111E),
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
            Icon(Icons.Default.Backpack, contentDescription = null, tint = NaijaGold)
            Spacer(modifier = Modifier.width(8.dp))
            Text("MY INVENTORY", color = CrispWhite, fontSize = 15.sp, fontWeight = FontWeight.Black)
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = CrispWhite)
          }
        }
        val items = listOf(
          Triple("Plantain Basket", hubStats.hustleInvPlantain, 50 to 22),
          Triple("Ankara Fabric", hubStats.hustleInvAnkara, 105 to 34),
          Triple("Phone Accessories", hubStats.hustleInvAccessories, 165 to 48),
        )
        items.forEach { (name, qty, rewardPair) ->
          Surface(
            color = Color(0xFF1E293B),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(name, color = CrispWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("Owned: $qty • Sell +${rewardPair.first} Coins", color = NaijaGold, fontSize = 11.sp)
              }
              Button(
                onClick = { onSellItem(name, rewardPair.first, rewardPair.second) },
                enabled = qty > 0,
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color(0xFF052E16)),
                shape = RoundedCornerShape(10.dp),
              ) {
                Text("Sell 1", fontSize = 11.sp, fontWeight = FontWeight.Black)
              }
            }
          }
        }
        Button(
          onClick = {
            onDismiss()
            onOpenMarket()
          },
          colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = CrispWhite),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Buy More Goods at Market", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun HustleSettingsDialog(
  soundEnabled: Boolean,
  vibrationEnabled: Boolean,
  onToggleSound: () -> Unit,
  onToggleVibration: (Boolean) -> Unit,
  onOpenMainMenu: () -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      color = Color(0xFF0F172A),
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.5.dp, NaijaGold),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Settings, contentDescription = null, tint = NaijaGold)
            Spacer(modifier = Modifier.width(8.dp))
            Text("GAME SETTINGS", color = CrispWhite, fontSize = 15.sp, fontWeight = FontWeight.Black)
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = CrispWhite)
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.VolumeUp, contentDescription = null, tint = NaijaGold)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sound & Naija Voice", color = CrispWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
          }
          Switch(
            checked = soundEnabled,
            onCheckedChange = { onToggleSound() },
            colors = SwitchDefaults.colors(checkedThumbColor = NaijaGold),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Vibration, contentDescription = null, tint = NaijaGold)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Vibration Feedback", color = CrispWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
          }
          Switch(
            checked = vibrationEnabled,
            onCheckedChange = onToggleVibration,
            colors = SwitchDefaults.colors(checkedThumbColor = NaijaGold),
          )
        }
        Button(
          onClick = {
            onDismiss()
            onOpenMainMenu()
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155), contentColor = CrispWhite),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("Back to Main Menu", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun HustlePauseDialog(
  onResume: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenMainMenu: () -> Unit,
  onExitToHome: () -> Unit,
) {
  Dialog(onDismissRequest = onResume) {
    Surface(
      color = Color(0xFF0F172A),
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.5.dp, NaijaGold),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.PauseCircle, contentDescription = null, tint = NaijaGold, modifier = Modifier.size(36.dp))
        Text("GAME PAUSED", color = CrispWhite, fontSize = 18.sp, fontWeight = FontWeight.Black)
        Button(onClick = onResume, colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color(0xFF052E16)), modifier = Modifier.fillMaxWidth()) {
          Text("Resume Lagos City", fontWeight = FontWeight.Black)
        }
        Button(onClick = { onResume(); onOpenSettings() }, colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = CrispWhite), modifier = Modifier.fillMaxWidth()) {
          Text("Settings", fontWeight = FontWeight.Bold)
        }
        Button(onClick = { onResume(); onOpenMainMenu() }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155), contentColor = CrispWhite), modifier = Modifier.fillMaxWidth()) {
          Text("Main Menu", fontWeight = FontWeight.Bold)
        }
        Button(onClick = onExitToHome, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7F1D1D), contentColor = CrispWhite), modifier = Modifier.fillMaxWidth()) {
          Text("Exit to Games Home", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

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
          text = "Completed: ${hubStats.hustleMissionsDone} • Area Bonus: +${hubStats.hustleMissionBonus} Coins",
          color = Color(0xFFCBD5E1),
          fontSize = 11.sp,
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
          modifier = Modifier.height(250.dp),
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
                Spacer(modifier = Modifier.height(6.dp))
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
            Text("LAGOS OPEN WORLD MAP", color = CrispWhite, fontSize = 15.sp, fontWeight = FontWeight.Black)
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
          modifier = Modifier.height(260.dp),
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
  onBuyGood: (MarketGood) -> Unit,
  onOpenInventory: () -> Unit,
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
                Text("Buy ${good.cost} • Sell for ${good.sellValue} Coins", color = Color(0xFF86EFAC), fontSize = 11.sp)
              }
              Button(
                onClick = { onBuyGood(good) },
                enabled = coins >= good.cost,
                colors = ButtonDefaults.buttonColors(containerColor = NaijaGold, contentColor = Color(0xFF18181B)),
                shape = RoundedCornerShape(10.dp),
              ) {
                Text("Buy", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
              }
            }
          }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = {
              onDismiss()
              onOpenInventory()
            },
            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color(0xFF052E16)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            Text("Sell Inventory", fontWeight = FontWeight.Bold, fontSize = 11.sp)
          }
          Button(
            onClick = {
              onDismiss()
              onOpenMamaShop()
            },
            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = CrispWhite),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            Text("Mama Shop", fontWeight = FontWeight.Bold, fontSize = 11.sp)
          }
        }
      }
    }
  }
}

@Composable
fun HustleTalkDialog(
  npcName: String,
  line: String,
  coinTip: Int,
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
        Text(text = "\"$line\"", color = CrispWhite, fontSize = 14.sp, lineHeight = 20.sp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = onAcceptQuickTip,
            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color(0xFF052E16)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            Text("Collect +$coinTip Coins", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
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
