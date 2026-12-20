package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.WhotAdManager
import com.example.ads.findActivity
import com.example.audio.WhotSoundManager
import com.example.data.PlayerStatsRepository
import com.example.model.HubStats
import com.example.model.HustleChoiceEvent
import com.example.model.HustleContent
import com.example.model.HustleUpgrade
import com.example.ui.components.NaijaFeltBackdrop
import com.example.ui.components.SoundToggleIconButton
import com.example.ui.components.VendollsTopBar
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedWhite
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleContainer
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SuccessGreen
import com.example.util.ShareScoreHelper
import kotlinx.coroutines.launch
import kotlin.random.Random

private const val SHIFT_TARGET_TAPS = 12

@Composable
fun NaijaHustleScreen(
  hubStats: HubStats,
  repository: PlayerStatsRepository,
  soundManager: WhotSoundManager,
  soundEnabled: Boolean,
  onToggleSound: () -> Unit,
  onRewardCoinsEarned: (Int) -> Unit,
  onBackClick: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val tapScale = remember { Animatable(1f) }

  var shiftTaps by remember { mutableIntStateOf(0) }
  var shiftCoinsEarned by remember { mutableIntStateOf(0) }
  var slangLine by remember { mutableStateOf("Tap Hustle to start making moves!") }
  var activeChoice by remember { mutableStateOf<HustleChoiceEvent?>(null) }
  var shiftCompleteDialog by remember { mutableStateOf(false) }
  var didLevelUpInShift by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    soundManager.speak("Welcome to Naija Hustle Life! No dulling, tap hustle!")
  }

  fun performHustleTap() {
    if (shiftCompleteDialog || activeChoice != null) return
    val earned = hubStats.tapCoinValue
    shiftTaps++
    shiftCoinsEarned += earned
    val phrase = HustleContent.hustleSlangs.random()
    slangLine = "+$earned coins • $phrase"
    soundManager.playCoinChime()

    scope.launch {
      tapScale.snapTo(0.9f)
      tapScale.animateTo(
        1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      )
    }

    val isShiftDone = shiftTaps >= SHIFT_TARGET_TAPS
    scope.launch {
      val (_, leveledUp) = repository.recordHustleProgress(
        coinsDelta = earned,
        xpDelta = 12,
        shiftCompleted = isShiftDone,
      )
      if (leveledUp) {
        didLevelUpInShift = true
        soundManager.speak("Level Up! Omo, you don upgrade!")
      } else if (shiftTaps % 4 == 0) {
        soundManager.speak(phrase)
      }

      if (isShiftDone) {
        shiftCompleteDialog = true
        soundManager.speak("Shift complete! Sweet hustle, you bag $shiftCoinsEarned virtual coins!")
      } else if (shiftTaps % 5 == 0) {
        activeChoice = HustleContent.choiceEvents.random()
      }
    }
  }

  fun resolveChoice(isOptionA: Boolean) {
    val event = activeChoice ?: return
    activeChoice = null
    val delta = if (isOptionA) event.optionACoinsDelta else event.optionBCoinsDelta
    val xp = if (isOptionA) event.optionAXp else event.optionBXp
    val resultMsg = if (isOptionA) event.optionAResultText else event.optionBResultText
    shiftCoinsEarned += delta
    slangLine = resultMsg
    soundManager.playCoinChime()
    soundManager.speak(resultMsg)

    scope.launch {
      val (_, leveledUp) = repository.recordHustleProgress(coinsDelta = delta, xpDelta = xp)
      if (leveledUp) {
        didLevelUpInShift = true
        soundManager.speak("Level Up! Big boss energy!")
      }
    }
  }

  fun buyUpgrade(upgrade: HustleUpgrade) {
    scope.launch {
      val ok = repository.buyHustleUpgrade(upgrade)
      if (ok) {
        slangLine = upgrade.slangOnBuy
        soundManager.playCoinChime()
        soundManager.speak(upgrade.slangOnBuy)
      } else {
        slangLine = "Keep hustling — you need ${upgrade.cost} virtual coins!"
        soundManager.speak("Keep hustling, coins never reach!")
      }
    }
  }

  fun resetShift() {
    shiftTaps = 0
    shiftCoinsEarned = 0
    didLevelUpInShift = false
    shiftCompleteDialog = false
    slangLine = "New shift! Let's run it up again!"
  }

  val xpTarget = HustleContent.xpNeededForLevel(hubStats.hustleLevel)
  val xpProgress = (hubStats.hustleXp.toFloat() / xpTarget.toFloat()).coerceIn(0f, 1f)
  val shiftProgress = (shiftTaps.toFloat() / SHIFT_TARGET_TAPS.toFloat()).coerceIn(0f, 1f)

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      VendollsTopBar(
        title = "Naija Hustle Life",
        onBackClick = onBackClick,
        actions = {
          SoundToggleIconButton(soundEnabled = soundEnabled, onToggle = onToggleSound)
          IconButton(
            onClick = {
              ShareScoreHelper.shareScore(
                context = context,
                gameName = "Naija Hustle Life",
                scoreSummary = "Level ${hubStats.hustleLevel} (${HustleContent.titleForLevel(hubStats.hustleLevel)}) • Owned: ${hubStats.ownedUpgrades.size}/4 upgrades",
                totalCoins = hubStats.coins,
              )
            },
            modifier = Modifier.testTag("hustle_share_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Share,
              contentDescription = "Share My Score",
              tint = NaijaGold,
            )
          }
        },
      )
    },
  ) { innerPadding ->
    NaijaFeltBackdrop {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Level & Coins Card
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = RoyalPurple,
            border = BorderStroke(1.5.dp, NaijaGold.copy(alpha = 0.5f)),
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = "LEVEL ${hubStats.hustleLevel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = NaijaGold,
                    fontWeight = FontWeight.ExtraBold,
                  )
                  Text(
                    text = HustleContent.titleForLevel(hubStats.hustleLevel),
                    style = MaterialTheme.typography.titleLarge,
                    color = CrispWhite,
                    fontWeight = FontWeight.Bold,
                  )
                }
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = EmeraldFeltDark,
                  border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.5f)),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Stars,
                      contentDescription = null,
                      tint = NaijaGold,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "${hubStats.coins}",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontWeight = FontWeight.Black,
                      color = NaijaGold,
                      fontSize = 16.sp,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))
              LinearProgressIndicator(
                progress = { xpProgress },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(8.dp)),
                color = NaijaGold,
                trackColor = EmeraldFeltDark,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "XP: ${hubStats.hustleXp}/$xpTarget",
                  style = MaterialTheme.typography.labelSmall,
                  color = MutedWhite,
                )
                Text(
                  text = "+${hubStats.tapCoinValue} coins per tap",
                  style = MaterialTheme.typography.labelSmall,
                  color = NaijaGoldSoft,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }

          // Slang Banner
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = EmeraldFeltDark.copy(alpha = 0.9f),
            border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.4f)),
          ) {
            Text(
              text = slangLine,
              style = MaterialTheme.typography.bodyMedium,
              color = NaijaGoldSoft,
              fontWeight = FontWeight.SemiBold,
              textAlign = TextAlign.Center,
              modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("hustle_slang_banner"),
            )
          }

          // Big Circular Hustle Tap Button
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier = Modifier
                .size(164.dp)
                .scale(tapScale.value)
                .clip(CircleShape)
                .background(
                  Brush.radialGradient(
                    colors = listOf(Color(0xFFFFD54F), NaijaGold, Color(0xFFE09F00)),
                  )
                )
                .border(4.dp, CrispWhite.copy(alpha = 0.7f), CircleShape)
                .clickable { performHustleTap() }
                .testTag("hustle_tap_button"),
              contentAlignment = Alignment.Center,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                  imageVector = Icons.Filled.Bolt,
                  contentDescription = "Tap to Hustle",
                  tint = RoyalPurpleDeep,
                  modifier = Modifier.size(44.dp),
                )
                Text(
                  text = "HUSTLE!",
                  fontWeight = FontWeight.Black,
                  fontSize = 22.sp,
                  color = RoyalPurpleDeep,
                )
                Text(
                  text = "+${hubStats.tapCoinValue} coins",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = RoyalPurple,
                )
              }
            }
          }

          // Shift progress bar
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "Daily Shift Progress",
                style = MaterialTheme.typography.labelMedium,
                color = CrispWhite,
              )
              Text(
                text = "$shiftTaps/$SHIFT_TARGET_TAPS taps • +$shiftCoinsEarned coins",
                style = MaterialTheme.typography.labelSmall,
                color = NaijaGold,
              )
            }
            Spacer(modifier = Modifier.height(5.dp))
            LinearProgressIndicator(
              progress = { shiftProgress },
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(8.dp)),
              color = SuccessGreen,
              trackColor = RoyalPurpleDeep,
            )
          }

          // Optional Free Coins Rewarded Ad
          OutlinedButton(
            onClick = {
              WhotAdManager.showRewardedForCoins(
                activity = context.findActivity(),
                onRewardEarned = onRewardCoinsEarned,
                onUnavailable = { msg -> slangLine = msg },
              )
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.7f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = NaijaGold),
          ) {
            Icon(
              imageVector = Icons.Filled.OndemandVideo,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Watch Ad for +100 Free Coins",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
            )
          }

          // Upgrades Shop (Shop, Bike, Car, House)
          Text(
            text = "BUY UPGRADES (VIRTUAL COINS)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = NaijaGold,
          )

          HustleUpgrade.entries.forEach { upgrade ->
            val owned = upgrade in hubStats.ownedUpgrades
            val canAfford = hubStats.coins >= upgrade.cost
            HustleUpgradeRow(
              upgrade = upgrade,
              icon = when (upgrade) {
                HustleUpgrade.SHOP -> Icons.Filled.Storefront
                HustleUpgrade.BIKE -> Icons.Filled.TwoWheeler
                HustleUpgrade.CAR -> Icons.Filled.DirectionsCar
                HustleUpgrade.HOUSE -> Icons.Filled.Home
              },
              owned = owned,
              canAfford = canAfford,
              onBuy = { buyUpgrade(upgrade) },
            )
          }
        }
      }
    }
  }

  activeChoice?.let { event ->
    AlertDialog(
      onDismissRequest = {},
      containerColor = RoyalPurple,
      title = {
        Text(
          text = "Hustle Choice!",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.ExtraBold,
          color = NaijaGold,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = event.prompt,
            style = MaterialTheme.typography.bodyLarge,
            color = CrispWhite,
          )
          Button(
            onClick = { resolveChoice(true) },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = NaijaGold,
              contentColor = RoyalPurpleDeep,
            ),
          ) {
            Text(event.optionATitle, fontWeight = FontWeight.Bold)
          }
          OutlinedButton(
            onClick = { resolveChoice(false) },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.2.dp, SoftWhite),
          ) {
            Text(event.optionBTitle, color = CrispWhite, fontWeight = FontWeight.Bold)
          }
        }
      },
      confirmButton = {},
    )
  }

  if (shiftCompleteDialog) {
    AlertDialog(
      onDismissRequest = {},
      containerColor = RoyalPurple,
      title = {
        Text(
          text = if (didLevelUpInShift) "SHIFT COMPLETE + LEVEL UP!" else "SHIFT COMPLETE!",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Black,
          color = NaijaGold,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "You hustled +$shiftCoinsEarned virtual coins this shift!\nCurrent Level: ${hubStats.hustleLevel} — ${HustleContent.titleForLevel(hubStats.hustleLevel)}",
            style = MaterialTheme.typography.bodyLarge,
            color = CrispWhite,
          )
          Text(
            text = "Virtual coins only — no cash value.",
            style = MaterialTheme.typography.bodySmall,
            color = NaijaGoldSoft,
          )
          OutlinedButton(
            onClick = {
              ShareScoreHelper.shareScore(
                context = context,
                gameName = "Naija Hustle Life",
                scoreSummary = "Earned +$shiftCoinsEarned coins in 1 shift! Level ${hubStats.hustleLevel} (${HustleContent.titleForLevel(hubStats.hustleLevel)})",
                totalCoins = hubStats.coins,
              )
            },
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, NaijaGold),
          ) {
            Icon(Icons.Filled.Share, contentDescription = null, tint = NaijaGold, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Share My Score", color = NaijaGold, fontWeight = FontWeight.Bold)
          }
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            WhotAdManager.showInterstitialAfterGameOver(
              activity = context.findActivity(),
              onComplete = { resetShift() },
            )
          },
        ) {
          Text("Next Shift", color = CrispWhite)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            WhotAdManager.showInterstitialAfterGameOver(
              activity = context.findActivity(),
              onComplete = { onBackClick() },
            )
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = NaijaGold,
            contentColor = RoyalPurpleDeep,
          ),
        ) {
          Text("Back Home", fontWeight = FontWeight.Bold)
        }
      },
    )
  }
}

