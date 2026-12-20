package com.example.ui.screens

import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.WhotAdManager
import com.example.ads.findActivity
import com.example.audio.WhotSoundManager
import com.example.data.PlayerStatsRepository
import com.example.model.HubStats
import com.example.model.HustleAvatarConfig
import com.example.model.HustleCharacterPreset
import com.example.model.HustleDistrict
import com.example.model.HustleHouseTier
import com.example.model.HustleMission
import com.example.model.HustleVehicleColor
import com.example.model.HustleVehicleId
import com.example.model.MarketGood
import com.example.model.NaijaCityWorld
import com.example.ui.components.SoundToggleIconButton
import com.example.ui.components.VendollsTopBar
import com.example.ui.screens.hustle.HustleAvatarCreatorOverlay
import com.example.ui.screens.hustle.HustleBusinessScreen
import com.example.ui.screens.hustle.HustleCityCanvas
import com.example.ui.screens.hustle.HustleDistrictsMapDialog
import com.example.ui.screens.hustle.HustleHouseScreen
import com.example.ui.screens.hustle.HustleMarketBuySellDialog
import com.example.ui.screens.hustle.HustleMiniMap
import com.example.ui.screens.hustle.HustleMissionsDialog
import com.example.ui.screens.hustle.HustleProfileFacePortrait
import com.example.ui.screens.hustle.HustleStreetNpc
import com.example.ui.screens.hustle.HustleTalkDialog
import com.example.ui.screens.hustle.HustleVehicleShowroomScreen
import com.example.ui.screens.hustle.VirtualJoystick
import com.example.ui.theme.AlertRed
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SuccessGreen
import com.example.util.ShareScoreHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

private enum class HustleSubScreen(val title: String) {
  CITY("Naija Hustle Life"),
  CHARACTER("Character Wardrobe"),
  VEHICLES("Vehicle Showroom"),
  BUSINESS("Mama Shop Business"),
  HOUSE("Houses & Properties"),
}

