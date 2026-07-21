# Testing & Validation

## Screen State Transitions
- **Screen OFF**: AutoScroller should immediately pause detectors.
- **Screen ON (Locked)**: Screen turns on, but lock screen is showing. AutoScroller should remain paused (state = LOCKED).
- **Unlocked (USER_PRESENT)**: AutoScroller should immediately refresh the foreground package and resume if supported.

## Safe Mode Testing
- **Rapid Transitions**: Quickly swipe back and forth between recent apps. Safe Mode should activate.
- **Excessive Cancellations**: Tap the screen to cancel multiple scheduled gestures rapidly. Safe Mode should activate.

## Foreground Resolution Latency
- The `DeveloperViewModel` surfaces latency timings for foreground app detection. If latency is high, check for accessibility service throttling.
