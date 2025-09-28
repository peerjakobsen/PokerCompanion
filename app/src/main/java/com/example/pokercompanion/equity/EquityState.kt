package com.example.pokercompanion.equity

data class EquityState(
    val isCalculating: Boolean = false,
    val result: EquityResult? = null,
    val error: String? = null,
    val lastCalculationTimeMs: Long = 0,
    val cacheHitRate: Double = 0.0,
    val iterations: Int = 0
) {
    val hasResult: Boolean get() = result != null
    val hasError: Boolean get() = error != null
    val isIdle: Boolean get() = !isCalculating && !hasError
}

data class EquityConfiguration(
    val iterations: Int = 100,  // Reduced to 100 for ultra-fast UI response
    val enableCaching: Boolean = true,
    val autoCalculate: Boolean = true,
    val debounceDelayMs: Long = 0,  // Remove debounce delay
    val useMonteCarloCalculation: Boolean = false  // Default to simple estimation
)
