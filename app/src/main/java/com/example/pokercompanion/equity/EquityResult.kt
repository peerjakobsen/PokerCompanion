package com.example.pokercompanion.equity

data class EquityResult(
    val playerEquities: List<Double>,
    val iterations: Int,
    val calculationTimeMs: Long = 0
)
