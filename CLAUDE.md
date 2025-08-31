# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Poker Companion is an Android Texas Hold'em assistant app built with Jetpack Compose and Kotlin. The app provides ultra-fast card input and equity calculations for casual poker players in home games, emphasizing offline functionality and discrete operation.

## Development Commands

### Build and Run
```bash
./gradlew assembleDebug          # Build debug APK
./gradlew installDebug           # Install debug APK to connected device
./gradlew build                  # Full build with all checks
```

### Testing
```bash
./gradlew test                   # Run unit tests
./gradlew connectedAndroidTest   # Run instrumented tests on device/emulator
./gradlew testDebugUnitTest      # Run unit tests for debug variant
```

### Code Quality
```bash
./gradlew lint                   # Run Android lint checks
./gradlew lintDebug             # Run lint for debug variant only
```

## Architecture Overview

### Technology Stack
- **Language**: Kotlin with JVM target 11
- **UI Framework**: Jetpack Compose with Material 3 design system
- **Architecture**: Single-Activity with Compose Navigation
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 36
- **Build System**: Gradle with Kotlin DSL
- **Java Runtime**: OpenJDK 17 (required for Android Gradle Plugin 8.12.2)

### Project Structure
```
app/src/main/java/com/example/pokercompanion/
├── MainActivity.kt              # Single activity entry point
└── ui/
    └── theme/                   # Material 3 theming (Color.kt, Theme.kt, Type.kt)
```

### Design System
- Uses Material 3 with dynamic color support (Android 12+)
- Theme supports both light and dark modes
- Custom theming configured in `ui/theme/` package
- Edge-to-edge display enabled in MainActivity

### Agent OS Integration

This project uses Agent OS for structured development workflows:

**Product Documentation** (`.agent-os/product/`):
- `mission.md` - Complete product vision and features
- `mission-lite.md` - Condensed mission for AI context
- `tech-stack.md` - Technical architecture decisions
- `roadmap.md` - 3-phase development plan (MVP → V1.0 → V2.0)

**Development Workflow**:
- Use `/create-spec` to plan new features aligned with roadmap
- Use `/create-tasks` to generate implementation checklists
- Specs created in `.agent-os/specs/YYYY-MM-DD-feature-name/`
- Follow MVVM architecture with StateFlow for reactive UI

### Key Development Principles

**Card Input System** (Primary Feature):
- Implement pill-based card selection UI
- Target 2-3 tap interaction for speed
- Support both hole cards (2) and community cards (5)
- Include haptic feedback for discrete operation
- Validate card combinations to prevent duplicates

**Performance Requirements**:
- Card input to equity calculation: <200ms response time
- Optimize for live poker game usage (minimal interruption)
- Support stealth/dark mode for discrete operation

**Testing Strategy**:
- Compose UI tests for all interactive components
- Unit tests for ViewModels and business logic
- Screenshot tests for visual regression detection
- Integration tests for card validation logic

### Module Dependencies

The app uses Jetpack Compose BOM for version alignment:
- Core KTX, Lifecycle Runtime
- Activity Compose, Compose UI stack
- Material 3 design components
- Standard testing libraries (JUnit, Espresso, Compose testing)

### Development Setup Notes

- Kotlin code style set to "official"
- AndroidX libraries enabled
- R8 optimization configured for release builds
- Edge-to-edge display support implemented