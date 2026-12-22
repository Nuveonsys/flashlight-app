# Flashlight

A minimal Android flashlight app with a dark interface.

- Continuous vertical slider with Low, Medium, and High intensity zones
- Torch turns off when the app is backgrounded
- Requires Android 13 or newer

## Build

```bash
./gradlew assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Release builds

```bash
./gradlew assembleRelease
```

Release builds use R8 and resource shrinking. ABI-specific APKs and a universal APK are generated in `app/build/outputs/apk/release/`. Release APKs must be signed before installation or distribution.

## Install

An installable debug-signed APK is included at `apk/flashlight.apk`.
