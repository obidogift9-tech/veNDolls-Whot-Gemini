package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.audio.WhotSoundManager
import com.example.data.AuthActionResult
import com.example.data.PlayerStatsRepository
import com.example.model.AuthState
import com.example.model.LeaderboardPlayer
import com.example.model.MatchResult
import com.example.model.PlayerStats
import com.example.network.AccountSyncRequest
import com.example.network.CreateDepositRequest
import com.example.network.CreateDepositResponse
import com.example.network.GetBalanceResponse
import com.example.network.MatchSyncRequest
import com.example.network.PaymentBackendClient
import com.example.network.PaymentJsonParser
import com.example.network.PaymentProviderUnavailableException
import com.example.network.VerifyDepositResponse
import com.example.network.WithdrawRequest
import com.example.network.WithdrawResponse
import com.example.security.PinHasher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import retrofit2.Response
import java.io.IOException

enum class ProviderConnectionStatus {
  CHECKING,
  CONNECTED,
  DISCONNECTED,
  ERROR,
}

data class PendingAppLaunch(
  val reference: String,
  val amount: Int,
  val method: String,
  val checkoutUrl: String?,
  val appIntentUri: String?,
  val targetPackage: String?,
)

data class WalletUiState(
  val isLoading: Boolean = false,
  val connectionStatus: ProviderConnectionStatus = ProviderConnectionStatus.CHECKING,
  val pendingReference: String? = null,
  val pendingAmount: Int = 0,
  val pendingMethod: String? = null,
  val pendingLaunch: PendingAppLaunch? = null,
  val activeCheckoutUrl: String? = null,
  val statusMessage: String? = null,
  val withdrawFeedback: String? = null,
  val withdrawFeedbackIsError: Boolean = false,
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

  val repository = PlayerStatsRepository(application.applicationContext)
  val soundManager = WhotSoundManager(application.applicationContext)

  val soundEnabled: StateFlow<Boolean> = repository.soundEnabledFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.Eagerly,
    initialValue = true,
  )

  val authState: StateFlow<AuthState> = repository.authStateFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.Eagerly,
    initialValue = AuthState(),
  )

  private val _authErrorMessage = MutableStateFlow<String?>(null)
  val authErrorMessage: StateFlow<String?> = _authErrorMessage.asStateFlow()

  private val _isAuthBusy = MutableStateFlow(false)
  val isAuthBusy: StateFlow<Boolean> = _isAuthBusy.asStateFlow()

  private val _welcomeBannerMessage = MutableStateFlow<String?>(null)
  val welcomeBannerMessage: StateFlow<String?> = _welcomeBannerMessage.asStateFlow()

  init {
    viewModelScope.launch {
      repository.soundEnabledFlow.collect { enabled ->
        soundManager.setSoundEnabled(enabled)
      }
    }
  }

  fun clearAuthError() {
    _authErrorMessage.value = null
  }

  fun clearWelcomeBanner() {
    _welcomeBannerMessage.value = null
  }

  fun registerAccount(
    fullName: String,
    phone: String,
    pin: String,
    confirmPin: String,
    onSuccess: () -> Unit,
  ) {
    if (_isAuthBusy.value) return
    val cleanName = fullName.trim()
    val cleanPhone = phone.trim()

    when {
      cleanName.isEmpty() -> {
        _authErrorMessage.value = "Enter your full name."
        return
      }
      !PinHasher.isValidNigerianPhone(cleanPhone) -> {
        _authErrorMessage.value = "Phone number must be 11 digits."
        return
      }
      !PinHasher.isValidPin(pin) -> {
        _authErrorMessage.value = "PIN must be 4 digits."
        return
      }
      pin != confirmPin -> {
        _authErrorMessage.value = "PINs do not match."
        return
      }
    }

    viewModelScope.launch {
      _isAuthBusy.value = true
      _authErrorMessage.value = null
      when (val result = repository.registerAccount(cleanName, cleanPhone, pin)) {
        is AuthActionResult.Success -> {
          val account = result.account
          _isAuthBusy.value = false
          _welcomeBannerMessage.value = "Welcome, ${account.fullName}!"
          syncAccountBestEffort(account.playerId, account.phone, account.fullName, account.pinHash)
          onSuccess()
        }
        is AuthActionResult.Error -> {
          _isAuthBusy.value = false
          _authErrorMessage.value = result.message
        }
      }
    }
  }

  fun loginAccount(
    phone: String,
    pin: String,
    onSuccess: () -> Unit,
  ) {
    if (_isAuthBusy.value) return
    val cleanPhone = phone.trim()
    if (!PinHasher.isValidNigerianPhone(cleanPhone) || !PinHasher.isValidPin(pin)) {
      _authErrorMessage.value = "Wrong phone or PIN. Try again."
      return
    }

    viewModelScope.launch {
      _isAuthBusy.value = true
      _authErrorMessage.value = null
      when (val result = repository.loginAccount(cleanPhone, pin)) {
        is AuthActionResult.Success -> {
          val account = result.account
          _isAuthBusy.value = false
          _walletState.value = WalletUiState()
          _welcomeBannerMessage.value = "Welcome back, ${account.fullName}"
          syncAccountBestEffort(account.playerId, account.phone, account.fullName, account.pinHash)
          onSuccess()
        }
        is AuthActionResult.Error -> {
          _isAuthBusy.value = false
          _authErrorMessage.value = result.message
        }
      }
    }
  }

  fun logout(onLoggedOut: () -> Unit) {
    viewModelScope.launch {
      repository.logout()
      _walletState.value = WalletUiState()
      _welcomeBannerMessage.value = null
      _authErrorMessage.value = null
      onLoggedOut()
    }
  }

  private fun syncAccountBestEffort(
    playerId: String,
    phone: String,
    fullName: String,
    pinHash: String,
  ) {
    if (BuildConfig.PLAY_STORE_FUN_MODE) return
    viewModelScope.launch {
      runCatching {
        PaymentBackendClient.service.syncAccountRaw(
          endpointUrl = PaymentBackendClient.endpointUrl,
          request = AccountSyncRequest(
            playerId = playerId,
            phone = phone,
            fullName = fullName,
            pinHash = pinHash,
          ),
        )
      }
    }
  }

  fun syncMatchResultBestEffort(
    stats: PlayerStats,
    ownerEarningsAdded: Int,
    stake: Int,
    result: MatchResult,
  ) {
    if (BuildConfig.PLAY_STORE_FUN_MODE || !authState.value.isLoggedIn) return
    val account = authState.value.currentAccount ?: return
    viewModelScope.launch {
      runCatching {
        PaymentBackendClient.service.syncMatchRaw(
          endpointUrl = PaymentBackendClient.endpointUrl,
          request = MatchSyncRequest(
            playerId = account.playerId,
            phone = account.phone,
            fullName = account.fullName,
            wins = stats.wins,
            games = stats.games,
            balance = stats.balance,
            ownerEarnings = stats.ownerEarnings,
            ownerEarningsAdded = ownerEarningsAdded,
            stake = stake,
            result = result.name,
          ),
        )
      }
    }
  }

  fun toggleSound() {
    val next = !soundEnabled.value
    soundManager.setSoundEnabled(next)
    viewModelScope.launch {
      repository.setSoundEnabled(next)
    }
  }

  fun announceWalletOpened() {
    if (BuildConfig.PLAY_STORE_FUN_MODE || !authState.value.isLoggedIn) return
    viewModelScope.launch {
      val balance = repository.playerStatsFlow.first().balance
      soundManager.speak("Welcome to your Wallet. Your balance is $balance Naira.")
    }
  }

  val stats: StateFlow<PlayerStats> = repository.playerStatsFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = PlayerStats(),
  )

  val leaderboard: StateFlow<List<LeaderboardPlayer>> = stats.map { playerStats ->
    listOf(
      LeaderboardPlayer(rankLabel = "1", name = "Champion", wins = 120),
      LeaderboardPlayer(rankLabel = "2", name = "Star Player", wins = 95),
      LeaderboardPlayer(rankLabel = "3", name = "Rising Star", wins = 80),
      LeaderboardPlayer(
        rankLabel = "YOU",
        name = if (playerStats.wins == 0) "You - Play 1 real game to enter" else "You",
        wins = playerStats.wins,
        isCurrentUser = true,
      ),
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptyList(),
  )

  private val _walletState = MutableStateFlow(WalletUiState())
  val walletState: StateFlow<WalletUiState> = _walletState.asStateFlow()

  fun checkWalletConnection() {
    val endpoint = PaymentBackendClient.endpointUrl
    val api = PaymentBackendClient.service

    viewModelScope.launch {
      _walletState.update { it.copy(connectionStatus = ProviderConnectionStatus.CHECKING) }
      try {
        val playerId = repository.getOrCreatePlayerId()
        val httpResponse = api.getBalanceRaw(
          endpointUrl = endpoint,
          action = "get-balance",
          playerId = playerId,
        )
        val rawText = extractBodyText(httpResponse)
        val balanceResponse = PaymentJsonParser.parseLenient<GetBalanceResponse>(rawText)
        val nextStatus = if (httpResponse.isSuccessful && balanceResponse.ok && balanceResponse.keyConnected) {
          ProviderConnectionStatus.CONNECTED
        } else {
          ProviderConnectionStatus.DISCONNECTED
        }
        _walletState.update { it.copy(connectionStatus = nextStatus) }
      } catch (_: Exception) {
        _walletState.update { it.copy(connectionStatus = ProviderConnectionStatus.ERROR) }
      }
    }
  }

  fun startHiddenDeposit(amount: Int, method: String) {
    if (!authState.value.isLoggedIn) {
      _walletState.update { it.copy(statusMessage = "Please login first.") }
      return
    }
    if (_walletState.value.isLoading) return
    val endpoint = PaymentBackendClient.endpointUrl
    val api = PaymentBackendClient.service

    viewModelScope.launch {
      _walletState.update {
        it.copy(
          isLoading = true,
          statusMessage = "Connecting to ${displayMethodName(method)} for ₦$amount...",
        )
      }
      try {
        val playerId = repository.getOrCreatePlayerId()
        val emailLocal = playerId.replace("-", "").take(12).ifBlank { "player" }
        val email = "$emailLocal@vendollswhot.app"

        var (httpResponse, response) = callInitialize(
          api = api,
          endpoint = endpoint,
          action = "initialize",
          amount = amount,
          method = method,
          playerId = playerId,
          email = email,
        )

        if (response.status.equals("unknown_action", ignoreCase = true)) {
          val fallback = callInitialize(
            api = api,
            endpoint = endpoint,
            action = "start-deposit",
            amount = amount,
            method = method,
            playerId = playerId,
            email = email,
          )
          httpResponse = fallback.first
          response = fallback.second
        }

        if (!httpResponse.isSuccessful || response.ok == false) {
          _walletState.update {
            it.copy(
              isLoading = false,
              statusMessage = sanitizeMessage(response.message)
                ?: "Unable to start payment right now (HTTP ${httpResponse.code()}). Try again.",
            )
          }
          return@launch
        }

        val reference = response.reference
        val checkoutUrl = response.resolvedCheckoutUrl
        val appUri = response.resolvedAppUri
        if (reference.isBlank() || (checkoutUrl == null && appUri == null)) {
          _walletState.update {
            it.copy(
              isLoading = false,
              statusMessage = sanitizeMessage(response.message)
                ?: "Unable to start payment right now. Try again.",
            )
          }
          return@launch
        }

        val fallbackPackage = response.targetPackage ?: defaultPackageForMethod(method)
        _walletState.update {
          it.copy(
            isLoading = false,
            connectionStatus = ProviderConnectionStatus.CONNECTED,
            pendingReference = reference,
            pendingAmount = amount,
            pendingMethod = method,
            activeCheckoutUrl = checkoutUrl,
            pendingLaunch = if (checkoutUrl == null) {
              PendingAppLaunch(
                reference = reference,
                amount = amount,
                method = displayMethodName(method),
                checkoutUrl = null,
                appIntentUri = appUri,
                targetPackage = fallbackPackage,
              )
            } else {
              null
            },
            statusMessage = null,
          )
        }
      } catch (e: PaymentProviderUnavailableException) {
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = e.message ?: "Payment server returned an unexpected response. Try again.",
          )
        }
      } catch (_: IOException) {
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = "Could not reach payment server. Check your internet connection and try again.",
          )
        }
      } catch (_: Exception) {
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = "Unable to start payment right now. Try again.",
          )
        }
      }
    }
  }

  private suspend fun callInitialize(
    api: com.example.network.PaymentApiService,
    endpoint: String,
    action: String,
    amount: Int,
    method: String,
    playerId: String,
    email: String,
  ): Pair<Response<ResponseBody>, CreateDepositResponse> {
    val currentAccount = authState.value.currentAccount
    var httpResponse = api.createDepositRaw(
      endpointUrl = endpoint,
      action = action,
      request = CreateDepositRequest(
        action = action,
        amount = amount,
        method = method,
        playerId = playerId,
        email = email,
        phone = currentAccount?.phone,
        fullName = currentAccount?.fullName,
      ),
    )
    var rawText = extractBodyText(httpResponse)

    if (PaymentJsonParser.extractJsonCandidate(rawText) == null) {
      httpResponse = api.createDepositGet(
        endpointUrl = endpoint,
        action = action,
        amount = amount,
        method = method,
        playerId = playerId,
        email = email,
      )
      rawText = extractBodyText(httpResponse)
    }

    val parsed = PaymentJsonParser.parseLenient<CreateDepositResponse>(rawText)
    return httpResponse to parsed
  }

  fun dismissCheckoutSheet() {
    _walletState.update { it.copy(activeCheckoutUrl = null) }
    verifyPendingDepositIfAny()
  }

  fun consumePendingLaunch() {
    _walletState.update { it.copy(pendingLaunch = null) }
  }

  fun reportLaunchUnavailable(method: String) {
    _walletState.update {
      it.copy(
        statusMessage = "Open $method on your device to finish confirming payment, then return here to verify.",
      )
    }
  }

  fun verifyPendingDepositIfAny() {
    if (!authState.value.isLoggedIn) return
    val ref = _walletState.value.pendingReference ?: return
    if (_walletState.value.isLoading) return
    val endpoint = PaymentBackendClient.endpointUrl
    val api = PaymentBackendClient.service
    val pendingAmt = _walletState.value.pendingAmount

    viewModelScope.launch {
      _walletState.update { it.copy(isLoading = true) }
      try {
        val playerId = repository.getOrCreatePlayerId()
        var httpResponse = api.verifyDepositRaw(
          endpointUrl = endpoint,
          action = "verify",
          reference = ref,
          playerId = playerId,
        )
        var rawText = extractBodyText(httpResponse)
        var verify = PaymentJsonParser.parseLenient<VerifyDepositResponse>(rawText)

        if (verify.status.equals("unknown_action", ignoreCase = true)) {
          httpResponse = api.verifyDepositRaw(
            endpointUrl = endpoint,
            action = "confirm-deposit",
            reference = ref,
            playerId = playerId,
          )
          rawText = extractBodyText(httpResponse)
          verify = PaymentJsonParser.parseLenient<VerifyDepositResponse>(rawText)
        }

        val credited = if (verify.resolvedAmountCredited > 0) {
          verify.resolvedAmountCredited
        } else if (verify.isConfirmedPaid && pendingAmt > 0) {
          pendingAmt
        } else {
          0
        }

        if (verify.isConfirmedPaid && credited > 0) {
          val verifyRef = verify.reference.ifBlank { ref }
          val newlyCredited = repository.creditVerifiedDeposit(
            reference = verifyRef,
            amount = credited,
          )
          if (newlyCredited) {
            val newBalance = repository.playerStatsFlow.first().balance
            soundManager.speak("Deposit successful! Your new balance is $newBalance Naira.")
          }
          _walletState.update {
            it.copy(
              isLoading = false,
              pendingReference = null,
              pendingAmount = 0,
              pendingMethod = null,
              activeCheckoutUrl = null,
              statusMessage = if (newlyCredited) {
                "Payment verified! ₦$credited added to your balance."
              } else {
                "Payment already verified."
              },
            )
          }
        } else {
          _walletState.update {
            it.copy(
              isLoading = false,
              statusMessage = sanitizeMessage(verify.message) ?: "Payment not confirmed yet.",
            )
          }
        }
      } catch (e: PaymentProviderUnavailableException) {
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = e.message ?: "Payment server returned an unexpected response. Try again.",
          )
        }
      } catch (_: IOException) {
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = "Could not reach payment server. Check your internet connection and try again.",
          )
        }
      } catch (_: Exception) {
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = "Payment not confirmed yet. Try again.",
          )
        }
      }
    }
  }

  fun submitHiddenWithdrawal(
    amount: Int,
    bankName: String,
    accountNumber: String,
    accountName: String,
  ) {
    if (!authState.value.isLoggedIn) {
      _walletState.update {
        it.copy(
          statusMessage = "Please login first.",
          withdrawFeedback = "Please login first.",
          withdrawFeedbackIsError = true,
        )
      }
      return
    }
    if (amount !in 100..100_000) {
      val msg = "Enter amount between ₦100 and ₦100,000."
      _walletState.update {
        it.copy(statusMessage = msg, withdrawFeedback = msg, withdrawFeedbackIsError = true)
      }
      return
    }
    if (accountNumber.length != 10 || !accountNumber.all { it.isDigit() }) {
      val msg = "Wrong account number"
      _walletState.update {
        it.copy(statusMessage = msg, withdrawFeedback = msg, withdrawFeedbackIsError = true)
      }
      return
    }
    if (_walletState.value.isLoading) return

    val endpoint = PaymentBackendClient.endpointUrl
    val api = PaymentBackendClient.service

    viewModelScope.launch {
      val currentBalance = repository.playerStatsFlow.first().balance
      if (amount > currentBalance) {
        val msg = "Not enough balance"
        _walletState.update {
          it.copy(statusMessage = msg, withdrawFeedback = msg, withdrawFeedbackIsError = true)
        }
        return@launch
      }

      val bankLabel = bankName.trim()
      val sendingMsg = "Sending ₦$amount to your $bankLabel account... Please wait..."
      _walletState.update {
        it.copy(
          isLoading = true,
          statusMessage = sendingMsg,
          withdrawFeedback = sendingMsg,
          withdrawFeedbackIsError = false,
        )
      }
      try {
        val playerId = repository.getOrCreatePlayerId()
        val currentAccount = authState.value.currentAccount
        val httpResponse = api.submitWithdrawalRaw(
          endpointUrl = endpoint,
          action = "withdraw-auto",
          request = WithdrawRequest(
            action = "withdraw-auto",
            amount = amount,
            bankName = bankLabel,
            accountNumber = accountNumber,
            accountName = accountName.trim(),
            playerId = playerId,
            phone = currentAccount?.phone,
            fullName = currentAccount?.fullName,
            loggedIn = true,
          ),
        )
        val rawText = extractBodyText(httpResponse)
        val response = PaymentJsonParser.parseLenient<WithdrawResponse>(rawText)

        if (httpResponse.isSuccessful && response.isAccepted) {
          val debit = if (response.debitedAmount > 0) response.debitedAmount else amount
          repository.debitVerifiedWithdrawal(debit)
          val successMsg = "Withdrawal successful! ₦$debit sent to your $bankLabel account."
          soundManager.speak("Withdrawal successful! $debit Naira sent to your $bankLabel account.")
          _walletState.update {
            it.copy(
              isLoading = false,
              statusMessage = successMsg,
              withdrawFeedback = successMsg,
              withdrawFeedbackIsError = false,
            )
          }
          return@launch
        }

        val errMsg = sanitizeMessage(response.message)
          ?: "Transfer failed, money returned to Balance"
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = errMsg,
            withdrawFeedback = errMsg,
            withdrawFeedbackIsError = true,
          )
        }
      } catch (e: PaymentProviderUnavailableException) {
        val errMsg = e.message ?: "Transfer failed, money returned to Balance"
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = errMsg,
            withdrawFeedback = errMsg,
            withdrawFeedbackIsError = true,
          )
        }
      } catch (_: IOException) {
        val errMsg = "Could not reach payment server. Check your internet connection and try again."
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = errMsg,
            withdrawFeedback = errMsg,
            withdrawFeedbackIsError = true,
          )
        }
      } catch (_: Exception) {
        val errMsg = "Transfer failed, money returned to Balance"
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = errMsg,
            withdrawFeedback = errMsg,
            withdrawFeedbackIsError = true,
          )
        }
      }
    }
  }

  fun clearWalletStatus() {
    _walletState.update { it.copy(statusMessage = null) }
  }

  private fun extractBodyText(httpResponse: Response<ResponseBody>): String? {
    return if (httpResponse.isSuccessful) {
      httpResponse.body()?.string()
    } else {
      httpResponse.errorBody()?.string()
    }
  }

  private fun sanitizeMessage(raw: String?): String? {
    val msg = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (msg.contains("not connected", ignoreCase = true)) {
      return "Unable to start payment right now. Try again."
    }
    val cleaned = msg
      .replace(Regex("https?://\\S+", RegexOption.IGNORE_CASE), "")
      .replace(Regex("\\bpaystack\\b", RegexOption.IGNORE_CASE), "payment provider")
      .trim()
    return cleaned.takeIf { it.isNotEmpty() }
  }

  private fun displayMethodName(method: String): String = when (method) {
    "opay_business" -> "OPay"
    "palmpay" -> "PalmPay"
    "moniepoint" -> "Moniepoint"
    "bank_transfer" -> "Bank Transfer"
    else -> method
  }

  private fun defaultPackageForMethod(method: String): String? = when (method) {
    "opay_business" -> "team.opay.pay"
    "palmpay" -> "com.transsnet.palmpay"
    "moniepoint" -> "com.moniepoint.personal"
    else -> null
  }

  override fun onCleared() {
    soundManager.shutdown()
    super.onCleared()
  }
}
