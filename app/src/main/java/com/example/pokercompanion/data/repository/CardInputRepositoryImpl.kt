package com.example.pokercompanion.data.repository

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.pokercompanion.data.model.Card
import com.example.pokercompanion.data.model.CardSelection
import com.example.pokercompanion.data.service.CardValidationService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of CardInputRepository using DataStore for persistence.
 */
@Singleton
class CardInputRepositoryImpl @Inject constructor(
  private val dataStore: DataStore<Preferences>,
  private val validationService: CardValidationService,
  private val json: Json
) : CardInputRepository {
  
  companion object {
    private const val TAG = "CardInputRepository"
    private val CARD_SELECTION_KEY = stringPreferencesKey("card_selection")
  }
  
  private val _cardSelection = MutableStateFlow(CardSelection())
  private val cardSelection: StateFlow<CardSelection> = _cardSelection.asStateFlow()
  
  init {
    // Load initial state from DataStore
    // Note: This should be done in a proper coroutine scope in production
  }
  
  override fun observeCardSelection(): Flow<CardSelection> = cardSelection
  
  override suspend fun saveCardSelection(selection: CardSelection) {
    try {
      val serializedSelection = json.encodeToString(selection.toSerializable())
      dataStore.edit { preferences ->
        preferences[CARD_SELECTION_KEY] = serializedSelection
      }
      _cardSelection.value = selection
      Log.d(TAG, "Card selection saved successfully")
    } catch (e: Exception) {
      Log.e(TAG, "Failed to save card selection", e)
      throw e
    }
  }
  
  override suspend fun getCardSelection(): CardSelection {
    return try {
      val serializedSelection = dataStore.data.map { preferences ->
        preferences[CARD_SELECTION_KEY]
      }.first()
      
      serializedSelection?.let { 
        json.decodeFromString<SerializableCardSelection>(it).toCardSelection()
      } ?: CardSelection()
    } catch (e: Exception) {
      Log.e(TAG, "Failed to get card selection", e)
      CardSelection() // Return empty selection on error
    }
  }
  
  override suspend fun addHoleCard(card: Card): Result<Unit> {
    return try {
      val currentSelection = _cardSelection.value
      val validation = validationService.validateHoleCardAddition(currentSelection, card)
      
      if (!validation.isValid) {
        return Result.failure(IllegalStateException((validation as com.example.pokercompanion.data.model.ValidationResult.Invalid).error.message))
      }
      
      val newSelection = currentSelection.copy(
        holeCards = currentSelection.holeCards + card
      )
      
      saveCardSelection(newSelection)
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to add hole card: $card", e)
      Result.failure(e)
    }
  }
  
  override suspend fun removeHoleCard(card: Card): Result<Unit> {
    return try {
      val currentSelection = _cardSelection.value
      val newSelection = currentSelection.copy(
        holeCards = currentSelection.holeCards - card
      )
      
      saveCardSelection(newSelection)
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to remove hole card: $card", e)
      Result.failure(e)
    }
  }
  
  override suspend fun addCommunityCard(card: Card): Result<Unit> {
    return try {
      val currentSelection = _cardSelection.value
      val validation = validationService.validateCommunityCardAddition(currentSelection, card)
      
      if (!validation.isValid) {
        return Result.failure(IllegalStateException((validation as com.example.pokercompanion.data.model.ValidationResult.Invalid).error.message))
      }
      
      val newSelection = currentSelection.copy(
        communityCards = currentSelection.communityCards + card
      )
      
      saveCardSelection(newSelection)
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to add community card: $card", e)
      Result.failure(e)
    }
  }
  
  override suspend fun removeCommunityCard(card: Card): Result<Unit> {
    return try {
      val currentSelection = _cardSelection.value
      val newSelection = currentSelection.copy(
        communityCards = currentSelection.communityCards - card
      )
      
      saveCardSelection(newSelection)
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to remove community card: $card", e)
      Result.failure(e)
    }
  }
  
  override suspend fun clearAllCards(): Result<Unit> {
    return try {
      saveCardSelection(CardSelection())
      Log.d(TAG, "All cards cleared")
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to clear all cards", e)
      Result.failure(e)
    }
  }
  
  override suspend fun clearHoleCards(): Result<Unit> {
    return try {
      val currentSelection = _cardSelection.value
      val newSelection = currentSelection.copy(holeCards = emptyList())
      saveCardSelection(newSelection)
      Log.d(TAG, "Hole cards cleared")
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to clear hole cards", e)
      Result.failure(e)
    }
  }
  
  override suspend fun clearCommunityCards(): Result<Unit> {
    return try {
      val currentSelection = _cardSelection.value
      val newSelection = currentSelection.copy(communityCards = emptyList())
      saveCardSelection(newSelection)
      Log.d(TAG, "Community cards cleared")
      Result.success(Unit)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to clear community cards", e)
      Result.failure(e)
    }
  }
}

@Serializable
private data class SerializableCardSelection(
  val holeCards: List<SerializableCard> = emptyList(),
  val communityCards: List<SerializableCard> = emptyList()
)

@Serializable
private data class SerializableCard(
  val rank: String,
  val suit: String
)

private fun CardSelection.toSerializable(): SerializableCardSelection {
  return SerializableCardSelection(
    holeCards = holeCards.map { card ->
      SerializableCard(card.rank.name, card.suit.name)
    },
    communityCards = communityCards.map { card ->
      SerializableCard(card.rank.name, card.suit.name)
    }
  )
}

private fun SerializableCardSelection.toCardSelection(): CardSelection {
  return CardSelection(
    holeCards = holeCards.mapNotNull { serializable ->
      try {
        val rank = Card.Rank.valueOf(serializable.rank)
        val suit = Card.Suit.valueOf(serializable.suit)
        Card(rank, suit)
      } catch (e: IllegalArgumentException) {
        Log.w("CardInputRepository", "Invalid card in serialized data: ${serializable.rank}${serializable.suit}")
        null
      }
    },
    communityCards = communityCards.mapNotNull { serializable ->
      try {
        val rank = Card.Rank.valueOf(serializable.rank)
        val suit = Card.Suit.valueOf(serializable.suit)
        Card(rank, suit)
      } catch (e: IllegalArgumentException) {
        Log.w("CardInputRepository", "Invalid card in serialized data: ${serializable.rank}${serializable.suit}")
        null
      }
    }
  )
}