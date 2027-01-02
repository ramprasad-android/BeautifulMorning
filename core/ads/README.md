# Compose AdMob banner

## Gradle setup

Copy this directory into the same path in the new project, register it in `settings.gradle.kts` and add the project dependency below to the host. This is an Android library with no project dependencies. Its build script uses the host version catalog and `goodmorningalarm.android` convention plugin. Reuse the root build logic or substitute the receiving project’s equivalent Android library conventions for SDK, JVM and test settings. This project uses compile SDK 36, min SDK 28 and JVM 17.

Use `implementation(project(":core:ads"))`. The plugin aliases are `library`, `android` and `compose`. Enable Compose with Material 3 and Foundation. Copy the `ads`, `consent` and `coroutines` catalog aliases or map them to the receiving project’s equivalents.

## Integration

The library manifest contributes the following metadata to the host. Supply the placeholder in each build type that includes the library.

```xml
<meta-data android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="${admobAppId}" />
```

Set `manifestPlaceholders["admobAppId"]` in the host Gradle script. Use Google's sample app ID `ca-app-pub-3940256099942544~3347511713` and fixed banner test ID `ca-app-pub-3940256099942544/6300978111` during development. Configure your own release IDs and privacy messages in AdMob. Do not compose the placement if release configuration is missing.

```kotlin
if (showAds) {
    AdMobBanner(activity = activity, unitId = bannerId, modifier = Modifier.fillMaxWidth())
}
```

Import `com.ramprasad.core.ads.AdMobBanner`. Host a single slot in a foreground activity with at least 320 dp of available width. The slot manages UMP consent, privacy options, SDK initialization and view disposal. Remove it from composition when excluded. The host controls placement, margins and exclusions.
