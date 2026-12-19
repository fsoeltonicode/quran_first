# Phase 3 Technical Proposal — Android Project Foundation

**Status:** OWNER-APPROVED FOR PHASE 3 PLANNING — implementation and compatibility verification pending  
**Prepared:** 17 December 2026  
**Scope:** Phase 3 only. This change prepares documentation; it does not implement the Android application.

## 1. Executive summary

This proposal defines a small, reproducible, buildable, and testable native Android foundation for Quran First. It deliberately excludes app blocking, AccessibilityService, overlays, microphone capture, Audio Focus coordination, Tilawa runtime integration, Quran completion logic, and release signing. Those areas remain in their later POC phases.

### Phase 3 baseline (owner-approved direction; verification pending)

| Area | Proposed value | Status |
|---|---|---|
| Language | Kotlin | ACCEPTED by owner |
| Android Gradle Plugin | 8.13.2 | ACCEPTED FOR SMOKE TEST; sync/build still required |
| Gradle Wrapper | 8.13 | ACCEPTED FOR SMOKE TEST; compatible with AGP 8.13 |
| Kotlin Gradle Plugin | 2.3.10 | ACCEPTED FOR SMOKE TEST; documented compatibility covers Gradle 8.13 and AGP 8.13 |
| Compose compiler plugin | 2.3.10 | ACCEPTED FOR SMOKE TEST; align with Kotlin plugin |
| Runtime/build JDK | 17 | ACCEPTED; local JDK version still must be checked |
| Android Studio | Rabbit 3 stable or a newer stable release supporting the selected AGP | PROPOSED |
| compileSdk | 36 | ACCEPTED FOR PHASE 3 BASELINE; SDK installation and build still required |
| targetSdk | 36 | ACCEPTED FOR CURRENT BASELINE; recheck Google Play policy before release |
| minSdk | 24 | ACCEPTED AS POC CANDIDATE ONLY; API 24/25 device support is not verified |
| UI toolkit | Jetpack Compose for a temporary project shell | ACCEPTED BY OWNER for the temporary shell only; final visual design remains OPEN |
| Modules | One Android application module, named app | ACCEPTED for the initial foundation |
| Architecture | Small layered structure; UI/data separation; UDF | ACCEPTED as the initial architecture direction |
| Dependency injection | Manual constructor injection initially | ACCEPTED as the initial simple approach; reassess only if complexity requires it |
| Persistence | No persistence dependency in an empty shell; evaluate DataStore when settings are implemented | ACCEPTED; defer until a real feature needs it |
| App identity | `com.agasmus.quranfirst` for applicationId and namespace | ACCEPTED — selected by owner on 17 Dec 2026 |
| Tilawa dependency | Do not add to the Phase 3 shell | Later POC/integration phase |

The owner has accepted this baseline as the direction for Phase 3. The exact combination must still pass a real Gradle sync/build smoke test before any version is marked VERIFIED or used as a proven working setup.

## 2. Goals and non-goals

### Goals

1. Establish a reproducible Android Kotlin project and Gradle Wrapper.
2. Provide the smallest temporary UI that can launch and display a basic screen.
3. Add a maintainable starting package structure without premature modularization.
4. Make unit, Android instrumented, and Compose UI test tasks available.
5. Establish least-privilege manifest and build hygiene from the first commit.
6. Document developer setup, exact tool versions, build commands, and evidence.
7. Prepare clean boundaries for later Android platform, audio, and Tilawa work.

### Non-goals

- No AccessibilityService, overlay, package inventory scan, or app blocker.
- No QUERY_ALL_PACKAGES, RECORD_AUDIO, Notification Listener, or special access permission in the empty shell.
- No Tilawa SDK/model download, engine, microphone capture, audio processing, or telemetry.
- No Quran cursor, Ayah Completion Validator, Unlock Manager, timer, or production persistence.
- No final colors, logo, typography, illustrations, or product UI design.
- No CI/CD implementation; that is Phase 4.
- No release keystore, Play submission, production signing, or release artifact claim.

