# Firebase Crashlytics Demo (Android / Kotlin / Jetpack Compose)

A native Android application demonstrating **Firebase Crashlytics integration** for both fatal crashes and non-fatal exceptions. The project explores structured crash reporting using custom keys, breadcrumb logs, synthetic session identifiers, and previous-crash detection.

Built with Kotlin, Jetpack Compose, Material 3, MVVM, and Firebase.

---

## Project Overview

This application provides a Material 3 Jetpack Compose diagnostic screen with two primary test scenarios:

1. **Generate Fatal Crash** — Intentionally triggers an uncaught `NullPointerException` inside `simulateFatalProfileLookup`, terminating the application. Crashlytics captures the fatal crash and uploads the report on a subsequent app launch.

2. **Generate Non-Fatal Exception** — Intentionally triggers a `NullPointerException` inside `simulateNonFatalConfigRead`, catches the exception without terminating the application, and reports it using `FirebaseCrashlytics.getInstance().recordException(exception)`.

   The application displays a confirmation message along with attached debugging context and a stack trace preview.

### Architecture & Key Components

- **CrashlyticsApplication** (`app/src/main/java/com/ayushi/crashlyticsdemo/CrashlyticsApplication.kt`)
  - Initializes Crashlytics collection on application startup.
  - Assigns a synthetic, non-PII session identifier (`qa-sess-...`) for testing.
  - Sets baseline custom keys, including `session_id`, `app_version`, `app_build_type`, `device_manufacturer`, `device_model`, `android_sdk_int`, and `session_started_utc`.

- **CrashReporter & FirebaseCrashReporter** (`app/src/main/java/com/ayushi/crashlyticsdemo/crash/`)
  - Abstracts Firebase crash reporting from the UI and ViewModel.
  - Attaches event-specific custom keys such as `exception_mode`, `crash_scenario`, `screen_name`, `last_user_action`, `attempt_number`, `triggered_at_utc`, and `debug_note`.
  - Records chronological breadcrumbs using `FirebaseCrashlytics.log()`.
  - Provides previous-crash detection through `didCrashOnPreviousExecution()` and unsent report handling through `checkAndSendUnsentReports()`.

- **CrashTestViewModel & CrashTestScreen** (`app/src/main/java/com/ayushi/crashlyticsdemo/ui/`)
  - Manages diagnostic UI state using `StateFlow`.
  - Provides an editable debug note field for attaching additional context to crash reports.
  - Displays a banner when a fatal crash is detected from the previous execution.
  - Renders a diagnostic card containing the latest non-fatal report, including exception details, custom keys, breadcrumbs, and stack trace preview.

---

## Screenshots

### Android Application

**Main App Screen**

<img src="https://github.com/user-attachments/assets/cbcb8ca6-d9ed-4097-9f26-2317c12fb5f1" width="280" alt="Main App Screen" />

### Firebase Crashlytics Dashboard

**Fatal Crash Statistics**

<img src="https://github.com/user-attachments/assets/5272cb55-3a71-4411-97c1-67310d94b651" width="800" alt="Firebase Crashlytics Fatal Crash Statistics" />

**Non-Fatal Exception Statistics**

<img src="https://github.com/user-attachments/assets/8ab0915e-d339-4cd7-85f8-6f62cec49688" width="800" alt="Firebase Crashlytics Non-Fatal Exception Statistics" />

---

## Libraries & Technologies Used

| Category | Technologies |
|---|---|
| Language | Kotlin 2.2.10 |
| UI Framework | Jetpack Compose, Material 3 |
| Architecture | MVVM, ViewModel, StateFlow |
| Crash Reporting | Firebase Crashlytics |
| Analytics | Firebase Analytics |
| Dependency Management | Firebase BoM 34.12.0 |
| Build Tooling | Android Gradle Plugin 9.4.1, Gradle 9.6.0 |
| Plugins | Google Services 4.4.4, Crashlytics Gradle Plugin 3.0.8 |
| Testing | JUnit 4.13.2 |

---

## Firebase Crashlytics Setup

The Firebase configuration file (`app/google-services.json`) is intentionally excluded from Git using `.gitignore` to avoid committing project-specific configuration.

A template is provided at `app/google-services.json.template`.

### 1. Create a Firebase Project

