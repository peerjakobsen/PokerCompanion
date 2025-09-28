package com.example.pokercompanion.equity

import org.junit.Test
import org.junit.Assert.*

class ErrorHandlerTest {

    @Test
    fun `getErrorMessage returns appropriate message for EquityError types`() {
        val invalidInputError = EquityError.InvalidInput("Duplicate cards")
        val calculationError = EquityError.CalculationFailed("Simulation failed")
        val configError = EquityError.ConfigurationError("Invalid config")
        val cacheError = EquityError.CacheError("Cache full")
        
        assertEquals("Invalid card input: Duplicate cards", ErrorHandler.getErrorMessage(invalidInputError))
        assertEquals("Calculation failed. Please try again.", ErrorHandler.getErrorMessage(calculationError))
        assertEquals("Configuration error. Using default settings.", ErrorHandler.getErrorMessage(configError))
        assertEquals("Cache error. Calculation will proceed without cache.", ErrorHandler.getErrorMessage(cacheError))
    }

    @Test
    fun `getErrorMessage returns appropriate message for standard exceptions`() {
        val illegalArgument = IllegalArgumentException("Invalid argument")
        val illegalState = IllegalStateException("Invalid state")
        val genericError = RuntimeException("Generic error")
        
        assertEquals("Invalid input: Invalid argument", ErrorHandler.getErrorMessage(illegalArgument))
        assertEquals("System error. Please restart the calculation.", ErrorHandler.getErrorMessage(illegalState))
        assertEquals("An unexpected error occurred. Please try again.", ErrorHandler.getErrorMessage(genericError))
    }

    @Test
    fun `isRecoverable returns true for recoverable errors`() {
        assertTrue(ErrorHandler.isRecoverable(EquityError.InvalidInput("test")))
        assertTrue(ErrorHandler.isRecoverable(EquityError.CalculationFailed("test")))
        assertTrue(ErrorHandler.isRecoverable(EquityError.ConfigurationError("test")))
        assertTrue(ErrorHandler.isRecoverable(EquityError.CacheError("test")))
        assertTrue(ErrorHandler.isRecoverable(IllegalArgumentException("test")))
    }

    @Test
    fun `isRecoverable returns false for non-recoverable errors`() {
        assertFalse(ErrorHandler.isRecoverable(RuntimeException("test")))
        assertFalse(ErrorHandler.isRecoverable(OutOfMemoryError("test")))
        assertFalse(ErrorHandler.isRecoverable(NullPointerException("test")))
    }
}
