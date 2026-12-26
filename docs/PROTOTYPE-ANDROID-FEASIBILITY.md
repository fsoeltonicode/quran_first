# Android First Feasibility Prototype Plan

**Status:** Prototype specification — not an approved production implementation  
**Owner:** Product / Android engineering  
**Scope:** Ordinary adult-owned Android devices only  
**Privacy classification:** Local-only test; no user audio or app-usage data leaves the test device

## 1. Objective

Prove or disprove the technical and distribution feasibility of Quran First's best-effort Blocking Overlay before full product implementation. This prototype is intentionally separate from Quran content and AI verification. It must not require real recitation, cloud services, accounts, analytics, or collection of the installed-app inventory.

The prototype is not an unbypassable device lock. Android Home, Back, Overview, permission revocation, force-stop, uninstall, system UI, and other OS controls remain available.

## 2. Questions to answer

1. Can a narrowly scoped app picker identify a useful set of user-selectable apps without assuming QUERY_ALL_PACKAGES is approved?
2. Can UsageStatsManager provide sufficiently timely foreground observations on tested Android versions and OEMs?
3. Can TYPE_APPLICATION_OVERLAY provide a visible, touch-consuming barrier without interfering with protected system controls?
4. Can the app maintain truthful state through process death, reboot, battery restrictions, permission revocation, and Android background-start restrictions?
5. Is there a compliant foreground execution model for continuous or periodic observation, including any specialUse foreground-service declaration and Play review?
6. Can users complete setup with clear, revocable, non-coercive permission flows?

## 3. Non-negotiable privacy and safety constraints

- Do not collect, upload, or remotely store full installed-app inventories.
- Persist only app package identifiers the user explicitly selected, and keep this list in app-private local storage.
- Foreground observations are transient processing state. Do not create or retain app-by-app usage histories.
- Do not inspect the content or screen of covered third-party apps.
- Do not use AccessibilityService as a shortcut for missing enforcement capability.
- Do not request Device Owner, Profile Owner, MDM, enterprise enrollment, or administrator privileges.
- Do not prevent or obstruct Android navigation, permission revocation, force-stop, or uninstall.
- No remote telemetry, crash SDK, analytics, advertising SDK, or device identifier.
- Do not log selected package names or exact launch timelines. Diagnostics use aggregate counts, timing buckets, OS/API/OEM and result codes only.
- All test outcomes and logs stay on the device unless a tester explicitly exports a minimized, reviewed report with no package names or personal content.

## 4. Prototype architecture

Use a small native Android/Kotlin application. Avoid introducing cross-platform frameworks, backend services, accounts, or unnecessary abstractions into this feasibility experiment.

Suggested components:

| Component | Responsibility |
|---|---|
| CapabilityRepository | Re-check Usage Access and overlay app-op status when required. |
| AppSelectionRepository | Enumerate only packages discoverable through approved targeted queries or other reviewed user-mediated mechanisms. Persist only selected packages. |
| ForegroundObservationSource | Read UsageEvents using a short bounded lookback and return an ephemeral observation, stale/unknown, or unavailable. |
| OverlayHost | Attach/remove a TYPE_APPLICATION_OVERLAY; report requested, attached, visible, removed, failed, or unknown based on observable app-level signals. |
| FocusStateMachine | Pure Kotlin state machine; no direct Android APIs. |
| FocusSessionStore | Store user selection, state, idempotent operation IDs, and access deadline in app-private storage. |
| PrototypeQualificationPort | Test-only manual qualification signal. Clearly labelled and excluded from production builds. |

No component can attest that every interaction with a target app is available. The app must describe overlay state as an application-level observation, not OS-enforced lock/unlock status.

## 5. Permission and package-visibility experiments

### 5.1 Usage Access

- Declare PACKAGE_USAGE_STATS only in the experimental build.
- Explain that Quran First reads foreground-app event information solely to decide whether an overlay attempt is needed.
- Send the user to the appropriate system Settings destination only after an explicit in-app action.
- Re-check the app-op on every relevant resume and before each observation cycle.
- Treat empty/null/stale event data as UNKNOWN, not proof that no selected app is foreground.
- Verify behavior when access is granted, denied, revoked during use, and restored.