## 3. Toolchain compatibility assessment

Per 17 December 2026, the latest official release pages list Android Studio Rabbit 3 and Android Gradle Plugin (AGP) 9.5.0 as Stable. AGP 9.5.0 requires Gradle 9.6.0 and JDK 17, and supports up to API 37. Kotlin 2.5.0 was released on 2 December 2026; its published fully-supported compatibility table covers Gradle 8.14–9.8.1 and AGP 8.8.2–9.4.1, so it does not yet document full support for AGP 9.5.0. The newest published Android/Kotlin toolchain is therefore not automatically the lowest-risk tuple for this project.

The owner-approved first smoke-test tuple remains AGP 8.13.2 / Gradle 8.13 / KGP + Compose plugin 2.3.10 / JDK 17. It is not the newest tuple, but it is within the published compatibility ranges: AGP 8.13 requires Gradle 8.13 and JDK 17; KGP 2.3.10 lists Gradle 7.6.3–9.0 and AGP 8.2.2–9.0; Android Studio Rabbit 3 supports AGP through 9.5. Retain this already-approved candidate for the first smoke test rather than silently replacing it. A clean build is still required before it can be marked VERIFIED.

### Compatibility matrix

| Component / constraint | Proposed Phase 3 value | Evidence / compatibility | Verification state |
|---|---|---|---|
| Android Studio | Rabbit 3 stable (or newer stable when checked) | Android Studio compatibility table lists Rabbit 3 (2026.2.3) for AGP 7.1–9.5; AGP 8.13 is within range | DOCUMENTED; local IDE not checked |
| AGP | 8.13.2 | AGP 8.13 release notes show Gradle 8.13, JDK 17, and maximum API 36.1; 8.13.2 includes R8 Kotlin 2.3 support | OWNER-APPROVED CANDIDATE; smoke build required |
| Gradle | 8.13 | Minimum/default for AGP 8.13 | OWNER-APPROVED CANDIDATE; wrapper not created and smoke build required |
| Kotlin Gradle Plugin | 2.3.10 | Kotlin compatibility table lists KGP 2.3.10 as fully compatible with Gradle 7.6.3–9.0 and AGP 8.2.2–9.0, covering proposed 8.13 / 8.13.2 | OWNER-APPROVED CANDIDATE; smoke build required |
| Compose compiler plugin | 2.3.10 | Use the Kotlin Compose compiler Gradle plugin aligned with the Kotlin version; verify in build | OWNER-APPROVED CANDIDATE; not tested |
| JDK | 17 | AGP 8.13 compatibility table requires/defaults to JDK 17 | DOCUMENTED; local JDK not checked |
| compileSdk | 36 | AGP 8.13 supports API 36.1; Tilawa v2.4.0 example compiles with API 36 | OWNER-APPROVED BASELINE; SDK installation/build required |
| targetSdk | 36 | Google Play requires API 36 or higher for new apps and updates submitted from 31 Aug 2026 (ordinary phone apps) | OWNER-APPROVED CURRENT BASELINE; recheck before release |
| minSdk | 24 | Tilawa Android SDK v2.4.0 sets minSdk 24 due to ONNX Runtime Android floor; API 24/25 still require device validation | POC-ONLY |
| Java source/target | 17 | Matches pinned Tilawa Android SDK/example and AGP requirement | PROPOSED |
| Tilawa Android SDK | 2.4.0 | Upstream labels native Android SDK Experimental; v2.4.0 module has compileSdk 36, minSdk 24, Java 17 | Later POC; not included in shell |
| Application ID / namespace | `com.agasmus.quranfirst` | Selected by owner; use consistently for applicationId and namespace. Changing applicationId after publication means a different Play app | ACCEPTED; implementation must apply consistently |

