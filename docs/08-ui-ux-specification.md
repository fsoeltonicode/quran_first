# UI/UX Specification

**Status:** Approved by product owner  
**Product:** Quran First  
**Platform direction:** Android-first  
**Parent documents:** [Product Vision](01-product-vision.md) · [User Flow](02-user-flow.md) · [Product Requirements](03-product-requirements.md) · [Technical Architecture](05-technical-architecture.md) · [Quran Data & Progress Specification](06-quran-data-progress-specification.md) · [AI Recitation Verification Specification](07-ai-recitation-verification-specification.md)

## 1. Purpose

This document defines the proposed information architecture, core screens, navigation, interaction behavior, user-facing states, and usability requirements for Quran First.

It is a functional UI/UX specification, not a final visual design system or a pixel-perfect mockup. The exact brand palette, typography, icon set, illustration style, UI toolkit, and final screen compositions remain open until separately reviewed.

The experience should feel modern, premium, sleek, sophisticated, and focused. Its visual identity should come from contemporary digital-product design—not from conventional religious visual tropes. Users should always understand:

- what Quran activity they are about to perform;
- which passage they selected;
- whether the microphone is recording;
- whether the verification result qualifies;
- whether app access has actually started;
- how much temporary access remains; and
- whether focus control is currently working, limited, or unknown.

The interface must never imply that an unconfirmed Android operation succeeded.

## 2. UX principles

### 2.1 Keep the main journey simple

The primary journey should require as few decisions as possible without hiding important information. Do not make the user navigate through technical screens to begin a Quran activity.

### 2.2 Explain permissions at the moment they are needed

Permission setup is a guided checklist, not a permission dump on first launch. Explain one capability at a time, use the most direct supported system prompt or Settings destination, then re-check status automatically when the user returns.

### 2.3 Keep Quran activity separate from app-access status

A Quran activity can be verified successfully while overlay hiding or app access remains unconfirmed. The interface must show these as separate facts.

### 2.4 Give users freedom over Quran passage selection

Users may select any surah/ayah range or supported page range, continue a suggested sequence, or choose a different passage. The app must not make the ordered journey mandatory.

### 2.5 Distinguish the two activity types

Tilawah and memorization must be visibly separate entry points and have independent continuation positions, histories, and progress summaries.

### 2.6 Be honest and respectful about AI

AI feedback must use cautious language. Do not shame, judge, or issue religious rulings. Poor recording quality must not be reported as a Quran-recitation error.

### 2.7 Use understandable status labels

Do not communicate important states through color alone. Use a text label and, where helpful, a supporting icon. Distinguish ready, pending, active, failed, limited, and unknown states.

### 2.8 Respect system navigation and user control

The app must not design its own UI to cover or compete with Android Home, Back, Overview, notification shade, or other protected system controls. The Blocking Overlay is a best-effort app-level barrier, not a device lock.

## 3. Information architecture

### 3.1 Primary navigation

Proposed top-level navigation has three destinations:

| Destination | Main content |
|---|---|
| **Beranda** | Focus status, selected-app summary, temporary-access status, and entry points for tilawah and memorization. |
| **Progres** | Separate tilawah and memorization summaries, activity history, and daily/weekly views. |
| **Pengaturan** | Selected apps, access duration, permission/capability status, Quran content information, and privacy/help information. |

A Quran activity is a task flow launched from Beranda, not a separate permanent navigation destination.

The exact navigation component may adapt to screen size. On compact phones, use a simple bottom navigation pattern. On larger windows, the implementation may use a navigation rail or another adaptive pattern without changing the information architecture.

### 3.2 Global navigation behavior

- Back returns to the previous step without silently losing a completed activity record.
- Leaving an active recording must trigger a clear warning or a safe stop/cancel behavior; recording must not continue invisibly.
- A verification result must remain accessible after the user navigates away, according to the approved activity-history policy.
- A temporary-access countdown must be based on the persisted deadline, not a local animation timer.
- Permission and focus-status screens must be reachable from both onboarding and Pengaturan.
- If a critical capability is revoked, Beranda must surface the impact instead of silently hiding the issue in Pengaturan.

## 4. Screen inventory

The following screens form the proposed initial Android experience.

