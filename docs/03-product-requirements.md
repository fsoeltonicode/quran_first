# Product Requirements

**Status:** Initial draft  
**Parent documents:** [Product Vision](01-product-vision.md) · [User Flow](02-user-flow.md)

## 1. Purpose

This document defines what Quran First must do for its initial product release and how we will know whether each capability works.

It translates the product vision and user flow into testable requirements. Android is the prioritized first platform direction, while implementation details remain in the platform and architecture documents. This document does not invent Quran-verification thresholds that have not yet been approved.

## 2. Product scope

The initial product has two connected pillars:

1. **Focus control:** users choose apps for best-effort Blocking Overlay coverage, complete a qualifying Quran activity, receive temporary access after the applicable release condition is established, and have the overlay attempted again over a selected app at expiry.
2. **Progress visibility:** users can review their Quran activity history and simple daily and weekly progress summaries.

The product is for adults using their own personal devices. Android is prioritized for the first implementation; iOS remains a possible later platform. Android release readiness remains conditional on the feasibility gates in the platform assessment.

## 3. Requirement language

- **MUST** means required for the initial product.
- **SHOULD** means strongly preferred, but may depend on platform capability or implementation evidence.
- **OPEN** means a product decision is still required. It must not be silently treated as a requirement or assumed to be resolved.

Each requirement has an identifier so it can be linked to design, implementation, and testing later.

## 4. Onboarding and permission experience

Permission setup is a core product requirement. Users must not be left to work through generic technical instructions when a more direct system-supported path exists.

### Requirements

| ID | Priority | Requirement |
|---|---|---|
| PERM-01 | MUST | On first setup, Quran First MUST explain the purpose of the setup and guide the user through one coherent checklist. |
| PERM-02 | MUST | Before requesting a permission or protected capability, Quran First MUST explain in plain language what it enables and why it is needed. |
| PERM-03 | MUST | Quran First MUST check the current permission/capability state before asking the user to enable it. Already available permissions MUST NOT be requested again unnecessarily. |
| PERM-04 | MUST | Quran First MUST use the most direct system-supported activation path available: an in-context system prompt, native picker, or a link to the most specific relevant Settings page. |
| PERM-05 | MUST | Generic, multi-step Settings instructions MUST NOT be the default when a direct system prompt, picker, or relevant Settings handoff is available. Instructions may be provided as a fallback when the platform offers no direct route. |
| PERM-06 | MUST | When the user returns to Quran First from a system permission screen, the app MUST re-check the relevant state and update the checklist automatically. The user must not need to rely solely on a manual “I enabled it” button. |
| PERM-07 | MUST | Each required capability MUST have a clear status, such as ready, action required, or unavailable/restricted. The interface MUST NOT show a capability as ready until its state has been verified. |
| PERM-08 | MUST | Quran First MUST request only permissions that are necessary for the selected platform implementation and the features the user is setting up or using. |
| PERM-09 | MUST | If a user declines, revokes, or cannot grant a permission, Quran First MUST explain the impact and offer a retry or a supported alternative where possible. It MUST NOT claim that a feature is active when it is not. |
| PERM-10 | MUST | Quran First MUST respect operating-system authorization. It MUST NOT attempt to bypass, secretly grant, or misrepresent a protected permission. |
| PERM-11 | SHOULD | The user SHOULD be able to resume an incomplete setup checklist without repeating steps that have already succeeded. |
| PERM-12 | MUST | Permission setup MUST be evaluated as part of first-platform selection, including the number of system prompts, Settings handoffs, approval dependencies, and recovery paths. |

### Permission inventory

For the Android Blocking Overlay prototype, Usage Access and Display over other apps are candidate special accesses. Quran First MUST explain each separately, request them only when the relevant focus-control feature is being configured, and verify their state when the user returns from Settings. The final permission inventory remains subject to prototype results and policy review. The product MUST NOT request a broad permission simply because it is convenient for implementation.

For every permission or protected capability identified during platform design, the team must record:

- the product feature that requires it;
- why it is necessary;
- whether the system provides a direct prompt, picker, or Settings handoff;
- how Quran First checks whether it is active;
- what happens when the user denies or revokes it; and
- whether distribution, entitlement, store-policy, or declaration approval is required.

## 5. App selection and focus settings

