package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.BuildConfig
import com.example.game.AppViewModel
import com.example.game.WhotGameViewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StakeScreen
import com.example.ui.screens.WalletScreen

object WhotRoutes {
  const val ROUTE_SPLASH = "splash"
  const val ROUTE_DASHBOARD = "dashboard"
  const val ROUTE_STAKES = "stakes"
  const val ROUTE_GAME = "game/{stake}"
  const val ROUTE_RULES = "rules"
  const val ROUTE_LEADERBOARD = "leaderboard"
  const val ROUTE_WALLET = "wallet"
  const val ROUTE_PRIVACY = "privacy"

  fun gameRoute(stake: Int): String = "game/$stake"
}

@Composable
fun WhotNavGraph(appViewModel: AppViewModel) {
  val navController = rememberNavController()
  val stats by appViewModel.stats.collectAsStateWithLifecycle()
  val leaderboard by appViewModel.leaderboard.collectAsStateWithLifecycle()
  val soundEnabled by appViewModel.soundEnabled.collectAsStateWithLifecycle()
  val isPlayStoreFunMode = BuildConfig.PLAY_STORE_FUN_MODE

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
        onToggleSound = { appViewModel.toggleSound() },
        onPlayClick = {
          navController.navigate(WhotRoutes.ROUTE_STAKES) { launchSingleTop = true }
        },
        onRulesClick = {
          navController.navigate(WhotRoutes.ROUTE_RULES) { launchSingleTop = true }
        },
        onLeaderboardClick = {
          navController.navigate(WhotRoutes.ROUTE_LEADERBOARD) { launchSingleTop = true }
        },
        onWalletClick = {
          navController.navigate(WhotRoutes.ROUTE_WALLET) { launchSingleTop = true }
        },
        onPrivacyClick = {
          navController.navigate(WhotRoutes.ROUTE_PRIVACY) { launchSingleTop = true }
        },
      )
    }

    composable(WhotRoutes.ROUTE_STAKES) {
      StakeScreen(
        balance = stats.balance,
        isPlayStoreFunMode = isPlayStoreFunMode,
        onBackClick = { navController.popBackStack() },
        onSelectStake = { stake ->
          navController.navigate(WhotRoutes.gameRoute(stake)) {
            launchSingleTop = true
            popUpTo(WhotRoutes.ROUTE_STAKES) { inclusive = true }
          }
        },
        onOpenWallet = {
          navController.navigate(WhotRoutes.ROUTE_WALLET) { launchSingleTop = true }
        },
      )
    }

    composable(
      route = WhotRoutes.ROUTE_GAME,
      arguments = listOf(navArgument("stake") { type = NavType.IntType }),
    ) { backStackEntry ->
      val stake = backStackEntry.arguments?.getInt("stake") ?: 0
      val gameViewModel: WhotGameViewModel = viewModel(
        factory = WhotGameViewModel.Factory(
          repository = appViewModel.repository,
          stake = stake,
          soundManager = appViewModel.soundManager,
        ),
      )
      GameScreen(
        viewModel = gameViewModel,
        currentBalance = stats.balance,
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
          navController.navigate(WhotRoutes.ROUTE_STAKES) { launchSingleTop = true }
        },
      )
    }

    composable(WhotRoutes.ROUTE_WALLET) {
      val walletState by appViewModel.walletState.collectAsStateWithLifecycle()
      WalletScreen(
        stats = stats,
        walletState = walletState,
        isPlayStoreFunMode = isPlayStoreFunMode,
        soundEnabled = soundEnabled,
        onToggleSound = { appViewModel.toggleSound() },
        onAnnounceWallet = { appViewModel.announceWalletOpened() },
        onBackClick = { navController.popBackStack() },
        onCheckConnection = { appViewModel.checkWalletConnection() },
        onStartDeposit = { amount, method -> appViewModel.startHiddenDeposit(amount, method) },
        onDismissCheckout = { appViewModel.dismissCheckoutSheet() },
        onConsumePendingLaunch = { appViewModel.consumePendingLaunch() },
        onLaunchUnavailable = { method -> appViewModel.reportLaunchUnavailable(method) },
        onVerifyPendingDeposit = { appViewModel.verifyPendingDepositIfAny() },
        onSubmitWithdrawal = { amount, bankName, accountNumber, accountName ->
          appViewModel.submitHiddenWithdrawal(amount, bankName, accountNumber, accountName)
        },
        onClearStatus = { appViewModel.clearWalletStatus() },
      )
    }

    composable(WhotRoutes.ROUTE_PRIVACY) {
      PrivacyScreen(onBackClick = { navController.popBackStack() })
    }
  }
}
