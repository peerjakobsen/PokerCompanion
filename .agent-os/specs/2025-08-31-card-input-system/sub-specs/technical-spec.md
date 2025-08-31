# Technical Specification

This is the technical specification for the spec detailed in @.agent-os/specs/2025-08-31-card-input-system/spec.md

> Created: 2025-08-31
> Version: 1.0.0

## Technical Requirements

### Architecture Pattern
- **MVVM Architecture**: Implement using ViewModel + StateFlow pattern for reactive state management
- **Single Activity**: Use Compose Navigation within single-activity architecture
- **Jetpack Compose UI**: Full Compose implementation with Material 3 design system
- **Reactive State**: StateFlow for card selection state, validation state, and UI state

### Core UI Components

#### CardPill Component
```kotlin
@Composable
fun CardPill(
    card: PlayingCard?,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
)
```
- Material 3 styled pill with rounded corners
- Dynamic color based on card suit (red/black)
- Selected/unselected visual states
- Haptic feedback integration
- Accessibility support with content descriptions

#### CardSuitRow Component
```kotlin
@Composable
fun CardSuitRow(
    suit: Suit,
    cards: List<PlayingCard?>,
    onCardClick: (Int) -> Unit,
    onCardLongClick: (Int) -> Unit,
    modifier: Modifier = Modifier
)
```
- Horizontal layout of 5 CardPill components per suit
- Custom poker suit icons (♠️, ♥️, ♦️, ♣️)
- Responsive spacing and sizing
- Touch target optimization (minimum 48dp)

#### RankSelector Component
```kotlin
@Composable
fun RankSelector(
    availableRanks: List<Rank>,
    onRankSelected: (Rank) -> Unit,
    onDismiss: () -> Unit,
    isVisible: Boolean
)
```
- Modal overlay/dialog presentation
- Grid layout of available ranks (A, K, Q, J, 10, 9, 8, 7, 6, 5, 4, 3, 2)
- Disabled state for unavailable ranks
- Smooth enter/exit animations

### State Management

#### CardInputViewModel
```kotlin
class CardInputViewModel : ViewModel() {
    private val _selectedCards = MutableStateFlow<Map<CardPosition, PlayingCard?>>(emptyMap())
    val selectedCards: StateFlow<Map<CardPosition, PlayingCard?>> = _selectedCards.asStateFlow()
    
    private val _validationState = MutableStateFlow<ValidationState>(ValidationState.Valid)
    val validationState: StateFlow<ValidationState> = _validationState.asStateFlow()
    
    private val _uiState = MutableStateFlow(CardInputUiState())
    val uiState: StateFlow<CardInputUiState> = _uiState.asStateFlow()
}
```

#### State Models
```kotlin
data class CardInputUiState(
    val showRankSelector: Boolean = false,
    val selectedPosition: CardPosition? = null,
    val availableRanks: List<Rank> = Rank.values().toList()
)

sealed class ValidationState {
    object Valid : ValidationState()
    data class Invalid(val duplicateCard: PlayingCard) : ValidationState()
}

enum class CardPosition {
    HOLE_1, HOLE_2,
    FLOP_1, FLOP_2, FLOP_3,
    TURN, RIVER
}
```

### Gesture Recognition System

#### Touch Handling
- **Tap Detection**: Single tap opens RankSelector for empty positions, shows card info for filled positions
- **Long Press**: 500ms threshold triggers clear action with haptic feedback
- **Swipe Gestures**: Horizontal swipe on card for undo functionality
- **Touch Feedback**: HapticFeedback.performHapticFeedback() integration

#### Implementation Pattern
```kotlin
Modifier
    .pointerInput(Unit) {
        detectTapGestures(
            onTap = { onCardClick() },
            onLongPress = { onCardLongClick() }
        )
    }
    .combinedClickable(
        onClick = onCardClick,
        onLongClick = onCardLongClick
    )
```

### Performance Optimization

#### Recomposition Optimization
- Use `remember` for expensive calculations
- Implement `derivedStateOf` for computed values
- Apply `@Stable` annotations where appropriate
- Use `LazyColumn` for large lists (if needed for rank selection)

#### Memory Management
- StateFlow collection with lifecycle awareness
- Proper ViewModel cleanup
- Efficient card state representation
- Minimal object allocations during gestures

#### Response Time Requirements
- Target <100ms for UI state updates
- <50ms for haptic feedback triggers
- <200ms for validation logic execution
- Smooth 60fps animations for state transitions

### Theme Integration

#### Material 3 Theming
```kotlin
// Card colors based on suit
val cardColors = CardDefaults.colors(
    spadeColor = MaterialTheme.colorScheme.onSurface,
    heartColor = MaterialTheme.colorScheme.error,
    diamondColor = MaterialTheme.colorScheme.error,
    clubColor = MaterialTheme.colorScheme.onSurface
)

// Dark/Light mode support
val cardSurfaceColor = MaterialTheme.colorScheme.surface
val cardContentColor = MaterialTheme.colorScheme.onSurface
```

#### Stealth Mode Support
- Reduced visual feedback in stealth mode
- Dimmed colors and minimal animations
- Haptic feedback remains active
- Quick hide/show functionality

### Validation Logic

#### Duplicate Prevention
```kotlin
fun validateCardSelection(
    newCard: PlayingCard,
    currentCards: Map<CardPosition, PlayingCard?>
): ValidationResult {
    val existingCards = currentCards.values.filterNotNull()
    return if (newCard in existingCards) {
        ValidationResult.Duplicate(newCard)
    } else {
        ValidationResult.Valid
    }
}
```

#### Business Rules
- No duplicate cards across all positions
- Real-time validation during selection
- Visual feedback for validation errors
- Clear error messaging

## Approach

### Implementation Strategy
1. **Bottom-Up Development**: Start with CardPill component, then CardSuitRow, then full screen
2. **State-First**: Implement ViewModel and state management before UI components
3. **Incremental Testing**: Unit tests for each component and integration tests for workflows
4. **Performance Monitoring**: Profile recomposition and gesture response times

### Component Hierarchy
```
CardInputScreen
├── PlayerCardsSection
│   └── CardSuitRow (Hole cards)
├── BoardCardsSection
│   ├── CardSuitRow (Flop)
│   ├── CardPill (Turn)
│   └── CardPill (River)
└── RankSelector (Modal)
```

### Integration Points
- **Card Validation Service**: Call validation on each card selection
- **Equity Calculation**: Trigger calculation when valid hand is complete
- **Navigation**: Integration with main app navigation
- **Theme System**: Material 3 dynamic theming support

### Testing Strategy
- **Unit Tests**: ViewModel state logic, validation functions
- **UI Tests**: Component rendering, gesture recognition
- **Integration Tests**: End-to-end card selection workflows
- **Performance Tests**: Response time and memory usage validation