| ID | Priority | Requirement |
|---|---|---|
| APP-01 | MUST | The user MUST be able to select which supported apps Quran First should restrict. |
| APP-02 | MUST | The user MUST be able to review and change the selected-app list from within Quran First. |
| APP-03 | MUST | The user MUST be able to configure the temporary access duration that applies after a Quran task qualifies. |
| APP-04 | MUST | The interface MUST describe this setting as access time after successful verification, not as the time apps remain locked. |
| APP-05 | MUST | Quran First MUST show which apps are selected and whether focus control is ready to operate on the device. |
| APP-06 | MUST | Quran First MUST explain when the operating system or a missing permission prevents an app from being selected or restricted. |
| APP-07 | MUST | If no supported app is selected, Quran First MUST explain that focus control is not configured and MUST NOT imply that selected apps are being restricted. |

The available duration options, minimum and maximum values, and whether the user can override the duration for an individual activity are **OPEN** decisions.

## 6. Quran activity: tilawah and memorization

| ID | Priority | Requirement |
|---|---|---|
| QUR-01 | MUST | The user MUST be able to start a tilawah activity. |
| QUR-02 | MUST | The user MUST be able to start a memorization submission activity. |
| QUR-03 | MUST | The app MUST make it clear which activity type the user is performing. |
| QUR-04 | MUST | Quran recitation verification MUST initially target Hafs 'an 'Asim. |
| QUR-05 | MUST | The app MUST provide a clear indication when it is recording or processing a recitation and when the submission is complete. |
| QUR-06 | MUST | Audio used for AI verification MUST be processed on the user's device. Quran audio MUST NOT be uploaded for cloud inference. |
| QUR-07 | MUST | The app MUST show the verification outcome in language understandable to a non-technical user. |
| QUR-08 | MUST | The app MUST distinguish an attempted activity from an activity that passed verification. |
| QUR-09 | MUST | Tilawah and memorization activity records MUST remain distinguishable in history and progress. |
| QUR-10 | MUST | The user MUST be able to choose a passage by selecting a surah and a starting and ending ayah. |
| QUR-11 | MUST, conditional on verified content availability | The user MUST be able to choose a starting and ending page only when an authorized, verified page map for the selected MSI Usmani content package is installed. If the map is unavailable, page selection MUST be disabled with an explanation; the app MUST NOT guess page boundaries or substitute another edition. |
| QUR-12 | MUST | The user MUST be able to choose an ordered reading or memorization journey from the beginning of the Quran through to the end. |
| QUR-13 | MUST | The user MUST be free to choose any valid surah/ayah range or any page range currently supported by an authorized, verified page map without being forced to follow the full-Quran sequence. |

The selected content direction is MSI type Usmani using Hafs 'an 'Asim, as specified in Document 6. The exact content/API version, the availability and rights for the page-to-ayah map, supported recording length, and detailed interaction for each activity remain open.

## 7. Verification outcome and qualification

A verification result and the decision to grant temporary app access are related but distinct concepts. A technical result must not automatically grant access unless it satisfies the product's approved qualification policy.

| ID | Priority | Requirement |
|---|---|---|
| VER-01 | MUST | Each activity attempt MUST have a recorded outcome: QUALIFIED, NOT_QUALIFIED, UNCERTAIN, TECHNICAL_FAILURE, or CANCELLED. The verifier produces the first four assessment outcomes; CANCELLED is recorded by the activity/application layer when the user cancels before a qualifying result is produced. |
| VER-02 | MUST | NOT_QUALIFIED, UNCERTAIN, TECHNICAL_FAILURE, and CANCELLED outcomes MUST NOT trigger automatic app access or advance verified Quran progress. |
| VER-03 | MUST | The user MUST receive a concise explanation of the result or the reason the app could not determine it, to the extent supported by the verifier. |
| VER-04 | MUST | The app MUST preserve the distinction between verification outcome and access-release outcome. |
| VER-05 | OPEN | The qualification policy for imperfect-but-mostly-correct recitation, partial completion, retries, and required completion actions must be explicitly approved before implementation is treated as complete. |
| VER-06 | OPEN | Exact verification thresholds, supported feedback detail, and the handling of low-confidence results must be defined and validated against the chosen Quran reference and verification engine. |

No numerical accuracy threshold or “good enough” recitation policy is established by this document.

## 8. Temporary access and focus restoration