| ID | Screen | Purpose |
|---|---|---|
| UX-01 | Welcome | Introduce Quran First and its core value. |
| UX-02 | Focus-control explanation | Explain Blocking Overlay behavior and its limitations before setup. |
| UX-03 | Setup checklist | Show required capabilities and setup progress. |
| UX-04 | Capability explanation and OS handoff | Explain a single permission/capability and open the relevant system page. |
| UX-05 | App selection | Let the user choose the supported apps to restrict. |
| UX-06 | Access-duration setup | Choose how much temporary access is granted after a qualifying task. |
| UX-07 | Setup completion | Confirm what is configured and what remains unavailable. |
| UX-08 | Beranda | Provide the main entry point and current focus/access state. |
| UX-09 | Activity type selection | Choose tilawah or memorization. |
| UX-10 | Passage selection | Choose continuation, surah/ayah, page range, or sequential journey. |
| UX-11 | Passage review | Confirm the selected canonical passage before starting. |
| UX-12 | Tilawah activity | Present the reading passage and the recording action. |
| UX-13 | Memorization activity | Present the selected passage context and memory-task controls. |
| UX-14 | Recording state | Make active audio capture unmistakable and controllable. |
| UX-15 | Verification processing | Explain that local processing is in progress. |
| UX-16 | Verification result | Show qualified, not qualified, uncertain, technical failure, or cancelled outcome. |
| UX-17 | Access-release status | Show the applicable access-release condition: when a selected app is foregrounded, confirm that no overlay remains attached or is scheduled (and confirm removal/app-state checks if one was attached); when no selected app is foregrounded, confirm that no overlay is attached or scheduled to cover a selected app. Only then may the timer start. |
| UX-18 | Temporary-access active | Show remaining access time and current focus status. |
| UX-19 | Blocking Overlay | Explain why the selected app is covered and route the user back to Quran First. |
| UX-20 | Progress overview | Show separate tilawah and memorization progress summaries. |
| UX-21 | Activity history | Show dated activity attempts and outcomes. |
| UX-22 | Activity detail | Show the passage, activity type, date, outcome, and supported feedback. |
| UX-23 | Focus settings | Edit selected apps and temporary-access duration. |
| UX-24 | Permission/capability status | Show current access state and recovery path. |
| UX-25 | Quran content information | Show the active Quran edition and content availability/version. |
| UX-26 | Privacy and help | Explain local audio processing, data controls, and known focus-control limitations. |

The final product may combine closely related screens when this improves clarity, but it must preserve the required states and user decisions.

## 5. First-time setup

### 5.1 Welcome screen

The Welcome screen should explain in plain Indonesian:

- Quran First links a Quran activity to temporary access to apps selected by the user.
- Users can perform tilawah or memorization.
- Audio verification is intended to run locally on the device.
- App restriction depends on Android permissions and system behavior and is not absolute.

The screen should provide one primary action to begin setup. Detailed technical explanations belong behind concise help links, not in the main welcome copy.

### 5.2 Focus-control explanation

Before requesting any special access, explain:

- what a Blocking Overlay does;
- why Usage Access is being requested if the prototype confirms it is needed;
- why Display over other apps access is being requested if needed;
- that the overlay does not suspend the selected app;
- that system navigation, direct notification actions that do not open the app, critical system screens, permission revocation, stopping, or uninstalling may limit the behavior; and
- that the user remains in control of Android.

Do not use phrases such as "impossible to bypass", "fully locks your phone", or "blocks everything".

### 5.3 Setup checklist

The checklist should show the steps relevant to the selected implementation:

1. understand how focus control works;
2. grant the capabilities actually required by the validated implementation;
3. select supported apps;
4. choose temporary-access duration; and
5. review setup status.

Each step should have a visible state: not started, action required, ready, unavailable, or needs attention.

If app restriction is unavailable on the device, the user should still be able to explore unaffected Quran features where the final product scope allows it. The app must not claim focus control is ready.

### 5.4 Permission/capability handoff

For each capability:

1. show a short rationale and the exact feature it enables;
2. show what will happen when the user continues;
3. open the most direct supported Android prompt or Settings destination;
4. re-check the capability automatically when the app returns to the foreground; and
5. update the checklist based on the verified state.

Do not use a manual "I enabled it" button as the only way to refresh status. Do not repeatedly prompt after a denial without explaining the impact and user choice.

The exact required capability list is still subject to the Android prototype and policy review in Document 4.

### 5.5 App selection

The screen should:

- show a searchable list of apps that are actually eligible under the approved Android package-visibility approach;
- show each app's name and icon when available;
- let users select and deselect apps clearly;
- show selected count;
- explain when an app cannot be listed or selected; and
- provide a clear empty state when no eligible apps are found.

Do not request broad package visibility merely to simplify the list. Do not imply that every installed app can be selected unless the implementation and distribution policy support that.

The user must review the selected-app list before completing setup.

### 5.6 Temporary-access duration

The screen must label the setting clearly as:

**"Waktu akses setelah bacaan berhasil diperiksa"**

Do not label it as "lama aplikasi terkunci".

