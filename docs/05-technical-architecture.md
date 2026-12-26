# Technical Architecture

**Status:** Normative architecture baseline for all implementation; framework and library choices remain explicitly open unless recorded as approved  
**Product:** Quran First  
**Parent documents:** [Product Vision](01-product-vision.md) · [User Flow](02-user-flow.md) · [Product Requirements](03-product-requirements.md) · [Android-First Platform Assessment](04-android-first-platform-assessment.md)

## 1. Purpose

This document is the normative software architecture baseline for Quran First. It defines the required structure, component responsibilities, dependency direction, data flows, state ownership, and technical guardrails. Every AI agent and contributor must follow it. It does not silently approve framework/library choices that remain OPEN in this document or the Decision Register.

## 2. Architecture constraints and guardrails

The architecture must preserve these current decisions and directions:

- **Android-first implementation direction.** Android is prioritized for the first technical implementation. The Blocking Overlay approach has not yet passed feasibility or distribution review.
- **Ordinary personal devices.** Do not require device-owner, profile-owner, enterprise management, or administrator enrollment.
- **Blocking Overlay prototype.** Usage Access for foreground-app detection and Display over other apps for the overlay are current prototype candidates. This is a best-effort screen-level barrier, not package suspension or an unbypassable lock.
- **User control of Android.** Do not prevent system navigation, permission revocation, stopping the app, or uninstalling it.
- **Local audio processing.** Recitation capture and AI inference are intended to run on-device. Raw Quran audio must not be uploaded to a cloud service for inference.
- **Hafs 'an 'Asim initial target.** Verification must be designed so the initial supported recitation tradition can be tested and configured without spreading assumptions across the application.
- **Separate responsibilities.** Verification evaluates Quran activity. Focus control manages overlay state and temporary access. Progress storage records Quran activity. The verifier must not directly show or hide overlays.
- **Truthful status.** Distinguish a requested operation from a confirmed operation. A failed or unknown overlay state must never be displayed as successfully restricted.
- **No premature infrastructure.** The baseline should work locally. Accounts, synchronization, remote analytics, and backend services are not required by this document and remain open decisions.

## 3. Architectural approach

Use a **modular monolith** initially: one Android application with clear internal boundaries and independently testable components. Do not introduce microservices or multiple deployable services for the first version.

Follow layered architecture and one-way data flow:

- **Presentation layer:** displays state and forwards user actions.
- **Application/domain layer:** coordinates product use cases and owns product rules.
- **Data layer:** exposes repositories and controls persistence.
- **Android platform adapters:** translate system APIs and events into application-level interfaces.
- **Local verification engine:** evaluates recitation submissions and returns a structured result.

The UI must not call Android system APIs or database data sources directly. Product rules must not be buried inside an Activity, Service, overlay view, or screen.

This approach aligns with Android guidance on UI/data layers, repositories, and unidirectional data flow. A domain/use-case layer should be used where it meaningfully separates complex or reusable product logic; it does not require a large number of modules.

## 4. High-level component view

~~~mermaid
flowchart TB
    User[User] --> UI[Presentation Layer]
    UI --> App[Application Orchestration]
    App --> Focus[Focus Session Controller]
    App --> Quran[Quran Activity Controller]
    App --> Progress[Progress and History]
    Quran --> Verify[Local Recitation Verification]
    Quran --> Content[Quran Content Repository]
    Focus --> Android[Android Platform Adapters]
    Android --> Monitor[Foreground App Monitor]
    Android --> Overlay[Blocking Overlay Host]
    Android --> Permission[Capability Status]
    Android --> Runtime[Timer and Lifecycle Reconciliation]
    Focus --> Repos[Repository Interfaces]
    Quran --> Repos
    Progress --> Repos
    Verify --> Audio[Local Audio Capture and Processing]
    Repos --> Store[(Local Data Store)]
~~~

The diagram shows logical responsibilities, not a required Gradle-module layout. The first implementation may keep these boundaries in packages within a small number of modules.

## 5. Component responsibilities

