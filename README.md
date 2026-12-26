# Quran First

Quran First is a personal self-discipline app that makes access to selected distracting apps conditional on completing a Quran activity.

The product loop is intentionally simple:

1. The user chooses which apps should be restricted.
2. The user sets how long those apps may be accessed **after a Quran task has been successfully verified**.
3. The selected apps remain locked until the user completes a supported Quran task: tilawah or memorization submission.
4. Quran First checks the task. AI assists with Quran verification; it does not manage the app lock or the timer.
5. When the task qualifies, Quran First requests the platform to unlock the selected apps.
6. The access timer starts when the unlock actually takes effect.
7. When the configured access duration expires, the selected apps are locked again.

> The configured duration is the temporary access time **after verification**, not the amount of time the apps stay locked while the Quran task is pending.

## Product guardrails

- The initial audience is adults using their own personal devices.
- Quran recitation verification initially targets Hafs 'an 'Asim.
- Audio processing and AI inference are intended to run on-device. Quran audio is not uploaded for cloud inference.
- App blocking is best-effort and depends on the capabilities and permissions of the chosen operating system. Quran First must not promise an absolute or unbypassable lock.
- The first release platform has not been selected yet.

## Documentation

| Document | Purpose | Status |
|---|---|---|
| [Product Vision](docs/01-product-vision.md) | Product purpose, core loop, scope, and guardrails | Initial draft |

Other documents will be added only when their purpose is clear and the preceding product decisions are consistent.

## Working rule

Keep the product small and understandable. Record undecided items as open decisions; do not turn assumptions into requirements. Prefer the simplest design that supports the core product loop.