The screen should show the selected duration and explain that the countdown begins only after the focus controller establishes the applicable access-release condition. If a selected app is foregrounded and a Blocking Overlay was confirmed visible during the current pending-focus session, confirm its removal and run the best-available app-state checks. If a selected app is foregrounded but no overlay was ever confirmed visible during that pending-focus session, keep the timer inactive and show focus control as limited/unknown. If no selected app is foregrounded, confirm that no overlay is attached or scheduled to cover a selected app and that required focus-control capabilities remain ready. These are platform-observable application signals, not a guarantee that Android has verified every target-app interaction.

The actual duration choices, minimum/maximum, and whether activity-specific overrides are supported remain open. Do not hard-code a list of durations into this specification.

### 5.7 Setup completion

Show:

- the selected apps;
- the configured access duration;
- which capabilities are verified as ready;
- any limitations or unavailable items; and
- the next action to open Beranda.

Use distinct copy for "setup completed" and "focus control ready". Setup can be completed while focus control is still unavailable or limited.

## 6. Beranda

Beranda is the app's main operational screen. It should answer three questions immediately:

1. Is focus control configured and what is its current state?
2. Which Quran activity can I start?
3. If I already made progress, where can I continue?

### 6.1 Recommended content hierarchy

1. **Focus/access status card:** show pending, active, limited, unavailable, or unknown status.
2. **Temporary access countdown:** show only when access has actually been confirmed active.
3. **Activity entry points:** two clear primary options—Tilawah and Hafalan.
4. **Continue suggestions:** show independent continuation suggestions for tilawah and memorization when saved positions exist.
5. **Small progress summary:** optionally show a concise daily activity summary, linking to Progres.

Do not overload Beranda with complex analytics, long explanations, or multiple competing primary buttons.

### 6.2 Focus-status card states

| State | Suggested user-facing label | Expected action |
|---|---|---|
| Not configured | "Atur aplikasi yang ingin dibatasi" | Open Focus settings/setup. |
| Ready/pending | "Fokus aktif — selesaikan aktivitas Al-Qur'an untuk membuka akses sementara" | Start tilawah or memorization. |
| Overlay confirmed visible | "Aplikasi pilihan sedang tertutup oleh penghalang Quran First" | Continue Quran activity. |
| Overlay requested / status not yet confirmed | "Quran First sedang mengaktifkan pembatasan" | Show honest pending status; do not claim it is already blocked. |
| Temporary access active | "Akses sementara aktif" with remaining time | Show countdown and access details. |
| Access release pending | "Bacaan memenuhi syarat. Menyiapkan akses..." | Wait for the applicable access-release condition to be established. |
| Re-lock pending | "Waktu akses habis. Mengaktifkan kembali fokus..." | Reconcile overlay state. |
| Limited/unavailable | Explain the missing permission or device limitation | Open relevant recovery step. |
| Unknown | "Status pembatasan belum dapat dipastikan" | Explain what can be checked or retried. |

The wording above is illustrative and must be validated with Indonesian users.

### 6.3 Continue suggestions

If a last-verified position exists, Beranda may show a separate continuation card for each activity type:

- "Lanjutkan Tilawah" with its saved passage;
- "Lanjutkan Hafalan" with its saved passage.

These suggestions must not imply that the user must continue in sequence. Provide an equally clear route to choose another passage.

Do not show a continuation card when no valid position exists or when the saved reference cannot be resolved against the active content edition.

## 7. Activity type selection

The activity selection screen should present two distinct choices:

### Tilawah

Description: "Membaca ayat yang dipilih sambil mengikuti teks Al-Qur'an."

Primary action: "Mulai Tilawah".

### Hafalan

Description: "Menyetorkan ayat yang dipilih dari ingatan."

Primary action: "Mulai Hafalan".

The exact memorization presentation—whether the selected text is hidden throughout the attempt, revealed only after submission, or optionally shown as a study aid—is **OPEN**. The UI must not silently choose a behavior before the product owner approves it.

## 8. Passage selection

### 8.1 Selection methods

The passage-selection screen should provide three clear methods:

1. **Surah & ayat:** select a surah, starting ayah, and ending ayah.
2. **Halaman:** select starting and ending page, only when a verified MSI Usmani page map is installed and authorized.
3. **Lanjutkan urutan:** continue the optional sequential journey or start it from the beginning when no saved cursor exists.

Keep two concepts distinct for each activity type: (1) continuing from the last successfully verified passage of that activity type, and (2) continuing the optional sequential Quran journey from its own saved cursor. The Beranda cards "Lanjutkan Tilawah" and "Lanjutkan Hafalan" refer to the last verified passage; the separate "Lanjutkan urutan" option uses the sequential-journey cursor. Do not infer one position from the other.