### 5.1 Presentation layer

Responsible for screens, navigation, user input, and visible application state. It should display setup and permission readiness, selected apps and access duration, focus/overlay status, tilawah and memorization flows, passage selection, verification status, remaining access time, and progress/history.

The UI renders state supplied by application state holders. It must not infer that an app is blocked merely because a permission was once granted or an overlay request was sent.

### 5.2 Application orchestration

Coordinates the product use cases:

- start or resume a Quran activity;
- receive a structured verification result;
- apply the approved qualification policy;
- request overlay release only after qualification;
- wait for the applicable access-release condition: confirmed overlay removal and best-available app-state checks when a selected app is foregrounded, or confirmation that no overlay is attached/scheduled when none is foregrounded;
- start and persist the temporary-access deadline;
- request re-restriction when the deadline expires; and
- persist verified activity and progress updates.

This layer owns the application sequence. It does not implement Android overlay windows or audio inference itself.

### 5.3 Focus session controller

Owns the focus-control state machine and is the only application component that makes focus-session decisions. It coordinates selected apps, foreground-app observations, capability status, overlay show/hide requests and results, access-grant state, timer expiry, and lifecycle recovery. Overlay show/hide and access-grant transitions must be idempotent: each transition should have a stable operation identifier and persisted intent so process recreation cannot create duplicate grants, reset a deadline, or leave an untracked overlay operation. If a process stops between a platform side effect and persistence of its confirmation, recovery must reconcile actual overlay/capability state before continuing. If the state cannot be established, move to limited/unknown and do not issue a fresh full-duration grant automatically.

Proposed logical states:

| State | Meaning |
|---|---|
| SETUP_REQUIRED | A required capability or focus configuration is missing. |
| RESTRICTED_PENDING_TASK | A Quran task is pending; Quran First attempts to show the overlay when a selected app is detected. |
| QURAN_TASK_IN_PROGRESS | The user is completing tilawah or memorization. |
| VERIFYING_TASK | The submitted activity is being evaluated. |
| ACCESS_RELEASE_PENDING | The task qualifies and overlay hiding has been requested. |
| TEMP_ACCESS_ACTIVE | The applicable access-release condition is established and the persisted timer deadline is active. When a selected app is foregrounded, this requires evidence that a Blocking Overlay was confirmed visible during the current pending-focus session and that it has been removed, with documented best-available app-state checks. If a selected app is foregrounded but no overlay was ever confirmed visible during that pending-focus session, its absence is not a successful release and the timer remains inactive with focus status limited/unknown. When no selected app is foregrounded, it requires confirmation that no overlay is attached or scheduled to cover a selected app and that required focus-control capabilities remain ready. |
| RESTRICTION_RESTORE_PENDING | The deadline expired and overlay restoration is being attempted. |
| LIMITED_OR_UNKNOWN | A permission or platform operation is unavailable, failed, or cannot be confirmed. |

These are proposed states. Exact transitions, retries, and user-facing wording require prototype evidence and requirements review.

**Critical timing invariant:** the timer must not start when a task is submitted or merely when verification succeeds. If a selected app is foregrounded and an overlay was confirmed visible during the current pending-focus session, the timer starts only after its removal and documented best-available foreground/window checks pass. If a selected app is foregrounded but no overlay was ever confirmed visible during that pending-focus session, absence is not a successful release and the timer remains inactive. If no selected app is foregrounded, the timer may start only after the controller confirms that no overlay is attached or scheduled to cover a selected app and that required focus-control capabilities remain ready. These are application-level release conditions based on observable signals, not an Android attestation that every interaction with another app is usable. If the required condition is failed or unknown, the app must not claim that temporary access has begun.

### 5.4 Android platform adapters

Android-specific behavior sits behind narrow interfaces so product rules can be tested without depending on Android framework classes.

