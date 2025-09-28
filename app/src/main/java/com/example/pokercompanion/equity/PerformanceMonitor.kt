package com.example.pokercompanion.equity

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlin.system.measureTimeMillis

data class PerformanceMetrics(
    val calculationTimeMs: Long,
    val iterations: Int,
    val playerCount: Int,
    val cacheHit: Boolean = false
)

class PerformanceMonitor {
    private val metrics = mutableListOf<PerformanceMetrics>()
    
    fun recordMetric(metric: PerformanceMetrics) {
        metrics.add(metric)
        if (metrics.size > 1000) {
            metrics.removeAt(0)
        }
    }
    
    fun getAverageCalculationTime(): Double = 
        metrics.map { it.calculationTimeMs }.average()
    
    fun getCacheHitRate(): Double = 
        metrics.count { it.cacheHit }.toDouble() / metrics.size.coerceAtLeast(1)
    
    fun getMetricsForPlayerCount(playerCount: Int): List<PerformanceMetrics> =
        metrics.filter { it.playerCount == playerCount }
}

object ParallelCalculationHelper {
    suspend fun <T> runParallel(
        items: List<T>,
        maxConcurrency: Int = 4,
        operation: suspend (T) -> Unit
    ) {
        val scope = CoroutineScope(Dispatchers.Default)
        items.chunked(maxConcurrency).forEach { chunk ->
            chunk.map { item ->
                scope.async { operation(item) }
            }.awaitAll()
        }
    }
}
