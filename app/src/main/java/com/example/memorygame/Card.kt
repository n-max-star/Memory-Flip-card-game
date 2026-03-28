package com.example.memorygame

data class Card(
    val id: Int,
    val pairId: Int,
    val emoji: String,
    var isFaceUp: Boolean = false,
    var isMatched: Boolean = false
)
