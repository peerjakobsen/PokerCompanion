# Technical Specification

This is the technical specification for the spec detailed in @.agent-os/specs/2025-08-31-equity-calculation-engine/spec.md

> Created: 2025-08-31
> Version: 1.0.0

## Technical Requirements

### Performance Requirements
- **Primary Calculation Time**: <200ms for 2-player equity calculation
- **Multi-player Performance**: <500ms for 9-player scenarios
- **Memory Usage**: <50MB peak memory during calculations
- **CPU Usage**: Utilize available cores with coroutines for parallel processing

### Algorithm Requirements
- **Simulation Method**: Monte Carlo simulation with random sampling
- **Hand Evaluation**: 7-card poker hand evaluator with lookup tables
- **Precision Control**: Configurable iterations (1K minimum, 100K maximum)
- **Early Termination**: Stop simulation when confidence interval threshold is met (see Confidence & Early Stop)

### Architecture Components
- **EquityEngine**: Main calculation coordinator
- **HandEvaluator**: 7-card hand strength evaluation
- **SimulationRunner**: Monte Carlo simulation executor
- **CardDeck**: Card dealing and deck management
- **EquityResult**: Result data structure with confidence metrics
- **PotOddsCalculator**: Utility for pot odds and required equity
- **OutsCounter**: Computes outs and street-by-street improvement probabilities

## Approach

### Core Algorithm Flow
1. **Input Validation**: Verify card combinations and player count
2. **Deck Setup**: Remove known cards from available deck
3. **Simulation Loop**: Run Monte Carlo iterations with random card dealing
4. **Hand Evaluation**: Evaluate all player hands using 7-card evaluator
5. **Result Aggregation**: Calculate win/tie percentages and confidence intervals

### Confidence & Early Stop
- **Confidence Method**: Wilson score interval (95% confidence) on per-player win rate; distribute tie fraction equally among players for equity stability.
- **Stop Criteria**:
  - Minimum iterations: 1,000 (configurable)
  - Two-player: half-width ≤ 1.5 percentage points
  - Three–six players: half-width ≤ 2.5 percentage points
  - Respect max iterations (e.g., 100K) even if not converged; expose achieved confidence.
- **Implementation**: Maintain running counts; recompute interval every N batches; stop when all tracked rates meet thresholds.

### Cancellation Semantics
- Suspendable work cooperatively checks `coroutineContext.isActive` each batch.
- `calculateEquity` cancels promptly with `CancellationException` when the caller scope is cancelled.
- `calculateEquityFlow` respects collector cancellation and completes early.

### Optimization Strategies
- **Lookup Tables**: Pre-computed hand rankings for fast evaluation
- **Coroutines**: Parallel simulation threads on multi-core devices
- **Memory Pooling**: Reuse card and hand objects to minimize GC pressure
- **Caching**: Store results for identical scenarios

### Integration Points
- **Card Input System**: Receive selected cards from UI components
- **State Management**: Update ViewModel with calculation results
- **Background Processing**: Run calculations on Dispatchers.Default
- **Progress Tracking**: Report calculation progress for long-running simulations
- **Equity Ring Visualization**: Provide per-player equity percentages and optional confidence for ring segments

### Pot Odds Calculation
- **Formula**: Pot odds = amount to call / (current pot + amount to call)
- **Derived**: Required equity = pot odds; break-even win probability equals required equity.
- **Outputs**: Ratio (e.g., 3:1), decimal odds, required equity percentage.

### Outs Counting
- **Definition**: Cards that improve hero’s hand rank on next street(s) given current community cards.
- **Method**: Enumerate remaining deck, apply one-card lookahead (turn or river), and compute combined probability for turn+river; de-duplicate actual out cards.
- **Note**: Baseline outs ignore opponent ranges; future enhancement may incorporate ranges.

## External Dependencies

### Kotlin Libraries
- **Kotlin Coroutines**: For parallel processing and background execution
- **Kotlin Collections**: For efficient card and hand data structures

### Android Framework
- **WorkManager**: For long-running background calculations (optional)
- **ViewModel/StateFlow**: For reactive result propagation to UI

### Performance Libraries
- **No External Dependencies**: Keep engine self-contained for performance
- **Consider**: kotlinx-collections-immutable for efficient card collections

### Testing Dependencies
- **JUnit 5**: Unit testing framework
- **Mockito/MockK**: Mocking for isolated testing
- **Benchmark Library**: Performance regression testing
