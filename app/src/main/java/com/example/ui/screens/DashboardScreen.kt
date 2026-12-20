package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ads.HomeBannerAd
import com.example.ads.WhotAdManager
import com.example.ads.findActivity
import com.example.model.PlayerStats
import com.example.ui.components.NaijaFeltBackdrop
import com.example.ui.components.SoundToggleIconButton
import com.example.ui.components.StatBadgeCircle
import com.example.ui.components.VendollsTopBar
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.MutedWhite
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldTint
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleContainer
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SoftWhite

@Composable
fun DashboardScreen(
  stats: PlayerStats,
  soundEnabled: Boolean = true,
  feedbackMessage: String? = null,
  onClearFeedback: () -> Unit = {},
  onToggleSound: () -> Unit = {},
  onRewardCoinsEarned: (Int) -> Unit = {},
  onAdMessage: (String) -> Unit = {},
  onPlayClick: () -> Unit,
  onRulesClick: () -> Unit,
  onLeaderboardClick: () -> Unit,
  onPrivacyClick: () -> Unit,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current

  LaunchedEffect(feedbackMessage) {
    val msg = feedbackMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    onClearFeedback()
  }

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      VendollsTopBar(
        title = stringResource(R.string.app_name),
        actions = {
          SoundToggleIconButton(
            soundEnabled = soundEnabled,
            onToggle = onToggleSound,
          )
        },
      )
    },
    bottomBar = {
      // Banner ad shown ONLY on Home bottom bar so it never covers cards or buttons
      Surface(
        color = RoyalPurpleDeep.copy(alpha = 0.96f),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        HomeBannerAd()
      }
    },
  ) { innerPadding ->
    NaijaFeltBackdrop {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          // Hero Stats & Table Card
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = RoyalPurple,
            border = BorderStroke(1.5.dp, NaijaGold.copy(alpha = 0.45f)),
            shadowElevation = 8.dp,
          ) {
            Column(modifier = Modifier.fillMaxWidth()) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(140.dp)
                  .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.img_table_hero_1796797972692),
                  contentDescription = "Naija Whot Card Table",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .background(
                      Brush.verticalGradient(
                        colors = listOf(
                          RoyalPurpleDeep.copy(alpha = 0.25f),
                          RoyalPurple.copy(alpha = 0.94f),
                        )
                      )
                    )
                )
                Column(
                  modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge,
                    color = NaijaGold,
                    textAlign = TextAlign.Center,
                  )
                  Text(
                    text = stringResource(R.string.tagline),
                    style = MaterialTheme.typography.titleMedium,
                    color = CrispWhite,
                  )
                }
              }

              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = stringResource(R.string.deck_summary),
                  style = MaterialTheme.typography.bodySmall,
                  color = SoftWhite.copy(alpha = 0.85f),
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                  StatBadgeCircle(value = "${stats.wins}", label = "WINS")
                  StatBadgeCircle(value = "${stats.games}", label = "GAMES")
                  StatBadgeCircle(value = "${stats.coins}", label = "COINS")
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NaijaGoldTint)
                    .border(1.dp, NaijaGold.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Filled.Stars,
                    contentDescription = null,
                    tint = NaijaGold,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = stringResource(R.string.fun_mode_note),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = CrispWhite,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Primary Play CTA Button — directly launches vs Computer
          Button(
            onClick = onPlayClick,
            modifier = Modifier
              .fillMaxWidth()
              .height(56.dp)
              .testTag("play_now_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = NaijaGold,
              contentColor = RoyalPurpleDeep,
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.play_now_cta),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Rewarded Ad Button — coins awarded ONLY after earning reward
          OutlinedButton(
            onClick = {
              WhotAdManager.showRewardedForCoins(
                activity = context.findActivity(),
                onRewardEarned = onRewardCoinsEarned,
                onUnavailable = onAdMessage,
              )
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("watch_ad_coins_button"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, NaijaGold),
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = RoyalPurple.copy(alpha = 0.78f),
              contentColor = NaijaGold,
            ),
          ) {
            Icon(
              imageVector = Icons.Filled.OndemandVideo,
              contentDescription = null,
              tint = NaijaGold,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.watch_ad_coins_cta),
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = NaijaGold,
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Navigation menu buttons
          DashboardMenuButton(
            label = stringResource(R.string.rules_title),
            icon = Icons.Filled.MenuBook,
            testTag = "rules_button",
            onClick = onRulesClick,
          )
          Spacer(modifier = Modifier.height(10.dp))
          DashboardMenuButton(
            label = stringResource(R.string.leaderboard_title),
            icon = Icons.Filled.EmojiEvents,
            testTag = "leaderboard_button",
            onClick = onLeaderboardClick,
          )
          Spacer(modifier = Modifier.height(10.dp))
          DashboardMenuButton(
            label = stringResource(R.string.privacy_title),
            icon = Icons.Filled.PrivacyTip,
            testTag = "privacy_button",
            onClick = onPrivacyClick,
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Exact Naija Deck Card
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = CardIvory,
          ) {
            Text(
              text = stringResource(R.string.deck_details),
              style = MaterialTheme.typography.bodySmall,
              color = RoyalPurpleDeep,
              fontWeight = FontWeight.Medium,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(14.dp),
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = stringResource(R.string.company_footer),
            style = MaterialTheme.typography.bodySmall,
            color = MutedWhite,
            textAlign = TextAlign.Center,
          )

          Spacer(modifier = Modifier.height(8.dp))
        }
      }
    }
  }
}

@Composable
private fun DashboardMenuButton(
  label: String,
  icon: ImageVector,
  testTag: String,
  onClick: () -> Unit,
) {
  ElevatedButton(
    onClick = onClick,
    modifier = Modifier
      .fillMaxWidth()
      .height(56.dp)
      .testTag(testTag),
    shape = RoundedCornerShape(14.dp),
    colors = ButtonDefaults.elevatedButtonColors(
      containerColor = CrispWhite,
      contentColor = RoyalPurple,
    ),
    elevation = ButtonDefaults.elevatedButtonElevation(
      defaultElevation = 3.dp,
      pressedElevation = 1.dp,
    ),
    contentPadding = PaddingValues(horizontal = 16.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(RoyalPurpleContainer.copy(alpha = 0.12f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = RoyalPurple,
            modifier = Modifier.size(20.dp),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.titleMedium,
          color = RoyalPurple,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = RoyalPurple.copy(alpha = 0.65f),
      )
    }
  }
}
