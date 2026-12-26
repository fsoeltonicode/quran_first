# Data & Privacy Specification

**Status:** Approved product privacy baseline; legal and regulatory approval pending  
**Product:** Quran First  
**Platform direction:** Android-first, local-first  
**Parent documents:** [Product Vision](01-product-vision.md) · [Product Requirements](03-product-requirements.md) · [Technical Architecture](05-technical-architecture.md) · [Quran Data & Progress Specification](06-quran-data-progress-specification.md) · [AI Recitation Verification Specification](07-ai-recitation-verification-specification.md) · [UI/UX Specification](08-ui-ux-specification.md)

## 1. Purpose

This document defines the product's privacy commitments, data inventory, data-flow boundaries, storage and security requirements, retention and deletion behavior, user controls, third-party review requirements, and privacy-related release gates.

It is a product and engineering specification, not a legal opinion or a final public Privacy Policy. The identity of the data controller, legal bases for each processing purpose, final retention periods, and publication-ready legal wording must be reviewed and approved before release.

The baseline is deliberately local-first. Quran First does not need a user account, cloud database, cloud synchronization, remote analytics, advertising profile, or cloud audio inference to deliver the currently defined first-release experience.

## 2. Privacy principles and non-negotiable commitments

1. **No cloud audio inference.** Raw recitation audio must not be uploaded to a server for transcription, recognition, comparison, scoring, alignment, model inference, or model training.
2. **Process audio locally.** Audio capture, preparation, inference, and verification are performed on the user's device using an approved local pipeline.
3. **Do not retain raw audio by default.** Audio exists only as transient processing data and is released after the verification attempt reaches a terminal state.
4. **No silent data collection.** Explain sensitive data access in context and obtain the required user action before processing.
5. **Collect the minimum.** Store only the data needed for Quran activity, progress, temporary access, essential security, and user-requested support.
6. **No advertising or behavioral profiling.** Do not sell user data, build advertising profiles, or use Quran activity to target advertisements.
7. **No hidden app-usage history.** Use foreground-app observations only for the Blocking Overlay function. Do not build a historical timeline of other app usage.
8. **No undisclosed telemetry.** A model, SDK, or library must not transmit user audio, transcript, phoneme sequence, embedding, verification result, selected-app list, or recitation-linked diagnostics.
9. **User control remains intact.** Users may revoke Android permissions, stop the app, uninstall it, and use Android system controls. Quran First must explain the resulting feature limitations honestly.
10. **No privacy overclaim.** The product must not state that all data always stays on the device until backup behavior, operating-system services, network dependencies, and every shipped SDK have been verified.

## 3. Scope and baseline assumptions

### 3.1 Initial-release baseline

The following baseline is proposed for the first release:

- Android-first application for adults using their own personal devices.
- No user account or mandatory login.
- No remote user profile or cloud progress database.
- Local database is the source of truth for activity history, progress, passage continuation, focus settings, and access deadlines.
- Audio verification is on-device only.
- No advertising SDK, ad identifier, behavioral analytics SDK, remote crash-reporting SDK, or social-sharing integration by default.
- No server-side audio storage, model inference, or user-recording review service.
- Quran content packages and model assets may be obtained from approved distribution sources, but content/model downloads must not include user audio or unnecessary user-linked metadata.
- The app does not inspect the screen content of selected or covered third-party applications.

Any proposal to add accounts, cross-device sync, cloud backup, remote analytics, cloud AI, user-submitted recordings, or external sharing requires a new privacy and architecture review before implementation.

### 3.2 Out of scope

This document does not select a database engine, encryption library, backend provider, account provider, analytics vendor, or backup vendor. It does not grant rights to Quran content, model weights, fonts, or audio assets. Those must be approved under the relevant licensing and architecture documents.

## 4. Data inventory and purpose limitation

The following inventory describes data the app may need to process. It does not authorize collecting every field in every implementation.

