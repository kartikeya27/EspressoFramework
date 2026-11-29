# Native Android News Quality Framework

Kotlin and AndroidX Espresso instrumentation for a standalone synthetic news application. The original application and test suite remain in the repository root; the modern project lives in `modern/` and is independent of the original backend.

## Requirements

JDK 17, Gradle 8.11.1, Android SDK 35, and an Android emulator or authorized device for instrumentation. Open `modern/` in Android Studio or use Gradle directly. The historical Gradle 5 wrapper is not used.

```bash
gradle -p modern :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
gradle -p modern :app:connectedDebugAndroidTest
```

## Coverage

- Login screen and invalid synthetic credentials.
- Successful login and session persistence across activity recreation.
- Deterministic simulated connectivity failure and recovery.
- Article navigation inside the fixture.
- Four repository unit tests and five Espresso instrumentation scenarios.
- Android Test Orchestrator for isolated instrumentation execution.
- GitHub Actions build, lint, reports and APK artifacts; manual emulator workflow.

The demo uses local synthetic credentials (demo/demo) and fixed news data. It deliberately does not call a real news service. Actual network failures, browser intents, image rendering, process-death recovery and legacy scenario parity remain future coverage. No claims are made about real backend or production authentication.
