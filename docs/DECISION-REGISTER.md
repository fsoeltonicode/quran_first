# Quran First — Decision Register

**Baseline date:** 27 December 2026  
**Status:** Working register for product-owner decision; recommendations are not approval until owner and evidence are recorded. Product-owner intent for fully local user-data handling is recorded under DEC-017.  
**Rule:** An unresolved item remains OPEN. Do not implement a preferred option as if it were approved.

## Decision states

- **OPEN:** no binding decision has been approved.
- **RECOMMENDED:** a preferred path is proposed but still needs owner approval or evidence.
- **BLOCKED:** implementation or release must not proceed until the stated evidence is available.
- **DECIDED:** approved by the named owner and recorded with rationale/date.
- **DEFERRED:** intentionally excluded from the current release, with no dependency hidden.

## Register

| ID | Decision | Current recommendation | Owner(s) | Evidence / closure condition | Gate | Status |
|---|---|---|---|---|---|---|
| DEC-001 | Android focus-control feasibility | Keep Blocking Overlay as an experiment, not a promise. Proceed only if real-device and Play-policy evidence passes. | Product + Android | Physical-device results across agreed OEM/API matrix; user-flow and policy review. | Before full focus implementation | BLOCKED |
| DEC-002 | Installed-app selection | Use the narrowest supported package visibility or user-mediated selection. Do not assume QUERY_ALL_PACKAGES approval. | Android + Product + Play policy reviewer | App-picker prototype and written policy assessment; inventory minimization evidence. | Before app-picker implementation | OPEN |
| DEC-003 | Foreground observation / background execution | Prefer lifecycle- and user-visible, policy-compliant observation. Evaluate an FGS only if justified; specialUse is a hypothesis requiring declaration/review, not an entitlement. | Android + Play policy reviewer | Android 15/16 behavior tests; FGS type analysis; Play declaration outcome; no hidden continuous work. | Before persistent monitor | BLOCKED |
| DEC-004 | Overlay behavior and access-state evidence | Treat overlay statuses as app-level observations; never claim OS attestation or guarantee all target interactions. | Android + Product | Attach/remove/visible/unknown state tests and touch/system-navigation results. | Before focus MVP | OPEN |
| DEC-005 | Timer semantics and duration options | Preserve access-release invariant. Decide duration choices, monotonic deadline strategy, reboot/clock-change recovery, and extension rules. | Product + Android | Approved policy; deterministic state-machine tests; reboot and clock-change test evidence. | Before timer implementation | OPEN |
| DEC-006 | Authoritative Quran text source | Prefer LPMQ Qur'an Kemenag API for MSI Usmani/Hafs, subject to written terms. No scraping undocumented endpoints. | Product + Quran content owner + Legal | Written confirmation of commercial use, API terms, fee, caching/offline, redistribution, attribution, update and access. | Before content integration | BLOCKED |
| DEC-007 | Page-to-ayah map | Enable page selection only when a verified, authorized MSI Usmani page map is obtained. | Quran content owner + Legal | Source, exact layout profile, rights, completeness tests, checksum, expert confirmation. | Before page selection | BLOCKED |
| DEC-008 | Sequential journey chunk/cursor | Keep last-completed passage separate from sequential cursor. Define chunking, gaps, repetitions, manual passage effects and journey completion. | Product + Quran content owner | Written business rules and examples with edge cases. | Before sequential progress build | OPEN |
| DEC-009 | Progress metrics and calendar | Keep tilawah and memorization separate. Define count units, week start, local-date grouping and timezone-change behavior. | Product | Metric dictionary and acceptance examples for DST/timezone/year boundaries. | Before reports build | OPEN |
| DEC-010 | AI model/runtime baseline | Compare compact Quran ASR tiny vs small with a reviewed local runtime; neither is a tajwid judge by default. | ML + Android + Legal | Exact revisions/checksums, weight/code/runtime/tokenizer/license/provenance audit; offline/network tests; device benchmark. | Before model packaging | OPEN |
| DEC-011 | Qualification policy | Define separate tilawah and memorization policies with qualified Quran reviewers; uncertainty is not a pass. | Product + Qualified Quran reviewers | Approved rubric for completion, partial reading, accepted variants, waqf/resumption, retries, and feedback categories. | Before automatic qualification | BLOCKED |
| DEC-012 | AI quality threshold and challenge set | Pre-register false-qualified risk target, challenge-set size and statistical method before the final test. | ML + Product + Quran reviewers | Speaker/session-disjoint partitions; held-out set; confidence intervals; subgroup and calibration reports; signed approval. | Before AI can affect access | BLOCKED |
| DEC-013 | Tajwid/pronunciation features | Do not enable initially unless each feature is separately annotated, calibrated and approved. ASR text-match is not pronunciation assessment. | Quran reviewers + ML | Per-feature ground truth, false-flag and miss rates, accepted variants, user copy approval. | Before feature enablement | DEFERRED |
| DEC-014 | Local data store and encryption | Use app-private local storage; choose DB, encryption, Android Keystore lifecycle and recovery based on threat model. | Android + Security | ADR, threat model, key-loss tests, migration/corruption tests, storage review. | Before user data implementation | OPEN |
| DEC-015 | Backup, retention, deletion and export | Keep sensitive app data out of automatic backup/transfer until explicit design; implement transparent deletion/reset. | Product + Privacy + Android | Approved retention schedule, backup rules on supported APIs/OEMs, deletion and restore tests. | Before production | OPEN |
| DEC-016 | Controller, lawful basis and Indonesian privacy | Identify controller, lawful basis per purpose, privacy contact, rights process, DPIA need, breach response, and PP 33/2026 transition. | Legal/Privacy + Product | Indonesian legal review against official texts effective at release; signed DPIA decision; public notice. | Before beta/public release | BLOCKED |
| DEC-017 | Telemetry / third-party SDK policy | Baseline remains no remote analytics/crash reporting/ads; every SDK and model component must be network-audited. | Privacy + Security + Product | Release SBOM, data-flow review, network capture, manifest review, no prohibited egress. | Every build/release | DECIDED — baseline prohibition |
| DEC-018 | Minimum OS / device hardware | Set minSdk and hardware floor separately from targetSdk. Target API must be rechecked at submission. | Android + Product | Device matrix and model performance measurements on lowest supported device. | Before implementation freeze | OPEN |
| DEC-019 | iOS timing | Keep iOS as a later, separate feasibility assessment; do not assume Android permissions or enforcement transfer. | Product | Android decision and separate Family Controls entitlement/UX assessment. | Later platform | DEFERRED |
| DEC-020 | MVP monetization / price | Commercial distribution intent is assumed in model rights review but the exact price/subscription model is not decided here. | Product + Business | Product-owner decision; commercial use cannot be inferred as free. | Before public store listing | OPEN |
| DEC-021 | Architecture conformance for all AI agents and contributors | Make Document 05 the normative architecture source; require root AGENTS.md, inward dependency direction, local-only user data, and an approved ADR before any deviation or unresolved framework choice is implemented. | Product owner + Android lead | Root AGENTS.md and Document 05 updated; every implementation PR includes architecture compliance checklist. | Every implementation change | DECIDED — 27 Dec 2026 |
| DEC-022 | Android UI framework | Prefer Jetpack Compose + Material 3 with UDF, screen-level ViewModels, lifecycle-aware StateFlow collection; XML Views remain an option only for justified platform interop. | Product owner + Android lead | ADR-0001 accepted after RTL/Arabic, accessibility, UI tests and low-tier-device validation. | Before production UI implementation | RECOMMENDED — ADR proposed |
| DEC-023 | Local persistence | Prefer Room for relational activity/progress/focus data and DataStore for small preferences; do not put all relational state in DataStore. | Product owner + Android/data lead | ADR-0002 accepted after migration, transaction, recovery, backup and query tests; encryption/backup separate. | Before production data implementation | RECOMMENDED — ADR proposed |
| DEC-024 | Dependency injection | Start prototype with manual constructor injection and explicit composition root; evaluate Hilt if graph/entry-point/lifecycle complexity grows; Koin remains an alternative. | Product owner + Android lead | ADR-0003 accepted after graph complexity and lifecycle test evidence. | Before DI framework adoption | RECOMMENDED — ADR proposed |
| DEC-025 | Android local AI runtime | Evaluate sherpa-onnx / ONNX Runtime first with Quran-ASR tiny/small artifacts; CPU baseline before XNNPACK/NNAPI/QNN. LiteRT remains a comparator only if the model can be converted without unacceptable parity/operator loss. | Product owner + ML/Android lead | ADR-0004 accepted after exact model/runtime revision and licenses, offline network audit, real-device latency/memory/thermal/accuracy reports. | Before model packaging | RECOMMENDED — ADR proposed |