| Data category | Examples | Purpose | Baseline handling |
|---|---|---|---|
| Focus configuration | User-selected app package identifiers, configured access duration | Apply the user's chosen focus rules | Store only selected package identifiers and the chosen duration locally. Do not collect a full installed-app inventory. |
| Platform capability state | Usage Access state, overlay permission state, microphone permission state | Explain whether a feature is available | Store the minimum status needed for setup and recovery. Re-check with Android when required. |
| Foreground observation | Currently observed package/activity at the time of focus evaluation | Decide whether an overlay should be attempted | Use transiently for the focus controller. Do not retain an app-by-app usage history or send it to a server. |
| Focus-session state | Pending/active/re-lock state, configured duration, persisted deadline, confirmation status | Keep the timer and overlay behavior consistent | Store locally. Do not infer success from a request that has not been confirmed. |
| Quran passage selection | Edition/version, surah, ayah range, page range when authorized | Identify the user's task | Store locally with the activity record. |
| Progress and activity history | Activity type, timestamp, selected passage, outcome, continuation position | Show history and daily/weekly progress | Store locally. Do not combine tilawah and memorization into one score. |
| Verification metadata | Verifier/model version, outcome category, limited quality/performance indicators | Explain an attempt and support reproducibility | Store only the minimum necessary local metadata. Do not retain raw model tensors or unnecessary voice-derived features. |
| Recitation audio | Microphone input and temporary audio buffers | Verify the user's current task locally | Transient processing only; no persistent recording by default and no network upload. |
| Consent and disclosure evidence | Notice version, purpose, timestamp, user action | Demonstrate what the user was told and accepted | Store a minimal local record. Do not treat Android permission state alone as proof of privacy consent. |
| Technical diagnostics | Error category, app/model version, duration, device compatibility information | Diagnose local failures | Keep local and minimal by default. No raw audio, transcript, passage content, selected-app list, or direct identifiers in logs. |
| Content/model package metadata | Package version, checksum, license and source metadata | Verify installed content/model integrity | Store package metadata locally. This is not a reason to transmit user activity. |

### 4.1 Data that must not be collected for the baseline

Do not collect or request the following unless a separate, approved feature makes it strictly necessary:

- contact list, call logs, SMS, calendar, or location;
- identity documents, legal name, personal email, or phone number;
- a complete list of installed applications;
- detailed usage histories of selected or non-selected apps;
- advertising ID or cross-app tracking identifiers;
- voiceprints, speaker identity, or voice biometrics for identifying the user;
- raw screen contents from other applications;
- raw recitation audio for remote review or model training; or
- inferred religious identity, religious-practice profiles, or other sensitive personal profiles for marketing or personalization.

A person's voice may be personal data. It must not automatically be described as biometric data merely because it is audio; the legal classification depends on the actual processing and purpose. Quran First must not introduce speaker identification or voiceprint matching as part of the baseline verifier.

## 5. Data classification and handling

Use the following internal handling levels:

| Level | Description | Examples | Required handling |
|---|---|---|---|
| Public/content | Content intended to be displayed to users | Approved Quran text package, public app help | Verify source, integrity, and usage rights. |
| Internal | Product state that is not intended for public disclosure | App preferences, feature configuration | Keep in app-private storage; avoid unnecessary logging. |
| Confidential user data | Data linked to a user's activity or device behavior | Selected package identifiers, Quran activity history, focus deadlines, verification outcomes | Minimize, protect at rest, restrict access to the app, exclude from diagnostics and external sharing by default. |
| Highly sensitive processing data | Data that could expose a user's voice or detailed behavior | Raw microphone buffers, any voice-derived representation | Process transiently on-device, avoid persistent files, never transmit for cloud inference, and erase promptly. |

This table is an engineering handling classification, not a substitute for the legal classification of each data field under applicable Indonesian law.

## 6. Legal basis, notice, and consent requirements