The app must always allow the user to choose another passage manually.

### 8.2 Surah and ayah selection

Expected interaction:

1. choose a surah;
2. select the starting ayah;
3. select the ending ayah;
4. show the resolved passage range; and
5. continue to Passage Review.

Reject invalid or reversed ranges and explain what needs to be corrected.

The first release's minimum passage-selection requirement is a range within one surah. A range spanning multiple surahs remains outside the currently agreed minimum unless separately approved.

### 8.3 Page range selection

Page selection must be disabled if the active MSI Usmani content package does not include a verified and authorized page map.

When available:

1. choose the starting page;
2. choose the ending page;
3. resolve the selection to canonical surah/ayah boundaries;
4. display the resolved range; and
5. continue to Passage Review.

Never guess page boundaries or silently use a different Quran edition's page map.

### 8.4 Sequential journey

The user may choose to follow an ordered journey from the beginning to the end of the Quran.

The screen should show:

- the saved sequential-journey cursor, if available;
- the suggested next passage, once the journey chunking rule is approved;
- the last successfully verified passage for the current activity type, shown separately from the ordered-journey suggestion;
- an option to start from the beginning when no cursor exists; and
- an option to choose a different passage manually.

The exact size of a sequential chunk and the rule for how a manually selected passage affects the separate journey cursor remain open. Until these rules are approved, show only the continuation information that can be computed safely.

### 8.5 Passage Review

Before recording, show:

- activity type (tilawah or memorization);
- Quran edition name/version;
- surah and ayah range;
- page range if page selection was used;
- selection method; and
- a clear action to begin the activity.

If the reference data is unavailable, corrupted, or mismatched, do not allow the user to proceed to verification against an unknown reference.

## 9. Tilawah activity screen

The Tilawah activity screen should focus on reading the selected passage.

Proposed elements:

- selected surah and ayah range;
- verified Arabic passage text from the active Quran content package;
- clear separation between Arabic Quran text and any explanatory interface text;
- readable text size and line spacing;
- passage navigation, if multi-ayah scrolling is required;
- a clear start-recording action; and
- a visible recording/processing state once capture begins.

Do not render publisher page images, scanned mushaf pages, or proprietary fonts unless redistribution rights have been confirmed. Prefer rendering the approved text data with a properly licensed font.

The exact Arabic font, Uthmani text rendering, line-break behavior, and whether to show translations or tajwid color annotations remain open. Any displayed Quran text must preserve the approved source text and must not be silently normalized or rewritten.

## 10. Memorization activity screen

The Memorization screen should show the selected passage reference and the controls needed to submit a recitation from memory.

The content display mode is **OPEN**:

- text hidden during recitation;
- text visible as a study aid;
- text revealed after submission; or
- a user-selected mode.

Do not implement these as multiple settings without product approval. The final decision must match the intended meaning of a memorization submission and must be consistent across the recording and verification flows.

The user must always be able to confirm which passage is being submitted, even when the text itself is hidden during the attempt.

## 11. Recording experience

### 11.1 Before recording

Before microphone capture starts, show:

- the selected activity type;
- the selected Quran passage;
- that audio is processed locally on the device;
- a clear Start Recording action; and
- the current microphone permission state if not yet granted.

Request microphone permission in context, when the user starts a feature that requires it.

### 11.2 Recording state

While recording:

- show an unmistakable recording indicator and elapsed recording time;
- make it clear that the microphone is active;
- provide an obvious Stop/Finish action;
- avoid ambiguous decorative animations that look like a recording state;
- do not record in the background or after the task is cancelled; and
- handle interruption or app lifecycle changes safely.

The exact waveform visualization, pause/resume behavior, recording-duration limits, and automatic silence-stop behavior remain open until the audio pipeline is selected and tested.

### 11.3 Stop and submit

When the user stops recording, show a short confirmation of the submission action if needed to prevent accidental submission. The app must distinguish:

- recording stopped;
- audio submitted to the local verifier; and
- verification completed.

Do not imply that stopping a recording means the Quran activity already qualified.

## 12. Verification processing and result screens

### 12.1 Processing state

When local inference runs, show a calm and concise status such as:

"Memeriksa bacaan di perangkat ini..."

Do not say "Mengirim audio ke server" or imply that the recording is uploaded. Do not show a fake progress percentage unless the verifier provides a meaningful progress signal.

If processing takes longer than expected, provide a clear waiting state and a safe cancellation option where technically supported.

### 12.2 Qualified result

Show:

- "Bacaan memenuhi ketentuan sesi ini" or another approved neutral phrase;
- activity type and selected passage;
- supported feedback or coverage information, only if validated;
- the activity's saved progress status; and
- a separate access-release status.

Do not show the access timer as running until the focus controller establishes the applicable access-release condition defined in Documents 3–5. Do not imply that Android provides an authoritative guarantee of every interaction with another app.

### 12.3 Not-qualified result

Show:

- a neutral statement that the submission did not meet the currently configured task criteria;
- only the specific differences supported by the validated verifier;
- a safe retry action; and
- reassurance that technical or uncertain input is not being treated as a definitive Quran judgement.

Avoid shaming or religious verdict language.

### 12.4 Uncertain result

Show that the app could not assess the recitation confidently. Explain possible technical or audio reasons when supported, and provide a retry option.

An uncertain outcome must not grant temporary app access or advance verified Quran progress.

### 12.5 Technical failure

Examples include microphone permission unavailable, no usable audio, model unavailable, model integrity failure, reference data missing, or unsupported device.

The UI must explain the next supported action. It must not turn a technical failure into a recitation error or a successful result.

### 12.6 Cancelled

Record cancellation according to the approved retention policy and return the user to a safe screen. A cancelled attempt must not advance verified progress or trigger app access.

## 13. Access release and temporary access

### 13.1 Access-release status

After a qualified result, show a distinct transition state:

1. Quran activity is verified.
2. If a selected app is currently foregrounded and a Blocking Overlay was confirmed visible during the current pending-focus session, Quran First requests that it be hidden and confirms removal using documented best-available foreground/window checks.
3. If a selected app is foregrounded but no overlay was ever confirmed visible during that pending-focus session, do not treat absence as successful release: keep the timer inactive and show focus control as limited/unknown.
4. If no selected app is foregrounded, confirm that no Blocking Overlay is attached or scheduled to cover a selected app and that required focus-control capabilities remain ready.
5. These checks are application-level signals, not an Android guarantee that all target-app interactions are usable.
6. Only after the applicable condition is established does the persisted access timer begin.

If the relevant condition cannot be confirmed, display that the Quran activity passed but temporary app access has not been confirmed. Do not show an active countdown.

### 13.2 Temporary-access active

When confirmed active, show:

- remaining access time;
- the selected-app configuration summary;
- a plain-language statement that the timer measures elapsed access time, not only time actively spent in selected apps; and
- the current focus-control status.

The timer must remain consistent when the user leaves and reopens Quran First. It must be calculated from the persisted deadline.

Do not invent a pause timer, extend access, or reset the timer when the app is closed unless a separate product rule is approved.

### 13.3 Expiry and re-lock

When the deadline expires:

- show that the temporary-access period has ended;
- change the focus status to pending;
- show whether overlay restoration is pending, confirmed, failed, or unknown; and
- avoid stating that a selected app is blocked unless the overlay status is confirmed.

If a selected app is already in the foreground, Quran First attempts to show the overlay. If no selected app is open, the overlay is attempted at the next detected opening.

## 14. Blocking Overlay UX

The Blocking Overlay is an Android platform surface, not a normal Quran First screen. It must use minimal content and must not behave like a second app launcher.

### 14.1 Overlay content

Recommended content:

- Quran First name or simple mark;
- a clear message such as "Saatnya menyelesaikan tilawah atau hafalan";
- concise explanation that access becomes available after the selected task qualifies; and
- one action to open Quran First.

The overlay must not display an in-overlay X, dismiss, skip, "use anyway", or countdown-to-dismiss control.

### 14.2 Overlay behavior

- The overlay covers the selected app's usable activity area to the extent supported by Android.
- Touches inside the overlay's blocking area must not activate controls in the covered app.
- System navigation and critical system controls remain available.
- If the overlay is not confirmed visible, the app must not claim that the selected app is covered.
- The overlay must not attempt to cover the status bar, keyboard, notification shade, Home/Back/Overview controls, or other protected system surfaces.
- Direct notification actions that do not open the selected app are not guaranteed to be covered.
- The overlay must not collect or inspect the covered app's screen content.

### 14.3 Overlay failure and recovery

If overlay permission is revoked, the OS prevents display, or the operation cannot be confirmed, show the issue in Quran First's focus status and provide a supported recovery path. Do not try to prevent the user from changing Android settings or stopping/uninstalling Quran First.

## 15. Progress and history

### 15.1 Progress overview

The Progres destination should show independent sections or tabs for:

- Tilawah; and
- Hafalan.

Do not combine them into one score. Their underlying units and qualification rules may differ.

The first version should prioritize readable facts over complex analytics. Exact quantity measures, streaks, chart types, and report calculations remain open.

### 15.2 Daily and weekly summary

