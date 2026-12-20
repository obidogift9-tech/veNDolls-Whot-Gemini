package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.WhotAdManager
import com.example.ads.findActivity
import com.example.audio.WhotSoundManager
import com.example.data.PlayerStatsRepository
import com.example.model.CityBuilding
import com.example.model.HubStats
import com.example.model.HustleContent
import com.example.model.HustleMission
import com.example.model.HustleProperty
import com.example.model.NaijaCityWorld
import com.example.ui.components.NaijaFeltBackdrop
import com.example.ui.components.SoundToggleIconButton
import com.example.ui.components.VendollsTopBar
import com.example.ui.screens.hustle.CityNpc
import com.example.ui.screens.hustle.HustleAvatarCreatorOverlay
import com.example.ui.screens.hustle.HustleCityCanvas
import com.example.ui.screens.hustle.HustleCityMapDialog
import com.example.ui.screens.hustle.HustleInsideLocationDialog
import com.example.ui.screens.hustle.VirtualJoystick
import com.example.ui.theme.AlertRed
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NaijaGold
import com.example.ui.theme.NaijaGoldSoft
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SuccessGreen
import com.example.util.ShareScoreHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.atan2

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

  var showAvatarCreator by remember {
    mutableStateOf(!hubStats.hustleAvatarConfigured)
  }
  LaunchedEffect(hubStats.hustleAvatarConfigured) {
    if (hubStats.hustleAvatarConfigured) {
      showAvatarCreator = false
    }
  }

  var playerX by remember { mutableFloatStateOf(502f) }
  var playerY by remember { mutableFloatStateOf(615f) }
  var joystickVector by remember { mutableStateOf(Offset.Zero) }
  var walkCycle by remember { mutableFloatStateOf(0f) }
  var facingAngle by remember { mutableFloatStateOf(0f) }
  var pulsePhase by remember { mutableFloatStateOf(0f) }
  var wavePhase by remember { mutableFloatStateOf(0f) }

  var activeMission by remember { mutableStateOf(NaijaCityWorld.missionPool.first()) }
  var insideBuilding by remember { mutableStateOf<CityBuilding?>(null) }
  var showMap by remember { mutableStateOf(false) }
  var slangToast by remember { mutableStateOf("Use joystick to walk around Naija City!") }

  val npcs = remember {
    listOf(
      CityNpc(472f, 240f, Color(0xFFEF4444)),
      CityNpc(530f, 520f, Color(0xFF3B82F6)),
      CityNpc(1010f, 280f, Color(0xFFEAB308)),
      CityNpc(700f, 710f, Color(0xFFEC4899)),
      CityNpc(1015f, 820f, Color(0xFF14B8A6)),
    )
  }

  val speedMultiplier = remember(hubStats.hustleBikeOwned, hubStats.hustleCarOwned, hubStats.hustleDanfoOwned) {
    when {
      hubStats.hustleCarOwned -> 1.65f
      hubStats.hustleBikeOwned -> 1.42f
      hubStats.hustleDanfoOwned -> 1.25f
      else -> 1f
    }
  }

  // Lightweight, smooth city simulation loop (friendly on all phones & Compose tests)
  LaunchedEffect(showAvatarCreator, insideBuilding, showMap) {
    if (showAvatarCreator || insideBuilding != null || showMap) return@LaunchedEffect
    val dt = 0.032f
    while (true) {
      delay(32L)
      pulsePhase += dt * 4.5f
      wavePhase += dt * 2.2f

      val jx = joystickVector.x
      val jy = joystickVector.y
      if (jx * jx + jy * jy > 0.01f) {
        val speed = 260f * speedMultiplier
        playerX = (playerX + jx * speed * dt).coerceIn(36f, NaijaCityWorld.WORLD_WIDTH - 36f)
        playerY = (playerY + jy * speed * dt).coerceIn(36f, NaijaCityWorld.WORLD_HEIGHT - 36f)
        walkCycle += dt * 11f
        facingAngle = atan2(jy, jx)
      }
    }
  }

  val nearestBuilding = remember(playerX, playerY) {
    NaijaCityWorld.findNearestInteractable(playerX, playerY, maxDistance = 128f)
  }

  LaunchedEffect(Unit) {
    if (hubStats.hustleAvatarConfigured) {
      soundManager.speak("Welcome back to Naija Hustle Life! Check your mission and move!")
    }
  }

  fun pickNextMission(currentId: String): HustleMission {
    val pool = NaijaCityWorld.missionPool.filter { it.id != currentId }
    return pool.random()
  }

  fun handleActionFeedback(text: String, voice: String, leveledUp: Boolean) {
    slangToast = text
    soundManager.playCoinChime()
    if (leveledUp) {
      soundManager.playFanfare()
      val newRank = NaijaCityWorld.titleForLevel((hubStats.hustleLevel + 1).coerceAtMost(6))
      soundManager.speak("Level Up! You are now $newRank!")
    } else {
      soundManager.speak(voice)
    }
  }

  val levelTitle = NaijaCityWorld.titleForLevel(hubStats.hustleLevel)
  val xpTarget = HustleContent.xpNeededForLevel(hubStats.hustleLevel)
  val xpProgress = (hubStats.hustleXp.toFloat() / xpTarget.toFloat()).coerceIn(0f, 1f)

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      VendollsTopBar(
        title = "Naija Hustle Life",
        onBackClick = onBackClick,
        actions = {
          IconButton(onClick = { showAvatarCreator = !showAvatarCreator }) {
            Icon(Icons.Filled.Person, contentDescription = "Customize Character", tint = NaijaGold)
          }
          SoundToggleIconButton(soundEnabled = soundEnabled, onToggle = onToggleSound)
          IconButton(
            onClick = {
              ShareScoreHelper.shareScore(
                context = context,
                gameName = "Naija Hustle Life",
                scoreSummary = "Level ${hubStats.hustleLevel} ($levelTitle) • ${hubStats.hustleMissionsDone} missions • ${hubStats.ownedProperties.size}/6 properties",
                totalCoins = hubStats.coins,
              )
            },
            modifier = Modifier.testTag("hustle_share_button"),
          ) {
            Icon(Icons.Filled.Share, contentDescription = "Share My Score", tint = NaijaGold)
          }
        },
      )
    },
  ) { innerPadding ->
    NaijaFeltBackdrop {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (showAvatarCreator) {
          HustleAvatarCreatorOverlay(
            initialConfig = hubStats.hustleAvatar,
            onSaveAndStart = { cfg ->
              showAvatarCreator = false
              slangToast = "City ready! Follow the arrow to ${activeMission.targetLocation.displayName}!"
              soundManager.speak("Omo, you look sharp! Let's enter Naija city and hustle!")
              scope.launch {
                repository.saveHustleAvatar(cfg)
              }
            },
          )
        } else {
          // 1. Full-screen playable 2D City Canvas
          HustleCityCanvas(
            playerX = playerX,
            playerY = playerY,
            walkCycle = walkCycle,
            facingAngle = facingAngle,
            avatar = hubStats.hustleAvatar,
            hasBike = hubStats.hustleBikeOwned,
            hasDanfo = hubStats.hustleDanfoOwned,
            hasCar = hubStats.hustleCarOwned,
            activeMission = activeMission,
            nearestBuilding = nearestBuilding,
            pulsePhase = pulsePhase,
            wavePhase = wavePhase,
            npcs = npcs,
            modifier = Modifier
              .fillMaxSize()
              .testTag("hustle_city_canvas"),
          )

          // 2. Top Compact HUD (Health, Energy, Coins, Level, Mission Instruction)
          Column(
            modifier = Modifier
              .align(Alignment.TopCenter)
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = RoyalPurpleDeep.copy(alpha = 0.88f),
              border = BorderStroke(1.2.dp, NaijaGold.copy(alpha = 0.55f)),
            ) {
              Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Lv.${hubStats.hustleLevel} $levelTitle",
                      color = NaijaGold,
                      fontWeight = FontWeight.ExtraBold,
                      fontSize = 13.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    LinearProgressIndicator(
                      progress = { xpProgress },
                      modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp)),
                      color = NaijaGold,
                      trackColor = Color.White.copy(alpha = 0.2f),
                    )
                  }
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = EmeraldFeltDark,
                      border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.5f)),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Icon(Icons.Filled.Stars, contentDescription = null, tint = NaijaGold, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                          text = "${hubStats.coins}",
                          fontFamily = JetBrainsMonoFontFamily,
                          fontWeight = FontWeight.Black,
                          color = NaijaGold,
                          fontSize = 13.sp,
                        )
                      }
                    }
                    IconButton(
                      onClick = {
                        WhotAdManager.showRewardedForCoins(
                          activity = context.findActivity(),
                          onRewardEarned = onRewardCoinsEarned,
                          onUnavailable = { msg -> slangToast = msg },
                        )
                      },
                    ) {
                      Icon(Icons.Filled.OndemandVideo, contentDescription = "Watch Ad for Free Coins", tint = NaijaGold, modifier = Modifier.size(20.dp))
                    }
                  }
                }

                // Health + Energy bars
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  VitalBar(
                    icon = Icons.Filled.Favorite,
                    label = "HP",
                    value = hubStats.hustleHealth,
                    color = AlertRed,
                    modifier = Modifier.weight(1f),
                  )
                  VitalBar(
                    icon = Icons.Filled.Bolt,
                    label = "ENG",
                    value = hubStats.hustleEnergy,
                    color = SuccessGreen,
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }

            // Active Mission Pill
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFF064E3B).copy(alpha = 0.92f),
              border = BorderStroke(1.dp, NaijaGold.copy(alpha = 0.7f)),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(Icons.Filled.Flag, contentDescription = null, tint = NaijaGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "${activeMission.title}: ${activeMission.instruction}",
                  color = CrispWhite,
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
              }
            }

            // Slang Feedback Line
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color.Black.copy(alpha = 0.62f),
              modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
              Text(
                text = slangToast,
                color = NaijaGoldSoft,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                  .padding(horizontal = 10.dp, vertical = 4.dp)
                  .testTag("hustle_slang_banner"),
              )
            }
          }

          // 3. Bottom Controls: Virtual Joystick (Left) + Map & Interact (Right)
          Row(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
          ) {
            VirtualJoystick(
              onVectorChanged = { vec -> joystickVector = vec },
            )

            Column(
              horizontalAlignment = Alignment.End,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = { showMap = true },
                shape = CircleShape,
                modifier = Modifier
                  .height(48.dp)
                  .testTag("hustle_map_button"),
                colors = ButtonDefaults.buttonColors(
                  containerColor = RoyalPurpleDeep.copy(alpha = 0.9f),
                  contentColor = NaijaGold,
                ),
                border = BorderStroke(1.5.dp, NaijaGold),
              ) {
                Icon(Icons.Filled.Map, contentDescription = "Open Map", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("MAP", fontWeight = FontWeight.Black, fontSize = 12.sp)
              }

              Button(
                onClick = {
                  val target = nearestBuilding
                  if (target != null) {
                    insideBuilding = target
                  } else {
                    slangToast = "Walk to a glowing door or tap MAP!"
                  }
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                  .height(54.dp)
                  .testTag("hustle_interact_button"),
                colors = ButtonDefaults.buttonColors(
                  containerColor = if (nearestBuilding != null) NaijaGold else EmeraldFeltDark.copy(alpha = 0.85f),
                  contentColor = if (nearestBuilding != null) RoyalPurpleDeep else CrispWhite,
                ),
                border = BorderStroke(1.5.dp, NaijaGold),
              ) {
                Icon(Icons.Filled.TouchApp, contentDescription = "Interact", modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = nearestBuilding?.actionLabel ?: "WALK TO DOOR",
                  fontWeight = FontWeight.Black,
                  fontSize = 13.sp,
                )
              }
            }
          }
        }
      }
    }
  }

  // City Mini-Map Dialog with Instant Fast-Travel
  if (showMap) {
    HustleCityMapDialog(
      playerX = playerX,
      playerY = playerY,
      activeMission = activeMission,
      onFastTravel = { building ->
        playerX = building.doorX
        playerY = building.doorY
        showMap = false
        slangToast = "Arrived at ${building.title}! Tap ${building.actionLabel}!"
      },
      onDismiss = { showMap = false },
    )
  }

  // Inside Location Interactive Screen
  insideBuilding?.let { building ->
    HustleInsideLocationDialog(
      building = building,
      hubStats = hubStats,
      activeMission = activeMission,
      onCompleteMission = { mission ->
        if (hubStats.hustleEnergy < mission.energyCost) {
          slangToast = "Energy low! Visit Mama Put or Beach Side!"
          soundManager.speak("Energy don low! Go chop Mama Put!")
        } else {
          val pay = mission.coinReward + hubStats.hustleMissionBonus
          scope.launch {
            val (_, leveledUp) = repository.updateHustleVitalsAndCoins(
              coinsDelta = pay,
              xpDelta = mission.xpReward,
              energyDelta = -mission.energyCost,
              missionCompleted = true,
            )
            activeMission = pickNextMission(mission.id)
            insideBuilding = null
            handleActionFeedback(
              text = "Mission done! +$pay coins • Next: ${activeMission.title}",
              voice = "Sweet hustle! Mission complete! Alert just enter!",
              leveledUp = leveledUp,
            )
            if (hubStats.hustleMissionsDone > 0 && (hubStats.hustleMissionsDone + 1) % 3 == 0) {
              WhotAdManager.showInterstitialAfterGameOver(
                activity = context.findActivity(),
                onComplete = {},
              )
            }
          }
        }
      },
      onEatMeal = { meal ->
        scope.launch {
          repository.updateHustleVitalsAndCoins(
            coinsDelta = -meal.cost,
            xpDelta = 10,
            healthDelta = meal.healthRestore,
            energyDelta = meal.energyRestore,
          )
          handleActionFeedback(meal.slang, meal.slang, false)
        }
      },
      onTradeGood = { good ->
        val profit = good.sellValue - good.cost + (hubStats.hustleMissionBonus / 3)
        scope.launch {
          val (_, leveledUp) = repository.updateHustleVitalsAndCoins(
            coinsDelta = profit,
            xpDelta = good.xpGain,
            energyDelta = -good.energyCost,
          )
          handleActionFeedback("Sold ${good.name}! +$profit coins!", "Sharp market move! Profit enter!", leveledUp)
        }
      },
      onQuickJob = { title, coins, xp, energyCost, slang ->
        scope.launch {
          val (_, leveledUp) = repository.updateHustleVitalsAndCoins(
            coinsDelta = coins,
            xpDelta = xp,
            energyDelta = -energyCost,
          )
          handleActionFeedback("$title: +$coins coins • $slang", slang, leveledUp)
        }
      },
      onRest = { hp, eng, msg ->
        scope.launch {
          repository.updateHustleVitalsAndCoins(healthDelta = hp, energyDelta = eng)
          handleActionFeedback(msg, msg, false)
        }
      },
      onBuyProperty = { property: HustleProperty ->
        scope.launch {
          val ok = repository.buyHustleProperty(property)
          if (ok) {
            handleActionFeedback(property.slangOnBuy, property.slangOnBuy, false)
          } else {
            slangToast = "Need ${property.cost} coins for ${property.title}!"
          }
        }
      },
      onUpgradeShop = {
        scope.launch {
          val ok = repository.upgradeHustleShop()
          if (ok) {
            handleActionFeedback("Shop upgraded! Bigger daily sales!", "Your shop don upgrade! Big boss!", false)
          } else {
            slangToast = "Keep hustling to upgrade your shop!"
          }
        }
      },
      onClose = { insideBuilding = null },
    )
  }
}

@Composable
private fun VitalBar(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  value: Int,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
    Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(14.dp))
    Spacer(modifier = Modifier.width(4.dp))
    Column(modifier = Modifier.weight(1f)) {
      LinearProgressIndicator(
        progress = { (value / 100f).coerceIn(0f, 1f) },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = color,
        trackColor = Color.White.copy(alpha = 0.2f),
      )
    }
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = "$value",
      fontFamily = JetBrainsMonoFontFamily,
      fontSize = 10.sp,
      fontWeight = FontWeight.Bold,
      color = CrispWhite,
    )
  }
}
