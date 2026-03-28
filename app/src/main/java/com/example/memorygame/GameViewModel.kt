package com.example.memorygame

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class GameViewModel : ViewModel() {

    private val _cards = MutableLiveData<List<Card>>()
    val cards: LiveData<List<Card>> = _cards

    private val _moves = MutableLiveData(0)
    val moves: LiveData<Int> = _moves

    private val _matches = MutableLiveData(0)
    val matches: LiveData<Int> = _matches

    private val _isGameWon = MutableLiveData(false)
    val isGameWon: LiveData<Boolean> = _isGameWon

    private val _timer = MutableLiveData(0)
    val timer: LiveData<Int> = _timer

    private val _flipEnabled = MutableLiveData(true)
    val flipEnabled: LiveData<Boolean> = _flipEnabled

    private var firstFlipped: Card? = null
    private var timerJob: Job? = null

    private val _currentTheme = MutableLiveData(CardTheme.ANIMALS)
    val currentTheme: LiveData<CardTheme> = _currentTheme

    init {
        newGame()
    }

    fun setTheme(theme: CardTheme) {
        _currentTheme.value = theme
        newGame()
    }

    fun newGame() {
        timerJob?.cancel()
        _timer.value = 0
        _moves.value = 0
        _matches.value = 0
        _isGameWon.value = false
        _flipEnabled.value = true
        firstFlipped = null

        val pool = (_currentTheme.value ?: CardTheme.ANIMALS).emojis
        val pairs = pool.shuffled().take(8)
        val cardList = (pairs + pairs)
            .mapIndexed { index, emoji ->
                Card(id = index, pairId = pairs.indexOf(emoji), emoji = emoji)
            }
            .shuffled()

        _cards.value = cardList
        startTimer()
    }

    private fun startTimer() {
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _timer.value = (_timer.value ?: 0) + 1
            }
        }
    }

    fun onCardFlipped(card: Card) {
        if (!(_flipEnabled.value ?: true)) return
        if (card.isFaceUp || card.isMatched) return

        val currentCards = _cards.value?.toMutableList() ?: return
        val index = currentCards.indexOfFirst { it.id == card.id }
        if (index == -1) return

        currentCards[index] = card.copy(isFaceUp = true)
        _cards.value = currentCards

        if (firstFlipped == null) {
            firstFlipped = currentCards[index]
        } else {
            _moves.value = (_moves.value ?: 0) + 1
            val first = firstFlipped!!
            firstFlipped = null

            if (first.pairId == card.pairId) {
                // Match!
                val matched = currentCards.map {
                    if (it.pairId == card.pairId) it.copy(isMatched = true) else it
                }
                _cards.value = matched
                val newMatches = (_matches.value ?: 0) + 1
                _matches.value = newMatches
                if (newMatches == 8) {
                    timerJob?.cancel()
                    _isGameWon.value = true
                }
            } else {
                // No match — flip back after delay
                _flipEnabled.value = false
                viewModelScope.launch {
                    delay(900)
                    val flippedBack = _cards.value?.map {
                        if (!it.isMatched) it.copy(isFaceUp = false) else it
                    }
                    _cards.value = flippedBack
                    _flipEnabled.value = true
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