Provide an understandable way to switch between daily and weekly views.

The summary should:

- identify the period it covers;
- distinguish tilawah from memorization;
- count only qualified activities as verified completions;
- show attempts separately if they are included;
- use the approved local-date and week-start rules; and
- link to the underlying activity history.

Do not invent metrics such as a combined Quran score or a streak unless their meaning and calculation have been approved.

### 15.3 Activity history

Each history row should show at least:

- date/time;
- activity type;
- surah and ayah range;
- outcome; and
- whether the activity advanced verified progress.

Use clear text labels for all outcomes. A color or icon may support the label but cannot replace it.

### 15.4 Activity detail

The detail screen may show:

- selected passage and Quran edition/version;
- activity type;
- attempt start/submission/completion time where available;
- verification outcome;
- only validated findings and feedback;
- the related progress update, if any; and
- technical status separated from Quran assessment.

Do not expose raw model scores or internal diagnostic tensors as if they were meaningful religious grades.

## 16. Settings and support

### 16.1 Focus settings

Users should be able to:

- review and change selected apps;
- review and change temporary-access duration;
- inspect whether required capabilities are ready; and
- read the limitations of the Blocking Overlay.

### 16.2 Capability status and recovery

Show separate rows for each required capability, with status, purpose, and a recovery action when possible. Refresh automatically on return from Android Settings.

The app must distinguish permission state from actual focus-control performance. A granted permission does not prove that foreground detection or overlay behavior is currently working.

### 16.3 Quran content information

Show the current Quran edition/source/version and whether required content data is available locally.

If the app cannot load a valid content package, explain that the selected passage cannot be checked yet. Never silently switch to an unapproved Quran edition or a different page mapping.

### 16.4 Privacy and help

Explain in plain language:

- microphone use happens only during a user-initiated recitation task;
- audio inference is intended to occur on-device;
- audio is not uploaded for cloud inference;
- what activity/history data is retained, once the privacy policy is finalized; and
- the known limitations of Android app restriction and AI assessment.

Do not claim "no data ever leaves the device" unless every networked component, analytics SDK, model download, crash service, and support flow has been verified against that statement.

## 17. Visual design direction

The visual direction is **Modern Premium Digital**: sleek, sophisticated, elegant, and technology-forward. Quran First should feel like a carefully crafted premium productivity/wellness application—not a traditional religious app.

### 17.1 Visual language

- Use a refined dark-first foundation, such as deep midnight, graphite, or near-black surfaces, with carefully controlled luminous gradients.
- Explore sophisticated gradient accents—such as indigo, electric blue, violet, or teal—rather than defaulting to conventional green-and-gold religious branding.
- Use glassmorphism selectively for meaningful surfaces: translucent cards, layered panels, subtle background blur, fine low-contrast borders, and restrained highlights. Do not make every component glass; text and controls must remain crisp and readable.
- Prefer generous negative space, precise alignment, rounded but not overly playful geometry, subtle depth, and strong typographic hierarchy.
- Use a clean contemporary sans-serif for Indonesian interface text. Choose the Arabic Quran font separately based on MSI text fidelity, legibility, and redistribution rights.
- Keep the Quran passage as the visual focus during reading and memorization. Premium styling must never compromise Arabic glyph clarity, diacritics, line spacing, or reading comfort.
- Use simple, consistent line icons. Avoid mosque silhouettes, crescents, decorative calligraphy, ornate Islamic geometric borders, and other literal religious motifs as the app's default visual identity.
- Avoid visual clutter, excessive badges, gamified rewards, and dashboard overload.

### 17.2 Gradient and surface treatment

- Gradients should create atmosphere and hierarchy, not compete with content. Use them on selected hero areas, primary actions, progress highlights, or ambient backgrounds.
- Glass surfaces should use restrained transparency and blur with sufficient contrast in every supported theme and device condition.
- Use subtle shadows, edge highlights, and layered elevation rather than heavy drop shadows or thick borders.
- Avoid placing small text over busy gradient regions. Provide stable, high-contrast content surfaces behind important information.
- Keep status colors semantically consistent and always pair them with text labels or icons.

### 17.3 Motion and interaction

Motion should feel elegant, fluid, and purposeful—not flashy or game-like.

- Use short, smooth transitions for navigation, card expansion, state changes, and progress updates.
- Use subtle opacity, scale, and position transitions to communicate hierarchy and continuity.
- Use restrained animated gradient or ambient background movement only where it does not distract from reading or recording.
- Make recording state unmistakable through a clear, purposeful indicator; never rely on decorative ambient animation.
- Use motion to explain the transition between qualified recitation, overlay release, active access, and re-lock states.
- Avoid long blocking animations, excessive parallax, bouncing, confetti, flashing, or motion that delays an essential action.
- Respect Android system animation settings and reduced-motion preferences. Provide an equivalent non-animated state wherever motion is reduced or disabled.
- Keep transitions responsive and lightweight on ordinary Android devices; do not make blur or animation performance a prerequisite for usability.

