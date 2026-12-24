# GIGACODE — Project Rules & Conventions

## Tech Stack & Build Commands

- **Language & UI:** Kotlin, Jetpack Compose (100% Compose, no XML layouts)
- **DI:** Hilt (`@Provides` modules, `@HiltWorker` for WorkManager)
- **Network & Serialization:** Retrofit + **Gson** (`@SerializedName` only; do not use `kotlinx.serialization`)
- **Persistence:** Room + Jetpack DataStore (`PreferencesManager`)
- **Navigation:** String-based routes via `Route` (`core/navigation/api/Route.kt`) + `NavigationEventBus`
- **Testing:** JUnit4, MockK, `kotlinx-coroutines-test`, Compose UI Test (`createComposeRule`)

### Commands
- **Debug Build:** `./gradlew assembleDebug`
- **Unit Tests:** `./gradlew testDebugUnitTest`
- **Lint / Checks:** `./gradlew lintDebug`

---

## Agent Workflow & Diff Rules

- **Minimal Diffs:** Do not refactor unrelated code, change formatting in untouched files, or rewrite existing KDocs unless explicitly asked.
- **Feature Creation Order:** When implementing a new feature, create files strictly bottom-up:
    1. `domain/model/` & `domain/*Repository.kt`
    2. `data/model/` (`*Dto`, `*Entity`) & `data/mapper/`
    3. `data/api/` or `data/dao/` & `data/datasource/`
    4. `data/repository/*RepositoryImpl.kt` & `data/di/`
    5. `domain/*Interactor.kt`
    6. `presentation/models/`, `presentation/mapper/`, `presentation/viewmodel/`
    7. `presentation/view/*Screen.kt` & `presentation/components/`

---

## Architecture Rules

### Configuration vs Code

**URLs and API keys are configuration, not code.**

- **`local.properties` → `BuildConfig`**: all base URLs (`API_BASE_URL`, `NOMINATIM_BASE_URL`, `OPEN_ROUTER_API_URL`) and secrets (`API_KEY`, `OPEN_ROUTER_API_KEY`).
- **`DiConstants`**: only static headers and timeouts (`HEADER_USER_AGENT`, `API_TIMEOUT_MS`). Never hardcode base URLs or secrets here.

### Dependency Injection

- **Qualifiers** (`@WeatherRetrofit`, `@NominatimRetrofit`, etc.) live in `core/di/Qualifiers.kt`.
- **`HiltRetrofitBuilder`**: single builder for all Retrofit instances (`createWeatherRetrofit()`, `createNominatimRetrofit()`, etc.). Never instantiate `Retrofit` directly in features.
- **Bindings**: Use `@Provides` in `@Module` classes (avoid `@Inject` constructor + `@Binds`). *Exception:* `@HiltWorker` classes must use `@AssistedInject`.
- **Annotation order** on provider methods: `@Singleton` before `@Provides` (keep consistent within a file).
- **Method parameters** in `@Provides`: order by dependency chain, not alphabetically.
- **Feature DI modules**: `feature/*/di/` (data layer) or `feature/*/presentation/di/` (presentation layer, if needed).
- **`PersistenceModule`**: provides only Room database and DataStore. Never provide `SharedPreferences`.

---

## Naming Conventions

### Suffix & Location Rules

| Type | Suffix | Example | Package Location |
|------|--------|---------|------------------|
| DTO (Gson model) | `*Dto` | `CurrentWeatherDto` | `feature/*/data/api/` or `data/model/` |
| Room Entity | `*Entity` | `CurrentWeatherEntity` | `feature/*/data/model/` |
| Repository interface | `*Repository` | `CurrentWeatherRepository` | `feature/*/domain/` |
| Repository impl | `*RepositoryImpl` | `CurrentWeatherRepositoryImpl` | `feature/*/data/repository/` |
| Local DataSource | `*LocalDataSource` / `Impl` | `CurrentWeatherLocalDataSource` | `feature/*/data/datasource/local/` |
| Remote DataSource | `*RemoteDataSource` / `Impl` | `CurrentWeatherRemoteDataSource` | `feature/*/data/datasource/remote/` |
| Mapper (DTO→Entity) | `*DtoMapper` | `CurrentWeatherDtoMapper` | `feature/*/data/mapper/` |
| Mapper (Entity→Domain) | `*EntityMapper` | `CurrentWeatherEntityMapper` | `feature/*/data/mapper/` |
| Mapper (Domain→UI) | `*DomainToUiMapper` / `*OutputMapper` | `WeatherDomainToUiMapper` | `feature/*/presentation/mapper/` |
| Error mapper | `DataErrorTo*ErrorMapper` | `DataErrorToForecastErrorMapper` | `core/data/mapper/` or `feature/*/data/mapper/` |
| Interactor | `*Interactor` | `CurrentWeatherInteractor` | `feature/*/domain/` |
| ViewModel | `*ViewModel` | `CurrentWeatherViewModel` | `feature/*/presentation/viewmodel/` |
| Screen | `*Screen` | `CurrentWeatherScreen` | `feature/*/presentation/view/` |