### Why AGP 8.13.2 remains the first smoke-test candidate instead of immediately moving to AGP 9.5.0

- The pinned Tilawa v2.4.0 Android library build and its example use the AGP 8.13 generation and compileSdk 36.
- AGP 8.13 requires Gradle 8.13 and JDK 17, and supports API 36.1.
- KGP 2.3.10 is listed by Kotlin as fully compatible with Gradle 8.13 and AGP 8.13.
- Android Studio Rabbit 3 is Stable and supports AGP versions through 9.5, so AGP 8.13 is within the IDE's published range.
- AGP 9.5.0 is also Stable, but it requires Gradle 9.6.0. Although Kotlin 2.5.0 is the latest stable Kotlin release, the current Kotlin compatibility table lists full AGP support only through 9.4.1. The exact AGP 9.5.0 + Kotlin 2.5.0 tuple is therefore not yet established as fully supported by that table.
- The previously approved AGP 8.13.2 / Gradle 8.13 / KGP 2.3.10 tuple has direct overlap across the published AGP, Gradle, Kotlin, and Android Studio support ranges. It also matches the AGP generation used by the pinned Tilawa v2.4.0 Android build example, which will matter in a later phase.

This is a conservative, evidence-based first-test choice, not a claim that AGP 9.5.0 is defective or unsuitable. Reassess the newer stable tuple when Kotlin's fully-supported table includes AGP 9.5 or a project requirement justifies a separate compatibility spike.

## 4. Android SDK strategy

Keep the three SDK values conceptually separate:

- minSdk 24: smallest installable OS candidate driven by the pinned Tilawa Android SDK dependency floor. It does not prove that all Quran First behavior works on API 24/25.
- targetSdk 36: Android behavior target and current Google Play submission baseline for new apps/updates as of this proposal date.
- compileSdk 36: APIs available at compile time; it does not determine the minimum install OS.

API 24/25 must remain a POC-only support claim. Later POC/device phases must validate core behavior and raise minSdk if the safe feature set cannot be supported.

## 5. Proposed architecture and source layout

Use one application module initially. Separate responsibilities by Kotlin package, and create packages as real code appears rather than adding empty placeholder classes.

    app/
      src/
        main/
          java/com/agasmus/quranfirst/
            MainActivity.kt
            ui/
              app/
              screens/
              theme/       (temporary defaults only)
            data/           (repositories and local sources when needed)
            domain/         (business rules when they exist)
            platform/       (Android-specific adapters)
            tilawa/         (adapter only in a later Tilawa phase)
          res/
          AndroidManifest.xml
        test/               (local JVM unit tests)
        androidTest/        (Android/Compose instrumented tests)
    gradle/
      libs.versions.toml
      wrapper/
    build.gradle.kts
    settings.gradle.kts
    gradle.properties
    gradlew
    gradlew.bat

### Architecture rules for the shell

- One visible Activity; use Compose for the temporary shell, as approved by the owner. This does not approve the final visual design.
- Keep UI state in screen-level state holders/ViewModels only where needed. Expose immutable StateFlow UI state and collect it lifecycle-aware (for Compose, collectAsStateWithLifecycle).
- Follow unidirectional data flow: UI actions go to state holders; state flows back to UI.
- Keep platform APIs and Android Context out of reusable business logic/ViewModels.
- Add a repository when there is an actual data source; do not add empty repositories.
- Add a domain/use-case layer only when logic is reused or complexity justifies it.
- Use constructor injection/manual wiring initially. Evaluate Hilt only if screen/navigation/WorkManager/dependency graph complexity justifies the additional build surface.
- Add DataStore when settings are implemented; do not add a database or persistence layer to an otherwise empty shell.
- Keep app architecture separate from product visual design. Compose is approved as the temporary implementation toolkit only, not as approval of colors, branding, layout, or final visual style.

## 6. Gradle and repository conventions

