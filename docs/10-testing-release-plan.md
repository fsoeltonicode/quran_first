# Testing & Release Plan

**Status:** Initial draft for product-owner review  
**Product:** Quran First  
**Platform direction:** Android-first  
**Document date:** 27 December 2026  
**Parent documents:** [Product Vision](01-product-vision.md) · [User Flow](02-user-flow.md) · [Product Requirements](03-product-requirements.md) · [Android-First Platform Assessment](04-android-first-platform-assessment.md) · [Technical Architecture](05-technical-architecture.md) · [Quran Data & Progress Specification](06-quran-data-progress-specification.md) · [AI Recitation Verification Specification](07-ai-recitation-verification-specification.md) · [UI/UX Specification](08-ui-ux-specification.md) · [Data & Privacy Specification](09-data-privacy-specification.md)

## 1. Purpose

This document defines the verification strategy, test levels, test environments, critical scenarios, release gates, rollout approach, and post-release quality process for Quran First.

It is a release-planning specification, not evidence that the current product already passes these tests. Test execution, results, defect evidence, model validation reports, device coverage, and formal release approval must be recorded separately for each release candidate.

The primary purpose of testing is to protect the user's Quran activity, privacy, progress integrity, and control over their own Android device. A visually successful flow is not sufficient if the app has incorrectly qualified a recitation, released access without confirmation, lost progress, or exposed private data.

## 2. Product-specific quality principles

The following principles are mandatory across all test levels:

1. **Never grant temporary access on uncertainty.** Only a valid, qualified result may initiate the access-release flow. An uncertain, cancelled, incomplete, unavailable, or technical-failure result must not grant temporary access or advance verified progress.
2. **Keep verification and focus state separate.** A qualified Quran activity does not prove that access has been released.
3. **Enforce the timer invariant.** If a selected app is foregrounded and an overlay was confirmed visible during the current pending-focus session, the controller confirms its removal and documented best-available app-state checks. If a selected app is foregrounded but no overlay was ever confirmed visible during that pending-focus session, the timer remains inactive and focus status is limited/unknown. If no selected app is foregrounded, the controller confirms no overlay is attached or scheduled to cover a selected app and that required focus capabilities remain ready. These are app-level signals, not an Android attestation of every possible target-app interaction.
4. **Tell the truth about Android behavior.** A permission grant or overlay request is not proof that an app is covered. The app must display pending, failed, limited, or unknown states honestly.
5. **Treat Blocking Overlay as best-effort.** Test expected supported paths and known limitations. Do not test or advertise it as an unbypassable device lock.
6. **Protect recitation audio.** Capture and inference must remain on-device. Test the exact release build and all bundled libraries for unexpected network transmission.
7. **Preserve Quran reference integrity.** Every result must be evaluated against the selected authorized edition and canonical passage reference.
8. **Keep tilawah and memorization independent.** Their continuation positions, records, and progress must not overwrite one another.
9. **Do not turn technical errors into Quran errors.** Poor audio, unavailable model, missing reference data, or interrupted capture must be reported as technical or uncertain outcomes.
10. **No release by assumption.** Open licensing, policy, platform-feasibility, and AI-validation gates remain release blockers until supported by evidence.

## 3. Test strategy and levels

### 3.1 Static checks and build validation

Run automated checks for every change submitted to the main development branch:

- compile all supported build variants;
- run formatter, lint, and static analysis;
- detect dependency and known vulnerability updates;
- inspect Android manifest permissions, exported components, and package-visibility declarations;
- validate resource, localization, and content-package integrity;
- verify dependency, model, font, and asset license inventories;
- scan for embedded secrets and signing material;
- validate database schema migrations and version compatibility; and
- ensure release builds do not contain debug-only controls, test bypasses, or verbose sensitive logs.

A failed mandatory static check blocks merge or release-candidate creation.

### 3.2 Unit tests

Unit tests should focus on deterministic business logic that can be tested without launching Android components.

Required areas:

- focus-session state machine and allowed transitions;
- timer start, expiry, persistence, and recovery calculations;
- qualification decision mapping;
- mapping of verifier outcomes to application actions;
- the rule that uncertain, cancelled, and technical-failure outcomes cannot grant temporary access;
- passage identity and surah/ayah range validation;
- edition identity and page-to-ayah mapping validation;
- independent tilawah and memorization continuation cursors;
- activity-attempt versus qualified-completion accounting;
- daily and weekly report aggregation and timezone boundaries;
- repository validation and corruption handling;
- consent/disclosure version state; and
- retention and cleanup rules for temporary audio.

