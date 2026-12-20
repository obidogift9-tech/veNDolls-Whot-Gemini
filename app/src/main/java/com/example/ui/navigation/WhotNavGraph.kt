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
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.SplashScreen

object WhotRoutes {
  const val ROUTE_SPLASH = "splash"
  const val ROUTE_DASHBOARD = "dashboard"
  const val ROUTE_GAME = "game"
  const val ROUTE_RULES = "rules"
  const val ROUTE_LEADERBOARD = "leaderboard"
  const val ROUTE_PRIVACY = "privacy"
}

@Composable
fun WhotNavGraph(appViewModel: AppViewModel) {
  val navController = rememberNavController()
  val stats by appViewModel.stats.collectAsStateWithLifecycle()
  val leaderboard by appViewModel.leaderboard.collectAsStateWithLifecycle()
  val soundEnabled by appViewModel.soundEnabled.collectAsStateWithLifecycle()
  val homeFeedbackMessage by appViewModel.homeFeedbackMessage.collectAsStateWithLifecycle()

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
        stats = stats,
        soundEnabled = soundEnabled,
        feedbackMessage = homeFeedbackMessage,
        onClearFeedback = { appViewModel.clearHomeFeedback() },
        onToggleSound = { appViewModel.toggleSound() },
        onRewardCoinsEarned = { amount -> appViewModel.awardFreeCoinsFromAd(amount) },
        onAdMessage = { msg -> appViewModel.showHomeFeedback(msg) },
        onPlayClick = {
          navController.navigate(WhotRoutes.ROUTE_GAME) { launchSingleTop = true }
        },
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

    composable(WhotRoutes.ROUTE_GAME) {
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

    composable(WhotRoutes.ROUTE_RULES) {
      RulesScreen(onBackClick = { navController.popBackStack() })
    }

    composable(WhotRoutes.ROUTE_LEADERBOARD) {
      LeaderboardScreen(
        entries = leaderboard,
        onBackClick = { navController.popBackStack() },
        onCurrentUserClick = {
          navController.navigate(WhotRoutes.ROUTE_GAME) { launchSingleTop = true }
        },
      )
    }

    composable(WhotRoutes.ROUTE_PRIVACY) {
      PrivacyScreen(onBackClick = { navController.popBackStack() })
    }
  }
}
