package com.example.pokercompanion.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pokercompanion.model.PlayingCard
import com.example.pokercompanion.model.Rank
import com.example.pokercompanion.model.Suit
import com.example.pokercompanion.ui.theme.PokerCompanionTheme
import com.example.pokercompanion.ui.utils.suitRowAccessibility

@Composable
fun CardSuitRow(
    suit: Suit,
    cards: List<PlayingCard?>,
    selectedCards: Set<PlayingCard>,
    invalidCards: Set<PlayingCard>,
    onCardClick: (Int) -> Unit,
    onCardLongClick: (Int) -> Unit,
    stealthMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    
    // Remember stable card states to optimize recomposition
    val cardStates = remember(cards, selectedCards, invalidCards) {
        derivedStateOf {
            cards.mapIndexed { index, card ->
                when {
                    card != null && invalidCards.contains(card) -> CardPillState.INVALID
                    card != null && selectedCards.contains(card) -> CardPillState.SELECTED
                    else -> CardPillState.UNSELECTED
                }
            }
        }
    }.value
    
    // Accessibility description for the entire row
    val suitRowDescription = "Row of ${suit.displayName} cards"
    
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Suit label with icon
        Text(
            text = "${suit.symbol} ${suit.displayName}",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = if (suit == Suit.HEARTS || suit == Suit.DIAMONDS) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        
        // Horizontally scrollable row of cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .suitRowAccessibility(
                    suit = suit,
                    cardCount = cards.size,
                    selectedCount = selectedCards.filter { it.suit == suit }.size
                ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ensure we have exactly 5 card slots (standard for poker)
            val cardSlots = remember(cards) {
                cards.take(5) + List(maxOf(0, 5 - cards.size)) { null }
            }
            
            cardSlots.forEachIndexed { index, card ->
                // Use stable key for better recomposition performance
                key(index, card?.rank, card?.suit) {
                    CardPill(
                        card = card,
                        state = cardStates.getOrElse(index) { CardPillState.UNSELECTED },
                        onClick = { onCardClick(index) },
                        onLongClick = { onCardLongClick(index) },
                        stealthMode = stealthMode,
                        position = index,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CardSuitRowPreview() {
    PokerCompanionTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Spades row with some cards
            CardSuitRow(
                suit = Suit.SPADES,
                cards = listOf(
                    PlayingCard(Rank.ACE, Suit.SPADES),
                    PlayingCard(Rank.KING, Suit.SPADES),
                    null,
                    null,
                    null
                ),
                selectedCards = setOf(PlayingCard(Rank.ACE, Suit.SPADES)),
                invalidCards = emptySet(),
                onCardClick = {},
                onCardLongClick = {}
            )
            
            // Hearts row with validation state
            CardSuitRow(
                suit = Suit.HEARTS,
                cards = listOf(
                    PlayingCard(Rank.QUEEN, Suit.HEARTS),
                    PlayingCard(Rank.JACK, Suit.HEARTS),
                    PlayingCard(Rank.TEN, Suit.HEARTS),
                    null,
                    null
                ),
                selectedCards = setOf(PlayingCard(Rank.QUEEN, Suit.HEARTS)),
                invalidCards = setOf(PlayingCard(Rank.TEN, Suit.HEARTS)),
                onCardClick = {},
                onCardLongClick = {}
            )
            
            // Empty diamonds row
            CardSuitRow(
                suit = Suit.DIAMONDS,
                cards = emptyList(),
                selectedCards = emptySet(),
                invalidCards = emptySet(),
                onCardClick = {},
                onCardLongClick = {}
            )
        }
    }
}