1. Use Kotlin DSL (.gradle.kts) consistently.
2. Centralize plugin and dependency versions in gradle/libs.versions.toml; use fixed versions, never dynamic selectors such as 9.+.
3. Keep root build.gradle.kts declarative and minimal. Avoid custom build logic/tasks until a real need appears.
4. Pin Gradle Wrapper distribution URL. Add distributionSha256Sum using the official checksum for the exact selected distribution; do not guess or copy a checksum from another release.
5. Keep local.properties out of version control. Do not commit local SDK paths, credentials, signing keys, or build outputs.
6. Use google() and mavenCentral() as required repositories; avoid adding repositories for unused libraries.
7. Set namespace and applicationId to the owner-approved `com.agasmus.quranfirst`; keep them aligned initially unless a documented reason says otherwise.
8. Configure Java/Kotlin bytecode target consistently at 17.
9. Keep debug and release build types; no product flavors until a real distribution variant is required.
10. Set AndroidJUnitRunner and keep local tests in src/test, device tests in src/androidTest.

## 7. Dependencies: minimal initial set

Exact AndroidX stable versions must be rechecked when the implementation PR is prepared and then pinned in Version Catalog.

| Purpose | Proposed dependency family | Phase 3 use |
|---|---|---|
| Kotlin/Android/Compose plugins | AGP 8.13.2, KGP + Compose plugin 2.3.10 | Required |
| Compose UI | Compose BOM + foundation/material3/ui | Required for the approved Compose temporary shell |
| Activity integration | androidx.activity:activity-compose | Required for Compose Activity |
| Lifecycle state collection | androidx.lifecycle:lifecycle-runtime-compose | Required if collecting StateFlow in Compose |
| ViewModel | androidx.lifecycle:lifecycle-viewmodel-compose | Add only if shell uses a ViewModel |
| Local unit test | JUnit 4 or current Android-recommended test baseline | Required |
| Android instrumented test | AndroidX Test runner/rules | Required |
| Compose UI test | Compose UI test JUnit artifact + debug test manifest | Required for the approved Compose shell |
| Persistence | DataStore Preferences | Defer until settings need persistence |
| Dependency injection | Hilt/Koin | Defer; manual constructor injection first |
| Tilawa | dev.tilawa:tilawa-android:2.4.0 | Not included in Phase 3 shell |

No dependency version should be added based only on this proposal; the implementation task must verify and pin exact current AndroidX versions before use.

## 8. Manifest and privacy baseline

The Phase 3 shell should have no sensitive or special permissions.

Do not declare these in the empty shell:

- RECORD_AUDIO
- BIND_ACCESSIBILITY_SERVICE / AccessibilityService configuration
- QUERY_ALL_PACKAGES
- POST_NOTIFICATIONS
- Notification Listener service access
- SYSTEM_ALERT_WINDOW
- microphone foreground-service permissions/types

Add each permission only in the feature POC that needs it, with a documented technical rationale, scoped access, user disclosure/consent where required, and a test plan.

Never set isAccessibilityTool=true for Quran First. The app is a self-control tool, not a disability accessibility tool. Play eligibility for the planned AccessibilityService use remains unresolved and is a later release/policy gate.

## 9. Test and quality plan

### Automated tests available at the end of Phase 3

| ID | Test | Expected result |
|---|---|---|
| P3-T01 | Gradle project configuration/sync | Wrapper and plugin resolution succeed with pinned versions |
| P3-T02 | Debug assemble | :app:assembleDebug completes |
| P3-T03 | Unit tests | :app:testDebugUnitTest completes; at least one meaningful test exists |
| P3-T04 | Android lint | :app:lintDebug completes without unresolved errors; warnings are reviewed/documented |
| P3-T05 | Instrumented smoke test | :app:connectedDebugAndroidTest launches an app test on an available emulator/device |
| P3-T06 | Compose UI test | Basic screen content and a user action are asserted through Compose semantics |
| P3-T07 | Manifest permission review | No sensitive/special permission is present in the Phase 3 shell |
| P3-T08 | Dependency/version audit | No dynamic versions, unexpected repositories, or unreviewed dependencies |
| P3-T09 | Clean build from documented setup | A clean checkout can build using the Wrapper and documented JDK/SDK prerequisites |

