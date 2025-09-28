package com.example.pokercompanion.viewmodel

import com.example.pokercompanion.equity.EquityState
import org.junit.Test
import org.junit.Assert.*

class EquityViewModelTest {

    @Test
    fun `EquityState has correct default values`() {
        val state = EquityState()
        
        assertFalse(state.isCalculating)
        assertNull(state.result)
        assertNull(state.error)
        assertEquals(0L, state.lastCalculationTimeMs)
        assertEquals(0.0, state.cacheHitRate, 0.01)
        assertEquals(0, state.iterations)
        assertFalse(state.hasResult)
        assertFalse(state.hasError)
        assertTrue(state.isIdle)
    }

    @Test
    fun `EquityState with result has correct properties`() {
        val result = com.example.pokercompanion.equity.EquityResult(
            listOf(0.7, 0.3), 1000, 100
        )
        val state = EquityState(
            isCalculating = false,
            result = result,
            error = null,
            lastCalculationTimeMs = 100,
            cacheHitRate = 0.5,
            iterations = 1000
        )
        
        assertFalse(state.isCalculating)
        assertEquals(result, state.result)
        assertNull(state.error)
        assertEquals(100L, state.lastCalculationTimeMs)
        assertEquals(0.5, state.cacheHitRate, 0.01)
        assertEquals(1000, state.iterations)
        assertTrue(state.hasResult)
        assertFalse(state.hasError)
        assertTrue(state.isIdle)
    }

    @Test
    fun `EquityState with error has correct properties`() {
        val state = EquityState(
            isCalculating = false,
            result = null,
            error = "Test error"
        )
        
        assertFalse(state.isCalculating)
        assertNull(state.result)
        assertEquals("Test error", state.error)
        assertFalse(state.hasResult)
        assertTrue(state.hasError)
        assertFalse(state.isIdle)
    }

    @Test
    fun `EquityState while calculating has correct properties`() {
        val state = EquityState(isCalculating = true)
        
        assertTrue(state.isCalculating)
        assertNull(state.result)
        assertNull(state.error)
        assertFalse(state.hasResult)
        assertFalse(state.hasError)
        assertFalse(state.isIdle)
    }
}