| ID | Priority | Requirement |
|---|---|---|
| FOCUS-01 | MUST | While a Quran task is pending, when a selected app is detected in the foreground, Quran First MUST attempt to display its Blocking Overlay over that app, subject to granted permissions and Android behavior. This is a best-effort screen-level barrier; it does not suspend or disable the selected app. |
| FOCUS-02 | MUST | Only a Quran activity that satisfies the approved qualification rules may trigger temporary access. |
| FOCUS-03 | MUST | After qualification, Quran First MUST request removal of any Blocking Overlay confirmed visible during the current pending-focus session. If a selected app is foregrounded but no overlay was ever confirmed visible during that session, the app MUST NOT treat overlay absence as a successful release. If no selected app is foregrounded, the controller MUST verify that no overlay is attached or scheduled and that required focus-control capabilities remain ready. |
| FOCUS-04 | MUST | The configured access timer MUST start only after the applicable access-release condition is established. If a selected app is foregrounded and a Blocking Overlay was confirmed visible during the current pending-focus session, the controller MUST confirm its removal and pass the documented best-available app-state checks. If a selected app is foregrounded but no overlay was ever confirmed visible during that pending-focus session, the absence of an overlay MUST NOT be treated as successful release; the timer MUST remain inactive and focus status MUST be limited/unknown. If no selected app is foregrounded, the controller MUST confirm that no overlay is attached or scheduled to cover a selected app and that the required focus-control capabilities remain ready. If the applicable condition or capability state is failed or unknown, the timer MUST NOT be shown as active. |
| FOCUS-05 | MUST | The timer MUST represent elapsed access duration, not only time spent actively using one of the selected apps. |
| FOCUS-06 | MUST | While temporary access is active, the user MUST be able to see the remaining access time in Quran First. |
| FOCUS-07 | MUST | When the configured duration expires, Quran First MUST return to the pending focus state and attempt to display the overlay over a selected app that is currently in the foreground, or when a selected app is next detected in the foreground. |
| FOCUS-08 | MUST | Quran First MUST distinguish an overlay that is displayed from an overlay that failed or whose state is unknown. It MUST NOT claim that the selected app is covered when this has not been established. |
| FOCUS-09 | MUST | A verification result alone MUST NOT be presented as proof that the overlay was successfully hidden or that the selected app is available. |
| FOCUS-10 | MUST | The app MUST communicate when Usage Access, overlay access, background execution, or device behavior prevents reliable focus control. |
| FOCUS-11 | OPEN | Recovery behavior for overlay display failure, overlay removal failure, device restart, force-stop, permission revocation, and operating-system background restrictions must be specified for the selected Android versions. |
| FOCUS-12 | MUST | The Blocking Overlay MUST cover the selected app's usable activity area and receive touch input so that normal taps cannot interact with the covered app while the overlay is visible. |
| FOCUS-13 | MUST | The Blocking Overlay MUST NOT provide an in-overlay close, dismiss, or skip control while a Quran task is pending. It MUST NOT interfere with Android system navigation or prevent the user from revoking permissions, stopping, or uninstalling Quran First. |
| FOCUS-14 | MUST | The prototype MUST test selected-app launches from the launcher, recent-apps screen, and notifications that open the selected app. Detection delay and any momentary exposure of the selected app MUST be measured. |
| FOCUS-15 | MUST | Quran First MUST explain that direct notification actions that do not open the selected app, and critical Android system screens, are not guaranteed to be covered by the overlay. |

The Android prototype uses Usage Access to detect a selected app in the foreground and Display over other apps permission to show the Blocking Overlay. This design is not an operating-system app suspension. Quran First MUST NOT promise an absolute or unbypassable app lock.

## 9. Activity history, progress, and reports

Progress and reporting are part of the initial product, but the first version should remain focused and easy to understand.

| ID | Priority | Requirement |
|---|---|---|
| PROG-01 | MUST | Quran First MUST keep a dated history of Quran activities performed by the user. |
| PROG-02 | MUST | Each history record MUST identify whether it was tilawah or memorization. |
| PROG-03 | MUST | Each history record MUST distinguish attempted, verified/qualifying, not qualifying, and uncertain outcomes where applicable. |
| PROG-04 | MUST | The user MUST be able to review their activity history in the app. |
| PROG-05 | MUST | The user MUST be able to view a daily summary of Quran activity. |
| PROG-06 | MUST | The user MUST be able to view a weekly summary of Quran activity. |
| PROG-07 | MUST | Tilawah and memorization progress MUST be presented separately when their units or qualification rules differ. |
| PROG-08 | MUST | Reports MUST be based on recorded activity and MUST NOT imply that an attempted activity passed verification. |
| PROG-09 | SHOULD | The progress area SHOULD make it easy to understand consistency over time without requiring the user to interpret complex analytics. |
| PROG-10 | OPEN | Exact measures, units, date boundaries, filters, charts, and whether reports can be exported or shared must be decided separately. |
| PROG-11 | MUST | Quran First MUST save the last successfully completed Quran position separately for tilawah and memorization. The saved position MUST identify the relevant surah and ayah range, and page range when applicable. |
| PROG-12 | MUST | At the next activity of the same type, Quran First MUST offer the saved continuation suggestion for that activity type. The last-completed-passage record and the optional sequential-journey cursor MUST remain distinct; the app MUST NOT infer sequential completion from an arbitrary manually selected passage. |
| PROG-13 | MUST | The user MUST remain free to choose a different passage instead of continuing from the saved position. A manual selection MUST NOT force the user into the full-Quran sequence. |
| PROG-14 | MUST | The last-completed passage and any sequential-journey cursor MUST advance only according to the approved qualification and journey rules. NOT_QUALIFIED, UNCERTAIN, TECHNICAL_FAILURE, or CANCELLED attempts MUST NOT advance verified progress. |
| PROG-15 | MUST | Updating the saved position for tilawah MUST NOT change the saved position for memorization, and vice versa. |