| Adapter | Responsibility |
|---|---|
| ForegroundAppMonitor | Observe foreground-app information using the approved Android mechanism and emit observations or an explicit unavailable/error state. |
| OverlayController | Request overlay display or hiding and report confirmed, failed, or unknown status. |
| CapabilityStatusProvider | Check Usage Access, Display over other apps, and any additional capability proven necessary. |
| FocusRuntimeCoordinator | Coordinate monitoring, timer reconciliation, lifecycle changes, and recovery using approved platform behavior. |
| DeadlineScheduler | Signal when a persisted access deadline may have expired, subject to Android scheduling limits. |

The first prototype may evaluate UsageStatsManager and TYPE_APPLICATION_OVERLAY, as described in Document 4. These are candidate adapters, not proof that the complete consumer experience is reliable or policy-approved.

Do not preselect AccessibilityService, package suspension, or device-management APIs as shortcuts. Any alternative requires separate feasibility and policy review.

### 5.5 Quran activity controller

Owns tilawah and memorization journeys, including passage selection, recording/submission, task status, and handoff to verification.

It must support the intended passage-selection model:

- choose a surah;
- choose an ayah range;
- choose a page range only when an authorized, verified page map for the selected MSI Usmani content package is installed;
- optionally follow a sequential journey from the beginning to the end;
- freely choose another passage at any time; and
- keep tilawah and memorization continuation positions separate.

Store two distinct progression concepts for each activity type: (1) the most recently qualified passage, which records what the user last completed in tilawah or memorization; and (2) the optional sequential-journey cursor, which identifies the next passage in the ordered journey. Keep both concepts independent for tilawah and memorization. A manually selected passage may update the last-qualified passage after qualification, but it must not silently move the sequential cursor; apply only the explicitly approved journey rule from Document 6. Failed, cancelled, uncertain, and technical-failure attempts must not advance verified progression.

### 5.6 Local recitation verification

The verifier receives a submitted recitation and the relevant passage context. It returns a structured result; it does not control focus state, permissions, or overlays.

Proposed stages:

1. Capture audio on the device after the user starts the task.
2. Check whether the audio is present and usable.
3. Prepare the audio for the selected local inference pipeline.
4. Evaluate the recitation against the Quran reference and supported recitation tradition.
5. Return a structured outcome with limited supporting diagnostics.
6. Release temporary audio buffers according to the approved retention policy.

Proposed verifier outcomes: QUALIFIED, NOT_QUALIFIED, UNCERTAIN, and TECHNICAL_FAILURE. User cancellation is recorded by the Quran activity/application layer as a CANCELLED activity attempt; it is not an AI model judgement. Exact meanings, confidence handling, error tolerance, retries, partial completion, and qualification thresholds belong in Document 7.

The verifier must not depend directly on the focus controller or overlay adapter. The application orchestrator receives the result and applies the approved qualification policy.

### 5.7 Quran content and passage repository

Provides canonical Quran content and the mappings needed to identify passages by surah/ayah and page. Use stable identifiers so verification records and progress positions remain meaningful if presentation or storage formats change.

The selected content direction is MSI type Usmani using Hafs 'an 'Asim, with Qur'an Kemenag API/LPMQ as the preferred provider subject to the fee, caching, paid-app use, and redistribution confirmation gates in Document 6. Exact content/API version, page-map availability/rights, and audio-reference details remain open. Do not mix different Quran editions without an explicit mapping policy.

### 5.8 Progress and history

Stores Quran activity attempts and their outcomes separately from focus-control events. History must preserve qualified, not-qualified, uncertain, technical-failure, and cancelled attempts according to the approved retention policy. Verified progress and continuation positions are derived only from qualified activities. Logical records should distinguish activity type, selected passage, attempt status, verification outcome, completion timestamp where applicable, necessary verification summary, and the relevant independent continuation position.

Progress data is not proof that an overlay operation succeeded. An overlay operation must not create a Quran completion record. Exact metrics, report calculations, and retention periods remain open.

### 5.9 Repositories and local persistence

Application components use repository interfaces rather than accessing storage directly.

