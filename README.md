# AutoScroller

**Version:** v1.0.0 (Phase 2 Release)  
**Status:** Stable / Production Ready  

AutoScroller is an advanced Android Accessibility Service application designed to automatically scroll vertical video feeds, such as YouTube Shorts and Instagram Reels. 

The engine uses a strictly event-driven architecture relying on modern Android APIs (`AccessibilityService`, `StateFlow`, `EventBus`, and Kotlin Coroutines) to provide a deeply integrated, zero-polling, battery-efficient scrolling experience.

## Features

- **Zero-Polling Foreground Detection:** Employs `TYPE_WINDOW_STATE_CHANGED` and `TYPE_WINDOW_CONTENT_CHANGED` accessibility events instead of battery-draining `rootInActiveWindow` polling.
- **Flawless Edge-Case Recovery:**
  - Bounded lock-screen (Keyguard) recovery.
  - Bounded transient overlay recovery (e.g., volume HUDs, keyboards).
  - Silent overlay dismissal heuristics.
- **Intelligent Gestures:**
  - Dynamic generation tokens strictly prevent stale gestures (fixing out-of-order execution in heavy apps like YouTube Morphe).
  - Smooth, customizable swipe paths dispatched asynchronously.
- **Lifecycle-Aware Safe Mode:** 
  - Monitors event flow and automatically pauses the engine if it detects an unstable Android UI state (e.g., UI spam from phone calls).
- **Developer Diagnostics:** 
  - Real-time `EventBus` and `SessionManager` state inspection via the built-in Developer Mode screen.

## Architecture

The system is built upon a unidirectional data flow (UDF) paradigm.

1. **AccessibilityService (Dumb Observer):** Passively listens to the Android OS and pipes window state events into the `EventBus`.
2. **SessionManager (Single Source of Truth):** Processes events, maintains the current `SessionData` (foreground app, safe mode, etc.), and emits state updates.
3. **ForegroundService (Runtime Engine):** Runs the infinite coroutine loop. It observes `SessionData` and only executes gestures when an active `ScrollEngineKey` is provided.

For a full breakdown of the architecture, event flow, and recovery mechanics, read the definitive implementation guide: [Phase 2 Final Walkthrough](docs/walkthrough_phase2_final.md).

## Project Structure

- `app/src/main/java/com/autoscroller/app/`
  - `accessibility/` - Core OS accessibility bindings.
  - `core/` - Global components (`EventBus`, `Logger`, `AppResult`).
  - `detector/` - Pluggable strategy interfaces for content detection.
  - `domain/model/` - Immutable state records (`SessionData`, `AppProfile`, etc).
  - `gesture/` - Core swipe dispatchers using `AccessibilityService.dispatchGesture`.
  - `service/` - Foreground Service managing the gesture coroutines and notification.
  - `session/` - `SessionManager`, managing transitions and Safe Mode logic.
  - `ui/` - Jetpack Compose user interface.

## Quick Start

1. **Build & Install:** Requires Android SDK 35, minimum Android API 26 (Android 8.0).
2. **Permissions:** 
   - Grant Accessibility Service permissions.
   - Grant Notification permissions (Android 13+).
3. **Usage:** Press **Start** in the main app, then open YouTube Shorts.

## Known Limitations

- Overlays that do not broadcast an accessibility event upon closing are detected via a 1.5s content-flood heuristic.
- System UI detection relies on standard package names (`com.android.systemui`, etc.). Heavily modified OEM skins may require package additions in `AppConstants`.

## Changelog
See [CHANGELOG.md](CHANGELOG.md) for full version history.

## Historical Documentation
Older planning logs and initial checklists are preserved in [`docs/archive/`](docs/archive/).
