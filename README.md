# Good Morning Alarm

A small, offline Android alarm clock with illustrated morning landscapes, uplifting original quotes and a simple wake-up flow.

## Features
- Current clock and date, sunrise-inspired color palette.
- One configurable alarm, repeat daily or ring once.
- Three hand-drawn Canvas backgrounds: Sunrise, Mountain mist, Golden fields.
- Alarm uses the device's default alarm sound, not music downloaded from the internet.
- Full-screen wake-up notification, dismiss and five-minute snooze.
- Alarm preferences stored locally; scheduling restored after reboot and clock changes.
- A silent preview of the wake-up screen.

## Open and run on Mac
1. Extract the ZIP, then open the `GoodMorningAlarm` folder in Android Studio.
2. Install Android SDK 35 and select JDK 17 under Gradle settings. Use Gradle 8.9 (AGP 8.7.3). The Gradle wrapper is included; sync to download dependencies.
3. Choose an Android 9 (API 28) or newer emulator or device. Click Run.
4. Grant notifications, alarms & reminders if prompted, and full-screen wake-up access for Android 14+ if disabled.
5. Set a time one or two minutes ahead and lock the device to check the real alarm.

Build locally using the included wrapper:
```sh
./gradlew testDebugUnitTest assembleDebug
```
APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Architecture
- Kotlin + Jetpack Compose Material 3
- Launcher splash screen uses the AndroidX SplashScreen compatibility library for Android 12 and earlier devices.
- `MainActivity.kt`: settings, home, preview and ringing UI, original vector-style Canvas landscapes
- `AlarmEngine.kt`: AlarmManager.setAlarmClock, preferences, boot/time receiver and foreground media playback
- `AlarmTimes.kt`: local-time scheduling calculation
  - `AlarmTimesTest.kt`: four JVM tests for tomorrow and daylight-saving handling

## Manual device checks
- Set alarm for two minutes ahead; leave app and lock screen.
- Confirm system alarm sound and notification; dismiss and confirm sound stops.
- Snooze, confirm a new alarm for five minutes ahead.
- Disable alarm; confirm no ringing at scheduled time.
- Enable daily mode, let it ring, and confirm that tomorrow's alarm remains enabled.
- Test reboot before scheduled time (unlock device after reboot); confirm scheduled alarm is restored.
- Deny notification permission or disable full-screen access; confirm app exposes settings.
- Change themes and restart app; confirm selection persists.
- Test with device alarm volume and Do Not Disturb settings appropriate for alarms.

## Known limitations
This is a source project, not a signed APK. Android SDK and Gradle were unavailable in the creation environment; the app and tests have not been compiled or run on a device. The alarm depends on Android permissions, device alarm volume, and OEM power management. A force-stop prevents alarms until the app is opened again. Reboot restoration occurs after device unlock. Full-screen display is controlled by Android; a notification may appear instead. If a one-time alarm was missed while powered off, it is disabled rather than played late. Alarm audio stops after ten minutes if not dismissed.
