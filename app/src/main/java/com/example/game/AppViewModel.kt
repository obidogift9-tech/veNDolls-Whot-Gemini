package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PlayerStatsRepository
import com.example.model.LeaderboardPlayer
import com.example.model.PlayerStats
import com.example.network.CreateDepositRequest
import com.example.network.PaymentBackendClient
import com.example.network.PaymentJsonParser
import com.example.network.PaymentProviderUnavailableException
import com.example.network.VerifyDepositResponse
import com.example.network.WithdrawRequest
import com.example.network.WithdrawResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
  val pendingReference: String? = null,
  val pendingAmount: Int = 0,
  val pendingMethod: String? = null,
  val pendingLaunch: PendingAppLaunch? = null,
  val activeCheckoutUrl: String? = null,
  val statusMessage: String? = null,
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

  val repository = PlayerStatsRepository(application.applicationContext)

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

  fun startHiddenDeposit(amount: Int, method: String) {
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
        val email = "${playerId.take(12)}@vendollswhot.app"
        val httpResponse = api.createDepositRaw(
          endpointUrl = endpoint,
          request = CreateDepositRequest(
            amount = amount,
            method = method,
            playerId = playerId,
            email = email,
          ),
        )
        val rawText = if (httpResponse.isSuccessful) {
          httpResponse.body()?.string()
        } else {
          httpResponse.errorBody()?.string()
        }
        val response = PaymentJsonParser.parseLenient<com.example.network.CreateDepositResponse>(rawText)

        if (!httpResponse.isSuccessful || response.ok == false || response.status.equals("not_connected", ignoreCase = true)) {
          _walletState.update {
            it.copy(
              isLoading = false,
              statusMessage = sanitizeMessage(response.message) ?: "Payment provider not connected yet.",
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
              statusMessage = sanitizeMessage(response.message) ?: "Payment provider not connected yet.",
            )
          }
          return@launch
        }

        val fallbackPackage = response.targetPackage ?: defaultPackageForMethod(method)
        _walletState.update {
          it.copy(
            isLoading = false,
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
      } catch (_: PaymentProviderUnavailableException) {
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = "Payment provider not connected yet.",
          )
        }
      } catch (_: Exception) {
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = "Payment provider not connected yet.",
          )
        }
      }
    }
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
    val ref = _walletState.value.pendingReference ?: return
    if (_walletState.value.isLoading) return
    val endpoint = PaymentBackendClient.endpointUrl
    val api = PaymentBackendClient.service

    viewModelScope.launch {
      _walletState.update { it.copy(isLoading = true) }
      try {
        val httpResponse = api.verifyDepositRaw(
          endpointUrl = endpoint,
          reference = ref,
        )
        val rawText = if (httpResponse.isSuccessful) {
          httpResponse.body()?.string()
        } else {
          httpResponse.errorBody()?.string()
        }
        val verify = PaymentJsonParser.parseLenient<VerifyDepositResponse>(rawText)
        val credited = verify.resolvedAmountCredited
        if (verify.isConfirmedPaid && credited > 0) {
          val verifyRef = verify.reference.ifBlank { ref }
          val newlyCredited = repository.creditVerifiedDeposit(
            reference = verifyRef,
            amount = credited,
          )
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
      } catch (_: Exception) {
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = "Payment provider not connected yet.",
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
    if (_walletState.value.isLoading) return
    val endpoint = PaymentBackendClient.endpointUrl
    val api = PaymentBackendClient.service

    viewModelScope.launch {
      _walletState.update {
        it.copy(
          isLoading = true,
          statusMessage = "Sending ₦$amount payout request to $bankName...",
        )
      }
      try {
        val playerId = repository.getOrCreatePlayerId()
        val httpResponse = api.submitWithdrawalRaw(
          endpointUrl = endpoint,
          request = WithdrawRequest(
            amount = amount,
            bankName = bankName,
            accountNumber = accountNumber,
            accountName = accountName,
            playerId = playerId,
          ),
        )
        val rawText = if (httpResponse.isSuccessful) {
          httpResponse.body()?.string()
        } else {
          httpResponse.errorBody()?.string()
        }
        val response = PaymentJsonParser.parseLenient<WithdrawResponse>(rawText)

        if (!httpResponse.isSuccessful || response.status.equals("not_connected", ignoreCase = true)) {
          _walletState.update {
            it.copy(
              isLoading = false,
              statusMessage = sanitizeMessage(response.message) ?: "Payment provider not connected yet.",
            )
          }
          return@launch
        }

        if (response.isAccepted) {
          val debit = if (response.debitedAmount > 0) response.debitedAmount else amount
          repository.debitVerifiedWithdrawal(debit)
        }
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = sanitizeMessage(response.message) ?: if (response.isAccepted) {
              "₦$amount sent to $bankName ($accountNumber - $accountName)."
            } else {
              "Payment provider not connected yet."
            },
          )
        }
      } catch (_: Exception) {
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = "Payment provider not connected yet.",
          )
        }
      }
    }
  }

  fun clearWalletStatus() {
    _walletState.update { it.copy(statusMessage = null) }
  }

  private fun sanitizeMessage(raw: String?): String? {
    val msg = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (msg.contains("paystack", ignoreCase = true) || msg.contains("http", ignoreCase = true)) {
      return null
    }
    return msg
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
}
