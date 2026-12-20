package com.example.ui.screens.hustle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AvatarGender
import com.example.model.HairStyle
import com.example.model.HustleAvatarConfig
import com.example.model.OutfitColor
import com.example.model.SkinTone
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDeep

@Composable
fun HustleAvatarCreatorOverlay(
  initialConfig: HustleAvatarConfig,
  onSaveAndStart: (HustleAvatarConfig) -> Unit,
  modifier: Modifier = Modifier,
) {
  var gender by remember(initialConfig) { mutableStateOf(initialConfig.gender) }
  var skinTone by remember(initialConfig) { mutableStateOf(initialConfig.skinTone) }
  var hairStyle by remember(initialConfig) { mutableStateOf(initialConfig.hairStyle) }
  var outfitColor by remember(initialConfig) { mutableStateOf(initialConfig.outfitColor) }

  val current = HustleAvatarConfig(
    gender = gender,
    skinTone = skinTone,
    hairStyle = hairStyle,
    outfitColor = outfitColor,
    isConfigured = true,
  )

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 560.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Hero Banner with real Lagos hustle artwork
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(128.dp)
          .clip(RoundedCornerShape(18.dp))
          .border(1.5.dp, NaijaGold.copy(alpha = 0.7f), RoundedCornerShape(18.dp)),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_naija_hustle_1797750235041),
          contentDescription = "Naija Hustle Life City",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                listOf(Color.Black.copy(alpha = 0.25f), RoyalPurpleDeep.copy(alpha = 0.88f)),
              ),
            ),
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(14.dp),
        ) {
          Text(
            text = "CREATE YOUR HUSTLER",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = NaijaGold,
          )
          Text(
            text = "Walk the city, run missions & become Naija Millionaire!",
            style = MaterialTheme.typography.bodySmall,
            color = CrispWhite,
          )
        }
      }

      // Live Avatar Preview
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = RoyalPurple,
        border = BorderStroke(1.5.dp, NaijaGold.copy(alpha = 0.45f)),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(
            modifier = Modifier
              .size(116.dp)
              .clip(CircleShape)
              .background(
                Brush.radialGradient(
                  listOf(Color(0xFF34D399).copy(alpha = 0.35f), EmeraldFeltDark),
                ),
              )
              .border(2.dp, NaijaGold, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Canvas(modifier = Modifier.size(96.dp)) {
              drawAvatarPortrait(current)
            }
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "${gender.label} • ${hairStyle.label} • ${outfitColor.label}",
            style = MaterialTheme.typography.labelMedium,
            color = NaijaGoldSoft,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      // Gender Selection
      SelectorCard(title = "CHARACTER") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          AvatarGender.entries.forEach { g ->
            FilterChip(
              selected = gender == g,
              onClick = { gender = g },
              label = { Text(g.label, fontWeight = FontWeight.Bold) },
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("avatar_gender_${g.name.lowercase()}"),
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = NaijaGold,
                selectedLabelColor = RoyalPurpleDeep,
                containerColor = EmeraldFeltDark,
                labelColor = CrispWhite,
              ),
            )
          }
        }
      }

      // Skin Tone
      SelectorCard(title = "SKIN TONE") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SkinTone.entries.forEach { tone ->
            val selected = skinTone == tone
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(tone.hex)
                .border(
                  width = if (selected) 3.dp else 1.5.dp,
                  color = if (selected) NaijaGold else CrispWhite.copy(alpha = 0.45f),
                  shape = CircleShape,
                )
                .clickable { skinTone = tone }
                .testTag("avatar_skin_${tone.name.lowercase()}"),
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                Icon(Icons.Filled.Check, contentDescription = tone.label, tint = NaijaGold, modifier = Modifier.size(20.dp))
              }
            }
          }
        }
      }

      // Hairstyle
      SelectorCard(title = "HAIRSTYLE") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          HairStyle.entries.forEach { style ->
            FilterChip(
              selected = hairStyle == style,
              onClick = { hairStyle = style },
              label = { Text(style.label, fontSize = 11.sp, maxLines = 1, fontWeight = FontWeight.Bold) },
              modifier = Modifier
                .weight(1f)
                .height(48.dp),
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = NaijaGold,
                selectedLabelColor = RoyalPurpleDeep,
                containerColor = EmeraldFeltDark,
                labelColor = CrispWhite,
              ),
            )
          }
        }
      }

      // Outfit Color
      SelectorCard(title = "OUTFIT COLOUR") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          OutfitColor.entries.forEach { outfit ->
            val selected = outfitColor == outfit
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(outfit.hex)
                .border(
                  width = if (selected) 3.dp else 1.5.dp,
                  color = if (selected) NaijaGold else CrispWhite.copy(alpha = 0.5f),
                  shape = CircleShape,
                )
                .clickable { outfitColor = outfit },
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                Icon(
                  Icons.Filled.Check,
                  contentDescription = outfit.label,
                  tint = if (outfit == OutfitColor.GOLD) RoyalPurpleDeep else CrispWhite,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }

      Button(
        onClick = { onSaveAndStart(current) },
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("hustle_start_city_button"),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = NaijaGold,
          contentColor = RoyalPurpleDeep,
        ),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "ENTER NAIJA CITY",
          fontWeight = FontWeight.Black,
          fontSize = 17.sp,
        )
      }
    }
  }
}

