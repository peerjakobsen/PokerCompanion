package com.example.pokercompanion.data.repository

import com.example.pokercompanion.data.model.Card
import com.example.pokercompanion.data.model.CardSelection
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for card input operations.
 */
interface CardInputRepository {
  
  /**
   * Observes the current card selection state.
   */
  fun observeCardSelection(): Flow<CardSelection>
  
  /**
   * Saves the current card selection to persistent storage.
   */
  suspend fun saveCardSelection(selection: CardSelection)
  
  /**
   * Retrieves the last saved card selection.
   */
  suspend fun getCardSelection(): CardSelection
  
  /**
   * Adds a hole card to the current selection.
   */
  suspend fun addHoleCard(card: Card): Result<Unit>
  
  /**
   * Removes a hole card from the current selection.
   */
  suspend fun removeHoleCard(card: Card): Result<Unit>
  
  /**
   * Adds a community card to the current selection.
   */
  suspend fun addCommunityCard(card: Card): Result<Unit>
  
  /**
   * Removes a community card from the current selection.
   */
  suspend fun removeCommunityCard(card: Card): Result<Unit>
  
  /**
   * Clears all selected cards.
   */
  suspend fun clearAllCards(): Result<Unit>
  
  /**
   * Clears only hole cards.
   */
  suspend fun clearHoleCards(): Result<Unit>
  
  /**
   * Clears only community cards.
   */
  suspend fun clearCommunityCards(): Result<Unit>
}