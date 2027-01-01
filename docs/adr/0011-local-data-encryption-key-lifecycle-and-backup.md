# ADR-0011: Local Data Encryption, Key Lifecycle, Backup Exclusion and Retention

- **Status:** ACCEPTED FOR ANDROID DEVICE-FEASIBILITY PROTOTYPE — product-owner approval received 31 December 2026; independent privacy/security review and device validation remain required before production
- **Date:** 31 December 2026
- **Decision owner:** Product owner + Android/data lead; privacy/security reviewer
- **Scope:** Local Android user data, with the first implementation limited to the active Focus session and its selected target package identifiers
- **Related decisions:** DEC-014, DEC-015, DEC-023, DEC-026, DEC-028; ADR-0002, ADR-0005, ADR-0010

## Product-owner approval record

**31 December 2026:** The product owner explicitly approved this ADR's proposed Room + SQLCipher Community Edition + Android Keystore AES-256-GCM key-wrapping design, DataStore restriction to non-sensitive preferences, and no-automatic-backup policy. This authorizes implementation on `feat/android-focus-prototype` for device-feasibility evaluation. It does not constitute an independent privacy/security review, legal approval, Google Play approval, or production release approval. DEC-014/015 closure and the validation checklist below remain required before production.

## Context

Room + DataStore is approved in principle for local persistence, but Room does not encrypt a database by itself. The privacy specification classifies selected package identifiers, focus deadlines and user activity as confidential user data. Android Auto Backup can include app-private data by default; on Android 12+ `allowBackup=false` may not disable device-to-device transfer on every OEM.

The current prototype already declares `android:allowBackup="false"` and `android:fullBackupContent="false"`. It does not yet declare explicit Android 12+ data-extraction rules. The application has no database or DataStore dependency today.

## Security goals

1. Keep all user-linked data on-device; no network, telemetry, analytics, remote crash reporting, sync or backend.
2. Protect confidential structured data at rest, in addition to Android's app sandbox and device file-based encryption.
3. Keep cryptographic keys out of source code, assets, preferences, logs and backups.
4. Never restore a database without its matching device-bound key.
5. Fail closed on missing, invalidated or corrupt keys/database; never create a new key and silently open an empty replacement database over existing user data.
6. Exclude all current app data from cloud backup, device-to-device transfer and cross-platform transfer until a separate export/backup design is approved.
7. Define narrow retention and deletion behavior for Focus-session records without inventing a global retention schedule for Quran activity or legal records.

## Options considered

| Option | Advantages | Limitations | Assessment |
|---|---|---|---|
| App-private Room relying only on Android file-based encryption | No additional native dependency; simplest | Does not provide a separate encrypted database if app-private files are copied from an unlocked/compromised device; relies entirely on OS/device protections | Insufficient as the preferred protection for confidential app records |
| Room + SQLCipher for Android + Android Keystore-wrapped random database key | Encrypts SQLite database pages; key-encryption key remains non-exportable in Keystore; SQLCipher documents Room 2 integration | Native AAR/ABI and app-size cost; key loss means no local recovery; migration and backup/WAL/corruption tests required | **Recommended**, conditional on owner approval and CI/device validation |
| Custom per-field encryption or a bespoke database format | Can encrypt selected values | Complex query/index behavior; easy to omit fields or leak metadata; custom cryptography increases risk | Reject |

## Proposed technology versions

Pin exact versions; do not use dynamic versions:

- Room: `androidx.room:room-runtime:2.8.5`, `androidx.room:room-ktx:2.8.5`, and matching compiler. Android's release notes list 2.8.5 as stable (9 September 2026).
- Kotlin Symbol Processing: `com.google.devtools.ksp` Gradle plugin `2.2.10-2.0.2`, aligned with the repository's Kotlin Gradle plugin 2.2.10 and Android Gradle Plugin 9.4.0.
- SQLCipher Android Community Edition: `net.zetetic:sqlcipher-android:4.22.0`. This is the stable SQLCipher 4 release, not the 5.0.0 release candidate. Zetetic's current Android integration documentation describes Room 2 via `SupportOpenHelperFactory` and Room 3 via its driver API.
- AndroidX SQLite: start with the exact SQLCipher-published compatible version `2.7.0`; evaluate `2.7.1` only as a separately tested dependency update.
- Preferences DataStore: `androidx.datastore:datastore-preferences:1.3.0` only for non-sensitive preferences such as configured access duration. Do not store session records or selected package identifiers in DataStore.

These versions are a proposal, not dependencies already installed. Before implementation, verify the exact dependency graph, licenses, native ABIs, 16 KB page-size compatibility, minSdk 26, Room 2.8.5 integration and release packaging through GitHub Actions.

## Proposed database-key lifecycle

1. Generate a random 256-bit database passphrase using the platform cryptographic random generator. Never derive it from a username, package ID, device ID, timestamp or fixed constant.
2. Generate an AES-256-GCM key under a versioned alias in Android Keystore. Do not require biometric/device authentication for unattended local recovery; do not require StrongBox because availability is device-dependent.
3. Wrap the random SQLCipher passphrase using the Keystore AES-GCM key. Persist only the wrapped bytes, nonce, format version and key alias version in app-private `noBackupFilesDir`. The unwrapped passphrase is held only in memory for the database-open operation and is not logged.
4. Bind the wrapped-key record to the app/database identity using authenticated additional data. Use a fresh nonce for every wrapping operation.
5. Open Room through SQLCipher's supported Room 2 integration. Load the SQLCipher native library before opening the database. Confirm WAL/journal/temp-file handling and that all database sidecars remain encrypted.
6. Never store the Keystore key or plaintext database passphrase in DataStore, SharedPreferences, source code, CI, assets or a backup path.
7. If the Keystore key is missing/invalidated, the wrapped key cannot be authenticated, or an existing database cannot be opened, return a typed storage-unavailable/corrupt state. Do not generate a replacement key or silently create a blank database over the existing file. Require explicit user confirmation for destructive local reset; Focus recovery must remain LIMITED/UNKNOWN and must not issue a new grant.
8. Key rotation requires a separately tested migration/rekey procedure with atomic replacement and rollback handling. It is not part of the first Focus persistence increment.

