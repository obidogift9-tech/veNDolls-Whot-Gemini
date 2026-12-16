package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.WhotSoundManager
import com.example.data.PlayerStatsRepository
import com.example.model.MatchResult
import com.example.model.MatchSettlement
import com.example.model.PlayerStats
import com.example.model.StakeTier
import com.example.model.WhotCard
import com.example.model.WhotShape
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MatchOutcome(
  val result: MatchResult,
  val stake: Int,
  val pot: Int,
  val newWins: Int,
  val newBalance: Int,
  val ownerEarningsAdded: Int,
  val winnerPayout: Int,
  val remainingCardsCount: Int = 0,
  val remainingCards: List<WhotCard> = emptyList(),
  val totalPointsCounted: Int = 0,
  val playerDrawCardsCount: Int = 0,
  val computerDrawCardsCount: Int = 0,
) {
  val playerWon: Boolean get() = result == MatchResult.PLAYER_WIN
}

data class GameUiState(
  val stake: Int = 0,
  val playerHand: List<WhotCard> = emptyList(),
  val computerHandSize: Int = 0,
  val drawPileCount: Int = 0,
  val topCard: WhotCard? = null,
  val calledShape: WhotShape? = null,
  val isPlayerTurn: Boolean = true,
  val isFinished: Boolean = false,
  val awaitingShapeChoice: Boolean = false,
  val statusMessage: String = "",
  val playerWinsCount: Int = 0,
  val outcome: MatchOutcome? = null,
)