### 5.2 Display over other apps

- Request SYSTEM_ALERT_WINDOW only after a clear explanation and explicit action.
- Check current permission/app-op before every attach attempt.
- Use TYPE_APPLICATION_OVERLAY; consume touch only inside the app overlay's intended blocking area.
- Do not rely on touch pass-through, FLAG_NOT_TOUCHABLE, or any technique to circumvent Android's untrusted-touch protections.
- Treat requested, attached, visible, hidden, removed, failed, and unknown as distinct statuses.
- Keep OS navigation and protected system UI reachable.

### 5.3 App selection

Experiment with the narrowest feasible package visibility:
- target known package identifiers for a small test set;
- test user-initiated selection or a system-mediated picker if available;
- document which apps can and cannot be enumerated;
- do not add QUERY_ALL_PACKAGES without a written Play policy assessment and a documented comparison against narrower options.

The prototype can use a fixed test package allowlist in a developer-only build to test overlay behavior. That test mode must not be represented as the final user app picker.

## 6. Foreground observation and background execution

Do not assume a background service can run indefinitely or that a polling loop is permitted or reliable.

- Evaluate UsageStatsManager event delay, missing events, duplicate events, and cold-start lookback.
- Use an overlapping bounded query window to tolerate event write lag; deduplicate observations by event timestamp/type/package internally and keep package identifiers ephemeral.
- Record latency in buckets, not per-app event logs.
- Stop or suspend polling when the screen is off unless measured user requirements justify another behavior.
- Reconcile state on app resume, screen on, relevant lifecycle events, and any platform-approved trigger.
- Test whether monitoring requires a foreground service. If a foreground service is needed, select a type only if the real use case fits the Android definition.
- Evaluate specialUse only as a hypothesis. Document the exact purpose in the manifest and Play Console declaration; do not assume acceptance.
- For Android 15+ targets, account for the narrower SYSTEM_ALERT_WINDOW background-FGS exemption: the app must have a visible overlay window before relying on that exemption, unless another documented exemption applies.
- For Android 16+, validate JobScheduler/background execution quotas and any foreground-service interaction that affects the chosen design.
- Do not request exact-alarm permission merely to keep a monitor alive. Do not use alarms to evade background restrictions.
- Catch ForegroundServiceStartNotAllowedException and other permission/policy failures; transition to limited/unknown and explain impact.

References:
- https://developer.android.com/reference/android/app/usage/UsageStatsManager
- https://developer.android.com/develop/background-work/services/fgs
- https://developer.android.com/develop/background-work/services/fgs/service-types
- https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
- https://developer.android.com/about/versions/15/behavior-changes-15
- https://developer.android.com/about/versions/16/behavior-changes-16
- https://developer.android.com/develop/background-work/background-tasks
- https://developer.android.com/training/permissions/requesting-special

## 7. State machine

States:
- SETUP_REQUIRED
- RESTRICTED_PENDING_TASK
- OVERLAY_SHOW_PENDING
- OVERLAY_CONFIRMED_VISIBLE
- ACCESS_RELEASE_PENDING
- TEMP_ACCESS_ACTIVE
- RESTRICTION_RESTORE_PENDING
- LIMITED_OR_UNKNOWN

Required rules:
- A show/hide request is not confirmation.
- If a selected app is foregrounded and an overlay was confirmed visible in the current pending-focus session, access starts only after removal is confirmed and the documented best-available app-state checks pass.
- If a selected app is foregrounded but no overlay was confirmed visible in the current pending-focus session, absence is not a successful release; keep timer inactive and set LIMITED_OR_UNKNOWN.
- If no selected app is foregrounded, access may start only when no overlay is attached or scheduled to cover a selected app and required capabilities remain ready.
- If any relevant state is failed, stale, or unknown, do not start the access timer.
- On expiry, request overlay restoration. Display RESTRICTION_RESTORE_PENDING until app-level visibility is observed; otherwise use failed/unknown.
- All transitions must be idempotent and carry an operation ID. Replayed callbacks must not duplicate grants or reset deadlines.

