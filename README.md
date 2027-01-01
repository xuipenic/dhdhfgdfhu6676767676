# 67 RUSH

A fast arcade tapping game for Android, built with Kotlin and Jetpack Compose.

## How to play
- Start a 30-second round.
- Tap the glowing **67** target as quickly as you can.
- Build your combo to earn extra points.
- Your best score is saved on the device.

## Build
The GitHub Actions workflow builds a debug APK automatically on every push to `main`.

1. Open the repository's **Actions** tab.
2. Select **Build Android APK** and open the latest successful run.
3. Download the `67-RUSH-debug-apk` artifact.

For local builds, use Android Studio with JDK 17 and run:

```bash
gradle assembleDebug
```

The APK is created at `app/build/outputs/apk/debug/app-debug.apk`.