- Open the [Firebase Console](https://console.firebase.google.com/).
- Create a new Firebase project or select an existing one.

### 2. Register the Android Application

- Select **Add app → Android**.
- Enter the application package name:

  `com.ayushi.crashlyticsdemo`

- Register the application and download `google-services.json`.

### 3. Add the Firebase Configuration

Place the downloaded file inside the application's module directory:

`app/google-services.json`

### 4. Enable Crashlytics

- Open the Firebase Console.
- Navigate to **Release & Monitor → Crashlytics**.
- Follow the setup instructions to enable Crashlytics for the registered application.

---

## Setup & Build Instructions

### Prerequisites

- Android Studio supporting the project's AGP version.
- JDK 17 or the JDK version required by the configured Gradle/AGP setup.
- Android SDK Platform 37.
- A connected Android device or emulator.
- Valid Firebase configuration at `app/google-services.json`.

**Project SDK Configuration:**

- `compileSdk = 37`
- `targetSdk = 37`
- `minSdk = 24`

### Build from Command Line (Windows PowerShell)

Run the following commands from the project root:

**Run Unit Tests**

```powershell
.\gradlew.bat testDebugUnitTest
```

**Build Debug APK**

```powershell
.\gradlew.bat assembleDebug
```

**Install on a Connected Device or Emulator**

```powershell
.\gradlew.bat installDebug
```

The generated debug APK will be available at:

`app/build/outputs/apk/debug/app-debug.apk`

---

## Steps to Reproduce

### 1. Fatal Crash (NullPointerException)

1. Launch **Crashlytics Demo** on an Android device or emulator with internet access.
2. Optionally, edit the **Custom Crashlytics Debug Note** field (e.g., `Fatal NPE verification`).
3. Tap **Generate Fatal Crash**.
4. The application terminates due to an uncaught `NullPointerException`.
5. Relaunch the application from the launcher.
6. A **Previous Fatal Crash Detected** banner appears, indicating that a fatal crash occurred during the previous execution.
7. The Crashlytics SDK uploads the persisted fatal crash report when connectivity and SDK settings permit.
8. Optionally, tap **Flush Unsent Reports** to initiate the configured unsent-report handling flow.

**Verify in Firebase Console:**

Navigate to **Firebase Console → Crashlytics** and verify that the fatal `NullPointerException` issue appears with:

- `simulateFatalProfileLookup` in the stack trace.
- Attached custom keys under the Keys section.
- Breadcrumb logs under the Logs section.

### 2. Non-Fatal Exception (NullPointerException)

1. Launch **Crashlytics Demo**.
2. Optionally, enter a note in the **Custom Crashlytics Debug Note** field (e.g., `Non-fatal NPE verification`).
3. Tap **Generate Non-Fatal Exception**.
4. Observe the following behavior:
   - The application continues running without crashing.
   - A green confirmation banner appears: `Non-fatal NullPointerException recorded successfully.`
   - The **Last Recorded Non-Fatal Report** card displays the exception class, UTC timestamp, and exception message.
   - Expandable sections display attached custom keys, breadcrumb logs, and a stack trace preview.

**Verify in Firebase Console:**

Navigate to **Firebase Console → Crashlytics** and locate the non-fatal `NullPointerException` event.

Verify that:

- `simulateNonFatalConfigRead` appears in the stack trace.
- Event-specific custom keys are attached.
- Breadcrumb logs provide additional debugging context.

*Note: Firebase dashboard updates may take some time depending on network connectivity and event ingestion.*

---

## Assumptions & Known Limitations

- **Firebase Configuration Required:** A valid `google-services.json` file must be added to `app/` before building and running the Firebase-integrated application. This file is intentionally excluded from version control.

- **Synthetic Session Identifier:** The `qa-sess-...` identifier is generated for diagnostic testing. It is not a Firebase Authentication user ID or a real user identity.

- **Fatal Crash Upload:** Fatal crash reports are persisted by the Crashlytics SDK and generally uploaded during a subsequent application launch, subject to connectivity and SDK settings.

- **Dashboard Propagation Delay:** Crashlytics events may take a few seconds or longer to appear in the Firebase Console, depending on network conditions and Firebase ingestion latency.

- **ProGuard / Minification:** Release builds have `isMinifyEnabled = false` by default to simplify evaluation. The `app/proguard-rules.pro` file preserves `SourceFile` and `LineNumberTable` attributes if minification is enabled later.

---

**Built as a hands-on exploration of Firebase Crashlytics and structured error reporting in modern Android development.**
