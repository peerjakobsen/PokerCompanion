package com.example.pokercompanion.repository

import com.example.pokercompanion.data.model.Card
import com.example.pokercompanion.equity.EquityConfiguration
import com.example.pokercompanion.equity.EquityResult
import kotlinx.coroutines.flow.Flow

interface EquityRepository {
    suspend fun calculateEquity(
        playerHands: List<List<Card>>,
        communityCards: List<Card> = emptyList(),
        iterations: Int = 10000
    ): EquityResult

    suspend fun calculateEquityForHoleCards(
        holeCards: List<Card>,
        communityCards: List<Card> = emptyList(),
        opponentCount: Int = 1,
        iterations: Int = 10000
    ): EquityResult

    fun getConfiguration(): Flow<EquityConfiguration>
    suspend fun updateConfiguration(configuration: EquityConfiguration)
    suspend fun clearCache()
    fun getCacheSize(): Int
}
