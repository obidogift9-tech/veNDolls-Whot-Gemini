package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AuthState
import com.example.model.MatchResult
import com.example.model.MatchSettlement
import com.example.model.PlayerStats
import com.example.model.UserAccount
import com.example.network.PaymentJsonParser
import com.example.security.PinHasher
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.whotDataStore: DataStore<Preferences> by preferencesDataStore(name = "vendolls_whot_prefs")

sealed class AuthActionResult {
  data class Success(val account: UserAccount) : AuthActionResult()
  data class Error(val message: String) : AuthActionResult()
}

class PlayerStatsRepository(private val context: Context) {

  private object Keys {
    val WINS = intPreferencesKey("wins")
    val GAMES = intPreferencesKey("games")
    val BALANCE = intPreferencesKey("balance")
    val OWNER_EARNINGS = intPreferencesKey("owner_earnings")
    val PLAYER_ID = stringPreferencesKey("player_id")
    val VERIFIED_REFS = stringSetPreferencesKey("verified_deposit_refs")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val ACCOUNTS_JSON = stringPreferencesKey("accounts_json")
    val ACTIVE_PHONE = stringPreferencesKey("active_phone")
    val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
  }

  private val accountsAdapter: JsonAdapter<Map<String, StoredAccountRecord>> by lazy {
    val mapType = Types.newParameterizedType(
      Map::class.java,
      String::class.java,
      StoredAccountRecord::class.java,
    )
    PaymentJsonParser.moshi.adapter(mapType)
  }