Use deterministic clocks, fake repositories, and platform test doubles where appropriate. Tests must cover both normal transitions and invalid or out-of-order events.

### 3.3 Component and integration tests

Test boundaries between the major architecture components:

- presentation and application orchestration;
- focus controller and Android platform adapters;
- Quran activity controller and local verifier;
- verifier and edition-specific Quran reference data;
- progress/history repositories and local storage;
- privacy controls and storage deletion;
- model packaging and local runtime; and
- app lifecycle events and persisted focus-session recovery.

Use controlled test doubles for unreliable Android APIs during deterministic logic tests, then run separate device tests against the real Android APIs. A mocked overlay success must never be treated as proof of real-device feasibility.

### 3.4 Instrumented, UI, and end-to-end tests

Run tests on Android emulators and physical devices. Instrumented tests should cover Android-dependent behavior, permission handoffs, database integration, and critical UI flows. UI automation should cover the most important user journeys and regressions.

Critical end-to-end paths include:

1. first launch → explanation → capability setup → app selection → duration selection → Beranda;
2. Beranda → Tilawah → passage selection → recording → verification;
3. Beranda → Hafalan → passage selection → recording → verification;
4. qualified result → applicable access-release condition established (foreground selected app with overlay confirmed visible then removed; foreground selected app with no overlay ever confirmed visible → timer remains inactive; or no selected app foregrounded with no overlay attached/scheduled and required capabilities ready) → timer start only for valid release paths;
5. timer expiry → re-lock request → overlay status reconciliation;
6. permission revoked → recovery explanation → return from Android Settings → refreshed capability state;
7. app process killed or device restarted → persisted session recovery;
8. activity completed → history record → independent progress update; and
9. local data deletion → confirmation → deleted data no longer present in app storage.

### 3.5 Manual exploratory testing

Manual testing is mandatory for behaviors that are difficult to simulate reliably, especially OEM-specific background restrictions, overlays, permission settings, microphone interruptions, and Android navigation.

Testers must record:

- device manufacturer/model and Android version;
- app build/version and test configuration;
- exact reproduction steps;
- expected and actual behavior;
- screenshots or screen recordings where safe;
- relevant non-sensitive logs;
- whether the issue is reproducible; and
- severity and release impact.

Do not include raw Quran audio, transcripts, user-identifying information, or unrelated app content in defect reports.

## 4. Test environments and device matrix

### 4.1 Android versions

- The minimum supported Android version is still an open product/engineering decision. Once approved, test the minimum supported version, representative intermediate versions, and the latest stable Android version available for the release.
- Test the current target API behavior, including permission prompts, background execution, edge-to-edge layout, system bars, and overlay restrictions.
- Re-test against the latest stable Android release before every major release.
- Use an emulator matrix for repeatable OS/API and screen-size coverage, but do not use emulators as the sole evidence for overlay or OEM background behavior.

### 4.2 Physical devices

The physical-device matrix should represent the actual intended audience and common Android implementations in the initial Indonesian market.

Proposed device families include:

- Samsung Galaxy devices;
- Xiaomi and Redmi devices;
- OPPO devices;
- vivo devices;
- realme devices; and
- a reference Android device such as Google Pixel where available.

For the first representative matrix, include lower-memory, mid-range, and higher-performance hardware; different screen sizes; and more than one manufacturer. The exact models and minimum hardware profile remain open until the model and rendering pipeline are selected.

Do not claim broad Android compatibility from a single manufacturer's test result.

### 4.3 Environment conditions

Test at minimum under:

- clean install and upgrade from the previous supported build;
- first launch and returning-user flows;
- microphone and special-access permissions granted, denied, revoked, and restored;
- gesture navigation and three-button navigation;
- light and dark theme if both are shipped;
- system font scaling and TalkBack;
- portrait and supported larger-window layouts;
- low storage and constrained memory;
- battery saver and OEM background restrictions;
- network unavailable, intermittent, and restored;
- audio focus interruption, phone call, notification, Bluetooth routing, and microphone unavailable;
- process death, force-stop, device reboot, and app update; and
- system clock/timezone changes relevant to persisted deadlines and reports.

## 5. Functional test coverage

### 5.1 Onboarding, permissions, and app selection

Verify that:

