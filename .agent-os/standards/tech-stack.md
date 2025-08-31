# Android App Tech Stack

## Context

Tech stack defaults for Android app development projects, overridable in project-specific `.agent-os/product/tech-stack.md`.

## Core Tools
- Language: Kotlin
- UI Framework: Jetpack Compose
- Platform: Android native
- Development Environment: Android Studio or IntelliJ IDEA
- Build System: Gradle with Kotlin DSL
- Version Control: Git
- Architecture Pattern: MVVM

## Android Specifications
- Target SDK: 34+
- Minimum SDK: 24 (Android 7.0)
- Navigation: Single-activity with Compose Navigation
- App Architecture: Clean Architecture with MVVM
- Dependency Injection: Hilt (Dagger-based)

## Core Libraries
- Compose BOM: Latest stable
- Compose UI: androidx.compose.ui
- Compose Material3: androidx.compose.material3
- Navigation Compose: androidx.navigation:navigation-compose
- ViewModel Compose: androidx.lifecycle:lifecycle-viewmodel-compose
- Hilt: com.google.dagger:hilt-android
- Room Database: androidx.room (for local storage)
- Retrofit: com.squareup.retrofit2:retrofit (for networking)

## Development Workflow
- Primary IDE: Android Studio
- Build Tool: Gradle
- Testing: Unit tests with JUnit, UI tests with Compose Testing
- Linting: Android Lint + Detekt
- Code Formatting: ktlint
- Emulator/Device: Android emulator or physical device

## Project Structure
- app/src/main/java - Main Kotlin source code
- app/src/main/res - Android resources
- app/src/test/java - Unit tests
- app/src/androidTest/java - Instrumented tests
- buildSrc - Gradle build logic

## Build Configuration
- Gradle Version: 8.0+
- Android Gradle Plugin: 8.1+
- Kotlin Version: Latest stable
- Java Version: 11 or 17
- ProGuard/R8: Enabled for release builds

## Testing Strategy
- Unit Tests: JUnit + Mockk
- UI Tests: Compose Testing
- Integration Tests: Hilt testing
- Test Coverage: JaCoCo

## Development Philosophy
- Compose-first UI development
- Reactive programming with Kotlin Coroutines and Flow
- Single source of truth with unidirectional data flow
- Material Design 3 principles
- Accessibility-first development
- Performance optimization from day one