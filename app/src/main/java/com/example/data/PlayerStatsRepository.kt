package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.FunModeCoins
import com.example.model.MatchResult
import com.example.model.PlayerStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.whotDataStore: DataStore<Preferences> by preferencesDataStore(name = "vendolls_whot_fun_prefs")

class PlayerStatsRepository(private val context: Context) {

  private object Keys {
    val WINS = intPreferencesKey("wins")
    val GAMES = intPreferencesKey("games")
    val COINS = intPreferencesKey("virtual_coins")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
  }

  val soundEnabledFlow: Flow<Boolean> = context.whotDataStore.data.map { prefs ->
    prefs[Keys.SOUND_ENABLED] ?: true
  }

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.whotDataStore.edit { prefs ->
      prefs[Keys.SOUND_ENABLED] = enabled
    }
  }

  val playerStatsFlow: Flow<PlayerStats> = context.whotDataStore.data.map { prefs ->
    PlayerStats(
      wins = prefs[Keys.WINS] ?: 0,
      games = prefs[Keys.GAMES] ?: 0,
      coins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS,
    )
  }

  suspend fun addRewardCoins(amount: Int): Int {
    if (amount <= 0) return FunModeCoins.STARTING_COINS
    var updatedCoins = FunModeCoins.STARTING_COINS
    context.whotDataStore.edit { prefs ->
      val currentCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS
      val nextCoins = currentCoins + amount
      prefs[Keys.COINS] = nextCoins
      updatedCoins = nextCoins
    }
    return updatedCoins
  }

  suspend fun recordMatchResult(result: MatchResult): PlayerStats {
    var updated = PlayerStats()
    context.whotDataStore.edit { prefs ->
      val curWins = prefs[Keys.WINS] ?: 0
      val curGames = prefs[Keys.GAMES] ?: 0
      val curCoins = prefs[Keys.COINS] ?: FunModeCoins.STARTING_COINS

      val nextWins = curWins + if (result == MatchResult.PLAYER_WIN) 1 else 0
      val nextGames = curGames + 1
      val coinsEarned = FunModeCoins.rewardForResult(result)
      val nextCoins = curCoins + coinsEarned

      prefs[Keys.WINS] = nextWins
      prefs[Keys.GAMES] = nextGames
      prefs[Keys.COINS] = nextCoins

      updated = PlayerStats(
        wins = nextWins,
        games = nextGames,
        coins = nextCoins,
      )
    }
    return updated
  }
}
