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
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clipToBounds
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ads.HomeBannerAd
import com.example.ads.WhotAdManager
import com.example.ads.findActivity
import com.example.model.DailyChallenge
import com.example.model.GameId
import com.example.model.HubStats
import com.example.model.HustleContent
import com.example.ui.components.NaijaFeltBackdrop
import com.example.ui.components.SoundToggleIconButton
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedWhite
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldRich
import com.example.ui.theme.NaijaGoldSoft
import com.example.ui.theme.NaijaGoldTint
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleContainer
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SuccessGreen
import com.example.util.ShareScoreHelper

@Composable
fun DashboardScreen(
  hubStats: HubStats,
  dailyChallenges: List<DailyChallenge>,
  soundEnabled: Boolean = true,
  feedbackMessage: String? = null,
  onClearFeedback: () -> Unit = {},
  onToggleSound: () -> Unit = {},
  onRewardCoinsEarned: (Int) -> Unit = {},
  onAdMessage: (String) -> Unit = {},
  onOpenGame: (GameId) -> Unit,
  onRulesClick: () -> Unit,
  onLeaderboardClick: () -> Unit,
  onPrivacyClick: () -> Unit,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val listState = rememberLazyListState()
  val context = LocalContext.current

  LaunchedEffect(feedbackMessage) {
    val msg = feedbackMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    onClearFeedback()
  }

  NaijaFeltBackdrop {
    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        // Banner ad anchored strictly at bottom edge — never covering cards or PLAY buttons
        Surface(
          color = RoyalPurpleDeep.copy(alpha = 0.98f),
          tonalElevation = 0.dp,
          modifier = Modifier
            .fillMaxWidth()
            .clipToBounds(),
        ) {
          HomeBannerAd()
        }
      },
    ) { innerPadding ->
      LazyColumn(
        state = listState,
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .consumeWindowInsets(innerPadding)
          .testTag("home_scroll_list"),
        contentPadding = PaddingValues(
          start = 14.dp,
          end = 14.dp,
          top = 12.dp,
          bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Big veNDolls Hero Header
        item(key = "hero_header") {
          Surface(
            modifier = Modifier
              .widthIn(max = 620.dp)
              .fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = RoyalPurple,
            border = BorderStroke(1.5.dp, NaijaGold.copy(alpha = 0.55f)),
            shadowElevation = 8.dp,
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(RoyalPurpleContainer, RoyalPurple, RoyalPurpleDeep),
                  )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Image(
                    painter = painterResource(id = R.drawable.whot_launcher_emblem_1796797971699),
                    contentDescription = stringResource(R.string.hub_brand),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                      .size(44.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .border(1.5.dp, NaijaGold, RoundedCornerShape(12.dp)),
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = NaijaGoldTint,
                    border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.45f)),
                  ) {
                    Text(
                      text = "5 NAIJA GAMES",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.ExtraBold,
                      color = NaijaGold,
                      letterSpacing = 1.sp,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                  }
                }
                SoundToggleIconButton(
                  soundEnabled = soundEnabled,
                  onToggle = onToggleSound,
                )
              }

              Spacer(modifier = Modifier.height(6.dp))

              Text(
                text = stringResource(R.string.hub_brand),
                fontSize = 42.sp,
                lineHeight = 46.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp,
                color = NaijaGold,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("vendolls_big_brand"),
              )
              Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.titleSmall,
                color = SoftWhite,
                textAlign = TextAlign.Center,
              )

              Spacer(modifier = Modifier.height(12.dp))

              // Compact Virtual Coin & Record Strip
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                HubStatPill(
                  value = "${hubStats.coins}",
                  label = "COINS",
                  icon = Icons.Filled.Stars,
                  modifier = Modifier.weight(1f),
                )
                HubStatPill(
                  value = "${hubStats.wins}",
                  label = "WINS",
                  icon = Icons.Filled.EmojiEvents,
                  modifier = Modifier.weight(1f),
                )
                HubStatPill(
                  value = "${hubStats.games}",
                  label = "PLAYED",
                  icon = Icons.Filled.Whatshot,
                  modifier = Modifier.weight(1f),
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              // Watch Ad + Share Row
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = {
                    WhotAdManager.showRewardedForCoins(
                      activity = context.findActivity(),
                      onRewardEarned = onRewardCoinsEarned,
                      onUnavailable = onAdMessage,
                    )
                  },
                  modifier = Modifier
                    .weight(1.25f)
                    .height(48.dp)
                    .testTag("watch_ad_coins_button"),
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(
                    containerColor = NaijaGold,
                    contentColor = RoyalPurpleDeep,
                  ),
                  contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.OndemandVideo,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = stringResource(R.string.watch_ad_coins_cta),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                  )
                }

                OutlinedButton(
                  onClick = {
                    ShareScoreHelper.shareScore(
                      context = context,
                      gameName = "5 Naija Games Hub",
                      scoreSummary = "Wins: ${hubStats.wins} | Whot: ${hubStats.whotWins} | Hustle Lv.${hubStats.hustleLevel} | Bus Best: ${hubStats.busBestScore} | Penalty Best: ${hubStats.penaltyBestGoals}/5 | Ludo Wins: ${hubStats.ludoWins}",
                      totalCoins = hubStats.coins,
                    )
                  },
                  modifier = Modifier
                    .weight(0.95f)
                    .height(48.dp)
                    .testTag("home_share_score_button"),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.2.dp, NaijaGold.copy(alpha = 0.7f)),
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = CrispWhite),
                  contentPadding = PaddingValues(horizontal = 8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = "Share My Score",
                    tint = NaijaGold,
                    modifier = Modifier.size(17.dp),
                  )
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(
                    text = "Share",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }

        // Daily Challenge Card
        item(key = "daily_challenge") {
          Box(
            modifier = Modifier
              .widthIn(max = 620.dp)
              .fillMaxWidth(),
          ) {
            DailyChallengeCard(
              challenges = dailyChallenges,
              onChallengeClick = onOpenGame,
            )
          }
        }

        // Section Label
        item(key = "pick_game_header") {
          Row(
            modifier = Modifier
              .widthIn(max = 620.dp)
              .fillMaxWidth()
              .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "PICK YOUR GAME",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = NaijaGold,
              letterSpacing = 1.sp,
            )
            Text(
              text = "Virtual Coins Only",
              style = MaterialTheme.typography.labelSmall,
              color = MutedWhite,
            )
          }
        }

        // 1. Whot (64 Cards)
        item(key = "game_whot") {
          GameMenuCard(
            numberLabel = "1",
            title = "Whot",
            subtitle = "Real Naija 64 cards vs Computer • Voice & Finish Count",
            badgeText = "${hubStats.whotWins} Wins",
            imageRes = R.drawable.img_table_hero_1796797972692,
            accentColor = NaijaGold,
            testTag = "game_card_whot",
            onPlayClick = { onOpenGame(GameId.WHOT) },
          )
        }

        // 2. Naija Hustle Life
        item(key = "game_hustle") {
          GameMenuCard(
            numberLabel = "2",
            title = "Naija Hustle Life",
            subtitle = "Tap hustle, make choices, buy shop, bike, car & house!",
            badgeText = "Lv.${hubStats.hustleLevel} • ${HustleContent.titleForLevel(hubStats.hustleLevel)}",
            imageRes = R.drawable.img_naija_hustle_1797750235041,
            accentColor = Color(0xFFFFA726),
            testTag = "game_card_hustle",
            onPlayClick = { onOpenGame(GameId.HUSTLE) },
          )
        }

        // 3. Naija Bus Run
        item(key = "game_bus_run") {
          GameMenuCard(
            numberLabel = "3",
            title = "Naija Bus Run",
            subtitle = "Drive Danfo, dodge okada & cars, grab passengers & coins!",
            badgeText = "Best: ${hubStats.busBestScore}",
            imageRes = R.drawable.img_naija_bus_run_1797750235830,
            accentColor = Color(0xFFFACC15),
            testTag = "game_card_bus_run",
            onPlayClick = { onOpenGame(GameId.BUS_RUN) },
          )
        }

        // 4. Penalty Football
        item(key = "game_penalty") {
          GameMenuCard(
            numberLabel = "4",
            title = "Penalty Football",
            subtitle = "Pick your corner, beat the diving keeper • 5 kicks per round",
            badgeText = "Best: ${hubStats.penaltyBestGoals}/5",
            imageRes = R.drawable.img_penalty_football_1797750249570,
            accentColor = SuccessGreen,
            testTag = "game_card_penalty",
            onPlayClick = { onOpenGame(GameId.PENALTY) },
          )
        }

        // 5. Naija Ludo
        item(key = "game_ludo") {
          GameMenuCard(
            numberLabel = "5",
            title = "Naija Ludo",
            subtitle = "Roll dice, capture rival tokens & race home vs Computer!",
            badgeText = "${hubStats.ludoWins} Wins",
            imageRes = R.drawable.img_naija_ludo_1797750233715,
            accentColor = Color(0xFFFB7185),
            testTag = "game_card_ludo",
            onPlayClick = { onOpenGame(GameId.LUDO) },
          )
        }

        // Quick Bottom Navigation Chips (Leaderboard / Rules / Privacy)
        item(key = "quick_hub_links") {
          Row(
            modifier = Modifier
              .widthIn(max = 620.dp)
              .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            QuickHubPillButton(
              label = "Leaderboard",
              icon = Icons.Filled.EmojiEvents,
              testTag = "leaderboard_button",
              modifier = Modifier.weight(1f),
              onClick = onLeaderboardClick,
            )
            QuickHubPillButton(
              label = "Rules",
              icon = Icons.Filled.MenuBook,
              testTag = "rules_button",
              modifier = Modifier.weight(1f),
              onClick = onRulesClick,
            )
            QuickHubPillButton(
              label = "Privacy",
              icon = Icons.Filled.PrivacyTip,
              testTag = "privacy_button",
              modifier = Modifier.weight(1f),
              onClick = onPrivacyClick,
            )
          }
        }

        item(key = "fun_mode_footer") {
          Column(
            modifier = Modifier
              .widthIn(max = 620.dp)
              .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              color = CardIvory.copy(alpha = 0.96f),
            ) {
              Text(
                text = stringResource(R.string.fun_mode_note),
                style = MaterialTheme.typography.bodySmall,
                color = RoyalPurpleDeep,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
              )
            }

            Text(
              text = stringResource(R.string.company_footer),
              style = MaterialTheme.typography.bodySmall,
              color = MutedWhite,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HubStatPill(
  value: String,
  label: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = EmeraldFeltDark.copy(alpha = 0.85f),
    border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = NaijaGold,
          modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = value,
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 15.sp,
          color = CrispWhite,
          maxLines = 1,
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = NaijaGoldSoft,
        fontSize = 10.sp,
      )
    }
  }
}

