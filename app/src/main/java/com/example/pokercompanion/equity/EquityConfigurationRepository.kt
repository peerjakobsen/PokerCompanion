package com.example.pokercompanion.equity

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.equityConfigDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "equity_config"
)

@Singleton
class EquityConfigurationRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object PreferencesKeys {
        val ITERATIONS = intPreferencesKey("iterations")
        val ENABLE_CACHING = booleanPreferencesKey("enable_caching")
        val AUTO_CALCULATE = booleanPreferencesKey("auto_calculate")
        val DEBOUNCE_DELAY_MS = longPreferencesKey("debounce_delay_ms")
        val USE_MONTE_CARLO = booleanPreferencesKey("use_monte_carlo_calculation")
    }

    val configurationFlow: Flow<EquityConfiguration> = context.equityConfigDataStore.data
        .map { preferences ->
            EquityConfiguration(
                iterations = preferences[PreferencesKeys.ITERATIONS] ?: 100,  // Match EquityConfiguration default
                enableCaching = preferences[PreferencesKeys.ENABLE_CACHING] ?: true,
                autoCalculate = preferences[PreferencesKeys.AUTO_CALCULATE] ?: true,
                debounceDelayMs = preferences[PreferencesKeys.DEBOUNCE_DELAY_MS] ?: 0L,  // Match EquityConfiguration default
                useMonteCarloCalculation = preferences[PreferencesKeys.USE_MONTE_CARLO] ?: true  // Match EquityConfiguration default
            )
        }

    suspend fun updateConfiguration(configuration: EquityConfiguration) {
        context.equityConfigDataStore.edit { preferences ->
            preferences[PreferencesKeys.ITERATIONS] = configuration.iterations
            preferences[PreferencesKeys.ENABLE_CACHING] = configuration.enableCaching
            preferences[PreferencesKeys.AUTO_CALCULATE] = configuration.autoCalculate
            preferences[PreferencesKeys.DEBOUNCE_DELAY_MS] = configuration.debounceDelayMs
            preferences[PreferencesKeys.USE_MONTE_CARLO] = configuration.useMonteCarloCalculation
        }
    }

    suspend fun updateIterations(iterations: Int) {
        context.equityConfigDataStore.edit { preferences ->
            preferences[PreferencesKeys.ITERATIONS] = iterations
        }
    }

    suspend fun updateAutoCalculate(autoCalculate: Boolean) {
        context.equityConfigDataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_CALCULATE] = autoCalculate
        }
    }
}