| Data category | Examples |
|---|---|
| User configuration | selected apps, temporary-access duration, task preferences |
| Capability snapshot | last observed capability state; not a substitute for checking current OS state |
| Focus session | logical state, access grant, deadline, last confirmed overlay operation |
| Quran activity | task type, passage reference, attempt status, verification outcome, timestamp |
| Progress position | last-qualified passage for tilawah and memorization, stored separately |
| Sequential journey cursor | next ordered-journey position for tilawah and memorization, stored independently from each last-qualified passage |
| Diagnostics | minimal technical events needed to investigate failures |

Database technology, encryption, backup, deletion, and export behavior are not selected. Minimize stored data and do not persist raw Quran audio by default. Any exception requires an explicit product and privacy decision.

The local store is the source of truth for the initial on-device experience. The architecture does not require a remote backend. If accounts, synchronization, backup, or remote services are later approved, add them through explicit repository/data-source boundaries. They must not silently change the no-cloud-audio-inference guardrail.

## 6. Main data flows

### 6.1 Focus restriction and temporary access

1. The focus controller loads configuration and checks current capability status.
2. The Android foreground monitor observes a selected app in the foreground.
3. If a Quran task is pending, the focus controller requests the overlay.
4. The overlay adapter reports confirmed, failed, or unknown status.
5. The user completes a Quran task and the local verifier returns a structured outcome.
6. If the result qualifies under the approved policy, the orchestrator asks the focus controller to release access.
7. If a Blocking Overlay is attached, the focus controller requests that it be hidden.
8. The controller establishes the applicable access-release condition: if a selected app is foregrounded and an overlay was confirmed visible during the current pending-focus session, confirm its removal and run the documented best-available app-state checks; if the selected app is foregrounded but no overlay was ever confirmed visible during the pending-focus session, keep the timer inactive and focus status limited/unknown. If no selected app is foregrounded, confirm that no overlay is attached or scheduled to cover a selected app and that required focus-control capabilities remain ready.
9. Only after that condition is established does the controller persist the access grant/deadline and start the timer.
10. At expiry, it attempts to restore the overlay over a selected app that is already foreground or the next time one is detected.
11. It records whether restoration was confirmed, failed, or remains unknown.

### 6.2 Quran activity and progress

1. The user chooses tilawah or memorization.
2. The activity controller loads the selected passage.
3. Audio is captured and processed locally.
4. The verifier returns QUALIFIED, NOT_QUALIFIED, UNCERTAIN, or TECHNICAL_FAILURE. If the user cancels before a verifier result is produced, the activity controller records a CANCELLED attempt.
5. The application layer records the attempt and result.
6. Only a qualified completion updates the relevant progress position and verified progress summaries.
7. Tilawah and memorization positions remain independent.

### 6.3 Successful task and access release

~~~mermaid
sequenceDiagram
    actor User
    participant UI as Quran First UI
    participant App as Application Orchestrator
    participant Verifier as Local Verifier
    participant Focus as Focus Controller
    participant Overlay as Android Overlay Adapter
    participant Store as Local Store

    User->>UI: Submit Quran recitation
    UI->>App: Submit task
    App->>Verifier: Verify locally
    Verifier-->>App: QUALIFIED
    App->>Store: Save verified activity
    App->>Focus: Request temporary access
    alt A selected app is foregrounded
        Focus->>Overlay: Confirm no overlay remains; hide it if attached
        Overlay-->>Focus: No overlay attached; best-available app-state checks passed if removal was needed
    else No selected app is foregrounded
        Focus->>Overlay: Confirm no overlay is attached or scheduled
        Overlay-->>Focus: No overlay attached/scheduled confirmed
    end
    Focus->>Store: Persist grant and deadline
    Focus-->>App: Temporary access active
    App-->>UI: Show remaining access time
    Note over Focus,Overlay: At deadline, request overlay restoration
~~~

If the access-release condition cannot be established, the Quran activity may still be recorded as qualified, but the timer must not be represented as active. The platform adapter must document exactly which Android signals it can observe and must not imply that Android provides an authoritative test of all target-app interactions. Recovery behavior remains subject to prototype evidence.

## 7. Contracts between components

