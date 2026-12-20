package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.WhotSoundManager
import com.example.data.PlayerStatsRepository
import com.example.model.DailyChallenge
import com.example.model.DailyChallengeCatalog
import com.example.model.GameId
import com.example.model.HubStats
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

  val hubStats: StateFlow<HubStats> = repository.hubStatsFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = HubStats(),
  )

  val stats: StateFlow<PlayerStats> = repository.playerStatsFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = PlayerStats(),
  )

  val dailyChallenges: StateFlow<List<DailyChallenge>> = hubStats.map { hs ->
    DailyChallengeCatalog.challengesForDate(
      dateKey = hs.dailyDate.ifBlank { DailyChallengeCatalog.todayKey() },
      completedIds = hs.dailyCompletedIds,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = DailyChallengeCatalog.challengesForDate(DailyChallengeCatalog.todayKey(), emptySet()),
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

  fun leaderboardFor(gameFilter: GameId?): List<LeaderboardPlayer> {
    val s = hubStats.value
    return when (gameFilter) {
      null -> listOf(
        LeaderboardPlayer("1", "Lagos King", 180),
        LeaderboardPlayer("2", "Owerri Boss", 142),
        LeaderboardPlayer("3", "Abuja Star", 105),
        LeaderboardPlayer("YOU", if (s.wins == 0) "You — Win 1 game to climb" else "You (Total Wins)", s.wins, isCurrentUser = true),
      )
      GameId.WHOT -> listOf(
        LeaderboardPlayer("1", "Whot Master", 120),
        LeaderboardPlayer("2", "Card Shark", 95),
        LeaderboardPlayer("3", "Market Boss", 72),
        LeaderboardPlayer("YOU", "You (Whot Wins)", s.whotWins, isCurrentUser = true),
      )
      GameId.HUSTLE -> listOf(
        LeaderboardPlayer("1", "Lekki Chief", 18),
        LeaderboardPlayer("2", "VI Mogul", 12),
        LeaderboardPlayer("3", "Ikeja Oga", 7),
        LeaderboardPlayer("YOU", "You (Hustle Level)", s.hustleLevel, isCurrentUser = true),
      )
      GameId.BUS_RUN -> listOf(
        LeaderboardPlayer("1", "Danfo Legend", 450),
        LeaderboardPlayer("2", "Bridge Pro", 310),
        LeaderboardPlayer("3", "Yaba Speed", 190),
        LeaderboardPlayer("YOU", "You (Best Score)", s.busBestScore, isCurrentUser = true),
      )
      GameId.PENALTY -> listOf(
        LeaderboardPlayer("1", "Top Striker", 5),
        LeaderboardPlayer("2", "Golden Boot", 4),
        LeaderboardPlayer("3", "Net Shaker", 3),
        LeaderboardPlayer("YOU", "You (Best Goals / 5)", s.penaltyBestGoals, isCurrentUser = true),
      )
      GameId.LUDO -> listOf(
        LeaderboardPlayer("1", "Dice Ruler", 64),
        LeaderboardPlayer("2", "Safe Star", 41),
        LeaderboardPlayer("3", "Home Runner", 25),
        LeaderboardPlayer("YOU", "You (Ludo Wins)", s.ludoWins, isCurrentUser = true),
      )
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
      soundManager.playCoinChime()
      _homeFeedbackMessage.value = "+$amount free virtual coins earned! Total: $totalCoins coins."
      soundManager.speak("Sweet! Alert just enter! $amount free virtual coins added.")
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
