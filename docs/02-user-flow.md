# User Flow

**Status:** Initial draft  
**Parent document:** [Product Vision](01-product-vision.md)

## 1. Purpose

This document describes how a person uses Quran First from initial setup through Quran activity, temporary app access, automatic re-locking, and progress review.

It describes the intended product journey, not the final screen design or platform implementation.

## 2. Main user journey

The main journey has three connected parts:

1. **Set up focus control:** choose the apps to restrict and set the temporary access duration.
2. **Complete a Quran activity:** perform tilawah or submit a memorization recitation and receive a verification result.
3. **Review activity:** see the activity in history and in the progress summary.

## 3. First-time setup

1. The user opens Quran First.
2. Quran First explains that app restriction depends on operating-system capabilities and the permissions the user grants.
3. The user grants the permissions needed by the selected platform.
4. The user chooses which apps Quran First should restrict.
5. The user chooses the temporary access duration that will apply after a Quran task qualifies.
6. Quran First shows the selected apps and the configured duration.
7. Setup is complete when the required capabilities have been checked. While a Quran task is pending, Quran First attempts to show a Blocking Overlay whenever a selected app is detected in the foreground. Setup completion does not guarantee that the overlay is currently visible or that every launch path is covered. This is a best-effort screen-level barrier, not operating-system suspension of the selected app.

**Important:** The duration configured here is the time the user gets to access selected apps after a successful Quran task. It is not a countdown for how long the apps remain locked.

Android is prioritized for the first implementation. Exact permission screens and setup sequence will be specified after the Android app-restriction mechanism has passed feasibility testing. iOS remains a possible later platform.

### Permission setup experience

Permission setup is a first-class part of onboarding. The goal is to make it feel like a guided setup flow, not a collection of help articles.

The intended experience:

1. Quran First checks which required capabilities are already available.
2. It shows only the permissions that are still needed for the user's chosen setup.
3. Each permission has a short, plain-language explanation of what it enables and why it is needed.
4. When the operating system supports a direct permission prompt, Quran First opens that prompt from the relevant step.
5. When the operating system requires a Settings visit, Quran First opens the most specific supported system page for that permission instead of giving generic navigation instructions.
6. When the user returns to Quran First, the app checks the permission status again and updates the setup step automatically.
7. The user sees a clear status for each required capability: ready, not enabled, or unavailable/restricted.
8. If a permission is denied or unavailable, Quran First explains which feature is affected and what options remain. It must not pretend the permission was granted.

Permission UX requirements:

- **No permission dump at first launch.** Ask only for capabilities needed by the feature the user is setting up or about to use.
- **No generic directions as the default.** Prefer native system prompts, supported deep links to the exact Settings page, or system-provided pickers.
- **No silent granting or deceptive prompts.** The user must make the system-level choice themselves wherever the operating system requires it.
- **Automatic status refresh.** Re-check permissions when the app returns to the foreground; do not make users tap a separate "I have enabled it" confirmation as the only way to update status.
- **One setup checklist.** Keep the user in one coherent Quran First setup experience, even when the operating system temporarily takes them to Settings.
- **Request in context.** Explain and request a permission close to the moment the relevant feature is configured or used.
- **Ask only for necessary permissions.** Every permission must map to a specific product capability. Avoid permissions that are merely convenient for implementation.
- **Offer a recovery path.** When a user declines a permission, explain the impact and allow them to continue with unaffected features where possible.

For the Android Blocking Overlay prototype, the candidate special access includes Usage Access (to detect selected apps in the foreground) and Display over other apps (to show the overlay). Quran First must explain each access separately, open the relevant Android Settings page, and check the state again when the user returns. The final permission inventory still depends on the prototype and policy review. Android runtime permissions, Android special app access, and iOS Screen Time authorization must not be presented as if one generic permission procedure applies to all platforms.

### Permission experience as a platform-selection criterion

The first-release platform must be evaluated not only for whether it can restrict apps, but also for how much permission friction it creates for an ordinary user.

The platform evaluation must compare:

- whether app selection can use a native system picker;
- how many separate system prompts or Settings visits are required;
- whether Quran First can open the most specific supported system page;
- whether permission status can be checked reliably when the user returns;
- whether the chosen APIs require special entitlements, declarations, or store approval; and
- how the experience behaves when a user declines, revokes, or cannot grant a permission.

Current direction: Android is prioritized for the first implementation; iOS remains a possible later platform. This priority does not mean app restriction has already been proven feasible:

- **iOS:** Apple's Family Controls framework includes a system-provided app and website picker. Distribution requires the Family Controls entitlement to be requested and approved by Apple. This may offer a more coherent selection and authorization experience, but entitlement approval is a release dependency.
- **Android:** The first prototype will combine Usage Access with the Display over other apps special access. Usage Access is used to detect a selected app after it becomes foreground; the overlay covers that app's normal activity window while a Quran task is pending. Android also filters visibility of installed apps by default. Broad visibility through `QUERY_ALL_PACKAGES` is restricted by Google Play policy, so the implementation must first test whether scoped app visibility is sufficient and must not assume broad access will be approved. The overlay does not suspend the target app, can appear with a delay, and cannot guarantee coverage of direct notification actions that do not open the app or critical Android system screens.

