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
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.screens.hustle.HustleCharacterController
import com.example.ui.screens.hustle.HustleCityCanvas
import com.example.ui.screens.hustle.HustleControllerState
import com.example.ui.screens.hustle.HustleDistrictsMapDialog
import com.example.ui.screens.hustle.HustleHouseScreen
import com.example.ui.screens.hustle.HustleInventoryDialog
import com.example.ui.screens.hustle.HustleMainMenuOverlay
import com.example.ui.screens.hustle.HustleMarketBuySellDialog
import com.example.ui.screens.hustle.HustleMiniMap
import com.example.ui.screens.hustle.HustleMissionsDialog
import com.example.ui.screens.hustle.HustlePauseDialog
import com.example.ui.screens.hustle.HustleProfileFacePortrait
import com.example.ui.screens.hustle.HustleSettingsDialog
import com.example.ui.screens.hustle.HustleStreetNpc
import com.example.ui.screens.hustle.HustleStreetTraffic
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
  MAIN_MENU("Naija Hustle Life"),
  CITY("Naija Hustle Life"),
  CHARACTER("Character Wardrobe"),
  VEHICLES("Vehicle Showroom"),
  BUSINESS("Mama Shop Business"),
  HOUSE("Houses & Properties"),
}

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
  val haptics = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()
  val vibrationEnabled by repository.vibrationEnabledFlow.collectAsState(initial = true)

  // Switch Hustle Life to wide landscape; return Home to portrait
  DisposableEffect(context) {
    val activity = context.findActivity()
    runCatching {
      activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    }
    onDispose {
      runCatching {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
      }
    }
  }

  // Open on Main Menu first (New Game / Continue / Settings)
  var activeScreen by remember { mutableStateOf(HustleSubScreen.MAIN_MENU) }
  var showMissionsDialog by remember { mutableStateOf(false) }
  var showMapDialog by remember { mutableStateOf(false) }
  var showMarketDialog by remember { mutableStateOf(false) }
  var showInventoryDialog by remember { mutableStateOf(false) }
  var showSettingsDialog by remember { mutableStateOf(false) }
  var showPauseDialog by remember { mutableStateOf(false) }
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

  // TRUE 3D-style Character Controller State (loads exact saved X/Y position & Energy!)
  var joystick by remember { mutableStateOf(Offset.Zero) }
  var isRunning by remember { mutableStateOf(false) }
  var isDriving by remember { mutableStateOf(false) }
  var controller by remember {
    mutableStateOf(
      HustleControllerState(
        x = hubStats.hustlePosX,
        y = hubStats.hustlePosY,
        cameraX = hubStats.hustlePosX,
        cameraY = hubStats.hustlePosY,
        energy = hubStats.hustleEnergy.toFloat(),
        stamina = hubStats.hustleStamina.toFloat(),
      )
    )
  }

  var missionIndex by remember { mutableIntStateOf(0) }
  val activeMission = NaijaCityWorld.missionPool[missionIndex % NaijaCityWorld.missionPool.size]
  val activeMarker = remember(activeMission.id) { HustleCharacterController.markerForMission(activeMission) }
  var missionCompleting by remember { mutableStateOf(false) }
  var slangBanner by remember { mutableStateOf("Push joystick to walk! Gold beacon shows mission!") }

  var traffic by remember {
    mutableStateOf(
      listOf(
        HustleStreetTraffic(1, 0.22f, 0.24f, 0.16f, kind = 0), // Yellow Danfo coming
        HustleStreetTraffic(2, 0.36f, 0.56f, -0.14f, kind = 1), // Blue Sedan going toward VI
        HustleStreetTraffic(3, 0.18f, 0.78f, 0.24f, kind = 2), // Okada weaving near curb
        HustleStreetTraffic(4, 0.44f, 0.38f, -0.12f, kind = 3), // Yellow Keke Napep going
        HustleStreetTraffic(5, 0.28f, 0.90f, 0.13f, kind = 4), // White SUV coming
        HustleStreetTraffic(6, 0.39f, 0.16f, -0.17f, kind = 0), // Second Danfo heading toward VI
      )
    )
  }

  val nearNpc = HustleCharacterController.nearestNpc(controller.x, controller.y)
  val nearParkedVehicle = HustleCharacterController.nearestVehicle(controller.x, controller.y)
  val activeVehicle = if (isDriving) {
    hubStats.activeVehicle ?: nearParkedVehicle?.vehicle ?: hubStats.ownedVehicleIds.firstOrNull() ?: HustleVehicleId.DANFO
  } else {
    null
  }

  fun buzz() {
    if (vibrationEnabled) {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
  }

  fun announce(message: String, speak: Boolean = true) {
    slangBanner = message
    if (speak && soundEnabled) soundManager.speak(message)
  }

  // Save exact character position & energy on phone whenever leaving Hustle Life
  DisposableEffect(Unit) {
    onDispose {
      scope.launch {
        repository.saveHustlePositionAndEnergy(
          posX = controller.x,
          posY = controller.y,
          energy = controller.energy.toInt(),
          stamina = controller.stamina.toInt(),
        )
      }
    }
  }

  // Sync saved Energy back into controller after resting/eating at House or Mama Put
  LaunchedEffect(hubStats.hustleEnergy) {
    if (hubStats.hustleEnergy > controller.energy.toInt() + 5) {
      controller = controller.copy(energy = hubStats.hustleEnergy.toFloat())
    }
  }

  // Real-time Character Controller physics loop (analog speed, walk/run, jump gravity, collision, camera, mission arrival, autosave!)
  LaunchedEffect(activeScreen, isRunning, isDriving, showPauseDialog, missionIndex) {
    if (activeScreen != HustleSubScreen.CITY || showPauseDialog) return@LaunchedEffect
    var tickCount = 0
    while (true) {
      delay(32L)
      tickCount++
      val next = HustleCharacterController.step(
        state = controller,
        joyX = joystick.x,
        joyY = joystick.y,
        isRunning = isRunning,
        drivingVehicle = activeVehicle,
      )
      controller = next
      if (next.stamina < 2f && isRunning) isRunning = false

      // Alive two-way Lagos traffic cruising both toward camera and toward Victoria Island!
      traffic = traffic.map { car ->
        var nextD = car.depth + car.speed * 0.045f
        if (car.speed >= 0f && nextD > 1.05f) nextD = 0.04f
        if (car.speed < 0f && nextD < 0.03f) nextD = 1.02f
        car.copy(depth = nextD)
      }

      // Auto-complete mission when player walks or drives into the gold beacon!
      if (!missionCompleting && HustleCharacterController.isNearMission(next.x, next.y, activeMarker)) {
        missionCompleting = true
        val payout = activeMission.coinReward + hubStats.hustleMissionBonus
        val finishedTitle = activeMission.title
        buzz()
        scope.launch {
          val (updated, leveledUp) = repository.updateHustleVitalsAndCoins(
            coinsDelta = payout,
            xpDelta = activeMission.xpReward,
            energyDelta = -activeMission.energyCost,
            missionCompleted = true,
          )
          missionIndex = (missionIndex + 1) % NaijaCityWorld.missionPool.size
          announce(
            if (leveledUp) "Level Up! ${NaijaCityWorld.titleForLevel(updated.hustleLevel)}!"
            else "$finishedTitle complete! +$payout Coins!"
          )
          delay(600L)
          missionCompleting = false
        }
      }

      // Auto-save character position & energy on phone every ~2.5 seconds
      if (tickCount % 78 == 0) {
        scope.launch {
          repository.saveHustlePositionAndEnergy(
            posX = next.x,
            posY = next.y,
            energy = next.energy.toInt(),
            stamina = next.stamina.toInt(),
          )
        }
      }
    }
  }

  BackHandler(enabled = activeScreen != HustleSubScreen.MAIN_MENU) {
    activeScreen = when (activeScreen) {
      HustleSubScreen.CITY -> HustleSubScreen.MAIN_MENU
      HustleSubScreen.MAIN_MENU -> HustleSubScreen.MAIN_MENU
      else -> HustleSubScreen.CITY
    }
  }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = EmeraldFeltDark,
    topBar = {
      VendollsTopBar(
        title = if (activeScreen == HustleSubScreen.CITY) "${activeScreen.title} • ${hubStats.activeDistrict.displayName}" else activeScreen.title,
        onBackClick = {
          when (activeScreen) {
            HustleSubScreen.MAIN_MENU -> onBackClick()
            HustleSubScreen.CITY -> activeScreen = HustleSubScreen.MAIN_MENU
            else -> activeScreen = HustleSubScreen.CITY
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
        HustleSubScreen.MAIN_MENU -> {
          HustleMainMenuOverlay(
            hubStats = hubStats,
            onContinue = {
              buzz()
              activeScreen = if (hubStats.hustleAvatarConfigured) HustleSubScreen.CITY else HustleSubScreen.CHARACTER
            },
            onNewGame = {
              buzz()
              scope.launch {
                repository.resetHustleNewGame()
                controller = HustleControllerState()
                isDriving = false
                isRunning = false
                activeScreen = HustleSubScreen.CHARACTER
              }
            },
            onOpenSettings = { showSettingsDialog = true },
          )
        }

        HustleSubScreen.CHARACTER -> {
          HustleAvatarCreatorOverlay(
            initialConfig = liveAvatar,
            coins = hubStats.coins,
            onSaveAvatar = { saved: HustleAvatarConfig ->
              buzz()
              liveAvatar = saved
              activeScreen = HustleSubScreen.CITY
              controller = controller.copy(x = 0f, y = 0.08f, cameraX = 0f, cameraY = 0.08f)
              announce("${saved.preset.displayName} ready! Walk the Lagos street!")
              scope.launch { repository.saveHustleAvatar(saved) }
            },
          )
        }

        HustleSubScreen.VEHICLES -> {
          HustleVehicleShowroomScreen(
            hubStats = hubStats,
            onBuyOrSelect = { vehicle: HustleVehicleId, color: HustleVehicleColor ->
              buzz()
              scope.launch {
                val ok = repository.buyOrSelectVehicle(vehicle, color)
                announce(if (ok) "${vehicle.displayName} don land!" else "Need more Coins for ${vehicle.displayName}!", speak = ok)
              }
            },
            onDriveInCity = { vehicle: HustleVehicleId, color: HustleVehicleColor ->
              buzz()
              scope.launch { repository.buyOrSelectVehicle(vehicle, color) }
              isDriving = true
              activeScreen = HustleSubScreen.CITY
              announce("Cruising Lagos in ${vehicle.displayName}!")
            },
            onCarryPassenger = { vehicle: HustleVehicleId ->
              buzz()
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
              buzz()
              scope.launch {
                val ok = repository.buyShopStock(crates, cost)
                announce(if (ok) "Bought +$crates crates of market stock!" else "Not enough Coins for stock!")
              }
            },
            onSellToCustomer = {
              buzz()
              scope.launch {
                val (ok, earned) = repository.sellShopToCustomer()
                announce(if (ok) "Sold to customer! +$earned Coins in till!" else "Shop empty! Buy stock first.")
              }
            },
            onCollectEarnings = {
              buzz()
              scope.launch {
                val collected = repository.collectShopEarnings()
                if (collected > 0) announce("Collected +$collected Coins from Mama Shop!")
              }
            },
            onUpgradeShop = {
              buzz()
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
              buzz()
              scope.launch {
                val ok = repository.buyOrRentHouse(tier)
                announce(if (ok) "${tier.displayName} secured! Rest well!" else "Need more Coins for ${tier.displayName}!")
              }
            },
            onUpgradeFurniture = {
              buzz()
              scope.launch {
                val ok = repository.upgradeHouseFurniture()
                announce(if (ok) "House decor upgraded!" else "Need more Coins for furniture upgrade!")
              }
            },
            onRestHome = {
              buzz()
              scope.launch {
                repository.updateHustleVitalsAndCoins(healthDelta = 40, energyDelta = 60)
                controller = controller.copy(energy = 100f, stamina = 100f)
                announce("Rest complete! Health, Energy & Stamina refilled!")
              }
            },
          )
        }

        HustleSubScreen.CITY -> {
          // 1. Clean Lagos Street + Smooth Opposite Camera + Mission Beacon + Live Human Rig Player & NPCs!
          HustleCityCanvas(
            avatar = liveAvatar,
            district = hubStats.activeDistrict,
            playerWorldX = controller.x,
            playerDepth = controller.y,
            cameraX = controller.cameraX,
            cameraY = controller.cameraY,
            facingAngle = controller.facingAngle,
            turnLean = controller.turnLean,
            walkPhase = controller.stridePhase,
            moveBlend = controller.moveBlend,
            isRunning = isRunning,
            jumpLiftRatio = controller.z,
            jumpVz = controller.vz,
            landingSquash = controller.landingSquash,
            idleTime = controller.idleTime,
            roadScroll = controller.roadScroll,
            traffic = traffic,
            missionMarker = activeMarker,
            drivingVehicle = activeVehicle,
            drivingColor = hubStats.activeVehicleColor,
            cameraBob = controller.cameraBob,
            speedRatio = controller.speedRatio,
            dustPulse = controller.dustPulse,
          )

          // 2. CLEAN TOP HUD (keeps middle street wide open!)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .align(Alignment.TopCenter)
              .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              // Top-left: Profile + Level + Health / Energy / Stamina
              Surface(
                color = Color(0xDC0B1324),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, NaijaGold.copy(alpha = 0.78f)),
                modifier = Modifier.width(166.dp),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  HustleProfileFacePortrait(
                    avatar = liveAvatar,
                    modifier = Modifier
                      .size(38.dp)
                      .clickable { activeScreen = HustleSubScreen.CHARACTER },
                  )
                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    Text(
                      text = "Lv ${hubStats.hustleLevel} • ${NaijaCityWorld.titleForLevel(hubStats.hustleLevel)}",
                      color = NaijaGold,
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Black,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    VitalMiniBar("HP", hubStats.hustleHealth / 100f, AlertRed)
                    VitalMiniBar("EN", controller.energy / 100f, Color(0xFF38BDF8))
                    VitalMiniBar("ST", controller.stamina / 100f, NaijaGold)
                  }
                }
              }

              // Top-middle: Coins counter + optional rewarded ad
              Surface(
                color = Color(0xE609090B),
                shape = RoundedCornerShape(99.dp),
                border = BorderStroke(1.4.dp, NaijaGold),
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
                        onUnavailable = { msg -> announce(msg, speak = false) },
                      )
                    }
                  },
              ) {
                Row(
                  modifier = Modifier.padding(start = 10.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  Text(
                    text = "${hubStats.coins} Coins",
                    color = NaijaGold,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                  )
                  Box(
                    modifier = Modifier
                      .size(20.dp)
                      .clip(CircleShape)
                      .background(SuccessGreen),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(Icons.Default.Add, contentDescription = "Watch Ad for Free Coins", tint = Color(0xFF052E16), modifier = Modifier.size(14.dp))
                  }
                }
              }

              // Top-right small icons: Shop, Inventory, Missions, Settings, Pause
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                SmallHudIcon("Shop", Icons.Default.Storefront) { activeScreen = HustleSubScreen.BUSINESS }
                SmallHudIcon("Inventory", Icons.Default.Backpack) { showInventoryDialog = true }
                SmallHudIcon("Missions", Icons.Default.Flag) { showMissionsDialog = true }
                SmallHudIcon("Settings", Icons.Default.Settings) { showSettingsDialog = true }
                SmallHudIcon("Pause", Icons.Default.Pause) { showPauseDialog = true }
              }
            }

            // Compact top-row quick icons for Character, Vehicles, Business, House, Map (keeps street center clear!)
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              TinyTopChip("Character", Icons.Default.Checkroom) { activeScreen = HustleSubScreen.CHARACTER }
              TinyTopChip("Vehicles", Icons.Default.DirectionsCar) { activeScreen = HustleSubScreen.VEHICLES }
              TinyTopChip("Business", Icons.Default.Storefront) { activeScreen = HustleSubScreen.BUSINESS }
              TinyTopChip("House", Icons.Default.Home) { activeScreen = HustleSubScreen.HOUSE }
              TinyTopChip("Map", Icons.Default.Map, modifier = Modifier.testTag("hustle_map_button")) { showMapDialog = true }
            }
          }

          // 3. Left edge: Circular Mini-map + Mission box
          Column(
            modifier = Modifier
              .align(Alignment.CenterStart)
              .padding(start = 8.dp, top = 56.dp, bottom = 78.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.Start,
          ) {
            HustleMiniMap(
              playerWorldX = controller.x,
              playerDepth = controller.y,
              missionMarker = activeMarker,
              modifier = Modifier.clickable { showMapDialog = true },
            )
            Surface(
              color = Color(0xD8111827),
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.75f)),
              modifier = Modifier
                .width(128.dp)
                .clickable { showMissionsDialog = true },
            ) {
              Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                Text(
                  text = "Mission: ${activeMission.title}",
                  color = NaijaGold,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Black,
                  maxLines = 1,
                )
                Text(
                  text = "${activeMission.instruction} (+${activeMission.coinReward + hubStats.hustleMissionBonus} Coins)",
                  color = CrispWhite,
                  fontSize = 9.sp,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          // 4. Bottom-left: Smooth Virtual Joystick
          VirtualJoystick(
            onMove = { joystick = it },
            size = 102.dp,
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(start = 12.dp, bottom = 10.dp),
          )

          // 5. Right side: Get in Vehicle, Talk, Buy/Sell + Bottom-right Run & Jump
          Column(
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(end = 10.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
              if (isDriving || nearParkedVehicle != null || hubStats.ownedVehicleIds.isNotEmpty()) {
                CityActionCircle(
                  label = if (isDriving) "Exit Car" else "Vehicle",
                  icon = Icons.Default.DirectionsCar,
                  active = isDriving || nearParkedVehicle != null,
                  onClick = {
                    buzz()
                    isDriving = !isDriving
                    val vName = (hubStats.activeVehicle ?: nearParkedVehicle?.vehicle ?: HustleVehicleId.DANFO).displayName
                    announce(if (isDriving) "Driving $vName! Use joystick to steer!" else "Stepped out on foot!")
                  },
                )
              }
              CityActionCircle(
                label = nearNpc?.let { "Talk ${it.shortName}" } ?: "Talk",
                icon = Icons.Default.RecordVoiceOver,
                active = nearNpc != null,
                onClick = {
                  buzz()
                  val chosen = nearNpc ?: HustleCharacterController.worldNpcs.minByOrNull {
                    kotlin.math.hypot(it.worldX - controller.x, it.worldY - controller.y)
                  }!!
                  talkingNpc = HustleStreetNpc(chosen.name, chosen.preset, chosen.slang, chosen.coinTip)
                },
              )
              CityActionCircle(
                label = "Buy/Sell",
                icon = Icons.Default.ShoppingCart,
                active = false,
                modifier = Modifier.testTag("hustle_interact_button"),
                onClick = {
                  buzz()
                  showMarketDialog = true
                },
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              CityBigButton(
                label = if (isRunning) "Running" else "Run",
                icon = Icons.AutoMirrored.Filled.DirectionsRun,
                active = isRunning,
                onClick = {
                  buzz()
                  isRunning = !isRunning
                  if (isRunning && (controller.stamina < 8f || controller.energy < 4f)) {
                    isRunning = false
                    announce("Low energy! Rest a moment or visit House.")
                  }
                },
              )
              CityBigButton(
                label = "Jump",
                icon = Icons.Default.ArrowUpward,
                active = controller.z > 0.05f,
                onClick = {
                  val jumped = HustleCharacterController.triggerJump(controller)
                  if (jumped !== controller) {
                    buzz()
                    controller = jumped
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
  if (showInventoryDialog) {
    HustleInventoryDialog(
      hubStats = hubStats,
      onSellItem = { goodName, sellValue, xpGain ->
        buzz()
        scope.launch {
          val ok = repository.sellMarketInventoryGood(goodName, sellValue, xpGain)
          if (ok) announce("Sold $goodName! +$sellValue Coins!")
        }
      },
      onOpenMarket = { showMarketDialog = true },
      onDismiss = { showInventoryDialog = false },
    )
  }

  if (showSettingsDialog) {
    HustleSettingsDialog(
      soundEnabled = soundEnabled,
      vibrationEnabled = vibrationEnabled,
      onToggleSound = onToggleSound,
      onToggleVibration = { enabled ->
        scope.launch { repository.setVibrationEnabled(enabled) }
      },
      onOpenMainMenu = { activeScreen = HustleSubScreen.MAIN_MENU },
      onDismiss = { showSettingsDialog = false },
    )
  }

  if (showPauseDialog) {
    HustlePauseDialog(
      onResume = { showPauseDialog = false },
      onOpenSettings = { showSettingsDialog = true },
      onOpenMainMenu = { activeScreen = HustleSubScreen.MAIN_MENU },
      onExitToHome = onBackClick,
    )
  }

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
        buzz()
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
        buzz()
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
      onBuyGood = { good: MarketGood ->
        buzz()
        scope.launch {
          val ok = repository.buyMarketInventoryGood(good.name, good.cost)
          announce(if (ok) "Bought ${good.name} → added to Inventory!" else "Not enough Coins!")
        }
      },
      onOpenInventory = { showInventoryDialog = true },
      onOpenMamaShop = { activeScreen = HustleSubScreen.BUSINESS },
      onDismiss = { showMarketDialog = false },
    )
  }

  talkingNpc?.let { npc ->
    HustleTalkDialog(
      npcName = npc.name,
      line = npc.slang,
      coinTip = npc.coinTip,
      onAcceptQuickTip = {
        buzz()
        talkingNpc = null
        scope.launch {
          repository.updateHustleVitalsAndCoins(coinsDelta = npc.coinTip, xpDelta = 12)
          announce("Street tip earned! +${npc.coinTip} Coins!")
        }
      },
      onDismiss = { talkingNpc = null },
    )
  }
}

@Composable
private fun VitalMiniBar(label: String, progress: Float, color: Color) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
    Text(label, color = Color(0xFFCBD5E1), fontSize = 7.sp, fontWeight = FontWeight.Black, modifier = Modifier.width(13.dp))
    LinearProgressIndicator(
      progress = { progress.coerceIn(0f, 1f) },
      color = color,
      trackColor = Color.White.copy(alpha = 0.22f),
      modifier = Modifier
        .weight(1f)
        .height(4.dp)
        .clip(RoundedCornerShape(99.dp)),
    )
  }
}

@Composable
private fun SmallHudIcon(
  desc: String,
  icon: ImageVector,
  onClick: () -> Unit,
) {
  Surface(
    color = Color(0xDC0B1324),
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.72f)),
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .size(34.dp)
      .clickable(onClick = onClick),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(icon, contentDescription = desc, tint = NaijaGold, modifier = Modifier.size(18.dp))
    }
  }
}