The data controller must determine and document an appropriate legal basis for each processing purpose under applicable law. Do not assume that one broad consent covers every processing activity.

Product requirements:

- Present a concise privacy disclosure before asking the user to approve a sensitive processing purpose.
- Explain the data involved, purpose, whether it leaves the device, retention behavior, and any recipient or service provider.
- Obtain an affirmative user action where consent is the applicable basis. Do not use preselected controls, silence, navigation away, or continued use as consent.
- Keep privacy consent separate from acceptance of general terms and conditions.
- Record the disclosure/consent version and the minimum evidence needed to demonstrate the user's action.
- Provide a practical way to withdraw consent for optional processing.
- Stop the affected optional processing after withdrawal and explain which feature becomes unavailable.
- Keep Android runtime/special-access permission state separate from legal consent state. Granting microphone permission is not, by itself, proof that the user agreed to every use of a recording.
- Do not repeatedly prompt after a denial without explaining the effect and allowing the user to choose.

### 6.1 Contextual disclosures

**Before microphone access**, explain that the microphone is used only after the user starts a tilawah or memorization recording, that verification runs locally, and that the audio is not uploaded for cloud inference.

**Before Usage Access**, explain that the capability is used to determine whether a selected app is currently in the foreground so Quran First can attempt its Blocking Overlay. State that the app does not build a history of app usage.

**Before Display over other apps access**, explain that the overlay is displayed over user-selected apps and that Android system navigation and protected system controls remain available.

The app must request microphone access only when the user starts a feature that requires it, consistent with Android permission guidance.

## 7. Data-flow boundaries

### 7.1 Approved baseline data flow

The expected local flow is:

1. The user selects a passage and explicitly starts recording.
2. Android provides microphone input to Quran First after permission is granted.
3. Audio is processed in local memory or a protected temporary location if technically unavoidable.
4. The local verifier returns a structured outcome and only the minimum supported feedback.
5. Temporary audio buffers/files are released after processing and cleanup.
6. The app stores the activity outcome, selected passage reference, timestamp, and required progress update in the local database.
7. The focus controller independently attempts the overlay transition. It persists only the focus state and timer deadline needed to recover correctly.

The verifier must not directly control overlay permissions or app-access state. An outcome is passed to application orchestration, which applies the approved product rules.

### 7.2 Prohibited outbound data flow

The following must not be sent over a network by Quran First, an SDK, model runtime, or service provider:

- raw or compressed recitation audio;
- transcripts or recognized Quran text derived from a user's recording;
- phoneme sequences, voice embeddings, speaker representations, or raw model tensors;
- recitation-specific confidence scores or detailed attempt diagnostics;
- a user's activity history, Quran progress, or selected-app list;
- foreground app observations or a timeline of app launches; or
- persistent identifiers that connect a user to Quran activity for advertising or profiling.

The prohibition applies to background telemetry, crash uploads, SDK diagnostics, model license checks, and analytics—not only to application code written by Quran First.

### 7.3 External network requests

Network access may be required to obtain an approved Quran content package, model package, app update, or public documentation. Such requests must:

- use authenticated and integrity-checked transport appropriate to the service;
- disclose the provider and purpose where relevant;
- avoid including personal data or user activity in request parameters;
- avoid stable user/device identifiers unless separately justified and approved;
- use a pinned/approved source and validate package integrity;
- document the provider's access logging, retention, location, and subprocessors where available; and
- never become a path for remote recitation inference.

A content provider may observe ordinary network metadata such as an IP address. Do not promise that a content download reveals no technical information to the provider.

## 8. Audio capture and local verification privacy

### 8.1 Capture controls

- Microphone capture begins only after an explicit user action and granted Android microphone permission.
- A persistent, unmistakable in-app recording state must be shown while capture is active.
- Recording stops when the user finishes, cancels, leaves the task under the approved lifecycle rule, or the system interrupts capture.
- The app must not record in the background or capture audio before the user starts a task.
- The user must be able to cancel an attempt without creating a qualified completion.
- Do not request microphone permission during generic onboarding before the user enters a feature that needs it.

