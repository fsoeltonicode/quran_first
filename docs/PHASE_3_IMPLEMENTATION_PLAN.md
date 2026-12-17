# Phase 3 Implementation Plan — Android Project Foundation

**Status:** IMPLEMENTATION IN PROGRESS — Android shell, tests, and CI validation workflow committed; emulator UI verification and QA artifact pending  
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
| G0.4 — Toolchain compatibility | AGP 8.13.2 + Gradle 8.13 + KGP/Compose plugin 2.3.10 + JDK17 smoke build succeeds | NOT RUN |
| G0.5 — min/target SDK acknowledgement | API24 remains POC-ONLY; compileSdk36 and targetSdk36 are the accepted Phase 3 baseline; recheck target API policy before release | ACCEPTED WITH POC / RELEASE GATES |
| G0.6 — Scope freeze | Initial shell has no sensitive permissions and excludes later-phase features | ACCEPTED BY OWNER |

The owner has selected `com.agasmus.quranfirst`. Use this exact value for applicationId and namespace. Do not substitute or invent another identifier. Changing applicationId after publication creates a different Play app.

## 3. Planned work breakdown

### P3-01 — Toolchain compatibility spike

**Goal:** Verify the proposed version set before generating the application skeleton.

Tasks:
- [ ] Confirm installed Android Studio stable supports AGP 8.13.2.
- [ ] Confirm JDK 17 is used by Android Studio and terminal Gradle.
- [ ] Create a temporary local smoke project or minimal build fixture with AGP 8.13.2 / Gradle 8.13 / KGP 2.3.10 / Compose plugin 2.3.10.
- [ ] Run Gradle sync and a minimal Android assemble.
- [ ] Verify no dynamic plugin/dependency versions are needed.
- [ ] Record exact tool versions and build output in the PR and technical evidence.
- [ ] If compatibility fails, capture the failure, inspect official compatibility matrices, propose the smallest supported version adjustment, and stop before freezing it.

Expected output: a tested toolchain decision. This spike does not add Tilawa as an application dependency.

**Execution status on 17 December 2026:** Superseded by GitHub Actions run #50054654865. On a clean Ubuntu 24.04 runner, JDK17, Android SDK API36, Gradle Wrapper validation, and `:app:assembleDebug` of the isolated Compose fixture all passed using AGP8.13.2 / Gradle8.13 / KGP+Compose2.3.10. Compose BOM `2026.04.01` is used with compileSdk36. See `docs/TECHNICAL_EVIDENCE.md` for rejected BOM attempts and exact evidence.

### P3-02 — Android project skeleton

**Goal:** Add a conventional, minimal application module.

Tasks:
- [ ] Create root settings.gradle.kts, build.gradle.kts, gradle.properties.
- [ ] Add Gradle Wrapper with pinned distribution URL and official SHA-256 checksum.
- [ ] Add gradle/libs.versions.toml to centralize pinned plugins/dependencies.
- [ ] Create a single app module.
- [ ] Set applicationId/namespace to `com.agasmus.quranfirst`, compileSdk 36, proposed minSdk 24, targetSdk 36, Java/Kotlin target 17.
- [ ] Configure debug/release build types and AndroidJUnitRunner.
- [ ] Add local machine ignores; ensure local.properties is not committed.
- [ ] Confirm no signing secrets or generated output enters Git.

Expected output: a clean Gradle sync and debug APK.

### P3-03 — Minimal launchable UI shell

**Goal:** Confirm Android startup and basic UI rendering.

Tasks (Compose is already approved for the temporary shell):
- [ ] Add a single MainActivity hosting one temporary Compose screen.
- [ ] Show a simple Quran First title and short placeholder text; no final design treatment.
- [ ] Add one basic interaction (for example a button that changes local UI state) so UI test assertions have behavior to verify.
- [ ] Use string resources for user-visible text.
- [ ] Keep Activity/lifecycle and UI state ownership minimal.
- [ ] No app list, permission prompts, gate, login, or onboarding.

Expected output: app launches and basic interaction works.

### P3-04 — Minimal architecture boundary

Tasks:
- [ ] Keep composables focused on rendering and user events.
- [ ] Use a screen-level ViewModel only if state complexity warrants it.
- [ ] Use immutable UI state / StateFlow and lifecycle-aware collection if ViewModel is used.
- [ ] Do not introduce unused repository, use-case, DI, database, or service abstractions.
- [ ] Do not put Activity/Context references inside reusable business logic.
- [ ] Add package directories as corresponding feature code appears; avoid empty scaffolding.

