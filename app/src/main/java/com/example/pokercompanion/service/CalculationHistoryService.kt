package com.example.pokercompanion.service

import com.example.pokercompanion.data.model.Card
import com.example.pokercompanion.equity.EquityResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class CalculationHistoryEntry(
    val id: String,
    val timestamp: Long,
    val playerHands: List<List<Card>>,
    val communityCards: List<Card>,
    val result: EquityResult,
    val iterations: Int
)

@Singleton
class CalculationHistoryService @Inject constructor() {
    
    private val maxHistorySize = 50
    private val _history = MutableStateFlow<List<CalculationHistoryEntry>>(emptyList())
    val history: Flow<List<CalculationHistoryEntry>> = _history.asStateFlow()

    fun addCalculation(
        playerHands: List<List<Card>>,
        communityCards: List<Card>,
        result: EquityResult
    ) {
        val entry = CalculationHistoryEntry(
            id = generateId(),
            timestamp = System.currentTimeMillis(),
            playerHands = playerHands,
            communityCards = communityCards,
            result = result,
            iterations = result.iterations
        )

        val currentHistory = _history.value.toMutableList()
        currentHistory.add(0, entry) // Add to beginning
        
        // Keep only the most recent entries
        if (currentHistory.size > maxHistorySize) {
            currentHistory.removeAt(currentHistory.size - 1)
        }
        
        _history.value = currentHistory
    }

    fun getRecentCalculations(limit: Int = 10): List<CalculationHistoryEntry> {
        return _history.value.take(limit)
    }

    fun findSimilarCalculations(
        playerHands: List<List<Card>>,
        communityCards: List<Card>
    ): List<CalculationHistoryEntry> {
        return _history.value.filter { entry ->
            entry.playerHands.size == playerHands.size &&
            entry.communityCards.size == communityCards.size
        }
    }

    fun clearHistory() {
        _history.value = emptyList()
    }

    fun getHistorySize(): Int = _history.value.size

    private fun generateId(): String {
        return "${System.currentTimeMillis()}-${(0..999).random()}"
    }
}
