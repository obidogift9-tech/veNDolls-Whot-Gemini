package com.example.ui.screens.hustle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HubStats
import com.example.model.HustleVehicleCategory
import com.example.model.HustleVehicleColor
import com.example.model.HustleVehicleId
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.SuccessGreen

@Composable
fun HustleVehicleShowroomScreen(
  hubStats: HubStats,
  onBuyOrSelect: (HustleVehicleId, HustleVehicleColor) -> Unit,
  onCarryPassenger: (HustleVehicleId) -> Unit,
  onDriveInCity: (HustleVehicleId, HustleVehicleColor) -> Unit,
  modifier: Modifier = Modifier,
) {
  var category by remember { mutableStateOf(HustleVehicleCategory.ALL) }
  var selectedVehicle by remember {
    mutableStateOf(hubStats.activeVehicle ?: HustleVehicleId.DANFO)
  }
  var selectedColor by remember(selectedVehicle) {
    mutableStateOf(
      if (hubStats.activeVehicle == selectedVehicle) hubStats.activeVehicleColor
      else selectedVehicle.defaultColor
    )
  }

  val filteredVehicles = remember(category) {
    if (category == HustleVehicleCategory.ALL) HustleVehicleId.entries
    else HustleVehicleId.entries.filter { it.category == category }
  }
  val isOwned = selectedVehicle in hubStats.ownedVehicleIds
  val canAfford = hubStats.coins >= selectedVehicle.cost

  Box(modifier = modifier.fillMaxSize()) {
    // Real checkered showroom floor & garage ceiling lights backdrop (Picture #3!)
    Image(
      painter = painterResource(id = R.drawable.img_hustle_showroom_bg),
      contentDescription = "Lagos Motors Showroom Backdrop",
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    // Dark side panels veil + clean top/bottom scrim masking third-party text & logos completely
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.horizontalGradient(
            colorStops = arrayOf(
              0.0f to Color(0xF6080D16),
              0.27f to Color(0xE8080D16),
              0.36f to Color(0x22080D16),
              0.66f to Color(0x22080D16),
              0.74f to Color(0xEC080D16),
              1.0f to Color(0xF6080D16),
            )
          )
        )
    )
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colorStops = arrayOf(
              0.0f to Color(0xE6080D16),
              0.16f to Color.Transparent,
              0.84f to Color.Transparent,
              1.0f to Color(0xD8080D16),
            )
          )
        )
    )

    // Wide 3-Column Landscape Showroom Layout: List Left | Big Vehicle Center | Stats+Color+Buy Right
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // LEFT PANEL: Brand Title + ALL/BIKE/CAR + Vehicle List
      Surface(
        color = Color(0xEC0B1120),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.2.dp, Color(0xFF38BDF8).copy(alpha = 0.55f)),
        modifier = Modifier
          .width(210.dp)
          .fillMaxHeight(),
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "LAGOS MOTORS",
            color = Color(0xFF38BDF8),
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            HustleVehicleCategory.entries.forEach { cat ->
              val active = category == cat
              Surface(
                color = if (active) Color(0xFF0284C7) else Color(0xFF1E293B),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .clickable {
                    category = cat
                    if (selectedVehicle.category != cat && cat != HustleVehicleCategory.ALL) {
                      selectedVehicle = HustleVehicleId.entries.first { it.category == cat }
                    }
                  },
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 7.dp)) {
                  Text(cat.label, color = CrispWhite, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
              }
            }
          }
          Column(
            modifier = Modifier
              .weight(1f)
              .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            filteredVehicles.forEach { v ->
              val selected = v == selectedVehicle
              val owned = v in hubStats.ownedVehicleIds
              Surface(
                color = if (selected) Color(0xFF0C4A6E) else Color(0xFF111827),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(if (selected) 1.8.dp else 1.dp, if (selected) Color(0xFF38BDF8) else Color(0xFF334155)),
                modifier = Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clickable { selectedVehicle = v },
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = v.displayName,
                    color = CrispWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  Text(
                    text = if (owned) "OWNED" else "${v.cost}",
                    color = if (owned) SuccessGreen else NaijaGold,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                  )
                }
              }
            }
          }
        }
      }

      // CENTER STAGE: Big Vehicle on Checkered Showroom Floor
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      ) {
        Surface(
          color = Color(0xCC09090B),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.6f)),
          modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 4.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = selectedVehicle.displayName.uppercase(),
              color = CrispWhite,
              fontSize = 14.sp,
              fontWeight = FontWeight.Black,
            )
            if (isOwned) {
              Icon(Icons.Default.CheckCircle, contentDescription = "Owned", tint = SuccessGreen, modifier = Modifier.size(16.dp))
            }
          }
        }

        // Soft center floor spotlight plate covering original center car cleanly
        Canvas(
          modifier = Modifier
            .fillMaxSize()
            .padding(top = 40.dp, bottom = 10.dp),
        ) {
          drawOval(
            brush = Brush.radialGradient(
              listOf(Color(0xEE0F172A), Color(0xCC0F172A), Color.Transparent)
            ),
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.02f, size.height * 0.25f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.96f, size.height * 0.72f),
          )
          drawHustleVehicleShowroom(
            cx = size.width * 0.5f,
            groundY = size.height * 0.80f,
            width = minOf(size.width * 0.92f, size.height * 1.38f),
            vehicle = selectedVehicle,
            paintColor = selectedColor,
          )
        }
      }

      // RIGHT PANEL: Coins + Stats + Color Swatches + Big Buy / Drive / Carry Passenger
      Surface(
        color = Color(0xEE0B1120),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.2.dp, NaijaGold.copy(alpha = 0.6f)),
        modifier = Modifier
          .width(220.dp)
          .fillMaxHeight(),
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(11.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("PRICE", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(
              text = "${selectedVehicle.cost} Coins",
              color = NaijaGold,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 14.sp,
              fontWeight = FontWeight.Black,
            )
          }
          Text(
            text = "My Balance: ${hubStats.coins} Coins",
            color = Color(0xFFCBD5E1),
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
          )

          VehicleStatRow("Max Speed", selectedVehicle.maxSpeedStat)
          VehicleStatRow("Handling", selectedVehicle.handlingStat)
          VehicleStatRow("Braking", selectedVehicle.brakingStat)
          Text(
            text = "Seats: ${selectedVehicle.seats} • Ride pay: +${selectedVehicle.passengerPay} Coins",
            color = Color(0xFFBAE6FD),
            fontSize = 10.sp,
          )

          Text("PAINT COLOR", color = Color(0xFF38BDF8), fontSize = 10.sp, fontWeight = FontWeight.Black)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            HustleVehicleColor.entries.forEach { paint ->
              val active = selectedColor == paint
              Box(
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .size(28.dp)
                  .clip(CircleShape)
                  .background(paint.hex)
                  .border(
                    width = if (active) 3.dp else 1.dp,
                    color = if (active) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.65f),
                    shape = CircleShape,
                  )
                  .clickable { selectedColor = paint },
              )
            }
          }

          Spacer(modifier = Modifier.weight(1f))

          if (isOwned) {
            Button(
              onClick = { onDriveInCity(selectedVehicle, selectedColor) },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7), contentColor = CrispWhite),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            ) {
              Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("DRIVE IN CITY", fontSize = 12.sp, fontWeight = FontWeight.Black)
            }
            Button(
              onClick = { onCarryPassenger(selectedVehicle) },
              colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color(0xFF052E16)),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            ) {
              Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("CARRY PAX +${selectedVehicle.passengerPay}", fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
          } else {
            Button(
              onClick = { onBuyOrSelect(selectedVehicle, selectedColor) },
              enabled = canAfford,
              colors = ButtonDefaults.buttonColors(containerColor = NaijaGold, contentColor = Color(0xFF18181B)),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            ) {
              Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (canAfford) "BUY • ${selectedVehicle.cost}" else "NEED ${selectedVehicle.cost}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun VehicleStatRow(label: String, value: Float) {
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(label, color = Color(0xFF94A3B8), fontSize = 10.sp)
      Text("${(value * 100).toInt()}", color = CrispWhite, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp)
    }
    LinearProgressIndicator(
      progress = { value.coerceIn(0f, 1f) },
      color = Color(0xFF38BDF8),
      trackColor = Color(0xFF1E293B),
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp)
        .clip(RoundedCornerShape(99.dp)),
    )
  }
}
