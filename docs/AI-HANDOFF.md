# AI Handoff — Quran First

**Last updated:** 27 December 2026 — architecture governance added  
**Purpose:** Persistent handoff for the next AI/developer session. Read this file first, then verify the live GitHub state before changing anything.

---

## 1. Mission

Continue building **Quran First**, a local-first Android app that helps an adult user build a Quran-reading/memorization habit and manage access to selected distracting apps.

The two technical questions are deliberately separated:

1. **Android focus feasibility:** Can an ordinary Android app reliably and honestly provide a best-effort blocking overlay on selected apps?
2. **Local Quran recitation verification:** Can a compact model assess passage/content coverage locally, with a sufficiently low false-qualified risk?

Do not jump directly to a production app. Prove feasibility with small, isolated prototypes first.

## 1A. Mandatory architecture governance

Every AI agent and contributor must read the repository-root `AGENTS.md` before working. It is mandatory, not optional context. The normative architecture is `docs/05-technical-architecture.md`.

- Follow modular-monolith and layered boundaries.
- Keep dependencies pointing inward; domain logic stays pure Kotlin.
- Keep presentation, focus, Quran activity/progress, local verification, data, and Android adapters separate.
- The verifier must never directly unlock selected apps or control overlays/timers.
- Keep all user-generated and user-linked data on-device.
- Do not choose open frameworks/libraries by installing them first. Use an ADR under `docs/adr/` and obtain owner approval.
- Every implementation PR must include the architecture compliance checklist from Document 05.
- Do not claim a build, test, specialist review, legal approval, licence clearance, or device result without evidence.

If the next AI environment does not auto-read `AGENTS.md`, explicitly direct it to read `AGENTS.md`, `README.md`, `docs/05-technical-architecture.md`, `docs/DECISION-REGISTER.md`, and this handoff before any work.


## 2. Repository and verified Git state

Repository: https://github.com/fsoeltonicode/quran_first  
Default branch: `main`

### Completed in this session

- Reviewed PR #1, including the README, product specifications 01–10, Decision Register, Android prototype plan, AI verification prototype plan, and research references.
- Recorded the product owner's direction that user-generated and user-linked data must remain on the user's device.
- Clarified the status of the privacy document: the product privacy baseline is approved; legal/regulatory approval is not claimed as completed.
- Checked relative Markdown links across all 15 files in PR #1; no broken internal file links were found.
- Added a technical-documentation review note to PR #1. This was an AI-assisted review, not an external human specialist sign-off.
- Squash-merged PR #1 into `main`.
- Added root `AGENTS.md` as mandatory instructions for every AI agent/contributor.
- Promoted `docs/05-technical-architecture.md` to the normative architecture baseline, including layer ownership, dependency rules, open technology choices, ADR governance, testing requirements, and a compliance checklist.
- Recorded DEC-021 in the Decision Register: every AI and contributor must follow the agreed architecture; deviations require an approved ADR.
- Updated README and this handoff to point future AI sessions to the mandatory architecture instructions.

PR #1: https://github.com/fsoeltonicode/quran_first/pull/1  
Merge commit: `e6c8641b15063a909edfbd2d790b8d03baf390c2`  
Merge message: `docs: audit remediation and prototype plans`

### Branches created

- `feat/android-focus-prototype`
- `feat/ai-local-evaluation`

Both were created from the merge commit above and were verified to have the same SHA as `main` at creation time. They did not contain prototype code yet.

### Outstanding branch housekeeping

The old branch `docs/audit-remediation-prototype-plan` was **not deleted**. PR #1 is merged, so its work is already in `main`, but the branch ref remains on GitHub. The previous GitHub connection did not expose a delete-branch operation. Do not assume this branch has disappeared; delete it later through GitHub UI or a supported GitHub ref-delete operation. Do not delete `main` or either prototype branch.

### What is not yet done

