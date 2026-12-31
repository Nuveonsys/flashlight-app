# Flashlight

A minimal Android flashlight app with one central torch.

- Single SVG torch button in the center
- Top ON/OFF indicator
- Torch turns on when the app opens
- Tap the torch to toggle it
- Torch turns off when the app is backgrounded
- No slider or additional text

## Privacy

- No camera, network, location, contacts, or analytics permissions
- No personal data collection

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

应用打开时手电筒自动开启，点击中央手电筒可开关，离开应用时自动关闭。无滑块，无个人数据收集。