These are conceptual contracts, not final Kotlin signatures.

| Contract | Input | Output |
|---|---|---|
| ForegroundAppMonitor | selected-app identifiers and monitoring state | foreground observations or explicit unavailable/error state |
| OverlayController | show/hide request and target context | confirmed, failed, or unknown result |
| CapabilityStatusProvider | capability to check | granted, not granted, restricted, or unknown |
| LocalRecitationVerifier | audio submission and passage reference | structured verification outcome and limited diagnostics |
| QuranContentRepository | surah/ayah/page reference | canonical passage data and stable identifiers |
| FocusSessionRepository | focus-session updates | persisted state and deadline |
| ActivityRepository | task attempt and verification summary | stored activity record |
| ProgressRepository | qualified activity | updated independent positions and summaries |
| DeadlineScheduler | persisted deadline | expiry/reconciliation signal, subject to platform limits |

No contract should expose raw Android framework objects to the domain layer. Platform adapters translate them into application-owned types.

## 8. Failure handling and recovery

| Failure or interruption | Required architectural behavior |
|---|---|
| Usage Access or overlay access is revoked | Re-check capability status; move to limited/unknown; do not claim restriction is active. |
| Foreground detection is delayed or missed | Record the limitation; do not report an overlay as shown unless confirmed. |
| Overlay display or hiding fails | Preserve truthful state; do not start the timer until the release condition is confirmed. |
| Verification is uncertain or fails technically | Do not grant temporary access based on that result; retain enough task state for an approved retry/recovery flow. |
| Process stops or device restarts | Reconcile persisted operation intent, focus state, permissions, deadlines, overlay state, and foreground observations when execution resumes. Transitions must be idempotent; if the state of a side effect is unknown, do not create a new full-duration grant or claim a successful re-lock. Exact reboot and uncertain-transition recovery behavior remain open. |
| Timer callback is delayed | Reconcile against the persisted deadline on relevant lifecycle and foreground events; do not silently extend access because a callback ran late. |
| Quran reference data is unavailable | Do not verify against an unknown or mismatched reference; show an unavailable state. |
| Local model or audio pipeline is unavailable | Report technical failure; never convert it into successful verification. |

Recovery must respect Android system controls. Do not attempt to prevent the user from stopping the app or evade permission revocation.

## 9. Privacy and security architecture

- Keep Quran audio capture and inference on-device.
- Do not send raw Quran audio to a server for inference.
- Avoid retaining raw recordings after a task unless a separate user-facing feature and retention policy are approved.
- Store only app identifiers and usage-related information necessary for the selected focus-control feature.
- Do not use installed-app inventory or usage information for advertising or unrelated analytics.
- Keep permission explanations and status checks close to the feature that needs them.
- Separate user-visible Quran activity from technical focus-control diagnostics.
- Define deletion, export, backup, and encryption behavior before release.
- Do not include audio, user-linked Quran passages, or installed-app inventory in diagnostic logs by default.

This is an architectural safeguard, not a complete privacy policy or security threat model.

## 10. Testing strategy

**Unit tests:** focus-state transitions and timer-start invariant; qualification outcome handling; independent tilawah/memorization progress; passage selection and continuation; deadline/recovery calculations.

**Contract and integration tests:** repository persistence and restoration; local verifier contract; local-audio-only behavior and network-boundary checks; capability status translation; foreground observations and overlay results.

**Android device tests:** overlay display, touch consumption, supported system navigation, selected-app launch paths, qualified-result release when a selected app is foregrounded with an overlay confirmed visible during the pending-focus session and then removed, when it is foregrounded without an overlay ever confirmed visible, and when no selected app is foregrounded, timer expiry while a selected app is already open, process stop/resume at each release/re-lock transition, screen off/on, restart, permission revocation, representative Android versions and manufacturers, detection delay, content flash, overlay failure, and recovery.

The feasibility gates in Document 4 remain mandatory. Architecture diagrams and API availability do not replace device evidence.

## 11. Initial implementation boundaries

