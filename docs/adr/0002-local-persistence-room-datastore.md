# ADR-0002: Local Persistence — Room + DataStore

- **Status:** ACCEPTED FOR ANDROID PROTOTYPE — product-owner approval reaffirmed 2 January 2027; implementation remains gated by migration, corruption, backup, encryption, deletion and device validation
- **Date:** 27 December 2026
- **Decision owner:** Product owner + Android/data lead
- **Scope:** Quran First local persistence

## Context

Quran First must work offline and keep user-generated and user-linked data on-device. It stores related records and state: Quran activities/attempts, verified progress, separate tilawah/memorization cursors, selected Quran passage/version, focus sessions, access deadlines, user-selected app package IDs, and small preferences such as chosen duration and UI options.

The architecture requires repositories, local source-of-truth behavior, transactional updates, migrations, idempotent focus grants, and a strict separation between structured records and simple preferences.

## Options considered

| Option | Suitable data | Advantages | Limitations | Assessment |
|---|---|---|---|---|
| Room (SQLite abstraction) | Relational activity history, progress, Quran passage references, focus sessions, operation IDs, deadlines | Typed entities/DAO, SQL queries, transactions, Flow integration, migrations, testable data layer | Schema/migrations are developer responsibility; encryption/backup are separate decisions | Preferred for structured app state |
| DataStore Preferences / Proto | Small settings/preferences, simple typed configuration | Coroutine/Flow based; asynchronous; transactional updates; good for small key-value/typed objects | Not a relational query engine; not suitable for joining and querying activity history | Preferred for simple preferences only |
| Raw SQLite / files / JSON | Specialized binary/model assets or small immutable content bundles | Maximum flexibility; no ORM constraint | More custom migration/query/consistency code for structured user records | Not preferred for user activity store |
| Single DataStore for everything | Very small app state | Simple initial setup | Poor fit for relational history, queryable progress, transactions across related entities | Reject for main user database |

## Recommendation

Adopt **Room as the proposed primary local database** for structured user/user-linked records, and **DataStore for small application preferences only**.

Proposed Room tables/entities (logical names, schema to be designed separately):
- `QuranActivityAttemptEntity`: activity type, selected passage reference, attempt outcome, timestamp, minimal verifier/model version and limited local metadata.
- `ProgressPositionEntity`: separate last-qualified position for tilawah and memorization.
- `JourneyCursorEntity`: optional independent sequential-journey cursor per activity type.
- `FocusSessionEntity`: focus state, access grant/operation ID, persisted deadline and last confirmed overlay operation.
- `SelectedAppEntity`: only package identifiers expressly selected by the user; no full installed-app catalogue or usage timeline.
- `QuranContentEditionEntity` / reference package metadata: edition ID, source/version/checksum/rights metadata; immutable Quran text itself may be delivered as a separately reviewed bundled/downloaded asset package.

Proposed DataStore values:
- Selected access duration and UI preferences.
- Onboarding/feature education completion flags where appropriate.
- Non-sensitive app settings only. Do not store relational activity history in Preferences DataStore.

Mandatory data rules:
- Repositories are the only path to persistence from higher layers.
- Domain and UI do not import Room/SQLite/DataStore APIs.
- All state transitions that must be atomic (e.g., qualified activity and progress update, or access grant + deadline) use a Room transaction or a clearly designed idempotent transaction strategy.
- Focus state is reconciled with actual platform observations after process death; stored state alone is not proof that an overlay is attached.
- Do not store raw audio, transcripts, embeddings or phoneme outputs by default.
- Automatic backup/restore, encryption, key lifecycle, deletion and export are separate security decisions; Room does not automatically make data encrypted. See accepted [ADR-0011](0011-local-data-encryption-key-lifecycle-and-backup.md) for the product-owner-approved SQLCipher/Android Keystore and no-backup approach for the Android device-feasibility prototype; independent privacy/security review and device validation remain open.
- No network repository is required for user data. Approved inbound-only content/model asset download must not upload user information.

## Product-owner approval record

**31 December 2026, reaffirmed 2 January 2027:** The product owner approved the architectural choice of Room for structured relational/session records and DataStore for small preferences for the Android prototype. This approves the storage direction, not an immediate implementation or any encryption/backup behavior. Exact dependency versions, schema/migration strategy, transaction tests, DEC-014/015 privacy controls, and device validation remain required before implementation/production use. Encryption and backup details are proposed in ADR-0011 and require separate approval.

## Consequences

Positive:
- Relational and transactional app state is straightforward to query and test.
- Simple preferences remain lightweight.
- Clear local source-of-truth and repository boundary.

Costs:
- Schema migrations and migration tests are required.
- Room database integrity, encryption, backup exclusion and deletion need explicit implementation decisions.
- Large Quran text/model assets may need file-backed immutable package storage rather than copying all assets into database rows.

## Validation before ACCEPTED

1. Prototype Room entities/DAOs for focus sessions and Quran activity/progress.
2. Add transaction tests for idempotent grant/deadline updates and progress updates.
3. Test schema migration, process death, database corruption/recovery and app reinstall behavior.
4. Verify Android backup/transfer does not silently export user-linked data before an approved backup design exists.
5. Confirm query performance for daily/weekly summaries on a realistic activity dataset.
6. Decide encryption/key management and raw asset storage separately.

## Sources

- Android offline-first architecture (updated 23 Dec 2026): https://developer.android.com/topic/architecture/data-layer/offline-first
- Room persistence library: https://developer.android.com/training/data-storage/room
- Room release notes: https://developer.android.com/jetpack/androidx/releases/room
- Jetpack DataStore: https://developer.android.com/topic/libraries/architecture/datastore
- DataStore guide: https://developer.android.com/codelabs/android-preferences-datastore
