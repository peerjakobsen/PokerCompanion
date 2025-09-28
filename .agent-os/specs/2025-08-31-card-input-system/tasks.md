# Spec Tasks

These are the tasks to be completed for the spec detailed in @.agent-os/specs/2025-08-31-card-input-system/spec.md

> Created: 2025-08-31
> Status: Ready for Implementation

## Tasks

### Task 1: UI Components Implementation
**Objective:** Implement Jetpack Compose components with Material 3 design for card input interface

- [x] 1.1 Write Compose UI tests for CardPill component interactions
- [x] 1.2 Create CardPill Compose component with Material 3 styling
  - [x] 1.2.1 Implement card rank and suit display states
  - [x] 1.2.2 Add visual feedback states (selected, unselected, invalid)
  - [x] 1.2.3 Apply Material 3 color tokens and typography
- [x] 1.3 Create CardSuitRow Compose component for suit grouping
  - [x] 1.3.1 Implement horizontal scrolling layout
  - [x] 1.3.2 Add spacing and alignment using Compose modifiers
  - [x] 1.3.3 Optimize recomposition with remember and derivedStateOf
- [x] 1.4 Implement RankSelector overlay component
  - [x] 1.4.1 Create modal bottom sheet or dialog for rank selection
  - [x] 1.4.2 Add rank grid layout with proper touch targets
  - [x] 1.4.3 Implement dismissal gestures and animations
- [x] 1.5 Add Dark/Light theme support
  - [x] 1.5.1 Define theme-aware color schemes for card components
  - [x] 1.5.2 Test component appearance in both themes
- [x] 1.6 Verify UI components with Compose UI tests

### Task 2: ViewModel and State Management
**Objective:** Implement MVVM architecture with StateFlow for card input state management

- [x] 2.1 Write unit tests for CardInputViewModel state transitions
- [x] 2.2 Create CardInputViewModel with StateFlow state management
  - [x] 2.2.1 Define CardInputState data class with card selections
  - [x] 2.2.2 Implement StateFlow for reactive UI updates
  - [x] 2.2.3 Add methods for card selection and deselection
- [x] 2.3 Implement card validation logic
  - [x] 2.3.1 Create validation rules for duplicate card prevention
  - [x] 2.3.2 Add validation for maximum card limits (2 hole cards, 5 community)
  - [x] 2.3.3 Implement real-time validation feedback
- [x] 2.4 Add gesture handling in ViewModel
  - [x] 2.4.1 Handle tap gestures for card selection/deselection
  - [x] 2.4.2 Implement long press for card modification
  - [x] 2.4.3 Add swipe gestures for quick clear actions
- [x] 2.5 Implement clear and reset functionality
  - [x] 2.5.1 Add methods to clear individual card selections
  - [x] 2.5.2 Implement full reset of all card inputs
- [x] 2.6 Verify ViewModel behavior with unit tests

### Task 3: Haptic Feedback and Performance Integration
**Objective:** Integrate Android haptic feedback APIs and optimize performance for smooth interactions

- [x] 3.1 Write integration tests for haptic feedback triggers
- [x] 3.2 Implement HapticFeedback integration
  - [x] 3.2.1 Add haptic feedback for card selection actions
  - [x] 3.2.2 Implement different haptic patterns for various interactions
  - [x] 3.2.3 Add haptic feedback for validation errors
- [x] 3.3 Optimize Compose performance
  - [x] 3.3.1 Implement stable keys for LazyRow/LazyColumn components
  - [x] 3.3.2 Use remember and mutableStateOf appropriately
  - [x] 3.3.3 Minimize recomposition with derivedStateOf for computed values
- [x] 3.4 Add gesture recognition optimization
  - [x] 3.4.1 Implement proper touch target sizes (minimum 48dp)
  - [x] 3.4.2 Add gesture conflict resolution for overlapping touch areas
  - [x] 3.4.3 Optimize gesture detection for fast tapping scenarios
- [x] 3.5 Implement accessibility features
  - [x] 3.5.1 Add content descriptions for card components
  - [x] 3.5.2 Implement semantic properties for screen readers
  - [x] 3.5.3 Add accessibility actions for card selection
- [x] 3.6 Verify integration with performance and accessibility tests

### Task 4: Data Layer and Repository Implementation
**Objective:** Implement repository pattern and data persistence for card input system

- [x] 4.1 Write unit tests for CardRepository and validation service
- [x] 4.2 Create CardValidationService
  - [x] 4.2.1 Implement card validation business logic
  - [x] 4.2.2 Add duplicate detection algorithms
  - [x] 4.2.3 Create validation result data classes
- [x] 4.3 Implement CardInputRepository
  - [x] 4.3.1 Create repository interface for card input operations
  - [x] 4.3.2 Implement local state persistence using DataStore
  - [x] 4.3.3 Add methods for saving and retrieving card selections
- [x] 4.4 Add dependency injection setup
  - [x] 4.4.1 Configure Hilt modules for repository and services
  - [x] 4.4.2 Inject dependencies into ViewModel
  - [x] 4.4.3 Set up proper scoping for repository instances
- [x] 4.5 Implement error handling and logging
  - [x] 4.5.1 Add try-catch blocks for data operations
  - [x] 4.5.2 Implement proper error states in StateFlow
  - [x] 4.5.3 Add logging for debugging and monitoring
- [x] 4.6 Verify data layer with integration tests

### Task 5: UI/UX Improvements and Refinements
**Objective:** Enhance user interface based on user feedback and improve card organization

- [x] 5.1 Remove instructional "How to Use" section from demo screen
  - [x] 5.1.1 Clean up CardInputDemoScreen layout
  - [x] 5.1.2 Optimize screen space utilization
- [x] 5.2 Implement separate card display boxes
  - [x] 5.2.1 Create dedicated "Hand Cards" display (2 cards max)
  - [x] 5.2.2 Create dedicated "Table Cards" display (5 cards max)
  - [x] 5.2.3 Add visual highlighting for active card selection area
- [x] 5.3 Enhance card selection flow
  - [x] 5.3.1 Highlight Hand Cards box when selecting first 2 cards
  - [x] 5.3.2 Auto-switch highlighting to Table Cards box after 2 cards selected
  - [x] 5.3.3 Display proper card counts (X/2 for hand, X/5 for table)
- [x] 5.4 Verify UI improvements with user testing