  val soundEnabledFlow: Flow<Boolean> = context.whotDataStore.data.map { prefs ->
    prefs[Keys.SOUND_ENABLED] ?: true
  }

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.whotDataStore.edit { prefs ->
      prefs[Keys.SOUND_ENABLED] = enabled
    }
  }

  val authStateFlow: Flow<AuthState> = context.whotDataStore.data.map { prefs ->
    val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
    val activePhone = prefs[Keys.ACTIVE_PHONE].orEmpty()
    val loggedInFlag = prefs[Keys.IS_LOGGED_IN] ?: false
    val activeRecord = accounts[activePhone]
    val isLoggedIn = loggedInFlag && activeRecord != null

    AuthState(
      isLoaded = true,
      hasRegisteredAccount = accounts.isNotEmpty(),
      isLoggedIn = isLoggedIn,
      currentAccount = if (isLoggedIn) activeRecord?.toDomain() else null,
    )
  }

  val playerStatsFlow: Flow<PlayerStats> = context.whotDataStore.data.map { prefs ->
    val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
    val activePhone = prefs[Keys.ACTIVE_PHONE].orEmpty()
    val activeRecord = accounts[activePhone]
    if (activeRecord != null) {
      PlayerStats(
        wins = activeRecord.wins,
        games = activeRecord.games,
        balance = activeRecord.balance,
        ownerEarnings = activeRecord.ownerEarnings,
      )
    } else {
      PlayerStats(
        wins = prefs[Keys.WINS] ?: 0,
        games = prefs[Keys.GAMES] ?: 0,
        balance = prefs[Keys.BALANCE] ?: 0,
        ownerEarnings = prefs[Keys.OWNER_EARNINGS] ?: 0,
      )
    }
  }

  suspend fun registerAccount(
    fullName: String,
    phone: String,
    pin: String,
  ): AuthActionResult {
    val cleanName = fullName.trim()
    val cleanPhone = phone.trim()
    if (cleanName.isEmpty()) {
      return AuthActionResult.Error("Enter your full name.")
    }
    if (!PinHasher.isValidNigerianPhone(cleanPhone)) {
      return AuthActionResult.Error("Enter a valid 11-digit Nigerian phone number.")
    }
    if (!PinHasher.isValidPin(pin)) {
      return AuthActionResult.Error("PIN must be 4 digits.")
    }

    val pinHash = PinHasher.hashPin(pin)
    var actionResult: AuthActionResult = AuthActionResult.Error("Could not create account.")

    context.whotDataStore.edit { prefs ->
      val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON]).toMutableMap()
      if (accounts.containsKey(cleanPhone)) {
        actionResult = AuthActionResult.Error("Phone number already registered. Please login.")
        return@edit
      }

      // Preserve pre-login stats/balance on first account registration
      val isFirstAccountOnDevice = accounts.isEmpty()
      val initialWins = if (isFirstAccountOnDevice) (prefs[Keys.WINS] ?: 0) else 0
      val initialGames = if (isFirstAccountOnDevice) (prefs[Keys.GAMES] ?: 0) else 0
      val initialBalance = if (isFirstAccountOnDevice) (prefs[Keys.BALANCE] ?: 0) else 0
      val initialOwnerEarnings = if (isFirstAccountOnDevice) (prefs[Keys.OWNER_EARNINGS] ?: 0) else 0
      val initialRefs = if (isFirstAccountOnDevice) {
        (prefs[Keys.VERIFIED_REFS] ?: emptySet()).toList()
      } else {
        emptyList()
      }
      val existingPlayerId = if (isFirstAccountOnDevice) {
        prefs[Keys.PLAYER_ID]?.takeIf { it.isNotBlank() }
      } else {
        null
      }
      val playerId = existingPlayerId ?: "player_${cleanPhone}_${UUID.randomUUID().toString().take(8)}"

      val record = StoredAccountRecord(
        fullName = cleanName,
        phone = cleanPhone,
        pinHash = pinHash,
        playerId = playerId,
        wins = initialWins,
        games = initialGames,
        balance = initialBalance,
        ownerEarnings = initialOwnerEarnings,
        verifiedRefs = initialRefs,
      )
      accounts[cleanPhone] = record
      prefs[Keys.ACCOUNTS_JSON] = encodeAccounts(accounts)
      prefs[Keys.ACTIVE_PHONE] = cleanPhone
      prefs[Keys.IS_LOGGED_IN] = true
      applyAccountStatsToTopLevel(prefs, record)

      actionResult = AuthActionResult.Success(record.toDomain())
    }

    return actionResult
  }

  suspend fun loginAccount(
    phone: String,
    pin: String,
  ): AuthActionResult {
    val cleanPhone = phone.trim()
    if (!PinHasher.isValidNigerianPhone(cleanPhone) || !PinHasher.isValidPin(pin)) {
      return AuthActionResult.Error("Wrong phone or PIN. Try again.")
    }

    var actionResult: AuthActionResult = AuthActionResult.Error("Wrong phone or PIN. Try again.")

    context.whotDataStore.edit { prefs ->
      val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
      val record = accounts[cleanPhone]
      if (record == null || !PinHasher.verifyPin(pin, record.pinHash)) {
        actionResult = AuthActionResult.Error("Wrong phone or PIN. Try again.")
        return@edit
      }

      prefs[Keys.ACTIVE_PHONE] = cleanPhone
      prefs[Keys.IS_LOGGED_IN] = true
      applyAccountStatsToTopLevel(prefs, record)

      actionResult = AuthActionResult.Success(record.toDomain())
    }

    return actionResult
  }

  suspend fun logout() {
    context.whotDataStore.edit { prefs ->
      val activePhone = prefs[Keys.ACTIVE_PHONE].orEmpty()
      val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON]).toMutableMap()
      val existing = accounts[activePhone]
      if (existing != null) {
        // Persist latest balance, owner earnings, wins, and games before clearing session
        accounts[activePhone] = existing.copy(
          wins = prefs[Keys.WINS] ?: existing.wins,
          games = prefs[Keys.GAMES] ?: existing.games,
          balance = prefs[Keys.BALANCE] ?: existing.balance,
          ownerEarnings = prefs[Keys.OWNER_EARNINGS] ?: existing.ownerEarnings,
          verifiedRefs = (prefs[Keys.VERIFIED_REFS] ?: existing.verifiedRefs.toSet()).toList(),
        )
        prefs[Keys.ACCOUNTS_JSON] = encodeAccounts(accounts)
      }
      prefs[Keys.IS_LOGGED_IN] = false
    }
  }

  suspend fun getOrCreatePlayerId(): String {
    val prefs = context.whotDataStore.data.first()
    val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
    val activePhone = prefs[Keys.ACTIVE_PHONE].orEmpty()
    val activeRecord = accounts[activePhone]
    if (activeRecord != null && activeRecord.playerId.isNotBlank()) {
      return activeRecord.playerId
    }

    val existing = prefs[Keys.PLAYER_ID]
    if (!existing.isNullOrBlank()) return existing
    val generated = UUID.randomUUID().toString()
    context.whotDataStore.edit { mutablePrefs ->
      val current = mutablePrefs[Keys.PLAYER_ID]
      if (current.isNullOrBlank()) {
        mutablePrefs[Keys.PLAYER_ID] = generated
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
        val nextBal = currentBal + amount
        val nextRefs = existingRefs + reference
        prefs[Keys.BALANCE] = nextBal
        prefs[Keys.VERIFIED_REFS] = nextRefs
        syncActiveAccount(prefs) { account ->
          account.copy(
            balance = nextBal,
            verifiedRefs = nextRefs.toList(),
          )
        }
        credited = true
      }
    }
    return credited
  }

  suspend fun debitVerifiedWithdrawal(amount: Int) {
    if (amount <= 0) return
    context.whotDataStore.edit { prefs ->
      val currentBal = prefs[Keys.BALANCE] ?: 0
      val nextBal = (currentBal - amount).coerceAtLeast(0)
      prefs[Keys.BALANCE] = nextBal
      syncActiveAccount(prefs) { account ->
        account.copy(balance = nextBal)
      }
    }
  }

  suspend fun recordMatchResult(stake: Int, result: MatchResult): PlayerStats {
    var updated = PlayerStats()
    context.whotDataStore.edit { prefs ->
      val curWins = prefs[Keys.WINS] ?: 0
      val curGames = prefs[Keys.GAMES] ?: 0
      val curBal = prefs[Keys.BALANCE] ?: 0
      val curOwner = prefs[Keys.OWNER_EARNINGS] ?: 0

      val nextWins = curWins + if (result == MatchResult.PLAYER_WIN) 1 else 0
      val nextGames = curGames + 1
      val settlement = MatchSettlement.calculate(
        currentBalance = curBal,
        currentOwnerEarnings = curOwner,
        stake = stake,
        result = result,
      )

      prefs[Keys.WINS] = nextWins
      prefs[Keys.GAMES] = nextGames
      prefs[Keys.BALANCE] = settlement.nextBalance
      prefs[Keys.OWNER_EARNINGS] = settlement.nextOwnerEarnings

      syncActiveAccount(prefs) { account ->
        account.copy(
          wins = nextWins,
          games = nextGames,
          balance = settlement.nextBalance,
          ownerEarnings = settlement.nextOwnerEarnings,
        )
      }

      updated = PlayerStats(
        wins = nextWins,
        games = nextGames,
        balance = settlement.nextBalance,
        ownerEarnings = settlement.nextOwnerEarnings,
      )
    }
    return updated
  }

  private fun applyAccountStatsToTopLevel(
    prefs: MutablePreferences,
    record: StoredAccountRecord,
  ) {
    prefs[Keys.WINS] = record.wins
    prefs[Keys.GAMES] = record.games
    prefs[Keys.BALANCE] = record.balance
    prefs[Keys.OWNER_EARNINGS] = record.ownerEarnings
    prefs[Keys.PLAYER_ID] = record.playerId
    prefs[Keys.VERIFIED_REFS] = record.verifiedRefs.toSet()
  }

  private inline fun syncActiveAccount(
    prefs: MutablePreferences,
    transform: (StoredAccountRecord) -> StoredAccountRecord,
  ) {
    val activePhone = prefs[Keys.ACTIVE_PHONE].orEmpty()
    if (activePhone.isBlank()) return
    val accounts = parseAccounts(prefs[Keys.ACCOUNTS_JSON]).toMutableMap()
    val current = accounts[activePhone] ?: return
    accounts[activePhone] = transform(current)
    prefs[Keys.ACCOUNTS_JSON] = encodeAccounts(accounts)
  }

  private fun parseAccounts(json: String?): Map<String, StoredAccountRecord> {
    if (json.isNullOrBlank()) return emptyMap()
    return runCatching { accountsAdapter.fromJson(json) }.getOrNull().orEmpty()
  }

  private fun encodeAccounts(map: Map<String, StoredAccountRecord>): String {
    return accountsAdapter.toJson(map)
  }
}

private data class StoredAccountRecord(
  val fullName: String = "",
  val phone: String = "",
  val pinHash: String = "",
  val playerId: String = "",
  val wins: Int = 0,
  val games: Int = 0,
  val balance: Int = 0,
  val ownerEarnings: Int = 0,
  val verifiedRefs: List<String> = emptyList(),
) {
  fun toDomain(): UserAccount = UserAccount(
    fullName = fullName,
    phone = phone,
    pinHash = pinHash,
    playerId = playerId,
    wins = wins,
    games = games,
    balance = balance,
    ownerEarnings = ownerEarnings,
    verifiedRefs = verifiedRefs.toSet(),
  )
}