- No runnable Android app or Android prototype code.
- No runnable AI evaluation harness or packaged AI model.
- No CI workflow or automated app build/test pipeline.
- No physical-device/OEM validation.
- No completed AI benchmark, curated dataset, or final qualification threshold.
- No network-capture proof that a future build emits zero user data.
- No external Android specialist review, qualified Quran reviewer sign-off, Play Console approval, or legal sign-off.
- No production release is approved.

Never describe any of these as completed unless there is new evidence in the repository or test artifacts.

---

## 3. Product rules that must not be broken

### 3.1 Local-only user-data boundary

The product owner's explicit product direction is that **user-generated and user-linked data must never leave the user's device**.

This includes, at minimum:

- Raw recitation audio and temporary audio buffers/files.
- Transcripts, recognized words, phoneme sequences, embeddings, confidence values, and voice-derived representations.
- Verification outcomes linked to a user or passage.
- Quran activity history, memorization/tilawah progress, and focus-session state.
- Selected app package identifiers and foreground-app observations.
- User/device-linked diagnostics.

Baseline prohibitions:

- No cloud audio inference or upload for transcription, scoring, debugging, support, model training, or review.
- No analytics, remote crash reporting, advertising SDKs, device fingerprinting, hidden telemetry, cloud sync, or user profile backend.
- No app-usage timeline and no inspection of covered third-party app screen contents.
- No automatic export of user data or real recordings to GitHub, CI, issue trackers, or model providers.

Static Quran content or model assets may be downloaded **to** the device only through an explicitly reviewed flow. Such downloads must not carry user recitations, transcripts, app usage, progress, or unnecessary user identifiers. Verify network behavior rather than relying on a library/model-card claim.

For prototype tests, use synthetic/sample data or properly authorized local test recordings. Keep real recordings and any identifiable data out of the repository.

The owner has said that privacy-law work is not the priority because the app should not send user data outside the phone. Respect the implementation priority: build and prove a strict local-only architecture; do not let speculative legal discussion derail prototype work. However, do not claim that local-only processing automatically removes every legal obligation or falsely mark legal review as completed. Keep any release-stage legal/policy item accurately recorded.

### 3.2 Focus-control invariant

A qualified Quran activity does **not** by itself prove that temporary access to selected apps is available.

The access timer starts only after the applicable access-release condition is confirmed:

- When a selected app is foregrounded and an overlay was confirmed visible during the current pending-focus session: remove it and confirm the best available app-level removal/state checks.
- When a selected app is foregrounded but no overlay was ever confirmed visible in that pending session: keep access limited/unknown; do not start the timer.
- When no selected app is foregrounded: confirm no overlay is attached or scheduled and required capabilities are ready.

If the release state is failed or unknown, do not show an active countdown. A requested overlay operation is not proof that it succeeded.

The overlay is a **best-effort screen-level barrier**, not OS package suspension, not a guaranteed lock, and not an unbypassable restriction. Android navigation, protected system screens, permission revocation, force-stop, and uninstall remain available.

### 3.3 Quran and AI integrity

- Initial recitation target: Hafs 'an 'Asim, MSI Usmani reference, subject to source/content rights confirmation.
- ASR/content matching is not Tajwid assessment and is not a religious ruling.
- Do not let an unconstrained language model autocorrect an expected verse and then count that corrected output as evidence of a correct recitation.
- A real qualification policy requires qualified Quran reviewers and a locked, independently evaluated test set.
- AI prototype results must never grant app access or update production verified progress.
- Prototype outcomes: `PROTOTYPE_MATCH`, `PROTOTYPE_MISMATCH`, `PROTOTYPE_UNCERTAIN`, `TECHNICAL_FAILURE`.
- Uncertainty is a valid outcome, not a pass.

---

### Current ADR proposals (27 December 2026)

Four ADRs were added on the Android prototype branch. They are recommendations, not ACCEPTED decisions:

