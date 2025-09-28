package com.example.pokercompanion.equity

import com.example.pokercompanion.data.model.Card

interface EquityCache {
    fun get(key: String): EquityResult?
    fun put(key: String, result: EquityResult)
    fun clear()
    fun size(): Int
}

class LRUEquityCache(private val maxSize: Int = 100) : EquityCache {
    private val cache = LinkedHashMap<String, EquityResult>(maxSize, 0.75f, true)
    
    override fun get(key: String): EquityResult? = cache[key]
    
    override fun put(key: String, result: EquityResult) {
        if (cache.size >= maxSize) {
            cache.remove(cache.keys.first())
        }
        cache[key] = result
    }
    
    override fun clear() = cache.clear()
    
    override fun size(): Int = cache.size
}

object CacheKeyGenerator {
    fun generateKey(
        playerHands: List<List<Card>>,
        communityCards: List<Card>,
        iterations: Int
    ): String {
        val sortedHands = playerHands.map { hand -> 
            hand.sortedWith(compareBy({ it.rank.ordinal }, { it.suit.ordinal }))
        }.sortedBy { it.joinToString("") { card -> "${card.rank.ordinal}${card.suit.ordinal}" } }
        
        val sortedCommunity = communityCards.sortedWith(compareBy({ it.rank.ordinal }, { it.suit.ordinal }))
        
        return "${sortedHands.joinToString("|") { hand -> 
            hand.joinToString(",") { "${it.rank.ordinal}${it.suit.ordinal}" }
        }}:${sortedCommunity.joinToString(",") { "${it.rank.ordinal}${it.suit.ordinal}" }}:$iterations"
    }
}
