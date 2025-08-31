package com.example.pokercompanion.service

import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.model.Rank
import com.example.pokercompanion.model.Suit
import com.example.pokercompanion.viewmodel.CardType
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class CardValidationServiceTest {

    private lateinit var validationService: CardValidationService

    @Before
    fun setup() {
        validationService = CardValidationService()
    }

    @Test
    fun `validateCardSelection allows valid hole card selection`() {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        val holeCards = emptyList<PlayingCard>()
        val communityCards = emptyList<PlayingCard>()
        
        val result = validationService.validateCardSelection(
            card = card,
            cardType = CardType.HOLE,
            currentHoleCards = holeCards,
            currentCommunityCards = communityCards
        )
        
        assertTrue(result.isValid)
        assertNull(result.errorMessage)
        assertNull(result.errorType)
    }

    @Test
    fun `validateCardSelection prevents duplicate card selection`() {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        val holeCards = listOf(card)
        val communityCards = emptyList<PlayingCard>()
        
        val result = validationService.validateCardSelection(
            card = card,
            cardType = CardType.COMMUNITY,
            currentHoleCards = holeCards,
            currentCommunityCards = communityCards
        )
        
        assertFalse(result.isValid)
        assertEquals("This card is already selected", result.errorMessage)
        assertEquals(ValidationErrorType.DUPLICATE_CARD, result.errorType)
    }

    @Test
    fun `validateCardSelection prevents more than 2 hole cards`() {
        val card1 = PlayingCard(Rank.ACE, Suit.SPADES)
        val card2 = PlayingCard(Rank.KING, Suit.HEARTS)
        val newCard = PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        val holeCards = listOf(card1, card2)
        val communityCards = emptyList<PlayingCard>()
        
        val result = validationService.validateCardSelection(
            card = newCard,
            cardType = CardType.HOLE,
            currentHoleCards = holeCards,
            currentCommunityCards = communityCards
        )
        
        assertFalse(result.isValid)
        assertEquals("Maximum 2 hole cards allowed", result.errorMessage)
        assertEquals(ValidationErrorType.MAX_HOLE_CARDS_EXCEEDED, result.errorType)
    }

    @Test
    fun `validateCardSelection prevents more than 5 community cards`() {
        val cards = listOf(
            PlayingCard(Rank.ACE, Suit.SPADES),
            PlayingCard(Rank.KING, Suit.HEARTS),
            PlayingCard(Rank.QUEEN, Suit.DIAMONDS),
            PlayingCard(Rank.JACK, Suit.CLUBS),
            PlayingCard(Rank.TEN, Suit.SPADES)
        )
        val newCard = PlayingCard(Rank.NINE, Suit.HEARTS)
        val holeCards = emptyList<PlayingCard>()
        
        val result = validationService.validateCardSelection(
            card = newCard,
            cardType = CardType.COMMUNITY,
            currentHoleCards = holeCards,
            currentCommunityCards = cards
        )
        
        assertFalse(result.isValid)
        assertEquals("Maximum 5 community cards allowed", result.errorMessage)
        assertEquals(ValidationErrorType.MAX_COMMUNITY_CARDS_EXCEEDED, result.errorType)
    }

    @Test
    fun `validateCurrentState allows valid state`() {
        val holeCards = listOf(
            PlayingCard(Rank.ACE, Suit.SPADES),
            PlayingCard(Rank.KING, Suit.HEARTS)
        )
        val communityCards = listOf(
            PlayingCard(Rank.QUEEN, Suit.DIAMONDS),
            PlayingCard(Rank.JACK, Suit.CLUBS),
            PlayingCard(Rank.TEN, Suit.SPADES)
        )
        
        val result = validationService.validateCurrentState(holeCards, communityCards)
        
        assertTrue(result.isValid)
        assertNull(result.errorMessage)
        assertNull(result.errorType)
    }

    @Test
    fun `validateCurrentState detects duplicate cards across lists`() {
        val duplicateCard = PlayingCard(Rank.ACE, Suit.SPADES)
        val holeCards = listOf(duplicateCard)
        val communityCards = listOf(duplicateCard)
        
        val result = validationService.validateCurrentState(holeCards, communityCards)
        
        assertFalse(result.isValid)
        assertTrue(result.errorMessage!!.contains("Duplicate card detected"))
        assertEquals(ValidationErrorType.DUPLICATE_CARD, result.errorType)
    }

    @Test
    fun `validateCurrentState detects too many hole cards`() {
        val holeCards = listOf(
            PlayingCard(Rank.ACE, Suit.SPADES),
            PlayingCard(Rank.KING, Suit.HEARTS),
            PlayingCard(Rank.QUEEN, Suit.DIAMONDS)
        )
        val communityCards = emptyList<PlayingCard>()
        
        val result = validationService.validateCurrentState(holeCards, communityCards)
        
        assertFalse(result.isValid)
        assertTrue(result.errorMessage!!.contains("Too many hole cards"))
        assertEquals(ValidationErrorType.MAX_HOLE_CARDS_EXCEEDED, result.errorType)
    }

    @Test
    fun `validateCurrentState detects too many community cards`() {
        val holeCards = emptyList<PlayingCard>()
        val communityCards = listOf(
            PlayingCard(Rank.ACE, Suit.SPADES),
            PlayingCard(Rank.KING, Suit.HEARTS),
            PlayingCard(Rank.QUEEN, Suit.DIAMONDS),
            PlayingCard(Rank.JACK, Suit.CLUBS),
            PlayingCard(Rank.TEN, Suit.SPADES),
            PlayingCard(Rank.NINE, Suit.HEARTS)
        )
        
        val result = validationService.validateCurrentState(holeCards, communityCards)
        
        assertFalse(result.isValid)
        assertTrue(result.errorMessage!!.contains("Too many community cards"))
        assertEquals(ValidationErrorType.MAX_COMMUNITY_CARDS_EXCEEDED, result.errorType)
    }

    @Test
    fun `canSelectCard returns true for valid selection`() {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        val holeCards = emptyList<PlayingCard>()
        val communityCards = emptyList<PlayingCard>()
        
        val canSelect = validationService.canSelectCard(
            card = card,
            cardType = CardType.HOLE,
            currentHoleCards = holeCards,
            currentCommunityCards = communityCards
        )
        
        assertTrue(canSelect)
    }

    @Test
    fun `canSelectCard returns false for invalid selection`() {
        val card = PlayingCard(Rank.ACE, Suit.SPADES)
        val holeCards = listOf(card)
        val communityCards = emptyList<PlayingCard>()
        
        val canSelect = validationService.canSelectCard(
            card = card,
            cardType = CardType.COMMUNITY,
            currentHoleCards = holeCards,
            currentCommunityCards = communityCards
        )
        
        assertFalse(canSelect)
    }

    @Test
    fun `getDetailedValidationMessage returns appropriate message with suggestion`() {
        val validationResult = ValidationResult(
            isValid = false,
            errorMessage = "This card is already selected",
            errorType = ValidationErrorType.DUPLICATE_CARD
        )
        
        val message = validationService.getDetailedValidationMessage(
            validationResult = validationResult,
            suggestedAction = "Please select a different card"
        )
        
        assertEquals("This card is already selected. Please select a different card", message)
    }

    @Test
    fun `getDetailedValidationMessage returns success message for valid result`() {
        val validationResult = ValidationResult(isValid = true)
        
        val message = validationService.getDetailedValidationMessage(validationResult)
        
        assertEquals("All cards valid", message)
    }
}