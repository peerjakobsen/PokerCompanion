# Android Code Style Guide

## Context

Code style rules for Android app development projects.

## General Formatting

### Indentation
- Use 4 spaces for indentation (Android Studio default)
- Maintain consistent indentation throughout files
- Align chained method calls and lambda expressions

### Naming Conventions
- **Classes and Objects**: Use PascalCase (e.g., `UserRepository`, `MainActivity`)
- **Functions and Variables**: Use camelCase (e.g., `userData`, `calculateTotal`)
- **Constants**: Use UPPER_SNAKE_CASE (e.g., `MAX_RETRY_COUNT`, `DEFAULT_TIMEOUT`)
- **Packages**: Use lowercase with dots (e.g., `com.example.feature.domain`)

### String Formatting
- Use double quotes for strings: `"Hello World"`
- Use string templates for interpolation: `"User $userName logged in"`
- Use triple quotes for multi-line strings

## Kotlin-Specific Style

### Classes and Objects
- Prefer `data class` for value objects
- Use `object` for singletons
- Keep classes focused on single responsibility

```kotlin
data class User(
    val id: String,
    val name: String,
    val email: String
)

object NetworkConstants {
    const val BASE_URL = "https://api.example.com"
    const val TIMEOUT_SECONDS = 30
}
```

### Functions
- Use single-expression functions when appropriate
- Prefer named parameters for multiple parameters
- Use default parameters instead of overloads

```kotlin
fun calculateTotal(
    price: Double,
    tax: Double = 0.0,
    discount: Double = 0.0
): Double = price + tax - discount
```

### Properties
- Use `val` for immutable properties
- Use `var` only when mutability is necessary
- Prefer backing properties for complex getters

```kotlin
class UserRepository {
    private val _users = mutableListOf<User>()
    val users: List<User> = _users
}
```

## Android-Specific Style

### Activity and Fragment
- Use single Activity with Compose Navigation
- Avoid Fragments unless necessary for legacy code
- Keep Activities minimal - delegate to ViewModels

```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                AppNavigation()
            }
        }
    }
}
```

### Compose UI
- Use descriptive composable names
- Extract complex UI logic to separate composables
- Use `remember` for expensive calculations
- Use `LaunchedEffect` for side effects

```kotlin
@Composable
fun UserProfileScreen(
    viewModel: UserProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        UserHeader(user = uiState.user)
        UserDetails(details = uiState.details)
    }
}
```

### ViewModel Pattern
- Use StateFlow for UI state
- Use SharedFlow for one-time events
- Keep ViewModels lifecycle-aware

```kotlin
@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(UserProfileUiState())
    val uiState: StateFlow<UserProfileUiState> = _uiState.asStateFlow()
    
    fun loadUser(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            // Load user logic
        }
    }
}
```

### Resource Access
- Use string resources for all user-facing text
- Use dimension resources for spacing and sizes
- Use color resources for theming

```kotlin
Text(
    text = stringResource(R.string.welcome_message),
    color = MaterialTheme.colorScheme.primary,
    style = MaterialTheme.typography.headlineMedium
)
```

### Error Handling
- Use `Result` type for operations that might fail
- Handle exceptions gracefully with try-catch
- Provide meaningful error messages to users

```kotlin
suspend fun fetchUser(id: String): Result<User> = 
    try {
        val user = api.getUser(id)
        Result.success(user)
    } catch (e: Exception) {
        Result.failure(e)
    }
```

### Comments
- Add KDoc comments for public APIs
- Document complex business logic
- Explain non-obvious implementation decisions
- Use `//` for single line comments
- Use `/* */` for multi-line comments

```kotlin
/**
 * Calculates the total price including tax and discount.
 * 
 * @param basePrice The original price before modifications
 * @param taxRate The tax rate as a percentage (0.0 to 1.0)
 * @param discountAmount The absolute discount amount
 * @return The final calculated total
 */
fun calculateTotal(
    basePrice: Double,
    taxRate: Double,
    discountAmount: Double
): Double {
    // Apply tax first, then subtract discount
    val withTax = basePrice * (1 + taxRate)
    return (withTax - discountAmount).coerceAtLeast(0.0)
}
```

### Import Organization
- Group imports: standard library, third-party, project
- Remove unused imports
- Use explicit imports over wildcard imports