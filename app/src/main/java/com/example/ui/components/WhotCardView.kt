package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.WhotCard
import com.example.model.WhotShape
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CardIvoryDisabled
import com.example.ui.theme.CardSuitInk
import com.example.ui.theme.CardWhotCrimson
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldFelt
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.EmeraldFeltLight
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldRich
import com.example.ui.theme.NaijaGoldSoft
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleContainer
import com.example.ui.theme.RoyalPurpleDeep
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun NaijaFeltBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.radialGradient(
          colors = listOf(EmeraldFeltLight, EmeraldFelt, EmeraldFeltDark),
          radius = 1400f,
        )
      )
  ) {
    content()
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendollsTopBar(
  title: String,
  onBackClick: (() -> Unit)? = null,
  actions: @Composable () -> Unit = {},
) {
  CenterAlignedTopAppBar(
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = CrispWhite,
        maxLines = 1,
      )
    },
    navigationIcon = {
      if (onBackClick != null) {
        IconButton(
          onClick = onBackClick,
          modifier = Modifier.testTag("top_bar_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.back_content_desc),
            tint = NaijaGold,
          )
        }
      }
    },
    actions = { actions() },
    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
      containerColor = RoyalPurple,
      titleContentColor = CrispWhite,
    ),
  )
}

@Composable
fun SoundToggleIconButton(
  soundEnabled: Boolean,
  onToggle: () -> Unit,
  modifier: Modifier = Modifier,
) {
  IconButton(
    onClick = onToggle,
    modifier = modifier.testTag("sound_toggle_button"),
  ) {
    Icon(
      imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
      contentDescription = if (soundEnabled) "Sound On" else "Sound Off",
      tint = if (soundEnabled) NaijaGold else CrispWhite.copy(alpha = 0.65f),
    )
  }
}

@Composable
fun LogoutIconButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  IconButton(
    onClick = onClick,
    modifier = modifier,
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.Logout,
      contentDescription = "Logout",
      tint = NaijaGold,
    )
  }
}

@Composable
fun WhotShapeGlyph(
  shape: WhotShape,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    drawWhotShape(shape = shape, color = color)
  }
}

private fun DrawScope.drawWhotShape(shape: WhotShape, color: Color) {
  val w = size.width
  val h = size.height
  val cx = w / 2f
  val cy = h / 2f
  val r = min(w, h) * 0.44f

  when (shape) {
    WhotShape.CIRCLE -> {
      drawCircle(color = color, radius = r, center = Offset(cx, cy))
    }

    WhotShape.TRIANGLE -> {
      val path = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r * 0.92f, cy + r * 0.8f)
        lineTo(cx - r * 0.92f, cy + r * 0.8f)
        close()
      }
      drawPath(path = path, color = color)
    }

    WhotShape.CROSS -> {
      val armThickness = r * 0.54f
      val armLength = r * 1.92f
      drawRoundRect(
        color = color,
        topLeft = Offset(cx - armThickness / 2f, cy - armLength / 2f),
        size = Size(armThickness, armLength),
        cornerRadius = CornerRadius(armThickness * 0.16f, armThickness * 0.16f),
      )
      drawRoundRect(
        color = color,
        topLeft = Offset(cx - armLength / 2f, cy - armThickness / 2f),
        size = Size(armLength, armThickness),
        cornerRadius = CornerRadius(armThickness * 0.16f, armThickness * 0.16f),
      )
    }

    WhotShape.STAR -> {
      val outerR = r * 1.04f
      val innerR = r * 0.44f
      val path = Path()
      for (i in 0 until 10) {
        val angle = (-PI / 2.0) + i * (PI / 5.0)
        val radius = if (i % 2 == 0) outerR else innerR
        val x = cx + (cos(angle) * radius).toFloat()
        val y = cy + (sin(angle) * radius).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
      }
      path.close()
      drawPath(path = path, color = color)
    }

    WhotShape.SQUARE -> {
      val side = r * 1.66f
      drawRoundRect(
        color = color,
        topLeft = Offset(cx - side / 2f, cy - side / 2f),
        size = Size(side, side),
        cornerRadius = CornerRadius(side * 0.12f, side * 0.12f),
      )
    }

    WhotShape.WHOT -> {
      val crownPath = Path().apply {
        moveTo(cx - r * 0.88f, cy + r * 0.52f)
        lineTo(cx - r * 0.96f, cy - r * 0.45f)
        lineTo(cx - r * 0.42f, cy + r * 0.05f)
        lineTo(cx, cy - r * 0.72f)
        lineTo(cx + r * 0.42f, cy + r * 0.05f)
        lineTo(cx + r * 0.96f, cy - r * 0.45f)
        lineTo(cx + r * 0.88f, cy + r * 0.52f)
        close()
      }
      drawPath(path = crownPath, color = color)
      drawRoundRect(
        color = color,
        topLeft = Offset(cx - r * 0.88f, cy + r * 0.62f),
        size = Size(r * 1.76f, r * 0.24f),
        cornerRadius = CornerRadius(r * 0.08f, r * 0.08f),
      )
    }
  }
}