- the user understands the purpose and limitations of Blocking Overlay before granting special access;
- only capabilities required by the validated implementation are requested;
- the microphone permission is requested when a recording feature is started, not as an unexplained first-launch request;
- every permission explanation names the feature it enables;
- returning from Android Settings refreshes capability status;
- a denied or revoked permission is shown as unavailable or requiring action;
- setup completion is distinct from focus-control readiness;
- only eligible apps are displayed under the approved package-visibility approach;
- the user can select, deselect, and review their chosen apps;
- selected count and empty/unavailable states are correct; and
- unsupported apps are not represented as successfully protected.

### 5.2 Blocking Overlay and foreground detection

Test the approved Android prototype and production implementation separately.

Required scenarios:

1. selected app opened from its launcher icon;
2. selected app opened through Recents;
3. selected app opened through a notification that launches its activity;
4. selected app already in the foreground when the focus deadline expires;
5. selected app opened after the deadline when none was foregrounded at expiry;
6. switching between selected and non-selected apps;
7. switching back to Quran First while an overlay is pending;
8. permission revoked while a focus session is pending;
9. overlay display requested but not confirmed;
10. overlay hide requested but not confirmed;
11. Android process recreation or device reboot during a focus session;
12. manufacturer-specific background restriction or delayed foreground observation;
13. keyboard, notification shade, system bars, Home, Back, and Overview behavior; and
14. force-stop, uninstall, and Android Settings access.

Acceptance requirements:

- Covered app controls do not receive touch input through the active blocking area.
- Android system navigation and protected system UI remain usable.
- The overlay does not claim success until visibility is confirmed.
- The overlay does not collect or inspect the covered app's screen content.
- The app communicates known bypasses and platform limitations honestly.
- It does not prevent permission revocation, force-stop, or uninstall.
- An unsupported path is recorded as a limitation or failure, not hidden as a successful block.

Direct notification actions that do not open the selected app, critical system UI, permission revocation, force-stop, and manufacturer behavior are known limits. Tests must document observed behavior without promising complete interception.

### 5.3 Temporary access and timer invariant

This is a critical release area.

Verify that:

- a non-qualified, uncertain, cancelled, or technical-failure outcome never starts an access timer;
- a qualified result first enters the access-release transition;
- an overlay-hide request alone does not start the timer;
- if a selected app is foregrounded and an overlay was confirmed visible during the current pending-focus session, the timer begins only after its removal and documented best-available foreground/window checks pass;
- if a selected app is foregrounded but no overlay was ever confirmed visible during that pending-focus session, the timer remains inactive and focus status is limited/unknown;
- if no selected app is foregrounded, the timer begins only after the controller confirms that no overlay is attached or scheduled to cover a selected app while temporary access is active;
- the app does not claim Android has authoritatively verified every interaction with another app;
- the exact persisted deadline is used after navigation away and return;
- the countdown is not restarted by process recreation;
- expiry triggers a re-lock attempt and an honest pending/confirmed/failed/unknown state;
- an already-open selected app is handled according to the approved foreground-detection behavior;
- no selected app open at expiry results in an attempt at the next detected opening;
- clock and timezone changes do not silently create extra access time or corrupt daily/weekly reporting; and
- repeated or duplicated verifier callbacks cannot create multiple access grants or duplicate progress records;
- process death or a crash between overlay show/hide, persistence, and timer-state updates cannot create an unintended extra access grant, extend a deadline, or leave a stale overlay attached.

The technical clock strategy must be selected during implementation. Tests must cover both normal elapsed time and recovery after process death or reboot.

### 5.4 Quran passage selection and content integrity

Verify:

- every surah and ayah can be resolved against the active authorized content package;
- invalid, reversed, zero, or out-of-range ayah ranges are rejected;
- page selection is enabled only when an authorized and verified MSI Usmani page map is installed;
- page boundaries resolve to the expected canonical surah/ayah references;
- a missing or mismatched page map disables page selection without substituting another edition;
- the optional ordered journey resumes from its saved cursor;
- manual passage selection remains available and is not blocked by the ordered journey;
- tilawah and memorization retain separate continuation positions;
- passage selection and result records retain the exact edition/version; and
- text encoding, Arabic shaping, diacritics, verse markers, and right-to-left rendering are checked against approved reference samples.

A page-map or content mismatch is a release-blocking content-integrity defect.

### 5.5 Recording and verification outcomes

For each activity type, test:

- explicit start and stop;
- microphone unavailable or denied;
- silence, clipping, background noise, and unusable audio;
- audio interruption and lifecycle termination;
- local model absent, corrupted, incompatible, or out of memory;
- reference passage unavailable or wrong edition;
- complete recitation, incomplete recitation, wrong passage, repeated section, skipped section, and supported recitation variants;
- uncertain model result;
- not-qualified result;
- technical failure;
- cancellation; and
- successful qualified result.