### Manual checks

- Install the debug APK on an agreed baseline emulator/device.
- Launch, background, return, close, and relaunch without crash.
- Confirm the temporary screen is readable and navigable; visual design is not being approved.
- Confirm no permission prompt appears in the empty shell.
- Record device model, Android version/API, APK version, commit SHA, and actual result.

Physical-device audio, overlay, OEM lifecycle, Accessibility, and Tilawa performance are not Phase 3 verification targets.

### Required reporting

For every command report PASS / FAIL / BLOCKED / NOT RUN. Attach logs or test reports when available. Do not call a build/test passed unless the command was executed and its output inspected. Physical-device audio, overlay, OEM lifecycle, Accessibility, and Tilawa performance are not Phase 3 verification targets.

## 10. Phase 3 acceptance criteria

Phase 3 can be proposed as complete only when all applicable criteria are evidenced:

- [x] Owner-approved application ID and namespace `com.agasmus.quranfirst` are recorded; implementation must use this exact value consistently.
- [x] Owner approved Compose for the temporary shell; final visual design remains OPEN.
- [ ] Android Studio/AGP/Gradle/Kotlin/JDK/SDK combination is pinned and a clean Gradle sync/build succeeds.
- [ ] The project contains one minimal native Android application module and a launchable Activity.
- [ ] Temporary UI launches and basic navigation/state is testable.
- [ ] :app:assembleDebug, :app:testDebugUnitTest, and :app:lintDebug pass.
- [ ] Instrumented smoke test passes on an available emulator/device, or is explicitly BLOCKED with environment reason and follow-up.
- [ ] Debug APK installs and launches on the agreed baseline device; device/API details are recorded.
- [ ] No unnecessary sensitive/special permissions are declared.
- [ ] Wrapper, Version Catalog, developer setup README, and local-file ignore rules are documented.
- [ ] No final visual style, Accessibility implementation, Tilawa integration, audio behavior, or blocker is represented as finished.
- [ ] Branch/PR includes file list, exact commands/results, risks, and any QA artifact SHA-256.
- [ ] AI_HANDOFF and technical evidence are updated.

## 11. Decisions and approvals still required

1. Application ID / namespace: ACCEPTED — `com.agasmus.quranfirst`, selected by the owner on 17 December 2026. Use this exact value for applicationId and namespace. Android cautions that changing applicationId after publication creates a different Play app.
2. Temporary UI toolkit: ACCEPTED — Compose is approved for the temporary shell only. Final visual design, branding, colors, and layout remain OPEN.
3. Toolchain candidate: ACCEPTED for the first compatibility smoke test — AGP 8.13.2 / Gradle 8.13 / KGP + Compose plugin 2.3.10 / JDK 17. This is approval to test the combination, not proof that it works; mark VERIFIED only after a clean build.
4. minSdk: ACCEPTED as API 24 POC candidate only; no promise of API 24/25 device compatibility until the complete POC passes.
5. targetSdk: ACCEPTED as API 36 for the current Phase 3 baseline; recheck Play policy before each release.
6. Visual design: remains OPEN and explicitly outside this phase.

## 12. Risks and mitigations