Official references:
- [Android runtime permission guidance](https://developer.android.com/training/permissions/requesting)
- [Android special permission guidance](https://developer.android.com/training/permissions/requesting-special)
- [Android UsageStatsManager](https://developer.android.com/reference/android/app/usage/UsageStatsManager)
- [Android overlay permission](https://developer.android.com/reference/android/Manifest.permission#SYSTEM_ALERT_WINDOW)
- [Android application overlay behavior](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#TYPE_APPLICATION_OVERLAY)
- [Android package visibility](https://developer.android.com/training/package-visibility)
- [Google Play QUERY_ALL_PACKAGES policy](https://support.google.com/googleplay/android-developer/answer/10158779)
- [Apple FamilyActivityPicker](https://developer.apple.com/documentation/familycontrols/familyactivitypicker)
- [Apple Family Controls entitlement](https://developer.apple.com/documentation/familycontrols/requesting-the-family-controls-entitlement)

For Android, do not finalize the permission flow or restriction mechanism until a prototype has tested the actual setup journey and selected-app restriction on current supported devices.


## 4. Everyday use

1. The user opens Quran First when they want to earn temporary access to their selected apps.
2. Quran First shows that focus mode is active. If a selected app is currently in the foreground, a blocking overlay should be visible over it.
3. The user chooses the Quran activity to complete:
   - tilawah; or
   - memorization submission.
4. The user completes the selected activity and submits the recitation for checking.
5. Quran First displays the verification result.
6. If the activity qualifies, Quran First records the verified activity and hides the blocking overlay.
7. After a qualified result, Quran First establishes the applicable access-release condition: if a selected app is foregrounded, the controller confirms that no overlay remains attached over it and none is scheduled while temporary access is active; if an overlay was attached, it must be removed and documented best-available app-state checks must pass, and if none was attached the controller confirms that state and surfaces any focus-control limitation. If no selected app is foregrounded, the controller confirms that no overlay is attached or scheduled to cover a selected app while temporary access is active.
8. Only then does the configured access timer start. If the condition remains failed or unknown, no active countdown is shown.
9. The user can see the remaining temporary-access time while it is active.
10. When the timer expires, Quran First returns to pending focus and attempts to show the overlay over a selected app already in the foreground or the next time one is detected.
11. The activity attempt and its outcome remain in history; only a qualified activity contributes to verified progress.

## 5. Tilawah flow

Before recording, the user selects or accepts a continuation passage using the rules in Document 6: a surah/ayah range, an authorized page range when a verified MSI Usmani page map is installed, or the optional sequential journey. Free passage selection remains available.

1. The user selects **Tilawah**.
2. The user performs the intended recitation activity.
3. The user submits the recitation for verification.
4. Quran First checks the submitted activity against the Quran reference and the agreed tilawah qualification rules.
5. Quran First shows the result:
   - **Qualifies:** continue to the access-release flow.
   - **Does not qualify:** show the result; focus mode remains active and the overlay continues to appear over selected apps when they are detected in the foreground.
   - **Needs review / uncertain:** do not grant access automatically; show that the result is uncertain.
   - **Technical failure:** explain the technical issue and offer a supported retry or recovery path; do not treat it as a recitation error.
   - **Cancelled:** record the cancelled attempt; do not advance verified progress or grant access.

## 6. Memorization submission flow

Before recording, the user selects or accepts a memorization passage using the same passage-reference rules in Document 6. Whether the selected text is hidden during the attempt, revealed after submission, or offered as a study aid remains open in Document 8.

1. The user selects **Memorization**.
2. The user submits a recitation from memory.
3. Quran First checks the submission against the selected Quran passage and the agreed memorization qualification rules.
4. Quran First shows the result:
   - **Qualifies:** continue to the access-release flow.
   - **Does not qualify:** show the result; focus mode remains active and the overlay continues to appear over selected apps when they are detected in the foreground.
   - **Needs review / uncertain:** do not grant access automatically; show that the result is uncertain.
   - **Technical failure:** explain the technical issue and offer a supported retry or recovery path; do not treat it as a recitation error.
   - **Cancelled:** record the cancelled attempt; do not advance verified progress or grant access.

## 7. Temporary access and focus-restoration flow

1. A Quran activity receives a qualifying verification result.
2. Quran First records the qualified activity and requests release of the focus restriction. If a selected app is currently covered, it requests that the Blocking Overlay be hidden. If no selected app is currently in the foreground, there may be no overlay to remove; the controller must still establish that the temporary-access state has been applied.
3. If a selected app is in the foreground and a Blocking Overlay was confirmed visible during the current pending-focus session, the controller must request its removal and confirm removal with the documented best-available foreground/window checks. If the selected app is foregrounded but no overlay was ever confirmed visible during the current pending-focus session, the absence of an overlay MUST NOT be treated as successful release: keep the timer inactive and show focus control as limited/unknown. These signals are not an Android guarantee that every interaction path will work.
4. If no selected app is in the foreground, the controller confirms that no Blocking Overlay is attached or scheduled to cover a selected app and that the required focus-control capabilities remain ready for the active session.
5. **Only after the applicable release condition is established does the configured timer start.** If the condition remains unknown or failed, the Quran activity stays qualified but the timer is not shown as active.
6. The user may use the selected apps while the timer is active.
7. When the configured duration expires, Quran First changes the focus state back to pending.
8. If a selected app is currently in the foreground, Quran First attempts to show the overlay again. If no selected app is open, it attempts to show the overlay the next time a selected app is detected in the foreground.

A successful AI verification result is not, by itself, proof that the overlay was successfully hidden. Likewise, timer expiry is not proof that the overlay was successfully displayed again.

This design does not suspend or disable selected apps. It places a screen overlay above the normal app window. It cannot guarantee coverage of direct notification actions that do not open the app, nor of critical Android system screens. Detection delays, overlay interruption, permission revocation, or process stoppage must be shown honestly and included in technical testing.

## 8. Progress and report flow

1. The user opens the progress area in Quran First.
2. The user can review their Quran activity history.
3. The user can view a daily summary.
4. The user can view a weekly summary.
5. The user can distinguish attempted activities from activities that successfully passed verification.

At minimum, activity history should identify the activity type, date, and verification outcome. Tilawah and memorization progress should remain distinguishable.

The exact metrics, charts, filters, and report export options are not defined here. They will be decided in the product requirements document.

## 9. Simple flow diagram

```mermaid
flowchart TD
    A[Open Quran First] --> B[Choose apps to restrict]
    B --> C[Set temporary access duration]
    C --> D[Focus pending; overlay is attempted when a selected app is detected]
    D --> E{Is a selected app currently foregrounded?}
    E -->|Yes| F[Show Blocking Overlay]
    E -->|No| G[Open Quran First directly]
    F --> H[Open Quran First from overlay]
    G --> I[Choose tilawah or memorization]
    H --> I
    I --> J[Select or continue passage]
    J --> K[Record and submit Quran activity]
    K --> L[Verify activity locally]
    L --> M{Does it qualify?}
    M -->|No, uncertain, technical failure or cancelled| N[Show outcome; no access grant; keep pending focus behavior]
    N --> I
    M -->|Yes| O[Record qualified activity]
    O --> P{Is a selected app foregrounded?}
    P -->|Yes| Q[Confirm no overlay remains; hide it if attached and run app-state checks]
    P -->|No| R[Confirm no overlay is attached or scheduled]
    Q --> S{Is the release condition established?}
    R --> S
    S -->|No / unknown| T[Show access pending; do not start timer]
    S -->|Yes| U[Start configured access timer]
    U --> V[Timer expires]
    V --> W[Return to pending focus state]
    W --> X[Show overlay on current or next detected selected app]
    X --> Y[Review history and progress]
```


## 9A. Product flow release gates

The flow is conditional on the Android and AI evidence gates. Until those gates pass, describe app restriction as best-effort and show its state as unavailable/limited/unknown when it cannot be confirmed.

A qualified Quran task and temporary app access are separate events:
- A qualified result is recorded in Quran activity history.
- The Focus Controller then evaluates the applicable release condition.
- If a selected app is foregrounded, a previously confirmed overlay from the current pending-focus session must be removed and pass best-available app-state checks.
- If a selected app is foregrounded but no overlay was ever confirmed visible in that session, the timer remains inactive and focus status is limited/unknown.
- If no selected app is foregrounded, the controller must confirm that no overlay is attached or scheduled and the required capabilities remain ready.
- Failed or unknown release state means no active countdown is shown.

The AI prototype uses test-only outcomes and cannot unlock apps or advance production progress. See the [Android feasibility prototype](PROTOTYPE-ANDROID-FEASIBILITY.md) and [AI verification prototype](PROTOTYPE-AI-VERIFICATION.md).


## Audit remediation links

- [Decision Register](DECISION-REGISTER.md)
- [Android Feasibility Prototype](PROTOTYPE-ANDROID-FEASIBILITY.md)
- [AI Verification Prototype](PROTOTYPE-AI-VERIFICATION.md)
- [Best-Practice Research References](RESEARCH-REFERENCES.md)

The register is the single source of truth for unresolved decisions. Prototype specifications are evidence plans; they do not approve production permissions, model deployment, automatic access grants, or changes to the privacy baseline.

## 10. What this flow does not decide

The following details remain open and must not be assumed:

- Android overlay detection delay and reliability across devices;
- how selected-app launches from icons, recents, notifications, and external links behave;
- how direct notification actions that do not open the target app are handled or explained;
- what happens if Usage Access or Display over other apps permission is revoked;
- app selection behavior and package-visibility restrictions;
- the sequential-journey chunk size and how manually selected passages affect its cursor;
- exact qualification thresholds for tilawah and memorization;
- how many retries are allowed and whether partial attempts are saved;
- what happens if temporary-access release or focus restoration cannot be confirmed;
- whether access duration can be changed for each activity or only in settings;
- exact daily and weekly progress metrics; and
- whether reports can be exported or shared.

These decisions belong in the product requirements and business rules documents. Platform-specific behavior belongs in the technical architecture.
