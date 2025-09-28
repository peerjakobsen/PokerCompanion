package com.example.pokercompanion.equity

import org.junit.Test
import org.junit.Assert.*

class EquityConfigurationRepositoryTest {

    @Test
    fun `EquityConfiguration has correct default values`() {
        val config = EquityConfiguration()
        
        assertEquals(10000, config.iterations)
        assertTrue(config.enableCaching)
        assertTrue(config.autoCalculate)
        assertEquals(300L, config.debounceDelayMs)
    }

    @Test
    fun `EquityConfiguration can be created with custom values`() {
        val config = EquityConfiguration(
            iterations = 5000,
            enableCaching = false,
            autoCalculate = false,
            debounceDelayMs = 500L
        )
        
        assertEquals(5000, config.iterations)
        assertFalse(config.enableCaching)
        assertFalse(config.autoCalculate)
        assertEquals(500L, config.debounceDelayMs)
    }
}
