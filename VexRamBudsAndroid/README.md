# VexRam Buds — Android starter project

## What works in this starter
- Dark VexRam Buds interface.
- Opens Android Bluetooth settings for pairing/connecting.
- Detects paired Bluetooth devices whose names include Nord or OnePlus (permission required).
- Controls the phone's media volume with a slider, +10%, -10%, and mute.

## Important compatibility note
This is a safe first version, not a replacement for OnePlus HeyMelody. Standard Android Bluetooth APIs do not provide universal access to proprietary earbud controls. Battery case details, remapping earbud tap gestures, firmware updates, and ANC require device/vendor support. The app does not pretend those controls work when they are not exposed.

## Build APK in Android Studio
1. Install Android Studio and Android SDK Platform 35.
2. Extract this ZIP.
3. Android Studio → Open → select the `VexRamBudsAndroid` folder.
4. Wait for Gradle sync.
5. Connect your Android phone and allow USB debugging, or use an emulator.
6. Build → Build Bundle(s) / APK(s) → Build APK(s).
7. APK output: `app/build/outputs/apk/debug/app-debug.apk`.

The first Gradle sync needs internet to download Android Gradle Plugin dependencies.
