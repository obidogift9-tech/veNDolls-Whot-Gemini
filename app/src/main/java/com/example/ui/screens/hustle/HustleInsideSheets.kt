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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CityBuilding
import com.example.model.CityLocationId
import com.example.model.HubStats
import com.example.model.HustleMission
import com.example.model.HustleProperty
import com.example.model.MamaPutMeal
import com.example.model.MarketGood
import com.example.model.NaijaCityWorld
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedWhite
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SuccessGreen

@Composable
fun HustleInsideLocationDialog(
  building: CityBuilding,
  hubStats: HubStats,
  activeMission: HustleMission?,
  onCompleteMission: (HustleMission) -> Unit,
  onEatMeal: (MamaPutMeal) -> Unit,
  onTradeGood: (MarketGood) -> Unit,
  onQuickJob: (title: String, coins: Int, xp: Int, energyCost: Int, slang: String) -> Unit,
  onRest: (healthGain: Int, energyGain: Int, msg: String) -> Unit,
  onBuyProperty: (HustleProperty) -> Unit,
  onUpgradeShop: () -> Unit,
  onClose: () -> Unit,
) {
  val isMissionHere = activeMission?.targetLocation == building.id
  val bonus = hubStats.hustleMissionBonus

  AlertDialog(
    onDismissRequest = onClose,
    containerColor = RoyalPurple,
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp)),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_naija_hustle_1797750235041),
            contentDescription = building.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.25f), RoyalPurpleDeep.copy(alpha = 0.9f))),
              ),
          )
          Column(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(10.dp),
          ) {
            Text(building.title, fontWeight = FontWeight.Black, color = NaijaGold, fontSize = 18.sp)
            Text(building.subtitle, color = CrispWhite, fontSize = 12.sp)
          }
        }
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // Active Mission Highlight Card when at target location
        if (isMissionHere && activeMission != null) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF064E3B),
            border = BorderStroke(1.5.dp, NaijaGold),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text("★ ACTIVE MISSION: ${activeMission.title}", color = NaijaGold, fontWeight = FontWeight.Black, fontSize = 13.sp)
              Text(
                text = "Pay: +${activeMission.coinReward + bonus} coins • +${activeMission.xpReward} XP • Energy -${activeMission.energyCost}",
                color = CrispWhite,
                fontSize = 12.sp,
              )
              Button(
                onClick = { onCompleteMission(activeMission) },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("hustle_complete_mission_button"),
                colors = ButtonDefaults.buttonColors(containerColor = NaijaGold, contentColor = RoyalPurpleDeep),
              ) {
                Icon(Icons.Filled.Work, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("COMPLETE MISSION", fontWeight = FontWeight.Black)
              }
            }
          }
        }

        // Location-specific real life actions
        when (building.id) {
          CityLocationId.MARKET -> {
            Text("BUY & SELL MARKET GOODS", color = NaijaGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            NaijaCityWorld.marketGoods.forEach { good ->
              val profit = good.sellValue - good.cost + (bonus / 3)
              InsideActionCard(
                title = good.name,
                subtitle = "Cost ${good.cost} • Sell profit +$profit coins • Energy -${good.energyCost}",
                buttonLabel = "Flip +$profit",
                enabled = hubStats.coins >= good.cost && hubStats.hustleEnergy >= good.energyCost,
                onClick = { onTradeGood(good) },
              )
            }
          }

          CityLocationId.MAMA_PUT -> {
            Text("HOT FOOD FOR HEALTH & ENERGY", color = NaijaGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            NaijaCityWorld.meals.forEach { meal ->
              InsideActionCard(
                title = meal.name,
                subtitle = "Energy +${meal.energyRestore} • Health +${meal.healthRestore}",
                buttonLabel = "${meal.cost} coins",
                enabled = hubStats.coins >= meal.cost,
                onClick = { onEatMeal(meal) },
              )
            }
          }

          CityLocationId.MOTOR_PARK -> {
            Text("DANFO & OKADA PASSENGER RUNS", color = NaijaGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            InsideActionCard(
              title = "Okada Quick Drop",
              subtitle = "Energy -10 • Earn +${32 + (if (hubStats.hustleBikeOwned) 28 else 0)} coins",
              buttonLabel = "Run Trip",
              enabled = hubStats.hustleEnergy >= 10,
              onClick = {
                val pay = 32 + (if (hubStats.hustleBikeOwned) 28 else 0)
                onQuickJob("Okada Drop", pay, 22, 10, "Hold tight! Passenger drop sharp sharp!")
              },
            )
            InsideActionCard(
              title = "Yellow Danfo Oshodi–Yaba",
              subtitle = "Energy -14 • Earn +${50 + (if (hubStats.hustleDanfoOwned) 45 else 0)} coins",
              buttonLabel = "Drive Run",
              enabled = hubStats.hustleEnergy >= 14,
              onClick = {
                val pay = 50 + (if (hubStats.hustleDanfoOwned) 45 else 0)
                onQuickJob("Danfo Run", pay, 32, 14, "Enter with your change! Full bus!")
              },
            )
            PropertyBuyCard(HustleProperty.BIKE, hubStats, onBuyProperty)
            PropertyBuyCard(HustleProperty.DANFO, hubStats, onBuyProperty)
          }

          CityLocationId.SHOP -> {
            Text(
              text = if (hubStats.hustleShopOwned) "MY SHOP (LEVEL ${hubStats.hustleShopLevel}/5)" else "START YOUR SHOP",
              color = NaijaGold,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
            )
            if (hubStats.hustleShopOwned) {
              val salePay = 36 + hubStats.hustleShopLevel * 18
              InsideActionCard(
                title = "Serve Shop Customers",
                subtitle = "Energy -10 • Earn +$salePay coins",
                buttonLabel = "Sell Now",
                enabled = hubStats.hustleEnergy >= 10,
                onClick = { onQuickJob("Shop Sales", salePay, 26, 10, "Customers love your shop! Alert enter!") },
              )
              if (hubStats.hustleShopLevel < 5) {
                val upCost = 140 + hubStats.hustleShopLevel * 90
                InsideActionCard(
                  title = "Upgrade Shop to Level ${hubStats.hustleShopLevel + 1}",
                  subtitle = "+18 coins/sale & +12 mission bonus!",
                  buttonLabel = "$upCost coins",
                  enabled = hubStats.coins >= upCost,
                  onClick = onUpgradeShop,
                )
              }
            } else {
              PropertyBuyCard(HustleProperty.SHOP, hubStats, onBuyProperty)
            }
          }

          CityLocationId.FUEL_STATION -> {
            Text("FUEL STATION JOBS", color = NaijaGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            InsideActionCard(
              title = "Help Fuel Attendant",
              subtitle = "Energy -10 • Earn +${30 + bonus / 4} coins",
              buttonLabel = "Work Shift",
              enabled = hubStats.hustleEnergy >= 10,
              onClick = { onQuickJob("Fuel Help", 30 + bonus / 4, 24, 10, "Sharp service! Tip enter well!") },
            )
            InsideActionCard(
              title = "Deliver Keg Parcel",
              subtitle = "Energy -12 • Earn +${42 + bonus / 3} coins",
              buttonLabel = "Deliver",
              enabled = hubStats.hustleEnergy >= 12,
              onClick = { onQuickJob("Fuel Delivery", 42 + bonus / 3, 28, 12, "Delivery complete! No dulling!") },
            )
          }

          CityLocationId.HOUSES -> {
            Text("HOME & RIDES", color = NaijaGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            InsideActionCard(
              title = if (hubStats.hustleRoomOwned) "Nap in Your Room" else "Quick Bench Rest",
              subtitle = if (hubStats.hustleRoomOwned) "Free! Refills Health +40 & Energy +65" else "Free! Energy +35",
              buttonLabel = "Rest",
              enabled = true,
              onClick = {
                if (hubStats.hustleRoomOwned) {
                  onRest(40, 65, "Sweet sleep! You fresh again!")
                } else {
                  onRest(12, 35, "Small rest! Back to hustle!")
                }
              },
            )
            PropertyBuyCard(HustleProperty.ROOM, hubStats, onBuyProperty)
            PropertyBuyCard(HustleProperty.CAR, hubStats, onBuyProperty)
          }

          CityLocationId.ESTATE -> {
            Text("LEKKI ESTATE", color = NaijaGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            PropertyBuyCard(HustleProperty.DUPLEX, hubStats, onBuyProperty)
            if (hubStats.hustleHouseOwned) {
              InsideActionCard(
                title = "Relax in Your Duplex",
                subtitle = "Full Health & Energy + Landlord Bonus!",
                buttonLabel = "Enjoy Life",
                enabled = true,
                onClick = { onRest(100, 100, "Big landlord! Life sweet die!") },
              )
            }
          }

          CityLocationId.STREET -> {
            Text("BROAD STREET HUSTLES", color = NaijaGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            InsideActionCard(
              title = "Help Carry Load",
              subtitle = "Energy -10 • Earn +${26 + bonus / 4} coins",
              buttonLabel = "Help Now",
              enabled = hubStats.hustleEnergy >= 10,
              onClick = { onQuickJob("Street Help", 26 + bonus / 4, 20, 10, "God bless you! Small dash enter!") },
            )
            InsideActionCard(
              title = "Quick Street Promo",
              subtitle = "Energy -12 • Earn +${38 + bonus / 3} coins",
              buttonLabel = "Hustle",
              enabled = hubStats.hustleEnergy >= 12,
              onClick = { onQuickJob("Street Promo", 38 + bonus / 3, 25, 12, "Crowd gather! Nice hustle!") },
            )
          }

          CityLocationId.BEACH -> {
            Text("BEACH SIDE CHILL", color = NaijaGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            InsideActionCard(
              title = "Sea Breeze Walk",
              subtitle = "Free! Health +25 & Energy +30",
              buttonLabel = "Relax",
              enabled = true,
              onClick = { onRest(25, 30, "Fresh breeze! Body don cool!") },
            )
            InsideActionCard(
              title = "Guide Beach Visitor",
              subtitle = "Energy -8 • Earn +${34 + bonus / 4} coins",
              buttonLabel = "Guide",
              enabled = hubStats.hustleEnergy >= 8,
              onClick = { onQuickJob("Beach Guide", 34 + bonus / 4, 22, 8, "Tourist tip you well! Enjoy!") },
            )
          }
        }
      }
    },
    confirmButton = {
      OutlinedButton(
        onClick = onClose,
        border = BorderStroke(1.dp, NaijaGold),
      ) {
        Text("Back to City", color = NaijaGold, fontWeight = FontWeight.Bold)
      }
    },
  )
}

@Composable
private fun InsideActionCard(
  title: String,
  subtitle: String,
  buttonLabel: String,
  enabled: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = EmeraldFeltDark,
    border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.35f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(title, color = CrispWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(subtitle, color = MutedWhite, fontSize = 11.sp)
      }
      Spacer(modifier = Modifier.width(8.dp))
      Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.height(48.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = NaijaGold,
          contentColor = RoyalPurpleDeep,
          disabledContainerColor = NaijaGold.copy(alpha = 0.28f),
        ),
      ) {
        Text(buttonLabel, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
      }
    }
  }
}

@Composable
private fun PropertyBuyCard(
  property: HustleProperty,
  hubStats: HubStats,
  onBuyProperty: (HustleProperty) -> Unit,
) {
  val owned = property in hubStats.ownedProperties
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = if (owned) Color(0xFF064E3B) else EmeraldFeltDark,
    border = BorderStroke(1.dp, if (owned) SuccessGreen else NaijaGold.copy(alpha = 0.45f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(property.title, color = CrispWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(property.subtitle, color = NaijaGoldSoft, fontSize = 11.sp)
      }
      Spacer(modifier = Modifier.width(8.dp))
      if (owned) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.CheckCircle, contentDescription = "Owned", tint = SuccessGreen, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("OWNED", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
      } else {
        Button(
          onClick = { onBuyProperty(property) },
          enabled = hubStats.coins >= property.cost,
          modifier = Modifier.height(48.dp),
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = NaijaGold,
            contentColor = RoyalPurpleDeep,
            disabledContainerColor = NaijaGold.copy(alpha = 0.25f),
          ),
        ) {
          Text(
            text = "${property.cost}",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
          )
        }
      }
    }
  }
}
