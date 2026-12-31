# Flashlight

A minimal Android flashlight app with a subtle night-blue interface.

- Realistic torch icon without a flame
- Centered linear slider with a cone-shaped progressive halo and Chinese level labels
- Continuous torch lighting without pulsing
- Manual Off zone and saved slider position
- Torch turns off when the app is backgrounded
- Requires Android 13 or newer

## Build

**[Download the debug-signed APK directly / 直接下载调试签名 APK](https://raw.githubusercontent.com/Nuveonsys/flashlight-app/main/apk/flashlight.apk)**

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

**[Download the updated debug-signed APK / 下载更新后的调试签名 APK](apk/flashlight.apk)**

[Icon mockup / 图标预览](docs/torch-icon-mockup.png)

## 中文

图标为无火焰的真实感手电筒，位于下方中央。界面采用夜蓝渐变背景、居中线性滑块和锥形渐变光晕，带有轻微过渡动画，灯光连续不闪烁。滑块底部可手动关灯，应用会记住滑块位置。