@Composable
fun WhotPlayingCard(
  card: WhotCard,
  playable: Boolean = true,
  highlighted: Boolean = false,
  width: Dp = 94.dp,
  height: Dp = 132.dp,
  onClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val elevation by animateDpAsState(
    targetValue = if (highlighted) 10.dp else if (playable) 5.dp else 1.dp,
    animationSpec = spring(),
    label = "cardElevation",
  )
  val liftOffset by animateDpAsState(
    targetValue = if (highlighted) (-6).dp else 0.dp,
    animationSpec = spring(),
    label = "cardLift",
  )
  val cardBg = if (playable) CardIvory else CardIvoryDisabled
  val suitColor = if (card.number == 20) CardWhotCrimson else CardSuitInk
  val borderColor = when {
    highlighted -> NaijaGold
    playable -> NaijaGoldRich.copy(alpha = 0.75f)
    else -> Color.Gray.copy(alpha = 0.55f)
  }
  val numberTextSize: TextUnit = if (width >= 90.dp) 18.sp else 14.sp
  val miniGlyphSize: Dp = if (width >= 90.dp) 13.dp else 10.dp
  val centerGlyphSize: Dp = if (width >= 90.dp) 42.dp else 32.dp

  Surface(
    modifier = modifier
      .offset(y = liftOffset)
      .width(width)
      .height(height)
      .shadow(elevation, RoundedCornerShape(14.dp))
      .clip(RoundedCornerShape(14.dp))
      .then(
        if (onClick != null) {
          Modifier.clickable(onClick = onClick)
        } else {
          Modifier
        }
      )
      .semantics { contentDescription = card.label },
    shape = RoundedCornerShape(14.dp),
    color = cardBg,
    border = BorderStroke(if (highlighted) 2.5.dp else 1.5.dp, borderColor),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(7.dp),
    ) {
      // Top-left corner index
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.align(Alignment.TopStart),
      ) {
        Text(
          text = card.number.toString(),
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = numberTextSize,
          color = suitColor,
          lineHeight = numberTextSize,
        )
        Spacer(modifier = Modifier.height(2.dp))
        WhotShapeGlyph(
          shape = card.shape,
          color = suitColor,
          modifier = Modifier.size(miniGlyphSize),
        )
      }

      // Center emblem
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.align(Alignment.Center),
      ) {
        WhotShapeGlyph(
          shape = card.shape,
          color = suitColor,
          modifier = Modifier.size(centerGlyphSize),
        )
        if (card.number == 20) {
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = "WHOT",
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (width >= 90.dp) 11.sp else 9.sp,
            color = suitColor,
            letterSpacing = 0.8.sp,
          )
        } else if (card.isSpecial) {
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = specialTagFor(card.number),
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            color = suitColor.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
            maxLines = 1,
          )
        }
      }

      // Bottom-right corner index
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.align(Alignment.BottomEnd),
      ) {
        WhotShapeGlyph(
          shape = card.shape,
          color = suitColor,
          modifier = Modifier.size(miniGlyphSize),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = card.number.toString(),
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = numberTextSize,
          color = suitColor,
          lineHeight = numberTextSize,
        )
      }
    }
  }
}

@Composable
fun WhotCardBack(
  width: Dp = 54.dp,
  height: Dp = 76.dp,
  badgeText: String? = null,
  onClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .width(width)
      .height(height)
      .shadow(4.dp, RoundedCornerShape(10.dp))
      .clip(RoundedCornerShape(10.dp))
      .then(
        if (onClick != null) {
          Modifier.clickable(onClick = onClick)
        } else {
          Modifier
        }
      ),
    shape = RoundedCornerShape(10.dp),
    color = RoyalPurple,
    border = BorderStroke(1.5.dp, NaijaGold.copy(alpha = 0.85f)),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.linearGradient(
            colors = listOf(RoyalPurpleContainer, RoyalPurpleDeep),
          )
        )
        .padding(4.dp),
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawRoundRect(
          color = NaijaGold.copy(alpha = 0.38f),
          cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
          style = Stroke(width = 1.dp.toPx()),
        )
      }
      Column(
        modifier = Modifier.align(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = badgeText ?: "WHOT",
          fontFamily = OutfitFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = if (width >= 76.dp) 13.sp else 9.sp,
          color = NaijaGold,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "veNDolls",
          fontFamily = OutfitFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = if (width >= 76.dp) 9.sp else 7.sp,
          color = CrispWhite.copy(alpha = 0.85f),
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
fun StatBadgeCircle(
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier = Modifier
        .size(66.dp)
        .clip(CircleShape)
        .background(
          Brush.verticalGradient(
            colors = listOf(NaijaGoldSoft, NaijaGold),
          )
        )
        .border(2.dp, CrispWhite.copy(alpha = 0.35f), CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = value,
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = if (value.length > 5) 11.sp else 14.sp,
        color = RoyalPurpleDeep,
        maxLines = 1,
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = CrispWhite,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
fun BrandDividerPill(
  text: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(RoyalPurpleContainer.copy(alpha = 0.7f))
      .border(1.dp, NaijaGold.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
      .padding(horizontal = 14.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.bodySmall,
      color = NaijaGoldSoft,
      textAlign = TextAlign.Center,
    )
  }
}

private fun specialTagFor(number: Int): String = when (number) {
  1 -> "HOLD ON"
  2 -> "PICK 2"
  5 -> "PICK 3"
  8 -> "SUSPEND"
  14 -> "MARKET"
  else -> ""
}
