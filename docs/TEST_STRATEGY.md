# Test Strategy — Quran First

## Prinsip
Uji perilaku pengguna, bukan implementation detail saja. Setiap requirement dipetakan ke test. Unit tests untuk logic deterministik; instrumented tests untuk komponen Android; manual tests untuk perilaku OEM/nyata. Emulator tidak menggantikan device test.

## Lapisan test

### Unit
Sequential cursor; passage ranges; surah boundary; completion state machine; unlock expiry; setting validation (jumlah ayat: default awal 3, input bebas + preset cepat 3/5/10, batas input manual masih OPEN, default diuji lewat usability; durasi preset 15/30/60/120 menit; custom 1–30 menit; reject 0, >30, empty, invalid/overflow); engine event mapping; retry/error transitions.

### Android instrumented
AccessibilityService config/lifecycle; overlay attach/detach; Activity transitions; runtime permissions; Audio Focus result/callback/release; persistence/process recreation; foreground service bila nanti disetujui.

### Tilawa integration
SDK/model init; Full tier resolved; v3 reference/model load; telemetry disabled; passage creation; position/checker events; mic permission denied/unavailable; inference/session error; explicit mic stop/session dispose; mono 16 kHz; first download/cached load/offline subsequent session.

Gunakan synthetic sample atau rekaman dengan consent. Jangan commit audio sensitif/copyrighted tanpa izin.

### Manual physical-device
OEM lifecycle; Accessibility event reliability; overlay/touch/system navigation; Activity transition; TikTok/Instagram Audio Focus; mic dengan speaker/headset/Bluetooth/call/notification; battery/thermal; relaunch setelah force-stop/reboot; Settings/permission.

## Core scenarios

| ID | Scenario | Expected |
|---|---|---|
| T-001 | Buka non-target | Gate tidak muncul. |
| T-002 | Buka target tanpa unlock | Gate muncul sekali dan menutup interaksi. |
| T-003 | Event berulang | Tidak ada overlay duplikat/flicker loop. |
| T-004 | Tap Start Recitation | Activity terlihat; mic tidak aktif sebelum sesi siap. |
| T-005 | Audio Focus granted | Status dicatat dan sesi lanjut. |
| T-006 | Focus denied/failed | Fallback jelas; jangan klaim audio target mute. |
| T-007 | Target tetap bersuara | Minta user stop audio manual. |
| T-008 | Mic permission denied | Tidak merekam; recovery jelas. |
| T-009 | Model belum ada/network gagal | Error jelas; tidak false completion. |
| T-010 | Model Lite saat POC Full | POC gagal; jangan lanjut diam-diam. |
| T-011 | Ayat lengkap | Validator complete hanya jika rule lulus. |
| T-012 | Ayat parsial/audio unclear | Tidak unlock; retry. |
| T-013 | Wrong/skipped/repeated/self-corrected | Sesuai policy validator dan ada test. |
| T-014 | Multi-ayah | Cursor maju hanya ayat selesai. |
| T-015 | Lintas surah | Urutan dan passage SDK valid. |
| T-016 | Ayat terakhir surah | Cursor lanjut sesuai urutan mushaf. |
| T-017 | Target selesai | Mic stop, session dispose, focus release, unlock tersimpan. |
| T-018 | Unlock aktif | Semua app target terbuka bersama setelah satu sesi tilawah sukses; tidak gate berulang pada app mana pun. |
| T-025 | Timer mulai | Timer bersama dimulai tepat saat tilawah sukses, bukan saat app target pertama dibuka. |
| T-019 | Unlock expired | Semua app target kembali memunculkan gate setelah satu grant bersama kedaluwarsa. |
| T-026 | HP idle selama masa bebas | Timer tetap berjalan saat pengguna belum membuka app target; sisa durasi berkurang sesuai waktu berlalu. |
| T-030 | Default dan ingatan jumlah ayat | Instalasi/pengaturan awal menampilkan 3 ayat; setelah pengguna memilih 5, 10, atau nilai custom, pilihan tersebut tetap digunakan saat sesi/pembukaan berikutnya. Uji kegunaan untuk memastikan default mudah diubah dan tidak membuat pengguna berhenti. |
| T-029 | Pengaturan jumlah ayat | Input bebas dan preset 3, 5, dan 10 menghasilkan target jumlah ayat yang benar; input kosong, nol, negatif, dan di luar batas ditolak. |
| T-031 | Batas package visibility | App picker menampilkan curated apps yang disetujui dan hanya hasil query yang diizinkan; tidak meminta QUERY_ALL_PACKAGES sebelum policy review. |
| T-027 | Pilih preset durasi | Setiap preset 15, 30, 60, 120 menit diteruskan sebagai durasi unlock bersama yang benar. |
| T-028 | Masukkan durasi custom | Nilai custom 1 dan 30 menit diterima; 0 dan lebih dari 30 menit ditolak dengan pesan jelas; preset 60/120 menit tetap dapat dipilih. |
| T-020 | Accessibility dimatikan | Status proteksi menunjukkan nonaktif. |
| T-021 | Process killed | Recovery sesuai aturan sesi/unlock. |
| T-022 | Reboot | Recovery sesuai timer/cursor. |
| T-023 | Keluar saat mic aktif | Mic stop/transition sesuai policy; tidak hidden capture. |
| T-024 | Call/focus loss | Sesi pause/stop aman; tidak false unlock. |

