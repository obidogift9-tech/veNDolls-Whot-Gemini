package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SoftWhite
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
  onFinished: () -> Unit,
) {
  val alpha = remember { Animatable(0f) }
  var hasNavigated by remember { mutableStateOf(false) }

  fun navigateOnce() {
    if (!hasNavigated) {
      hasNavigated = true
      onFinished()
    }
  }

  LaunchedEffect(Unit) {
    alpha.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 420),
    )
    delay(1200L)
    navigateOnce()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(RoyalPurpleDeep)
      .clickable { navigateOnce() }
      .testTag("splash_screen"),
  ) {
    // Full-screen cover artwork
    Image(
      painter = painterResource(id = R.drawable.whot_launcher_emblem_1796797971699),
      contentDescription = stringResource(R.string.app_name),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    // Subtle dark gradient scrim so bottom title/tagline are crisp and legible
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color.Black.copy(alpha = 0.18f),
              Color.Transparent,
              RoyalPurpleDeep.copy(alpha = 0.86f),
              RoyalPurpleDeep.copy(alpha = 0.96f),
            )
          )
        )
    )

    Column(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 24.dp, vertical = 32.dp)
        .alpha(alpha.value),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Bottom,
    ) {
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.displayLarge,
        color = NaijaGold,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.tagline),
        style = MaterialTheme.typography.titleLarge,
        color = CrispWhite,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = stringResource(R.string.company_name),
        style = MaterialTheme.typography.labelMedium,
        color = SoftWhite.copy(alpha = 0.82f),
        letterSpacing = 1.4.sp,
        textAlign = TextAlign.Center,
      )
    }
  }
}
