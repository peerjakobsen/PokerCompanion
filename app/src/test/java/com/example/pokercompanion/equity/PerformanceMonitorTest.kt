package com.example.pokercompanion.equity

import org.junit.Test
import org.junit.Assert.*

class PerformanceMonitorTest {

    @Test
    fun `PerformanceMonitor records and calculates average calculation time`() {
        val monitor = PerformanceMonitor()
        
        monitor.recordMetric(PerformanceMetrics(100, 1000, 2, false))
        monitor.recordMetric(PerformanceMetrics(200, 2000, 2, false))
        monitor.recordMetric(PerformanceMetrics(300, 3000, 2, false))
        
        assertEquals(200.0, monitor.getAverageCalculationTime(), 0.01)
    }

    @Test
    fun `PerformanceMonitor calculates cache hit rate`() {
        val monitor = PerformanceMonitor()
        
        monitor.recordMetric(PerformanceMetrics(100, 1000, 2, true))  // cache hit
        monitor.recordMetric(PerformanceMetrics(200, 2000, 2, false)) // cache miss
        monitor.recordMetric(PerformanceMetrics(300, 3000, 2, true))  // cache hit
        
        assertEquals(2.0/3.0, monitor.getCacheHitRate(), 0.01)
    }

    @Test
    fun `PerformanceMonitor filters metrics by player count`() {
        val monitor = PerformanceMonitor()
        
        monitor.recordMetric(PerformanceMetrics(100, 1000, 2, false))
        monitor.recordMetric(PerformanceMetrics(200, 2000, 3, false))
        monitor.recordMetric(PerformanceMetrics(300, 3000, 2, false))
        
        val twoPlayerMetrics = monitor.getMetricsForPlayerCount(2)
        assertEquals(2, twoPlayerMetrics.size)
        assertEquals(100, twoPlayerMetrics[0].calculationTimeMs)
        assertEquals(300, twoPlayerMetrics[1].calculationTimeMs)
    }

    @Test
    fun `PerformanceMonitor handles empty metrics gracefully`() {
        val monitor = PerformanceMonitor()
        
        assertTrue(monitor.getAverageCalculationTime().isNaN())
        assertEquals(0.0, monitor.getCacheHitRate(), 0.01)
        assertTrue(monitor.getMetricsForPlayerCount(2).isEmpty())
    }

    @Test
    fun `PerformanceMonitor limits stored metrics to prevent memory issues`() {
        val monitor = PerformanceMonitor()
        
        // Add more than 1000 metrics
        repeat(1100) { i ->
            monitor.recordMetric(PerformanceMetrics(i.toLong(), 1000, 2, false))
        }
        
        // Should only keep the last 1000
        val twoPlayerMetrics = monitor.getMetricsForPlayerCount(2)
        assertEquals(1000, twoPlayerMetrics.size)
        assertEquals(1099, twoPlayerMetrics.last().calculationTimeMs)
    }
}
