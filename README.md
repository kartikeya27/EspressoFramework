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
- Seven JVM tests (including three MockWebServer HTTP contract tests), five Espresso instrumentation scenarios and two Compose UI tests.
- Android Test Orchestrator for isolated instrumentation execution.
- GitHub Actions build, lint, reports and APK artifacts; pull-request and manual emulator workflow.

The demo uses local synthetic credentials (demo/demo) and fixed news data. It deliberately does not call a real news service. Actual network failures, browser intents, image rendering, process-death recovery and legacy scenario parity remain future coverage. No claims are made about real backend or production authentication.

## Compose and HTTP contract testing

A separate Compose fixture screen demonstrates semantic test tags, navigation and simulated offline recovery. It is exercised by Compose instrumentation tests; the original Espresso screen remains available. The HTTP news adapter is tested against a loopback MockWebServer for successful parsing, HTTP 503/recovery and malformed responses. It is not connected to the synthetic UI or a production service. The emulator job exports instrumentation results and logcat from the clean test device.

## Phase 3: device coverage and reliability

CI runs the native instrumentation suite independently on Android API 34 and 35. Compose also asserts semantic click actions and accessible text. This is targeted accessibility coverage, not a full TalkBack or WCAG audit.


CI uploads device-specific reports and optional screen recordings from disposable synthetic test devices. Android recordings are limited to the initial 180 seconds; iOS recordings span the Appium script when supported. Recording is best effort and does not replace test results.

### Historical reliability

```bash
python3 -m unittest discover -s modern/scripts -p 'test_*.py'
python3 modern/scripts/history.py modern/history-input --output modern/history-summary.json
```

Place retained JUnit reports in `modern/history-input/<device>/<run-id>/`. Mixed pass/fail outcomes across distinct runs of the same device are flagged as **candidates**, not proof of flakiness (code changes can cause mixed results). A manual GitHub workflow collects recent retained device artifacts after the workflow is available on the default branch. Native XCTest result bundles are not included in this JUnit-based analyzer.

The independent vulnerability workflow resolves the modern Gradle debug/runtime and test dependency graph and queries the OSV database for known vulnerabilities. It fails if findings exist or the inventory/query cannot be verified, and uploads a JSON report. It does not require GitHub dependency graph settings. Build plugins, historical code and secrets are outside this scan. External device farms, LLM integration and historical proprietary regression parity are not claimed.