@OptIn(ExperimentalLayoutApi::class)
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

  // Switch Hustle Life to wide landscape like the reference pictures; restore portrait when returning Home
  DisposableEffect(context) {
    val activity = context.findActivity()
    val previousOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    runCatching {
      activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    }
    onDispose {
      runCatching {
        activity?.requestedOrientation = if (previousOrientation == ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
          ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
          ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
      }
    }
  }

  var activeScreen by remember {
    mutableStateOf(if (hubStats.hustleAvatarConfigured) HustleSubScreen.CITY else HustleSubScreen.CHARACTER)
  }
  var showMissionsDialog by remember { mutableStateOf(false) }
  var showMapDialog by remember { mutableStateOf(false) }
  var showMarketDialog by remember { mutableStateOf(false) }
  var talkingNpc by remember { mutableStateOf<HustleStreetNpc?>(null) }

  var liveAvatar by remember(
    hubStats.hustleAvatarConfigured,
    hubStats.hustlePresetName,
    hubStats.hustleShirtStyle,
    hubStats.hustleCapStyle,
    hubStats.hustleHairStyle,
    hubStats.hustleTrouserColor,
    hubStats.hustleShoeColor,
    hubStats.hustleGlassesStyle,
    hubStats.hustleSkinTone,
  ) {
    mutableStateOf(hubStats.hustleAvatar)
  }

  // City controls & gentle camera state
  var joystick by remember { mutableStateOf(Offset.Zero) }
  var isRunning by remember { mutableStateOf(false) }
  var isDriving by remember { mutableStateOf(false) }
  var playerLaneX by remember { mutableFloatStateOf(0f) }
  var roadScroll by remember { mutableFloatStateOf(0f) }
  var walkPhase by remember { mutableFloatStateOf(0f) }
  var jumpVelocity by remember { mutableFloatStateOf(0f) }
  var jumpLiftRatio by remember { mutableFloatStateOf(0f) }
  var stamina by remember { mutableFloatStateOf(hubStats.hustleStamina.toFloat()) }

  var missionIndex by remember { mutableIntStateOf(0) }
  val activeMission = NaijaCityWorld.missionPool[missionIndex % NaijaCityWorld.missionPool.size]
  var slangBanner by remember { mutableStateOf("Explore the city, complete missions & build your empire!") }

  val npcs = remember {
    listOf(
      HustleStreetNpc(
        name = "Ada (Stripe Chic)",
        preset = HustleCharacterPreset.STRIPE_LADY,
        slang = "How far! Market sweet today — steady hustle, steady Coins!",
      ),
      HustleStreetNpc(
        name = "Tobi (Fresh Guy)",
        preset = HustleCharacterPreset.SUNGLASS_GUY,
        slang = "Victoria Island deliveries pay big Coins once you level up!",
      ),
      HustleStreetNpc(
        name = "Chuka (Denim Oga)",
        preset = HustleCharacterPreset.DENIM_MAN,
        slang = "Restock your Mama Shop regularly and upgrade to Grand Supermarket!",
      ),
    )
  }

  val activeVehicle = if (isDriving) (hubStats.activeVehicle ?: hubStats.ownedVehicleIds.firstOrNull()) else null

  fun announce(message: String, speak: Boolean = true) {
    slangBanner = message
    if (speak && soundEnabled) soundManager.speak(message)
  }

  // Lightweight simulation loop (delay(32L) keeps phones cool & Robolectric responsive)
  LaunchedEffect(activeScreen, isRunning, isDriving) {
    if (activeScreen != HustleSubScreen.CITY) return@LaunchedEffect
    while (true) {
      delay(32L)
      val inputMag = abs(joystick.x) + abs(joystick.y)
      val speedMult = when {
        activeVehicle != null -> activeVehicle.speedBoost * (if (isRunning) 1.35f else 1f)
        isRunning && stamina > 5f -> 1.75f
        else -> 1.0f
      }
      if (abs(joystick.x) > 0.08f) {
        playerLaneX = (playerLaneX + joystick.x * 0.032f * speedMult).coerceIn(-0.92f, 0.92f)
      }
      if (abs(joystick.y) > 0.14f) {
        roadScroll += (-joystick.y) * 0.06f * speedMult
      }
      if (inputMag > 0.12f || activeVehicle != null) {
        walkPhase += 0.25f * speedMult
      }
      stamina = if (isRunning && inputMag > 0.14f && activeVehicle == null) {
        (stamina - 0.55f).coerceAtLeast(0f)
      } else {
        (stamina + 0.35f).coerceAtMost(100f)
      }
      if (stamina < 2f && isRunning) isRunning = false

      if (jumpLiftRatio > 0f || jumpVelocity > 0f) {
        jumpLiftRatio += jumpVelocity
        jumpVelocity -= 0.025f
        if (jumpLiftRatio <= 0f) {
          jumpLiftRatio = 0f
          jumpVelocity = 0f
        }
      }
    }
  }

  BackHandler(enabled = activeScreen != HustleSubScreen.CITY) {
    activeScreen = HustleSubScreen.CITY
  }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = EmeraldFeltDark,
    topBar = {
      VendollsTopBar(
        title = if (activeScreen == HustleSubScreen.CITY) "${activeScreen.title} • ${hubStats.activeDistrict.displayName}" else activeScreen.title,
        onBackClick = {
          if (activeScreen != HustleSubScreen.CITY) {
            activeScreen = HustleSubScreen.CITY
          } else {
            onBackClick()
          }
        },
        actions = {
          IconButton(
            onClick = {
              ShareScoreHelper.shareScore(
                context = context,
                gameName = "Naija Hustle Life",
                scoreSummary = "Level ${hubStats.hustleLevel} (${NaijaCityWorld.titleForLevel(hubStats.hustleLevel)}) in ${hubStats.activeDistrict.displayName}!",
                totalCoins = hubStats.coins,
              )
            },
            modifier = Modifier.testTag("hustle_share_button"),
          ) {
            Icon(Icons.Default.Share, contentDescription = "Share Hustle Progress", tint = NaijaGold)
          }
          SoundToggleIconButton(soundEnabled = soundEnabled, onToggle = onToggleSound)
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      when (activeScreen) {
        HustleSubScreen.CHARACTER -> {
          HustleAvatarCreatorOverlay(
            initialConfig = liveAvatar,
            coins = hubStats.coins,
            onSaveAvatar = { saved: HustleAvatarConfig ->
              liveAvatar = saved
              activeScreen = HustleSubScreen.CITY
              playerLaneX = 0f
              announce("${saved.preset.displayName} ready! Welcome to Lagos!")
              scope.launch { repository.saveHustleAvatar(saved) }
            },
          )
        }

        HustleSubScreen.VEHICLES -> {
          HustleVehicleShowroomScreen(
            hubStats = hubStats,
            onBuyOrSelect = { vehicle: HustleVehicleId, color: HustleVehicleColor ->
              scope.launch {
                val ok = repository.buyOrSelectVehicle(vehicle, color)
                announce(
                  if (ok) "${vehicle.displayName} don land!"
                  else "Need more Coins for ${vehicle.displayName}!",
                  speak = ok,
                )
              }
            },
            onDriveInCity = { vehicle: HustleVehicleId, color: HustleVehicleColor ->
              scope.launch { repository.buyOrSelectVehicle(vehicle, color) }
              isDriving = true
              activeScreen = HustleSubScreen.CITY
              announce("Cruising Lagos in ${vehicle.displayName}!")
            },
            onCarryPassenger = { vehicle: HustleVehicleId ->
              scope.launch {
                val (updated, leveledUp) = repository.updateHustleVitalsAndCoins(
                  coinsDelta = vehicle.passengerPay,
                  xpDelta = 28,
                  energyDelta = -6,
                  missionCompleted = true,
                )
                announce(
                  if (leveledUp) "Level Up! ${NaijaCityWorld.titleForLevel(updated.hustleLevel)}!"
                  else "Passenger dropped! +${vehicle.passengerPay} Coins!"
                )
              }
            },
          )
        }

        HustleSubScreen.BUSINESS -> {
          HustleBusinessScreen(
            hubStats = hubStats,
            onBuyStock = { crates, cost ->
              scope.launch {
                val ok = repository.buyShopStock(crates, cost)
                announce(if (ok) "Bought +$crates crates of market stock!" else "Not enough Coins for stock!")
              }
            },
            onSellToCustomer = {
              scope.launch {
                val (ok, earned) = repository.sellShopToCustomer()
                announce(if (ok) "Sold to customer! +$earned Coins in till!" else "Shop empty! Buy stock first.")
              }
            },
            onCollectEarnings = {
              scope.launch {
                val collected = repository.collectShopEarnings()
                if (collected > 0) announce("Collected +$collected Coins from Mama Shop!")
              }
            },
            onUpgradeShop = {
              scope.launch {
                val ok = repository.upgradeHustleShop()
                announce(if (ok) "Shop upgraded! Bigger profit every sale!" else "Need more Coins to upgrade shop!")
              }
            },
          )
        }

        HustleSubScreen.HOUSE -> {
          HustleHouseScreen(
            hubStats = hubStats,
            onBuyOrRent = { tier: HustleHouseTier ->
              scope.launch {
                val ok = repository.buyOrRentHouse(tier)
                announce(if (ok) "${tier.displayName} secured! Rest well!" else "Need more Coins for ${tier.displayName}!")
              }
            },
            onUpgradeFurniture = {
              scope.launch {
                val ok = repository.upgradeHouseFurniture()
                announce(if (ok) "House decor upgraded!" else "Need more Coins for furniture upgrade!")
              }
            },
            onRestHome = {
              scope.launch {
                repository.updateHustleVitalsAndCoins(healthDelta = 40, energyDelta = 60)
                stamina = 100f
                announce("Rest complete! Health, Energy & Stamina refilled!")
              }
            },
          )
        }

        HustleSubScreen.CITY -> {
          // 1. Real Lagos street background picture + subtle joystick camera pan + Victoria Island sign fix
          HustleCityCanvas(
            avatar = liveAvatar,
            district = hubStats.activeDistrict,
            playerLaneX = playerLaneX,
            roadScroll = roadScroll,
            walkPhase = walkPhase,
            isRunning = isRunning,
            jumpLiftRatio = jumpLiftRatio,
            drivingVehicle = activeVehicle,
            drivingColor = hubStats.activeVehicleColor,
          )

          // 2. Top Bar: Profile + Bars | Coins | Big, Spaced, Finger-Friendly Screen Buttons!
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .align(Alignment.TopCenter)
              .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              // Left: Player Profile Circle + Level + HP/Energy/Stamina
              Surface(
                color = Color(0xE60B1324),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, NaijaGold.copy(alpha = 0.78f)),
                modifier = Modifier.width(232.dp),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  HustleProfileFacePortrait(
                    avatar = liveAvatar,
                    modifier = Modifier
                      .size(44.dp)
                      .clickable { activeScreen = HustleSubScreen.CHARACTER },
                  )
                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    Text(
                      text = "Lv ${hubStats.hustleLevel} • ${NaijaCityWorld.titleForLevel(hubStats.hustleLevel)}",
                      color = NaijaGold,
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Black,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    VitalMiniBar("HP", hubStats.hustleHealth / 100f, AlertRed)
                    VitalMiniBar("EN", hubStats.hustleEnergy / 100f, Color(0xFF38BDF8))
                    VitalMiniBar("ST", stamina / 100f, NaijaGold)
                  }
                }
              }

              // Right: Coins Counter + Optional Rewarded Ad
              Surface(
                color = Color(0xEE09090B),
                shape = RoundedCornerShape(99.dp),
                border = BorderStroke(1.5.dp, NaijaGold),
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .clickable {
                    val act = context.findActivity()
                    if (act != null) {
                      WhotAdManager.showRewardedForCoins(
                        activity = act,
                        onRewardEarned = { bonus ->
                          onRewardCoinsEarned(bonus)
                          announce("Reward earned! +$bonus free Coins!")
                        },
                        onUnavailable = { msg ->
                          announce(msg, speak = false)
                        },
                      )
                    }
                  },
              ) {
                Row(
                  modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = "${hubStats.coins} Coins",
                    color = NaijaGold,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                  )
                  Box(
                    modifier = Modifier
                      .size(24.dp)
                      .clip(CircleShape)
                      .background(SuccessGreen),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(Icons.Default.Add, contentDescription = "Watch Ad for Free Coins", tint = Color(0xFF052E16), modifier = Modifier.size(16.dp))
                  }
                }
              }
            }

            // BIG, SPACED, EASY-TO-TAP TOP BUTTONS (Character, Vehicles, Business, House, Missions, Map)
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              BigTopNavButton("Character", Icons.Default.Checkroom) { activeScreen = HustleSubScreen.CHARACTER }
              BigTopNavButton("Vehicles", Icons.Default.DirectionsCar) { activeScreen = HustleSubScreen.VEHICLES }
              BigTopNavButton("Business", Icons.Default.Storefront) { activeScreen = HustleSubScreen.BUSINESS }
              BigTopNavButton("House", Icons.Default.Home) { activeScreen = HustleSubScreen.HOUSE }
              BigTopNavButton("Missions", Icons.Default.Flag) { showMissionsDialog = true }
              BigTopNavButton(
                label = "Map",
                icon = Icons.Default.Map,
                modifier = Modifier.testTag("hustle_map_button"),
              ) { showMapDialog = true }
            }
          }

          // 3. Left-mid: Circular Mini-map + Mission Box
          Column(
            modifier = Modifier
              .align(Alignment.CenterStart)
              .padding(start = 10.dp, top = 46.dp, bottom = 78.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start,
          ) {
            HustleMiniMap(
              playerLaneX = playerLaneX,
              roadScroll = roadScroll,
              modifier = Modifier.clickable { showMapDialog = true },
            )
            Surface(
              color = Color(0xDD111827),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.2.dp, NaijaGold.copy(alpha = 0.8f)),
              modifier = Modifier
                .width(188.dp)
                .clickable { showMissionsDialog = true },
            ) {
              Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                Text(
                  text = "Mission: ${activeMission.title}",
                  color = NaijaGold,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Black,
                  maxLines = 1,
                )
                Text(
                  text = "${activeMission.instruction} (+${activeMission.coinReward + hubStats.hustleMissionBonus} Coins)",
                  color = CrispWhite,
                  fontSize = 10.sp,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          // 4. Bottom-left: Virtual Joystick
          VirtualJoystick(
            onMove = { joystick = it },
            size = 104.dp,
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(start = 14.dp, bottom = 10.dp),
          )

          // 5. Bottom-center: Status / Slang bar covering old baked bottom bar cleanly
          Surface(
            color = Color(0xEE18181B),
            shape = RoundedCornerShape(99.dp),
            border = BorderStroke(1.2.dp, NaijaGold.copy(alpha = 0.78f)),
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .padding(bottom = 12.dp, start = 128.dp, end = 166.dp)
              .testTag("hustle_slang_banner"),
          ) {
            Text(
              text = slangBanner,
              color = NaijaGold,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
          }

          // 6. Right Side Controls: Get in Vehicle, Talk, Buy/Sell + Big Run & Jump (NO Attack!)
          Column(
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(end = 10.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              CityActionCircle(
                label = if (isDriving) "Exit Car" else "Vehicle",
                icon = Icons.Default.DirectionsCar,
                active = isDriving,
                onClick = {
                  val owned = hubStats.ownedVehicleIds
                  if (owned.isEmpty()) {
                    activeScreen = HustleSubScreen.VEHICLES
                    announce("Buy your first ride at Lagos Motors!")
                  } else {
                    isDriving = !isDriving
                    announce(if (isDriving) "Inside ${(hubStats.activeVehicle ?: owned.first()).displayName}!" else "Stepped out on foot!")
                  }
                },
              )
              CityActionCircle(
                label = "Talk",
                icon = Icons.Default.RecordVoiceOver,
                active = false,
                onClick = { talkingNpc = npcs.random() },
              )
              CityActionCircle(
                label = "Buy/Sell",
                icon = Icons.Default.ShoppingCart,
                active = false,
                modifier = Modifier.testTag("hustle_interact_button"),
                onClick = { showMarketDialog = true },
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              CityBigButton(
                label = if (isRunning) "Running" else "Run",
                icon = Icons.AutoMirrored.Filled.DirectionsRun,
                active = isRunning,
                onClick = {
                  isRunning = !isRunning
                  if (isRunning && stamina < 10f) {
                    isRunning = false
                    announce("Low stamina! Rest a moment or visit House.")
                  }
                },
              )
              CityBigButton(
                label = "Jump",
                icon = Icons.Default.ArrowUpward,
                active = jumpLiftRatio > 0.05f,
                onClick = {
                  if (jumpLiftRatio <= 0.01f) {
                    jumpVelocity = 0.145f
                  }
                },
              )
            }
          }
        }
      }
    }
  }

  // City Modal Dialogs
  if (showMissionsDialog) {
    HustleMissionsDialog(
      activeMission = activeMission,
      hubStats = hubStats,
      onSelectMission = { selected ->
        val idx = NaijaCityWorld.missionPool.indexOfFirst { it.id == selected.id }
        if (idx >= 0) missionIndex = idx
        showMissionsDialog = false
        announce("Mission active: ${selected.title}!")
      },
      onCompleteMissionNow = { mission: HustleMission ->
        showMissionsDialog = false
        val payout = mission.coinReward + hubStats.hustleMissionBonus
        scope.launch {
          val (updated, leveledUp) = repository.updateHustleVitalsAndCoins(
            coinsDelta = payout,
            xpDelta = mission.xpReward,
            energyDelta = -mission.energyCost,
            missionCompleted = true,
          )
          missionIndex = (missionIndex + 1) % NaijaCityWorld.missionPool.size
          announce(
            if (leveledUp) "Level Up! ${NaijaCityWorld.titleForLevel(updated.hustleLevel)}!"
            else "${mission.title} done! +$payout Coins!"
          )
        }
      },
      onDismiss = { showMissionsDialog = false },
    )
  }

  if (showMapDialog) {
    HustleDistrictsMapDialog(
      hubStats = hubStats,
      onSelectDistrict = { district: HustleDistrict ->
        showMapDialog = false
        scope.launch { repository.setHustleDistrict(district) }
        announce("Arrived in ${district.displayName}!")
      },
      onDismiss = { showMapDialog = false },
    )
  }

  if (showMarketDialog) {
    HustleMarketBuySellDialog(
      coins = hubStats.coins,
      energy = hubStats.hustleEnergy,
      onTrade = { good: MarketGood ->
        val profit = good.sellValue - good.cost
        scope.launch {
          repository.updateHustleVitalsAndCoins(
            coinsDelta = profit,
            xpDelta = good.xpGain,
            energyDelta = -good.energyCost,
          )
          announce("Sold ${good.name}! +$profit Coins profit!")
        }
      },
      onOpenMamaShop = { activeScreen = HustleSubScreen.BUSINESS },
      onDismiss = { showMarketDialog = false },
    )
  }

  talkingNpc?.let { npc ->
    HustleTalkDialog(
      npcName = npc.name,
      line = npc.slang,
      onAcceptQuickTip = {
        talkingNpc = null
        scope.launch {
          repository.updateHustleVitalsAndCoins(coinsDelta = 15, xpDelta = 12)
          announce("Street tip earned! +15 Coins!")
        }
      },
      onDismiss = { talkingNpc = null },
    )
  }
}