### 17.4 Brand and theme direction

The recommended starting point is a dark premium theme with restrained luminous gradient accents, while retaining a carefully designed light theme if product testing supports it. The exact palette, gradient tokens, typography, corner radii, elevation, animation timings, and light-theme treatment remain **OPEN** until a visual design system is reviewed.

The final design must be distinctive without relying on religious ornament. Any font, page image, calligraphy asset, or decorative resource must have appropriate redistribution rights.

## 18. Accessibility, localization, and adaptive layout

- Use Indonesian as the initial UI language unless another language is explicitly approved.
- Preserve Quran Arabic text exactly as provided by the authorized content source.
- Support right-to-left rendering for Arabic text while keeping Indonesian interface navigation left-to-right.
- Test mixed Arabic/Indonesian strings, punctuation, ayah markers, and screen-reader reading order.
- Support TalkBack labels and meaningful focus order for interactive controls.
- Do not convey status by color alone.
- Provide adequate text contrast and support system text scaling without clipping.
- Use at least 48dp × 48dp touch targets for interactive controls, following Android accessibility guidance.
- Respect status bar, navigation bar, gesture, keyboard, and display-cutout insets.
- Support edge-to-edge layouts without placing tappable controls beneath system navigation gestures.
- Adapt layout for compact phones and larger windows; do not stretch a phone layout awkwardly across a tablet or foldable screen.
- Test both gesture and three-button navigation.

Android's current guidance recommends edge-to-edge layouts with proper insets and avoiding interactive targets in system gesture areas. Android accessibility guidance recommends at least 48dp touch targets and meaningful descriptions for UI elements.

## 19. Empty, loading, and error states

Every screen that loads data or depends on a platform capability must define its non-happy path.

| Scenario | UI behavior |
|---|---|
| No selected apps | Explain that focus control is not configured and offer Focus settings. |
| App list unavailable or limited | Explain the limitation and show only supported selectable apps. |
| Permission missing | Explain the feature impact and open the supported system recovery flow. |
| No Quran progress | Show a simple first-activity prompt, not an empty chart. |
| No continuation position | Offer passage selection or start of the ordered journey. |
| Quran content package unavailable | Explain that the reference cannot be loaded and verification cannot proceed. |
| Page map unavailable | Disable page selection and explain that the active edition has no verified page mapping. |
| Microphone unavailable | Explain the permission/device issue and provide a supported recovery action. |
| Poor recording quality | Ask the user to retry; do not mark it as a Quran-reading mistake. |
| Model unavailable | Explain that local verification is unavailable; do not fall back to cloud inference. |
| Verification uncertain | Show uncertainty and offer retry; do not grant temporary app access. |
| Overlay hide/show unconfirmed | Show access/re-lock as pending or unknown; do not claim success. |
| Timer expired while app is open | Show re-lock pending/confirmed state based on actual platform status. |
| History unavailable/corrupt | Explain the problem; do not show fabricated zero progress. |

## 20. UX acceptance criteria

The first UI build should pass these user-visible scenarios:

1. A new user understands Quran First's purpose and the limitations of Blocking Overlay before granting special access.
2. The user sees only the capabilities needed by the validated implementation.
3. Returning from Android Settings refreshes capability status automatically.
4. The user can select supported apps and see which are selected.
5. The user understands that the configured duration is temporary access after successful verification.
6. Beranda clearly shows whether focus control is ready, pending, active, limited, or unknown.
7. The user can start tilawah or memorization directly from Beranda.
8. The user can select a passage by surah/ayah range.
9. The user can select by page range only when a verified MSI Usmani page map is available.
10. The user can opt into an ordered Quran journey and can still choose another passage freely.
11. Tilawah and memorization continuation suggestions remain independent.
12. The user can review the selected passage before recording.
13. Microphone capture starts only after an explicit user action and has a visible recording state.
14. The user can stop/cancel recording and understand whether audio has been submitted.
15. The processing screen states that verification runs locally.
16. Each verification outcome has distinct wording and a clear next action.
17. A technical or uncertain outcome is not presented as a Quran-recitation mistake.
18. A qualified verification result is shown separately from overlay/access status.
19. The access timer is visible only after the applicable access-release condition is established: a foreground selected app must have had its overlay confirmed visible in the current pending-focus session and then removed; a foreground selected app with no confirmed overlay keeps the timer inactive; when no selected app is foregrounded, no overlay is attached or scheduled and the required focus capabilities remain ready.
20. Timer expiry shows pending/confirmed/failed/unknown re-lock status truthfully.
21. The Blocking Overlay has no dismiss, skip, or close control but preserves Android system navigation.
22. History distinguishes attempts from verified completions.
23. Progress separates tilawah and memorization.
24. Daily and weekly summaries clearly identify their time period and count only qualified records as verified completions.
25. The app remains understandable with TalkBack, text scaling, and system dark mode if dark theme is supported.
26. Tappable controls meet minimum touch-target guidance and do not conflict with system gesture areas.
27. Content and controls remain usable across supported screen sizes and Android navigation modes.