| Risk | Impact | Mitigation |
|---|---|---|
| Toolchain/IDE mismatch | Sync or build failure | Prefer AGP 8.13 generation aligned with pinned Tilawa example; smoke-test with stable Android Studio; record exact versions |
| Application ID inconsistency or accidental change | App identity/store migration risk | Use `com.agasmus.quranfirst` consistently for applicationId and namespace; do not change applicationId after publication |
| Treating minSdk as compatibility proof | Older devices may fail at runtime | Keep POC-only; test API 24/25 and raise minimum if required |
| Excessive architecture/dependencies | More maintenance and build risk | Single module, package separation, minimal plugins and libraries |
| Premature sensitive permissions | Privacy, policy and user-trust risk | Empty shell requests no sensitive/special permissions |
| Compose interpreted as final design | Unapproved product design | Compose is approved only for the temporary shell; final visual design remains OPEN |
| Google Play policy restrictions | Distribution path may be blocked | Separate later policy gate; no claim of acceptance |

## 13. Primary sources

Checked on 17 December 2026 unless otherwise stated. These sources establish documented behavior/configuration; they do not prove Quran First has built or tested anything.

### Android / AGP / Android Studio
- AGP 8.13 release notes and compatibility: https://developer.android.com/build/releases/agp-8-13-0-release-notes
- AGP 9.5.0 release notes and compatibility (current stable as checked 17 Dec 2026): https://developer.android.com/build/releases/agp-9-5-0-release-notes
- AGP API reference: https://developer.android.com/reference/tools/gradle-api
- Android Studio / AGP compatibility matrix: https://developer.android.com/build/releases/about-agp
- Android Studio releases: https://developer.android.com/studio/releases
- Android build structure: https://developer.android.com/build/android-build-structure
- Configure Android build: https://developer.android.com/build
- Application ID and namespace: https://developer.android.com/build/configure-app-module

### Kotlin / Gradle
- Kotlin Gradle compatibility table: https://kotlinlang.org/docs/gradle-configure-project.html
- Kotlin release history (Kotlin 2.5.0 released 2 Dec 2026): https://kotlinlang.org/releases.html
- Kotlin Compose compiler Gradle plugin: https://kotlinlang.org/docs/compose-compiler-migration-guide.html
- Gradle Wrapper/security best practices: https://docs.gradle.org/current/userguide/best_practices_security.html
- Gradle dependency verification: https://docs.gradle.org/current/userguide/dependency_verification.html

### Android architecture / UI / testing
- Android architecture recommendations: https://developer.android.com/topic/architecture/recommendations
- Android app architecture: https://developer.android.com/topic/architecture
- Jetpack Compose: https://developer.android.com/compose
- Compose UI testing: https://developer.android.com/develop/ui/compose/testing
- Android instrumented tests: https://developer.android.com/training/testing/instrumented-tests
- Android local tests: https://developer.android.com/training/testing/local-tests

### Platform privacy / Play policy
- Package visibility: https://developer.android.com/training/package-visibility
- Declare package visibility needs: https://developer.android.com/training/package-visibility/declaring
- Foreground service / while-in-use restrictions: https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
- Google Play target API requirements: https://developer.android.com/google/play/requirements/target-sdk
- Google Play AccessibilityService policy: https://support.google.com/googleplay/android-developer/answer/10964491

### Tilawa pinned upstream
- Tilawa Android SDK README at v2.4.0: https://github.com/yazinsai/tilawa/blob/v2.4.0/packages/tilawa-android/README.md
- Tilawa Android library build at v2.4.0: https://github.com/yazinsai/tilawa/blob/v2.4.0/packages/tilawa-android/tilawa/build.gradle.kts
- Tilawa Android example build at v2.4.0: https://github.com/yazinsai/tilawa/blob/v2.4.0/packages/tilawa-android/example/build.gradle.kts
- Tilawa v3 model registry at v2.4.0: https://github.com/yazinsai/tilawa/blob/v2.4.0/packages/tilawa-core/src/models-v3.json

---

**Proposal status:** OWNER-APPROVED FOR PHASE 3 PLANNING. Implementation may proceed in a separate feature branch under the approved scope. Toolchain smoke build and all implementation tests remain pending; no build/device compatibility is claimed.