## Recorded product-owner direction

**27 December 2026 — DEC-017 (local-data boundary):** The product owner confirms the product direction that user-generated and user-linked data must remain on the user's device. This includes recitation audio and temporary buffers, transcripts, phoneme/embedding representations, verification outcomes, Quran activity/progress history, selected-app identifiers, focus state, and usage observations. The baseline excludes cloud inference, remote analytics, crash reporting, advertising SDKs, and remote diagnostics. Any future proposal to transmit user data requires a new explicit product decision, threat-model review, and privacy/security assessment; it is not implicitly permitted by asset downloads or content updates.

This records product direction only. It is **not** a legal opinion, a regulatory sign-off, or evidence that a future build has been network-audited. DEC-016 remains BLOCKED until the release-stage obligations and applicable Indonesian legal requirements are reviewed by the responsible owner.

### Recorded architecture instruction

**27 December 2026 — DEC-021:** The product owner directs that every AI agent and contributor must follow the architecture defined in `docs/05-technical-architecture.md`. Root `AGENTS.md` is mandatory task guidance. Architectural deviations and unresolved framework/library selections require a documented ADR and owner approval before implementation.

## Approval record template

For each decision moved to DECIDED, record:

- Decision ID and final choice.
- Decision owner and approvers (including Quran reviewer / privacy / policy role where applicable).
- Date and version.
- Evidence links, test build, device/model matrix, or written permission.
- Rationale and rejected alternatives.
- Product, privacy, security, licensing and operational consequences.
- Conditions that would trigger reopening.