A practical initial code organization may use these logical packages or modules:

- presentation — screens, navigation, and UI state;
- application — use-case orchestration;
- domain.focus — focus rules and state machine;
- domain.quran — activity and passage concepts;
- domain.verification — verifier contracts and result types;
- domain.progress — verified activity and progress rules;
- data — repositories and local persistence;
- platform.android.focus — foreground monitoring, permissions, overlay, and timer adapters;
- platform.android.audio — microphone capture and audio-processing integration.

This is a suggested starting boundary, not a requirement to create a separate Gradle module for every item. Keep the first implementation small and split modules only when there is a concrete build, ownership, or testability benefit.

## 12. Decisions still open

The following choices are not approved by this document:

1. Minimum supported Android version and supported device matrix. For Google Play submissions, target SDK must meet the then-current Play requirement (currently API level 36 for new mobile apps as recorded in Document 10); re-check immediately before submission.
2. Kotlin/Java baseline, UI toolkit, navigation, dependency injection, and exact Gradle module structure.
3. Final foreground monitoring, overlay, and background-execution implementation after prototype and policy review.
4. Whether a foreground service is required, which service type is valid, and the user-visible notification behavior.
5. Timer persistence and recovery across process death, device restart, clock changes, and time-zone changes.
6. Local database, preferences storage, encryption, backup, deletion, and export design.
7. Quran content schema, exact MSI Usmani content/API version, authorized page mapping, licensing confirmation, and reference-data update strategy.
8. Local speech-recognition/recitation-verification engine, model format, hardware requirements, memory use, and performance targets.
9. Audio capture format, buffering, quality checks, and temporary-buffer cleanup.
10. Exact verification outcomes, qualification policy, retries, and partial-completion rules.
11. Whether accounts, synchronization, or optional remote services are ever needed.
12. Detailed threat model, diagnostics policy, and release observability.

Resolve these decisions in the relevant follow-on documents or through prototype evidence. Do not add technology or infrastructure merely because it is familiar or convenient.


## 12A. Prototype and architecture decision gates

Before full implementation, execute:
- [Android Feasibility Prototype](PROTOTYPE-ANDROID-FEASIBILITY.md)
- [AI Verification Prototype](PROTOTYPE-AI-VERIFICATION.md)
- [Decision Register](DECISION-REGISTER.md)

The modular-monolith direction remains recommended. Follow Android's layered architecture, repository boundary and unidirectional data-flow guidance. Keep data/domain rules testable without Android framework objects. Add Gradle modules only when build/test isolation or ownership warrants them.

### Explicit architecture constraints

- `ForegroundAppMonitor` returns observation + timestamp/freshness + source status; stale or unavailable observations are UNKNOWN, not "no selected app".
- `OverlayController` returns requested/attached/visible/removed/failed/unknown; no call alone is treated as proof of user-visible success.
- `FocusSessionController` owns the only access-grant transition. Grant creation is idempotent and operation-ID based; process recovery never creates a fresh full-duration grant when previous side-effect state is unknown.
- `PrototypeQualificationPort` exists only in a developer-only prototype variant. It cannot be linked into the production app or mutate production progress.
- `LocalRecitationVerifier` has no dependency on focus control, Android window manager, notification manager or timer implementation.
- The production verifier cannot send audio, transcript, phoneme, embeddings, model scores or recitation diagnostics to a network endpoint.
- The architecture must not assume a permanent background monitor. The selected execution model is an explicit Android feasibility and policy decision.
- A model result may be recorded even if focus release fails; Quran activity outcome and access-release outcome remain separate.


## 12B. Normative implementation baseline and architecture governance

### 12B.1 Authority and mandatory conformance

This document is the architecture source of truth for all prototypes and production implementation. Root `AGENTS.md` makes compliance mandatory for AI agents and contributors. The product specifications define required behavior; this document defines implementation boundaries. The Decision Register determines which unresolved choices remain unavailable for unilateral implementation.

