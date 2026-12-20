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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Hiking
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.RollerShades
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HairStyle
import com.example.model.HustleAvatarConfig
import com.example.model.HustleCapStyle
import com.example.model.HustleCharacterPreset
import com.example.model.HustleGlassesStyle
import com.example.model.HustleShirtStyle
import com.example.model.HustleShoeColor
import com.example.model.HustleTrouserColor
import com.example.model.SkinTone
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.RoyalPurple

private enum class WardrobeSlot(val label: String, val icon: ImageVector) {
  CAP("Cap", Icons.Default.Face),
  SHIRT("Shirt", Icons.Default.Checkroom),
  TROUSERS("Trousers", Icons.Default.Person),
  SHOES("Shoes", Icons.Default.Hiking),
  HAIR("Hairstyle", Icons.Default.Palette),
  GLASSES("Glasses", Icons.Default.RollerShades),
  SKIN("Skin Tone", Icons.Default.RemoveRedEye),
}

@Composable
fun HustleAvatarCreatorOverlay(
  initialConfig: HustleAvatarConfig,
  coins: Int,
  onSaveAvatar: (HustleAvatarConfig) -> Unit,
  modifier: Modifier = Modifier,
) {
  var config by remember(initialConfig) { mutableStateOf(initialConfig) }
  var selectedSlot by remember { mutableStateOf(WardrobeSlot.SHIRT) }

  Box(modifier = modifier.fillMaxSize()) {
    // Softly blurred warm studio room backdrop inspired by Picture #2 (masks any baked logos/text)
    Image(
      painter = painterResource(id = R.drawable.img_hustle_wardrobe_bg),
      contentDescription = "Wardrobe Studio Backdrop",
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .fillMaxSize()
        .blur(24.dp),
    )
    // Studio lighting veil ensuring zero third-party logos/names show
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colorStops = arrayOf(
              0.0f to Color(0xECDFDAD3),
              0.25f to Color(0xC8D6CFC7),
              0.72f to Color(0xC8C8BFB5),
              1.0f to Color(0xF5B5ACA2),
            )
          )
        )
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Clean veNDolls Header + 4 Character Presets
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "WARDROBE STUDIO",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            color = Color(0xFF18181B),
          )
          Text(
            text = "Pick your Naija character & outfit",
            fontSize = 12.sp,
            color = Color(0xFF44403C),
          )
        }
        Surface(
          color = Color(0xFF18181B),
          shape = RoundedCornerShape(99.dp),
          border = BorderStroke(1.5.dp, NaijaGold),
        ) {
          Text(
            text = "$coins Coins",
            color = NaijaGold,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
          )
        }
      }

      // 4 Character Presets (big, spaced, easy to tap)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        HustleCharacterPreset.entries.forEach { preset ->
          val active = config.preset == preset
          Surface(
            color = if (active) Color(0xFF18181B) else Color.White.copy(alpha = 0.88f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
              width = if (active) 2.5.dp else 1.2.dp,
              color = if (active) NaijaGold else Color(0xFF78716C),
            ),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable {
                config = HustleAvatarConfig(
                  preset = preset,
                  gender = preset.gender,
                  skinTone = preset.defaultSkin,
                  hairStyle = preset.defaultHair,
                  capStyle = preset.defaultCap,
                  shirtStyle = preset.defaultShirt,
                  trouserColor = preset.defaultTrousers,
                  shoeColor = preset.defaultShoes,
                  glassesStyle = preset.defaultGlasses,
                  isConfigured = true,
                )
              },
          ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)) {
              Text(
                text = preset.displayName,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (active) NaijaGold else Color(0xFF18181B),
                maxLines = 1,
              )
              Text(
                text = preset.subtitle,
                fontSize = 10.sp,
                color = if (active) Color(0xFFE5E7EB) else Color(0xFF57534E),
                maxLines = 1,
              )
            }
          }
        }
      }

      // Landscape Wardrobe Stage: Left Slots | Big Character Center | Right Slots
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(216.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Left Column: Cap, Shirt, Trousers, Shoes
        Column(
          modifier = Modifier.width(126.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf(WardrobeSlot.CAP, WardrobeSlot.SHIRT, WardrobeSlot.TROUSERS, WardrobeSlot.SHOES).forEach { slot ->
            WardrobeSlotTile(
              slot = slot,
              valuePreview = slotValueLabel(config, slot),
              selected = selectedSlot == slot,
              onClick = { selectedSlot = slot },
            )
          }
        }

        // Big Center Character Preview
        Box(
          modifier = Modifier
            .weight(1f)
            .height(216.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawHustleCharacterFront(
              cx = size.width * 0.5f,
              feetY = size.height * 0.94f,
              scaleHeight = size.height * 0.90f,
              avatar = config,
              walkPhase = 0f,
              showShadow = true,
            )
          }
        }

        // Right Column: Hairstyle, Glasses, Skin Tone + Profile Badge
        Column(
          modifier = Modifier.width(126.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          listOf(WardrobeSlot.HAIR, WardrobeSlot.GLASSES, WardrobeSlot.SKIN).forEach { slot ->
            WardrobeSlotTile(
              slot = slot,
              valuePreview = slotValueLabel(config, slot),
              selected = selectedSlot == slot,
              onClick = { selectedSlot = slot },
            )
          }
          HustleProfileFacePortrait(
            avatar = config,
            modifier = Modifier.size(48.dp),
          )
        }
      }

      // Big Options Tray + Save & Enter Lagos City CTA
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = Color(0xEE18181B),
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.5.dp, NaijaGold.copy(alpha = 0.65f)),
          modifier = Modifier.weight(1f),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "CHOOSE ${selectedSlot.label.uppercase()}",
              fontSize = 11.sp,
              fontWeight = FontWeight.Black,
              letterSpacing = 0.8.sp,
              color = NaijaGold,
            )
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              when (selectedSlot) {
                WardrobeSlot.CAP -> HustleCapStyle.entries.forEach { cap ->
                  OptionChip(
                    label = cap.label,
                    swatch = if (cap == HustleCapStyle.NONE) null else cap.color,
                    selected = config.capStyle == cap,
                    onClick = { config = config.copy(capStyle = cap) },
                  )
                }
                WardrobeSlot.SHIRT -> HustleShirtStyle.entries.forEach { shirt ->
                  OptionChip(
                    label = shirt.label,
                    swatch = shirt.primary,
                    selected = config.shirtStyle == shirt,
                    onClick = { config = config.copy(shirtStyle = shirt) },
                  )
                }
                WardrobeSlot.TROUSERS -> HustleTrouserColor.entries.forEach { trousers ->
                  OptionChip(
                    label = trousers.label,
                    swatch = trousers.color,
                    selected = config.trouserColor == trousers,
                    onClick = { config = config.copy(trouserColor = trousers) },
                  )
                }
                WardrobeSlot.SHOES -> HustleShoeColor.entries.forEach { shoes ->
                  OptionChip(
                    label = shoes.label,
                    swatch = shoes.color,
                    selected = config.shoeColor == shoes,
                    onClick = { config = config.copy(shoeColor = shoes) },
                  )
                }
                WardrobeSlot.HAIR -> HairStyle.entries.forEach { hair ->
                  OptionChip(
                    label = hair.label,
                    swatch = null,
                    selected = config.hairStyle == hair,
                    onClick = { config = config.copy(hairStyle = hair) },
                  )
                }
                WardrobeSlot.GLASSES -> HustleGlassesStyle.entries.forEach { glasses ->
                  OptionChip(
                    label = glasses.label,
                    swatch = null,
                    selected = config.glassesStyle == glasses,
                    onClick = { config = config.copy(glassesStyle = glasses) },
                  )
                }
                WardrobeSlot.SKIN -> SkinTone.entries.forEach { tone ->
                  OptionChip(
                    label = tone.label,
                    swatch = tone.hex,
                    selected = config.skinTone == tone,
                    onClick = { config = config.copy(skinTone = tone) },
                  )
                }
              }
            }
          }
        }

        Button(
          onClick = { onSaveAvatar(config.copy(isConfigured = true)) },
          colors = ButtonDefaults.buttonColors(
            containerColor = RoyalPurple,
            contentColor = CrispWhite,
          ),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .height(64.dp)
            .testTag("hustle_start_city_button"),
        ) {
          Icon(Icons.Default.Save, contentDescription = null, tint = NaijaGold)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Save & Enter\nLagos City",
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
          )
        }
      }
    }
  }
}

