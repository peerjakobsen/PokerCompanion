package com.example.pokercompanion.equity

import com.example.pokercompanion.data.model.Card
import org.junit.Test
import org.junit.Assert.*

class EquityCacheTest {

    @Test
    fun `LRUEquityCache stores and retrieves results`() {
        val cache = LRUEquityCache(maxSize = 2)
        val result1 = EquityResult(listOf(0.6, 0.4), 1000, 100)
        val result2 = EquityResult(listOf(0.7, 0.3), 2000, 150)
        
        cache.put("key1", result1)
        cache.put("key2", result2)
        
        assertEquals(result1, cache.get("key1"))
        assertEquals(result2, cache.get("key2"))
        assertEquals(2, cache.size())
    }

    @Test
    fun `LRUEquityCache evicts oldest when full`() {
        val cache = LRUEquityCache(maxSize = 2)
        val result1 = EquityResult(listOf(0.6, 0.4), 1000, 100)
        val result2 = EquityResult(listOf(0.7, 0.3), 2000, 150)
        val result3 = EquityResult(listOf(0.8, 0.2), 3000, 200)
        
        cache.put("key1", result1)
        cache.put("key2", result2)
        cache.put("key3", result3) // Should evict key1
        
        assertNull(cache.get("key1"))
        assertEquals(result2, cache.get("key2"))
        assertEquals(result3, cache.get("key3"))
        assertEquals(2, cache.size())
    }

    @Test
    fun `LRUEquityCache clear removes all entries`() {
        val cache = LRUEquityCache()
        cache.put("key1", EquityResult(listOf(0.6, 0.4), 1000, 100))
        cache.put("key2", EquityResult(listOf(0.7, 0.3), 2000, 150))
        
        cache.clear()
        
        assertNull(cache.get("key1"))
        assertNull(cache.get("key2"))
        assertEquals(0, cache.size())
    }

    @Test
    fun `CacheKeyGenerator creates consistent keys`() {
        val playerHands = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS)),
            listOf(Card(Card.Rank.TWO, Card.Suit.CLUBS), Card(Card.Rank.THREE, Card.Suit.DIAMONDS))
        )
        val communityCards = listOf(Card(Card.Rank.QUEEN, Card.Suit.SPADES))
        
        val key1 = CacheKeyGenerator.generateKey(playerHands, communityCards, 1000)
        val key2 = CacheKeyGenerator.generateKey(playerHands, communityCards, 1000)
        
        assertEquals(key1, key2)
    }

    @Test
    fun `CacheKeyGenerator creates different keys for different inputs`() {
        val playerHands1 = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS))
        )
        val playerHands2 = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.HEARTS), Card(Card.Rank.KING, Card.Suit.SPADES))
        )
        val communityCards = listOf(Card(Card.Rank.QUEEN, Card.Suit.SPADES))
        
        val key1 = CacheKeyGenerator.generateKey(playerHands1, communityCards, 1000)
        val key2 = CacheKeyGenerator.generateKey(playerHands2, communityCards, 1000)
        
        assertNotEquals(key1, key2)
    }

    @Test
    fun `CacheKeyGenerator normalizes hand order`() {
        val playerHands1 = listOf(
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS)),
            listOf(Card(Card.Rank.TWO, Card.Suit.CLUBS), Card(Card.Rank.THREE, Card.Suit.DIAMONDS))
        )
        val playerHands2 = listOf(
            listOf(Card(Card.Rank.TWO, Card.Suit.CLUBS), Card(Card.Rank.THREE, Card.Suit.DIAMONDS)),
            listOf(Card(Card.Rank.ACE, Card.Suit.SPADES), Card(Card.Rank.KING, Card.Suit.HEARTS))
        )
        val communityCards = listOf(Card(Card.Rank.QUEEN, Card.Suit.SPADES))
        
        val key1 = CacheKeyGenerator.generateKey(playerHands1, communityCards, 1000)
        val key2 = CacheKeyGenerator.generateKey(playerHands2, communityCards, 1000)
        
        assertEquals(key1, key2)
    }
}
