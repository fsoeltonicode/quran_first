# Phase 3 Implementation Plan — Android Project Foundation

**Status:** IMPLEMENTATION SHELL COMPLETE; AUTOMATED ACCEPTANCE TESTS PASS; OWNER PHYSICAL-DEVICE VALIDATION / PR APPROVAL PENDING  
**Prepared:** 17 December 2026  
**Technical proposal:** [PHASE_3_TECHNICAL_PROPOSAL.md](./PHASE_3_TECHNICAL_PROPOSAL.md)  
**Active implementation branch:** `feat/android-project-foundation` (based on `main` at `40c139b9b5dc64f234d23f22aa66c47032312dab`; Android shell committed, CI validation in progress)  
**Documentation review branch:** docs/phase-3-project-foundation-plan

## 1. Objective

Turn the documentation-only repository into a minimal Android Kotlin project that can be synced, built, launched, and tested. Scope is limited to the shell. No blocker, AccessibilityService, overlay, microphone, audio pause, Tilawa engine, Quran logic, or unlock implementation belongs in this task.

## 2. Preconditions and owner gates

| Gate | Required input / evidence | State |
|---|---|---|
| G0.1 — Review technical proposal | Owner reviewed and accepted the Phase 3 direction, scope and implementation plan on 17 Dec 2026 | DONE — OWNER APPROVED |
| G0.2 — Application identity | Use `com.agasmus.quranfirst` for applicationId and namespace | ACCEPTED BY OWNER; implementation must apply consistently |
| G0.3 — Temporary UI toolkit | Compose is approved for the temporary shell only; final visual design remains open | ACCEPTED BY OWNER |
| G0.4 — Toolchain compatibility | AGP 8.13.2 + Gradle 8.13 + KGP/Compose plugin 2.3.10 + JDK17 smoke build succeeds | PASS — [run #50067775663](https://github.com/fsoeltonicode/quran_first/actions/runs/50067775663); Android Studio IDE sync is not part of this evidence |
| G0.5 — min/target SDK acknowledgement | API24 remains POC-ONLY; compileSdk36 and targetSdk36 are the accepted Phase 3 baseline; recheck target API policy before release | ACCEPTED WITH POC / RELEASE GATES |
| G0.6 — Scope freeze | Initial shell has no sensitive permissions and excludes later-phase features | ACCEPTED BY OWNER |

The owner has selected `com.agasmus.quranfirst`. Use this exact value for applicationId and namespace. Do not substitute or invent another identifier. Changing applicationId after publication creates a different Play app.

## 3. Planned work breakdown

### P3-01 — Toolchain compatibility spike

**Goal:** Verify the proposed version set before generating the application skeleton.

Tasks:
- [ ] Confirm Android Studio stable supports AGP 8.13.2 — **NOT RUN**; CI runner has no Android Studio IDE.
- [x] JDK 17 digunakan pada clean Ubuntu 24.04 CI runner dan Gradle Wrapper.
- [x] Buat temporary Compose smoke fixture dengan AGP 8.13.2 / Gradle 8.13 / KGP + Compose plugin 2.3.10.
- [x] Jalankan konfigurasi Gradle dan assemble APK smoke fixture pada clean runner.
- [x] Versi plugin/dependency langsung dipatok di build script/Version Catalog.
- [x] Versi dan output aktual dicatat pada technical evidence dan PR.
- [x] Compatibility failure tidak ditemukan pada tuple yang diuji; langkah proposal adjustment tidak diperlukan.

**Hasil:** PASS untuk clean CI toolchain smoke. Lihat [run #50067775663](https://github.com/fsoeltonicode/quran_first/actions/runs/50067775663). Verifikasi Gradle Sync dari Android Studio pada workstation pengembang tetap NOT RUN.

### P3-02 — Android project skeleton

**Goal:** Add a conventional, minimal application module.

Tasks:
- [x] Create root settings.gradle.kts, build.gradle.kts, gradle.properties.
- [x] Add Gradle Wrapper with pinned distribution URL and official SHA-256 checksum.
- [x] Add gradle/libs.versions.toml to centralize pinned plugins/dependencies.
- [x] Create a single app module.
- [x] Set applicationId/namespace to `com.agasmus.quranfirst`, compileSdk 36, proposed minSdk 24, targetSdk 36, Java/Kotlin target 17.
- [x] Configure debug/release build types and AndroidJUnitRunner.
- [x] Add local machine ignores; ensure local.properties is not committed.
- [x] Confirm no signing secrets or generated output enters Git.

Expected output: a clean Gradle sync and debug APK.

### P3-03 — Minimal launchable UI shell

**Goal:** Confirm Android startup and basic UI rendering.

Tasks (Compose is already approved for the temporary shell):
- [x] Add a single MainActivity hosting one temporary Compose screen.
- [x] Show a simple Quran First title and short placeholder text; no final design treatment.
- [x] Add one basic interaction (for example a button that changes local UI state) so UI test assertions have behavior to verify.
- [x] Use string resources for user-visible text.
- [x] Keep Activity/lifecycle and UI state ownership minimal.
- [x] No app list, permission prompts, gate, login, or onboarding.

Expected output: app launches and basic interaction works.

### P3-04 — Minimal architecture boundary

Tasks:
- [x] Keep composables focused on rendering and user events.
- [x] Use a screen-level ViewModel only if state complexity warrants it.
- [x] Use immutable UI state / StateFlow and lifecycle-aware collection if ViewModel is used.
- [x] Do not introduce unused repository, use-case, DI, database, or service abstractions.
- [x] Do not put Activity/Context references inside reusable business logic.
- [x] Add package directories as corresponding feature code appears; avoid empty scaffolding.

Expected output: clear separation without over-architecture.

### P3-05 — Test foundation

Tasks:
- [x] Add at least one meaningful local unit test.
- [x] Add AndroidX instrumentation test runner and one startup/screen smoke test.
- [x] Add a Compose UI test that asserts placeholder content and sample interaction using semantics.
- [x] Keep test fixtures synthetic and free of personal information/audio.
- [x] Confirm test tasks are discoverable via Gradle.

Expected output: runnable unit and device/emulator test tasks.

### P3-06 — Lint, privacy and dependency review

**Status: PASS FOR CURRENT APP CLASSPATH — lint/manifest checks and automated dependency, license-inventory, and OSV scans completed. Scope limitations are explicit below.**

Tasks:
- [x] Run `:app:lintDebug` — PASS, with 8 warnings (details in `docs/TECHNICAL_EVIDENCE.md`).
- [x] Review merged manifest and requested permissions — PASS.
- [x] Confirm there is no AccessibilityService, overlay, microphone, broad package visibility, notification access, or foreground service — PASS.
- [x] Review direct dependencies, Version Catalog and repository declarations; direct versions are pinned.
- [x] Confirm Wrapper distribution checksum and fixed direct versions; CI Wrapper validation passed.
- [x] Record and triage the 8 lint warnings with release/implementation follow-up.
- [x] Generate resolved app-classpath SBOM and license inventory with GitHub Actions; review missing license metadata.
- [x] Scan the 260-component app SBOM with OSV Scanner (fail-on-vuln=true); latest PR run exited 0 with no matching vulnerability findings.
- [x] Review and remediate the initial 83 test-only vulnerability matches by updating Guava, protobuf and Netty in test configurations only; keep release runtime versions unchanged.
- [x] Record license exceptions and scan boundaries in docs/TECHNICAL_EVIDENCE.md.

Expected output achieved for the current app classpaths: SBOM covers release runtime, unit-test and Android instrumented-test configurations; 260 components were scanned, 259 have license metadata (the only missing metadata is the first-party app module), and the 132-row license report has no blank license fields. Four non-primary license components are test-only. OSV reported no findings after test-only dependency updates. Build plugins/toolchain internals are outside this app SBOM and remain separately version-pinned/smoke-tested; re-audit SDKs, models, fonts and assets when introduced.

### P3-07 — GitHub-only workflow and owner QA handoff

**Status: DOCUMENTATION REVISED — awaiting a fresh GitHub Actions validation run.**

Tasks:
- [x] Make GitHub branch/PR workflow the primary development path; local Android Studio/Gradle setup is optional only.
- [x] Document where the owner finds the latest successful Actions run and downloads APK/test-report artifacts.
- [x] Document commit SHA, artifact identity, checksum verification, APK QA limitations, and feedback format.
- [x] Align `docs/DEVELOPMENT_WORKFLOW.md` with the actual GitHub Actions → APK → owner review → revision loop.
- [x] Make the Android validation workflow trigger when README or project documentation changes.
- [ ] Verify the updated documentation from a successful Actions run that produces APK and instrumented test-report artifacts tied to the current commit.

Expected output: the owner can follow the documented GitHub-only process to locate a successful run, download the QA APK and reports, identify the exact commit, and return review feedback. Owner-side local Android Studio sync or a second developer's local build is not required.

## 4. Planned file scope

Use the owner-approved package path `com/agasmus/quranfirst`.

| Path | Planned change | Notes |
|---|---|---|
| settings.gradle.kts | Add app module and repository policy | No custom build logic |
| build.gradle.kts | Declare pinned plugins | Minimal root file |
| gradle.properties | Conservative build settings | No speculative flags |
| gradle/libs.versions.toml | Central plugin/dependency versions | All versions fixed |
| gradle/wrapper/* | Pin wrapper + SHA-256 | Checksum from official Gradle release page |
| app/build.gradle.kts | Android namespace/SDK/build/test config | No Tilawa or sensitive permissions |
| app/src/main/AndroidManifest.xml | Launcher Activity only | No sensitive permissions |
| app/src/main/java/<package>/MainActivity.kt | Temporary launch screen | No final design |
| app/src/main/res/values/strings.xml | Temporary UI text | String resources |
| app/src/test/** | Local unit smoke test | Synthetic data |
| app/src/androidTest/** | Instrumented app smoke test | Requires emulator/device |
| README.md | Developer setup and commands | Preserve documentation index |
| docs/TECHNICAL_EVIDENCE.md | Pin build versions and actual test evidence | Only after verified |
| docs/AI_HANDOFF.md | Update status and handoff | Do not mark complete without evidence |

Use `com.agasmus.quranfirst` in source; do not replace it with a different identifier.

## 5. Acceptance criteria

| ID | Given | When | Then | Evidence |
|---|---|---|---|---|
| P3-AC01 | Approved toolchain and app identity | A clean checkout is opened | Gradle sync succeeds | Sync/build log |
| P3-AC02 | Android project exists | Run :app:assembleDebug | Debug APK is created | Build output + APK SHA-256 |
| P3-AC03 | Debug APK is installed | Launch app | Temporary main screen appears without crash | Device/API + manual result |
| P3-AC04 | Temporary screen is active | Tap sample interaction | UI state changes as expected | Compose UI test/manual check |
| P3-AC05 | Unit test source exists | Run :app:testDebugUnitTest | All unit tests pass | JUnit report |
| P3-AC06 | Instrumented test source exists | Run :app:connectedDebugAndroidTest on available target | Smoke test passes, or is explicitly BLOCKED if no target is available | Test report/device |
| P3-AC07 | Android app manifest is merged | Inspect manifest | No unnecessary sensitive/special permission is present | Merged manifest |
| P3-AC08 | Static analysis is configured | Run :app:lintDebug | No unresolved errors; warnings are documented | Lint report |
| P3-AC09 | Gradle Wrapper and catalog exist | Inspect build configuration | Versions fixed; wrapper checksum pinned; no local paths/secrets | Source review |
| P3-AC10 | GitHub-only owner workflow is documented | Follow README to a completed Android validation run | Owner can identify the exact commit and download APK plus unit/instrumented test reports | README/workflow instructions + successful Actions run + artifacts |
| P3-AC11 | Changes are ready for review | Open PR | PR includes exact commands/results, limits, branch/commit and artifact metadata | GitHub PR |
| P3-AC12 | Task report is prepared | Update handoff | AI_HANDOFF distinguishes proposal, implementation, test, and device status | Updated handoff |

## 5A. Acceptance-criteria reconciliation — 19 December 2026

| ID | Current status | Evidence / limitation |
|---|---|---|
| P3-AC01 | PASS | Clean CI checkout configured the app and passed Gradle project/build steps; toolchain run #50067775663. |
| P3-AC02 | PASS | Debug APK created in run #50067775676; artifact `17122707448`; SHA-256 verified from downloaded APK and bundled checksum. |
| P3-AC03 | PARTIAL | Activity/screen launched and asserted on Android 36 emulator (2/2 instrumented tests). Owner's physical handset install/manual result remains NOT RUN. |
| P3-AC04 | PASS | Compose UI test tapped the sample button and asserted counter changed to 1. |
| P3-AC05 | PASS | Two JVM unit tests passed, 0 failures. |
| P3-AC06 | PASS | Two instrumented tests passed, 0 skipped/failed, on Android 36 Google APIs x86_64 emulator. |
| P3-AC07 | PASS | Merged XML manifest audit passed; only package-local AndroidX signature permission is allowlisted; no app service or `<queries>`. |
| P3-AC08 | PASS WITH WARNINGS | `:app:lintDebug` succeeded; 8 warnings are itemized and assigned follow-up in `TECHNICAL_EVIDENCE.md`. |
| P3-AC09 | PASS | Gradle Wrapper 8.13 distribution checksum and fixed plugins/dependencies verified in CI/source review. |
| P3-AC10 | PENDING FRESH CI | README and workflow now describe GitHub-only development, artifact download, commit/checksum verification, and owner feedback. A fresh successful Actions run after these documentation changes must prove the updated handoff and produce current APK/test artifacts. |
| P3-AC11 | PASS | PR #4 is open against `main`, with scope, tests and limitations documented; it remains Draft/unmerged pending owner approval. |
| P3-AC12 | PASS AFTER THIS RECONCILIATION | AI_HANDOFF, plan, roadmap, tests, quality gates and technical evidence are updated to match current proof. |

**Phase 3 exit assessment:** implementation tasks are substantially complete and automated acceptance criteria pass. Do not mark the phase formally CLOSED until P3-AC03 physical-device evidence, owner review and PR approval are recorded. minSdk 24 remains POC-only.

## 6. Test plan and commands

The commands below are optional local-contributor commands, not owner prerequisites. The official path is GitHub Actions. Toolchain fixture is covered by run #50067775663 and app tasks by run #50067775676; after this documentation revision, a fresh Android validation run is required to close P3-AC10. CI evidence is not physical-device evidence.

### Windows PowerShell

    .\gradlew.bat --version
    .\gradlew.bat projects
    .\gradlew.bat :app:assembleDebug
    .\gradlew.bat :app:testDebugUnitTest
    .\gradlew.bat :app:lintDebug
    .\gradlew.bat :app:connectedDebugAndroidTest

### macOS / Linux

    ./gradlew --version
    ./gradlew projects
    ./gradlew :app:assembleDebug
    ./gradlew :app:testDebugUnitTest
    ./gradlew :app:lintDebug
    ./gradlew :app:connectedDebugAndroidTest

connectedDebugAndroidTest requires a running emulator or connected Android device. If unavailable, mark the test BLOCKED / NOT RUN; do not substitute a local unit test and describe it as an instrumented pass.

### Manual device checklist

| ID | Check | Record |
|---|---|---|
| P3-M01 | Install debug APK | Device model, Android version/API, APK version |
| P3-M02 | Launch main screen | PASS/FAIL and observations |
| P3-M03 | Background and return | PASS/FAIL |
| P3-M04 | Close and relaunch | PASS/FAIL |
| P3-M05 | Basic interaction | PASS/FAIL |
| P3-M06 | Permission prompt absent | PASS/FAIL |
| P3-M07 | No crash / obvious ANR | PASS/FAIL and safe log reference |

The shell test does not establish API24/25 support for Tilawa, Accessibility, Audio Focus, or microphone. Those need their dedicated POC/device tests.

## 7. Risk register

| Risk | Severity | Prevention / response |
|---|---|---|
| App ID accidentally changed | High | Use the owner-approved `com.agasmus.quranfirst` exactly for applicationId and namespace |
| Temporary UI mistaken for final design | Medium | Use Compose only for the approved temporary shell; final design remains open |
| Build plugin incompatibility | Medium | Run P3-01 smoke build first; select supported versions based on official matrices |
| Newest AGP/Kotlin compatibility gap | Medium | AGP 9.5.0 and Kotlin 2.5.0 are current stable releases, but the published Kotlin table lists full AGP support only through 9.4.1; retain the owner-approved 8.13.2 tuple for the first smoke test and reassess with current compatibility evidence |
| API24 assumed universally supported | High | Keep POC-only; later test API24/25 devices and raise minSdk if necessary |
| Scope creep into blocker/audio/engine | High | Keep later-phase features out of app shell |
| Unnecessary permission requested | High | Inspect merged manifest; default to no sensitive permissions |
| Dynamic or unpinned build dependencies | Medium | Version Catalog, Wrapper checksum, dependency review |
| Build works only locally | Medium | Reproduce from clean checkout; CI belongs to Phase 4 |

## 8. Review checklist before opening implementation PR (reconciled 19 December 2026)

- [x] Owner has approved applicationId/namespace `com.agasmus.quranfirst`; verify the exact value is applied consistently in project configuration.
- [x] Owner has approved Compose for the temporary shell only; final visual design remains open.
- [x] Toolchain spike has a recorded result (CI PASS; Android Studio IDE sync NOT RUN).
- [x] Scope matches Phase 3 and no later-phase feature has slipped in.
- [x] Tests are added and actual CI outputs/artifacts inspected.
- [x] Merged manifest has been reviewed and audit passed.
- [x] PR changed-file review found no tokens, signing keys, user data, raw audio or generated build outputs.
- [x] README and technical evidence are reconciled with actual files, versions and run evidence.
- [x] AI_HANDOFF shows current statuses and owner/device task next.
- [x] PR #4 is open against main; merge still requires explicit owner approval.

## 9. Completion report template

- Branch:
- PR:
- Base commit:
- Implementation commit:
- Application ID / namespace: `com.agasmus.quranfirst`
- Android Studio:
- JDK:
- AGP / Gradle / Kotlin / Compose plugin:
- compileSdk / minSdk / targetSdk:
- Build command + result:
- Unit test command + result:
- Lint command + result:
- Instrumented test command + result:
- Device model / Android API:
- APK path / artifact URL:
- APK SHA-256:
- Permission audit:
- Known limitations / blockers:
- Owner decisions still open:

---

**Plan status:** OWNER-APPROVED. Implementation branch `feat/android-project-foundation` has been created from the latest `main`. Toolchain smoke build, actual app build, automated tests, and device checks remain to be performed; no completion is claimed.


---

## 10. Implementation status and evidence — 17 December 2026 (historical snapshot; superseded by Section 13)

The following status supersedes the original planned-task checkboxes above where the source implementation has now been committed.

| Work item | Status | Evidence |
|---|---|---|
| P3-01 toolchain smoke | PASS | GitHub Actions run #50054654865 built the isolated Compose APK. |
| P3-02 one-module Android project | IMPLEMENTED | Gradle Kotlin DSL, pinned Version Catalog, Gradle 8.13 Wrapper and one `:app` module. |
| P3-03 launchable Compose shell | IMPLEMENTED | MainActivity, resource strings, single local counter interaction. |
| P3-04 minimal architecture | IMPLEMENTED | No unused DI, database, repositories or ViewModel. |
| P3-05 tests | PARTIAL | Two JVM unit tests passed. Two instrumented Compose UI tests are running on API36 emulator in run #50054797811. |
| P3-06 lint/privacy/dependencies | PASS FOR CURRENT APP CLASSPATH | lint and merged manifest PASS; 260-component SBOM, 132-row license report, OSV exit 0/no findings after test-only dependency updates; see TECHNICAL_EVIDENCE Section 10. Build plugin/toolchain graph is outside this app SBOM. |
| P3-07 GitHub-only handoff | PARTIAL — docs revised | README and DEVELOPMENT_WORKFLOW now define GitHub Actions → APK/reports → owner review; fresh CI run on the revised documentation is the remaining proof. |
| QA artifact | PENDING | Workflow uploads APK and reports only after instrumented test passes. |

### Current GitHub Actions evidence

- Smoke workflow: https://github.com/fsoeltonicode/quran_first/actions/runs/50054654865 — **success**.
- Main Android validation: https://github.com/fsoeltonicode/quran_first/actions/runs/50054797811 — build, JVM unit test, and lint steps **success**; emulator UI test was **in progress** at snapshot time.

### Current technical boundary

- Application ID / namespace: `com.agasmus.quranfirst`.
- compileSdk / targetSdk: 36; minSdk 24 remains POC-only.
- Compose BOM: `2026.04.01` due API36 / AGP8.13 compatibility. BOM 2026.09 / 2026.12 caused AAR metadata failures requiring API37 / AGP9.1.
- No app blocker, AccessibilityService, overlay, microphone, Audio Focus, Notification Listener, Tilawa SDK, Quran validator, unlock manager, timer, broad package visibility, backend, or analytics.
- No physical-owner-device testing has been performed.
- No PR has been opened and nothing has been merged into `main`.


---

## 11. Implementation evidence update — 17 December 2026 (historical snapshot; superseded by Section 13)

The latest PR validation run confirms the following on commit `6a629f1a9c550cdc9051aac1cd071a90c3f0a480`:

- Toolchain smoke PASS: [run #50058251772](https://github.com/fsoeltonicode/quran_first/actions/runs/50058251772).
- Main app `:app:assembleDebug`, `:app:testDebugUnitTest` (2 tests), and `:app:lintDebug`: PASS.
- Merged app manifest audit: PASS. The parser allows only the app-local AndroidX `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` with `protectionLevel=signature`; no other permission declarations, services, or package visibility queries are allowed in this shell.
- Build-verified APK and reports uploaded: artifact ID `17117599339`, run #50058251760.
- APK SHA-256: `b6e2817b1568e984a91d0415407547dab49f5949374a13c554ea581345575725`.
- Instrumented UI test on Android 36 emulator was still running at snapshot time.
- Physical device verification remains NOT RUN.
- PR #4 is open/draft and not merged.

The APK is a build-verified debug QA artifact; it is not a release-signed production package and does not certify the later blocker/Tilawa features, which are not part of Phase 3.


## 12. Emulator UI verification — 17 December 2026 (historical snapshot; run IDs superseded by Section 13)

This update supersedes earlier sections that recorded the emulator test as pending or in progress.

- Latest validation workflow: [run #50062895423](https://github.com/fsoeltonicode/quran_first/actions/runs/50062895423) — **SUCCESS**.
- Tested PR branch commit: 51ede08a35a7f00f1e42c9fa35603f485919d4f0.
- Initial failure was due to GitHub-hosted runner lacking hardware CPU acceleration. The emulator process reported that software CPU emulation was unsupported unless ANDROID_I_WANT_MY_TCG=yes was enabled; the device never appeared in ADB and boot timed out. This was an emulator-host configuration problem, not a failed Compose assertion.
- CI now sets ANDROID_I_WANT_MY_TCG=yes for the emulator step and allows a longer boot window.
- Android 36 emulator boot completed. Instrumented test output: **2 tests started, 2/2 completed, 0 skipped, 0 failed**; :app:connectedDebugAndroidTest ended with **BUILD SUCCESSFUL**.
- The same run passed assemble, JVM unit tests, lint, merged manifest audit, QA APK checksum and upload.
- Toolchain smoke run #50062895460 also succeeded.
- QA APK artifact ID: 17121511550; instrumented results artifact ID: 17123425860.

### Current remaining gates

- Physical Android handset test: **NOT RUN**; requires installation and manual use on an owner-provided phone.
- PR #4: **OPEN / DRAFT / NOT MERGED**. No change has been merged into main; explicit owner approval is required before merge.
- API24/25 compatibility remains POC-only. Emulator test at API36 does not prove support on older versions or OEM-specific devices.
- Phase 3 only completes the Android shell and its build/test foundation. Product features such as blocker, app picker, audio handling, Tilawa, completion validator, unlock and timer remain outside this phase.


## 13. Current reconciled status — 19 December 2026

**Repository state checked:** PR #4 `OPEN / DRAFT / NOT MERGED`; base `main` at `40c139b9b5dc64f234d23f22aa66c47032312dab`; branch `feat/android-project-foundation`; verified head before documentation reconciliation `b82ea1e051b55a0beb5be06677583441bd8a46fe`.

- App validation: [run #50067775676](https://github.com/fsoeltonicode/quran_first/actions/runs/50067775676) — SUCCESS on the verified branch head.
- Toolchain smoke: [run #50067775663](https://github.com/fsoeltonicode/quran_first/actions/runs/50067775663) — SUCCESS.
- Debug build, 2 JVM tests, lint, merged-manifest audit, APK upload and instrumented emulator tests all completed successfully.
- Instrumented report artifact `17124991103`; XML shows 2 tests, 0 failures, 0 errors, 0 skipped.
- QA APK artifact `17122707448`; SHA-256 `03d80ec3e4315edb017583e1872d29dbb58980028bba4780898097bc79e937ae`; ZIP digest `sha256:47a54548fae12b4508833984db928e71bdda563e28f8169c324a4b3799abd01c`.
- Lint: 8 warnings triaged; warning-free status is not claimed.

### Remaining phase/owner gates

- Manual physical Android handset test: NOT RUN.
- Android Studio local sync and independent developer reproduction: NOT RUN and NOT REQUIRED for the owner GitHub-only workflow; no local development claim is made.
- minSdk API 24/25 support: POC-ONLY / NOT VERIFIED.
- App-classpath dependency/license/vulnerability audit: PASS on PR run #50485620560; Gradle/AGP/Kotlin build plugin dependencies are outside the app SBOM and separately pinned/smoke-tested.
- PR #4 owner approval and merge: PENDING; do not merge autonomously.
- Blocker, app picker, audio, mic, Tilawa, Quran validator, unlock and timer are out of scope and not implemented.

### Current completion report

- Branch: `feat/android-project-foundation`
- PR: [#4](https://github.com/fsoeltonicode/quran_first/pull/4) — OPEN / DRAFT / NOT MERGED
- Verified pre-reconciliation head: `b82ea1e051b55a0beb5be06677583441bd8a46fe`
- Application ID / namespace: `com.agasmus.quranfirst`
- Toolchain: JDK 17; AGP 8.13.2; Gradle 8.13; KGP/Compose plugin 2.3.10; compileSdk/targetSdk 36; minSdk 24 (POC-only)
- Build: PASS — `:app:assembleDebug`; unit tests PASS — 2/2; lint task PASS — 8 warnings; instrumented tests PASS — 2/2 Android 36 emulator.
- Physical device: NOT RUN.
- QA APK artifact: `17122707448`; SHA-256 above.
- Manifest: PASS; no sensitive/special app permissions or service/query declarations.
- Known limitations: no physical handset test; no API24/25 verification; no full transitive dependency/license scan; PR not approved/merged; no product blocker/tilawah features.
