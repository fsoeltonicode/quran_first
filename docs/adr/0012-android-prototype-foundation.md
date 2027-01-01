# ADR-0012: Android Prototype Foundation — Compose, Manual DI, Room and DataStore

- **Status:** ACCEPTED FOR ANDROID PROTOTYPE — product-owner approval received 2 January 2027
- **Date:** 2 January 2027
- **Decision owner:** Product owner
- **Scope:** Quran First Android prototype foundation

## Decision

The product owner approved these foundation choices:

1. **UI:** Kotlin + Jetpack Compose + Material 3, under ADR-0001. Prototype use is approved; production acceptance remains gated by Arabic/RTL rendering, accessibility, screen tests, and representative device validation.
2. **Dependency construction:** Manual constructor injection through one explicit application composition root, under ADR-0003. No Hilt, Koin, or global service locator in the prototype unless a separately approved ADR changes this.
3. **Persistence:** Room for structured relational/session records and DataStore for small non-sensitive preferences, under ADR-0002.
4. **Local data protection:** Follow ADR-0011 for the device-feasibility prototype: Room + SQLCipher Community Edition, database key wrapped by Android Keystore, no automatic backup/transfer, and fail-closed behavior for missing/invalid keys. This is not a production security or legal approval.

## Implementation constraints

- Keep one Android Gradle application module and the existing logical package boundaries. Do not split modules without evidence and a separate decision.
- Keep dependency direction inward. Domain and application packages must not import Android, Compose, Room, DataStore, SQLCipher, or vendor SDK classes.
- Data repositories implement app-owned contracts. Android platform APIs remain behind platform adapters.
- DataStore is only for non-sensitive preferences. Never store selected app package IDs, session state, access deadlines, Quran activity, raw audio, transcripts, embeddings, or verifier outputs in DataStore.
- Structured and confidential records must use the approved encrypted Room path. Do not create an unencrypted Room database as a temporary shortcut.
- Do not add Quran activity/progress, Focus-session grant, selected-app inventory, or verification-result tables until their domain models, retention, migration, transaction, and product decision gates are approved.
- Do not persist raw audio or transcripts by default.
- No telemetry, remote analytics, crash reporting, ads, cloud inference, data sync, or user-data egress.
- Pin exact dependency versions. Before upgrading AGP/Kotlin/KSP or adding SQLCipher native dependencies, verify compatibility, licenses, ABIs, 16 KB page-size support, APK size, and CI/device behavior.
- Preserve applicationId com.agasmus.quranfirst.

## Validation gates

Before production acceptance:
- Compose: Arabic/RTL, font scaling, TalkBack, touch targets, contrast, UI tests and low-tier device performance.
- Manual DI: lifecycle ownership and test injection across all Android entry points.
- Room/DataStore: exact pinned versions, encrypted DB and sidecar verification, migration and transaction tests, corruption/key-loss behavior, process death, uninstall, deletion, and backup exclusion.
- Privacy/security: independent review, no-network-egress validation and data inventory review.
- Device: representative Android versions and OEM transfer/backup behavior.

## Consequences

The foundation choices are now fixed for the Android prototype, reducing technology churn. This approval does not imply that Focus Control, app selection, temporary access, Quran content rights, recitation qualification, or progress behavior are implemented or approved. Their individual Decision Register gates remain authoritative.