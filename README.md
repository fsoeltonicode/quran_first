# Quran First

Quran First is a personal self-discipline app that helps users build a consistent Quran habit while managing access to distracting apps they choose.

The product has two connected responsibilities:

- **Focus control:** while a Quran task is pending, Quran First attempts to show a Blocking Overlay when a selected app is opened. After a qualifying Quran activity, the overlay is hidden for a user-configured access period and shown again when that period ends. This is a best-effort screen-level barrier, not operating-system suspension of other apps.
- **Progress visibility:** Quran First records completed activities and gives the user a simple view of their tilawah and memorization progress over time.

## The product loop

1. The user chooses which apps should be restricted.
2. The user sets how long those apps may be accessed after a Quran activity satisfies the approved qualification policy.
3. When a selected app is detected in the foreground while a Quran task is pending, Quran First attempts to display a Blocking Overlay.
4. The user completes tilawah or a memorization submission. Audio verification is intended to run locally and remains separate from focus control.
5. A qualified Quran activity is recorded. It does not by itself prove temporary access is available.
6. The Focus Controller evaluates the applicable access-release condition. When a selected app is foregrounded, any overlay confirmed visible during the current pending-focus session must be removed and pass the documented app-state checks. If no overlay was ever confirmed visible in that session while a selected app is foregrounded, access remains limited/unknown and the timer does not start. If no selected app is foregrounded, the controller must confirm no overlay is attached or scheduled and required capabilities remain ready.
7. The persisted access timer starts only after the applicable release condition is confirmed. If the condition is failed or unknown, no active countdown is shown.
8. When the configured access duration expires, Quran First attempts to restore the overlay on a selected app already in the foreground or at the next detected opening.
9. Activity history and verified progress are updated from the Quran activity outcome, not from overlay operations.

## Progress and reports

The initial product should help users see their own activity without becoming a complex analytics platform:

- a record of completed tilawah and memorization activities;
- activity history with dates and verification outcomes; and
- simple daily and weekly progress summaries.

Exact metrics and report presentation remain open decisions.

## Product guardrails

- The initial audience is adults using their own personal devices.
- Quran recitation verification initially targets Hafs 'an 'Asim.
- Audio processing and AI inference are intended to run on-device. Quran audio is not uploaded for cloud inference.
- The Android-first prototype evaluates Usage Access and Display over other apps as candidate mechanisms only. Their foreground reliability, background execution model and Google Play distribution suitability have not yet been proven. This does not disable or suspend the selected app.
- App restriction is best-effort. Direct notification actions that do not open the selected app, critical Android system screens, permission revocation, stopping the app, or device behavior may limit the overlay. Quran First must not promise an absolute or unbypassable lock.
- Android is prioritized for the first implementation; iOS remains a possible later platform. Android app-restriction feasibility must be proven before release commitment.

## Documentation

| Document | Purpose | Status |
|---|---|---|
| [01 — Product Vision](docs/01-product-vision.md) | Product purpose, focus-control loop, progress visibility, scope and guardrails | Working baseline |
| [02 — User Flow](docs/02-user-flow.md) | Setup, Quran activity, access-release and progress journeys | Working baseline |
| [03 — Product Requirements](docs/03-product-requirements.md) | Testable product, permission, activity, focus, progress and privacy requirements | Working baseline |
| [04 — Android Platform Assessment](docs/04-android-first-platform-assessment.md) | Android capabilities, policy risks, platform constraints and feasibility gates | Prototype required |
| [05 — Technical Architecture](docs/05-technical-architecture.md) | Modular-monolith architecture, component boundaries, state machine and data flows | Architecture direction |
| [06 — Quran Data & Progress](docs/06-quran-data-progress-specification.md) | MSI Usmani content identity, passage mapping, history and progress rules | Rights/data gates open |
| [07 — AI Recitation Verification](docs/07-ai-recitation-verification-specification.md) | On-device recitation evaluation, model candidates, privacy and validation | No production model approved |
| [08 — UI/UX Specification](docs/08-ui-ux-specification.md) | Screens, interactions, accessibility and honest operational states | Functional specification |
| [09 — Data & Privacy](docs/09-data-privacy-specification.md) | Data inventory, local processing, storage, user rights and compliance gates | Privacy baseline |
| [10 — Testing & Release Plan](docs/10-testing-release-plan.md) | Test strategy, device coverage, AI validation, release gates and rollout | Release plan |
| [Architecture Standard](docs/05-technical-architecture.md) | Normative architecture, component boundaries, dependency rules and ADR governance | Mandatory for all implementation |
| [Decision Register](docs/DECISION-REGISTER.md) | Source of truth for open decisions, owners, evidence and gates | Working register |
| [Android Feasibility Prototype](docs/PROTOTYPE-ANDROID-FEASIBILITY.md) | Experimental plan for app selection, Usage Access, overlay and background limits | Prototype specification |
| [AI Verification Prototype](docs/PROTOTYPE-AI-VERIFICATION.md) | Local model comparison, dataset governance, evaluation and false-qualified risk | Prototype specification |
| [Research References](docs/RESEARCH-REFERENCES.md) | Best-practice sources and how they inform the product | Research record |

