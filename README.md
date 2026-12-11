# Input Mapper

Clean-room Android keyboard & mouse mapping application (Stage 1 foundation).

Inspired by the feature set of Nebula Mouse Pro / similar keymappers, implemented from scratch with original code. Uses only legitimate user-authorized mechanisms (Shizuku / wireless ADB in later stages). No proprietary assets or reverse-engineered source.

## Implemented so far

### Stage 1 — Foundation
- Native Kotlin Android project (MVVM, XML + Material 3)
- Bottom navigation: Home, Games, Editor, Keymaps, Devices, Settings
- Room database (games + keymaps)
- DataStore preferences
- Foreground service skeleton with notification
- GitHub Actions CI (test + lint + assembleDebug + artifact upload)

### Stage 3 — Mapping editor
- Zone types (Key / Look / Analog / Macro / …)
- Visual canvas: move, resize, select
- Key assignment via hardware key capture
- Action modes: Hold / Tap / Toggle
- Undo/redo + save keymap JSON to Room

### Stage 2 — Input devices
- `DeviceMonitor`: discovers keyboards/mice via InputManager (add/remove callbacks)
- Filters virtual/touchscreen noise; prefers external OTG/BT peripherals
- `InputEventHub`: normalizes KeyEvent + mouse motion/button/scroll into a SharedFlow
- MainActivity dispatches key/generic motion into the hub (observe only, no consume)
- Devices screen: live list, refresh, session input stats
- Home dashboard shows live device summary

## Stages remaining

| Stage | Focus |
|-------|--------|
| 2 | Keyboard / mouse detection & input events |
| 3 | Visual mapping editor & zones |
| 4 | Look zone, analog stick, floating controls |
| 5 | Keymap import/export & validation |
| 6 | Macro system |
| 7 | Shizuku + ADB integration & diagnostics |
| 8 | Polish, tests, performance |

## Requirements

- Android Studio Ladybug+ or CI with JDK 17
- minSdk 26, targetSdk 35
- Gradle 8.9 / AGP 8.7.2

## Build

```bash
./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Limitations (honest)

Android does **not** allow ordinary apps to inject arbitrary touch events into other apps. Real mapping requires elevated, user-authorized access (Shizuku service or wireless debugging / ADB). Stage 7 will implement the supported paths and surface clear diagnostics when they are unavailable. Root is optional and not required for the planned Shizuku/ADB path.

## License

This is an original educational / personal project. Respect game Terms of Service and platform rules when using input automation.