- `docs/adr/0001-ui-framework-jetpack-compose.md`
- `docs/adr/0002-local-persistence-room-datastore.md`
- `docs/adr/0003-dependency-injection-manual-constructor.md`
- `docs/adr/0004-on-device-ai-runtime-sherpa-onnx.md`

Read each ADR before choosing these frameworks. Keep status PROPOSED until the validation criteria and owner approval are recorded. Do not install or wire a library merely because an ADR recommends it.

## 4. Source-of-truth documents

Read these before implementation, in this order:

1. `AGENTS.md` — mandatory instructions for every AI agent/contributor.
2. `README.md` — product summary and current delivery status.
3. `docs/05-technical-architecture.md` — normative architecture source; mandatory conformance.
4. `docs/01-product-vision.md`
5. `docs/02-user-flow.md`
6. `docs/03-product-requirements.md`
7. `docs/04-android-first-platform-assessment.md`
8. `docs/06-quran-data-progress-specification.md`
9. `docs/07-ai-recitation-verification-specification.md`
10. `docs/08-ui-ux-specification.md`
11. `docs/09-data-privacy-specification.md`
12. `docs/10-testing-release-plan.md`
13. `docs/DECISION-REGISTER.md` — single source of truth for open decisions.
14. `docs/PROTOTYPE-ANDROID-FEASIBILITY.md` — Android experiment plan.
15. `docs/PROTOTYPE-AI-VERIFICATION.md` — AI evaluation plan.
16. `docs/RESEARCH-REFERENCES.md` — external sources and research provenance.

Do not silently override a product requirement or close a Decision Register item without its stated evidence and owner decision.

---

## 5. Next work — priority A: Android prototype

**Work on:** `feat/android-focus-prototype`  
**Do not commit prototype code directly to `main`.** Create a focused PR when a coherent, buildable increment is ready.

Before coding:

1. Re-read the Android prototype plan and Android platform assessment.
2. Fetch the latest `main` and check this branch's current head. If this handoff file or any later change is on `main` but not on the feature branch, fast-forward/sync the feature branch before work; preserve any existing feature commits.
3. Check current official Android documentation for the exact target SDK/API behavior before choosing service types or background execution design.

Implementation direction:

- Use a small native Kotlin Android project. Keep this feasibility prototype separate from production modules.
- Start with capability/status UI and a developer-only fixed test package allowlist. Do not present the allowlist as the final app picker.
- Test the narrowest package visibility or user-mediated selection. Do not add `QUERY_ALL_PACKAGES` by default.
- Test `UsageStatsManager` / `UsageEvents` for foreground observations with bounded lookback, deduplication, and explicit stale/unknown states.
- Test `SYSTEM_ALERT_WINDOW` and `TYPE_APPLICATION_OVERLAY`. Expose honest states such as requested, attached, visible, removed, failed, and unknown.
- Implement the focus state machine as pure Kotlin logic with deterministic unit tests before coupling it to Android services.
- Persist only user-selected package identifiers and minimum focus state in app-private storage. Foreground observations should be transient; do not make an app-usage timeline.
- Use a clearly labelled test-only manual qualification action to exercise the timer. Exclude it from production builds. Do not add real recitation/AI qualification to this prototype.
- Test process death, reboot, clock changes, capability revocation, force-stop, battery restrictions, delayed/missing UsageEvents, overlay attach/remove failures, screen off/on, and selected app already in foreground.
- Test at least the relevant Android 15 and Android 16 behaviors, emulators, and representative physical OEM devices before any feasibility claim.

Hard prohibitions:

- Do not use AccessibilityService as a shortcut.
- Do not require Device Owner, Profile Owner, MDM, or enterprise enrollment.
- Do not create a hidden permanent polling loop or assume an FGS can always start/run.
- Do not rely on `specialUse` as an automatic permission; treat it as a hypothesis requiring current platform and distribution-policy review.
- Do not obstruct Home, Back, Overview, system UI, permission revocation, force-stop, or uninstall.
- Do not claim that Usage Access blocks apps. It only provides usage/foreground observation.