### 8.2 Temporary audio handling

- Prefer in-memory buffers for capture and inference.
- If the selected pipeline requires a temporary file, use an app-private, non-shared, non-backup temporary location.
- Do not place audio in public media folders, shared storage, Downloads, or a location visible to unrelated applications.
- Do not include audio in crash dumps, debug logs, analytics, support bundles, or automatic backups.
- Delete temporary files when an attempt reaches a terminal state.
- On next startup, run safe cleanup for abandoned temporary audio left by a crash or process termination.
- Do not persist audio for future training, replay, or quality review by default.

### 8.3 Model and SDK review

Before approving a model/runtime bundle, inspect the exact pinned artifacts and release build for:

- model weights, tokenizer/vocabulary, code, runtime, and asset licenses;
- network permissions and actual network activity;
- telemetry, crash reporting, update checks, license checks, and remote configuration;
- temporary file paths and caching behavior;
- debug output and crash-dump behavior; and
- whether all inference can complete offline after the approved model package is installed.

A permissive runtime license does not grant rights to model weights or datasets. Commercial-use and redistribution rights must be cleared independently, as defined in Document 7.

## 9. Local storage and security controls

### 9.1 Storage location

- Store structured user data in app-private internal storage using the selected local database technology.
- Store preferences in app-private storage.
- Store transient audio in memory where possible; otherwise use a protected temporary directory.
- Do not store private user data in shared external storage.
- Do not expose the local database through a content provider, exported component, or unrestricted file-sharing mechanism.
- Keep Quran content/model assets separate from user activity data so that package updates do not overwrite or corrupt user history.

Android's app-specific internal storage and private databases are the preferred baseline for data that should not be accessible to other apps.

### 9.2 Encryption and key management

- Protect confidential local user data at rest using platform-appropriate protections.
- Evaluate application-layer database/file encryption for user activity and sensitive local metadata.
- Where app-layer encryption is used, generate and protect cryptographic keys with Android Keystore-backed facilities where suitable.
- Do not hard-code encryption keys, ship a shared static secret, or invent a custom cryptographic algorithm.
- Define behavior when a key becomes invalid, the user changes device security settings, or encrypted data cannot be recovered.
- Do not claim end-to-end encryption; the first-release baseline has no user-to-user or cloud synchronization design.

The exact database, cryptographic library, key lifecycle, and recovery behavior remain implementation decisions and must be security-reviewed before production.

### 9.3 Access control and application components

- Keep Android components non-exported unless external access is required and explicitly reviewed.
- Validate every incoming intent and deep link.
- Do not expose raw database paths, audio buffers, or model internals to other applications.
- Do not use AccessibilityService, Device Owner, Profile Owner, MDM, or administrator enrollment as a substitute for the approved ordinary-device focus design.
- Do not inspect the covered application's screen content.
- Do not prevent Android system navigation, permission revocation, force-stop, or uninstall.

## 10. Backup, restore, and device migration

Backup behavior is a privacy decision, not an assumed Android default.

Android Auto Backup can include app-private files and databases by default, and device-to-device transfer behavior can differ from cloud backup configuration. Therefore:

- The initial proposal is to **exclude user activity history, focus configuration, consent records, and all audio/temporary data from automatic cloud backup and device-to-device transfer** until a deliberate backup design is approved.
- Configure backup rules explicitly for all supported Android versions and transfer modes. Do not rely only on a cache-directory convention.
- Verify the behavior of the Android allow-backup setting, cloud backup rules, and device-transfer rules on the target Android/API versions and representative manufacturers.
- If users need export or migration, design an explicit user-initiated export/restore feature with clear warnings, integrity validation, and appropriate protection.
- Do not upload a database to a developer-controlled cloud service as an undocumented workaround.
- Explain that, without approved backup/export, progress may not follow the user to a new device and may be lost after uninstall or device failure.
- If backup is later enabled, document the provider, data fields, encryption, retention, deletion behavior, data location, and applicable cross-border transfer requirements before release.