### General Naming Rules

- **Classes / Interfaces / Objects:** `PascalCase`
- **Functions / Variables:** `camelCase`
- **Constants:** `SCREAMING_SNAKE_CASE` — everywhere, without exceptions.
- **Logging TAG:** `companion object { private const val TAG = "ClassName" }`
- **UI models:** `*Ui` suffix (`CurrentWeatherUi`, `WeatherUiState`)
- **Domain models:** no suffix (`CurrentWeather`, `CityModel`)

---

## Package Structure

### Clean Architecture Layers

Each feature (`feature/<name>/`) is strictly divided into 3 layers:

```text
feature/<name>/
├── data/
│   ├── api/              — Retrofit interfaces (*ApiService)
│   ├── dao/              — Room DAO interfaces
│   ├── datasource/
│   │   ├── local/        — *LocalDataSource + *LocalDataSourceImpl
│   │   └── remote/       — *RemoteDataSource + *RemoteDataSourceImpl
│   ├── mapper/           — DTO/Entity mappers
│   ├── model/            — DTOs, Entities
│   ├── repository/       — *RepositoryImpl
│   └── di/               — Hilt @Module for data layer
├── domain/
│   ├── model/            — Domain models
│   ├── *Repository.kt    — Repository interface
│   ├── *Interactor.kt    — Interactor
│   └── di/               — Hilt @Module for domain layer (if needed)
└── presentation/
    ├── viewmodel/        — *ViewModel
    ├── view/             — *Screen (@Composable)
    ├── mapper/           — Domain→UI mappers, Output mappers
    ├── models/           — UI models (*Ui)
    ├── di/               — Hilt @Module for presentation (if needed)
    └── components/       — Feature-specific composables
```

### Core Shared Models

Domain models shared across multiple features must reside in `core/domain/model/` (e.g., `CityModel`, `CityLocationModel`, `Coordinate`, `ForecastError`, `LoadResult<T>`, `TemperatureUnit`). **Never duplicate domain models across feature packages.**

---

## Error Handling & UI State

### Sealed Interfaces

- **Data layer:** `DataError` (`core/data/model/DataError.kt`) — technical errors (network, parsing, database).
- **Domain layer:** `ForecastError` (`core/domain/model/ForecastError.kt`) — business/domain errors (`CityNotFound`, `ApiKeyInvalid`, `RateLimitExceeded`, `NetworkError`, etc.).
- **Network classification (`ForecastError.NetworkError`):**
    - `Type.NoInternet` (`UnknownHostException`)
    - `Type.Timeout` (`SocketTimeoutException`)
    - `Type.ConnectionFailed` (`ConnectException`)
    - `Type.SecurityError` (`SSLException`)
    - `Type.Other` (fallback)

### Layer Boundaries

- Map `DataError` → `ForecastError` strictly via `DataErrorToForecastErrorMapper` in `core/data/mapper/`.
- **Never** leak `DataError` or raw `Throwable` into `domain` or `presentation` layers.
- Map `ForecastError` → `@StringRes Int` (`messageId`) in the presentation layer (ViewModel or presentation mapper). Never pass `Context` into `ViewModel`.

### UI State

- Use `LoadResult<T>` in the domain layer and `WeatherUiState<T>` (`Idle`, `Loading`, `Success<T>`, `Error`) in presentation.

---

## Coroutines & Threading

