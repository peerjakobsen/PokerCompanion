package com.example.pokercompanion.repository

import com.example.pokercompanion.data.model.Card
import com.example.pokercompanion.equity.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EquityRepositoryImpl @Inject constructor(
    private val equityEngine: EquityCalculationEngine,
    private val configRepository: EquityConfigurationRepository
) : EquityRepository {

    override suspend fun calculateEquity(
        playerHands: List<List<Card>>,
        communityCards: List<Card>,
        iterations: Int
    ): EquityResult {
        return try {
            equityEngine.calculateEquity(playerHands, communityCards, iterations)
        } catch (e: Exception) {
            throw EquityCalculationException("Failed to calculate equity: ${e.message}", e)
        }
    }

    override suspend fun calculateEquityForHoleCards(
        holeCards: List<Card>,
        communityCards: List<Card>,
        opponentCount: Int,
        iterations: Int
    ): EquityResult {
        return try {
            equityEngine.calculateEquityForHoleCards(holeCards, communityCards, opponentCount, iterations)
        } catch (e: Exception) {
            throw EquityCalculationException("Failed to calculate hole card equity: ${e.message}", e)
        }
    }

    override fun getConfiguration(): Flow<EquityConfiguration> {
        return configRepository.configurationFlow
    }

    override suspend fun updateConfiguration(configuration: EquityConfiguration) {
        try {
            configRepository.updateConfiguration(configuration)
        } catch (e: Exception) {
            throw ConfigurationException("Failed to update configuration: ${e.message}", e)
        }
    }

    override suspend fun clearCache() {
        equityEngine.clearCache()
    }

    override fun getCacheSize(): Int {
        return equityEngine.getCacheSize()
    }
}

class EquityCalculationException(message: String, cause: Throwable? = null) : Exception(message, cause)
class ConfigurationException(message: String, cause: Throwable? = null) : Exception(message, cause)