## Test oracle
Quran reference/index harus berasal dari sumber ditinjau dan berlisensi. Passage boundaries deterministik/versioned. Pakai synthetic events untuk edge cases. Pakai recitation recordings dengan consent untuk evaluasi audio. Catat engine/SDK/model/reference version.

## Metrics
Teknis: event-to-gate latency, duplicate gate count, Activity transition, focus grant/fail/loss, manual audio fallback, mic init failure, cold/cached model start, inference vs real-time, memory/CPU/battery/thermal/crash, false completion/rejection.

Produk: gate-to-tilawah start, target completion, unlock success, repeat use/retention, user-reported friction/comprehension. Jangan kumpulkan analytics tanpa keputusan privasi dan consent.

## Test report
Catat test ID/requirement, commit/APK, device/API, steps/data, expected/actual, PASS/FAIL/BLOCKED/NOT RUN, logs/screenshots yang aman, issue link.


## Phase 3 — Android project shell

These test IDs apply only to the initial launchable app shell. They do not verify AccessibilityService, microphone, Audio Focus, Tilawa, or app-blocking behavior.

| ID | Type | Scenario | Expected result |
|---|---|---|---|
| P3-T01 | Build/configuration | Clean checkout and Gradle sync | Pinned Wrapper/plugins resolve |
| P3-T02 | Build | Assemble debug | Debug APK created successfully |
| P3-T03 | Unit | Run local unit tests | At least one meaningful shell/state test passes |
| P3-T04 | Static analysis | Run Android lint | No unresolved errors; warnings reviewed |
| P3-T05 | Instrumented | Launch app on emulator/device | Smoke test confirms app launch |
| P3-T06 | Compose UI | Assert temporary content and trigger a basic interaction | Semantics-based UI test passes |
| P3-T07 | Privacy | Inspect merged manifest | No unnecessary sensitive/special permissions |
| P3-T08 | GitHub-only QA handoff | Follow README to the completed Android validation run | Owner identifies commit and downloads APK plus unit/instrumented reports |

### Executed Phase 3 CI commands and evidence — 19 December 2026

The following commands ran on GitHub Actions clean Ubuntu 24.04 runners using JDK 17 and Android SDK Platform 36. These are CI results, not a physical handset result.