A code change that conflicts with this baseline must not be implemented as an undocumented exception. The contributor must propose an Architecture Decision Record (ADR), explain the impact, and obtain product-owner approval before adopting the change. If an urgent technical constraint requires a temporary deviation, isolate it, document it, and obtain explicit approval; do not quietly allow it to become the new baseline.

### 12B.2 Binding structural decisions

The following are binding now:

- Start with a **native Android modular monolith**. Do not create a backend, microservices, or separately deployed services for the initial product.
- The Android feasibility prototype uses **Kotlin**, as specified in the prototype plan.
- Start with one Android application Gradle module and the logical package boundaries in Section 11. Add separate Gradle modules only when build isolation, testability, ownership, or build-time evidence demonstrates a benefit and an ADR approves the split.
- Keep the dependency direction inward: presentation -> application/use cases -> domain. Data and Android platform adapters implement interfaces at the boundaries; domain rules do not import Android, UI, persistence, networking, or model-runtime APIs.
- Use one-way UI state flow. The UI renders immutable state and sends actions to application-level state holders/use cases; it does not become a second source of business rules.
- Keep focus/timer, Quran activity/progress, and recitation verification as separate responsibilities. The Local Recitation Verifier never controls focus access.
- Keep Quran user data local-only. Network access for an explicitly approved inbound content/model asset download does not authorize uploading any user or device activity data.
- Make domain state transitions and policy rules deterministic and independently testable before connecting platform side effects.

### 12B.3 Layer and package ownership

| Area | Owns | Must not own |
|---|---|---|
| presentation | screens, navigation, immutable UI state, user actions | Android special permissions, persistence, focus rules, AI scoring/qualification |
| application | use-case orchestration, lifecycle of a user task, mapping approved policies to application outcomes | direct window-manager, usage-stats, database or model-runtime calls |
| domain.focus | focus states, release invariant, timer/grant policy, idempotency contracts | Android framework or UI classes |
| domain.quran | tilawah/memorization task, passage and attempt concepts | overlay or access-grant implementation |
| domain.verification | verifier contract, supported result vocabulary, qualification-policy interface | direct focus-control decisions, network upload |
| domain.progress | qualified activity application, separate progress/cursor rules | UI display logic or overlay event history |
| data | repository implementations, local persistence, schema mapping and migration | deciding product qualification or platform behavior |
| platform.android.focus | Usage Access, package visibility, overlay, capability checks, scheduler/runtime adapters | product qualification or Quran progress policy |
| platform.android.audio | microphone acquisition and Android-specific audio plumbing | passage qualification or direct focus/timer changes |
| verification.runtime | local inference runtime adapter and model asset loading | remote inference, user-data egress or focus control |

Keep package boundaries even if the first prototype remains in one Gradle module. Do not create one module per screen or introduce a generic "Manager" that owns unrelated responsibilities.

### 12B.4 Required dependency rules

1. Dependencies point inward toward application/domain-owned interfaces.
2. Domain packages are pure Kotlin and contain no `android.*`, UI toolkit, database, HTTP, or ML runtime imports.
3. Platform adapters translate Android events/objects into app-owned values, timestamps, freshness indicators, and typed result states.
4. Repositories are accessed through interfaces from application/domain-facing code; UI never opens a database or reads files directly.
5. Model runtime is called only through the verifier boundary. Its output is evidence for the application policy, not a command to unlock apps.
6. UI state is derived from state holders and observed with lifecycle-aware collection. A click/request is not success until the relevant adapter confirms an outcome.
7. Avoid global mutable state and service locators. Prefer explicit constructor dependencies. A dependency-injection framework remains OPEN until an ADR is approved.
8. Keep platform and model operations off the main thread, use structured concurrency, and make cancellation/lifecycle behavior explicit.

### 12B.5 Decisions intentionally still open

The architecture rules above do **not** approve every framework or implementation library. These choices remain OPEN until evidence and an accepted ADR are recorded:

