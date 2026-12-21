# Mobile test strategy

Use a thin shared reset flow and intent-level scenario names. Each flow can run independently without relying on another test's balance. Keep subscriptions, network state and remote flags outside this demo; a real mobile system should expose test-only deterministic seeding through approved environments.

**Release gate:** static validation, successful APK build, emulator run, JUnit outcome. Investigate screenshots and failed commands before retrying. Do not remove failures merely to obtain a green dashboard.

**Expansion:** add an iOS fixture with matching accessibility identifiers; device matrix coverage; a build-version manifest; parallel shards with per-device test state; traceability identifiers mapped to risk and requirements; quarantine only with an owner and expiry.