Expected behavior:

- each outcome is preserved as the correct outcome category;
- only a qualified result advances verified progress;
- uncertain, cancelled, and technical-failure results do not grant temporary app access;
- poor audio is not labelled as a Quran-recitation error;
- the verifier cannot directly change focus state;
- local processing is explicit to the user; and
- no upload or cloud fallback occurs when local inference is unavailable.

### 5.6 Progress, history, and reporting

Verify:

- attempts and qualified completions are counted separately;
- only qualified completion records advance verified progress;
- daily and weekly totals use the approved local date/timezone rules;
- week boundaries are consistent and tested at year boundaries;
- duplicate callbacks or retry submissions do not duplicate completion records;
- tilawah and memorization reports remain separate;
- history links to the correct canonical passage and content version;
- deleted records no longer appear in derived summaries according to the approved deletion policy; and
- a database migration preserves valid progress and continuation state.

## 6. AI verification validation plan

AI verification is a dedicated high-risk validation workstream. Passing general application tests does not validate the verifier.

### 6.1 Dataset governance and ground truth

Before testing a candidate model:

- obtain documented rights and consent for every audio dataset and reference asset used;
- document recitation style, expected Hafs 'an 'Asim coverage, recording conditions, and source provenance;
- define expert review and adjudication for ground truth;
- include adult speakers representative of the intended user population and realistic device microphones and environments;
- include accepted recitation and stopping variations only where the evaluation policy has explicitly defined them;
- maintain a held-out test set that is not used for model tuning;
- split training, validation, and test data by speaker and, where practical, recording session to reduce leakage;
- protect test audio as sensitive material and limit access to authorized evaluators; and
- define secure deletion or retention of evaluation recordings separately from end-user audio retention.

Do not scrape, reuse, redistribute, or put recordings into a paid model pipeline unless the applicable rights are documented.

### 6.2 Evaluation dimensions

The model evaluation report must include, where supported by the candidate's architecture:

- passage/sequence match accuracy;
- word or character error rate where meaningful;
- phoneme-level error or confusion analysis where a validated phoneme reference exists;
- completion and boundary detection;
- false-qualified and false-not-qualified outcomes;
- uncertainty and technical-failure behavior;
- robustness across speaker, microphone, distance, room, noise, and speaking pace;
- consistency across tilawah and memorization task modes;
- inference latency, peak memory, model size, battery use, and thermal behavior on representative phones; and
- the effect of model/runtime quantization on the evaluation results.

Raw ASR accuracy alone is not proof that the product can reliably assess pronunciation, tajwid, or every accepted recitation variant.

### 6.3 Qualification and false-release safeguards

Before production, the product owner and qualified Quran reviewers must approve:

- the task-specific qualification policy;
- the accepted variants and boundary/waqf rules;
- the minimum evidence required for a qualified result;
- the uncertainty policy;
- the model-specific thresholds and their validation evidence; and
- the known limitations communicated to users.

The release candidate must have no observed false-qualified result in the approved critical challenge set, and all observed false-qualified cases must be investigated. The size and composition of the challenge set, statistical confidence, acceptable false-release risk, and numerical production thresholds must be set before the final validation run; they must not be invented after seeing the results.

If a candidate cannot meet the approved validation threshold, keep automatic qualification and app unlocking disabled or defer the feature. Do not compensate for weak model performance by loosening the rules without expert and product approval.

### 6.4 Model and runtime release checks

For the exact model/runtime versions included in the release:

- verify commercial-use and redistribution rights for weights, code, runtime, tokenizer, and all associated assets;
- pin the exact model and runtime artifacts and record checksums;
- verify offline inference after approved assets are installed;
- inspect the production binary and runtime for telemetry or hidden network requests;
- test memory and latency on the lowest supported hardware profile;
- test model loading, corruption recovery, and insufficient-storage behavior; and
- record the model limitations and approval evidence.

A runtime license does not clear model weights or training datasets. A candidate listed in Document 7 is not automatically approved for production.

## 7. Privacy, security, and data-integrity testing

The release candidate must be tested against Document 9.

### 7.1 Network and audio privacy

- Capture network traffic during first launch, setup, recording, inference, timer operation, and error handling.
- Confirm no audio, transcript, phoneme sequence, embedding, verification result, progress record, or selected-app list leaves the device.
- Repeat the test with every bundled model/runtime/SDK active.
- Test local verification with the network disabled after required content/model assets are installed.
- Verify model/content downloads do not include unnecessary user identifiers or activity data.
- Inspect production logs and crash artifacts for sensitive fields.
- Verify temporary audio buffers/files are cleaned after success, failure, cancellation, process death, and restart.
- Verify audio is not placed in shared storage or included in backup/transfer paths.

