package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PlayerStatsRepository
import com.example.model.LeaderboardPlayer
import com.example.model.PlayerStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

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
}