Expected output: clear separation without over-architecture.

### P3-05 — Test foundation

Tasks:
- [ ] Add at least one meaningful local unit test.
- [ ] Add AndroidX instrumentation test runner and one startup/screen smoke test.
- [ ] Add a Compose UI test that asserts placeholder content and sample interaction using semantics.
- [ ] Keep test fixtures synthetic and free of personal information/audio.
- [ ] Confirm test tasks are discoverable via Gradle.

Expected output: runnable unit and device/emulator test tasks.

### P3-06 — Lint, privacy and dependency review

Tasks:
- [ ] Run :app:lintDebug.
- [ ] Review merged manifest and permissions.
- [ ] Confirm there is no AccessibilityService, overlay, microphone, broad package visibility, notification access, or foreground service.
- [ ] Review dependency graph and repository declarations.
- [ ] Confirm wrapper checksum is exact and fixed dependency versions are used.
- [ ] Record and triage lint warnings.

Expected output: least-privilege shell with reviewed dependency surface.

### P3-07 — Developer setup documentation

Tasks:
- [ ] Add or update project README with JDK/Android Studio/SDK prerequisites.
- [ ] Document Windows PowerShell commands and Unix/macOS equivalents for build/test.
- [ ] Document how to install the debug APK.
- [ ] Document expected SDK packages and exact pinned tool versions.
- [ ] Link the Phase 3 proposal and test commands.

Expected output: contributor can reproduce a local debug build from a clean checkout.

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
| P3-AC10 | Developer setup docs exist | Follow README on clean environment | Another contributor can reproduce build | Reproduction log |
| P3-AC11 | Changes are ready for review | Open PR | PR includes exact commands/results, limits, branch/commit and artifact metadata | GitHub PR |
| P3-AC12 | Task report is prepared | Update handoff | AI_HANDOFF distinguishes proposal, implementation, test, and device status | Updated handoff |

## 6. Test plan and commands

Run only after corresponding Gradle tasks exist. These are planned commands, not results already obtained.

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

## 8. Review checklist before opening implementation PR

- [x] Owner has approved applicationId/namespace `com.agasmus.quranfirst`; verify the exact value is applied consistently in project configuration.
- [x] Owner has approved Compose for the temporary shell only; final visual design remains open.
- [ ] Toolchain spike has a recorded result.
- [ ] Scope matches Phase 3 and no later-phase feature has slipped in.
- [ ] Tests are added and actual outputs inspected.
- [ ] Merged manifest has been reviewed.
- [ ] No tokens, signing keys, user data, raw audio, or build artifacts committed.
- [ ] README and technical evidence match actual files and versions.
- [ ] AI_HANDOFF shows accurate statuses and next task.
- [ ] PR is opened against main; do not merge without owner approval.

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

## 10. Implementation status and evidence — 17 December 2026

The following status supersedes the original planned-task checkboxes above where the source implementation has now been committed.

| Work item | Status | Evidence |
|---|---|---|
| P3-01 toolchain smoke | PASS | GitHub Actions run #50054654865 built the isolated Compose APK. |
| P3-02 one-module Android project | IMPLEMENTED | Gradle Kotlin DSL, pinned Version Catalog, Gradle 8.13 Wrapper and one `:app` module. |
| P3-03 launchable Compose shell | IMPLEMENTED | MainActivity, resource strings, single local counter interaction. |
| P3-04 minimal architecture | IMPLEMENTED | No unused DI, database, repositories or ViewModel. |
| P3-05 tests | PARTIAL | Two JVM unit tests passed. Two instrumented Compose UI tests are running on API36 emulator in run #50054797811. |
| P3-06 lint/privacy/dependencies | PARTIAL | `:app:lintDebug` passed; source manifest contains no declared permissions/service/query. Merged manifest audit remains pending. Dependencies are pinned in Version Catalog. |
| P3-07 developer setup | IMPLEMENTED | Root README includes prerequisites, toolchain versions, Windows/Unix commands and APK install steps. |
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

## 11. Implementation evidence update — 17 December 2026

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


## 12. Latest emulator UI verification — 17 December 2026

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