This proposal is intentionally conservative. The final backup policy is an open product decision and must be consistent with the product's local-first promise.

## 11. Logs, diagnostics, analytics, and crash reporting

The baseline release should not include remote behavioral analytics or remote crash-reporting SDKs.

Requirements:

- Disable verbose and sensitive debug logging in production builds.
- Never log raw audio, transcripts, phoneme sequences, embeddings, full Quran passages, selected-app lists, or exact app-usage timelines.
- Do not attach local database files, audio buffers, or user activity records to crash reports.
- Keep error messages limited to technical categories and non-identifying details.
- Do not use advertising identifiers or fingerprint devices.
- Do not add analytics solely to measure engagement or religious activity.
- If diagnostic sharing is introduced, make it user-initiated, explain exactly what will be shared, preview the diagnostic package where practical, and exclude audio and unnecessary activity details.
- Any future analytics or crash service requires vendor review, a data-flow update, privacy-policy disclosure, and explicit product-owner approval before integration.

## 12. Third parties, processors, and cross-border handling

Before using any third-party SDK, API, hosting provider, model service, crash service, or support platform that could process personal data:

1. Identify the provider and its role in the processing.
2. Identify the exact data fields and purpose.
3. Review terms, privacy policy, subprocessors, retention, security, and data location.
4. Determine whether the provider acts as a processor or independent controller for the relevant activity.
5. Review data-transfer and cross-border requirements.
6. Ensure required contractual safeguards and instructions are in place.
7. Update the data inventory, privacy notice, Data safety declarations, and release evidence.
8. Verify actual network behavior in the production-like build.

The current baseline should not send user audio or activity data to third parties. A provider used to distribute Quran content or model packages must not receive recitation submissions as a condition of downloading those packages.

## 13. User privacy controls and rights

The product should make privacy controls discoverable from Pengaturan.

Proposed controls and requirements:

- **View privacy information:** show the current Privacy Policy and a concise explanation of local processing.
- **View local data:** explain what categories are stored and where they are processed.
- **Delete activity data:** provide a supported route to delete activity history and recalculate derived progress consistently.
- **Clear local app data:** provide a clear route to reset locally stored user data, with a confirmation that explains the consequences.
- **Withdraw optional consent:** provide a way to withdraw consent for optional processing and stop that processing.
- **Manage Android permissions:** provide a direct route to relevant Android Settings and refresh the capability state on return.
- **Export/access request:** define a user-accessible way to provide a copy of applicable personal data, subject to legal and technical review.
- **Correction:** provide a supportable way to request correction of inaccurate personal data. Do not allow edits that silently falsify a completed verification record.
- **Deletion confirmation:** tell the user what was deleted and identify any data that must be retained for a documented legal reason.

Individual-record deletion, bulk deletion, export format, and progress recalculation behavior must be finalized with Document 6 and the product owner. Do not silently retain hidden copies in logs, backups, caches, or third-party systems.

### 13.1 Accounts are not part of the current baseline

The first-release baseline does not require an account. If account creation, sign-in, subscriptions tied to identity, or cloud sync are introduced later, the product must add:

- account data inventory and authentication controls;
- in-app and external account-deletion request paths where required by Google Play;
- deletion of associated user data from the app and relevant processors;
- clear disclosure of data that must be retained and why;
- account recovery and support controls; and
- an updated legal, security, architecture, and store-policy review.

Do not build an account system merely to support progress history that can remain local.

## 14. Retention and deletion schedule

