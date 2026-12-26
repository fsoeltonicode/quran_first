# Quran First

Quran First is a personal self-discipline app that helps users build a consistent Quran habit while managing access to distracting apps they choose.

The product has two connected responsibilities:

- **Focus control:** while a Quran task is pending, Quran First attempts to show a Blocking Overlay when a selected app is opened. After a qualifying Quran activity, the overlay is hidden for a user-configured access period and shown again when that period ends. This is a best-effort screen-level barrier, not operating-system suspension of other apps.
- **Progress visibility:** Quran First records completed activities and gives the user a simple view of their tilawah and memorization progress over time.

## The product loop

1. The user chooses which apps should be restricted.
2. The user sets how long those apps may be accessed **after a Quran task has been successfully verified**.
3. When a selected app is opened while a Quran task is pending, Quran First attempts to display a Blocking Overlay over it.
4. The user completes a supported Quran task: tilawah or memorization submission. AI assists with Quran verification; it does not manage the overlay or the timer.
5. When the task qualifies, Quran First hides the overlay.
6. The access timer starts when the overlay is hidden and the selected app is available for normal interaction.
7. When the configured access duration expires, Quran First attempts to show the overlay again over a selected app that is open, or on its next detected opening.
8. The completed Quran activity is added to the user's history and progress summary.

> The configured duration is the temporary access time **after verification**, not the amount of time the apps stay locked while the Quran task is pending.

## Progress and reports

The initial product should help users see their own activity without becoming a complex analytics platform:

- a record of completed tilawah and memorization activities;
- activity history with dates and verification outcomes; and
- simple daily and weekly progress summaries.

Exact metrics and report presentation remain open decisions.

## Product guardrails

- The initial audience is adults using their own personal devices.
- Quran recitation verification initially targets Hafs 'an 'Asim.
- Audio processing and AI inference are intended to run on-device. Quran audio is not uploaded for cloud inference.
- The Android-first prototype uses Usage Access and Display over other apps permission as candidate mechanisms for detecting a selected app and showing a Blocking Overlay. This does not disable or suspend the selected app.
- App restriction is best-effort. Direct notification actions that do not open the selected app, critical Android system screens, permission revocation, stopping the app, or device behavior may limit the overlay. Quran First must not promise an absolute or unbypassable lock.
- Android is prioritized for the first implementation; iOS remains a possible later platform. Android app-restriction feasibility must be proven before release commitment.

## Documentation

| Document | Purpose | Status |
|---|---|---|
| [Product Vision](docs/01-product-vision.md) | Product purpose, focus-control loop, progress visibility, scope, and guardrails | Accepted |
| [User Flow](docs/02-user-flow.md) | First-time setup, Quran activity, unlock/re-lock, and progress review journeys | Initial draft |
| [Product Requirements](docs/03-product-requirements.md) | Testable product, permission, Quran activity, focus-control, progress, and privacy requirements | Initial draft |\n| [Android-First Platform Assessment](docs/04-android-first-platform-assessment.md) | Android capabilities, policy risks, prototype plan, and feasibility gates; iOS remains a later possibility | Initial draft |

Other documents will be added only when their purpose is clear and the preceding product decisions are consistent.

## Working rule

Keep the product small and understandable. Record undecided items as open decisions; do not turn assumptions into requirements. Prefer the simplest design that supports the core product loop and gives users a useful view of their Quran activity.
