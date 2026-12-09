# Firebase Crashlytics Demo (Android / Kotlin / Jetpack Compose)

A native Android application demonstrating **Firebase Crashlytics** integration for both **fatal crashes** and **non-fatal exceptions**, enriched with structured debugging context (custom keys, breadcrumb logs, synthetic session identifiers, and previous-crash detection).

---

## Project Overview

This application provides a clean Material 3 Jetpack Compose diagnostic screen with two primary test triggers:

1. **Generate Fatal Crash** — Intentionally triggers an uncaught `NullPointerException` inside `simulateFatalProfileLookup`, terminating the app so Crashlytics records a fatal crash report and uploads it when the app is relaunched.
2. **Generate Non-Fatal Exception** — Intentionally triggers a `NullPointerException` inside `simulateNonFatalConfigRead`, catches it cleanly without terminating the app, and reports it via `FirebaseCrashlytics.getInstance().recordException(exception)` while displaying confirmation, attached context, and a stack trace preview in the UI.

### Architecture & Key Components

- `CrashlyticsApplication` (`app/src/main/java/com/ayushi/crashlyticsdemo/CrashlyticsApplication.kt`): Initializes Crashlytics collection on startup, assigns a synthetic non-PII session user ID (`qa-sess-...`), and sets baseline environment custom keys (`session_id`, `app_version`, `app_build_type`, `device_manufacturer`, `device_model`, `android_sdk_int`, `session_started_utc`).
- `CrashReporter` & `FirebaseCrashReporter` (`app/src/main/java/com/ayushi/crashlyticsdemo/crash/`): Decouples crash reporting from the UI/ViewModel, attaches per-event custom keys (`exception_mode`, `crash_scenario`, `screen_name`, `last_user_action`, `attempt_number`, `triggered_at_utc`, `debug_note`) and chronological breadcrumbs (`FirebaseCrashlytics.log`), and provides `didCrashOnPreviousExecution()` and `checkAndSendUnsentReports()`.
- `CrashTestViewModel` & `CrashTestScreen` (`app/src/main/java/com/ayushi/crashlyticsdemo/ui/`): Manages UI state via `StateFlow`, exposes an editable debug note field, shows a banner if the previous session crashed fatally, and renders a live diagnostic card for recorded non-fatal reports.

---

## Libraries & Technologies Used

- **Language:** Kotlin (`2.2.10`)
- **UI Framework:** Jetpack Compose + Material 3 (`androidx.compose:compose-bom:2026.02.01`)
- **Architecture:** MVVM (`ViewModel` + `StateFlow`) with `CrashReporter` abstraction
- **Firebase:**
  - Firebase BoM (`com.google.firebase:firebase-bom:34.12.0`)
  - `firebase-crashlytics`
  - `firebase-analytics`
- **Build Tooling:** Android Gradle Plugin `9.4.1`, Gradle `9.6.0`, Google Services plugin `4.4.4`, Crashlytics Gradle plugin `3.0.8`
- **Testing:** JUnit 4 (`4.13.2`)

---

## Firebase Crashlytics Setup & Configuration Instructions

`app/google-services.json` is intentionally excluded from Git (`.gitignore`) so project-specific Firebase keys are never committed to source control. A template is provided at `app/google-services.json.template`.

1. **Create a Firebase Project**
   - Open the [Firebase Console](https://console.firebase.google.com/) and create (or select) a Firebase project.
2. **Register the Android App**
   - Click **Add app** -> **Android**.
   - Enter Android package name: `com.ayushi.crashlyticsdemo`.
   - Register the app and download `google-services.json`.
3. **Add Configuration File**
   - Place the downloaded file at `app/google-services.json`.
4. **Enable Crashlytics in Firebase Console**
   - In the left sidebar, open **Release & Monitor** -> **Crashlytics** and click **Enable Crashlytics**.

---

## Setup & Build Instructions

### Prerequisites
- Android Studio (Narwhal / Otter or newer supporting AGP 9.x) or JDK 17+
- Android SDK Platform 37 (`compileSdk = 37`, `minSdk = 24`, `targetSdk = 37`)
- Your `google-services.json` placed at `app/google-services.json`

### Build & Run from Command Line (Windows PowerShell)

```powershell
# Run unit tests
.\gradlew.bat testDebugUnitTest

# Build debug APK
.\gradlew.bat assembleDebug

# Install on connected device / emulator
.\gradlew.bat installDebug
```

The generated debug APK will be located at:
`app/build/outputs/apk/debug/app-debug.apk`

---

## Steps to Reproduce

### 1. Fatal Crash (`NullPointerException`)
1. Launch **Crashlytics Demo** on an Android device or emulator with internet access.
2. *(Optional)* Edit the **Custom Crashlytics Debug Note** field (e.g., `Fatal NPE verification`) to attach custom context to the report.
3. Tap **Generate Fatal Crash**.
4. Observe that the application immediately terminates with an uncaught `NullPointerException`.
5. **Important:** Relaunch the application from the launcher. On relaunch, a **"Previous Fatal Crash Detected"** banner appears and the Crashlytics SDK uploads the queued fatal report to Firebase.
6. *(Optional)* Tap **Flush Unsent Reports** if you want to trigger an immediate upload check.
7. Open **Firebase Console -> Crashlytics** and verify the fatal `NullPointerException` issue appears with `simulateFatalProfileLookup` in the stack trace, plus custom keys and logs under the **Keys** and **Logs** tabs.

### 2. Non-Fatal Exception (`NullPointerException`)
1. Launch **Crashlytics Demo** on the device or emulator.
2. *(Optional)* Enter a note in **Custom Crashlytics Debug Note** (e.g., `Non-fatal NPE verification`).
3. Tap **Generate Non-Fatal Exception**.
4. Observe that:
   - The app **does not crash**.
   - A green confirmation banner appears (`Non-fatal NullPointerException recorded successfully.`).
   - The **Last Recorded Non-Fatal Report** card displays the exception class, UTC timestamp, and message, with expandable sections for attached custom keys, breadcrumbs, and stack trace preview.
5. Open **Firebase Console -> Crashlytics**, filter by **Event type: Non-fatal** (or view the issue list), and confirm the `NullPointerException` in `simulateNonFatalConfigRead` appears along with the attached keys and logs.

---

## Assumptions & Known Limitations

- **Firebase Configuration Required to Build & Report:** Because `app/google-services.json` is gitignored for credential hygiene, a valid `google-services.json` from your Firebase project must be placed in `app/` before building an APK that communicates with Firebase.
- **Relaunch Requirement for Fatal Crashes:** Per Firebase Crashlytics SDK behavior on Android, fatal crashes are persisted to disk at crash time and uploaded when the app is next launched.
- **Dashboard Propagation Delay:** Non-fatal and fatal events typically appear in the Firebase Crashlytics console within a few seconds to a couple of minutes depending on network connectivity and Firebase ingestion latency.
- **ProGuard / Minification:** Release builds have `isMinifyEnabled = false` by default for straightforward evaluation; `app/proguard-rules.pro` preserves `SourceFile` and `LineNumberTable` attributes if minification is enabled later.
