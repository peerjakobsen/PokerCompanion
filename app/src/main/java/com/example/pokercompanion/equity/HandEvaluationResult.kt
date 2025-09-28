package com.example.pokercompanion.equity

data class HandEvaluationResult(
    val handType: HandStrength,
    val strength: Long,
    val kickers: List<Int> = emptyList()
)