| Data | Proposed retention | Deletion behavior |
|---|---|---|
| Raw audio buffers | Only for the active verification attempt | Release after verification/cancellation/failure; clean abandoned temporary files on startup. |
| Temporary audio files | Only when required by the approved pipeline | Store privately, exclude from backup, delete at terminal state and during crash recovery. |
| Activity history and progress | Until the user deletes it or clears local app data; no indefinite server copy exists in the baseline | Delete through the approved local data-control flow. Recalculate or remove derived progress consistently. |
| Focus configuration and selected package identifiers | While needed for the configured focus feature | Delete when user resets focus settings or clears local app data. |
| Session deadline and focus state | Only as long as needed to operate and recover the current/last focus session | Clear or transition according to session lifecycle and reset behavior. |
| Consent/disclosure evidence | While needed to demonstrate the applicable notice and user action | Delete with local data reset unless a documented legal obligation requires limited retention. |
| Diagnostics | Minimal local-only records, if needed | Rotate or clear under a defined implementation policy; do not retain sensitive user content. |
| Downloaded model/content packages | While needed for the installed feature/version | Remove when no longer needed or during app data reset, subject to integrity/update behavior. |

The exact retention period for activity history, consent evidence, and any local diagnostic records is **OPEN**. Before release, the product owner must approve specific periods or clearly document that user-controlled local retention continues until deletion. A legal review must confirm any statutory retention exceptions.

## 15. Incident response and breach handling

The project must have a documented security-incident process before release.

Minimum requirements:

- Detect, triage, contain, investigate, and document suspected unauthorized access, disclosure, alteration, loss, or destruction of personal data.
- Preserve relevant security evidence without unnecessarily duplicating sensitive content.
- Identify affected data categories, users, systems, processors, and likely consequences.
- Disable or isolate the affected processing path where needed.
- Notify the appropriate internal owner and engage relevant processors.
- Determine whether notices to affected users, regulators, or other parties are required under the law then in force.
- Where required, meet the applicable statutory notification deadline and required content; do not wait for proof of misuse if the legal notification trigger has already occurred.
- Record corrective actions and verify that the same issue cannot recur in the next release.

Under Article 46 of Indonesia's UU No. 27 Tahun 2022, a written notification of a personal-data protection failure is required no later than 3 × 24 hours to the data subject and the relevant institution, with the minimum information specified in that Article. The responsible legal/privacy owner must confirm the applicable trigger, recipients, and process against the regulations in force at incident time.

## 16. Privacy risk assessment and minors

### 16.1 Privacy risk assessment

Complete and document a privacy risk assessment before production release. It should cover:

- microphone capture and voice-derived processing;
- automatic recitation verification and the consequences of a result;
- Usage Access and temporary foreground-app observation;
- selected-app identifiers and the Blocking Overlay;
- local storage, encryption, backup, and device loss;
- model/runtime and third-party SDK network behavior;
- any content/model download provider; and
- the possibility that activity data could reveal sensitive aspects of a user's personal life.

A formal Data Protection Impact Assessment (DPIA) must be completed if the final processing meets a high-risk condition under applicable law. The project should not assume that local processing automatically removes the need for a risk assessment.

### 16.2 Minors

The initial target audience is adults. The exact age-confirmation mechanism remains open. Do not market the initial release as a children's product or deliberately collect children's data without a separate product, safety, consent, and legal review. Any future release for minors must implement the applicable child-data protections and parental/guardian consent requirements.

## 17. Indonesian law and Google Play release requirements

This section records the regulatory baseline found during drafting. It is not a legal compliance certification.

### 17.1 Indonesia

