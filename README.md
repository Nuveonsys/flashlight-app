# Prakashit Bhavah

A privacy-focused Android flashlight app controlled by a double-chop gesture.

- Double-chop gesture toggles the torch
- Foreground service for background monitoring
- Pocket protection using proximity and ambient light sensors
- Haptic feedback on torch state changes
- Local settings for gestures, haptics, pocket protection, sensitivity, and cooldown
- No sensor data is stored or shared

## Privacy

- No camera, location, contacts, network, or analytics permissions
- Sensor data is processed in memory only
- Settings are stored locally with SharedPreferences
- Android and device-specific battery policies may limit background monitoring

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

应用通过双 chop 手势控制手电筒，支持后台监控、口袋保护和触感反馈。传感器数据仅在内存中处理，不会存储或共享；设置仅保存在本机。
