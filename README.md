# Poker Companion

A real-time Texas Hold'em assistant Android app built with Jetpack Compose and Kotlin. Designed to help recreational poker players make better decisions in casual home games with ultra-fast card input and discrete operation.

## 🎯 Features

### ✅ Implemented
- **Ultra-Fast Card Input System** - Pill-based interface enabling 2-3 tap card selection
- **Material 3 Design** - Modern Android UI with dark/light theme support
- **Haptic Feedback** - Discrete tactile feedback for live game usage
- **MVVM Architecture** - Reactive state management with StateFlow
- **Data Persistence** - Local state storage using DataStore
- **Comprehensive Validation** - Prevents duplicate cards and enforces poker rules
- **Accessibility Support** - Screen reader compatible with proper semantic properties
- **Performance Optimized** - <100ms UI updates, optimized Compose recomposition

### 🚧 Planned
- Equity calculation engine
- Pre-flop hand rankings
- Pot odds calculator
- Stealth mode for discrete operation

## 🏗️ Technical Architecture

### Technology Stack
- **Language**: Kotlin with JVM target 11
- **UI Framework**: Jetpack Compose with Material 3 design system
- **Architecture**: Single-Activity with MVVM pattern
- **Dependency Injection**: Hilt
- **State Management**: StateFlow with reactive UI updates
- **Data Persistence**: DataStore Preferences
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 36

### Project Structure
```
app/src/main/java/com/example/pokercompanion/
├── data/
│   ├── model/           # Data classes (Card, ValidationResult, CardSelection)
│   ├── repository/      # Repository pattern implementation
│   └── service/         # Business logic services (CardValidationService)
├── di/                  # Dependency injection modules
├── service/            # Android services (HapticFeedbackService)
├── ui/
│   ├── components/      # Reusable Compose components
│   ├── demo/           # Demo screens
│   ├── theme/          # Material 3 theming
│   └── utils/          # UI utilities
└── viewmodel/          # ViewModel layer
```

## 🚀 Getting Started

### Prerequisites
- Android Studio Giraffe (2023.2.1) or later
- JDK 17 or later
- Android SDK 24-36

### Building
```bash
# Build debug APK
./gradlew assembleDebug

# Install to connected device
./gradlew installDebug

# Run all tests
./gradlew test
./gradlew connectedAndroidTest

# Run lint checks
./gradlew lint
```

## 🧪 Testing

The project includes comprehensive test coverage:

- **Unit Tests**: ViewModel logic, validation service, data models
- **Integration Tests**: Repository patterns, data persistence
- **UI Tests**: Compose component interactions, accessibility
- **Performance Tests**: Response times, gesture optimization

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Run instrumented tests
./gradlew connectedAndroidTest

# Test specific component
./gradlew testDebugUnitTest --tests="*CardValidationServiceTest*"
```

## 🎮 Usage

### Card Input System
1. **Select Cards**: Tap card pills to select hole cards and community cards
2. **Rank Selection**: Long press to open rank selector overlay
3. **Validation**: Real-time feedback prevents duplicate selections
4. **Clear Options**: Swipe gestures for quick clearing operations

### Performance Targets
- **Card Input Response**: <200ms from tap to equity calculation
- **UI State Updates**: <100ms for reactive state changes
- **Haptic Feedback**: <50ms trigger response time

## 🛠️ Development Workflow

This project uses Agent OS for structured development:

### Available Commands
- `./gradlew assembleDebug` - Build debug APK
- `./gradlew test` - Run unit tests  
- `./gradlew lint` - Run code quality checks
- `./gradlew build` - Full build with all checks

### Architecture Decisions
- **Single Activity**: Simplified navigation with Compose
- **Repository Pattern**: Clean separation of data access
- **StateFlow**: Reactive state management for UI consistency
- **Hilt DI**: Simplified dependency management
- **Material 3**: Modern Android design language

## 📱 Screenshots

*Screenshots will be added as UI development progresses*

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Built with [Jetpack Compose](https://developer.android.com/jetpack/compose)
- Material 3 design system
- Agent OS development workflow

---

**Note**: This is a recreational poker tool designed for casual home games. Not intended for commercial gambling applications.