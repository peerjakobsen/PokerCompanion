package com.example.pokercompanion.repository

import com.example.pokercompanion.equity.EquityResult
import org.junit.Test
import org.junit.Assert.*

class EquityRepositoryTest {

    @Test
    fun `EquityCalculationException has correct message and cause`() {
        val cause = RuntimeException("Original error")
        val exception = EquityCalculationException("Test message", cause)
        
        assertEquals("Test message", exception.message)
        assertEquals(cause, exception.cause)
    }

    @Test
    fun `EquityCalculationException can be created without cause`() {
        val exception = EquityCalculationException("Test message")
        
        assertEquals("Test message", exception.message)
        assertNull(exception.cause)
    }

    @Test
    fun `ConfigurationException has correct message and cause`() {
        val cause = RuntimeException("Original error")
        val exception = ConfigurationException("Config error", cause)
        
        assertEquals("Config error", exception.message)
        assertEquals(cause, exception.cause)
    }

    @Test
    fun `ConfigurationException can be created without cause`() {
        val exception = ConfigurationException("Config error")
        
        assertEquals("Config error", exception.message)
        assertNull(exception.cause)
    }
}
