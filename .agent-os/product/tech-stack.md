# Technical Stack

> Last Updated: 2025-08-31
> Version: 1.0.0

## Application Framework

- **Framework:** Android SDK with Kotlin
- **Version:** Android SDK 34+, Kotlin 1.9+
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 34+
- **Architecture:** MVVM + Single-Activity Compose Navigation

## Database

- **Primary Database:** Room with SQLite
- **Purpose:** Optional hand history storage
- **ORM:** Room Persistence Library

## Mobile Development

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Design System:** Material 3
- **Navigation:** Compose Navigation
- **State Management:** ViewModel + StateFlow

## Performance & Optimization

- **Async Processing:** Kotlin Coroutines
- **Build Optimization:** R8 code shrinking + Baseline Profiles
- **Hand Evaluator:** Precomputed lookup table or NDK C++ library
- **Equity Engine:** Monte Carlo sampling (10k-50k iterations)

## Data Storage

- **Settings:** DataStore (Protocol Buffers)
- **Cache:** In-memory caching for calculations
- **Local Database:** Room for hand history (optional)

## UI Components

- **Component Library:** Jetpack Compose + Material 3
- **Icons:** Material Icons + custom poker suit icons
- **Fonts:** System fonts + custom poker-specific fonts
- **Theming:** Material 3 Dynamic Color + Dark/Light modes

## Development Tools

- **IDE:** Android Studio
- **Build System:** Gradle with Kotlin DSL
- **Testing Framework:** JUnit 4/5 + Compose UI Testing
- **Version Control:** Git

## Deployment

- **Distribution:** Google Play Store
- **Package Format:** Android App Bundle (AAB)
- **Release Management:** Play Console
- **Asset Hosting:** APK/AAB resources

## External Dependencies

- **Jetpack Libraries:** Compose, Navigation, ViewModel, Room, DataStore
- **Kotlin Libraries:** Coroutines, Serialization
- **Testing:** JUnit, Compose Test, Mockito/MockK
- **Performance:** Baseline Profiles, R8 optimization