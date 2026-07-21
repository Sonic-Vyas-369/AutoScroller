# Known Issues

- **Accessibility Service Throttling**: The OS may delay `TYPE_WINDOW_STATE_CHANGED` events by several hundred milliseconds on slower devices. We mitigate this with a 200ms `STABILIZATION_DELAY_MS` and post-unlock manual refresh.
- **System Overlays**: System overlays (notification shade, volume panel, keyboard) send window state changes. These are aggressively filtered out via `AutoScrollAccessibilityService.SYSTEM_PACKAGES`.
- **Obsolete Packages**: `com.youtubemorphe.android` was renamed to `app.morphe.android.youtube`. A migration runs at startup for existing installations.
