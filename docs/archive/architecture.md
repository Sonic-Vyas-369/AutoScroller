# AutoScroller Architecture

## Core Engine (Phase 2.1)
The application uses an event-driven Reactive Architecture for the scroll engine.
The engine (`AutoScrollForegroundService`) does NOT poll state. Instead, it observes a derived `StateFlow` called `scrollEngineKey` from `SessionManager`.

### ScrollEngineKey
The engine restarts (cancelling the current gesture coroutine) ONLY when one of these fields changes:
- `foregroundApp`
- `screenState` (ON, OFF, LOCKED)
- `scrollState` (Running, Paused, etc.)
- `activeProfile`

### Generation Tokens
To prevent race conditions, `SessionManager` maintains an `AtomicLong` generation token. Each time the engine coroutine starts, it grabs the current generation. Before dispatching any gesture, it validates that its generation still matches the global generation. This catches stale coroutines that survived cancellation.

### Safe Mode
`SessionManager` monitors for:
- Too many rapid foreground app transitions
- Too many cancelled gestures in a short window

If triggered, it forces `ScrollState.Paused` and sets `isSafeModeActive = true`.

### Detector Pipeline
`ContextDetector` -> Determines if the current screen *inside* the app is a matching context (Phase 4).
`ScrollTriggerDetector` -> Determines *when* to fire a scroll (e.g., Timer).
`AppHandler` -> Determines *what* gesture to build.