@Composable
private fun SelectorCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = RoyalPurple.copy(alpha = 0.92f),
    border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.35f)),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = NaijaGold,
        fontWeight = FontWeight.ExtraBold,
      )
      content()
    }
  }
}

private fun DrawScope.drawAvatarPortrait(config: HustleAvatarConfig) {
  val cx = size.width / 2f
  val cy = size.height / 2f
  val headR = size.minDimension * 0.23f

  // Shoulders / Shirt
  val shoulderW = if (config.gender == AvatarGender.MAN) size.width * 0.62f else size.width * 0.54f
  drawRoundRect(
    color = config.outfitColor.hex,
    topLeft = Offset(cx - shoulderW / 2f, cy + headR * 0.45f),
    size = androidx.compose.ui.geometry.Size(shoulderW, size.height * 0.36f),
    cornerRadius = androidx.compose.ui.geometry.CornerRadius(24f, 24f),
  )
  // Collar accent
  drawCircle(
    color = config.outfitColor.accent,
    radius = headR * 0.42f,
    center = Offset(cx, cy + headR * 0.62f),
  )
  // Neck
  drawRect(
    color = config.skinTone.hex,
    topLeft = Offset(cx - headR * 0.28f, cy + headR * 0.15f),
    size = androidx.compose.ui.geometry.Size(headR * 0.56f, headR * 0.55f),
  )
  // Hair behind for Braids/Locs
  if (config.hairStyle == HairStyle.BRAIDS || config.hairStyle == HairStyle.DREADS) {
    val count = if (config.hairStyle == HairStyle.BRAIDS) 5 else 6
    for (i in 0 until count) {
      val offX = (i - (count - 1) / 2f) * (headR * 0.42f)
      drawLine(
        color = Color(0xFF18181B),
        start = Offset(cx + offX, cy - headR * 0.85f),
        end = Offset(cx + offX * 1.15f, cy + headR * 0.85f),
        strokeWidth = if (config.hairStyle == HairStyle.DREADS) 9f else 7f,
      )
    }
  }
  // Head
  drawCircle(
    color = config.skinTone.hex,
    radius = headR,
    center = Offset(cx, cy - headR * 0.25f),
  )
  // Hair top
  val hairColor = Color(0xFF18181B)
  when (config.hairStyle) {
    HairStyle.LOW_CUT -> {
      drawArc(
        color = hairColor,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - headR, cy - headR * 1.28f),
        size = androidx.compose.ui.geometry.Size(headR * 2f, headR * 1.3f),
      )
    }
    HairStyle.AFRO -> {
      drawCircle(color = hairColor, radius = headR * 1.18f, center = Offset(cx, cy - headR * 0.72f))
      // Redraw face lower so afro frames nicely
      drawCircle(color = config.skinTone.hex, radius = headR * 0.92f, center = Offset(cx, cy - headR * 0.2f))
    }
    HairStyle.BRAIDS, HairStyle.DREADS -> {
      drawArc(
        color = hairColor,
        startAngle = 175f,
        sweepAngle = 190f,
        useCenter = true,
        topLeft = Offset(cx - headR * 1.05f, cy - headR * 1.32f),
        size = androidx.compose.ui.geometry.Size(headR * 2.1f, headR * 1.25f),
      )
    }
  }
  // Eyes & smile
  drawCircle(color = Color(0xFF111827), radius = 4.5f, center = Offset(cx - headR * 0.34f, cy - headR * 0.30f))
  drawCircle(color = Color(0xFF111827), radius = 4.5f, center = Offset(cx + headR * 0.34f, cy - headR * 0.30f))
  drawArc(
    color = CrispWhite,
    startAngle = 15f,
    sweepAngle = 150f,
    useCenter = false,
    topLeft = Offset(cx - headR * 0.32f, cy - headR * 0.12f),
    size = androidx.compose.ui.geometry.Size(headR * 0.64f, headR * 0.38f),
    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f),
  )
}
