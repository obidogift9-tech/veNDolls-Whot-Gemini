package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.game.AppViewModel
import com.example.game.WhotGameViewModel
import com.example.model.GameId
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.NaijaBusRunScreen
import com.example.ui.screens.NaijaHustleScreen
import com.example.ui.screens.NaijaLudoScreen
import com.example.ui.screens.PenaltyFootballScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.SplashScreen

object WhotRoutes {
  const val ROUTE_SPLASH = "splash"
  const val ROUTE_DASHBOARD = "dashboard"
  const val ROUTE_GAME_WHOT = "game_whot"
  const val ROUTE_GAME_HUSTLE = "game_hustle"
  const val ROUTE_GAME_BUS_RUN = "game_bus_run"
  const val ROUTE_GAME_PENALTY = "game_penalty"
  const val ROUTE_GAME_LUDO = "game_ludo"
  const val ROUTE_RULES = "rules"
  const val ROUTE_LEADERBOARD = "leaderboard"
  const val ROUTE_PRIVACY = "privacy"

  fun routeForGame(gameId: GameId): String = when (gameId) {
    GameId.WHOT -> ROUTE_GAME_WHOT
    GameId.HUSTLE -> ROUTE_GAME_HUSTLE
    GameId.BUS_RUN -> ROUTE_GAME_BUS_RUN
    GameId.PENALTY -> ROUTE_GAME_PENALTY
    GameId.LUDO -> ROUTE_GAME_LUDO
  }
}

@Composable
fun WhotNavGraph(appViewModel: AppViewModel) {
  val navController = rememberNavController()
  val hubStats by appViewModel.hubStats.collectAsStateWithLifecycle()
  val dailyChallenges by appViewModel.dailyChallenges.collectAsStateWithLifecycle()
  val soundEnabled by appViewModel.soundEnabled.collectAsStateWithLifecycle()
  val homeFeedbackMessage by appViewModel.homeFeedbackMessage.collectAsStateWithLifecycle()

  fun openGame(gameId: GameId) {
    navController.navigate(WhotRoutes.routeForGame(gameId)) {
      launchSingleTop = true
    }
  }

  NavHost(
    navController = navController,
    startDestination = WhotRoutes.ROUTE_SPLASH,
  ) {
    composable(WhotRoutes.ROUTE_SPLASH) {
      SplashScreen(
        onFinished = {
          navController.navigate(WhotRoutes.ROUTE_DASHBOARD) {
            launchSingleTop = true
            popUpTo(WhotRoutes.ROUTE_SPLASH) { inclusive = true }
          }
        },
      )
    }

    composable(WhotRoutes.ROUTE_DASHBOARD) {
      DashboardScreen(
        hubStats = hubStats,
        dailyChallenges = dailyChallenges,
        soundEnabled = soundEnabled,
        feedbackMessage = homeFeedbackMessage,
        onClearFeedback = { appViewModel.clearHomeFeedback() },
        onToggleSound = { appViewModel.toggleSound() },
        onRewardCoinsEarned = { amount -> appViewModel.awardFreeCoinsFromAd(amount) },
        onAdMessage = { msg -> appViewModel.showHomeFeedback(msg) },
        onOpenGame = { gameId -> openGame(gameId) },
        onRulesClick = {
          navController.navigate(WhotRoutes.ROUTE_RULES) { launchSingleTop = true }
        },
        onLeaderboardClick = {
          navController.navigate(WhotRoutes.ROUTE_LEADERBOARD) { launchSingleTop = true }
        },
        onPrivacyClick = {
          navController.navigate(WhotRoutes.ROUTE_PRIVACY) { launchSingleTop = true }
        },
      )
    }

    composable(WhotRoutes.ROUTE_GAME_WHOT) {
      val gameViewModel: WhotGameViewModel = viewModel(
        factory = WhotGameViewModel.Factory(
          repository = appViewModel.repository,
          soundManager = appViewModel.soundManager,
        ),
      )
      GameScreen(
        viewModel = gameViewModel,
        soundEnabled = soundEnabled,
        onToggleSound = { appViewModel.toggleSound() },
        onBackClick = { navController.popBackStack() },
        onRulesClick = {
          navController.navigate(WhotRoutes.ROUTE_RULES) { launchSingleTop = true }
        },
      )
    }

    composable(WhotRoutes.ROUTE_GAME_HUSTLE) {
      NaijaHustleScreen(
        hubStats = hubStats,
        repository = appViewModel.repository,
        soundManager = appViewModel.soundManager,
        soundEnabled = soundEnabled,
        onToggleSound = { appViewModel.toggleSound() },
        onRewardCoinsEarned = { amount -> appViewModel.awardFreeCoinsFromAd(amount) },
        onBackClick = { navController.popBackStack() },
      )
    }

    composable(WhotRoutes.ROUTE_GAME_BUS_RUN) {
      NaijaBusRunScreen(
        hubStats = hubStats,
        repository = appViewModel.repository,
        soundManager = appViewModel.soundManager,
        soundEnabled = soundEnabled,
        onToggleSound = { appViewModel.toggleSound() },
        onBackClick = { navController.popBackStack() },
      )
    }

    composable(WhotRoutes.ROUTE_GAME_PENALTY) {
      PenaltyFootballScreen(
        hubStats = hubStats,
        repository = appViewModel.repository,
        soundManager = appViewModel.soundManager,
        soundEnabled = soundEnabled,
        onToggleSound = { appViewModel.toggleSound() },
        onBackClick = { navController.popBackStack() },
      )
    }

    composable(WhotRoutes.ROUTE_GAME_LUDO) {
      NaijaLudoScreen(
        hubStats = hubStats,
        repository = appViewModel.repository,
        soundManager = appViewModel.soundManager,
        soundEnabled = soundEnabled,
        onToggleSound = { appViewModel.toggleSound() },
        onBackClick = { navController.popBackStack() },
      )
    }

    composable(WhotRoutes.ROUTE_RULES) {
      RulesScreen(onBackClick = { navController.popBackStack() })
    }

    composable(WhotRoutes.ROUTE_LEADERBOARD) {
      LeaderboardScreen(
        hubStats = hubStats,
        entriesProvider = { gameFilter -> appViewModel.leaderboardFor(gameFilter) },
        onBackClick = { navController.popBackStack() },
        onPlayGameClick = { gameId -> openGame(gameId) },
      )
    }

    composable(WhotRoutes.ROUTE_PRIVACY) {
      PrivacyScreen(onBackClick = { navController.popBackStack() })
    }
  }
}
