# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [1.0.0] - 2026-07-21

### Added
- Event-driven gesture engine relying strictly on `StateFlow` and Coroutines.
- Bounded retry mechanism for screen unlock (Keyguard) recovery.
- Bounded retry mechanism for transient overlay (e.g., volume panel) recovery.
- Silent overlay dismissal heuristic based on `TYPE_WINDOW_CONTENT_CHANGED` flood detection.
- Generation Tokens attached to the gesture engine context to prevent stale execution (Morphe race condition fix).
- Dedicated Developer Mode screen providing real-time `EventBus` and `SessionManager` diagnostics.
- Lifecycle-aware Safe Mode that auto-pauses the engine during extreme UI instability.

### Changed
- Refactored architecture to strictly adhere to a single source of truth (`SessionManager`).
- Replaced polling loops (`rootInActiveWindow`) with push-based `EventBus` signals.
- Separated `AccessibilityService` (dumb observer) from `ForegroundService` (execution engine).
- Upgraded `AutoScrollAccessibilityService` to forcefully detect `TYPE_INPUT_METHOD` (keyboard) windows directly from the internal window list rather than relying on the active node.
- `STOP` now fully tears down the foreground service, terminates all coroutines, and drops the persistent notification.
- Modifying `SessionManager` state transitions to reset Safe Mode and stability counters between sessions.

### Fixed
- Fixed critical battery drain caused by tight polling loops.
- Fixed race conditions in YouTube Morphe where internal sub-activities caused gesture cancellation storms.
- Fixed an issue where Samsung volume overlays would cause the engine to permanently freeze.
- Fixed a bug where a fresh app installation would incorrectly drop into a Paused (Safe Mode) state due to transient `Idle` transitions.
- Fixed ongoing memory leaks by strictly binding the gesture pipeline to `ScrollEngineKey` flows with `collectLatest`.

### Architecture
- **Single Source of Truth:** `SessionManager` manages all application state via immutable `SessionData`.
- **Event-Driven:** `AccessibilityService` emits strongly typed `AppEvent` objects.
- **Dumb Observer:** The `AccessibilityService` has no internal logic or state of its own; it passively shuts down when the session is `Stopped`.

### Testing
- Exhaustive physical device regression testing completed on Samsung Galaxy / OneUI (Android 14).
- Verified flawless execution across YouTube Shorts, YouTube Morphe, and Instagram Reels.
- Handled edge cases including heads-up notifications, incoming calls, recent apps menu, lock screens, and hardware buttons.

### Known Limitations
- Modifying the accessibility service configuration (`accessibility_service_config.xml`) requires app re-installation or accessibility toggle on some older devices.
- Transient overlays without package name changes are purely heuristic-based and may take ~1.5s to fully recover.

### Future Work (Phase 3)
- Integrate remote machine learning models or Gemini to analyze screen content to determine optimal swipe times (content-aware scrolling).
- Implement a Vision API to detect "Sponsored" or "Ad" text and instantly skip them.
- Add user-configurable UI overlays for manual engine control from outside the app.