@Composable
private fun TinyTopChip(
  label: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    color = Color(0xCC18181B),
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.65f)),
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Icon(icon, contentDescription = label, tint = NaijaGold, modifier = Modifier.size(13.dp))
      Text(label, color = CrispWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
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
      color = if (active) SuccessGreen else Color(0xDD0B1324),
      shape = CircleShape,
      border = BorderStroke(1.8.dp, if (active) CrispWhite else NaijaGold.copy(alpha = 0.85f)),
      modifier = modifier
        .minimumInteractiveComponentSize()
        .size(44.dp)
        .clickable(onClick = onClick),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, tint = if (active) Color(0xFF052E16) else CrispWhite, modifier = Modifier.size(19.dp))
      }
    }
    Text(
      text = label,
      color = CrispWhite,
      fontSize = 8.sp,
      fontWeight = FontWeight.ExtraBold,
      modifier = Modifier
        .background(Color.Black.copy(alpha = 0.62f), RoundedCornerShape(4.dp))
        .padding(horizontal = 4.dp, vertical = 1.dp),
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
    color = if (active) RoyalPurple else Color(0xDD1E293B),
    shape = CircleShape,
    border = BorderStroke(2.dp, if (active) NaijaGold else Color.White.copy(alpha = 0.85f)),
    modifier = Modifier
      .size(58.dp)
      .border(1.dp, Color.Black.copy(alpha = 0.4f), CircleShape)
      .clickable(onClick = onClick),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(icon, contentDescription = label, tint = if (active) NaijaGold else CrispWhite, modifier = Modifier.size(19.dp))
      Text(label, color = CrispWhite, fontSize = 9.sp, fontWeight = FontWeight.Black)
    }
  }
}