@Composable
private fun DailyChallengeCard(
  challenges: List<DailyChallenge>,
  onChallengeClick: (GameId) -> Unit,
) {
  val doneCount = challenges.count { it.isCompleted }
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("daily_challenge_card"),
    shape = RoundedCornerShape(18.dp),
    color = EmeraldFeltDark.copy(alpha = 0.92f),
    border = BorderStroke(1.2.dp, NaijaGold.copy(alpha = 0.5f)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.Whatshot,
            contentDescription = null,
            tint = NaijaGold,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "DAILY CHALLENGE",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = NaijaGold,
            letterSpacing = 0.8.sp,
          )
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = NaijaGoldTint,
        ) {
          Text(
            text = "$doneCount/${challenges.size} Done",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NaijaGold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      challenges.forEach { ch ->
        Surface(
          onClick = { onChallengeClick(ch.gameId) },
          shape = RoundedCornerShape(10.dp),
          color = if (ch.isCompleted) SuccessGreen.copy(alpha = 0.16f) else RoyalPurple.copy(alpha = 0.55f),
          border = BorderStroke(
            width = 1.dp,
            color = if (ch.isCompleted) SuccessGreen.copy(alpha = 0.6f) else NaijaGold.copy(alpha = 0.2f),
          ),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = if (ch.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
              contentDescription = if (ch.isCompleted) "Completed" else "Pending",
              tint = if (ch.isCompleted) SuccessGreen else NaijaGold,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = ch.title,
              style = MaterialTheme.typography.bodySmall,
              color = CrispWhite,
              fontWeight = FontWeight.Medium,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (ch.isCompleted) "Claimed" else "+${ch.rewardCoins}",
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = if (ch.isCompleted) SuccessGreen else NaijaGold,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun GameMenuCard(
  numberLabel: String,
  title: String,
  subtitle: String,
  badgeText: String,
  imageRes: Int,
  accentColor: Color,
  testTag: String,
  onPlayClick: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .widthIn(max = 620.dp)
      .fillMaxWidth()
      .testTag(testTag),
    shape = RoundedCornerShape(20.dp),
    color = RoyalPurple,
    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.55f)),
    shadowElevation = 6.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(148.dp)
          .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
      ) {
        Image(
          painter = painterResource(id = imageRes),
          contentDescription = title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  Color.Black.copy(alpha = 0.16f),
                  Color.Transparent,
                  RoyalPurpleDeep.copy(alpha = 0.88f),
                )
              )
            )
        )
        // Number Badge
        Box(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(10.dp)
            .size(30.dp)
            .clip(CircleShape)
            .background(accentColor),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = numberLabel,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Black,
            color = RoyalPurpleDeep,
            fontSize = 14.sp,
          )
        }

        // Best / Record Pill
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = RoyalPurpleDeep.copy(alpha = 0.86f),
          border = BorderStroke(1.dp, accentColor.copy(alpha = 0.7f)),
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(10.dp),
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }

        Text(
          text = title,
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.ExtraBold,
          color = CrispWhite,
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = SoftWhite.copy(alpha = 0.9f),
          modifier = Modifier
            .weight(1f)
            .padding(end = 10.dp),
        )
        Button(
          onClick = onPlayClick,
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("${testTag}_play_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = accentColor,
            contentColor = RoyalPurpleDeep,
          ),
          contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "PLAY",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
          )
        }
      }
    }
  }
}

@Composable
private fun QuickHubPillButton(
  label: String,
  icon: ImageVector,
  testTag: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    modifier = modifier
      .height(50.dp)
      .testTag(testTag),
    shape = RoundedCornerShape(14.dp),
    color = CrispWhite,
    shadowElevation = 3.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = RoyalPurple,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = RoyalPurple,
        maxLines = 1,
      )
    }
  }
}
