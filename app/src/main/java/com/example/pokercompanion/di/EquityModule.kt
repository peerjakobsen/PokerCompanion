package com.example.pokercompanion.di

import android.content.Context
import com.example.pokercompanion.equity.*
import com.example.pokercompanion.repository.EquityRepository
import com.example.pokercompanion.repository.EquityRepositoryImpl
import com.example.pokercompanion.service.CalculationHistoryService
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object EquityModule {

    @Provides
    @Singleton
    fun providePokerHandEvaluator(): PokerHandEvaluator = PokerHandEvaluator()

    @Provides
    @Singleton
    fun provideMonteCarloSimulator(): MonteCarloSimulator = MonteCarloSimulator()

    @Provides
    @Singleton
    fun provideEquityCache(): EquityCache = LRUEquityCache()

    @Provides
    @Singleton
    fun providePerformanceMonitor(): PerformanceMonitor = PerformanceMonitor()

    @Provides
    @Singleton
    fun provideEquityCalculationEngine(
        handEvaluator: PokerHandEvaluator,
        simulator: MonteCarloSimulator,
        cache: EquityCache,
        performanceMonitor: PerformanceMonitor
    ): EquityCalculationEngine = EquityCalculationEngine(handEvaluator, simulator, cache, performanceMonitor)

    @Provides
    @Singleton
    fun provideEquityConfigurationRepository(
        @ApplicationContext context: Context
    ): EquityConfigurationRepository = EquityConfigurationRepository(context)

    @Provides
    @Singleton
    fun provideCalculationHistoryService(): CalculationHistoryService = CalculationHistoryService()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class EquityBindingModule {

    @Binds
    @Singleton
    abstract fun bindEquityRepository(
        equityRepositoryImpl: EquityRepositoryImpl
    ): EquityRepository
}
