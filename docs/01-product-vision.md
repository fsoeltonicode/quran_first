# Product Vision

**Status:** Approved by product owner  
**Product:** Quran First

## 1. The problem

People may want to reduce time spent in selected distracting apps, but a generic time limit does not connect that access to a meaningful personal priority. At the same time, completing Quran activities is more motivating when users can see their consistency and progress over time.

Quran First connects these needs: access to apps chosen by the user is conditional on completing a Quran activity, and completed activities contribute to a simple personal progress record.

## 2. Product vision

Help adults build a consistent Quran habit by temporarily restricting access to apps they choose, granting a user-configured period of access after a Quran task has been completed and verified, and showing users a clear record of their Quran activities and progress.

The product should feel like one understandable habit-building experience—not a complex productivity or analytics platform.

## 3. The two product pillars

### A. Focus control

Quran First lets users choose distracting apps and attempts to place a user-consented Blocking Overlay over a selected app when it is detected in the foreground while a Quran task is pending. After a task qualifies, the app attempts to release that restriction and grant temporary access. This is a best-effort screen-level barrier, not operating-system suspension.

### B. Progress visibility

Quran First records completed Quran activities and presents a simple view of the user's tilawah and memorization activity over time. Users should be able to understand what they have completed and how consistently they are practicing.

Progress visibility supports the Quran habit; it must not become a separate, complicated social or competition system. History preserves attempts and their outcomes, while verified progress is derived only from qualifying activities.

## 4. The core product loop

1. **Choose apps.** The user selects the apps that Quran First should restrict.
2. **Set access duration.** The user chooses how long the selected apps may be used after a successful Quran task.
3. **Apply focus restriction.** While a Quran task is pending, Quran First attempts to display a touch-consuming Blocking Overlay when a selected app is detected in the foreground. The selected app itself is not suspended, and detection/display may be delayed or unavailable on some devices.
4. **Complete a Quran task.** The user performs tilawah or submits a memorization recitation.
5. **Verify the task.** Quran First evaluates whether the submitted activity meets the qualification rules. AI may assist with Quran-content and recitation checking.
6. **Release the focus restriction.** If the task qualifies, Quran First asks its focus controller to release the Blocking Overlay and enter temporary-access state. This is not an operating-system unlock or package suspension.
7. **Start the access timer.** The configured duration begins only after the focus controller has confirmed the overlay-release condition using the approved platform signals. It does not count down while the user is completing the Quran task or while access release remains unconfirmed.
8. **Restore focus restriction.** When the access duration expires, Quran First attempts to show the Blocking Overlay over a selected app that is already foreground or at its next detected opening.
9. **Record progress.** The Quran activity and its outcome are saved to the user's activity history and reflected in progress summaries.

### Important timing rule

The configured duration is **temporary access time after successful verification**.

For example, if the user chooses 30 seconds, the 30-second timer starts when the selected apps become available. It does not count down while the user is still completing the Quran task.

## 5. Progress and reporting

Progress and reporting are part of the product vision, not an unrelated add-on.

The initial experience should include:

- **Activity history:** a dated record of tilawah and memorization attempts, including activity type and outcome (qualified, not qualified, uncertain, technical failure, or cancelled) where applicable. An attempted activity is not automatically a verified completion.
- **Progress overview:** a simple summary that helps the user see completed Quran activities over a selected period.
- **Daily and weekly reports:** a readable summary of activity and consistency for the day and week.

The first version should prioritize accurate, understandable records over elaborate charts, scores, or analytics. A report must distinguish an activity that was attempted from one that was successfully verified.

Exact progress metrics—such as how to measure quantity, duration, consistency, or memorization progress—must be decided in the requirements document after the task types and verification rules are defined. Do not invent a single score that mixes tilawah and memorization.

## 6. Intended users

The initial audience is adults who:

- use their own personal devices;
- want to reduce access to apps that distract them;
- want Quran recitation or memorization to be part of their daily routine;
- want to review their Quran activity and consistency; and
- are willing to grant the operating-system permissions needed for app restriction.

Android is prioritized for the first implementation. iOS remains a possible later platform. Android public-release readiness is conditional on the technical feasibility and distribution/policy gates in Document 4.

## 7. Initial product scope

The initial product should support the capabilities needed for focus control and basic progress visibility:

**Focus control**
- selecting apps to restrict;
- configuring the temporary access duration;
- attempting the best-effort Blocking Overlay over selected apps detected in the foreground while a Quran task is pending;
- completing tilawah or memorization submission;
- evaluating whether the Quran task qualifies;
- releasing the focus restriction after qualification, subject to the applicable access-release condition;
- starting the timer only after that condition is established; and
- attempting to restore the Blocking Overlay after the timer expires.

**Progress visibility**
- recording Quran activity attempts and their outcomes;
- deriving verified progress only from qualifying activities;
- viewing dated activity history and verification outcomes; and
- viewing simple daily and weekly progress summaries.

## 8. Product boundaries

Quran First is not intended to become a general-purpose device-management, social, or business analytics platform.

