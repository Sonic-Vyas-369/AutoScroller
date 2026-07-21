# AutoScroller AI Agent Guidelines

## Architecture Philosophy
- **Clean Architecture:** Strict separation between Data, Domain, and UI. ViewModels consume UseCases, UseCases consume Repositories.
- **SOLID Principles:** Interfaces (like `GestureManager`, `ScrollTriggerDetector`) are preferred over concrete implementations. New features should be open for extension but closed for modification.
- **State Management:** `SessionManager` is the single source of truth for all runtime state. Use `EventBus` for component decoupling.

## Jetpack Compose Guidelines
- UI components should be stateless where possible.
- ViewModels should expose UI state as `StateFlow`.
- Use the `AutoScrollerTheme` for all styling. Never hardcode colors; refer to `ui/theme/Color.kt`.
- Use standard Material Design 3 components.

## Testing Guidelines
- Use `DispatcherProvider` for all coroutines to allow injection of TestDispatchers.
- Use `AppResult` for explicit error handling in the domain layer, avoid throwing exceptions for expected business logic failures.

## Adding Supported Apps (Future Phase 4)
1. Add an entry to the `AppRegistry`.
2. Implement specific `ContextDetector` if context matching is required (e.g., Shorts vs Home).
3. Observe `ForegroundAppChanged` event in `EventBus` to load the appropriate profile.
