# Flashlight

A minimal Android flashlight app with a dark interface.

- Continuous vertical slider with Off, Low, Medium, and High zones
- Torch turns off when the app is backgrounded
- Slider position is restored after restart
- Simplified Chinese interface
- Requires Android 13 or newer

## Build

```bash
./gradlew assembleDebug
```

The debug APKs are generated at `app/build/outputs/apk/debug/`.

## Release builds

```bash
./gradlew assembleRelease
```

Release builds use R8 and resource shrinking. ABI-specific APKs and a universal APK are generated in `app/build/outputs/apk/release/`. Release APKs must be signed before installation or distribution.

## Install

**[Download the debug-signed APK / 下载 debug-signé APK](apk/flashlight.apk)**

## 中文

滑块底部可以手动关灯，应用会记住滑块位置，并提供简体中文界面。