- UI toolkit and component system (Jetpack Compose/Material 3 is a candidate, not an approved dependency).
- Navigation library and state-holder framework details.
- Dependency injection framework (manual constructor injection is the initial default).
- Local persistence choice and schema/migration approach (Room and DataStore are candidates, not yet approved).
- Database encryption, Android Keystore integration, backup/restore and deletion mechanics.
- Timer deadline persistence and recovery across reboot/clock changes.
- Microphone capture format, preprocessing and audio-buffer lifecycle details.
- ASR model/runtime, quantization, model asset distribution and any native libraries.
- Minimum Android API, target API at release, and permitted foreground execution model.

An AI agent must not resolve these choices by installing a dependency and coding first. It must produce a short ADR under `docs/adr/`, identify options and trade-offs, and obtain owner approval.

### 12B.6 Required testing architecture

- Pure domain/state-machine tests must cover access release, timer invariants, unknown/failure outcomes, idempotency, progress separation, and passage rules without Android framework dependencies.
- Repository tests must cover persistence, migrations, corruption/recovery behavior, and data minimization.
- Android adapter tests must cover actual permission state, foreground-observation freshness, overlay lifecycle, process death/restart, and API/OEM behavior.
- Verifier contract tests must cover every result state and prove that verifier outcomes cannot invoke focus access.
- AI evaluation tests must be separate from app unit tests and must use pinned assets plus controlled, speaker-disjoint validation partitions.
- Privacy/network tests must verify that user data does not leave the device. Do not treat the absence of a backend in source code as sufficient proof.
- A test must distinguish a prototype-only manual qualification signal from any production verifier result.

### 12B.7 Architecture compliance checklist for every AI change

Before completing any task, the AI agent must answer:

- Which requirement and Decision Register item does this change address?
- Which architecture layer/package owns the behavior?
- Are dependencies pointing in the permitted direction?
- Does this add a framework, SDK, permission, service, data store, or network path? If yes, where is its accepted ADR?
- Does it preserve local-only user-data handling?
- Can the domain behavior be tested without Android or model-runtime dependencies?
- Are UNKNOWN, FAILED, UNCERTAIN, cancellation, and recovery paths handled honestly?
- Which build/tests were actually executed, and what evidence is available?

The PR description must include these answers. If any answer is unclear, stop and record an ADR or issue instead of silently changing the architecture.

## 12C. Architecture Decision Records (ADRs)

The following candidate choices are documented separately. All remain **PROPOSED** until product-owner acceptance and the validation evidence in each ADR are recorded:

- [ADR-0001 — UI: Jetpack Compose + Material 3](adr/0001-ui-framework-jetpack-compose.md) — PROPOSED
- [ADR-0002 — Local persistence: Room + DataStore](adr/0002-local-persistence-room-datastore.md) — PROPOSED
- [ADR-0003 — Dependency injection: Manual constructor injection first](adr/0003-dependency-injection-manual-constructor.md) — PROPOSED
- [ADR-0004 — Local AI runtime: sherpa-onnx / ONNX Runtime](adr/0004-on-device-ai-runtime-sherpa-onnx.md) — PROPOSED

An ADR does not become ACCEPTED merely because its file exists or a prototype imports the library. Record owner approval, exact version and evidence in the ADR and Decision Register. Keep architecture boundaries unchanged if a candidate fails validation.

## 13. References

- [Android app architecture guide](https://developer.android.com/topic/architecture)
- [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations)
- [Android data layer guidance](https://developer.android.com/topic/architecture/data-layer)
- [Android UsageStatsManager](https://developer.android.com/reference/android/app/usage/UsageStatsManager)
- [Android special permission guidance](https://developer.android.com/training/permissions/requesting-special)
- [Android overlay permission](https://developer.android.com/reference/android/Manifest.permission#SYSTEM_ALERT_WINDOW)
- [Android application overlay behavior](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#TYPE_APPLICATION_OVERLAY)
- [Android foreground services overview](https://developer.android.com/develop/background-work/services/fgs)
- [Android background task overview](https://developer.android.com/develop/background-work/background-tasks)
- [Google Play AccessibilityService policy](https://support.google.com/googleplay/android-developer/answer/10964491)
