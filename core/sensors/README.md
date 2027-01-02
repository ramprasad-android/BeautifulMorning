# Step tracking

## Gradle setup

Copy this directory into the same path in the new project, register it in `settings.gradle.kts` and add the project dependency below to the host. This is an Android library with no project dependencies. Its build script uses the host version catalog and `goodmorningalarm.android` convention plugin. Reuse the root build logic or substitute the receiving project’s equivalent Android library conventions for SDK, JVM and test settings. This project uses compile SDK 36, min SDK 28 and JVM 17.

Use `implementation(project(":core:sensors"))`. The plugin aliases are `library` and `android`. Tests use JUnit 4. No Compose or Hilt dependency is required.

## Integration

Import `com.ramprasad.core.sensors.StepTracker`. The library manifest includes optional sensor features and physical activity permission. Check `StepTracker.available(context)` before offering the feature. When the user opts in, check `StepTracker.allowed(context)` and request `ACTIVITY_RECOGNITION` on Android 10 or later if needed.

```kotlin
val tracker = StepTracker(context) { steps -> updateProgress(steps) }
if (!tracker.start()) showUnavailable()
// When the session ends or the owner is destroyed
tracker.stop()
```

Start and stop on the main thread. Keep the tracker in the lifecycle owner. A repeated start is idempotent. After stop, the next start begins at zero. The detector counts individual events. On counter-only devices the first reading establishes the baseline, so steps before that reading are excluded. The host decides the goal and what to do if registration fails.