- **ViewModels:** Use `viewModelScope.launch`. Expose state via `StateFlow` using `.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), initialValue)`. Never create custom `CoroutineScope` instances without `CoroutineExceptionHandler` and cancellation in `onCleared()`.
- **Data Layer:** Wrap all network and DB calls in `withContext(coroutineDispatchers.io)` using injected `CoroutineDispatchers` (`core/di/CoreModule.kt`).
- **Compose:** Collect flows with `collectAsStateWithLifecycle()`. Never invoke `suspend` functions directly inside `@Composable`.

---

## Compose Rules

- **No XML:** All UI components live in `core/ui/component/` or `feature/*/presentation/components/`.
- **Immutability:** Annotate domain and UI models passed to Composables with `@androidx.compose.runtime.Immutable` (never `javax.annotation.concurrent.Immutable`).
- **Previews:** Provide `@Preview` functions with descriptive `name` parameters (e.g., `"Loading"`, `"Success"`, `"Error"`) for public `@Composable` screens and stateless components. Skip previews only when parameters require complex unmockable state.

---

## Retrofit & API

- **Endpoints:** Define paths in `*ApiConstants` objects (`CURRENT_WEATHER = "data/2.5/weather"`). Never hardcode endpoint strings in `@GET`/`@POST` annotations.
- **Gson DTOs:** Annotate every DTO property with `@SerializedName("json_key")` (`com.google.gson.annotations.SerializedName`) so R8/ProGuard obfuscation never breaks parsing.
- **Query Parameters:** Do not use default parameter values in Retrofit interfaces (e.g., `@Query("appid") apiKey: String = BuildConfig.API_KEY`). Inject API keys via OkHttp interceptor or `@Provides` methods.
- **Timeouts:** Always use `DiConstants.API_TIMEOUT_MS` (10s). Do not override timeouts per feature.

---

## Navigation

- **String-Based Routes:** Define all route constants, parameter keys, and builder functions in `core/navigation/api/Route.kt` (e.g., `Route.WEATHER`, `Route.weather(city, lat, lon)`). Never hardcode route strings or use `@Serializable` type-safe routes.
- **Event Bus Pattern:** Never pass `NavHostController` into Composables. Emit events from ViewModels via `NavigationEventBus` (`NavigationEvent` sealed interface in `core/navigation/`), handled by `NavigationEventDispatcher`.
- **Encoding & Start Destination:** Encode dynamic path arguments with `URLEncoder.encode(value, StandardCharsets.UTF_8.name())` (never `replace(" ", "%20")`). Resolve start destination dynamically from `PreferencesManager` / `ChosenCityRepository`.

---

## Background Work & Preferences

- **WorkManager:** Annotate workers with `@HiltWorker` and `@AssistedInject` (e.g., `WeatherWorker`, triggered via `WorkerStarter`). Default WorkManager initializer is disabled via `tools:node="remove"` in `AndroidManifest.xml`.
- **Preferences:** `PreferencesManager` (DataStore-backed) is the single source of truth for user preferences. Keys must use `SCREAMING_SNAKE_CASE`.

---

## Testing & Code Quality

### Testing
- **Required Unit Tests:** Domain interactors, repository implementations, all mappers, and error mapping logic.
- **Structure:** Mirror `app/src/main/java/...` inside `app/src/test/java/io/github/vladchenko/weatherforecast/`.
- **Approach:** Use `MockK` for dependencies. Test mappers as pure functions without mocks. Use `createComposeRule()` in `androidTest` for UI flows.

### KDoc & Hygiene
- **KDoc:** Write concise KDoc for public contracts (`*Repository`, `*Interactor`, `Route`), sealed interfaces, and non-obvious design decisions. Avoid boilerplate KDocs that merely repeat method/parameter names on trivial mappers or getters.
- **Dead Code:** Immediately delete unused `*Old`/`*Deprecated` files, unused `@Provides` methods, and unused manifest permissions.
- **ProGuard / R8:** Release builds use `minifyEnabled = true` and `shrinkResources = true`. Do not add `@Keep` blindly; rely on `@SerializedName` for Gson DTOs.
- **TODOs:** Must include author and target quarter: `// TODO(vlad, 2027-Q1): description`. No empty callbacks like `onShare = {}`.
- **Logging:** Use `LoggingService` (`core/utils/logging/LoggingService.kt`) exclusively (`logDebugEvent`, `logInfoEvent`, `logError`, `logApiResponse`). Never call `android.util.Log` directly.