### 7.2 Storage and deletion

- Verify confidential user data remains in app-private storage.
- Verify the chosen encryption and Android Keystore integration under normal operation, app update, device lock changes, and key invalidation.
- Test database corruption and migration recovery without fabricating zero progress or false completion.
- Test delete-history and reset flows after their rules are approved.
- Verify deleted records are not present in remaining logs, caches, exported files, or configured backup locations.
- Verify app uninstall and reinstall behavior matches the published privacy and backup policy.

### 7.3 Security checks

- Review Android manifest permissions and every exported component.
- Test intent and deep-link input validation.
- Review local database and temporary-file access boundaries.
- Run dependency vulnerability and license scans.
- Review authentication and authorization only if an account/backend is added in a separately approved scope.
- Perform a security review of the release build and remediate all blocker/critical findings.
- Document any accepted residual risk with owner, rationale, and expiry/review date.

No security test should require bypassing Android system protections or exploiting unrelated third-party apps.

## 8. UX, accessibility, and compatibility testing

Verify that:

- all core flows are understandable in Indonesian;
- Arabic Quran text renders correctly with diacritics and right-to-left direction;
- Indonesian and Arabic mixed strings have correct reading order;
- TalkBack can identify controls and report meaningful states;
- focus order is logical and not trapped by decorative surfaces;
- touch targets meet Android accessibility guidance;
- text scaling does not clip key controls or Arabic content;
- contrast remains sufficient on gradient and glassmorphism surfaces;
- system gesture areas and keyboard insets do not hide tappable controls;
- animations remain smooth on representative low- and mid-range devices;
- system reduced-motion settings are respected where supported;
- dark and light themes are tested if both are released; and
- glass blur and gradient effects degrade gracefully when performance is constrained.

The modern visual direction must never compromise Quran text readability, interaction clarity, or accessibility.

## 9. Performance, stability, and resource testing

Measure and record:

- cold and warm startup;
- navigation responsiveness;
- first model load and subsequent model loads;
- verification latency by passage length and device tier;
- peak memory during inference;
- database read/write latency;
- UI frame performance during animation and passage rendering;
- battery and thermal impact during repeated sessions;
- background/foreground recovery;
- crash and application-not-responding behavior; and
- behavior under low storage and memory pressure.

Set explicit performance budgets after the first working prototype has been profiled on the lowest supported device. Do not choose numerical model latency, memory, battery, or startup limits without evidence from the actual implementation and target hardware.

Any sustained freeze, crash, ANR, data loss, uncontrolled battery drain, or resource use that makes the core activity unusable is a release blocker.

## 10. Defect severity and release decision

Use the following severity levels:

| Severity | Meaning | Release rule |
|---|---|---|
| Blocker / P0 | Unauthorized temporary access, false access grant, raw audio leakage, corrupted Quran reference, data loss, or core app unusable | Must be fixed; no release. |
| Critical / P1 | Major flow fails, timer invariant violated, progress integrity broken, serious security/privacy defect, or widespread crash | Must be fixed; no release. |
| Major / P2 | Important feature degraded with a safe workaround and no data/security risk | Fix before broad rollout; exception requires written owner approval and mitigation. |
| Minor / P3 | Cosmetic or low-impact issue with no meaningful effect on task completion or safety | May be deferred with an owner and target version. |

A defect cannot be downgraded solely to meet a release date. A false-qualified result, a temporary-access grant after an uncertain/technical/cancelled outcome, or an audio privacy violation is always a release-blocking issue.

## 11. Release stages

### Stage 0 — Technical feasibility prototypes

Before full implementation commitment:

- prove app selection and package-visibility behavior under the intended Play distribution model;
- test Usage Access and overlay feasibility on representative devices;
- test overlay behavior across launcher, Recents, notification launch, foreground expiry, and system navigation;
- measure whether local model candidates can run on representative Android phones;
- verify Quran content and page-map source rights; and
- confirm paid-app rights for the selected model and runtime bundle.

A prototype result is evidence only for the tested OS/device/configuration. If the overlay cannot meet the approved user expectation reliably, revise the product scope or messaging before proceeding.

### Stage 1 — Developer builds and continuous integration