## 21. Decisions still open

1. Detailed visual design system: exact palette and gradient tokens, typography, icon system, corner radii, elevation, glass treatments, animation timings, and light-theme treatment.
2. Final Arabic Quran font and rendering approach, subject to license and MSI text fidelity.
3. Whether dark theme follows the system, is manually selectable, or both.
4. Final wording for onboarding, overlay, verification results, and error/recovery messages.
5. Whether memorization text is hidden during recording, visible as a study aid, or selectable by the user.
6. Recording pause/resume, maximum duration, silence detection, and confirmation behavior.
7. Final access-duration choices and whether the setting can vary by activity.
8. Whether any notifications are required for timer status, expiry, or ongoing monitoring.
9. Exact progress metrics, report filters, charts, and history date formatting.
10. Whether export, sharing, or deletion of individual activity records is available in the initial release.
11. Exact setup sequence after the Android overlay prototype and policy review.
12. Supported phone/tablet/foldable form factors for the initial release.

These decisions must be made explicitly before the corresponding visual or interaction details are treated as final.


## 21A. UX acceptance gate for access release

A Quran verification result and access availability are two separate facts. The qualified result screen must remain visible and truthful even when the focus controller cannot establish release.

Use these states consistently:
- **Bacaan memenuhi ketentuan sesi** — only after the approved qualification policy returns QUALIFIED.
- **Menyiapkan akses sementara** — release operation is in progress; countdown is not active.
- **Akses sementara aktif** — only after the correct release condition is confirmed and deadline is persisted.
- **Akses belum dapat dipastikan** — relevant platform signal/capability is failed, stale or unknown; no countdown.
- **Fokus terbatas/tidak tersedia** — app selection, foreground observation, overlay permission or execution capability is unavailable.

Never use "aplikasi sudah terbuka" based only on a hide request or permission grant. Never imply the OS has guaranteed that every interaction with a selected app is accessible.

The initial visual/interaction prototype must use simulated focus states only in a developer-labelled build; any fake/forced result must be impossible to enable in production.



## 21B. Cross-document traceability and prototype boundary

The UI must display no test-only qualification signals, forced overlay states, sample package allowlists, model-debug values, or fake countdowns in production variants. Prototype-only screens must be isolated from production navigation and cannot write verified progress or request access grants.

Use the Decision Register as the single source for open choices. Access-release wording must stay synchronized with Documents 03–05 and 10; verification-result wording must stay synchronized with Document 07; audio and app-use privacy copy must stay synchronized with Document 09.


## Audit remediation links

- [Decision Register](DECISION-REGISTER.md)
- [Android Feasibility Prototype](PROTOTYPE-ANDROID-FEASIBILITY.md)
- [AI Verification Prototype](PROTOTYPE-AI-VERIFICATION.md)
- [Best-Practice Research References](RESEARCH-REFERENCES.md)

The register is the single source of truth for unresolved decisions. Prototype specifications are evidence plans; they do not approve production permissions, model deployment, automatic access grants, or changes to the privacy baseline.

## 22. References

- [Android edge-to-edge design guidance](https://developer.android.com/design/ui/mobile/guides/layout-and-content/edge-to-edge)
- [Android system bars guidance](https://developer.android.com/design/ui/mobile/guides/foundations/system-bars)
- [Android app accessibility guidance](https://developer.android.com/guide/topics/ui/accessibility/apps)
- [Jetpack Compose accessibility API defaults](https://developer.android.com/develop/ui/compose/accessibility/api-defaults)
- [Android adaptive app guidance](https://developer.android.com/develop/adaptive-apps/guides/get-started-with-adaptive-apps)
- [Android special permission guidance](https://developer.android.com/training/permissions/requesting-special)
- [Android UsageStatsManager](https://developer.android.com/reference/android/app/usage/UsageStatsManager)
- [Android application overlay behavior](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#TYPE_APPLICATION_OVERLAY)