The following are outside the initial product scope unless explicitly approved later:

- managing another person's device;
- enterprise, school, or mobile-device-management administration;
- claiming that app blocking is impossible to bypass;
- social feeds, public leaderboards, or community competitions;
- complex reward economies, points, or monetization mechanics;
- advanced analytics or elaborate scoring systems;
- cloud-based audio inference or uploading Quran recordings for verification; and
- unrelated device-monitoring features.

## 9. Product principles

### Simple before extensive

Every feature must support the focus-control loop or help users understand their Quran activity. Do not add layers of configuration or infrastructure without a demonstrated need.

### User-controlled restrictions

The user chooses which apps to restrict and the temporary access duration.

### Permission setup should be low-friction

Setting up Quran First must not feel like a technical chore. The app should request only the permissions needed for the user's chosen features, explain their purpose in plain language, and use the most direct system-supported activation flow available. Users should not be left to follow generic, multi-step instructions when a direct system prompt, picker, or relevant Settings handoff is available. The operating system remains in control of granting protected permissions.

### Quran task before temporary access

While a Quran task is pending, Quran First attempts to display the Blocking Overlay when a selected app is detected in the foreground. This does not suspend the selected app, and overlay coverage may be delayed or unavailable on some Android paths or devices.

### Progress should be understandable

Show users what they actually completed. Keep tilawah and memorization records distinct when their units or success criteria differ.

### Separate responsibilities

AI assists with Quran verification. The focus controller handles capability state, Blocking Overlay requests, access-release conditions, timing, and re-lock attempts. Progress records reflect Quran activity and verification results; overlay operations do not create Quran completion records.

### Honest platform behavior

App restriction depends on operating-system APIs, permissions, lifecycle behavior, and device-specific limitations. The product must communicate these limitations honestly.

### Privacy by design

The initial direction is on-device audio processing and inference, with no cloud upload of Quran audio for inference. Progress data should be kept only as needed for the user's history and summaries; detailed retention rules remain to be decided.

## 10. Confirmed starting points

These are the current product guardrails carried into the new documentation:

- Initial audience: adults using their own personal devices.
- Initial recitation tradition: Hafs 'an 'Asim.
- Audio processing and AI inference: intended to run locally on the device.
- Quran audio: not uploaded for cloud inference.
- App restriction: best-effort, subject to operating-system capabilities.
- Product includes basic activity history and daily/weekly progress summaries.
- Platform direction: Android-first; iOS may be considered later, subject to a separate assessment.

These points should be revisited only when new evidence or an explicit product decision requires it.

## 11. Open decisions

The following items are intentionally not decided in this document:

- minimum supported Android version, device compatibility, and the final release commitment after Android feasibility testing;
- supported device and operating-system versions;
- authoritative Quran text, audio reference, and licensing source;
- exact qualification rules for tilawah and memorization, including how imperfect or uncertain recitations are handled;
- available duration choices and their minimum/maximum values;
- precise platform mechanism for restricting selected apps;
- exact progress metrics and units for tilawah and memorization;
- whether progress summaries need export or sharing in the initial release; and
- what user data, if any, is retained on the device and for how long.

Do not silently fill these gaps with assumptions. Resolve each decision in the relevant product or technical document.


## 11A. Delivery and evidence gates

The Android-first direction is a priority for investigation, not a claim that Android focus restriction is feasible or approved for Play distribution. The first engineering investment is a bounded Android feasibility prototype and an independent on-device AI evaluation prototype.

Full focus-control implementation remains conditional on measured real-device behaviour, package-visibility review, special-permission and foreground-service policy review, and the access-release state invariant. Automatic AI qualification remains disabled until model/data rights, a pre-registered held-out validation protocol, qualified Quran-reviewer approval and privacy review all pass.

See [Decision Register](DECISION-REGISTER.md), [Android Feasibility Prototype](PROTOTYPE-ANDROID-FEASIBILITY.md), [AI Verification Prototype](PROTOTYPE-AI-VERIFICATION.md), and [Research References](RESEARCH-REFERENCES.md). The baseline privacy commitments in Document 9 remain unchanged.


## Audit remediation links

- [Decision Register](DECISION-REGISTER.md)
- [Android Feasibility Prototype](PROTOTYPE-ANDROID-FEASIBILITY.md)
- [AI Verification Prototype](PROTOTYPE-AI-VERIFICATION.md)
- [Best-Practice Research References](RESEARCH-REFERENCES.md)

The register is the single source of truth for unresolved decisions. Prototype specifications are evidence plans; they do not approve production permissions, model deployment, automatic access grants, or changes to the privacy baseline.

## 12. Success definition for the initial product

The initial product is successful when a user can:

- complete essential setup through a guided, low-friction permission experience;
- complete a qualifying Quran task before receiving temporary access to selected apps;
- have those apps restricted again when the chosen access duration expires; and
- review an accurate history and simple daily/weekly summary of Quran activities.

The experience must clearly show whether the Quran task qualified, whether access was actually granted, how much temporary access remains, whether re-locking succeeded, and what Quran activities have been recorded.
