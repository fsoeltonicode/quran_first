# ADR-0001: Native Android UI — Jetpack Compose + Material 3

- **Status:** APPROVED FOR PROTOTYPE — product-owner approval recorded 27 December 2026; production acceptance remains pending prototype validation
- **Date:** 27 December 2026
- **Decision owner:** Product owner + Android lead
- **Scope:** Quran First Android UI

## Context

Quran First is a new, Android-first, Kotlin application. Its UI includes setup and special-access explanations, focus state, tilawah and memorization journeys, audio recording/verification status, passage navigation, progress/history, settings, and accessibility needs. The agreed architecture is a modular monolith with a Presentation layer that renders state and forwards user actions; it must not own domain rules or platform side effects.

Official Android guidance strongly recommends Jetpack Compose for new applications, unidirectional data flow (UDF), screen-level ViewModels, lifecycle-aware StateFlow collection, and Material 3. Compose and Views can interoperate, which allows platform-specialized views to remain where justified.

## Options considered

| Option | Advantages | Trade-offs / risks | Assessment |
|---|---|---|---|
| Jetpack Compose + Material 3 | Official modern Android UI toolkit; declarative UI; UDF/state model; AndroidX lifecycle and testing integration; accessibility semantics; adaptive UI | Learning curve; recomposition/state discipline; special overlay Window remains Android View/WindowManager integration | Preferred |
| XML Views + Material Components | Mature; direct familiarity with legacy Android APIs; broad library support | Imperative view state and more UI plumbing; not the current recommended default for new apps | Valid alternative, not preferred |
| Compose + isolated Android Views | Allows Compose screens while using Android Views only where a platform integration genuinely needs them | Requires explicit interop boundary and tests | Recommended as a targeted exception |

## Recommendation

Adopt **Jetpack Compose with Material 3** as the proposed UI toolkit for the Android application.

The UI baseline should use:
- Single-activity app shell unless a concrete platform requirement justifies otherwise.
- Screen-level AndroidX ViewModels/state holders.
- Immutable UI state exposed as `StateFlow`; UI actions are sent back to the state holder.
- `collectAsStateWithLifecycle()` for collecting Flows in composables.
- UDF: state flows down; user events flow up.
- Material 3 components and app-owned design tokens/theme.
- Semantics/content descriptions, scalable text, minimum touch targets, keyboard/switch access where applicable, and automated Compose UI tests.
- No business logic, database access, permission checks, overlay logic or inference in composable functions.
- Android-specific overlay UI may use a dedicated native View/Window adapter where the WindowManager contract requires it; this does not change the main app UI choice.

Navigation library choice is not decided by this ADR. Evaluate Navigation 3 versus Navigation Compose separately or through a small prototype; do not add both.

## Consequences

Positive:
- Consistent state-driven UI architecture.
- More direct testability of UI state and rendering.
- Easier creation of reusable, theme-consistent screens.

Costs:
- Compose compiler/plugin and AndroidX dependency alignment.
- Team must understand recomposition, state hoisting, lifecycle-aware collection and semantics.
- Platform overlay remains outside the Compose screen tree and needs its own adapter/test boundary.

## Validation before ACCEPTED

1. Build representative screens: setup, focus status, Quran passage/activity, and progress.
2. Validate font scaling, RTL/Arabic script rendering, TalkBack semantics, contrast, and touch target sizes.
3. Test on min-supported and current Android API devices; the app minSdk remains a separate decision.
4. Measure cold start, frame jank and screen recomposition on a low-tier target device.
5. Confirm Compose accessibility and UI test coverage for the permission/settings journey and focus status.
6. Confirm that Android overlay rendering remains a separate WindowManager adapter with no UI/domain coupling.

## Sources

- Android architecture recommendations (updated 7 Dec 2026): https://developer.android.com/topic/architecture/recommendations
- Compose UI architecture and UDF: https://developer.android.com/develop/ui/compose/architecture
- Compose state and lifecycle: https://developer.android.com/develop/ui/compose/state
- Material 3 for Compose: https://developer.android.com/jetpack/androidx/releases/compose-material3
- Compose accessibility semantics: https://developer.android.com/develop/ui/compose/accessibility/semantics
- Compose interoperability/migration: https://developer.android.com/codelabs/jetpack-compose-migration


## Product-owner approval record

**27 December 2026:** The product owner explicitly approved Kotlin + Jetpack Compose + Material 3 for the Android feasibility prototype. This approval authorizes prototype implementation only. It does not approve a production release or waive the validation criteria below. Keep this ADR in `APPROVED FOR PROTOTYPE` until representative screens, Arabic/RTL rendering, accessibility, UI tests, and low-tier-device checks have evidence; then request production acceptance.
