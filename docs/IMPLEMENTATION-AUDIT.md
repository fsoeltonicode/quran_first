# Quran First — Initial Implementation Audit

**Audit date:** 2 January 2027  
**Audited repository:** `fsoeltonicode/quran_first`  
**Audited branch/head:** `baseline-bootstrap` / `debafc6590c9ec948130c5015901fd469009917e`  
**Reference baseline:** `fsoeltonicode/quran_first_ref` — current `main` product specifications and Decision Register.

## Executive finding

The current target repository is an Android buildable UI foundation, not a final application and not yet architecture-conformant. The latest Android CI run is green, but it only proves the configured unit-test task and debug APK assembly succeeded. It does not prove any Focus, Quran reading, audio, Tilawa, memorization, progress, or production behavior.

No production feature should be represented as complete on this baseline.

## Findings

| Area | Observed state | Assessment |
|---|---|---|
| Presentation boundaries | Welcome, onboarding, dashboard and reusable UI components are all in one `MainActivity.kt` file | **Non-conformant**: screen composition and application wiring are mixed together |
| State ownership | Screen selection and onboarding flow state are held directly in composables | **Incomplete**: no app-level state-holder/use-case boundary for screen behavior |
| Android API isolation | Onboarding composable directly checks `AppOpsManager`, `Settings.canDrawOverlays`, and launches Android Settings intents | **Non-conformant**: system API calls belong behind platform adapters |
| Application layer | Only a small `OnboardingCoordinator` exists | **Incomplete**: no use-case orchestration for Quran activity, Focus, verification, or progress |
| Domain layer | Only onboarding repository contract and start-destination resolver exist | **Incomplete**: no domain models/state machines for core product behavior |
| Data layer | One SharedPreferences implementation stores a single onboarding-completed boolean | **Incomplete**: no selected-app configuration, focus-session persistence, Quran content, activity history, or progress repository |
| Focus Control | No foreground monitor, overlay host/controller, focus state machine, deadline scheduler, or recovery implementation in target repo | **Not implemented** |
| Quran / Tilawah | No Quran corpus repository, audio capture, Tilawa SDK adapter, local model assets, or recitation session handling in target repo | **Not implemented** |
| Qualification / progress | No approved qualification policy or progress repository | **Blocked by product decisions; must not be simulated** |
| Navigation | Manual enum/screen switch in the composable root | **Basic only**; navigation technology choice must follow an approved ADR |
| Manifest / privacy | No runtime feature permissions are declared in the current manifest; app is currently minimal | **No proof of release privacy compliance** |
| Tests | Two pure unit tests cover first-time/returning onboarding destination | **Insufficient** for app flows and platform behavior |
| CI | Latest run `53187607934` succeeded on exact head `debafc6590c9ec948130c5015901fd469009917e`; workflow runs `testDebugUnitTest`, `assembleDebug`, application-id check and APK artifact upload | **Build gate only**; no instrumentation or physical-device evidence |
| Product decisions | Target branch contains no local copy of the normative requirements/decision register | **Governance gap**; root contributor rules now point to the reference repository |

## Immediate architecture defects to correct

1. Split `MainActivity` into a minimal Android entry point and a presentation root.
2. Move Welcome, Onboarding, Dashboard and UI components into presentation packages.
3. Remove Android framework calls from composables. Add app-owned capability/permission contracts and Android platform implementations.
4. Move onboarding flow decisions into an application state holder/use case; keep Compose as a renderer and event forwarder.
5. Keep domain models/contracts free of Android and Compose dependencies.
6. Add architecture quality checks to CI to detect forbidden dependency directions and Android API references in domain/presentation.
7. Add meaningful tests for use-case/state transitions and adapter behavior; do not equate APK assembly with feature validation.

## Product and release gates — do not bypass

The reference Decision Register currently states:

- DEC-001 Focus feasibility: **BLOCKED**.
- DEC-002 installed-app selection: **OPEN**.
- DEC-003 foreground observation/background execution: **BLOCKED**.
- DEC-004 overlay behavior: **OPEN**.
- DEC-005 timer semantics/duration: **OPEN**.
- DEC-006 authoritative Quran text source/rights: **BLOCKED**.
- DEC-007 MSI page-to-ayah map: **BLOCKED**.
- DEC-010 Tilawa Android SDK 3.1.0: **selected architecture direction**, but licensing, assets, offline behavior, device performance and distribution evidence remain open release gates.
- DEC-011 qualification policy: **BLOCKED**.
- DEC-012 quality threshold/challenge set: **BLOCKED**.
- DEC-013 pronunciation/tajwid enablement: **DEFERRED**.
- DEC-014 local data store/encryption: **OPEN**.
- DEC-015 backup/retention/deletion: **OPEN**.
- DEC-016 Indonesian privacy release obligations: **BLOCKED**.
- DEC-017 no telemetry/cloud/ads: **DECIDED baseline prohibition**.
- DEC-018 Android floor/device hardware: **OPEN**.
- DEC-021 architecture conformance: **DECIDED and mandatory**.

The current app's onboarding copy that presents Usage Access and Display over other apps as candidate capabilities is not evidence that Focus Control is feasible or ready. App selection and duration must remain unavailable until their respective decisions are resolved. No verification result may automatically grant access or advance progress while DEC-011/012 remain blocked.

## Delivery sequence

1. **Governance and architecture foundation:** mandatory contributor rules, package boundaries, dependency-direction checks, and an architecture compliance checklist.
2. **Core domain contracts and pure tests:** explicit app-owned models for capability status, focus state, Quran activity, verification outcomes and progress; implement only rules permitted by approved decisions.
3. **Platform/data adapters:** implement narrowly scoped adapters and persistence only after relevant ADR/decision approval; add adapter tests.
4. **Tilawa integration:** use the selected 3.1.0 SDK behind app-owned ports; preserve unknown events; telemetry/reporting disabled; local assets only; never auto-qualify.
5. **Quran content and activity:** integrate only authorized content; preserve edition/reference mapping and fail closed when content is unavailable.
6. **Focus prototype evidence:** keep Focus best-effort and gated; test on physical devices/OEM/API matrix before enabling production behavior.
7. **Presentation:** implement minimal, capability-driven screens only after the underlying state and operations are testable.
8. **Release gates:** licensing, privacy/legal, network audit, device compatibility, accessibility, instrumentation, physical-device and QA evidence.

## Acceptance rule

A feature is complete only when its behavior is implemented behind the correct boundaries, its domain/use-case tests pass, its adapter/UI integration tests pass where applicable, and the relevant device/policy/licensing/product gates are satisfied. A successful compile or a visual screen is never sufficient.