Toolchain smoke [run #50067775663](https://github.com/fsoeltonicode/quran_first/actions/runs/50067775663):
```bash
java -version
./gradlew --version
./gradlew -p tools/phase3-smoke :app:assembleDebug --no-daemon --stacktrace
```

App validation [run #50067775676](https://github.com/fsoeltonicode/quran_first/actions/runs/50067775676), verified head `b82ea1e051b55a0beb5be06677583441bd8a46fe`:
```bash
java -version
./gradlew --version
./gradlew projects
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --no-daemon --stacktrace
./gradlew :app:connectedDebugAndroidTest --no-daemon --stacktrace
```

| Test ID | Result | Evidence / boundary |
|---|---|---|
| P3-T01 | PASS | Clean CI checkout; Wrapper validation, Gradle configuration and toolchain smoke passed. |
| P3-T02 | PASS | Debug APK generated and uploaded; artifact `17122707448`. |
| P3-T03 | PASS | `InteractionCounterTest`: 2 tests, 0 failures. |
| P3-T04 | PASS WITH WARNINGS | `:app:lintDebug` succeeded with 10 warnings, no lint errors reported; see technical evidence warning triage. |
| P3-T05 | PASS ON EMULATOR | MainActivity launched and screen assertions passed on Android 36 emulator; physical-device test remains NOT RUN. |
| P3-T06 | PASS | Compose semantics test asserted welcome content and button interaction/counter update. |
| P3-T07 | PASS | Merged manifest XML audit passed; no sensitive app permission, service or `<queries>` declaration. |
| P3-T08 | PENDING FINAL PR RUN | GitHub-only owner instructions are in place; the current source-SHA PR run must complete instrumented emulator tests and upload the report before PASS. |

Instrumented XML report artifact `17124991103` shows: **2 tests, 0 failures, 0 errors, 0 skipped**. The APK QA artifact `17122707448` contains the debug APK, SHA256SUMS, JVM test report and lint HTML report. Recomputed APK SHA-256: `03d80ec3e4315edb017583e1872d29dbb58980028bba4780898097bc79e937ae`.

### Lint warning triage

The latest lint task succeeded but emitted 10 warnings. They are not to be described as zero warnings:

| Count | Issue | Treatment |
|---:|---|---|
| 1 | `OldTargetApi` | targetSdk 36 is the owner-approved Phase 3 baseline; recheck before release. |
| 2 | `AndroidGradlePluginVersion` | Lint notes newer Gradle 8.14.9 and AGP 9.5.3; keep the tested approved tuple until a separate compatibility change is tested. |
| 1 | `GradleDependency` | Compose BOM 2026.12.00 is newer but technical evidence says it requires API37/AGP9.1+; current shell remains API36/AGP8.13.2. |
| 3 | `NewerVersionAvailable` | Kotlin Android/Compose plugins 2.5.0 and Gradle License Report 3.1.6 are newer; do not upgrade independently of compatibility review. |
| 1 | `DataExtractionRules` | Add explicit data extraction/backup rules before meaningful local user data storage or release. |
| 1 | `MissingApplicationIcon` | Add approved launcher icon before baseline/production distribution; visual design remains OPEN. |

### Still NOT RUN

- Manual install/startup/background-return/close-relaunch checks on the owner's physical phone.
- API24/25 device test and OEM-specific behavior.
- Android Studio sync on a separate contributor workstation is NOT REQUIRED for the owner GitHub-only workflow; no local developer validation is claimed.
- App-classpath SBOM, license inventory and OSV scan: PASS on PR run [50485620560](https://github.com/fsoeltonicode/quran_first/actions/runs/50485620560); build plugin/toolchain internals are outside this SBOM and are separately pinned/smoke-tested.
- All blocker/audio/mic/Tilawa/validator/unlock/timer tests: those features are not implemented in Phase 3.

### Planned commands (for local reproduction)

Windows PowerShell:
- .\gradlew.bat --version
- .\gradlew.bat :app:assembleDebug
- .\gradlew.bat :app:testDebugUnitTest
- .\gradlew.bat :app:lintDebug
- .\gradlew.bat :app:connectedDebugAndroidTest

macOS/Linux:
- ./gradlew --version
- ./gradlew :app:assembleDebug
- ./gradlew :app:testDebugUnitTest
- ./gradlew :app:lintDebug
- ./gradlew :app:connectedDebugAndroidTest

The CI command results above are the official execution evidence. Local commands are optional for technical contributors and are not required of the owner. `connectedDebugAndroidTest` requires a running emulator or connected Android device; do not label a physical-device test as PASS based on emulator CI.
