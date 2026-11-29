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

## Phase 4: evidence-based quality intelligence

The Python quality toolkit analyzes only aggregate JUnit-derived outcome counts. By default it produces deterministic hypotheses and recommended next checks. An optional local Ollama model adds unverified suggestions; raw logs, screenshots, credentials and test names are not sent. Output is advisory and never executes commands, modifies tests or overrides CI results.

```bash
python3 -m unittest discover -s modern/scripts -p 'test_*.py'
python3 modern/scripts/triage.py modern/app/build/test-results --output modern/quality-summary.json
python3 modern/scripts/quality_ai.py modern/quality-summary.json --output modern/quality-analysis.json
```

For optional local inference, install Ollama from https://ollama.com/download, start its local service (127.0.0.1:11434), and install a small model such as `qwen2.5:3b`. Then:

```bash
ollama pull qwen2.5:3b
python3 modern/scripts/quality_ai.py modern/quality-summary.json --model qwen2.5:3b --output modern/quality-analysis.json
```

A model is invoked only when valid evidence contains failures; malformed or unavailable model responses retain deterministic results. Aggregate counts cannot establish exact root causes. CI runs without the model or any API key.

### Change-aware regression recommendations

```bash
python3 modern/scripts/regression_plan.py --platform espresso --base HEAD~1 --head HEAD --output modern/regression-plan.json
```

Optionally add `--history modern/history-summary.json` for historical mixed-outcome evidence. Unknown paths or build changes trigger full regression recommendations. The planner is advisory only and does not alter CI execution. Pull request CI publishes the plan, structured analysis, and underlying summary. Real Ollama execution requires a local installed model; CI tests its interface using a mock.
