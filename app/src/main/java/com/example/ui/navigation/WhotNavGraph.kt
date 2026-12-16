package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StakeScreen
import com.example.ui.screens.WalletScreen

object WhotRoutes {
  const val ROUTE_SPLASH = "splash"
  const val ROUTE_REGISTER = "register"
  const val ROUTE_LOGIN = "login"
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
  val authState by appViewModel.authState.collectAsStateWithLifecycle()
  val authErrorMessage by appViewModel.authErrorMessage.collectAsStateWithLifecycle()
  val isAuthBusy by appViewModel.isAuthBusy.collectAsStateWithLifecycle()
  val welcomeMessage by appViewModel.welcomeBannerMessage.collectAsStateWithLifecycle()
  val isPlayStoreFunMode = BuildConfig.PLAY_STORE_FUN_MODE

  fun navigateToAuth() {
    val target = if (authState.hasRegisteredAccount) {
      WhotRoutes.ROUTE_LOGIN
    } else {
      WhotRoutes.ROUTE_REGISTER
    }
    navController.navigate(target) {
      launchSingleTop = true
      popUpTo(0) { inclusive = true }
    }
  }

  fun navigateToHomeClearingAuth() {
    navController.navigate(WhotRoutes.ROUTE_DASHBOARD) {
      launchSingleTop = true
      popUpTo(0) { inclusive = true }
    }
  }

  NavHost(
    navController = navController,
    startDestination = WhotRoutes.ROUTE_SPLASH,
  ) {
    composable(WhotRoutes.ROUTE_SPLASH) {
      SplashScreen(
        canProceed = authState.isLoaded,
        onFinished = {
          val destination = when {
            authState.isLoggedIn -> WhotRoutes.ROUTE_DASHBOARD
            authState.hasRegisteredAccount -> WhotRoutes.ROUTE_LOGIN
            else -> WhotRoutes.ROUTE_REGISTER
          }
          navController.navigate(destination) {
            launchSingleTop = true
            popUpTo(WhotRoutes.ROUTE_SPLASH) { inclusive = true }
          }
        },
      )
    }

    composable(WhotRoutes.ROUTE_REGISTER) {
      RegisterScreen(
        hasRegisteredAccount = authState.hasRegisteredAccount,
        isBusy = isAuthBusy,
        errorMessage = authErrorMessage,
        soundEnabled = soundEnabled,
        onToggleSound = { appViewModel.toggleSound() },
        onClearError = { appViewModel.clearAuthError() },
        onRegister = { fullName, phone, pin, confirmPin ->
          appViewModel.registerAccount(
            fullName = fullName,
            phone = phone,
            pin = pin,
            confirmPin = confirmPin,
            onSuccess = { navigateToHomeClearingAuth() },
          )
        },
        onGoToLogin = {
          appViewModel.clearAuthError()
          navController.navigate(WhotRoutes.ROUTE_LOGIN) { launchSingleTop = true }
        },
      )
    }

    composable(WhotRoutes.ROUTE_LOGIN) {
      LoginScreen(
        isBusy = isAuthBusy,
        errorMessage = authErrorMessage,
        soundEnabled = soundEnabled,
        onToggleSound = { appViewModel.toggleSound() },
        onClearError = { appViewModel.clearAuthError() },
        onLogin = { phone, pin ->
          appViewModel.loginAccount(
            phone = phone,
            pin = pin,
            onSuccess = { navigateToHomeClearingAuth() },
          )
        },
        onGoToRegister = {
          appViewModel.clearAuthError()
          navController.navigate(WhotRoutes.ROUTE_REGISTER) { launchSingleTop = true }
        },
      )
    }

    composable(WhotRoutes.ROUTE_DASHBOARD) {
      DashboardScreen(
        stats = stats,
        soundEnabled = soundEnabled,
        welcomeMessage = welcomeMessage,
        onClearWelcome = { appViewModel.clearWelcomeBanner() },
        onToggleSound = { appViewModel.toggleSound() },
        onLogoutConfirmed = {
          appViewModel.logout {
            navController.navigate(WhotRoutes.ROUTE_LOGIN) {
              launchSingleTop = true
              popUpTo(0) { inclusive = true }
            }
          }
        },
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
          if (!authState.isLoggedIn) {
            navigateToAuth()
          } else {
            navController.navigate(WhotRoutes.ROUTE_WALLET) { launchSingleTop = true }
          }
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
        isLoggedIn = authState.isLoggedIn,
        onRequireLogin = { navigateToAuth() },
        onBackClick = { navController.popBackStack() },
        onSelectStake = { stake ->
          if (stake > 0 && !authState.isLoggedIn) {
            navigateToAuth()
          } else {
            navController.navigate(WhotRoutes.gameRoute(stake)) {
              launchSingleTop = true
              popUpTo(WhotRoutes.ROUTE_STAKES) { inclusive = true }
            }
          }
        },
        onOpenWallet = {
          if (!authState.isLoggedIn) {
            navigateToAuth()
          } else {
            navController.navigate(WhotRoutes.ROUTE_WALLET) { launchSingleTop = true }
          }
        },
      )
    }

    composable(
      route = WhotRoutes.ROUTE_GAME,
      arguments = listOf(navArgument("stake") { type = NavType.IntType }),
    ) { backStackEntry ->
      val stake = backStackEntry.arguments?.getInt("stake") ?: 0
      LaunchedEffect(stake, authState.isLoaded, authState.isLoggedIn) {
        if (stake > 0 && authState.isLoaded && !authState.isLoggedIn) {
          navigateToAuth()
        }
      }
      val gameViewModel: WhotGameViewModel = viewModel(
        factory = WhotGameViewModel.Factory(
          repository = appViewModel.repository,
          stake = stake,
          soundManager = appViewModel.soundManager,
          onMatchRecorded = { updatedStats, ownerAdded, matchStake, matchResult ->
            appViewModel.syncMatchResultBestEffort(updatedStats, ownerAdded, matchStake, matchResult)
          },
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
        isLoggedIn = !authState.isLoaded || authState.isLoggedIn,
        soundEnabled = soundEnabled,
        onToggleSound = { appViewModel.toggleSound() },
        onAnnounceWallet = { appViewModel.announceWalletOpened() },
        onRequireLogin = { navigateToAuth() },
        onLogoutConfirmed = {
          appViewModel.logout {
            navController.navigate(WhotRoutes.ROUTE_LOGIN) {
              launchSingleTop = true
              popUpTo(0) { inclusive = true }
            }
          }
        },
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