## Architecture decision proposals

- [ADR-0001 — Jetpack Compose + Material 3](docs/adr/0001-ui-framework-jetpack-compose.md)
- [ADR-0002 — Room + DataStore](docs/adr/0002-local-persistence-room-datastore.md)
- [ADR-0003 — Manual constructor injection first](docs/adr/0003-dependency-injection-manual-constructor.md)
- [ADR-0004 — sherpa-onnx / ONNX Runtime evaluation path](docs/adr/0004-on-device-ai-runtime-sherpa-onnx.md)

All four are **PROPOSED**, not yet approved for production adoption. See each ADR for validation gates.

## Instructions for AI agents and contributors

- Read the repository-root [AGENTS.md](AGENTS.md) before performing any task.
- [Technical Architecture](docs/05-technical-architecture.md) is the normative architecture source. Every AI-generated or human-written implementation must follow it.
- Open technology choices require an Architecture Decision Record and product-owner approval before implementation. Do not silently introduce a framework, SDK, backend, service, database, or network path.
- Read [AI Handoff](docs/AI-HANDOFF.md) when resuming work across sessions.

## Audit and source references

The complete documentation set, decision register, prototype specifications and external best-practice sources are linked above. See [Research References](docs/RESEARCH-REFERENCES.md) for the official Android, Google Play, LPMQ, AI evaluation and Indonesian privacy-law sources used in this revision.

The audit remediation, decision register, and prototype plans were squash-merged into `main` through PR #1. No Android or AI production source code has been added, and no prototype result is represented as passing.

## Delivery status

- Repository currently contains product/design documentation and prototype plans. It does not yet contain an Android application source tree, runnable Android prototype, AI model package, automated tests, or CI workflow.
- The next implementation gate is to approve and execute the Android and AI feasibility prototypes; production development remains conditional on their evidence and the decisions in the register.
- The product remains local-first: no cloud audio inference, no audio/transcript/phoneme/embedding upload, no hidden recording, no app-usage timeline, and no remote analytics/crash/advertising SDK in the baseline.
- A qualified Quran activity does not itself prove temporary app access. The timer starts only after the applicable access-release condition has been established; failed or unknown release state means no active countdown.
- Blocking Overlay remains a best-effort screen-level barrier, not OS package suspension or an unbypassable lock. Android user controls remain available.

## Recommended delivery sequence

1. Approve the decision owners and close the decisions that block the prototypes.
2. Execute the Android feasibility prototype on emulators and physical OEM devices.
3. Execute the AI comparison and validation protocol with qualified review and legally governed datasets.
4. Close Quran content rights, security, privacy and Play distribution reviews.
5. Freeze implementation architecture and start the product MVP only for features whose gates have passed.

## Working rules

- Treat the Decision Register as the single source of truth for undecided items.
- Do not convert an API capability, public model card, emulator result or assumed license into a production approval.
- Do not claim a test passed unless an evidence artifact exists.
- Make implementation changes on the relevant feature branch and merge through an explicitly reviewed PR. Never bypass `AGENTS.md` or the normative architecture in Document 05.
