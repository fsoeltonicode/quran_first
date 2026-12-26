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
7. Focus control is ready. The selected apps are restricted while a Quran task is pending.

**Important:** The duration configured here is the time the user gets to access selected apps after a successful Quran task. It is not a countdown for how long the apps remain locked.

The exact permission screens and setup sequence depend on the first-release platform and will be specified after that platform is selected.

## 4. Everyday use

1. The user opens Quran First when they want to earn temporary access to their selected apps.
2. Quran First shows that the selected apps are currently restricted.
3. The user chooses the Quran activity to complete:
   - tilawah; or
   - memorization submission.
4. The user completes the selected activity and submits the recitation for checking.
5. Quran First displays the verification result.
6. If the activity qualifies, Quran First records the verified activity and requests temporary access to the selected apps.
7. When the selected apps actually become available, the configured access timer starts.
8. The user can see the remaining temporary access time.
9. When the timer expires, Quran First attempts to restrict the selected apps again.
10. The activity remains available in the user's history and contributes to the relevant progress summary.

## 5. Tilawah flow

1. The user selects **Tilawah**.
2. The user performs the intended recitation activity.
3. The user submits the recitation for verification.
4. Quran First checks the submitted activity against the Quran reference and the agreed tilawah qualification rules.
5. Quran First shows the result:
   - **Qualifies:** continue to the unlock flow.
   - **Does not qualify:** show the result; selected apps remain restricted.
   - **Needs review / uncertain:** do not grant access automatically; show that the result is uncertain.

The exact recitation task setup—such as whether the user chooses a surah, ayah range, or another target—is still an open product decision.

## 6. Memorization submission flow

1. The user selects **Memorization**.
2. The user submits a recitation from memory.
3. Quran First checks the submission against the selected Quran passage and the agreed memorization qualification rules.
4. Quran First shows the result:
   - **Qualifies:** continue to the unlock flow.
   - **Does not qualify:** show the result; selected apps remain restricted.
   - **Needs review / uncertain:** do not grant access automatically; show that the result is uncertain.

The exact memorization workflow—including how the passage is selected and how much assistance or feedback is shown—is still an open product decision.

## 7. Unlock, timer, and re-lock flow

1. A Quran activity receives a qualifying verification result.
2. Quran First asks the platform to make the selected apps available.
3. Quran First waits for confirmation or other reliable indication that access has actually taken effect.
4. **Only when access takes effect does the configured timer start.**
5. The user may use the selected apps while the timer is active.
6. When the configured duration expires, Quran First asks the platform to restrict the selected apps again.
7. Quran First displays the resulting lock status as accurately as the platform permits.

A successful AI verification result is not, by itself, proof that the operating system has unlocked the apps. Likewise, timer expiry is not proof that re-locking succeeded.

If the platform cannot confirm whether an unlock or re-lock took effect, the product must communicate that limitation honestly. The exact recovery behavior is a technical decision for the selected platform.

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
    C --> D[Selected apps are restricted]
    D --> E[Choose tilawah or memorization]
    E --> F[Complete and submit Quran activity]
    F --> G[Verify activity]
    G --> H{Does it qualify?}
    H -->|No or uncertain| I[Show result; keep apps restricted]
    I --> E
    H -->|Yes| J[Record verified activity]
    J --> K[Request app unlock]
    K --> L{Has access taken effect?}
    L -->|No / unknown| M[Show access status; do not start timer]
    L -->|Yes| N[Start configured access timer]
    N --> O[Timer expires]
    O --> P[Request app re-lock]
    P --> Q[Show lock status]
    Q --> R[Review history and progress]
```

## 10. What this flow does not decide

The following details remain open and must not be assumed:

- first-release platform and its permission flow;
- app selection behavior and platform restrictions;
- when and how the user chooses a tilawah passage;
- when and how the user chooses a memorization passage;
- exact qualification thresholds for tilawah and memorization;
- how many retries are allowed and whether partial attempts are saved;
- what happens if unlock or re-lock cannot be confirmed;
- whether access duration can be changed for each activity or only in settings;
- exact daily and weekly progress metrics; and
- whether reports can be exported or shared.

These decisions belong in the product requirements and business rules documents. Platform-specific behavior belongs in the technical architecture.