The implementation workflow is GitHub-first: source code, tests, build configuration, and CI workflows are maintained in the Quran First repository. This document describes the intended pipeline; it does not claim that the workflows or build artifacts already exist.

- Use `main` as the stable branch for this repository unless the repository's release strategy is deliberately changed. Work on feature branches and submit Pull Requests; protect `main` with required checks where repository settings allow.
- On each Pull Request, GitHub Actions should run formatting/lint, static analysis, unit tests, dependency/license checks, and a debug APK build.
- On merge to `main`, GitHub Actions should run the required regression suite and publish an installable debug/test APK artifact with build metadata.
- On an approved release tag, a release workflow should build a signed installable APK for direct device testing and an Android App Bundle (`.aab`) for Google Play distribution. Do not create production signing material until its storage and access controls have been configured.
- Store signing keys and passwords only in protected GitHub Actions secrets or an appropriately controlled signing system. Never commit signing keys, passwords, access tokens, or service-account credentials to the repository.
- Publish each artifact with the commit SHA, version name/code, build type, model/content package identifiers, and SHA-256 checksum. Record test results and link the relevant workflow run.
- If a mandatory workflow fails, do not mark the build as test-ready or release-ready. Preserve logs and fix the underlying issue before distributing another candidate.
- Keep test fixtures separate from production user data.
- Prevent unreviewed model, dataset, permission, or SDK additions from entering the release branch.
- The product owner downloads the APK, installs it on physical devices, and supplies observed results and revision requests. Those reports become tracked issues or reproducible test cases; fixes must add regression coverage before a new artifact is delivered.

### Stage 2 — Internal alpha

Use a small internal group and physical devices to validate:

- setup friction and permission explanations;
- complete tilawah and memorization journeys;
- overlay and timer state transitions;
- audio capture and local inference behavior;
- history and progress integrity;
- crash recovery and upgrades; and
- major accessibility and performance issues.

Internal alpha does not establish public readiness or AI accuracy by itself.

### Stage 3 — Closed beta

Run a controlled test with users who understand that the application is in testing.

Collect structured feedback about:

- setup clarity and permission trust;
- selected-app coverage and observed overlay limitations;
- reading and memorization experience;
- audio capture quality in realistic conditions;
- verification outcomes that appear wrong or uncertain;
- progress/history correctness;
- performance and battery impact; and
- privacy explanations and user expectations.

Provide a clear beta feedback channel. Do not ask users to submit raw recordings unless a separate consent, lawful basis, secure handling process, and retention policy have been approved. The default beta feedback flow should use outcome category, device/build information, and user-written descriptions without audio uploads.

### Stage 4 — Release candidate

Freeze feature scope and create a signed candidate build. Run the complete release regression suite, privacy/security review, content/model integrity validation, device matrix, accessibility checks, and store-policy checklist.

Every release-blocking test must have evidence and a final pass status. Any code, model, reference data, SDK, permission, or manifest change after the final run requires the affected tests to be repeated.

### Stage 5 — Production rollout

- Publish through the appropriate Google Play release track.
- Use a staged rollout where available and appropriate.
- Begin with a limited rollout and expand only after crash, ANR, support, and user-feedback signals are acceptable.
- Maintain a documented rollback, halt-rollout, and hotfix process.
- Do not introduce remote telemetry to monitor release quality without updating Document 9 and obtaining approval.
- Use available Play Console reporting and user-initiated support feedback in a way consistent with the approved privacy design.

## 12. Google Play submission readiness

### 12.1 Target API and app package

As of 27 December 2026, Google's published requirement states that new apps and app updates submitted from 31 August 2026 must target Android 16 (API level 36) or higher for ordinary mobile apps. Re-check the official requirement immediately before submission because Google may publish a newer requirement or deadline.

The minimum supported Android version remains a separate product decision from target API level. Do not confuse minSdk with targetSdk.

Prepare the Android App Bundle and configure Play App Signing. Protect the upload key, store credentials securely, restrict access, and document the recovery/rotation procedure. Never commit signing keys, passwords, tokens, or service-account secrets to the repository.

### 12.2 Testing tracks and developer account requirements

Use internal testing for early installation and smoke tests, then closed testing for structured beta and release validation.

Google Play currently states that personal developer accounts created after 13 November 2023 must complete a closed test with at least 12 testers continuously opted in for at least 14 days before applying for production access. This requirement is conditional on the developer account type and creation date. Confirm the actual account's Play Console requirements rather than assuming the rule applies to every developer account.

### 12.3 Store listing and policy evidence

Before submission:

- complete app content, target audience, content rating, and Data safety declarations accurately;
- publish the approved Privacy Policy and make it accessible from the app;
- ensure permission declarations and user-facing disclosures match actual behavior;
- verify the model, Quran content, font, audio/reference, and other asset rights for paid distribution;
- complete any applicable sensitive-permission or special-access declarations;
- ensure store screenshots and descriptions do not promise absolute blocking or perfect AI assessment;
- provide review instructions and access information required for the app's actual feature set; and
- re-check all relevant Google Play Developer Program policies at submission time.

If the app uses no account, do not introduce fake login credentials or account claims in the store review material.

## 13. Release gates

The app must not be released publicly until every applicable gate below is closed with evidence.

| Gate | Required evidence | Status before first public release |
|---|---|---|
| Product scope | Approved product requirements, open decisions resolved or explicitly deferred without affecting release | Required |
| Android focus feasibility | Physical-device evidence for app selection, foreground observation, overlay show/hide, system controls, and documented limitations | Required if Blocking Overlay is advertised |
| Timer invariant | Automated and device tests proving timer begins only after the applicable access-release condition is established: foreground selected app with confirmed overlay visibility followed by removal; foreground selected app with no overlay ever confirmed visible (timer remains inactive); and no selected app foregrounded with required capabilities ready | Required |
| Quran content | Written LPMQ/provider confirmation for access, paid app use, local caching/offline use, redistribution where applicable; verified MSI Usmani reference and page map | Required for selected content source/features |
| Model and runtime rights | Commercial-use, bundling, redistribution, dataset provenance, and exact version/license evidence | Required |
| AI quality | Expert-reviewed ground truth, held-out validation, approved thresholds, false-qualified analysis, device performance results | Required before automatic verification/unlock |
| Audio privacy | Network capture and binary/SDK review confirming no outbound audio or voice-derived verification data | Required |
| Storage and security | Storage, backup, deletion, encryption, manifest, component, dependency, and release security review | Required |
| Legal/privacy | Current Indonesian legal review, privacy notice, legal basis, consent, user-rights process, incident response, and DPIA if required | Required |
| UX/accessibility | Critical flows, Arabic rendering, TalkBack, text scaling, contrast, system insets, and motion checks | Required |
| Compatibility | Minimum-supported, representative, and latest Android version/device matrix completed | Required |
| Stability/performance | No open P0/P1 issues; approved performance budgets met on the supported hardware profile | Required |
| Build delivery | GitHub Actions build/test workflows, signed APK/AAB release process, artifact metadata, and SHA-256 checksums verified | Required before distributing release candidates |
| Play submission | Target API, app bundle/signing, Data safety, content rating, store listing, and account-specific testing requirements checked | Required |
| Operational readiness | Support contact, issue triage, rollback/halt plan, versioning, and release owner assigned | Required |

A gate marked required cannot be waived through a UI-only review or a successful emulator demonstration.

## 14. Regression suite and test evidence

Maintain a versioned regression suite containing:

- test ID and requirement mapping;
- test objective and preconditions;
- environment/device/build details;
- steps and expected outcome;
- actual result and pass/fail/block status;
- evidence location;
- defect link, if any;
- tester and execution date; and
- affected app/model/content versions.

Use stable test IDs so results can be compared across builds. Keep sensitive user test data out of public GitHub issues and repository fixtures. Test audio datasets and their labels must be stored in an access-controlled location with documented rights and retention.

The release report must identify any test not run, reason, risk, mitigation, and approving owner. Do not report an unexecuted test as passed.

## 15. Post-release monitoring and maintenance

For each release:

- review available crash and ANR indicators;
- review Play Console policy notices and target API requirements;
- triage user feedback and support reports;
- investigate incorrect qualification or focus-control behavior promptly;
- monitor model/runtime, Quran content, and dependency updates for security and licensing changes;
- re-run relevant privacy network tests when a dependency or SDK changes;
- monitor Android platform changes that affect permissions, overlays, background execution, or app visibility;
- verify that new content/model packages preserve the same approved reference and rights; and
- update this plan when the supported OS range, app scope, or distribution policy changes.

A model, dataset, permission, SDK, analytics component, or remote service change requires privacy, licensing, AI-validation, and regression review as applicable. Do not assume that a minor app code update leaves the privacy or model behavior unchanged.

## 16. Decisions still open

