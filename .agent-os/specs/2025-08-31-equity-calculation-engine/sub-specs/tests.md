# Tests Specification

This is the tests coverage details for the spec detailed in @.agent-os/specs/2025-08-31-equity-calculation-engine/spec.md

> Created: 2025-08-31
> Version: 1.0.0

## Test Coverage

### Unit Tests (95% Coverage Target)

#### EquityEngine Tests
- **calculateEquity()**: Verify correct equity calculations for known scenarios
- **Performance Tests**: Ensure <200ms execution time for 2-player scenarios
- **Input Validation**: Test invalid card combinations and player counts
- **Edge Cases**: All-in preflop, identical hole cards, insufficient deck cards

#### HandEvaluator Tests
- **Hand Rankings**: Verify correct ordering of all poker hands
- **7-Card Evaluation**: Test best 5-card selection from 7 available
- **Tie Breaking**: Verify correct tie-breaker logic (kickers only; no suit-based tiebreakers in Texas Hold'em)
- **Performance**: Benchmark evaluation speed for regression testing

#### SimulationRunner Tests
- **Monte Carlo Accuracy**: Verify convergence to theoretical values
- **Iteration Control**: Test configurable precision levels
- **Parallel Processing**: Verify thread-safe operation with coroutines
- **Progress Reporting**: Test callback mechanism and cancellation
- **Early Stop & CI**: Validate Wilson interval thresholds (≤1.5pp 2-player; ≤2.5pp 3–9 players)

#### Card and Deck Tests
- **Card Equality**: Test card comparison and hashing
- **Deck Completeness**: Verify 52-card deck without duplicates
- **Card Removal**: Test proper deck state after dealing known cards
- **Invalid Operations**: Test dealing from empty deck scenarios

### Integration Tests

#### ViewModel Integration
- **State Flow Updates**: Test reactive equity calculation updates
- **Cancellation Handling**: Verify proper cleanup of running calculations
- **Error Propagation**: Test error handling from engine to UI layer
- **Memory Leaks**: Verify proper coroutine cleanup and resource management

#### Pot Odds & Outs Integration
- **Pot Odds**: Validate ratio/decimal/required equity outputs across sample pot/call values
- **Outs Counting**: Validate outs set and turn/river/combined probabilities for common draws (e.g., open-ended straight, flush draw)

#### UI Integration Tests
- **Card Input to Calculation**: End-to-end test from card selection to results
- **Progress Updates**: Test UI responsiveness during long calculations
- **Result Display**: Verify correct equity percentage formatting and display
- **User Interactions**: Test cancellation, recalculation, and input changes

### Performance Tests

#### Benchmark Tests
- **Calculation Speed**: Automated benchmarking with various scenarios
- **Memory Usage**: Monitor peak memory during intensive calculations
- **Battery Impact**: Test CPU usage and power consumption
- **Regression Detection**: Alert on performance degradation >10%

#### Load Testing
- **Concurrent Calculations**: Test multiple simultaneous equity calculations
- **Memory Pressure**: Test behavior under low memory conditions
- **Long-Running Simulations**: Test 100K iteration calculations
- **Device Variety**: Test on different Android API levels and hardware

## Mocking Requirements

### External Dependencies
- **System Clock**: Mock for deterministic timing tests
- **Random Number Generator**: Mock for predictable simulation results
- **Coroutine Dispatchers**: Use TestDispatcher for controlled execution
- **Device Resources**: Mock memory and CPU constraints

### Test Data Sets
- **Known Equity Scenarios**: Pre-calculated results for regression testing
- **Edge Case Hands**: Specific card combinations for boundary testing
- **Performance Baselines**: Reference times for different calculation types
- **Error Conditions**: Invalid inputs and system failure scenarios

### Mock Strategy
```kotlin
// Example test setup
class EquityEngineTest {
    @Mock private lateinit var mockRandom: Random
    @Mock private lateinit var mockProgressCallback: (Float) -> Unit
    
    @Test
    fun `calculateEquity returns expected result for pocket aces vs random`() {
        // Given known seed and expected outcome
        whenever(mockRandom.nextInt(any())).thenReturn(/* predictable sequence */)
        
        // When calculating equity
        val result = equityEngine.calculateEquity(/* test parameters */)
        
        // Then verify expected equity percentage
        assertThat(result.playerEquities[heroId]?.equity).isCloseTo(0.85f, offset(0.02f))
    }
}
```