## Decision rule

Do not resolve a decision by convenience, model defaults, API availability, or an undocumented assumption. A decision that affects app blocking, Quran content integrity, automated qualification, personal data, or distribution requires evidence and the relevant human owner.

## Research references

- Android architecture recommendations: https://developer.android.com/topic/architecture/recommendations
- Android UsageStatsManager: https://developer.android.com/reference/android/app/usage/UsageStatsManager
- Android special permission request flow: https://developer.android.com/training/permissions/requesting-special
- Android 15 behavior changes: https://developer.android.com/about/versions/15/behavior-changes-15
- Android 16 behavior changes: https://developer.android.com/about/versions/16/behavior-changes-16
- Android foreground service types: https://developer.android.com/develop/background-work/services/fgs/service-types
- Google Play foreground service requirements: https://support.google.com/googleplay/android-developer/answer/13392821?hl=en
- Google Play QUERY_ALL_PACKAGES policy: https://support.google.com/googleplay/android-developer/answer/10158779
- LPMQ Qur'an Kemenag API portal: https://quran-api.lpmqkemenag.id/
- Indonesia UU PDP: https://peraturan.bpk.go.id/Details/229798/uu-no-27-tahun-2022
- Speaker/session-disjoint ASR evaluation: https://arxiv.org/abs/2208.12888
- On-device Quran recitation research: https://aclanthology.org/2026.arabicnlp-main.30.pdf
- Quranic pronunciation benchmark: https://www.isca-archive.org/interspeech_2025/elkheir25b_interspeech.pdf