class WhotGameViewModel(
  private val repository: PlayerStatsRepository,
  private val stake: Int,
  private val soundManager: WhotSoundManager? = null,
  private val onMatchRecorded: ((PlayerStats, Int, Int, MatchResult) -> Unit)? = null,
) : ViewModel() {

  private val _uiState = MutableStateFlow(GameUiState(stake = stake))
  val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

  private var drawPile: MutableList<WhotCard> = mutableListOf()
  private var discardHistory: MutableList<WhotCard> = mutableListOf()
  private var playerHand: MutableList<WhotCard> = mutableListOf()
  private var computerHand: MutableList<WhotCard> = mutableListOf()
  private var topCard: WhotCard? = null
  private var calledShape: WhotShape? = null
  private var isPlayerTurn: Boolean = true
  private var isFinished: Boolean = false
  private var awaitingShapeChoice: Boolean = false
  private var consecutiveEmptyPasses: Int = 0

  init {
    startNewGame()
  }

  fun startNewGame() {
    viewModelScope.launch {
      val currentStats: PlayerStats = repository.playerStatsFlow.first()
      val fullDeck = WhotCard.createNaijaDeck().shuffled().toMutableList()

      playerHand = fullDeck.take(5).toMutableList()
      repeat(5) { fullDeck.removeAt(0) }

      computerHand = fullDeck.take(5).toMutableList()
      repeat(5) { fullDeck.removeAt(0) }

      // Ensure opening top card has a real suit (not WHOT 20) while keeping all 64 cards in play
      val firstSuitIdx = fullDeck.indexOfFirst { it.number != 20 }.takeIf { it >= 0 } ?: 0
      topCard = fullDeck.removeAt(firstSuitIdx)

      drawPile = fullDeck.shuffled().toMutableList()
      discardHistory = mutableListOf()
      calledShape = null
      isPlayerTurn = true
      isFinished = false
      awaitingShapeChoice = false
      consecutiveEmptyPasses = 0

      val tier = StakeTier(stake)
      val openingMsg = if (stake == 0) {
        "New game - 64 cards shuffled. You get 5, Computer get 5. Top na ${topCard!!.label}. Your turn (FREE game)."
      } else {
        "New game - 64 cards shuffled. Top na ${topCard!!.label}. Your turn. Stake ₦$stake - Winner Gets ₦${tier.winnerPayout} - Owner 10% ₦${tier.ownerCommission}"
      }

      _uiState.value = GameUiState(
        stake = stake,
        playerHand = playerHand.toList(),
        computerHandSize = computerHand.size,
        drawPileCount = drawPile.size,
        topCard = topCard,
        calledShape = null,
        isPlayerTurn = true,
        isFinished = false,
        awaitingShapeChoice = false,
        statusMessage = openingMsg,
        playerWinsCount = currentStats.wins,
        outcome = null,
      )
      soundManager?.speak("Welcome to veNDolls Whot. Your turn.")
    }
  }

  fun canPlay(card: WhotCard): Boolean {
    val top = topCard ?: return true
    if (card.number == 20) return true
    val activeShape = calledShape
    if (activeShape != null) return card.shape == activeShape
    if (top.number == 20) return true
    return card.number == top.number || card.shape == top.shape
  }

  fun playPlayerCard(index: Int) {
    if (!isPlayerTurn || isFinished || awaitingShapeChoice) return
    if (index !in playerHand.indices) return

    val card = playerHand[index]
    if (!canPlay(card)) {
      val expectedHint = calledShape?.let { "Play ${it.displayName} or WHOT 20." }
        ?: "Play same SHAPE or same NUMBER, or WHOT 20."
      _uiState.update {
        it.copy(
          statusMessage = "That card no match Top ${topCard?.label ?: ""}. $expectedHint"
        )
      }
      return
    }

    playerHand.removeAt(index)
    topCard?.let { discardHistory.add(it) }
    topCard = card
    calledShape = null
    consecutiveEmptyPasses = 0
    soundManager?.playCardDrop()

    if (playerHand.isEmpty()) {
      finishMatch(MatchResult.PLAYER_WIN)
      return
    }

    val lastCardPrefix = if (playerHand.size == 1) "Last Card! " else ""

    when (card.number) {
      20 -> {
        awaitingShapeChoice = true
        publishState("WHOT 20! Call the next shape.")
        soundManager?.speak("${lastCardPrefix}Whot 20!")
      }
      1 -> {
        publishState("1 Hold On - play again!")
        soundManager?.speak("${lastCardPrefix}Hold On!")
      }
      2 -> {
        val drawn = drawCardsFor(computerHand, 2)
        publishState("2 Pick Two - Computer pick $drawn, miss turn. Play again!")
        soundManager?.speak("${lastCardPrefix}Pick Two!")
      }
      5 -> {
        val drawn = drawCardsFor(computerHand, 3)
        publishState("5 Pick Three - Computer pick $drawn, miss turn. Play again!")
        soundManager?.speak("${lastCardPrefix}Pick Three!")
      }
      8 -> {
        publishState("8 Suspension - Computer miss turn. Play again!")
        soundManager?.speak("${lastCardPrefix}Suspension!")
      }
      14 -> {
        drawCardsFor(playerHand, 1)
        drawCardsFor(computerHand, 1)
        publishState("14 General Market - everybody pick 1. Play again!")
        soundManager?.speak("${lastCardPrefix}General Market!")
      }
      else -> {
        isPlayerTurn = false
        publishState("You play ${card.label}. Computer thinking...")
        soundManager?.speak("${lastCardPrefix}Computer Turn.")
        scheduleComputerTurn()
      }
    }
  }

  fun selectWhotShape(shape: WhotShape) {
    if (!awaitingShapeChoice || isFinished) return
    awaitingShapeChoice = false
    calledShape = shape
    isPlayerTurn = false
    publishState("You call ${shape.displayName}. Computer must play ${shape.displayName}.")
    soundManager?.speak("${shape.displayName.lowercase().replaceFirstChar { it.uppercase() }}. Computer Turn.")
    scheduleComputerTurn()
  }

  fun drawForPlayer() {
    if (!isPlayerTurn || isFinished || awaitingShapeChoice) return
    val drawn = drawCardsFor(playerHand, 1)
    if (drawn == 0) {
      if (playerHand.any { canPlay(it) }) {
        publishState("Draw pile empty — play a matching card from your hand.")
        return
      }
      consecutiveEmptyPasses++
      if (consecutiveEmptyPasses >= 2) {
        finishMatch(MatchResult.DRAW)
        return
      }
      isPlayerTurn = false
      publishState("Draw pile finish. Computer turn.")
      scheduleComputerTurn()
      return
    }
    consecutiveEmptyPasses = 0
    soundManager?.playCardDrop()
    isPlayerTurn = false
    publishState("You DRAW 1 card. Computer turn...")
    soundManager?.speak("Computer Turn.")
    scheduleComputerTurn()
  }

  private fun scheduleComputerTurn() {
    viewModelScope.launch {
      delay(700L)
      if (isFinished) return@launch

      val pick = chooseComputerCard()
      if (pick == null) {
        val drawn = drawCardsFor(computerHand, 1)
        if (drawn == 0) {
          consecutiveEmptyPasses++
          if (consecutiveEmptyPasses >= 2 && playerHand.none { canPlay(it) }) {
            finishMatch(MatchResult.DRAW)
            return@launch
          }
          isPlayerTurn = true
          publishState("Draw pile finish. Your turn.")
          soundManager?.speak("Your Turn!")
          return@launch
        }
        consecutiveEmptyPasses = 0
        soundManager?.playCardDrop()
        isPlayerTurn = true
        publishState("Computer no get card - e DRAW 1. Your turn.")
        soundManager?.speak("Your Turn!")
        return@launch
      }

      computerHand.remove(pick)
      topCard?.let { discardHistory.add(it) }
      topCard = pick
      calledShape = null
      consecutiveEmptyPasses = 0
      soundManager?.playCardDrop()

      if (computerHand.isEmpty()) {
        finishMatch(MatchResult.HOUSE_WIN)
        return@launch
      }

      val lastCardPrefix = if (computerHand.size == 1) "Last Card! " else ""

      when (pick.number) {
        20 -> {
          val bestShape = pickBestShapeForComputer()
          calledShape = bestShape
          isPlayerTurn = true
          publishState("Computer played WHOT 20 and called ${bestShape.displayName}! Your turn.")
          soundManager?.speak("${lastCardPrefix}Whot 20! Your Turn!")
        }
        1 -> {
          publishState("Computer played ${pick.label} (Hold On) and plays again...")
          soundManager?.speak("${lastCardPrefix}Hold On!")
          scheduleComputerTurn()
        }
        2 -> {
          val drawn = drawCardsFor(playerHand, 2)
          publishState("Computer played ${pick.label} (Pick Two)! You pick $drawn. Computer plays again...")
          soundManager?.speak("${lastCardPrefix}Pick Two!")
          scheduleComputerTurn()
        }
        5 -> {
          val drawn = drawCardsFor(playerHand, 3)
          publishState("Computer played ${pick.label} (Pick Three)! You pick $drawn. Computer plays again...")
          soundManager?.speak("${lastCardPrefix}Pick Three!")
          scheduleComputerTurn()
        }
        8 -> {
          publishState("Computer played ${pick.label} (Suspension)! You miss turn. Computer plays again...")
          soundManager?.speak("${lastCardPrefix}Suspension!")
          scheduleComputerTurn()
        }
        14 -> {
          drawCardsFor(playerHand, 1)
          drawCardsFor(computerHand, 1)
          publishState("Computer played ${pick.label} (General Market)! Everybody pick 1. Computer plays again...")
          soundManager?.speak("${lastCardPrefix}General Market!")
          scheduleComputerTurn()
        }
        else -> {
          isPlayerTurn = true
          publishState("Computer play ${pick.label}. Your turn.")
          soundManager?.speak("${lastCardPrefix}Your Turn!")
        }
      }
    }
  }

  private fun chooseComputerCard(): WhotCard? {
    // Prefer non-WHOT matching cards first so computer saves WHOT 20 strategically
    val regularMatch = computerHand.firstOrNull { it.number != 20 && canPlay(it) }
    if (regularMatch != null) return regularMatch
    return computerHand.firstOrNull { canPlay(it) }
  }

  private fun pickBestShapeForComputer(): WhotShape {
    val counts = computerHand
      .filter { it.shape != WhotShape.WHOT }
      .groupingBy { it.shape }
      .eachCount()
    return counts.maxByOrNull { it.value }?.key ?: WhotShape.playableShapes.random()
  }

  private fun drawCardsFor(targetHand: MutableList<WhotCard>, count: Int): Int {
    var drawn = 0
    repeat(count) {
      if (drawPile.isEmpty() && discardHistory.isNotEmpty()) {
        drawPile.addAll(discardHistory.shuffled())
        discardHistory.clear()
      }
      if (drawPile.isNotEmpty()) {
        targetHand.add(drawPile.removeAt(drawPile.lastIndex))
        drawn++
      }
    }
    return drawn
  }

  private fun finishMatch(result: MatchResult) {
    isFinished = true
    isPlayerTurn = false
    awaitingShapeChoice = false

    val remainingCards = when (result) {
      MatchResult.PLAYER_WIN -> computerHand.toList()
      MatchResult.HOUSE_WIN -> playerHand.toList()
      MatchResult.DRAW -> playerHand.toList() + computerHand.toList()
    }
    val totalPointsCounted = WhotCard.countHandPoints(remainingCards)

    viewModelScope.launch {
      val currentStats = repository.playerStatsFlow.first()
      val settlement = MatchSettlement.calculate(
        currentBalance = currentStats.balance,
        currentOwnerEarnings = currentStats.ownerEarnings,
        stake = stake,
        result = result,
      )
      val updatedStats = repository.recordMatchResult(stake = stake, result = result)
      onMatchRecorded?.invoke(updatedStats, settlement.ownerEarningsAdded, stake, result)
      val outcome = MatchOutcome(
        result = result,
        stake = stake,
        pot = settlement.pot,
        newWins = updatedStats.wins,
        newBalance = updatedStats.balance,
        ownerEarningsAdded = settlement.ownerEarningsAdded,
        winnerPayout = settlement.playerPayout,
        remainingCardsCount = remainingCards.size,
        remainingCards = remainingCards,
        totalPointsCounted = totalPointsCounted,
        playerDrawCardsCount = playerHand.size,
        computerDrawCardsCount = computerHand.size,
      )
      val bannerText = when (result) {
        MatchResult.PLAYER_WIN -> if (stake > 0) "You Win ₦${settlement.playerPayout}" else "You Win!"
        MatchResult.HOUSE_WIN -> "House Wins"
        MatchResult.DRAW -> "Match Draw"
      }
      _uiState.update {
        it.copy(
          playerHand = playerHand.toList(),
          computerHandSize = computerHand.size,
          drawPileCount = drawPile.size,
          topCard = topCard,
          calledShape = calledShape,
          isPlayerTurn = false,
          isFinished = true,
          awaitingShapeChoice = false,
          playerWinsCount = updatedStats.wins,
          statusMessage = bannerText,
          outcome = outcome,
        )
      }

      val finishSpeech = when (result) {
        MatchResult.PLAYER_WIN -> if (stake > 0) {
          "Game Over! You Win! Let us count. Computer has ${remainingCards.size} cards left. Total $totalPointsCounted points. You won ${settlement.playerPayout} Naira."
        } else {
          "Game Over! You Win! Let us count. Computer has ${remainingCards.size} cards left. Total $totalPointsCounted points."
        }
        MatchResult.HOUSE_WIN ->
          "Game Over! House Wins! Let us count. You have ${remainingCards.size} cards left. Total $totalPointsCounted points. House won this game."
        MatchResult.DRAW ->
          "Game Over! Draw Game! Let us count. No winner."
      }
      soundManager?.speak(finishSpeech, rate = 0.84f)
    }
  }

  private fun publishState(message: String) {
    _uiState.update {
      it.copy(
        playerHand = playerHand.toList(),
        computerHandSize = computerHand.size,
        drawPileCount = drawPile.size,
        topCard = topCard,
        calledShape = calledShape,
        isPlayerTurn = isPlayerTurn,
        isFinished = isFinished,
        awaitingShapeChoice = awaitingShapeChoice,
        statusMessage = message,
      )
    }
  }

  class Factory(
    private val repository: PlayerStatsRepository,
    private val stake: Int,
    private val soundManager: WhotSoundManager? = null,
    private val onMatchRecorded: ((PlayerStats, Int, Int, MatchResult) -> Unit)? = null,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return WhotGameViewModel(
        repository = repository,
        stake = stake,
        soundManager = soundManager,
        onMatchRecorded = onMatchRecorded,
      ) as T
    }
  }
}