@Composable
private fun VitalMiniBar(label: String, progress: Float, color: Color) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(label, color = Color(0xFFCBD5E1), fontSize = 8.sp, fontWeight = FontWeight.Black, modifier = Modifier.width(15.dp))
    LinearProgressIndicator(
      progress = { progress.coerceIn(0f, 1f) },
      color = color,
      trackColor = Color.White.copy(alpha = 0.22f),
      modifier = Modifier
        .weight(1f)
        .height(5.dp)
        .clip(RoundedCornerShape(99.dp)),
    )
  }
}

@Composable
private fun BigTopNavButton(
  label: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    color = Color(0xEE18181B),
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.5.dp, NaijaGold.copy(alpha = 0.78f)),
    modifier = modifier
      .height(48.dp)
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
      Icon(icon, contentDescription = label, tint = NaijaGold, modifier = Modifier.size(19.dp))
      Text(label, color = CrispWhite, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
    }
  }
}

@Composable
private fun CityActionCircle(
  label: String,
  icon: ImageVector,
  active: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Surface(
      color = if (active) SuccessGreen else Color(0xE60B1324),
      shape = CircleShape,
      border = BorderStroke(2.dp, if (active) CrispWhite else NaijaGold.copy(alpha = 0.88f)),
      modifier = modifier
        .size(48.dp)
        .clickable(onClick = onClick),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, tint = if (active) Color(0xFF052E16) else CrispWhite, modifier = Modifier.size(21.dp))
      }
    }
    Text(
      text = label,
      color = CrispWhite,
      fontSize = 9.sp,
      fontWeight = FontWeight.ExtraBold,
      modifier = Modifier
        .padding(top = 2.dp)
        .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
        .padding(horizontal = 5.dp, vertical = 1.dp),
    )
  }
}

@Composable
private fun CityBigButton(
  label: String,
  icon: ImageVector,
  active: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    color = if (active) RoyalPurple else Color(0xE61E293B),
    shape = CircleShape,
    border = BorderStroke(2.dp, if (active) NaijaGold else Color.White.copy(alpha = 0.85f)),
    modifier = Modifier
      .size(62.dp)
      .border(1.dp, Color.Black.copy(alpha = 0.4f), CircleShape)
      .clickable(onClick = onClick),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(icon, contentDescription = label, tint = if (active) NaijaGold else CrispWhite, modifier = Modifier.size(21.dp))
      Text(label, color = CrispWhite, fontSize = 10.sp, fontWeight = FontWeight.Black)
    }
  }
}