The product must not invent a single combined score that mixes tilawah and memorization without an approved and understandable definition. The last-completed activity position and the sequential-journey cursor are separate concepts, as defined in Document 6.

## 10. Privacy and data handling

| ID | Priority | Requirement |
|---|---|---|
| DATA-01 | MUST | Quran audio MUST NOT be uploaded to a cloud service for AI inference. |
| DATA-02 | MUST | The app MUST explain when audio is being captured and processed. |
| DATA-03 | MUST | Any persistent storage of Quran audio requires an explicit product decision and clear user-facing disclosure. |
| DATA-04 | MUST | The app MUST collect and retain only the data needed to provide the agreed Quran activity, history, and progress features. |
| DATA-05 | MUST | The app MUST follow the baseline data-handling commitments in Document 9. Exact retention periods, deletion/export behavior, backup configuration, database encryption, and key-management implementation remain release decisions that must be closed before production. |

## 11. Usability and reliability requirements

- **USAB-01 — Low-friction setup:** A first-time user should be able to understand what setup remains without reading a long technical guide.
- **USAB-02 — Clear system handoff:** When the operating system opens a system screen, Quran First should make it clear why the user is there and what to do next.
- **USAB-03 — Automatic return handling:** Returning to Quran First should refresh the relevant permission and focus-control status automatically.
- **USAB-04 — Honest state:** The interface must distinguish configured, active, pending, failed, and unknown states where those distinctions matter.
- **RELY-01 — No false access grant:** An uncertain or non-qualifying verification outcome must not be treated as a qualifying result.
- **RELY-02 — No false timer:** The access timer must not start before access actually takes effect.
- **RELY-03 — No false focus restoration:** The interface must not report that the Blocking Overlay has been restored without a supported confirmation or state indication.
- **PRIV-01 — Local inference:** Quran audio verification remains on-device in the initial product direction.

Quantitative usability, latency, and reliability targets will be set after the first platform and implementation approach are evaluated.

## 12. Initial acceptance checklist

The first product build is not ready for acceptance until the following user-visible scenarios have been tested on the selected platform:

1. A new user sees a guided setup checklist and understands why each required permission is needed.
2. Permissions already enabled are recognized without unnecessary repeated requests.
3. A direct system prompt, native picker, or the most specific supported Settings destination is used when available.
4. Returning from system settings refreshes permission status automatically.
5. A declined or revoked permission is shown honestly, with a clear recovery path where available.
6. A user can select supported apps and configure temporary access duration.
7. A NOT_QUALIFIED, UNCERTAIN, TECHNICAL_FAILURE, or CANCELLED activity does not grant temporary access or advance verified progress.
8. A QUALIFIED activity initiates the access-release flow: if a selected app is foregrounded, confirm no overlay remains attached or scheduled (and confirm removal/app-state checks if an overlay was attached); if no selected app is foregrounded, confirm that no overlay is attached or scheduled to cover a selected app.
9. The access timer begins only after the applicable access-release condition is established; if failed or unknown, no active timer is shown.
10. When a selected app is detected in the foreground while a Quran task is pending, the Blocking Overlay appears over it.
11. The overlay has no in-overlay close, dismiss, or skip control, and normal taps do not reach the covered app.
12. When the access duration expires, the overlay appears again over a currently open selected app or the next time a selected app is detected.
13. Opening a selected app from an icon, recent-apps screen, or notification is tested, with detection delay recorded.
14. Direct notification actions that do not open the selected app and critical Android system screens are documented as limitations.
15. Overlay, Usage Access, monitoring, and recovery failures are not presented as successful restriction.
16. Tilawah and memorization activities appear distinctly in history.
17. A user can select a passage by surah and ayah range.
18. A user can select a page range only when an authorized, verified MSI Usmani page map is installed; otherwise the page-selection control is disabled with an explanation.
19. A user can choose to proceed in order from the beginning through the end of the Quran.
20. A user can freely choose another passage without being forced to follow the ordered journey.
21. The next tilawah activity offers continuation from the last successfully verified tilawah position.
22. The next memorization submission offers continuation from the last successfully verified memorization position.
23. Tilawah and memorization continuation positions remain independent from each other.
24. NOT_QUALIFIED, CANCELLED, UNCERTAIN, or TECHNICAL_FAILURE attempts do not advance verified continuation positions or the sequential-journey cursor.
25. Daily and weekly progress summaries reflect recorded activity and distinguish attempts from verified activities.
26. Quran audio is not uploaded for cloud inference.