@Composable
private fun HustleUpgradeRow(
  upgrade: HustleUpgrade,
  icon: ImageVector,
  owned: Boolean,
  canAfford: Boolean,
  onBuy: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("upgrade_${upgrade.name.lowercase()}"),
    shape = RoundedCornerShape(16.dp),
    color = if (owned) EmeraldFeltDark else RoyalPurple,
    border = BorderStroke(
      1.2.dp,
      when {
        owned -> SuccessGreen.copy(alpha = 0.7f)
        canAfford -> NaijaGold.copy(alpha = 0.75f)
        else -> MutedWhite.copy(alpha = 0.25f)
      },
    ),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(RoyalPurpleContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = upgrade.title,
          tint = if (owned) SuccessGreen else NaijaGold,
          modifier = Modifier.size(24.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = upgrade.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = CrispWhite,
        )
        Text(
          text = upgrade.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MutedWhite,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      if (owned) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = "Owned",
            tint = SuccessGreen,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "OWNED",
            style = MaterialTheme.typography.labelSmall,
            color = SuccessGreen,
            fontWeight = FontWeight.Bold,
          )
        }
      } else {
        Button(
          onClick = onBuy,
          enabled = canAfford,
          modifier = Modifier.height(48.dp),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = NaijaGold,
            contentColor = RoyalPurpleDeep,
            disabledContainerColor = NaijaGold.copy(alpha = 0.28f),
            disabledContentColor = MutedWhite,
          ),
          contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
          Text(
            text = "${upgrade.cost}",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
          )
        }
      }
    }
  }
}