Android Keystore protects key material from extraction, but it does not prevent a compromised app process from asking Keystore to use the key while the device is in an authorized state. This design is defense-in-depth, not protection against every rooted, unlocked or runtime-compromised device.

## Backup and transfer policy

The interim policy is **no automatic backup or transfer of app data**:

- Keep `android:allowBackup="false"` and `android:fullBackupContent="false"`.
- Add explicit `android:dataExtractionRules` exclusions for every app-data domain under `cloud-backup`, `device-transfer`, and the supported cross-platform transfer rule.
- Keep key material and wrapped database-key files in `noBackupFilesDir`.
- Do not implement cloud restore, device migration, database export or a developer-controlled backup.
- Explain that local data can be lost on uninstall, device loss/failure or destructive reset until a user-controlled export design is approved.
- Validate Android 11 and lower, Android 12+, Android 16 QPR2+ transfer behavior and representative OEMs. Do not infer device-transfer exclusion from `allowBackup=false` alone.

The branch may add explicit exclusion rules now because this is more restrictive and aligns with the already implemented no-backup manifest baseline. A future opt-in export/backup requires a separate product, security and legal decision.

## Focus-session retention and deletion proposal

For the first persistence increment only:

- Store only the active session, its stable session/grant/operation IDs, selected package identifiers, configured duration, original deadlines, boot identity, recovery checkpoint and minimal last-confirmed overlay state.
- Do not store the full launcher catalog, labels, icons, unselected package IDs, app-usage history, foreground-event timeline or package names in logs/diagnostics.
- Keep the active session record while the user-started Focus session remains active, including after the temporary timer expires when the controller still needs the selected targets to restore restriction.
- On explicit in-app/notification Stop or session reset, delete the active session, grant, operation records and selected package identifiers in one Room transaction. Keep only the separate configured-duration preference.
- A Force Stop or Android Task Manager stop must never be evaded. On the next manual app launch, require an explicit user-started new Focus session; do not automatically resume the stopped service or old grant. A new access grant still requires a later valid qualification and release condition.
- On normal process death/reboot where Android permits recovery, retain and reconcile the same active record and same grant ID/deadline. Never reset its duration.
- On uninstall or Android clear-data, app-private data and the device-bound Keystore alias are expected to be removed by the platform; do not claim secure erasure beyond documented platform behavior.
- Do not invent a retention period for Quran activity history, consent evidence or diagnostics in this ADR. Those remain OPEN under DEC-015 and require product/privacy/legal review.

## Required validation before production readiness

1. Verify dependency licenses and transitive dependency graph; no analytics, network or telemetry dependency may be introduced.
2. Verify the exact database and sidecar files are encrypted at rest and no plaintext key/passphrase appears in files, logs, crash output or backups.
3. Test Keystore key creation, wrapped-key atomic write, process recreation, first-unlock-after-reboot access, key invalidation, key deletion, missing wrapped-key file, wrong key and database corruption.
4. Test Room schema creation, migration, interrupted migration, transaction rollback, concurrent access and idempotent grant/deadline writes.
5. Test Stop/reset deletion and confirm no selected package identifiers remain in database, WAL, SHM, journal, DataStore, logs, diagnostics or backups after cleanup/checkpoint.
6. Test backup exclusion on Android 11 and lower, Android 12+, Android 16 QPR2+ and representative OEM device-transfer paths.
7. Test same-boot process death and reboot recovery, including exact deadline boundary, expired grant, clock rollback, wall-clock jump, boot-count unavailable, permission loss, overlay uncertainty, Force Stop and Task Manager stop.
8. Run GitHub Actions build/lint/unit tests and optional instrumentation; separately validate on physical devices. No CI result substitutes for physical-device/OEM evidence.
9. Have privacy/security reviewer inspect the data inventory, key lifecycle, reset UX, backup exclusions and threat-model assumptions before any production claim.

## Consequences and known limitations

- Encrypted database access is device-bound. There is no recovery if the device-bound key is irrecoverably lost; this is consistent with the interim no-backup policy but must be disclosed.
- SQLCipher increases APK size and native compatibility surface; inspect all target ABIs and 16 KB page-size requirements.
- Android Keystore makes key extraction harder but does not protect plaintext while the app is actively using the database on a compromised device.
- Excluding all automatic backup means progress and preferences do not migrate to a new device.
- This ADR does not approve Google Play distribution, FGS boot-start policy, a production Focus lock, legal compliance or a global retention schedule.

## Sources

- Android Keystore system: https://developer.android.com/privacy-and-security/keystore
- Android Auto Backup and data extraction rules: https://developer.android.com/identity/data/autobackup
- Room release notes: https://developer.android.com/jetpack/androidx/releases/room
- DataStore release notes: https://developer.android.com/jetpack/androidx/releases/datastore
- SQLCipher for Android Community Edition: https://www.zetetic.net/sqlcipher/sqlcipher-for-android-community/
- SQLCipher Android Room integration: https://github.com/sqlcipher/sqlcipher-android
- SQLCipher 4.22.0 release notes: https://www.zetetic.net/blog/2026/12/15/sqlcipher-4.22.0-and-5.0.0-rc.1-release/
