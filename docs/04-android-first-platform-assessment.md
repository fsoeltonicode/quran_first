# Android-First Platform Assessment

**Status:** Initial draft  
**Decision:** Android is prioritized for the first implementation. iOS remains a possible later platform.  
**Approved prototype direction:** Test a user-consented Blocking Overlay on ordinary personal Android devices, using Usage Access to detect selected apps in the foreground and `SYSTEM_ALERT_WINDOW` to display a blocking screen above them. This is a prototype direction, not proof of reliable enforcement or final Play policy approval.

## 1. Purpose

This document records why Quran First is prioritizing Android, what Android capabilities may support the product, the main technical and distribution risks, and the evidence required before committing to an Android release.

The goal is not to select an implementation technique from documentation alone. A small prototype must demonstrate that the required user experience works on ordinary, personally owned Android devices and can be distributed in compliance with applicable policies.

## 2. Approved direction and scope

- Android is the first platform to investigate, prototype, and prioritize for implementation.
- iOS is not cancelled. It remains a possible subsequent platform and should be assessed separately when Android feasibility is clearer.
- The initial audience remains adults using their own personal devices.
- Enterprise device management, mobile-device-management enrollment, and parental-control provisioning are not assumed to be available or acceptable onboarding requirements.
- Android version support, device compatibility, distribution channel, and final release commitment remain open until the feasibility gates in this document are passed.
- Quran First must continue to describe app restriction as best-effort. It must not promise an absolute or unbypassable lock.

## 3. Android capability assessment

Android provides APIs for app visibility, usage information, special access, and background work. For Quran First, the approved first prototype is a **screen-level Blocking Overlay**, not operating-system suspension of another app.

The prototype will test whether Quran First can detect that a selected app has come to the foreground and then show its own full-screen, touch-consuming overlay. When a Quran task qualifies, the overlay is hidden for the configured access period. When the timer expires, the overlay is shown again if a selected app is already in the foreground, and on the next detected opening of a selected app.

This is a best-effort user-experience restriction. It does not disable or suspend the selected app, and it must never be described as an unbypassable system lock.

### 3.1 Discovering and selecting installed apps

Android 11 and later filter package visibility by default. An app can declare targeted package or intent queries where it knows what it needs to interact with. Broad visibility through `QUERY_ALL_PACKAGES` is intended for rare cases and is restricted by Google Play policy.

Google Play treats the installed-app inventory as sensitive user data. A request for broad visibility must be directly related to the app's core user-facing purpose, must be justified against narrower alternatives, and may require a Play Console declaration. Quran First must not assume that broad visibility will be approved simply because selecting apps is convenient.

**Feasibility question:** Can Quran First provide a useful and complete-enough app-selection experience using package visibility that is both technically available and acceptable for the intended distribution channel?

