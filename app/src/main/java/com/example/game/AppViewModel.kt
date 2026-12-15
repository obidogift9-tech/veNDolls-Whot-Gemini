package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PlayerStatsRepository
import com.example.model.LeaderboardPlayer
import com.example.model.PlayerStats
import com.example.network.CreateDepositRequest
import com.example.network.PaymentBackendClient
import com.example.network.WithdrawRequest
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
  val appIntentUri: String?,
  val targetPackage: String?,
)

data class WalletUiState(
  val isLoading: Boolean = false,
  val pendingReference: String? = null,
  val pendingAmount: Int = 0,
  val pendingMethod: String? = null,
  val pendingLaunch: PendingAppLaunch? = null,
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
    val api = PaymentBackendClient.createServiceOrNull()
    if (api == null) {
      _walletState.update {
        it.copy(
          statusMessage = "Backend payment server not connected yet. Set PAYMENT_BACKEND_URL on build. No demo balance added.",
        )
      }
      return
    }

    viewModelScope.launch {
      _walletState.update {
        it.copy(
          isLoading = true,
          statusMessage = "Connecting to $method for ₦$amount...",
        )
      }
      try {
        val playerId = repository.getOrCreatePlayerId()
        val response = api.createDeposit(
          CreateDepositRequest(
            amount = amount,
            method = method,
            playerId = playerId,
          )
        )
        _walletState.update {
          it.copy(
            isLoading = false,
            pendingReference = response.reference,
            pendingAmount = amount,
            pendingMethod = method,
            pendingLaunch = PendingAppLaunch(
              reference = response.reference,
              amount = amount,
              method = method,
              appIntentUri = response.appIntentUri,
              targetPackage = response.targetPackage,
            ),
            statusMessage = response.message ?: "Confirm ₦$amount inside $method to complete deposit.",
          )
        }
      } catch (e: Exception) {
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = "Could not start $method payment: ${e.localizedMessage ?: "Network error"}",
          )
        }
      }
    }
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
    val api = PaymentBackendClient.createServiceOrNull() ?: return

    viewModelScope.launch {
      _walletState.update { it.copy(isLoading = true) }
      try {
        val verify = api.verifyDeposit(ref)
        if (verify.verified && verify.amountCredited > 0) {
          val newlyCredited = repository.creditVerifiedDeposit(
            reference = verify.reference,
            amount = verify.amountCredited,
          )
          _walletState.update {
            it.copy(
              isLoading = false,
              pendingReference = null,
              pendingAmount = 0,
              pendingMethod = null,
              statusMessage = if (newlyCredited) {
                "Payment verified! ₦${verify.amountCredited} added to your balance."
              } else {
                "Payment already verified."
              },
            )
          }
        } else {
          _walletState.update {
            it.copy(
              isLoading = false,
              statusMessage = verify.message ?: "Payment status: ${verify.status}. Waiting for confirmation.",
            )
          }
        }
      } catch (e: Exception) {
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = "Verification check failed: ${e.localizedMessage ?: "Try again"}",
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
    val api = PaymentBackendClient.createServiceOrNull()
    if (api == null) {
      _walletState.update {
        it.copy(
          statusMessage = "Backend payout server not connected yet. Set PAYMENT_BACKEND_URL on build.",
        )
      }
      return
    }

    viewModelScope.launch {
      _walletState.update {
        it.copy(
          isLoading = true,
          statusMessage = "Sending ₦$amount payout request to $bankName...",
        )
      }
      try {
        val playerId = repository.getOrCreatePlayerId()
        val response = api.submitWithdrawal(
          WithdrawRequest(
            amount = amount,
            bankName = bankName,
            accountNumber = accountNumber,
            accountName = accountName,
            playerId = playerId,
          )
        )
        if (response.accepted) {
          val debit = if (response.debitedAmount > 0) response.debitedAmount else amount
          repository.debitVerifiedWithdrawal(debit)
        }
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = response.message ?: if (response.accepted) {
              "₦$amount sent to $bankName ($accountNumber - $accountName)."
            } else {
              "Withdrawal status: ${response.status}"
            },
          )
        }
      } catch (e: Exception) {
        _walletState.update {
          it.copy(
            isLoading = false,
            statusMessage = "Withdrawal failed: ${e.localizedMessage ?: "Network error"}",
          )
        }
      }
    }
  }

  fun clearWalletStatus() {
    _walletState.update { it.copy(statusMessage = null) }
  }
}
