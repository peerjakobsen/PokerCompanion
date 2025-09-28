# API Specification

This is the API specification for the spec detailed in @.agent-os/specs/2025-08-31-equity-calculation-engine/spec.md

> Created: 2025-08-31
> Version: 1.0.0

## Endpoints

### EquityEngine Interface

#### calculateEquity()
```kotlin
suspend fun calculateEquity(
    players: List<PlayerHand>,
    communityCards: List<Card> = emptyList(),
    iterations: Int = 10000,
    progressCallback: ((Float) -> Unit)? = null
): EquityResult
```

**Parameters:**
- `players`: List of player hands (2-9 players)
- `communityCards`: Community cards (0-5 cards)
- `iterations`: Monte Carlo iterations (1K-100K)
- `progressCallback`: Optional progress updates (0.0-1.0)

**Returns:** `EquityResult` with equity percentages and confidence metrics

Note: This suspend function is cancellable. The simulation loop cooperatively checks coroutine cancellation and throws `CancellationException` when cancelled.

#### calculateEquityFlow()
```kotlin
fun calculateEquityFlow(
    players: List<PlayerHand>,
    communityCards: List<Card> = emptyList(),
    iterations: Int = 10000
): Flow<EquityProgress>
```

**Returns:** Flow of calculation progress and final results

Note: The returned `Flow` respects collector cancellation and will complete early when cancelled.

### Pot Odds Utilities

#### calculatePotOdds()
```kotlin
fun calculatePotOdds(
    potSize: Long,
    amountToCall: Long
): PotOddsResult
```

#### PotOddsResult
```kotlin
data class PotOddsResult(
    val ratio: String,          // e.g., "3:1"
    val decimalOdds: Double,    // e.g., 0.25 for 3:1
    val requiredEquity: Double  // percentage in [0.0, 1.0]
)
```

### Outs Counting

#### countOuts()
```kotlin
fun countOuts(
    heroCards: List<Card>,      // Exactly 2 cards
    communityCards: List<Card>  // 0-5 cards
): OutsResult
```

#### OutsResult
```kotlin
data class OutsResult(
    val outs: List<Card>,
    val turnHitProbability: Double,      // chance to improve on turn
    val riverHitProbability: Double,     // chance to improve on river (given miss on turn)
    val turnOrRiverProbability: Double   // combined probability by river
)
```

### Data Classes

#### PlayerHand
```kotlin
data class PlayerHand(
    val playerId: String,
    val holeCards: List<Card>, // Exactly 2 cards
    val isHero: Boolean = false
)
```

#### Card
```kotlin
data class Card(
    val rank: Rank, // A, K, Q, J, 10, 9, 8, 7, 6, 5, 4, 3, 2
    val suit: Suit  // Spades, Hearts, Diamonds, Clubs
)
```

#### EquityResult
```kotlin
data class EquityResult(
    val playerEquities: Map<String, PlayerEquity>,
    val calculationTime: Long, // milliseconds
    val iterations: Int,
    val confidence: Float // 0.0-1.0
)
```

#### PlayerEquity
```kotlin
data class PlayerEquity(
    val playerId: String,
    val winPercentage: Float,
    val tiePercentage: Float,
    val equity: Float // winPercentage + (tiePercentage / numPlayers)
)
```

## Controllers

### EquityCalculationViewModel

#### State Management
```kotlin
class EquityCalculationViewModel : ViewModel() {
    private val _equityState = MutableStateFlow<EquityState>(EquityState.Idle)
    val equityState: StateFlow<EquityState> = _equityState.asStateFlow()
    
    private val equityEngine = EquityEngine()
    
    fun calculateEquity(
        heroCards: List<Card>,
        opponentCount: Int,
        communityCards: List<Card> = emptyList()
    )

    fun cancelCalculation()
}
```

#### State Classes
```kotlin
sealed class EquityState {
    object Idle : EquityState()
    data class Calculating(val progress: Float) : EquityState()
    data class Success(val result: EquityResult) : EquityState()
    data class Error(val message: String) : EquityState()
}
```

### EquityRepository

#### Caching Layer
```kotlin
class EquityRepository {
    private val equityEngine = EquityEngine()
    private val cache = LruCache<String, EquityResult>(maxSize = 100)
    
    suspend fun calculateEquity(request: EquityRequest): EquityResult
    private fun getCacheKey(request: EquityRequest): String
    private fun shouldCache(result: EquityResult): Boolean
}
```

### UI Data Contract
- Equity ring consumes: `EquityResult.playerEquities` mapped to visual segments by player; may display confidence as an optional ring overlay or tooltip.
