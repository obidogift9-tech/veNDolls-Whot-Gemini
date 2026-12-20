package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.WhotSoundManager
import com.example.data.PlayerStatsRepository
import com.example.model.LeaderboardPlayer
import com.example.model.PlayerStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

  val repository = PlayerStatsRepository(application.applicationContext)
  val soundManager = WhotSoundManager(application.applicationContext)

  val soundEnabled: StateFlow<Boolean> = repository.soundEnabledFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.Eagerly,
    initialValue = true,
  )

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
        name = if (playerStats.wins == 0) "You - Win 1 game to climb" else "You",
        wins = playerStats.wins,
        isCurrentUser = true,
      ),
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptyList(),
  )

  private val _homeFeedbackMessage = MutableStateFlow<String?>(null)
  val homeFeedbackMessage: StateFlow<String?> = _homeFeedbackMessage.asStateFlow()

  init {
    viewModelScope.launch {
      repository.soundEnabledFlow.collect { enabled ->
        soundManager.setSoundEnabled(enabled)
      }
    }
  }

  fun toggleSound() {
    viewModelScope.launch {
      val next = !soundEnabled.value
      soundManager.setSoundEnabled(next)
      repository.setSoundEnabled(next)
      if (next) {
        soundManager.speak("Sound On")
      }
    }
  }

  fun awardFreeCoinsFromAd(amount: Int) {
    if (amount <= 0) return
    viewModelScope.launch {
      val totalCoins = repository.addRewardCoins(amount)
      _homeFeedbackMessage.value = "+$amount free virtual coins earned! Total: $totalCoins coins."
      soundManager.speak("Congratulations! You earned $amount free virtual coins.")
    }
  }

  fun showHomeFeedback(message: String) {
    _homeFeedbackMessage.value = message
  }

  fun clearHomeFeedback() {
    _homeFeedbackMessage.value = null
  }

  override fun onCleared() {
    soundManager.shutdown()
    super.onCleared()
  }
}
