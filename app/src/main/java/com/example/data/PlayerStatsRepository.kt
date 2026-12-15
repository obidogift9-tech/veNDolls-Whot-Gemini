package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.PlayerStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.whotDataStore: DataStore<Preferences> by preferencesDataStore(name = "vendolls_whot_prefs")

class PlayerStatsRepository(private val context: Context) {

  private object Keys {
    val WINS = intPreferencesKey("wins")
    val GAMES = intPreferencesKey("games")
    val BALANCE = intPreferencesKey("balance")
    val OWNER_EARNINGS = intPreferencesKey("owner_earnings")
    val PLAYER_ID = stringPreferencesKey("player_id")
    val VERIFIED_REFS = stringSetPreferencesKey("verified_deposit_refs")
  }

  val playerStatsFlow: Flow<PlayerStats> = context.whotDataStore.data.map { prefs ->
    PlayerStats(
      wins = prefs[Keys.WINS] ?: 0,
      games = prefs[Keys.GAMES] ?: 0,
      balance = prefs[Keys.BALANCE] ?: 0,
      ownerEarnings = prefs[Keys.OWNER_EARNINGS] ?: 0,
    )
  }

  suspend fun getOrCreatePlayerId(): String {
    val existing = context.whotDataStore.data.first()[Keys.PLAYER_ID]
    if (!existing.isNullOrBlank()) return existing
    val generated = UUID.randomUUID().toString()
    context.whotDataStore.edit { prefs ->
      val current = prefs[Keys.PLAYER_ID]
      if (current.isNullOrBlank()) {
        prefs[Keys.PLAYER_ID] = generated
      }
    }
    return context.whotDataStore.data.first()[Keys.PLAYER_ID] ?: generated
  }

  suspend fun creditVerifiedDeposit(reference: String, amount: Int): Boolean {
    if (reference.isBlank() || amount <= 0) return false
    var credited = false
    context.whotDataStore.edit { prefs ->
      val existingRefs = prefs[Keys.VERIFIED_REFS] ?: emptySet()
      if (reference !in existingRefs) {
        val currentBal = prefs[Keys.BALANCE] ?: 0
        prefs[Keys.BALANCE] = currentBal + amount
        prefs[Keys.VERIFIED_REFS] = existingRefs + reference
        credited = true
      }
    }
    return credited
  }

  suspend fun debitVerifiedWithdrawal(amount: Int) {
    if (amount <= 0) return
    context.whotDataStore.edit { prefs ->
      val currentBal = prefs[Keys.BALANCE] ?: 0
      prefs[Keys.BALANCE] = (currentBal - amount).coerceAtLeast(0)
    }
  }

  suspend fun recordMatchResult(stake: Int, playerWon: Boolean): PlayerStats {
    var updated = PlayerStats()
    context.whotDataStore.edit { prefs ->
      val curWins = prefs[Keys.WINS] ?: 0
      val curGames = prefs[Keys.GAMES] ?: 0
      val curBal = prefs[Keys.BALANCE] ?: 0
      val curOwner = prefs[Keys.OWNER_EARNINGS] ?: 0

      val nextWins = curWins + if (playerWon) 1 else 0
      val nextGames = curGames + 1
      var nextBal = curBal
      var nextOwner = curOwner

      if (stake > 0) {
        nextBal = (curBal - stake).coerceAtLeast(0)
        val commission = (stake * 2 * 0.1).toInt()
        val winnerGets = (stake * 2 * 0.9).toInt()
        nextOwner = curOwner + commission
        if (playerWon) {
          nextBal += winnerGets
        }
      }

      prefs[Keys.WINS] = nextWins
      prefs[Keys.GAMES] = nextGames
      prefs[Keys.BALANCE] = nextBal
      prefs[Keys.OWNER_EARNINGS] = nextOwner

      updated = PlayerStats(
        wins = nextWins,
        games = nextGames,
        balance = nextBal,
        ownerEarnings = nextOwner,
      )
    }
    return updated
  }
}