## 13. Explicitly outside initial scope

Unless separately approved, the initial product does not require:

- managing another person's device or enterprise devices;
- an absolute or unbypassable app lock;
- cloud AI inference or cloud upload of Quran audio;
- public social feeds, public leaderboards, or community competitions;
- complex points, reward economies, or monetization;
- advanced analytics beyond understandable activity history and basic daily/weekly summaries; or
- iOS support in the first Android-focused implementation; iOS remains a possible later platform.


## 13A. MVP implementation and acceptance gating

The delivery order is:
1. Close or explicitly defer product decisions in the [Decision Register](DECISION-REGISTER.md).
2. Execute the [Android feasibility prototype](PROTOTYPE-ANDROID-FEASIBILITY.md).
3. Execute the [AI verification prototype](PROTOTYPE-AI-VERIFICATION.md), with all test-only outcomes isolated from production.
4. Close Quran content and privacy/legal gates.
5. Freeze the implementation architecture and only then begin the full MVP.

The following are not production-ready merely because a prototype compiles:
- app selection under actual Play package-visibility rules;
- foreground observation and overlay lifecycle;
- background/foreground service strategy;
- AI automatic qualification;
- pronunciation/Tajweed feedback;
- page selection where authorized page map is not available;
- access timer and reboot recovery.

**Prototype-only requirement:** Any manual test qualification signal, fixed package allowlist, mock overlay result, synthetic score, debug setting or instrumentation MUST be excluded from production variants and MUST NOT grant access or update production verified progress.

## 13B. Traceability

Every MUST requirement must map to:
- a user-visible or system behavior;
- an owning component/interface;
- at least one test case in Document 10;
- a privacy/data category in Document 9 where data is involved;
- an evidence artifact or explicit NOT RUN/BLOCKED state.

The decision register is the source of truth for open decisions. Do not create conflicting duplicate decisions across documents.


## Audit remediation links

- [Decision Register](DECISION-REGISTER.md)
- [Android Feasibility Prototype](PROTOTYPE-ANDROID-FEASIBILITY.md)
- [AI Verification Prototype](PROTOTYPE-AI-VERIFICATION.md)
- [Best-Practice Research References](RESEARCH-REFERENCES.md)

The register is the single source of truth for unresolved decisions. Prototype specifications are evidence plans; they do not approve production permissions, model deployment, automatic access grants, or changes to the privacy baseline.

## 14. Open product decisions

These decisions must be resolved in the relevant design or technical work before the affected requirements can be considered implementation-ready:

1. **Android platform readiness:** minimum supported version, device compatibility, target API requirements, and required distribution approvals. iOS remains a possible later platform.
2. **Permission inventory:** the exact platform capabilities and permissions required by the selected app-restriction design.
3. **App selection:** supported app categories and any system restrictions on which apps can be selected.
4. **Access duration:** available choices, range, and whether duration can vary per activity.
5. **Quran reference and passage details:** MSI type Usmani using Hafs 'an 'Asim is the selected direction (Document 6); exact content/API version, rights and availability of the page-to-ayah map, sequential-journey chunking, and supported recording length still need to be specified.
6. **Qualification policy:** treatment of partial, imperfect, repeated, and uncertain recitations.
7. **Verification references:** authoritative Quran text, audio reference, word segmentation, and licensing.
8. **Overlay recovery:** behavior after overlay display failure, device restart, force-stop, Usage Access or overlay permission revocation, or background restrictions, including the case where a selected app is foregrounded but the overlay was never confirmed visible during the current pending-focus session.
9. **Progress metrics:** units and calculation rules for tilawah and memorization, and daily/weekly date boundaries.
10. **Data lifecycle:** implement the approved baseline in Document 9; close the remaining retention periods, deletion/export details, backup implementation, encryption, and key-management decisions.

Do not resolve these questions by assumption. Record the decision and its rationale before treating the related requirement as final.
