# Mandatory Instructions for AI Agents and Contributors

**Applies to:** every AI assistant, coding agent, automated code-generation/refactoring tool, and human contributor working in this repository.  
**Priority:** mandatory repository rules. Read before planning, editing, generating code, reviewing, or opening a pull request.

## 1. Required reading before every task

Read these files in this order before making changes:

1. `AGENTS.md` — these working rules.
2. `README.md` — current product scope and delivery status.
3. `docs/05-technical-architecture.md` — the normative architecture baseline.
4. `docs/DECISION-REGISTER.md` — approved, open, blocked, and deferred decisions.
5. The relevant product specification(s), prototype plan(s), and research references.
6. `docs/AI-HANDOFF.md` — current project history and next actions.

At the beginning of a resumed session, verify live GitHub state (branch names and heads, open PRs, merge state). Do not treat this file as a substitute for checking the repository.

## 2. Source-of-truth and conflict rules

- **Product intent and explicit owner decisions:** the latest explicit decision from the product owner is authoritative. Record durable decisions in the relevant specification and Decision Register.
- **Product behavior:** `docs/01`–`docs/03` and the relevant feature specification define what the product must do.
- **Software structure and dependency rules:** `docs/05-technical-architecture.md` defines how code must be organized and how components may depend on one another.
- **Unresolved decisions:** `docs/DECISION-REGISTER.md` is the single source of truth. OPEN, BLOCKED, RECOMMENDED, or DEFERRED does not mean approved.
- **Session continuity:** `docs/AI-HANDOFF.md` records progress, but it must be checked against current GitHub state.

If two documents conflict, do not silently choose one. Explain the conflict, propose the smallest correction, and update the affected documents together after the product owner's direction is clear.

## 3. Mandatory architecture contract

Every implementation, prototype, refactor, test harness, and generated code change MUST conform to `docs/05-technical-architecture.md`.

The binding baseline is:

1. **Modular monolith.** Start with one native Android application and clear internal boundaries. Do not introduce microservices, a backend, or multiple deployable services for convenience.
2. **Native Android prototype in Kotlin.** The Android feasibility prototype is Kotlin-based as stated in its approved plan. Keep it small and isolated. Do not infer that all other framework/library choices are already approved.
3. **Layered dependency direction.** Presentation -> application/use cases -> domain contracts/rules. Data and Android platform adapters implement interfaces consumed inward. Domain rules must not depend on Android framework classes, UI classes, database APIs, model-runtime classes, or network clients.
4. **Package/component boundaries.** Keep presentation, application orchestration, domain focus, domain Quran activity, domain verification, domain progress, data/persistence, Android focus adapters, and Android audio adapters separate as defined in Document 05.
5. **One-way UI state flow.** UI renders state and sends user actions inward. UI must not own business rules, persistence, Android permission logic, overlay calls, or verification qualification decisions.
6. **Focus ownership.** Only the Focus Session Controller may create/revoke temporary access grants and own focus/timer transitions. Use explicit states and idempotent transitions. Never start a countdown until the documented access-release condition is confirmed.
7. **Verification isolation.** Local Recitation Verifier evaluates audio/content and returns a structured result. It must not call the focus controller, show/hide overlays, start timers, or grant access.
8. **Progress integrity.** Only approved qualified Quran activities advance verified progress. Tilawah and memorization remain independent. Prototype/manual test results cannot change production progress.
9. **Platform isolation.** Usage Access, overlay, microphone, scheduling, and other Android APIs stay behind narrow platform adapters. Domain/application code consumes app-owned interfaces and result types.
10. **Local-only user data.** User-generated and user-linked data stays on the user's device. No cloud inference, upload, remote diagnostics, telemetry, analytics, crash reporting, advertising SDK, user-data sync, or backend user profile. Asset/content downloads are a separate inbound flow and must never carry user data.
11. **Truthful failure states.** Failed, stale, unavailable, or unconfirmed platform/model operations are UNKNOWN/FAILED/UNCERTAIN as appropriate. Never convert missing evidence into success.
12. **Small, testable increments.** Pure domain rules first; platform adapters second; UI integration after their contracts are testable. Keep Android and AI prototype work on separate branches and PRs.

## 4. Do not make open technology choices silently

Document 05 and the Decision Register explicitly leave some implementation choices open, including UI toolkit, navigation, dependency-injection framework, database/encryption strategy, timer recovery details, audio pipeline, and AI runtime/model.

For an open choice:

1. Inspect requirements and current official documentation.
2. Compare a small number of realistic options against the product constraints.
3. Record the recommendation, trade-offs, version/license/security/network implications, and migration cost in a short Architecture Decision Record (ADR) under `docs/adr/`.
4. Mark it PROPOSED. Do not implement a choice that materially changes architecture until the product owner approves it.
5. After approval, mark the ADR ACCEPTED and update Document 05 and the Decision Register if necessary.

Never add a library, backend, framework, Gradle module, SDK, service type, network endpoint, or permission merely because it is familiar or convenient. Pin exact dependency versions; do not use dynamic versions such as `+`.

## 5. Privacy and security invariants

- Raw recitation audio, temporary buffers, transcripts, recognized words, phoneme sequences, embeddings, confidence values, verification results, Quran progress/history, selected-app identifiers, foreground observations, and user-linked diagnostics must not leave the device.
- Do not add network upload code, remote logging, crash-reporting/analytics SDKs, ad SDKs, device fingerprinting, cloud backups of user data, or user sync.
- Do not place recordings, private datasets, identifiers, app-usage records, tokens, credentials, or user diagnostics in GitHub or CI artifacts.
- Model/content assets may be downloaded only through an explicit, reviewed inbound-only flow. Verify the request does not transmit user data or stable user/device identifiers.
- Keep logs local, minimized, and free of personal content or selected package names.
- No unapproved microphone capture or hidden recording. Recording starts only after the user's explicit action and visible recording state.

## 6. Git and pull-request discipline

- Never implement directly on `main`. Use the assigned feature branch.
- Keep Android focus prototype and AI local evaluation separate.
- Before editing, confirm the feature branch is based on the latest intended `main`. Sync by fast-forward where possible; never force-push or overwrite unreviewed work.
- Do not merge a PR unless the product owner explicitly instructs the merge.
- Every implementation PR must include:
  - requirement/Decision Register IDs addressed;
  - affected architecture layers and components;
  - ADR links for any approved new technology or deviation;
  - tests run and actual results;
  - privacy/network boundary impact;
  - known limitations and evidence artifacts.
- A technical review by an AI is not an external specialist approval. Label reviews accurately.

## 7. Definition of done

A change is not complete merely because code was generated. Report:

- files and components changed;
- architecture compliance or approved ADR exceptions;
- build/test commands actually run and their outputs;
- offline/network-boundary evidence when relevant;
- remaining risks and untested conditions;
- links to the branch/PR/commit.

Never claim a build, test, benchmark, expert approval, licensing clearance, or platform approval succeeded without reproducible evidence.

## 8. If the current AI tool does not auto-read AGENTS.md

The AI must be explicitly instructed to read this file at the start of the task. The user can paste:

> Read AGENTS.md, README.md, docs/05-technical-architecture.md, docs/DECISION-REGISTER.md, and docs/AI-HANDOFF.md first. Follow the architecture and repository instructions before changing anything.

**Non-negotiable rule:** no AI or contributor may implement a different architecture silently. Propose an ADR and obtain approval first.