- **UU No. 27 Tahun 2022 tentang Pelindungan Data Pribadi (UU PDP)** is the principal Indonesian personal-data protection law identified for this product. It addresses processing principles, data-subject rights, controller/processor obligations, security, accountability, and personal-data breach notification.
- **PP No. 33 Tahun 2026** is identified as the implementing regulation for UU PDP. The available published text states that it was promulgated on 16 July 2026 and takes effect six months after promulgation, i.e. 16 January 2027. Because the current drafting date is 27 December 2026, the project must review the final official promulgated text and transition requirements before release.
- The controller must be identified and the applicable lawful basis for each processing purpose documented.
- Required records of processing, consent evidence, user-rights handling, security controls, vendor arrangements, retention, deletion, and breach response must be mapped to the applicable rules.
- Obtain Indonesian legal review of the final data inventory, public Privacy Policy, consent wording, and any cross-border transfer.

### 17.2 Google Play

Before publishing:

- Publish a comprehensive, publicly accessible Privacy Policy and link it in the app and Play Console.
- Keep the policy accurate for all data accessed, collected, used, shared, retained, and deleted, including SDK and service-provider behavior.
- Complete the Play Console Data safety section truthfully.
- Provide prominent in-app disclosure and affirmative consent where the User Data policy requires it, especially for sensitive data access or use not reasonably expected by the user.
- Ensure the microphone permission is requested in context and only when needed.
- If account creation is added, provide the required in-app and external account-deletion request paths and delete associated data subject to disclosed legal exceptions.
- Reassess the policy whenever a model, runtime, SDK, provider, permission, or data flow changes.

The product must pass a policy review against the current Google Play User Data policy immediately before submission; store requirements can change.

## 18. Privacy acceptance criteria

The first production candidate must pass all of the following:

1. Raw Quran audio is captured only after explicit user action and microphone permission.
2. Audio verification runs locally on the device.
3. No raw audio leaves the device through app code, runtime, model, SDK, crash service, or analytics.
4. No transcript, phoneme sequence, embedding, verification score, or recitation-linked diagnostic is transmitted.
5. Audio buffers and any temporary audio files are deleted after terminal attempt states and crash recovery.
6. Audio is excluded from public/shared storage and all backup paths.
7. Production logs contain no raw audio, transcript, full passage, selected-app list, or detailed app-usage timeline.
8. No advertising SDK, advertising ID, or behavioral profiling component is present in the baseline build.
9. No remote analytics or crash-reporting SDK is present unless separately reviewed and approved.
10. The app requests microphone permission only when a recording feature is started.
11. In-app disclosures explain microphone, Usage Access, and overlay purposes in plain language.
12. Privacy consent and Android permission state are stored and evaluated separately.
13. Users can revoke Android permissions and understand the resulting feature limitations.
14. Only user-selected app identifiers are stored; a complete installed-app inventory is not retained.
15. Foreground-app observation is transient and is not used to create app-usage analytics.
16. User activity history and progress remain in app-private local storage in the baseline.
17. Local user data is protected using a security-reviewed storage and key-management approach.
18. Backup and device-transfer rules explicitly exclude sensitive user data until an approved backup design exists.
19. The app provides the approved local data deletion/reset path and handles derived progress consistently.
20. A privacy notice and support/privacy contact are available from within the app.
21. All third-party components are inventoried and their licenses, data flows, telemetry, and network behavior are reviewed.
22. The production build is tested for unexpected outbound network traffic.
23. The release Data safety form matches the behavior of the exact release build.
24. The breach response and user-rights request process have named owners and documented procedures.
25. Indonesian legal review confirms the applicable UU PDP and PP 33/2026 requirements before public release.

## 19. Decisions and release gates still open

1. Identity and contact details of the legal data controller and privacy contact.
2. Legal basis for each processing purpose and final privacy/consent wording.
3. Exact retention periods for activity history, consent evidence, and local diagnostics.
4. Whether individual activity records can be deleted and how progress is recalculated.
5. Whether a user-access/export feature is included in the initial release and its format.
6. Final backup policy, including cloud backup, device-to-device transfer, and migration behavior.
7. Final database, encryption implementation, Android Keystore use, and key recovery behavior.
8. Whether optional diagnostic sharing is needed; remote telemetry remains excluded by default.
9. Age-confirmation approach for the adults-only initial audience.
10. Final DPIA/privacy risk assessment and legal sign-off.
11. Final list of content/model distribution providers and any processors/subprocessors.
12. Verification of the exact Android permissions, package visibility, and foreground-observation behavior in the production implementation.
13. Final external Privacy Policy URL and store listing identity.
14. Incident-response owner, escalation contacts, and notification runbook.

