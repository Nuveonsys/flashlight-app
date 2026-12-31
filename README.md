# Flashlight

A minimal Android flashlight app with a subtle night-blue interface.

- Minimalist torch icon with a yellow halo
- Radial intensity dial with a progressive halo and Chinese level labels
- Continuous torch lighting without pulsing
- Manual Off zone and saved slider position
- Torch turns off when the app is backgrounded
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

**[Download the debug-signed APK / 下载调试签名 APK](apk/flashlight.apk)**

## 中文

界面采用夜蓝渐变背景、径向强度转盘和渐变黄色光晕，带有轻微过渡动画，灯光连续不闪烁。滑块底部可手动关灯，应用会记住滑块位置。
