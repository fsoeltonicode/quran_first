# Product Vision

**Status:** Initial draft  
**Product:** Quran First

## 1. The problem

People may want to reduce time spent in selected distracting apps, but a generic time limit does not connect that access to a meaningful personal priority.

Quran First makes access to apps chosen by the user conditional on completing a Quran activity first.

## 2. Product vision

Help adults build a consistent Quran habit by temporarily restricting access to apps they choose, then granting a user-configured period of access after a Quran task has been completed and verified.

The product should feel like one clear, repeatable loop—not a complex productivity platform.

## 3. The core product loop

1. **Choose apps.** The user selects the apps that Quran First should restrict.
2. **Set access duration.** The user chooses how long the selected apps may be used after a successful Quran task.
3. **Keep selected apps locked.** The selected apps are unavailable while the required Quran task is still pending, subject to operating-system capabilities.
4. **Complete a Quran task.** The user performs tilawah or submits a memorization recitation.
5. **Verify the task.** Quran First evaluates whether the submitted activity meets the qualification rules. AI may assist with Quran-content and recitation checking.
6. **Unlock selected apps.** If the task qualifies, Quran First asks the operating system to make the selected apps available.
7. **Start the access timer.** The configured duration begins when the unlock actually takes effect—not when the user starts reciting or submits audio.
8. **Lock again.** When the access duration expires, Quran First attempts to restrict the selected apps again.

### Important timing rule

The configured duration is **temporary access time after successful verification**.

For example, if the user chooses 30 seconds, the 30-second timer starts when the selected apps become available. It does not count down while the user is still completing the Quran task.

## 4. Intended users

The initial audience is adults who:

- use their own personal devices;
- want to reduce access to apps that distract them;
- want Quran recitation or memorization to be part of their daily routine; and
- are willing to grant the operating-system permissions needed for app restriction.

The first release platform is still an open decision. Having an Android test device does not, by itself, make Android the selected launch platform.

## 5. Initial product scope

The initial product should support only the capabilities needed for the core loop:

- selecting apps to restrict;
- configuring the temporary access duration;
- keeping selected apps restricted while a Quran task is pending;
- completing tilawah or memorization submission;
- evaluating whether the Quran task qualifies;
- unlocking selected apps after qualification;
- starting the timer when unlock takes effect; and
- automatically attempting to re-lock selected apps when the timer expires.

## 6. Product boundaries

Quran First is not intended to become a general-purpose device-management or productivity suite.

The following are outside the initial product scope unless explicitly approved later:

- managing another person's device;
- enterprise, school, or mobile-device-management administration;
- claiming that app blocking is impossible to bypass;
- social feeds, public leaderboards, or community competitions;
- complex reward economies, points, or monetization mechanics;
- cloud-based audio inference or uploading Quran recordings for verification; and
- unrelated device-monitoring features.

## 7. Product principles

### Simple before extensive

Every feature must support the core loop. Do not add layers of configuration or infrastructure without a demonstrated need.

### User-controlled restrictions

The user chooses which apps to restrict and the temporary access duration.

### Quran task before temporary access

Selected apps remain restricted until the required Quran task qualifies under the agreed verification rules.

### Separate responsibilities

AI assists with Quran verification. The app-lock controller handles platform restrictions, unlock requests, timing, and re-lock requests. A verification result alone must not be treated as proof that the operating system has successfully unlocked the apps.

### Honest platform behavior

App restriction depends on operating-system APIs, permissions, lifecycle behavior, and device-specific limitations. The product must communicate these limitations honestly.

### Privacy by design

The initial direction is on-device audio processing and inference, with no cloud upload of Quran audio for inference.

## 8. Confirmed starting points

These are the current product guardrails carried into the new documentation:

- Initial audience: adults using their own personal devices.
- Initial recitation tradition: Hafs 'an 'Asim.
- Audio processing and AI inference: intended to run locally on the device.
- Quran audio: not uploaded for cloud inference.
- App restriction: best-effort, subject to operating-system capabilities.
- Platform for the first release: not yet selected.

These points should be revisited only when new evidence or an explicit product decision requires it.

## 9. Open decisions

The following items are intentionally not decided in this document:

- first-release operating-system platform;
- supported device and operating-system versions;
- authoritative Quran text, audio reference, and licensing source;
- exact qualification rules for tilawah and memorization, including how imperfect or uncertain recitations are handled;
- available duration choices and their minimum/maximum values;
- the precise platform mechanism for restricting selected apps; and
- what user data, if any, is retained on the device and for how long.

Do not silently fill these gaps with assumptions. Resolve each decision in the relevant product or technical document.

## 10. Success definition for the initial product

The initial product is successful when a user can reliably complete this understandable cycle on the selected platform:

**Choose apps → complete a qualifying Quran task → receive temporary access → have access restricted again when the chosen duration expires.**

The experience must clearly show whether the Quran task qualified, whether access was actually granted, how much temporary access remains, and whether re-locking succeeded.
