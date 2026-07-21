# Phase 3 Roadmap

## Project Vision
To provide a highly customizable, robust, and performant auto-scrolling experience that adapts to individual user preferences and various application contexts, while maintaining stability and low resource consumption.

## Goals
- Enhance personalization and user control over the scrolling experience.
- Provide productivity tools to manage and analyze usage.
- Polish the user interface with Material 3 design and improve overall performance and accessibility.
- Expand capabilities carefully without compromising the stable v1.0.0 foundation.

## Architecture Principles
The following are permanent architectural decisions. Do NOT change them without strong technical justification.

- **SessionManager**: Single source of truth for all runtime state.
- **AccessibilityService**: Passive observer only.
- **ForegroundService**: Gesture orchestration only.
- **Gesture Engine**: Event-driven.
- **Recovery**: Bounded only.
- **Polling**: Never introduce continuous polling.
- **Cancellation**: Generation-token based.
- **Safe Mode**: Lifecycle-aware.
- **Coroutines**: Coroutine-first design.
- **Developer Mode**: Preserve diagnostics.

Any proposal violating these principles must explicitly justify why.

## Milestones & Implementation Order

### Phase 3.1: Personalization
**Focus**: Personalization
*This phase is prioritized first to give users immediate control over their experience, building on the stable core engine.*

- Per-app profiles
- Gesture presets
- Better configuration UX
- Scroll preview
- Improved settings organization

### Phase 3.2: Productivity
**Focus**: Productivity
*Once personalization is in place, users will benefit from tools to manage and transfer their custom setups, as well as track their usage.*

- Session history
- Usage statistics
- Export / Import settings
- Saved configurations
- Backup & Restore

### Phase 3.3: Polish
**Focus**: Polish
*With core features complete, the focus shifts to refining the visual experience and optimizing system impact.*

- Material 3 refinement
- Better animations
- Performance improvements
- Battery optimization
- Enhanced onboarding
- Accessibility improvements

### Phase 3.4: Expansion
**Focus**: Expansion
*Only after previous milestones are completely stable. Extends the app's ecosystem.*

- Additional supported applications
- Plugin architecture (only if justified)
- Automation extensions

## Future Releases
Future releases will follow Semantic Versioning (SemVer). The `main` branch will remain stable, and all new feature work will integrate into `phase3-development` before being batched into formal releases.

## Non-Goals
- Complex logic in the Accessibility Service (it remains a passive observer).
- Continuous polling mechanisms for state updates.

## Known Risks
- Increasing feature scope might impact battery life; optimization must be prioritized in Phase 3.3.
- Advanced personalization could complicate the UI; strict adherence to Material 3 and clear UX is required.

## Lessons Carried Forward from Phase 2
- Strict separation of concerns (e.g., Domain vs. UI) ensures stability.
- Coroutines provide a robust concurrency model for gesture dispatching.
- The event-driven gesture engine prevents locking and memory leaks.
