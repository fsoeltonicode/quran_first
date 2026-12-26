# Android-First Platform Assessment

**Status:** Initial draft  
**Decision:** Android is prioritized for the first implementation. iOS remains a possible later platform.  
**Decision boundary:** This is a platform-priority decision, not proof that every app-restriction requirement is technically or policy-compliant on Android.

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

Android provides useful APIs for app visibility, usage information, special access, and background work. These capabilities do not all provide enforcement. The distinction between observing an app and preventing it from opening is critical.

### 3.1 Discovering and selecting installed apps

Android 11 and later filter package visibility by default. An app can declare targeted package or intent queries where it knows what it needs to interact with. Broad visibility through `QUERY_ALL_PACKAGES` is intended for rare cases and is restricted by Google Play policy.

Google Play treats the installed-app inventory as sensitive user data. A request for broad visibility must be directly related to the app's core user-facing purpose, must be justified against narrower alternatives, and may require a Play Console declaration. Quran First must not assume that broad visibility will be approved simply because selecting apps is convenient.

**Feasibility question:** Can Quran First provide a useful and complete-enough app-selection experience using package visibility that is both technically available and acceptable for the intended distribution channel?

References:
- [Android package visibility guidance](https://developer.android.com/training/package-visibility/declaring)
- [Google Play: QUERY_ALL_PACKAGES policy](https://support.google.com/googleplay/android-developer/answer/10158779)

### 3.2 Understanding app usage

Android's `UsageStatsManager` can provide app usage information. Access requires `PACKAGE_USAGE_STATS`, which is granted through a user-controlled special-access flow rather than an ordinary runtime permission prompt.

Usage information can help Quran First understand which selected app is in use. It does **not**, by itself, suspend that app or guarantee that the user cannot open it.

**Feasibility question:** What minimum usage information is actually required by the chosen design, and can the app explain and request that access without an unnecessarily confusing setup?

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

### 3.5 Displaying an in-app blocking explanation

Android's `SYSTEM_ALERT_WINDOW` special access allows an app to display an application overlay above other apps. Android documentation says this permission is intended for limited use cases and requires explicit user approval in system settings.

An overlay is not the same as operating-system package suspension. Its presence must not be described as proof that another app has been securely or unbypassably blocked. Any proposal to use it must be evaluated for user experience, accessibility, system compatibility, and store-policy compliance.

Reference:
- [Android SYSTEM_ALERT_WINDOW permission](https://developer.android.com/reference/android/Manifest.permission#SYSTEM_ALERT_WINDOW)

### 3.6 Timers and background behavior

Quran First must not assume that a background process can run forever or that a timer callback will always execute at the exact requested moment. Android applies background-execution and foreground-service restrictions, and these rules change across Android versions.

Exact alarms are a special access capability. They are not automatically granted to most new installations targeting Android 13 or later on Android 14 and later, and should be requested only when a user-facing feature genuinely requires precise timing. The product must not add an exact-alarm permission merely to avoid designing reliable state recovery.

The implementation must preserve the product rule that the access timer begins only after the selected apps actually become available. It must also reconcile the expected end time with the actual focus-control state after app resume, process restart, device restart, or permission change.

References:
- [Android background tasks overview](https://developer.android.com/develop/background-work/background-tasks)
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

The exact permission checklist must be derived from the selected, policy-reviewed implementation. It is intentionally not prescribed here.

## 5. Platform-specific risks to prove

| Area | Main risk | Evidence required |
|---|---|---|
| App discovery | Android package visibility may not support an unrestricted app picker under the intended distribution policy. | Prototype the app list using the narrowest viable visibility scope; document any policy declaration needed. |
| App restriction | Usage access or an overlay may observe or explain an app launch without actually suspending the app. | Demonstrate the selected restriction mechanism on a normal personal device and document its bypasses and limits. |
| Permission setup | Special access can require a user-controlled Settings handoff. | Measure and review the real setup steps, denial path, and return-to-app behavior. |
| Timer and re-lock | Background restrictions, process death, and device-specific behavior may delay or interrupt re-lock. | Test expiry while the app is backgrounded, process-killed, and after device restart. |
| Device compatibility | Android versions and manufacturers can behave differently. | Test a representative device/version matrix before defining support. |
| Distribution | Sensitive permissions or services may require Play declarations, review, or may not be accepted for the proposed use. | Complete a written policy review before depending on a restricted capability. |
| Privacy | Installed-app inventory and usage data are sensitive. | Minimize collection, explain use, keep the required data local where practical, and document retention. |

## 6. Android prototype plan

The first prototype should be deliberately small. It should answer the highest-risk questions before the team invests in the full Quran experience.

### Prototype A — App selection and permission flow

- Determine which selected-app discovery methods work without broad package visibility.
- Test any required special-access handoff on current Android devices.
- Verify that Quran First detects permission changes when the user returns.
- Record the number of steps, denial states, and recovery path.
- Do not collect or upload the installed-app inventory for analytics or advertising.

### Prototype B — Focus-control feasibility

- Select a small set of ordinary third-party apps for testing.
- Demonstrate what happens when the user attempts to open a selected app while focus restriction is pending.
- Demonstrate a qualifying-task simulation that requests temporary access.
- Confirm that the timer starts only after availability is actually established.
- Demonstrate re-lock after expiry when Quran First is foregrounded, backgrounded, and restarted.
- Record every case where restriction, unlock, or re-lock cannot be confirmed.
- Verify that the method does not depend on bypassing Android security controls or violating distribution policy.

The prototype must not use real Quran recitation or AI verification as a prerequisite for testing the operating-system behavior. A clearly labelled test-only qualification signal is sufficient for this platform experiment.

## 7. Feasibility gates and decision rule

Android remains the prioritized platform only if the following gates can be passed:

- **Gate A — Consumer setup:** An adult using their own personal device can complete setup through a clear, reasonable, user-controlled permission flow.
- **Gate B — App selection:** The user can select the intended apps without depending on an unapproved or unjustified broad app-inventory permission.
- **Gate C — Restriction behavior:** The prototype demonstrates a useful and honest restriction experience on a normal personal device. Observation-only behavior must not be represented as app blocking.
- **Gate D — Unlock and re-lock:** The prototype demonstrates the full temporary-access cycle and accurately reports unavailable, delayed, failed, and unknown states.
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
5. The actual app-restriction mechanism available to an ordinary personal-device user.
6. Whether any special access is truly required, and the exact order and explanation for requesting it.
7. The supported accuracy and recovery behavior for temporary access and re-lock.
8. The acceptable behavior when the user revokes access, force-stops the app, restarts the device, or changes system settings.
9. Whether Android feasibility results justify proceeding to an initial release or require a product trade-off.
10. Timing and scope of a separate iOS assessment.

Do not resolve these items by assuming that a documented API is automatically available to a normal consumer app or approved for the intended distribution channel.

## 10. Official references

- [Android package visibility](https://developer.android.com/training/package-visibility/declaring)
- [Google Play QUERY_ALL_PACKAGES policy](https://support.google.com/googleplay/android-developer/answer/10158779)
- [UsageStatsManager API](https://developer.android.com/reference/android/app/usage/UsageStatsManager)
- [Android special permissions](https://developer.android.com/training/permissions/requesting-special)
- [DevicePolicyManager API](https://developer.android.com/reference/android/app/admin/DevicePolicyManager)
- [Google Play AccessibilityService API policy](https://support.google.com/googleplay/android-developer/answer/10964491)
- [Google Play sensitive permissions guidance](https://support.google.com/googleplay/android-developer/answer/16558241)
- [Android overlay permission](https://developer.android.com/reference/android/Manifest.permission#SYSTEM_ALERT_WINDOW)
- [Android background tasks](https://developer.android.com/develop/background-work/background-tasks)
- [Android exact alarms](https://developer.android.com/develop/background-work/services/alarms)
- [Apple Family Controls](https://developer.apple.com/documentation/xcode/configuring-family-controls)