@Composable
private fun WardrobeSlotTile(
  slot: WardrobeSlot,
  valuePreview: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    color = if (selected) Color(0xFF18181B) else Color.White.copy(alpha = 0.88f),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(
      width = if (selected) 2.dp else 1.dp,
      color = if (selected) NaijaGold else Color(0xFF78716C),
    ),
    modifier = Modifier
      .fillMaxWidth()
      .height(48.dp)
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = slot.icon,
        contentDescription = slot.label,
        tint = if (selected) NaijaGold else Color(0xFF27272A),
        modifier = Modifier.size(18.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = slot.label,
          fontSize = 11.sp,
          fontWeight = FontWeight.ExtraBold,
          color = if (selected) CrispWhite else Color(0xFF18181B),
          maxLines = 1,
        )
        Text(
          text = valuePreview,
          fontSize = 9.sp,
          color = if (selected) NaijaGold else Color(0xFF57534E),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun OptionChip(
  label: String,
  swatch: Color?,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    color = if (selected) NaijaGold else Color(0xFF27272A),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, if (selected) Color.White else Color(0xFF52525B)),
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (swatch != null) {
        Box(
          modifier = Modifier
            .size(15.dp)
            .clip(CircleShape)
            .background(swatch)
            .border(1.dp, Color.White, CircleShape)
        )
      }
      Text(
        text = label,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = if (selected) Color(0xFF18181B) else CrispWhite,
      )
      if (selected) {
        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF18181B), modifier = Modifier.size(15.dp))
      }
    }
  }
}

private fun slotValueLabel(config: HustleAvatarConfig, slot: WardrobeSlot): String = when (slot) {
  WardrobeSlot.CAP -> config.capStyle.label
  WardrobeSlot.SHIRT -> config.shirtStyle.label
  WardrobeSlot.TROUSERS -> config.trouserColor.label
  WardrobeSlot.SHOES -> config.shoeColor.label
  WardrobeSlot.HAIR -> config.hairStyle.label
  WardrobeSlot.GLASSES -> config.glassesStyle.label
  WardrobeSlot.SKIN -> config.skinTone.label
}