1. Minimum supported Android version and minimum device hardware profile.
2. Exact representative physical device list and test-lab availability.
3. Final model/runtime and the approved qualification thresholds.
4. Size and statistical design of the critical false-qualified challenge set.
5. Qualified Quran reviewers and adjudication process for ground truth and accepted variants.
6. Final access-duration options and all timer recovery semantics.
7. Exact overlay and foreground-detection acceptance expectations after prototype results.
8. Final content provider, written rights confirmation, page-map delivery, and content-version update mechanism.
9. Final performance budgets for startup, model load, inference latency, RAM, battery, and thermal behavior.
10. Whether public release uses staged rollout, and the initial rollout percentage and expansion criteria.
11. Developer account type/creation date and any applicable Play Console testing requirement.
12. Final support, incident escalation, rollback, and release-approval owners.

Do not set numerical thresholds or certify a release until they are supported by implementation measurements, approved product rules, and documented evaluation evidence.


## 16A. Prototype validation gates

Before a full application implementation is committed, execute:
- [Android Feasibility Prototype](PROTOTYPE-ANDROID-FEASIBILITY.md)
- [AI Verification Prototype](PROTOTYPE-AI-VERIFICATION.md)

Treat these as evidence-producing experiments, not production features. Their outputs must be versioned reports with build/commit, exact OS/API/device/model/reference versions, test sample counts, expected/actual outcomes and limitations.

### Android focus experiment

- Pre-register latency/reliability target definitions and sampling plan before the final device run.
- Include emulator tests for repeatability and physical devices from multiple Android OEMs for real background/overlay behavior.
- Measure event-to-overlay latency, overlay visibility, target-content exposure, touch consumption, foreground miss/false-positive, unknown-state rate, and permission/lifecycle recovery.
- Test Android 15 and Android 16 background-start/job behaviour, FGS declarations and user-visible notification requirements.
- A mock or test-only manual qualification signal may be used. It must not appear in production variants or issue an actual app-access grant.
- Any reliance on specialUse, SYSTEM_ALERT_WINDOW FGS exemption, QUERY_ALL_PACKAGES, or other sensitive capability requires written policy assessment, not assumption.
- A failed or inconclusive gate means focus control is marked unavailable/limited, revised, or removed from launch messaging.

### AI experiment

- Maintain speaker-disjoint train and final test sets, with session/passage separation where feasible.
- Separate development, calibration, final held-out test, and a locked critical false-qualified challenge set.
- Ensure challenge-set size and statistical risk method are pre-registered; zero observed errors in a small set must not be presented as zero risk.
- Evaluate tiny/small candidate models on the same data and devices; do not equate WER/CER with recitation correctness.
- Report false-qualified, false-not-qualified, uncertainty, technical-failure, class-wise precision/recall/false-flag rate, calibration, confidence intervals, subgroup and device results.
- Validate natural learner recordings, accepted variants, waqf/resumption, incomplete passage and difficult audio.
- Tajwid/pronunciation feedback remains disabled until each class has qualified review and class-specific evidence.
- If thresholds fail or evidence is insufficient, automatic qualification and app access remain disabled.

### Release evidence integrity

- A policy, legal, license or permission review must identify reviewer, date, source version and decision; an engineering assumption is not a review outcome.
- Each model/data/SDK/runtime update invalidates relevant license, privacy, quality and device evidence until rerun.
- Unexecuted tests stay BLOCKED or NOT RUN; do not convert missing evidence to PASS.
- No raw audio, transcript, phoneme, embedding, selected-app inventory, app-usage timeline, or voice-derived diagnostic may enter GitHub issues, CI artifacts, or public test fixtures.


## 17. References

- [Android testing fundamentals](https://developer.android.com/training/testing/fundamentals)
- [Android testing in Android Studio](https://developer.android.com/studio/test/test-in-android-studio)
- [Android core app quality guidelines](https://developer.android.com/docs/quality-guidelines/core-app-quality)
- [Android accessibility guidance](https://developer.android.com/guide/topics/ui/accessibility/apps)
- [Google Play target API level requirements](https://support.google.com/googleplay/android-developer/answer/11926878)
- [Google Play testing requirements for new personal developer accounts](https://support.google.com/googleplay/android-developer/answer/14151465)
- [Google Play App Signing](https://support.google.com/googleplay/android-developer/answer/9842756)
- [Android App Bundle overview](https://developer.android.com/guide/app-bundle)
- [GitHub Actions documentation](https://docs.github.com/actions)
- [GitHub Actions workflow syntax](https://docs.github.com/actions/using-workflows/workflow-syntax-for-github-actions)
- [Google Play User Data policy](https://support.google.com/googleplay/android-developer/answer/10144311)