No unresolved decision may be silently converted into a data collection feature or a cloud service. Any material change to the data flow requires an update to this document and explicit product approval.


## 19A. Prototype research-data boundary

The privacy commitments above apply to both production and prototype work. A technical feasibility study is not permission to relax them.

For Android focus experiments:
- Package identifiers that the tester explicitly selects remain local; do not export the full installed-app inventory or app-by-app usage history.
- Foreground observations are transient and must not be copied into analytics or defect reports.
- Prototype diagnostics may include OS/API/OEM, sample counts, aggregate timing buckets, and error codes only.
- A test package allowlist must remain a developer-only fixture and must not be mistaken for production user app discovery.

For AI experiments:
- Audio datasets are separate research assets, collected only with explicit informed consent, defined purpose, access controls, deletion date, and lawful use rights.
- Dataset access is restricted to named evaluators; raw recordings and voice-derived artifacts are not placed in the application repository or sent to an online annotation/AI service.
- Dataset reuse for training, publishing, demonstrations, or third-party evaluation requires separate permission and legal/privacy review.
- Final challenge/test samples remain held out from model tuning; access to the challenge set is logged locally without recording user identities in public artifacts.
- Test outputs and model diagnostics stay local; no transcript, phoneme, embedding, score or recitation-linked result is uploaded.

## 19B. Legal and policy timing

The legal baseline must be checked against official Indonesian legal texts effective on the product's actual release date. As at 27 December 2026, the project's secondary-source research reports that PP No. 33 Tahun 2026 is scheduled to take effect on 16 January 2027. Before that date and again at release:
- retrieve the final State Gazette / official JDIH text and confirm promulgation, effective date, transitional clauses and amendments;
- have Indonesian counsel/privacy owner map the actual app processing and automated decision consequences to UU PDP and implementing rules;
- document the controller, lawful basis for each purpose, information/consent, user-rights and objection handling, DPIA determination, retention, processors and incident runbook;
- do not treat this engineering specification or a secondary legal update as a compliance certification.

Reference for monitoring only: https://www.pwc.com/id/en/pwc-publications/services-publications/digital-publications/government-regulation-33-2026-personal-data-protection.html


## 20. References

- [UU No. 27 Tahun 2022 — Database Peraturan BPK](https://peraturan.bpk.go.id/Details/229798/uu-no-27-tahun-2022)
- [UU No. 27 Tahun 2022 — JDIH Kementerian Komunikasi dan Digital](https://jdih.komdigi.go.id/produk_hukum/view/id/832/t/undangundang%2Bnomor%2B27%2Btahun%2B2022)
- [PP No. 33 Tahun 2026 — accessible copy of the implementing regulation](https://pemerintahdigital.id/assets/resources/PP33_2026-PeraturanPelaksanaanUU27_2022_PerlindunganDataPribadi.pdf)  
  **Verification note:** confirm against the final official State Gazette/JDIH copy before legal sign-off.
- [Google Play User Data policy](https://support.google.com/googleplay/android-developer/answer/10144311)
- [Google Play account deletion requirements](https://support.google.com/googleplay/android-developer/answer/13327111)
- [Android app data storage overview](https://developer.android.com/training/data-storage/)
- [Android permission best practices](https://developer.android.com/training/permissions/usage-notes)
- [Android guidance for access to sensitive information](https://developer.android.com/training/permissions/explaining-access)
- [Android Auto Backup for Apps](https://developer.android.com/identity/data/autobackup)