## 8. Test matrix and instrumentation

Test on emulators for repeatability and physical devices for real overlay/background behavior.

Minimum candidate matrix:
- one reference Android device;
- Samsung Galaxy;
- Xiaomi/Redmi;
- OPPO;
- vivo;
- realme;
- low-, mid-, and high-tier memory/performance profiles;
- minimum proposed Android version, intermediate version, Android 15, Android 16, and current stable version at test time.

Scenarios:
1. Install, first launch, decline permissions, and continue to unaffected app features.
2. Grant Usage Access and overlay access; confirm status refresh after returning.
3. Open selected app via launcher, Recents, notification that launches activity, deep link/intent, shortcut/widget.
4. Measure foreground-event delay, overlay-attach delay, target content flash, overlay visibility and touch consumption.
5. Test taps within overlay, taps outside overlay, keyboard, status bar, gesture navigation, Home, Back, Overview, notification shade and system dialogs.
6. Revoke Usage Access or overlay permission while pending and while access is active.
7. Kill process, force-stop app, reboot device, update app, enable battery saver, apply OEM background restrictions, and resume.
8. Expire timer while a selected app is already foreground and while no selected app is foreground.
9. Crash/recreate process at each side-effect/persistence boundary.
10. Validate unknown states and verify no false “blocked” or “access active” label appears.

Instrumentation must avoid storing package identifiers in exported logs. Record sample count and p50/p90/p95/max latency buckets; test raw timings remain transient and are deleted with the test session.

## 9. Feasibility gates

- A — Consumer setup: reasonable in-context, user-controlled permission flow.
- B — App selection: useful app selection without unjustified broad inventory permission.
- C — Foreground observation: agreed latency and reliability targets are met on the representative device matrix.
- D — Overlay: touch-consuming visible overlay behaves as specified without conflicting with protected system UI.
- E — Background reliability: lifecycle and OEM behavior meet approved limits without prohibited workarounds or continuous hidden execution.
- F — Play distribution: written policy review for special permissions, service type, package visibility, declarations, and actual use case.
- G — Privacy: no app-usage history, screen capture, remote telemetry, or outbound package-level data.
- H — Access invariant: no timer unless the applicable access-release condition is established.

Failure of any gate blocks advertising Blocking Overlay as a dependable feature. The product can continue as Quran reading/verification/progress with focus control marked unavailable, or revise the restriction promise.

## 10. Prototype exit report

The report must include tested OS/API and devices, permission steps, sample counts, p50/p90/p95/max latency, failure counts, false positives/negatives, lifecycle outcomes, policy review outcome, privacy checks and decision: proceed, revise, or stop. Do not claim a pass based only on an emulator or one device.

## 11. Open decisions

- Minimum supported Android version and target API.
- Approved OEM/device matrix and test availability.
- Whether any foreground service is justified and its valid service type.
- Acceptable foreground detection and overlay latency/reliability targets.
- Supported app-selection experience and scope.
- Access duration options.
- Recovery behavior after force-stop, user revocation, and OEM process termination.
- Store distribution decision and required declarations.

## 12. References and best-practice basis

- Android architecture and data-flow recommendations: https://developer.android.com/topic/architecture/recommendations
- Android special permission request flow: https://developer.android.com/training/permissions/requesting-special
- UsageStatsManager API: https://developer.android.com/reference/android/app/usage/UsageStatsManager
- Foreground service overview and types: https://developer.android.com/develop/background-work/services/fgs/service-types
- Android 15 behavior change: https://developer.android.com/about/versions/15/behavior-changes-15
- Android 16 behavior changes: https://developer.android.com/about/versions/16/behavior-changes-16
- Google Play sensitive permissions policy: https://support.google.com/googleplay/android-developer/answer/16558241
- QUERY_ALL_PACKAGES policy: https://support.google.com/googleplay/android-developer/answer/10158779
