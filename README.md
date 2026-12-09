# TypeMaster (Stage 1)

Native Android typing-practice app (Kotlin, Jetpack Compose, Material 3, MVVM). Package: `com.ibng.typemaster`.

## Status — please read
- **Never compiled by the author.** The authoring environment had no Android SDK/Gradle/network, so the first real build is the GitHub Actions run. If it fails, send the log.
- Stage 1 contains: typing engine (+unit tests), Time/Words/Quote/Paragraph/Custom/Zen modes, English + Bengali built-in content, live WPM/CPM/accuracy/timer, pause/restart, result screen with weak keys and consistency, portrait/landscape layouts, dark/light (follows system), CI workflow.
- **Not yet built:** lessons, virtual keyboard, Room/DataStore, history, backup/restore, charts, settings screen, sound. These are Stages 2–4.
- Bengali: input comes from whatever Bengali keyboard (IME) is installed. There is **no built-in Avro/Bijoy engine**.
- No Gradle wrapper jar is included (binary). CI uses `gradle/actions/setup-gradle` with Gradle 8.10.2. For local use run `gradle wrapper --gradle-version 8.10.2` once and commit the generated files.

## Build locally
Android Studio (Ladybug or newer) → Open the folder → Run. Or: `gradle :app:testDebugUnitTest :app:assembleDebug` (JDK 17, Android SDK 35).
APK: `app/build/outputs/apk/debug/app-debug.apk`

## GitHub
1. Create an empty repository, push this folder (`git init && git add . && git commit -m "TypeMaster stage 1" && git remote add origin <url> && git push -u origin main`).
2. Open **Actions → Android CI** → latest run → **Artifacts → typemaster-debug-apk**.
3. Release build: Actions → Android CI → *Run workflow* → tick `build_release`.
   Without secrets the release APK is **unsigned** and cannot be installed. To sign, add repository secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## Keyboard shortcuts (physical keyboard)
`Esc` pause/resume · `Ctrl+R` restart · `Ctrl+V` blocked (paste is not allowed during a test).

## Metrics
WPM = (correct units / 5) / minutes. CPM = correct units / minutes. Accuracy = correct keystrokes / all keystrokes.
For Bengali a "unit" is a grapheme cluster (e.g. ক্ষ and কি are one unit each). Consistency = 100 − coefficient of variation of per-second speed (shown only with ≥3 seconds of data).