References:
- [Android package visibility guidance](https://developer.android.com/training/package-visibility/declaring)
- [Google Play: QUERY_ALL_PACKAGES policy](https://support.google.com/googleplay/android-developer/answer/10158779)

### 3.2 Understanding app usage

Android's `UsageStatsManager` can provide app-usage history and event information. Access to most usage data requires `PACKAGE_USAGE_STATS`; the user grants this through Android Settings, not an ordinary permission pop-up.

For the prototype, Usage Access is the first candidate for detecting when one of the user's selected apps becomes the foreground app. It only supplies usage information. It does **not** block the selected app.

The prototype must test how quickly and consistently foreground changes can be detected across supported Android versions and device manufacturers. Do not promise instant detection until measured. A short delay or brief view of the selected app before the overlay appears is a possible failure mode to test.

**Feasibility question:** Can UsageStatsManager detect selected-app foreground transitions quickly and consistently enough for the desired experience, without requiring AccessibilityService as a shortcut?

References:
- [UsageStatsManager API](https://developer.android.com/reference/android/app/usage/UsageStatsManager)
- [Android special permission guidance](https://developer.android.com/training/permissions/requesting-special)

### 3.3 Suspending other packages

Android's `DevicePolicyManager.setPackagesSuspended()` can suspend packages, but the API is limited to a device owner, profile owner, or an appropriately delegated package-access role.

This is materially different from a normal consumer app asking the user for a simple permission. Quran First must not assume this API is available to an ordinary app installed on a user's personal phone. Do not make device-owner or profile-owner enrollment a default onboarding requirement unless a separate product decision explicitly accepts its setup, recovery, and distribution implications.

**Feasibility question:** Is there a compliant, low-friction way for the intended personal-device user to obtain the required enforcement capability? If not, this API is not a viable baseline for the initial consumer experience.

Reference:
- [DevicePolicyManager — setPackagesSuspended](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setPackagesSuspended(android.content.ComponentName,java.lang.String%5B%5D,boolean))

### 3.4 Accessibility API: high policy risk; not preselected

The Accessibility API is sensitive and is not a general-purpose permission for taking control of a device. Google Play requires relevant declarations and prominent in-app disclosure and affirmative consent for non-accessibility-tool uses. The API must not be used to bypass Android security or privacy controls, to create deceptive interfaces, or to prevent users from disabling or uninstalling an app or service outside the stated parental-control or enterprise-administration exceptions.

Quran First must not claim to be an accessibility tool unless directly supporting people with disabilities is genuinely its core purpose. The team must not select AccessibilityService as a workaround for the absence of a supported app-suspension API. Any proposed use requires a written policy review, a narrow purpose, clear disclosure and consent, and a prototype demonstrating that the behavior is permitted for the intended distribution channel.

This document does not approve an AccessibilityService implementation.

References:
- [Google Play: Use of the AccessibilityService API](https://support.google.com/googleplay/android-developer/answer/10964491)
- [Google Play: Permissions and APIs that access sensitive information](https://support.google.com/googleplay/android-developer/answer/16558241)

### 3.5 Blocking Overlay — the approved prototype direction

Android's `SYSTEM_ALERT_WINDOW` special access allows an app to display its own window above normal app windows. Android requires the user to grant this special access from Settings. The relevant window type is `TYPE_APPLICATION_OVERLAY`.

For the Quran First prototype:

- The overlay should cover the usable content area of a selected app when that app is detected in the foreground and the Quran task is still pending.
- The overlay should explain that the user needs to complete tilawah or memorization before temporary access is available.
- The overlay should not show an in-app close, dismiss, or skip button.
- The overlay should receive and consume touch input across its blocking area so the user cannot tap controls in the covered app while the overlay is visible. Do not rely on touch pass-through or `FLAG_NOT_TOUCHABLE` to implement the blocking behavior. Android 12 and later block certain untrusted pass-through touch events for application overlays; the prototype must validate the intended touch-consuming behavior without attempting to bypass system protections.
- When a task qualifies and a selected app is foregrounded, the controller must confirm that a Blocking Overlay was visible during the current pending-focus session and then confirm its removal using the best-available app-state checks. If the selected app is foregrounded but no overlay was ever confirmed visible during that pending-focus session, do not treat overlay absence as a successful release and do not start the timer; show focus control as limited/unknown. If no selected app is foregrounded, confirm that no overlay is attached or scheduled to cover a selected app and that required focus capabilities remain ready. These app-level signals do not guarantee that Android has verified every possible interaction with another app.
- When the timer expires, Quran First shows the overlay again if a selected app is in the foreground, and shows it on the next detected opening of a selected app.

There are important limits:

- An application overlay appears above normal app windows but below critical system windows such as the status bar and on-screen keyboard. Android may change its position, size, or visibility.
- This does not suspend the selected app or stop work that the app can perform outside its main screen.
- The user can still use Android system navigation, revoke the special access, stop or uninstall Quran First, or change device settings. Quran First must not attempt to prevent these system-level controls.
- The overlay may appear after a selected app has started to open. The prototype must measure any delay or momentary content flash.
- The permission is sensitive special access and must be explained clearly before sending the user to Settings.

The intended result is a strong visual and touch barrier during normal use, not an absolute operating-system lock.

References:
- [SYSTEM_ALERT_WINDOW permission](https://developer.android.com/reference/android/Manifest.permission#SYSTEM_ALERT_WINDOW)
- [TYPE_APPLICATION_OVERLAY behavior and limits](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#TYPE_APPLICATION_OVERLAY)
- [Android special permission request flow](https://developer.android.com/training/permissions/requesting-special)

### 3.6 App launch paths and notification behavior

The prototype must test how a selected app is opened from:

- its launcher icon;
- the recent-apps screen;
- a notification that launches the selected app;
- a link or intent opened from another app; and
- a shortcut or widget, where available.

If a notification tap opens the selected app's normal screen, Usage Access should detect that the selected app has become foreground and Quran First should attempt to display the overlay. The prototype must measure the delay and check whether app content is briefly visible.

A notification action that runs directly inside the notification—such as an inline reply that does not open the selected app's screen—is not covered by this overlay approach. The notification shade and other critical Android system surfaces are also not guaranteed to be covered by an application overlay.

The product must state these limits clearly rather than claiming that every notification action is blocked.

### 3.7 Timers and background behavior

Quran First must not assume that a background process can run forever or that a timer callback will always execute at the exact requested moment. Android restricts background work and the starting of foreground services. Any monitoring service must be started through a user-visible, policy-compliant flow and must show the required ongoing notification when applicable.

The prototype must test what happens when Quran First is backgrounded, the screen is turned off, the process is stopped, the device restarts, or battery-management rules affect the app. It must also validate which foreground-service type, if any, is appropriate for the actual implementation.

The access timer begins only after the applicable access-release condition is established. If a selected app is foregrounded and a Blocking Overlay was confirmed visible during the current pending-focus session, the controller must confirm its removal and pass the documented best-available foreground/window checks. If the selected app is foregrounded but no overlay was ever confirmed visible during that pending-focus session, absence alone is not a successful release and the timer must remain inactive. If no selected app is foregrounded, the controller must confirm that no overlay is attached or scheduled to cover a selected app and that required focus-control capabilities remain ready. Android does not provide an app-level guarantee that every possible interaction with another app is usable. If the condition is failed or unknown, the timer must not be shown as active. When time expires, the app must update the focus state and attempt to show the overlay on a currently foreground selected app, or on its next detected opening. The implementation must restore the correct state after app resume, process restart, device restart, or permission change.

Do not request exact-alarm access unless the final user-facing behavior genuinely requires it and the applicable Android version and policy conditions are satisfied.

References:
- [Foreground service overview](https://developer.android.com/develop/background-work/services/fgs)
- [Restrictions on starting foreground services from the background](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start)
- [Android background task overview](https://developer.android.com/develop/background-work/background-tasks)
- [Android exact-alarm permission changes](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms)
- [Android schedule alarms guidance](https://developer.android.com/develop/background-work/services/alarms)

## 4. Permission experience for Android

Android-first must not become permission-first. Quran First should request only the capabilities that the proven implementation actually needs.

The setup experience must:

1. Check the current state before asking the user to grant access.
2. Explain in ordinary language what the capability does and why the feature needs it.
3. Open the most specific system-supported prompt or settings destination available.
4. Re-check the permission or capability automatically when the user returns.
5. Show a truthful status: ready, action required, unavailable, or restricted.
6. Explain the feature impact and provide a recovery path after denial or revocation.
7. Avoid bundling unrelated permissions into one initial request.
8. Never imply that a permission has been granted or that app restriction is active until the state has been verified.

`SYSTEM_ALERT_WINDOW` is an Android special permission and is treated as a restricted permission under Google Play's sensitive-information policy. The app must use a clear, in-context explanation, direct the user to system Settings, respect denial without manipulation, and keep unaffected Quran features available. Usage Access and any data read through it must also be treated as sensitive: use it only for the selected-app focus function, minimize observations, and do not retain app-usage history. The exact permission checklist must be derived from the selected, policy-reviewed implementation. It is intentionally not prescribed here.

Policy reference: [Google Play — Permissions and APIs that Access Sensitive Information](https://support.google.com/googleplay/android-developer/answer/16558241).

## 5. Platform-specific risks to prove

| Area | Main risk | Evidence required |
|---|---|---|
| App discovery | Android package visibility may not support an unrestricted app picker under the intended distribution policy. | Prototype the app list using the narrowest viable visibility scope; document any policy declaration needed. |
| Blocking Overlay | Usage Access may detect a selected app only after it becomes foreground; overlay display may be delayed, hidden, resized, or interrupted by system behavior. | Demonstrate the overlay on normal personal devices, measure delay/flash, test touch blocking and system navigation, and document what it cannot cover. |
| Permission setup | Special access can require a user-controlled Settings handoff. | Measure and review the real setup steps, denial path, and return-to-app behavior. |
| Timer and re-lock | Background restrictions, process death, and device-specific behavior may delay or interrupt re-lock. | Test expiry while the app is backgrounded, process-killed, and after device restart. |
| Device compatibility | Android versions and manufacturers can behave differently. | Test a representative device/version matrix before defining support. |
| Distribution | Sensitive permissions or services may require Play declarations, review, or may not be accepted for the proposed use. | Complete a written policy review before depending on a restricted capability. |
| Privacy | Installed-app inventory and usage data are sensitive. | Minimize collection, explain use, keep the required data local where practical, and document retention. |

## 6. Android prototype plan

The first prototype should be deliberately small. It should answer the highest-risk questions before the team invests in the full Quran experience.

### Prototype A — App selection and permission flow

- Determine which selected-app discovery methods work without broad package visibility.
- Test the Usage Access and Display over other apps permission handoffs on current Android devices.
- Verify that Quran First detects permission changes when the user returns.
- Record the number of steps, denial states, and recovery path.
- Confirm that the user can understand and revoke each special access.
- Do not collect or upload the installed-app inventory or usage history for analytics or advertising.

### Prototype B — Focus-control feasibility

- Select a small set of ordinary third-party apps for testing.
- Test launching each selected app from its icon, recent-apps screen, a notification, and an external link or intent.
- When a selected app becomes foreground during a pending task, show a full-screen, touch-consuming overlay with no in-overlay dismiss or skip control.
- Test whether the overlay appears quickly enough and record any delay or momentary exposure of the target app.
- Test touch behavior: taps must not reach the covered app, while Android navigation and critical system controls remain available.
- Simulate a qualifying Quran task while a selected app is foregrounded; verify overlay removal and the documented app-state proxy before starting the timer.
- Simulate a qualifying Quran task while no selected app is foregrounded; verify that no overlay is attached or scheduled in the temporary-access state before starting the timer.
- Let the timer expire while a selected app is already open; confirm the overlay returns without requiring the user to relaunch the app.
- Also confirm that the overlay appears on the next detected opening of a selected app.
- Test a notification action that opens the selected app and document that inline notification actions that do not open the app are outside the overlay's guaranteed coverage.
- Test foreground/background transitions, screen off/on, process stop, device restart, permission revocation, and battery-management behavior.
- Record detection delay, overlay failure, false positives, and every state that cannot be confirmed.
- Verify that the method does not depend on bypassing Android security controls or violating distribution policy.

The prototype must not use real Quran recitation or AI verification as a prerequisite for testing the operating-system behavior. A clearly labelled test-only qualification signal is sufficient for this platform experiment.

## 7. Feasibility gates and decision rule

Android remains the prioritized platform only if the following gates can be passed:

- **Gate A — Consumer setup:** An adult using their own personal device can complete setup through a clear, reasonable, user-controlled permission flow.
- **Gate B — App selection:** The user can select the intended apps without depending on an unapproved or unjustified broad app-inventory permission.
- **Gate C — Blocking Overlay behavior:** The prototype reliably detects the agreed selected-app launch paths and displays a touch-consuming overlay over the selected app during a pending task. The overlay has no in-app dismiss or skip control, but system navigation and user control of Android remain available.
- **Gate D — Temporary access and focus restoration:** A qualifying task establishes the documented access-release condition (when a selected app is foregrounded, no overlay remains attached or scheduled, with removal/app-state checks if one was attached; when none is foregrounded, no overlay is attached or scheduled to cover a selected app). Only then does the timer begin. Timer expiry attempts to restore the overlay on a currently open selected app or at the next detected opening. Delays and unsupported entry paths are documented.
- **Gate E — Reliability:** The core experience survives the agreed background, restart, permission-revocation, and device-compatibility tests to an explicitly approved level.
- **Gate F — Distribution and privacy:** The selected capabilities have a credible path to distribution and satisfy the relevant permission, disclosure, consent, and data-handling requirements.

If a gate fails, the team must document the failure and evaluate a compliant alternative before adding complexity or promising the feature. Reconsidering the product's enforcement level or reassessing iOS is preferable to relying on a prohibited workaround.

## 8. iOS remains a possible later platform

iOS is not part of the first Android-focused implementation, but it remains a candidate for a later release. Apple's Family Controls capability uses Screen Time frameworks, including Managed Settings and Device Activity, and requires the Family Controls entitlement for distribution.

A later iOS assessment must independently review entitlement approval, FamilyActivityPicker, authorization, extension behavior, timer/restriction behavior, and the user permission journey. Android and iOS must not be assumed to share the same enforcement mechanism.

Reference:
- [Apple: Configuring Family Controls](https://developer.apple.com/documentation/xcode/configuring-family-controls)

## 9. Decisions still open

The following items remain open and must be resolved through prototype evidence or an explicit product decision:

1. Minimum supported Android version and target API requirements.
2. The initial device/manufacturer compatibility matrix.
3. The distribution channel and any Play Console declarations or approvals.
4. The policy-compliant method for discovering and presenting selectable apps.
5. Detection reliability and the actual overlay behavior available to an ordinary personal-device user, including its limits for direct notification actions and system UI.
6. Whether any special access is truly required, and the exact order and explanation for requesting it.
7. The supported accuracy and recovery behavior for temporary access and re-lock.
8. The acceptable behavior when the user revokes access, force-stops the app, restarts the device, or changes system settings.
9. Whether Android feasibility results justify proceeding to an initial release or require a product trade-off.
10. Timing and scope of a separate iOS assessment.

Do not resolve these items by assuming that a documented API is automatically available to a normal consumer app or approved for the intended distribution channel.


## 9A. Android 15+ and 16 execution constraints

The original Usage Access + overlay direction remains a prototype hypothesis. It does not establish that a consumer app can continuously observe foreground transitions under all background conditions.

Additional constraints to prove before implementation:

- On Android 15 targets, the background-start exemption associated with `SYSTEM_ALERT_WINDOW` is narrower: the app must already have a visible `TYPE_APPLICATION_OVERLAY` before relying on that particular foreground-service start exemption, unless another documented exemption applies. Do not assume permission grant alone qualifies.
- Android 16 changes background-job execution behavior and quotas; validate any JobScheduler/WorkManager reliance under the chosen target API and current OS.
- `specialUse` is not a generic permission or guaranteed Play approval. If considered, document why the actual user-visible function fits the service type, declare the exact subtype purpose, and obtain Play policy review before relying on it.
- A foreground service must remain user-visible with the required notification and must not be used to disguise indefinite or unnecessary background polling.
- Do not use exact alarms, AccessibilityService, overlay tricks, or repeated service restarts to evade background restrictions.
- If no compliant observation lifecycle meets agreed reliability, mark focus control unavailable/limited or revise the product promise. Do not weaken Android user control.

References:
- [Android 15 behavior changes](https://developer.android.com/about/versions/15/behavior-changes-15)
- [Android 16 behavior changes](https://developer.android.com/about/versions/16/behavior-changes-16)
- [Foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types)
- [Foreground service background-start restrictions](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start)
- [Google Play foreground service requirements](https://support.google.com/googleplay/android-developer/answer/13392821?hl=en)

## 9B. Prototype execution ownership and evidence

Execute [Prototype Android Feasibility](PROTOTYPE-ANDROID-FEASIBILITY.md) as a separate, developer-only experiment. The production app must not contain its test-only qualification signal, package allowlist, verbose instrumentation, or bypass toggles.

Minimum exit evidence:
- exact device/OEM, Android/API, target SDK and build identifiers;
- permission journey and denial/revocation recovery;
- app-selection coverage under the reviewed package-visibility method;
- event detection and overlay attach/remove latency distributions (p50/p90/p95/max) and sample counts;
- false positive, missed detection and unknown-state counts;
- touch/system-control behavior and app-content exposure duration;
- process death/reboot/OEM battery policy outcomes;
- Play policy review for every special permission, service type and manifest declaration;
- privacy audit showing no app-usage history, screen capture, package-level egress, telemetry or crash uploads.

No numeric acceptance threshold is to be invented after testing. Product and engineering must approve target thresholds and a statistical rationale before the final run.

## 10. Official references

- [Android package visibility](https://developer.android.com/training/package-visibility/declaring)
- [Google Play QUERY_ALL_PACKAGES policy](https://support.google.com/googleplay/android-developer/answer/10158779)
- [UsageStatsManager API](https://developer.android.com/reference/android/app/usage/UsageStatsManager)
- [DevicePolicyManager API](https://developer.android.com/reference/android/app/admin/DevicePolicyManager)
- [Google Play AccessibilityService API policy](https://support.google.com/googleplay/android-developer/answer/10964491)
- [Google Play Permissions and APIs that Access Sensitive Information](https://support.google.com/googleplay/android-developer/answer/16558241)
- [Android special permission request flow](https://developer.android.com/training/permissions/requesting-special)
- [SYSTEM_ALERT_WINDOW permission](https://developer.android.com/reference/android/Manifest.permission#SYSTEM_ALERT_WINDOW)
- [TYPE_APPLICATION_OVERLAY behavior and limits](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#TYPE_APPLICATION_OVERLAY)
- [Android 12 behavior changes — untrusted touch events](https://developer.android.com/about/versions/12/behavior-changes-all)
- [Android background tasks](https://developer.android.com/develop/background-work/background-tasks)
- [Foreground service overview](https://developer.android.com/develop/background-work/services/fgs)
- [Restrictions on starting foreground services from the background](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start)
- [Android exact-alarm permission changes](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms)
- [Android schedule alarms guidance](https://developer.android.com/develop/background-work/services/alarms)
- [Apple Family Controls](https://developer.apple.com/documentation/xcode/configuring-family-controls)
