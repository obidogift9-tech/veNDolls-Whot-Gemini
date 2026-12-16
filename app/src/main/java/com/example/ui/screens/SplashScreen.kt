package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SoftWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
  canProceed: Boolean = true,
  onFinished: () -> Unit,
) {
  val scale = remember { Animatable(0.85f) }
  val alpha = remember { Animatable(0f) }
  var hasNavigated by remember { mutableStateOf(false) }
  var animDone by remember { mutableStateOf(false) }

  fun navigateOnce() {
    if (!hasNavigated && canProceed) {
      hasNavigated = true
      onFinished()
    }
  }

  LaunchedEffect(Unit) {
    launch {
      scale.animateTo(
        targetValue = 1f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessLow,
        ),
      )
    }
    launch {
      alpha.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 350),
      )
    }
    delay(1100L)
    animDone = true
    navigateOnce()
  }

  LaunchedEffect(canProceed, animDone) {
    if (canProceed && animDone) {
      navigateOnce()
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(RoyalPurpleDeep, RoyalPurple, RoyalPurpleDeep),
        )
      )
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .clickable { navigateOnce() }
      .testTag("splash_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier
        .padding(24.dp)
        .scale(scale.value)
        .alpha(alpha.value),
    ) {
      Image(
        painter = painterResource(id = R.drawable.whot_launcher_emblem_1796797971699),
        contentDescription = stringResource(R.string.app_name),
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .size(176.dp)
          .clip(RoundedCornerShape(28.dp))
          .border(2.5.dp, NaijaGold.copy(alpha = 0.7f), RoundedCornerShape(28.dp)),
      )
      Spacer(modifier = Modifier.height(24.dp))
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
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = stringResource(R.string.company_name),
        style = MaterialTheme.typography.labelMedium,
        color = SoftWhite.copy(alpha = 0.78f),
        letterSpacing = 1.4.sp,
        textAlign = TextAlign.Center,
      )
    }
  }
}
