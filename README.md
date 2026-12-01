# AUREN UI Prototype v1

Android-first Kotlin + Jetpack Compose starter project.

## Included
- Obsidian Neon and Liquid Glass themes
- Dashboard cards and responsive scrolling layout
- Task list with working completion toggles and add-task action
- Focus timer with start/pause/reset
- Calendar screen with selectable dates (prototype calendar data)
- Dedicated chat UI
- Image/document picker using Android OpenDocument
- Floating assistant entry point
- Navigation and theme switching

## Not yet connected
- Gemini API / real AI tool execution
- Room database / persistent tasks
- Firebase authentication and cloud sync
- Real calendar provider integration
- Real weather data
- Voice input/output
- Production-grade document extraction
- Desktop application

The chat currently demonstrates the UI only. It does not execute app commands or send uploaded files to an AI model.

## Open in Android Studio
1. Extract the ZIP.
2. Open the `AUREN` folder in Android Studio.
3. Allow Gradle sync.
4. Install Android SDK 35 if prompted.
5. Run the `app` configuration on an emulator or connected Android device.

## Build APK
From the project root:

```bash
./gradlew assembleDebug
```

On Windows:

```powershell
.\gradlew.bat assembleDebug
```

APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## Compatibility
- minSdk 26
- compileSdk 35
- Java 17
- Android Gradle Plugin 8.9.2
- Kotlin 2.1.20

This source scaffold has not been compiled in an Android SDK environment in this session. Run Gradle sync and a device build before treating it as release-ready.