Android prototype done criteria:

- Reproducible Gradle build instructions and successful build evidence.
- Unit tests for focus/timer invariants, including unknown/failure paths.
- A manual test matrix with OS/API, OEM/model, permissions, observation latency, overlay outcome, process/lifecycle state, and known limitations.
- Evidence artifacts contain no personal data or selected app names.
- A written go/no-go report with limitations. A successful emulator run alone is not enough for a product feasibility claim.

---

## 6. Next work — priority B: local AI evaluation prototype

**Work on:** `feat/ai-local-evaluation`  
Keep this work isolated from Android focus control. Do not let an AI output unlock selected apps.

Implementation direction:

- Build a local/offline evaluation harness before embedding a model in an app.
- Compare compact Quran ASR candidates such as Abdou Quran-ASR tiny and small only after pinning exact revisions and auditing every artifact: model weights, tokenizer/vocabulary, runtime/native binaries, conversion tools, dependencies, training/data provenance, and license.
- ASR is a passage/content baseline only. Treat pronunciation, phoneme and Tajwid assessment as separate work with separate evidence.
- Keep train, development, calibration, and final held-out test sets speaker-disjoint; separate sessions/passages where practical. Lock the final set before evaluation.
- Use natural learner recordings plus controlled coverage examples. Do not let synthetic/planted errors dominate the test set.
- Use qualified Quran reviewers for ground truth and adjudication, especially for ambiguous accepted variants, waqf and resumption.
- Pre-register challenge-set size and acceptance criteria before the final test. Report false-qualified outcomes with counts and confidence intervals. Also report false-not-qualified, uncertain, technical failure, class-level precision/recall, calibration, subgroup limitations, and sample sizes.
- Benchmark offline latency, memory, package size, thermal behavior, and battery on representative low/mid/high Android devices.
- Network-disabled inference must be demonstrated. No user data or voice-derived data may leave the device.

AI prototype done criteria:

- Reproducible local evaluation script/environment.
- Exact model/runtime/artifact manifest with checksums and license notes.
- Dataset/source/consent/label governance record without storing private audio in Git.
- Speaker/session partition manifest and locked held-out challenge set.
- Metrics report with confidence intervals and documented limitations.
- No production `QUALIFIED` output and no connection to access control.

---

## 7. Git and delivery rules for the next AI

1. Start by checking live GitHub branch heads, PR state, and the working tree. This handoff may become stale.
2. Use the relevant feature branch only. Never mix Android and AI implementation in one PR.
3. Do not modify `main` directly for implementation.
4. Keep PRs small, buildable, testable, and traceable to a requirement or Decision Register item.
5. Update relevant documentation and evidence when behavior or a decision changes.
6. Never put secrets, API tokens, private recordings, personal data, or user diagnostics in GitHub.
7. Do not add backend, cloud inference, analytics, crash reporting, ads, or sync without a new explicit product decision. The default is no user-data egress.
8. Do not claim tests, expert approvals, licensing permissions, or policy approvals without evidence.
9. Do not merge implementation PRs unless the user explicitly asks for the merge.
10. Keep the user informed in Indonesian. Explain blockers honestly and make the smallest practical next step.

## 8. First actions when resuming

1. Read `AGENTS.md`, `README.md`, `docs/05-technical-architecture.md`, `docs/DECISION-REGISTER.md`, and this file.
2. Verify the live GitHub state; do not assume branch refs are unchanged.
3. Confirm whether `docs/audit-remediation-prototype-plan` has been deleted. If not, it is safe to remove because PR #1 is merged; use a supported branch-delete operation or give the user the GitHub UI steps.
4. Sync both feature branches with the latest `main` without discarding work.
5. Begin with the Android feasibility prototype, unless the user explicitly changes the priority.
6. Create a PR and report build/test evidence, limitations, and go/no-go recommendation.

**End of handoff.**
