package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.WhotSoundManager
import com.example.data.PlayerStatsRepository
import com.example.model.FunModeCoins
import com.example.model.MatchResult
import com.example.model.PlayerStats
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
  val newWins: Int,
  val newCoins: Int,
  val coinsEarned: Int,
  val remainingCardsCount: Int = 0,
  val remainingCards: List<WhotCard> = emptyList(),
  val totalPointsCounted: Int = 0,
  val playerDrawCardsCount: Int = 0,
  val computerDrawCardsCount: Int = 0,
) {
  val playerWon: Boolean get() = result == MatchResult.PLAYER_WIN
}

data class GameUiState(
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
  val playerCoinsCount: Int = FunModeCoins.STARTING_COINS,
  val outcome: MatchOutcome? = null,
)

class WhotGameViewModel(
  private val repository: PlayerStatsRepository,
  private val soundManager: WhotSoundManager? = null,
) : ViewModel() {

  private val _uiState = MutableStateFlow(GameUiState())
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

      val openingMsg = "New game — 64 cards shuffled. You get 5, Computer gets 5. Top card is ${topCard?.label.orEmpty()}. Your turn!"

      _uiState.value = GameUiState(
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
        playerCoinsCount = currentStats.coins,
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
          statusMessage = "That card does not match Top ${topCard?.label ?: ""}. $expectedHint"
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
        publishState("1 Hold On — play again!")
        soundManager?.speak("${lastCardPrefix}Hold On!")
      }
      2 -> {
        val drawn = drawCardsFor(computerHand, 2)
        publishState("2 Pick Two — Computer picks $drawn and misses turn. Play again!")
        soundManager?.speak("${lastCardPrefix}Pick Two!")
      }
      5 -> {
        val drawn = drawCardsFor(computerHand, 3)
        publishState("5 Pick Three — Computer picks $drawn and misses turn. Play again!")
        soundManager?.speak("${lastCardPrefix}Pick Three!")
      }
      8 -> {
        publishState("8 Suspension — Computer misses turn. Play again!")
        soundManager?.speak("${lastCardPrefix}Suspension!")
      }
      14 -> {
        drawCardsFor(playerHand, 1)
        drawCardsFor(computerHand, 1)
        publishState("14 General Market — everybody picks 1. Play again!")
        soundManager?.speak("${lastCardPrefix}General Market!")
      }
      else -> {
        isPlayerTurn = false
        publishState("You played ${card.label}. Computer thinking...")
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
    publishState("You called ${shape.displayName}. Computer must play ${shape.displayName}.")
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
      publishState("Draw pile empty. Computer turn.")
      scheduleComputerTurn()
      return
    }
    consecutiveEmptyPasses = 0
    soundManager?.playCardDrop()
    isPlayerTurn = false
    publishState("You drew 1 card. Computer turn...")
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
          publishState("Draw pile empty. Your turn.")
          soundManager?.speak("Your Turn!")
          return@launch
        }
        consecutiveEmptyPasses = 0
        soundManager?.playCardDrop()
        isPlayerTurn = true
        publishState("Computer had no match — drew 1 card. Your turn.")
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
          publishState("Computer played ${pick.label} (General Market)! Everybody picks 1. Computer plays again...")
          soundManager?.speak("${lastCardPrefix}General Market!")
          scheduleComputerTurn()
        }
        else -> {
          isPlayerTurn = true
          publishState("Computer played ${pick.label}. Your turn.")
          soundManager?.speak("${lastCardPrefix}Your Turn!")
        }
      }
    }
  }

  private fun chooseComputerCard(): WhotCard? {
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
    val coinsEarned = FunModeCoins.rewardForResult(result)

    viewModelScope.launch {
      val updatedStats = repository.recordMatchResult(result = result)
      val outcome = MatchOutcome(
        result = result,
        newWins = updatedStats.wins,
        newCoins = updatedStats.coins,
        coinsEarned = coinsEarned,
        remainingCardsCount = remainingCards.size,
        remainingCards = remainingCards,
        totalPointsCounted = totalPointsCounted,
        playerDrawCardsCount = playerHand.size,
        computerDrawCardsCount = computerHand.size,
      )
      val bannerText = when (result) {
        MatchResult.PLAYER_WIN -> "You Win! +$coinsEarned virtual coins"
        MatchResult.HOUSE_WIN -> "Computer Wins"
        MatchResult.DRAW -> "Match Draw (+$coinsEarned virtual coins)"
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
          playerCoinsCount = updatedStats.coins,
          statusMessage = bannerText,
          outcome = outcome,
        )
      }

      val finishSpeech = when (result) {
        MatchResult.PLAYER_WIN ->
          "Game Over! You Win! Let us count. Computer has ${remainingCards.size} cards left. Total $totalPointsCounted points. You earned $coinsEarned virtual coins."
        MatchResult.HOUSE_WIN ->
          "Game Over! Computer Wins! Let us count. You have ${remainingCards.size} cards left. Total $totalPointsCounted points. Better luck next game."
        MatchResult.DRAW ->
          "Game Over! Draw Game! Let us count. No winner. You earned $coinsEarned virtual coins."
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
    private val soundManager: WhotSoundManager? = null,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return WhotGameViewModel(
        repository = repository,
        soundManager = soundManager,
      ) as T
    }
  }
}
