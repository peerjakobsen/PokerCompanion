package com.example.pokercompanion.di

import com.example.pokercompanion.equity.MonteCarloSimulator
import com.example.pokercompanion.equity.PokerHandEvaluator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object EquityModule {

    @Provides
    @Singleton
    fun providePokerHandEvaluator(): PokerHandEvaluator {
        return PokerHandEvaluator()
    }

    @Provides
    @Singleton
    fun provideMonteCarloSimulator(): MonteCarloSimulator {
        return MonteCarloSimulator()
    }
}
