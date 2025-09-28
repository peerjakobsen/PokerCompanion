package com.example.pokercompanion.equity

sealed class EquityError(override val message: String, override val cause: Throwable? = null) : Exception(message, cause) {
    class InvalidInput(message: String) : EquityError(message)
    class CalculationFailed(message: String, cause: Throwable? = null) : EquityError(message, cause)
    class ConfigurationError(message: String, cause: Throwable? = null) : EquityError(message, cause)
    class CacheError(message: String, cause: Throwable? = null) : EquityError(message, cause)
}

object ErrorHandler {
    fun getErrorMessage(error: Throwable): String {
        return when (error) {
            is EquityError.InvalidInput -> "Invalid card input: ${error.message}"
            is EquityError.CalculationFailed -> "Calculation failed. Please try again."
            is EquityError.ConfigurationError -> "Configuration error. Using default settings."
            is EquityError.CacheError -> "Cache error. Calculation will proceed without cache."
            is IllegalArgumentException -> "Invalid input: ${error.message}"
            is IllegalStateException -> "System error. Please restart the calculation."
            else -> "An unexpected error occurred. Please try again."
        }
    }

    fun isRecoverable(error: Throwable): Boolean {
        return when (error) {
            is EquityError.InvalidInput -> true
            is EquityError.CalculationFailed -> true
            is EquityError.ConfigurationError -> true
            is EquityError.CacheError -> true
            is IllegalArgumentException -> true
            else -> false
        }
    }
}
