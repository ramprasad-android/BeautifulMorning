# Android project guidelines

Use these defaults from the first commit of a new Kotlin Android app. This file is self-contained. Derive names, namespaces, feature boundaries and SDK requirements from the product. Do not copy another app's identity, screens or versions.

## Start a new project

1. Identify the first user journey, its screens, shared models and data sources. Group screens by user capability. For example, a list and its detail screen can share one feature.
2. Set up the Gradle wrapper, version catalog, convention plugins and module registrations before implementing screens. Start with `:app`, `:core:designsystem` and the first `:feature:<name>`. Create `:core:model`, `:core:domain` and `:data:<name>` with the first data-backed feature.
3. Wire the application theme, Hilt and the initial destination. Build one working journey through the UI, ViewModel, domain contract and data implementation before expanding to more features.
4. Add modules only when they have a real responsibility. Do not put feature code in `:app` for later extraction or generate empty placeholder modules.
5. For existing projects, inspect the current modules and local instructions first. Preserve application identity, navigation contracts, persisted data and existing behavior unless a requested change requires migration.

## Module ownership and dependency direction

Each row lists allowed direct project dependencies. Declare only those actually used. Keep the graph acyclic.

| Module               | Owns                                                                                                        | May depend on                                                            |
|----------------------|-------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------|
| `:app`               | Application, activity hosts, root navigation, platform entry points and dependency wiring                   | Features, data implementations for Hilt wiring and required core modules |
| `:feature:<name>`    | Screen entry points, UI state, ViewModels, feature navigation contracts, components, resources and previews | `:core:domain`, `:core:model`, `:core:designsystem`, shared utilities    |
| `:core:domain`       | Repository interfaces, business rules and reusable use cases                                                | `:core:model` and pure Kotlin utilities                                  |
| `:data:<name>`       | Repository implementations, source coordination, mapping, caching and Hilt bindings                         | Domain, model and required infrastructure modules                        |
| `:core:model`        | Shared business models and value types                                                                      | Pure Kotlin utilities if needed                                          |
| `:core:designsystem` | Material 3 theme, tokens, icons and reusable UI                                                             | UI libraries and presentation utilities                                  |
| `:core:sensors` | Hardware discovery, permission checks, sensor sessions and normalized readings | Android sensor APIs |
| `:core:ads` | Ad SDK, consent management, privacy options and reusable ad UI | Ad provider, consent SDK, Compose and coroutines |
| `:core:common`       | Small, genuinely shared utilities                                                                           | No app or feature code                                                   |

- Add `:core:network`, `:core:database`, `:core:datastore` or `:core:security` only when required. Keep DTOs, entities and storage details behind repository contracts. Keep infrastructure independent of features and concrete repositories.
- Prefer Kotlin/JVM modules for model and domain. Keep Android framework types, Compose and storage APIs out of both.
- Features must not depend on other features, `:app`, concrete data modules or infrastructure. Connect destinations in `:app` through callbacks. Pass stable IDs and small arguments, then load data through the destination's ViewModel.
- Keep feature-specific models and components local. Promote them to core only when shared. Default to `internal` visibility and expose the smallest useful module API.
- Add benchmark and baseline profile modules when performance work calls for them.

## Reusable sensor and advertising modules

- Add these Android libraries only when requested by the product. Keep them independently reusable, with stable namespaces, narrow public APIs and no imports from the app, features, data, product models or project theme. The host may depend on either library independently.
- Keep SDK dependencies private to the owning library. Declare required library permissions and optional hardware in its manifest. Keep product identifiers, runtime permission prompts, navigation, placement and business rules in the host. Document setup, catalog aliases, convention plugins and lifecycle requirements in each module README.
- In `:core:sensors`, check hardware availability and permission before registering. For walking, prefer real step detector events and fall back to a cumulative step counter with a fresh baseline per session. Ignore stale events, unregister on stop and expose registration failure. Never simulate sensor readings in production. Keep targets, rewards, dismissal rules and fallback UX outside the module.
- In `:core:ads`, accept ad unit IDs from the host, gate requests on consent, expose required privacy choices and release views when removed. Keep app IDs in host configuration. Use test IDs for development and disable release placements without production configuration. Never request ads from previews, background services, wake-up screens or other critical flows.
- Verify each library independently and in the host. Test sensor math with synthetic events only in tests. Report physical-device coverage separately. Check the merged manifest, ad visibility and excluded screens after integration.

## MVVM and unidirectional data flow

