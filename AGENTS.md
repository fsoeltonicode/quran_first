# Quran First — Repository Rules

These rules apply to every contributor and automated coding agent working in this repository.

## Required source of truth

The product reference repository is `fsoeltonicode/quran_first_ref`. Before implementation, read and verify the current versions of:

1. `AGENTS.md`
2. `README.md`
3. `docs/05-technical-architecture.md`
4. `docs/DECISION-REGISTER.md`
5. The relevant product specification and capability matrix.

Canonical links:
- [Reference repository](https://github.com/fsoeltonicode/quran_first_ref)
- [Architecture](https://github.com/fsoeltonicode/quran_first_ref/blob/main/docs/05-technical-architecture.md)
- [Decision Register](https://github.com/fsoeltonicode/quran_first_ref/blob/main/docs/DECISION-REGISTER.md)
- [Tilawa capability matrix](https://github.com/fsoeltonicode/quran_first_ref/blob/main/docs/TILAWA-SDK-CAPABILITY-MATRIX.md)

The reference repository's Decision Register is authoritative for OPEN, BLOCKED, DEFERRED and DECIDED items. Never treat an unresolved item as approved.

## Mandatory architecture contract

1. Build a modular monolith; do not add microservices or a backend for convenience.
2. Keep strict inward dependencies: Presentation -> Application -> Domain. Data and Android platform adapters implement inward-facing contracts.
3. Domain must not depend on Android, Compose, database, network, or vendor SDK classes.
4. Presentation renders state and forwards actions. It must not own business rules, persistence, permission checks, overlay operations, timer decisions, or qualification rules.
5. Application coordinates use cases and state transitions. It does not implement Android window/audio APIs or model inference.
6. Data owns repositories and local persistence. Platform adapters isolate Android system APIs.
7. The Focus Session Controller is the only owner of focus/timer transitions and temporary access grants.
8. The recitation verifier returns structured evidence only. It must never grant Focus access or write verified progress.
9. Only an approved qualification policy may advance verified Quran progress. Tilawah and memorization stay separate.
10. Unknown, failed, stale or unconfirmed operations must remain unknown/failed; never convert missing evidence into success.
11. Keep user-generated and user-linked data on device. No cloud inference, telemetry, remote analytics, crash reporting, ads, remote diagnostics, or user-data sync.
12. Implement small, testable increments. Pure domain logic first, adapters next, UI integration last.

## Decisions that must not be guessed

- Focus feasibility and continuous foreground observation remain blocked pending evidence.
- Installed-app selection requires a supported, policy-reviewed approach.
- Temporary-access duration and recovery semantics remain open.
- Quran content source and page map require rights/authority confirmation.
- Tilawa Android SDK 3.1.0 is the selected engine, but licensing, asset integrity, offline behavior, device support and release evidence remain gates.
- Automatic qualification and quality thresholds remain blocked; pronunciation/tajwid enablement remains deferred.
- Local database/encryption, backup/deletion, Android device floor and Indonesian privacy release obligations require explicit decisions/evidence.

Before implementing a materially new framework, library, database, navigation or DI approach, inspect the reference ADRs and Decision Register. If unresolved, write a PROPOSED ADR and obtain product-owner approval before implementation. Pin dependency versions; never use dynamic versions.

## Git and validation discipline

- Never implement directly on `main`; use a focused branch and PR.
- Verify live branch heads, PRs and matching GitHub Actions runs before relying on prior status.
- Do not force-push, reset away work, or overwrite unreviewed commits.
- Do not merge without explicit product-owner instruction.
- Use GitHub Actions as the source of build/test evidence. Do not claim a build, emulator test, physical-device test, model benchmark, expert review, licensing clearance or Play-policy approval without evidence.
- Do not put user recordings, transcripts, identifiers, app usage, credentials or private diagnostics in GitHub or CI artifacts.
- An APK is not a validated release candidate merely because a debug build exists. Record source commit, CI run, artifact identity and checksum.

## Definition of done

For every implementation increment report:
- requirements and decision IDs addressed;
- files and layers changed;
- architecture boundary checks;
- exact tests and CI run/result;
- instrumentation/emulator/physical-device checks run or explicitly not run;
- privacy/network impact;
- remaining blockers and risks.

A generated screen or a successful compile is not proof that a product feature works.
