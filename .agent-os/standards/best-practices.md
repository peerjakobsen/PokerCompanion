# Android Development Best Practices

## Context

Development guidelines for Android app projects.

## Core Principles

### Single Activity Architecture
- Use one Activity with Compose Navigation
- Avoid Fragments unless integrating legacy code
- Keep Activities minimal and delegate to ViewModels

### MVVM + Clean Architecture
- Separate concerns into layers: UI, Domain, Data
- Use Repository pattern for data access
- Implement use cases for complex business logic

### Reactive Programming
- Use Kotlin Coroutines for asynchronous operations
- Prefer StateFlow over LiveData for state management
- Use Flow for data streams and one-time events

## UI Development Best Practices

### Jetpack Compose
- Compose functions should be pure and side-effect free
- Use `remember` to cache expensive computations
- Extract reusable UI components into separate composables
- Follow Material Design 3 guidelines

```kotlin
@Composable
fun UserCard(
    user: User,
    onUserClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onUserClick(user.id) }
    ) {
        // Card content
    }
}
```

### State Management
- Hoist state to the lowest common ancestor
- Use ViewModel to survive configuration changes
- Implement unidirectional data flow pattern

### Performance Optimization
- Use `LazyColumn` and `LazyRow` for large lists
- Implement proper key management for list items
- Use `derivedStateOf` for computed state
- Minimize recomposition with `Immutable` data classes

## Architecture Patterns

### Dependency Injection with Hilt
- Use `@HiltAndroidApp` in Application class
- Annotate ViewModels with `@HiltViewModel`
- Create modules for external dependencies

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl("https://api.example.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}
```

### Repository Pattern
- Abstract data sources behind repository interfaces
- Handle caching and data synchronization
- Provide single source of truth for data

```kotlin
interface UserRepository {
    suspend fun getUser(id: String): Result<User>
    fun getUserFlow(id: String): Flow<User>
}

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val remoteDataSource: UserRemoteDataSource,
    private val localDataSource: UserLocalDataSource
) : UserRepository {
    // Implementation
}
```

## Data Management

### Local Storage
- Use Room database for complex local data
- Use DataStore for preferences and settings
- Implement proper migration strategies

### Network Operations
- Use Retrofit for REST APIs
- Implement proper error handling and retry logic
- Cache responses when appropriate
- Handle offline scenarios gracefully

### Security Best Practices
- Store sensitive data in Android Keystore
- Use network security config for HTTPS
- Validate all user inputs
- Implement certificate pinning for production

## Testing Strategy

### Unit Testing
- Test ViewModels and business logic
- Use TestCoroutineDispatcher for coroutine testing
- Mock external dependencies with Mockk

```kotlin
@Test
fun `when user loads, should update ui state`() = runTest {
    // Given
    val user = User("1", "John", "john@example.com")
    coEvery { userRepository.getUser("1") } returns Result.success(user)
    
    // When
    viewModel.loadUser("1")
    
    // Then
    assertEquals(user, viewModel.uiState.value.user)
}
```

### UI Testing
- Use Compose Testing for UI tests
- Test user interactions and navigation
- Verify accessibility features

```kotlin
@Test
fun userCard_whenClicked_shouldNavigateToProfile() {
    composeTestRule.setContent {
        UserCard(
            user = testUser,
            onUserClick = { userId ->
                assertEquals("1", userId)
            }
        )
    }
    
    composeTestRule.onNodeWithText("John").performClick()
}
```

## Performance Guidelines

### Memory Management
- Avoid memory leaks with proper lifecycle handling
- Use weak references for callbacks when necessary
- Clear disposables and cancel coroutines appropriately

### Build Optimization
- Enable R8 code shrinking for release builds
- Use build variants for different environments
- Optimize ProGuard/R8 rules for library compatibility

### Monitoring and Analytics
- Implement crash reporting (Firebase Crashlytics)
- Add performance monitoring
- Track user engagement metrics
- Log important business events

## Accessibility

### Inclusive Design
- Provide content descriptions for images
- Ensure minimum touch target sizes (48dp)
- Support screen readers and TalkBack
- Test with accessibility services enabled

### Material Design
- Follow Material Design 3 color system
- Implement proper typography scale
- Use semantic color tokens
- Support both light and dark themes

## Code Quality

### Static Analysis
- Use Android Lint for code quality checks
- Add Detekt for Kotlin-specific rules
- Configure ktlint for consistent formatting
- Set up pre-commit hooks for automatic checks

### Documentation
- Document public APIs with KDoc
- Maintain README with setup instructions
- Create architectural decision records (ADRs)
- Keep dependency documentation updated

## Deployment

### Build Configuration
- Use different build types for dev/staging/production
- Implement proper signing configuration
- Use flavors for different app variants
- Automate builds with CI/CD

### Release Management
- Use semantic versioning
- Implement gradual rollout strategies
- Monitor crash rates and user feedback
- Prepare rollback plans for critical issues