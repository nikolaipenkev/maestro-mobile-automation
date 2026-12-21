# Maestro mobile automation

An Android-native offline demo wallet and a reusable Maestro flow suite. Designed to showcase deterministic mobile state management and pragmatic release gates. No company code, real accounts, financial transactions or external services are included.

## Quick start

Requirements: Java 17, Gradle 8.9, Android SDK 35, an API 34+ emulator, adb and Maestro CLI. Use the same versions as CI where possible.

```bash
gradle :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
maestro test .maestro/flows
maestro test .maestro/flows --include-tags smoke
```

Static conventions and resource-ID validation (no emulator needed):

```bash
python -m pip install PyYAML==6.0.2
python scripts/validate_flows.py
```

## Structure

```mermaid
flowchart LR
  S[Scenario flow] --> R[Shared reset flow]
  R --> A[Android demo app]
  S --> A
  A --> P[Local preferences]
  S --> J[JUnit result]
```

The app starts with a synthetic €100.00 balance. Each scenario invokes a reset flow that clears app storage and asserts the known baseline. The persistence scenario restarts without clearing, explicitly testing the other side of state management.

| Flow | Risk |
|---|---|
| Transfer success | Correct amount and balance |
| Insufficient funds | No invalid debit |
| Zero amount | Input validation |
| Exact balance | Boundary condition |
| Persistence | State after app restart |

Selectors use Android resource IDs for interactive elements and observable text for assertions. No coordinate taps, arbitrary sleeps, production accounts or real money.

The workflow validates definitions, builds the APK, installs it on an emulator and collects JUnit diagnostics. See [quality strategy](docs/quality-strategy.md).

## Scope

Android is the runnable demonstration. iOS flows would require an iOS fixture app and equivalent accessibility identifiers, plus execution on a macOS simulator; this project does not claim iOS execution. The flow convention check does not substitute for emulator validation.

## Verification status

**5/5 device scenarios passed** on the Android emulator (37 seconds). Static validation passed for all six YAML definitions: five standalone scenarios and one shared setup flow. The Android APK also built successfully.

[![CI](https://github.com/nikolaipenkev/maestro-mobile-automation/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/nikolaipenkev/maestro-mobile-automation/actions/workflows/ci.yml) · [Verified passing run](https://github.com/nikolaipenkev/maestro-mobile-automation/actions/runs/50858650265)

This is an AI-assisted portfolio reference implementation using original synthetic demo data.