- For each screen, define `<Name>Screen.kt`, `<Name>ViewModel.kt` and immutable `<Name>UiState`. Separate state into its own file as it grows. Add a typed action interface when callbacks become difficult to manage.
- Render state down the tree and send user actions back through callbacks. Keep business logic outside composables and activities. Put screen decisions in the ViewModel, shared business rules in domain and data access in repositories.
- Use `@HiltViewModel` with constructor injection and a `SavedStateHandle` in every ViewModel. Restore small inputs such as IDs, filters and unfinished selections. Reload durable data from its source of truth.
- Expose read-only `StateFlow<UiState>`. Keep mutable flows private. Derive state with `combine`, `map` and `stateIn` where appropriate. Model loading, empty, content and recoverable errors when relevant.
- Use `viewModelScope` for screen work. Make repository APIs safe to call from the main thread, move blocking work off it and preserve coroutine cancellation. Expose observable data as Flow and one-time operations as suspend functions where appropriate.
- Inject repository interfaces into ViewModels or use cases. Add a use case for complex or reused logic. Avoid pass-through classes without a distinct responsibility.
- Use `@HiltAndroidApp`, `@AndroidEntryPoint` and constructor injection. Bind implementations with `@Binds` and use `@Provides` for objects requiring construction. Scope dependencies to their actual lifetime.
- Keep Activity, View, NavController and permission launchers out of ViewModels. Handle platform UI in the host or screen entry point. Ensure recomposition cannot repeat navigation, permission requests or other one-time actions.

## Compose screen contract

- Use Jetpack Compose and Material 3. In `<Name>Screen`, obtain the ViewModel with `hiltViewModel()`, collect state with `collectAsStateWithLifecycle()` and call `<Name>ScreenContent` with state and callbacks.
- Implement app launch screens with the Android 12 SplashScreen API through `androidx.core:core-splashscreen`; call `installSplashScreen()` before `Activity.onCreate` and use its compatibility support for older and low-end devices.
- Keep `<Name>ScreenContent` stateless and independent of Hilt, navigation controllers and repositories. Split it into focused composables. Hoist state to the lowest owner that needs it.
- Order screen parameters as state first, required callbacks next, then optional parameters including `modifier: Modifier = Modifier`. Follow standard Compose names such as `onClick`, `value` and `onValueChange`.
- Every reusable UI composable accepts a Modifier and applies it once to its root. Use `rememberSaveable` for small UI-only state that should survive recreation.
- Provide themed previews for each ScreenContent and reusable component using sample state and no-op callbacks. Cover important alternate states without live services or a ViewModel.
- Use `stringResource()` and plural resources for user-facing text. Keep feature strings in the owning module. Prefix icon files with `ic_`. Provide accessible labels for meaningful icons and use null descriptions for decorative icons.
- Respect system bars, keyboard insets, font scaling and available window space. Use stable keys for dynamic lists.

## Design system

- Define colors, typography, shapes and spacing in `:core:designsystem`. Apply the project theme at the app root and in previews.
- Use `MaterialTheme.colorScheme`, `MaterialTheme.typography` and `MaterialTheme.shapes`. Never hardcode colors, font sizes or font families in composables or reference raw palette objects from feature screens.
- Define new semantic tokens centrally. Use the project's spacing object for padding and spacing, for example `MyCarBookSpacing` in MyCarBook or `AppSpacing` in a new project. Use an 8 dp grid with 4 dp increments for layout sizes.

## Gradle and tooling

- Use Kotlin DSL and `gradle/libs.versions.toml` for library versions, aliases and plugin versions. Use the Compose BOM for compatible Compose artifacts. Avoid hardcoded versions in module scripts.
- Use an included `build-logic` build with convention plugins for shared Android, Kotlin, Compose, Hilt, feature and test configuration. Register it with `includeBuild("build-logic")` in plugin management. Register project modules in `settings.gradle.kts`.
- Centralize SDK and JVM targets. Verify compatibility across the JDK, Gradle wrapper, AGP, Kotlin, Compose compiler and symbol processors. Prefer KSP for supported processors in new projects.
- Apply only the plugins and dependencies a module uses. Prefer `implementation` and use `api` only for dependencies exposed through a public API. Keep tooling and test dependencies in their proper configurations.
- Check relevant official Android skills when available and consult official Android documentation for version-sensitive setup. Do not assume a particular machine, SDK path or installed skill.

## Documentation and verification

- Add class-level KDoc explaining responsibility and ownership. Document function contracts, side effects, failure behavior and non-obvious parameters. Comment properties and local variables where units, invariants, lifecycle or restoration behavior matter. Keep comments accurate and avoid restating syntax.
- Add tests alongside the owning module. Cover domain rules, repository mapping and ViewModel state transitions with fakes. Test saved-state restoration, errors and retries where relevant. Add Compose UI tests for critical interactions.
- After Gradle changes, sync the IDE when available. Run the applicable build, unit tests and lint. For a standard debug variant, use `./gradlew :app:assembleDebug testDebugUnitTest lintDebug`. Adapt task names to the project's variants and run JVM module tests separately if needed.
- Verify important journeys on a device or emulator when available. Report what passed, what failed and what remains unverified. Preserve unrelated user edits.
