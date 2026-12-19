# Technical Evidence Register

**Terakhir ditinjau:** 17 Desember 2026. Link sumber bukan bukti fitur Quran First sudah dibangun atau lulus test.

## 1. Tilawa v3 — Android SDK

Sumber:
- Proyek: https://github.com/yazinsai/tilawa
- Android README: https://github.com/yazinsai/tilawa/blob/main/packages/tilawa-android/README.md
- Core changelog: https://github.com/yazinsai/tilawa/blob/main/packages/tilawa-core/CHANGELOG.md

SDK artifact yang didokumentasikan: dev.tilawa:tilawa-android:2.4.0. Upstream menyebut native Android SDK **Experimental**. Pada README tag v2.4.0, Quickstart menggunakan Lite secara default; pilihan Full harus diberikan eksplisit melalui opsi tier dan dibuktikan dari identitas model runtime. Telemetry juga aktif secara default; Quran First harus mengatur telemetry OFF secara eksplisit dan memverifikasi trafik jaringan.

Poin yang terdokumentasi:
- Engine berjalan melalui QuickJS dan ONNX Runtime.
- minSdk SDK pada tag v2.4.0 adalah 24; `packages/tilawa-android/tilawa/build.gradle.kts` menyebut `minSdk = 24 // onnxruntime-android's floor`. Contoh aplikasi upstream juga memakai minSdk 24. Ini menetapkan batas dependency kandidat, bukan bukti Quran First sudah kompatibel pada semua HP API 24.
- API mencakup Tilawa.create, startMemorization, session.events, session.listen, pushAudio, end/dispose.
- Input mono 16 kHz direkomendasikan; rate lain diproses melalui JS resampler yang dapat lebih lambat.
- RECORD_AUDIO perlu dideklarasikan/diminta aplikasi bila memakai microphone listener bawaan.
- Model dan Quran reference diunduh/dicache di noBackupFilesDir/tilawa; dokumentasi menyebut SHA-256 saat download.
- Quickstart memakai Lite 24.7 MB dan reference 8.5 MB secara default. Changelog v3 mencantumkan Full 68 MB dan Lite sekitar 25 MB. Quran First wajib memilih Full secara eksplisit dan memverifikasi model runtime; jangan menganggap default Full.
- Telemetry aktif secara default. README mendokumentasikan TilawaOptions(telemetry = false). Quran First harus mematikannya dan menguji tidak ada request telemetry.
- Event Flow menyediakan capability, position, checker. API/schema harus dicek pada versi yang dipin.
- Full adalah pilihan POC berorientasi kualitas, bukan jaminan unggul pada semua metrik/device. Model-card v3 pada branch utama memiliki hasil evaluasi spesifik dataset; jangan menganggap hasil tersebut identik dengan model yang terpasang pada artifact Android 2.4.0 sebelum model ID dan SHA-256 dipastikan sama.
- Penggunaan pertama dapat perlu download model/reference; offline-after-download harus diuji.
- ONNX Runtime native libs menambah ukuran APK; upstream menyarankan ABI-specific APK atau App Bundle daripada universal APK.

Wajib diverifikasi saat implementasi:
1. Artifact 2.4.0 dan source/tag yang dipakai.
2. Tipe Kotlin/sintaks opsi tier Full serta models v3 dari source versi tepat.
3. Runtime model info membuktikan Full; POC gagal jika Lite terpilih.
4. Pin model/reference dan SHA-256.
5. First download, cached load, offline run, cache corruption/missing recovery.
6. Telemetry OFF pada semua init paths.
7. Lisensi SDK/model/data/reference dan attribution obligations.
8. Benchmark HP fisik; emulator bukan bukti performa device.

### Minimum OS candidate

- Pinned source: https://github.com/yazinsai/tilawa/blob/v2.4.0/packages/tilawa-android/tilawa/build.gradle.kts
- Upstream example: https://github.com/yazinsai/tilawa/blob/v2.4.0/packages/tilawa-android/example/build.gradle.kts
- SDK module sets `minSdk = 24` because of ONNX Runtime Android's floor; the example also sets 24. API 24 is Android 7.0; API 25 is Android 7.1.
- Official Android build documentation explains that minSdk restricts which devices can install but does not verify actual behavior. https://developer.android.com/studio/publish/versioning
- `AudioFocusRequest` is available from API 26; Audio Focus behavior and fallback must therefore be checked separately on API 24/25. https://developer.android.com/reference/android/media/AudioFocusRequest
- Status: API 24 is only a candidate minSdk until Quran First's complete core flow is tested on real API 24/25 hardware. Do not lower the dependency's floor or declare device support based on compilation alone.

## 2. Android AccessibilityService dan overlay

### Package visibility and app selection

Official references:
- https://developer.android.com/training/package-visibility
- https://developer.android.com/training/package-visibility/declaring
- https://developer.android.com/training/package-visibility/automatic
- https://support.google.com/googleplay/android-developer/answer/10158779?hl=en

Findings:
- Untuk aplikasi yang menarget Android 11/API 30 atau lebih tinggi, Android menyaring informasi aplikasi lain secara default. Sebagian aplikasi terlihat otomatis; untuk aplikasi lain, gunakan deklarasi `<queries>` yang sesuai.
- `QUERY_ALL_PACKAGES` dapat memberi visibilitas luas ke aplikasi terpasang. Android menyebutnya pilihan untuk kasus langka; Google Play menganggap inventaris aplikasi sebagai data pribadi/sensitif dan hanya mengizinkan core use case tertentu (contoh: device search, antivirus, file manager, browser). App-blocker tidak secara eksplisit termasuk contoh yang diizinkan. Metode alternatif yang meniru visibilitas luas juga dapat dibatasi; jangan mencoba menghindari policy dengan intent query luas.
- Quran First membutuhkan pemilihan aplikasi sebagai fitur inti, tetapi belum ada keputusan bahwa penggunaan `QUERY_ALL_PACKAGES` akan disetujui Play. Tidak boleh mengasumsikan kelayakan hanya karena AccessibilityService juga digunakan.
- POC harus membuktikan desain app picker dengan cakupan paling kecil, mengevaluasi kebutuhan pencarian aplikasi arbitrer, mendokumentasikan izin/consent, dan membuat keputusan Play policy sebelum rilis.
- Simpan daftar pilihan target lokal saja; jangan mengunggah inventaris atau pilihan pengguna ke server/ads/analytics.

Evidence status: Android behavior documented; Google Play permission eligibility for Quran First broad discovery is HIGH RISK / NOT ESTABLISHED. Use a curated list and narrow package queries first; policy review required before arbitrary installed-app search.



- https://developer.android.com/guide/topics/ui/accessibility/service
- https://developer.android.com/reference/android/accessibilityservice/AccessibilityService
- https://developer.android.com/reference/android/view/accessibility/AccessibilityWindowInfo
- https://developer.android.com/reference/android/view/accessibility/AccessibilityEvent

Dokumentasi menyatakan AccessibilityService menerima callback event sesuai konfigurasi; config menentukan event/capability. TYPE_ACCESSIBILITY_OVERLAY adalah window type untuk overlay oleh AccessibilityService. Service diaktifkan user melalui Android Settings dan lifecycle dikendalikan Android. AccessibilityService bukan API umum untuk suspend package.

Batas proyek: scope event/capability sekecil mungkin; deteksi via package identity; jangan membaca konten target bila tidak perlu; jangan mencegah disable/uninstall. Uji Home, Settings, notification shade, PiP, split-screen, lock screen, app switcher, permission screens, dan OEM. Overlay tap ke Recitation Activity wajib diuji terhadap background activity launch restrictions.

## 3. Google Play Accessibility policy

Sumber: https://support.google.com/googleplay/android-developer/answer/10964491?hl=en

- Quran First bukan untuk membantu penyandang disabilitas; jangan set isAccessibilityTool=true.
- App non-aksesibilitas memakai AccessibilityService memerlukan prominent in-app disclosure dan affirmative consent, serta deklarasi Play Console dan materi review sesuai aturan saat submit.
- Policy membatasi penggunaan API untuk mencegah disable/uninstall atau menghindari kontrol keamanan/privacy Android.
- Kelayakan use case Quran First TIDAK dijamin di dokumen ini. Play Store distribution adalah release gate.
- Siapkan disclosure, consent, privacy explanation, dan demo penggunaan aktual. Jangan kumpulkan/kirim konten app lain.
- Review ulang policy dan Play Console declaration pada fase release.

## 4. Audio Focus and pausing third-party playback

Official Android references:
- https://developer.android.com/media/optimize/audio-focus
- https://developer.android.com/reference/android/media/AudioFocusRequest
- https://developer.android.com/about/versions/15/behavior-changes-15
- https://developer.android.com/about/versions/17/changes/bg-audio
- https://developer.android.com/reference/android/media/AudioManager
- https://developer.android.com/reference/android/accessibilityservice/AccessibilityService
- https://developer.android.com/reference/android/media/session/MediaSessionManager
- https://developer.android.com/reference/android/media/session/MediaController
- https://developer.android.com/reference/android/media/session/MediaController.TransportControls
- https://developer.android.com/reference/android/service/notification/NotificationListenerService

### What Android actually guarantees

- Android mixes simultaneous audio streams. Audio Focus is a coordination mechanism; it is not an app-independent master mute command.
- On Android 12/API 31+, the system fades the current media/game player only under documented conditions: that source used USAGE_MEDIA or USAGE_GAME, successfully requested AUDIOFOCUS_GAIN, is not marked CONTENT_TYPE_SPEECH, and another app successfully requests AUDIOFOCUS_GAIN. The source is notified of focus loss and remains muted until it requests focus again.
- Apps before Android 12 may ignore focus loss; the system cannot force them to stop. Therefore Audio Focus alone cannot satisfy a universal “all audio stops” guarantee.
- AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK explicitly allows another app to continue quietly. It is not the desired choice for Quran First's stop-audio objective.
- AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE expresses that other apps/system components should not play during a short recording/speech-recognition-like session. It is still a focus request and must be treated as POC behavior, not a universal guarantee.
- Android 15/API 35: apps targeting API 35+ must be the top app or run an eligible foreground service to request audio focus. Quran First therefore requests focus from its visible Recitation Activity after the user starts the session; do not assume a background AccessibilityService can acquire it.
- Android 17 adds further background-audio interaction restrictions. Re-check the current official behavior-change page against the actual targetSdk before release.
- Always inspect the request result/callback and release focus on every finish, cancellation, permission failure and error path.

### Candidate ways to stop a playing app

1. **Request exclusive Audio Focus from the visible Quran First Activity.** First strategy to test. On supported source apps/OS combinations this asks the current player to yield focus and can cause system fade-out. Verify request was granted and observe actual source audio; a granted result is not a universal proof of silence.
2. **Send a media PAUSE command as a second attempt.** Android exposes media-key actions, including AccessibilityService's GLOBAL_ACTION_MEDIA_PLAY_PAUSE. AudioManager.dispatchMediaKeyEvent sends a media-button event to the current media-key consumer and requires a proper key-down/key-up pair. Prefer a dedicated PAUSE event (KEYCODE_MEDIA_PAUSE) rather than a toggle (KEYCODE_MEDIA_PLAY_PAUSE), because a toggle can start playback if nothing was playing. The command is routed to the current media-key session, not guaranteed to the package that triggered the blocker; it may pause an unrelated active player. It must be guarded, attempted only in the target-app gate context, logged as an attempt, and physically tested.
3. **Use MediaSessionManager + MediaController for a more targeted pause attempt.** Android can expose active media sessions and MediaController.TransportControls.pause() requests that session's player to pause. For third-party apps, reading active sessions generally requires the user to enable a NotificationListenerService; MEDIA_CONTENT_CONTROL is privileged and not available as an ordinary third-party permission. This adds a sensitive notification-access permission. Apps must publish an active controllable media session and honor pause; availability and reliability vary. Treat this as a separate experiment, not an MVP dependency until privacy/value is proven.
4. **Handle picture-in-picture (PiP) separately.** Bringing Quran First to foreground may leave video playback alive or in a PiP window. Window detection/dismissal by AccessibilityService is device/app dependent and should be best-effort only. Do not manipulate unrelated PiP sessions; scope any experiment to the package that triggered the gate and a short-lived state.

### Blocker-method comparison

| Method | What it is good at | Trade-off for Quran First |
|---|---|---|
| AccessibilityService + accessibility overlay | Event-driven foreground package detection and immediate gate. Can be configured for minimal event/package scope without reading target content. | Sensitive Play policy path; prominent disclosure + affirmative consent + declaration/review; OEM service lifecycle needs testing. POC-only pending policy review. |
| UsageStatsManager | Less intrusive alternative to detect foreground app from usage events. | Requires user-granted Usage Access; polling creates delay and can miss/late-deliver events. Better for stats or an alternative blocker spike than immediate gate unless proven adequate. |
| Local VPN | Network/domain filtering. | Not a reliable way to pause audio already buffered or media rendered locally; only one active VPN at a time on Android. Not selected for this requirement. |
| Device Owner/Profile Owner/lock-task | Managed-device/kiosk restrictions. | Not appropriate for ordinary consumer self-control onboarding; conflicts with accepted product boundary. Not selected. |
| Notification listener + MediaController | May identify and send pause to a particular published media session. | Extra sensitive notification access and app-session dependency; POC comparison only. |

### External implementation reference (not a platform guarantee)

- ReClaim engineering walkthrough (8 Dec 2026): https://dev.to/tryreclaim/making-a-video-stop-under-a-block-screen-on-android-audio-focus-a-media-key-and-a-1be0
  - Describes a layered blocker: exclusive audio focus from takeover Activity, KEYCODE_MEDIA_PAUSE down/up, then scoped best-effort PiP dismissal.
  - The author explicitly notes focus-request uncertainty on Android 15+, broad media-key routing to whichever app owns the media session, and device-dependent PiP behavior.
  - It is an implementation write-up, not a device compatibility test or official Android guarantee. Its code is evidence for an experiment only.
- Minimal Accessibility blocker example: https://github.com/karos555/focusforceplus/blob/main/app/src/main/java/com/focusforceplus/app/service/AppBlockerAccessibilityService.kt
  - Shows package-only event detection, TYPE_WINDOW_STATE_CHANGED, no window-content retrieval, and event scope limited to packages selected for blocking. Reference pattern only; audit code and Play policy before reuse.
- Foreground detection comparison: https://dev.to/focsy/detecting-the-foreground-app-on-android-usagestatsmanager-vs-accessibilityservice-1i4p
  - Explains UsageStatsManager polling versus AccessibilityService event callbacks. Secondary engineering article; validate against Android API and device tests.

### Quran First direction and POC gates

- Product requirement: distracting audio from the selected app must be stopped before or during tilawah; merely covering the display is not enough.
- Candidate POC sequence: show Recitation Activity in foreground → acquire the appropriate exclusive Audio Focus and inspect result → make a narrowly-scoped PAUSE attempt for the active media session where safe → verify pause state where an accessible session reports it → only then start microphone capture/recitation.
- A system focus grant or successful dispatch call is not by itself proof the room/device is silent. Test source playback state and actual audible output separately. Do not claim a universal mute guarantee.
- If Quran First cannot establish that the target playback has stopped, do not silently proceed as though the audio requirement passed. Show a clear manual-stop instruction and require user confirmation/retry before microphone capture. Preserve the ability to cancel/exit.
- Do not use private/system APIs, root, Device Owner, process killing, global volume-zero hacks, or hidden capture of target app audio. Never pause an unrelated app when the active media session cannot be matched safely.
- Do not add NotificationListenerService in the MVP without a separate privacy/permission review and a POC showing material improvement over focus + PAUSE.
- Test target apps, Android versions, and OEM devices; record request result, current media package/session when available, pause result/state, audible result, PiP behavior, and failures.

Evidence status: DOCUMENTED = Android/SDK documents the API behavior; POC REQUIRED = Quran First implementation and device test not yet done; DEVICE VERIFIED = only after a reproducible physical-device test report; POLICY REVIEW REQUIRED = Google Play approval not guaranteed.

## 5. Microphone dan foreground service

- https://developer.android.com/develop/background-work/services/fgs/service-types
- https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
- https://developer.android.com/about/versions/15/changes/foreground-service-types

Mikrofon adalah while-in-use permission. Android 14+ memvalidasi tipe FGS/permission dan membatasi start dari background; microphone FGS tidak boleh dimulai dari BOOT_COMPLETED. Jangan menambahkan FGS otomatis. Uji apakah Recitation Activity yang terlihat cukup; jika perlu FGS, buat ADR dan verifikasi service type, start timing, notification, permission, dan Play policy.

## 6. GitHub Actions dan artifact

- https://docs.github.com/en/actions/concepts/workflows-and-actions/workflow-artifacts
- https://github.com/actions/upload-artifact
- https://github.com/actions/download-artifact
- https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches

CI harus menjalankan PR checks dan menghasilkan QA APK hanya setelah build/test wajib berhasil. Upload APK/test reports; catat commit SHA, workflow run, artifact ID/URL, versi APK, SHA-256. Artifact memerlukan akses repo dan punya retention. Gunakan workflow permissions minimal dan pin Actions ke versi/commit yang direview. Require PR review/status checks setelah repository rules benar-benar disetel; jangan klaim aktif sebelum diverifikasi.

## 7. AI coding references

- https://developers.openai.com/cookbook/examples/gpt-5/codex_prompting_guide (Using agents.md section)
- https://github.com/openai/codex/blob/main/codex-rs/protocol/src/prompts/base_instructions/default.md
- https://github.github.com/spec-kit/
- https://github.github.com/spec-kit/quickstart

Aturan jangka panjang ada di AGENTS.md; feature specs/plans/tasks mengatur lingkup task. Jangan menaruh seluruh spesifikasi produk di AGENTS.md.

## Evidence status
DOCUMENTED = upstream menyatakan; POC REQUIRED = butuh eksperimen; DEVICE VERIFIED = diamati pada device fisik dengan model/OS/build/steps; POLICY REVIEW REQUIRED = peninjauan policy belum selesai; NOT SUPPORTED = tidak disediakan API/desain. Jangan ubah DOCUMENTED menjadi DEVICE VERIFIED tanpa test report.


## 5. Android project foundation toolchain — reviewed 17 December 2026

This section records the research supporting the Phase 3 proposal. It does not mean a Quran First Gradle project has been created, synced, built, or device-tested.

### Owner-approved Phase 3 baseline for compatibility smoke test

| Component | Proposed version/value | Evidence | Status |
|---|---|---|---|
| Android Studio | Rabbit 3 stable or later stable with compatible AGP | Current compatibility page lists Rabbit 3 (2026.2.3) for AGP 7.1–9.5 | DOCUMENTED; local IDE not checked |
| Android Gradle Plugin | 8.13.2 | AGP 8.13 compatibility: Gradle 8.13, JDK 17, max API 36.1; 8.13.2 includes R8 Kotlin 2.3 support | OWNER-APPROVED FOR SMOKE TEST; NOT VERIFIED |
| Gradle Wrapper | 8.13 | Minimum/default for AGP 8.13 | OWNER-APPROVED FOR SMOKE TEST; wrapper not present |
| Kotlin Gradle Plugin | 2.3.10 | Kotlin compatibility table covers Gradle 7.6.3–9.0 and AGP 8.2.2–9.0, which includes proposed Gradle 8.13 / AGP 8.13.2 | OWNER-APPROVED FOR SMOKE TEST; NOT VERIFIED |
| Kotlin Compose compiler plugin | 2.3.10 | Kotlin's Compose compiler Gradle plugin should align to the Kotlin version; actual sync/build is required | OWNER-APPROVED FOR SMOKE TEST; NOT VERIFIED |
| JDK | 17 | AGP 8.13 requires/defaults JDK 17 | DOCUMENTED |
| compileSdk | 36 | AGP 8.13 supports up to API 36.1; Tilawa v2.4.0 example uses compileSdk 36 | OWNER-APPROVED PHASE 3 BASELINE; build required |
| targetSdk | 36 | Google Play policy page says new apps and updates must target API 36+ from 31 Aug 2026 | OWNER-APPROVED CURRENT BASELINE; policy recheck before release |
| minSdk | 24 | Pinned Tilawa SDK v2.4.0 uses minSdk 24 due to ONNX Runtime Android floor | POC-ONLY; device behavior not verified |

### Current stable versions and why the approved first-test tuple is retained (rechecked 17 December 2026)

1. The pinned Tilawa Android SDK v2.4.0 library build and example are from the AGP 8.13 generation, use compileSdk 36, minSdk 24, and Java 17.
2. Official AGP 8.13 release notes specify Gradle 8.13 and JDK 17, and note that AGP 8.13.2 includes R8 support for Kotlin 2.3.
3. Kotlin's compatibility table lists KGP 2.3.10 as fully supported with Gradle 7.6.3–9.0 and AGP 8.2.2–9.0, which includes Gradle 8.13 and AGP 8.13.2.
4. Android Studio Rabbit 3 and AGP 9.5.0 are currently listed as Stable. Rabbit 3 supports AGP 7.1–9.5.
5. AGP 9.5.0 requires Gradle 9.6.0 and JDK 17. Kotlin 2.5.0 was released on 2 December 2026, but its fully-supported compatibility table currently lists AGP only through 9.4.1 (and Gradle 8.14–9.8.1). The exact AGP 9.5.0 + KGP 2.5.0 combination is therefore not documented as fully supported by the Kotlin table.
6. The owner-approved AGP 8.13.2 / Gradle 8.13 / KGP + Compose plugin 2.3.10 / JDK 17 candidate remains inside the published support ranges and is a conservative first smoke-test tuple. It is not the newest possible stack, and it is not VERIFIED until a clean build succeeds in the actual Quran First project.

### Actual smoke-test environment check (17 December 2026)

The available execution environment for this task was inspected, but it is not a configured Android development machine:

- Java present: OpenJDK 21.0.12.1. The approved build runtime requires JDK 17; JDK 17 is not installed in this environment.
- Gradle: no system `gradle` command is installed. The repository does not yet contain a Gradle Wrapper because the Android project has not been created.
- Android SDK: `ANDROID_HOME` and `ANDROID_SDK_ROOT` are unset; `adb`, `sdkmanager`, and `avdmanager` are unavailable.
- Android Studio: not installed/available in this environment.
- Network access from this execution environment cannot resolve the Gradle, Adoptium, or Android SDK download hosts, so the missing toolchain could not be provisioned here.

**Result: BLOCKED / NOT RUN.** No Gradle sync, Android assemble, unit test, lint, instrumented test, or emulator/device test was run. This is an environment limitation, not evidence that the approved version tuple fails or succeeds. The smoke test remains outstanding on a configured Android development environment.

### SDK semantics and distribution policy

- compileSdk exposes APIs at compile time; it does not define the oldest installable Android version.
- minSdk controls install eligibility; it does not prove feature compatibility on all models.
- targetSdk selects Android runtime behavior and is subject to Google Play submission policy.
- As of 17 Dec 2026, the official Play target API requirement states that new apps and updates must target Android 16 / API 36 or higher from 31 Aug 2026, with form-factor exceptions. Recheck the policy when preparing release.

API 24 / Android 7.0 remains a candidate only because of the Tilawa dependency floor. API 24/25 must later be tested for the complete POC. Do not claim device support from dependency metadata or compilation alone.

### Owner-approved architecture, build, and test direction

- Official Android architecture guidance recommends a layered architecture, a clear data/UI boundary, repository access to data sources, coroutines/flows, UDF, lifecycle-aware UI state collection, and Compose for new apps.
- Domain layer is recommended for larger apps/reused complex logic, not required by default for a small shell.
- Android recommends single-Activity apps and screen-level ViewModels where they add value.
- Keep one app module initially; use packages for logical separation and avoid empty abstractions (owner-approved).
- Use Gradle Kotlin DSL and a Version Catalog for pinned dependency/plugin versions.
- Pin the Gradle Wrapper distribution and validate its SHA-256 checksum; do not commit local.properties.
- Local JVM tests belong in src/test; device/emulator instrumented tests belong in src/androidTest; Compose UI tests use Compose semantics.
- Phase 3 shell should have no Accessibility, microphone, broad package visibility, notification listener, overlay, or foreground-service permissions (owner-approved least-privilege baseline).

### Primary sources

- AGP 8.13 release notes: https://developer.android.com/build/releases/agp-8-13-0-release-notes
- AGP 9.5.0 release notes and compatibility (current stable): https://developer.android.com/build/releases/agp-9-5-0-release-notes
- AGP API reference: https://developer.android.com/reference/tools/gradle-api
- Android Studio / AGP compatibility: https://developer.android.com/build/releases/about-agp
- Android Studio stable releases: https://developer.android.com/studio/releases
- Kotlin Gradle compatibility: https://kotlinlang.org/docs/gradle-configure-project.html
- Kotlin release history: https://kotlinlang.org/releases.html
- Kotlin Compose compiler plugin: https://kotlinlang.org/docs/compose-compiler-migration-guide.html
- Android build structure: https://developer.android.com/build/android-build-structure
- Android architecture recommendations: https://developer.android.com/topic/architecture/recommendations
- Compose UI testing: https://developer.android.com/develop/ui/compose/testing
- Android testing strategy: https://developer.android.com/training/testing/fundamentals/strategies
- Gradle build-tool security: https://docs.gradle.org/current/userguide/best_practices_security.html
- Gradle dependency verification: https://docs.gradle.org/current/userguide/dependency_verification.html
- Google Play target API requirement: https://developer.android.com/google/play/requirements/target-sdk
- Tilawa Android SDK v2.4.0 README: https://github.com/yazinsai/tilawa/blob/v2.4.0/packages/tilawa-android/README.md
- Tilawa Android library build v2.4.0: https://github.com/yazinsai/tilawa/blob/v2.4.0/packages/tilawa-android/tilawa/build.gradle.kts
- Tilawa Android example build v2.4.0: https://github.com/yazinsai/tilawa/blob/v2.4.0/packages/tilawa-android/example/build.gradle.kts


## 6. Phase 3 Android toolchain smoke and initial app validation — 17 December 2026 (historical attempts)

### Approved toolchain smoke result

**Status: VERIFIED by GitHub Actions smoke build.**

Workflow: https://github.com/fsoeltonicode/quran_first/actions/runs/50054654865  
Commit tested: `6dcde43061fffa5c5240a208fca894d95e2e6ff4`  
Runner: Ubuntu 24.04, Temurin JDK 17.0.21+2, Android SDK Platform 36.

The clean runner completed:
- JDK 17 setup.
- Android SDK packages setup (platform-tools, platforms;android-36, build-tools;35.0.0).
- Gradle Wrapper validation via gradle/actions `validate-wrappers: true`.
- `java -version` and `./gradlew --version`.
- `./gradlew -p tools/phase3-smoke :app:assembleDebug --no-daemon --stacktrace`.
- Explicit APK existence check for `tools/phase3-smoke/app/build/outputs/apk/debug/app-debug.apk`.

The exact tested version tuple:
| Component | Version |
|---|---|
| JDK | 17 (runner resolved Temurin 17.0.21+2) |
| AGP | 8.13.2 |
| Gradle Wrapper | 8.13 |
| Kotlin Gradle Plugin | 2.3.10 |
| Kotlin Compose compiler plugin | 2.3.10 |
| compileSdk / Android SDK | 36 |
| Compose BOM | 2026.04.01 |

### Compose BOM compatibility investigation

Two later BOM trains were rejected by actual AAR metadata checks under the owner-approved AGP8.13.2 / compileSdk36 baseline:
- BOM `2026.12.00` resolved Compose UI 1.13.1 / Material3 1.5.0, which reported a requirement for Android API37 and AGP9.1.0 or later.
- BOM `2026.09.00` resolved Compose 1.12.1, which also reported a requirement for API37 and AGP9.1.0 or later.

The April 2026 Compose stable release documents BOM `2026.04.01` and Compose 1.11.0. That is the BOM now pinned in the smoke fixture and application Version Catalog. The successful smoke run proves that the selected baseline builds together; it does not prove that any future Compose BOM can be substituted without repeating compatibility checks.

Sources:
- AGP 8.13 release notes: https://developer.android.com/build/releases/agp-8-13-0-release-notes
- Kotlin Gradle plugin compatibility: https://kotlinlang.org/docs/gradle-configure-project.html
- Gradle release checksum list: https://gradle.org/release-checksums/
- Compose April 2026 release notes: https://developer.android.com/blog/posts/what-s-new-in-the-jetpack-compose-april-26-release
- Compose August 2026 release notes: https://developer.android.com/blog/posts/what-s-new-in-the-jetpack-compose-august-26-release

### Android app initial validation

Workflow: https://github.com/fsoeltonicode/quran_first/actions/runs/50054797811  
Commit tested: `5ce1a5e812ec6f9cbe868a01bc2088144273ab64`.

Verified successful steps at snapshot time:
- `java -version`, `./gradlew --version`, `./gradlew projects`.
- `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --no-daemon --stacktrace`.

The emulator step `:app:connectedDebugAndroidTest` (Android API36, Google APIs, x86_64) was still running at snapshot time. Its result must be refreshed before marking instrumented tests complete or sharing the QA artifact.

### Manifest, dependencies, and privacy — source review

Source review of `app/src/main/AndroidManifest.xml` confirmed:
- One exported launcher MainActivity.
- No `<uses-permission>` declarations.
- No AccessibilityService, NotificationListenerService, foreground service, overlay, or broad package query declarations.

Pinned application dependencies are limited to Activity Compose, Compose UI/Material3/tooling/UI test, JUnit, AndroidX Test Runner/Ext JUnit and Espresso. No Tilawa, database, DataStore, DI framework, backend, analytics, or microphone dependency is included in this shell.

**Important limitation:** this section records source-manifest review only. The generated merged manifest must still be inspected before marking P3-AC07 VERIFIED. No physical HP has been tested; minSdk24 remains POC-only.


## 7. Phase 3 manifest audit and build-verified APK — 17 December 2026 (historical snapshot)

### Main app validation on the current PR commit

Workflow: https://github.com/fsoeltonicode/quran_first/actions/runs/50058251760  
Commit: `6a629f1a9c550cdc9051aac1cd071a90c3f0a480`.

Verified PASS:
- JDK17, Android SDK36, Gradle Wrapper checksum validation, and Gradle project configuration.
- `:app:assembleDebug`.
- `:app:testDebugUnitTest` — two tests.
- `:app:lintDebug`.
- Merged app manifest audit.
- APK SHA-256 generation and artifact upload.

### Merged manifest result

The first broad grep-based audit was deliberately rejected because it treated every `uses-permission` and receiver `android:permission` attribute as sensitive. Inspection of the actual merged manifest showed:
- AndroidX Core generates `com.agasmus.quranfirst.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, declared package-locally with `protectionLevel="signature"`. This is an app-scoped internal compatibility permission.
- AndroidX Profile Installer's exported receiver is restricted by `android.permission.DUMP`; this is a receiver access restriction, not an app `uses-permission` request.
- There are no microphone, overlay, accessibility, notification-listener, broad package-inventory, or app service declarations.
- There are no package visibility `<queries>` declarations.

The workflow now parses the merged XML structurally. Its allowlist accepts only the exact package-local AndroidX signature permission; other requested permissions, any service, or package visibility query fail the audit.

### APK QA artifact

- Workflow: https://github.com/fsoeltonicode/quran_first/actions/runs/50058251760
- Artifact ID: `17117599339`
- Artifact name: `quran-first-qa-b4f6e23905278e0d65f585a6c5af4123272df197`
- GitHub artifact ZIP SHA-256: `0fff0e95152a9a9dd14cd835360e701fd7f0760d6e8fc3c273bdaecd6923912b`
- APK SHA-256 (verified against the bundled checksum file): `b6e2817b1568e984a91d0415407547dab49f5949374a13c554ea581345575725`
- Artifact expiration: 31 December 2026.
- Artifact contains debug APK, SHA256SUMS, JVM unit-test HTML report, and lint HTML report.

This is a build-verified debug QA APK. The emulator instrumented UI test was still running when this evidence snapshot was written; manual physical-device test was not performed. No release signing is included and no production-feature behavior is claimed.


## 8. Phase 3 emulator UI test result — 17 December 2026 (historical run; superseded by Section 9)

**Status: PASS.** Latest full app validation: [GitHub Actions run #50062895423](https://github.com/fsoeltonicode/quran_first/actions/runs/50062895423), PR branch commit 51ede08a35a7f00f1e42c9fa35603f485919d4f0.

The first attempts failed before tests could execute because the hosted Linux runner did not expose a hardware CPU accelerator to the Android emulator. The emulator log stated: “Software CPU emulation (-accel off) is not supported”, followed by ADB reporting “emulator-5554 not found” and “Timeout waiting for emulator to boot”. This was a CI emulator provisioning failure, not an app test assertion failure.

The workflow was corrected to set ANDROID_I_WANT_MY_TCG=yes for the emulator step, which allows the Android emulator's TCG software CPU fallback, and the boot timeout was increased. On the successful run:

- Android 36 / Google APIs / x86_64 emulator booted successfully (runner reported boot completed in 717785 ms).
- :app:connectedDebugAndroidTest: **2 tests started; 2/2 completed; 0 skipped; 0 failed**.
- Gradle reported **BUILD SUCCESSFUL** for instrumented UI tests.
- Build, JVM unit tests, lint, merged manifest audit, checksum generation, APK upload, and instrumented-result upload all passed.
- Toolchain smoke check: [run #50062895460](https://github.com/fsoeltonicode/quran_first/actions/runs/50062895460) — SUCCESS.

Artifacts from the successful validation run:
- QA APK artifact ID: 17121511550.
- Instrumented test result artifact ID: 17123425860.

This verifies the two temporary Compose shell UI tests on the API36 emulator. It does **not** replace a manual physical handset test, prove API24/25 support, or validate future blocker/audio/Tilawa functionality.


## 9. Latest Phase 3 CI, artifact and lint reconciliation — 19 December 2026

**Repository/PR state:** [PR #4](https://github.com/fsoeltonicode/quran_first/pull/4) remains OPEN/DRAFT/NOT MERGED. Main branch remains at the PR base commit `40c139b9b5dc64f234d23f22aa66c47032312dab`. The verified implementation branch head before these documentation updates was `b82ea1e051b55a0beb5be06677583441bd8a46fe`.

### Latest CI evidence

- App validation: [run #50067775676](https://github.com/fsoeltonicode/quran_first/actions/runs/50067775676) — SUCCESS on the verified PR head.
- Toolchain smoke: [run #50067775663](https://github.com/fsoeltonicode/quran_first/actions/runs/50067775663) — SUCCESS.
- App job completed: JDK17 setup, Android SDK36, Wrapper validation, Gradle project configuration, `:app:assembleDebug`, `:app:testDebugUnitTest`, `:app:lintDebug`, merged-manifest audit, APK checksum/upload, `:app:connectedDebugAndroidTest`, and instrumented-result upload.
- JVM test report: 2 tests, 0 failures.
- Instrumented XML report: 2 tests, 0 failures, 0 errors, 0 skipped; tests were `welcomeScreenShowsExpectedContent` and `sampleInteractionUpdatesTheCounter` on Android 36 emulator.

### QA APK artifact — current verified build

- Workflow run: `50067775676`.
- APK artifact ID: `17122707448`.
- Artifact ZIP SHA-256: `47a54548fae12b4508833984db928e71bdda563e28f8169c324a4b3799abd01c`.
- APK SHA-256 independently recomputed from the downloaded artifact: `03d80ec3e4315edb017583e1872d29dbb58980028bba4780898097bc79e937ae`; it matches `SHA256SUMS.txt` inside the artifact.
- APK metadata read from the APK: package `com.agasmus.quranfirst`, versionName `0.1.0`, versionCode `1`, minSdk `24`, targetSdk `36`; debug package, not release-signed.
- Instrumented test result artifact ID: `17124991103`.
- Artifact expiry shown by GitHub: 31 December 2026; recheck availability before distributing later.

### Lint warning triage — 10 warnings in the latest QA run

| Count | Issue | Treatment / follow-up |
|---:|---|---|
| 1 | `OldTargetApi` | `targetSdk=36` is the owner-approved Phase 3 baseline. Recheck Play target requirements and Android behavior before release. |
| 2 | `AndroidGradlePluginVersion` | Lint reports newer Gradle 8.14.9 and AGP 9.5.3. Keep the tested AGP 8.13.2 / Gradle 8.13 tuple in this PR; assess upgrades as a separate compatibility task. |
| 2 | `GradleDependency` | Lint reports Activity Compose 1.13.1 and Compose BOM 2026.12.00 as newer. Keep the currently tested versions until a separate compatibility decision is made. |
| 3 | `NewerVersionAvailable` | Kotlin Android/Compose plugins 2.5.0 and Gradle License Report 3.1.6 are newer. The latter is an audit build plugin, not an APK runtime dependency; assess separately. |
| 1 | `DataExtractionRules` | Manifest sets `allowBackup=false`; lint notes this alone is deprecated for Android 12+ extraction behavior. Add explicit backup/data-extraction rules before storing meaningful local data or release. |
| 1 | `MissingApplicationIcon` | Temporary shell has no launcher icon. Add an approved launcher asset before baseline/production distribution; final visual identity remains OPEN. |

No lint errors were reported. The latest task passed with 10 warnings; do not call it zero-warning.

### What is not proven by these results

- No owner physical handset has been tested; Android 36 emulator is the only device evidence for this shell.
- API24/25 and OEM compatibility are not verified; minSdk 24 remains POC-only.
- Android Studio sync on a developer workstation and independent second-contributor local reproduction are NOT REQUIRED for the owner GitHub-only workflow; no local developer validation is claimed.
- App-classpath transitive dependency/license/vulnerability audit: PASS, see Section 10. Gradle/AGP/Kotlin build plugins/toolchain internals are outside that SBOM and are separately pinned/smoke-tested.
- The tests do not exercise blocker, app picker, Accessibility, overlay, target-app audio control, microphone, Tilawa, Quran validator, unlock or timer; none of those features is part of this shell.

### Follow-up before baseline/release

Resolve or explicitly accept `DataExtractionRules` behavior before storing meaningful local data; add a launcher icon after visual assets are approved; reassess targetSdk/toolchain versions at the release gate. Keep the owner-approved, tested versions pinned for this PR rather than making unrequested upgrades to silence lint warnings.

## 10. P3-06 dependency, license and vulnerability audit — 19 December 2026

**Scope:** Resolved Android app classpaths only: `releaseRuntimeClasspath`, `debugUnitTestRuntimeClasspath`, and `debugAndroidTestRuntimeClasspath`. This is not a scan of Gradle/AGP/Kotlin build plugin internals, the GitHub runner image, or future product SDKs/models/assets.

**Evidence — latest PR audit on source SHA `3b99b3853e0d7cd8dc4313e377f130ce4cd109be`:**
- Dependency and License Audit PR run [#50485620560](https://github.com/fsoeltonicode/quran_first/actions/runs/50485620560): **SUCCESS**.
- Push audit run [#50485613888](https://github.com/fsoeltonicode/quran_first/actions/runs/50485613888): **SUCCESS**.
- CycloneDX SBOM: 260 components; 136 non-test and 124 test-only components.
- License inventory CSV: 132 rows, zero blank license fields. SBOM component metadata: 259/260 have license metadata; the only metadata omission is the first-party `QuranFirst:app@unspecified` module, not a third-party library.
- Four components with non-primary license declarations are test-only: JUnit EPL-1.0; JNA/JNA Platform LGPL-2.1-only; and javax.annotation CDDL-1.0 OR GPL-2.0-with-classpath-exception. These are disclosed for technical/legal review; no such license component is in the app release runtime inventory.
- OSV Scanner with `fail-on-vuln=true`: 260 packages scanned, exit code 0, no matching vulnerability findings on the updated SBOM. Initial scan had 83 matches across 16 test-only packages (2 Critical, 37 High, 40 Medium, 2 Low, 2 Unknown). Guava, protobuf and Netty were updated only within configurations whose names contain `test`; release runtime was not forced to those versions.
- Test-only overrides: Guava `33.7.2-android`; protobuf `3.25.5`; Netty `4.1.137.Final`. Build/test CI must continue to verify those overrides.

**Artifacts:**
- SBOM and license reports: [artifact 17309191494](https://github.com/fsoeltonicode/quran_first/actions/runs/50485620560/artifacts/17309191494), ZIP digest `sha256:64ee52108a05800b14de1655d7f65ba3d04f161daf725015bbd82fc405117441`.
- OSV SARIF: [artifact 17308373311](https://github.com/fsoeltonicode/quran_first/actions/runs/50485620560/artifacts/17308373311).

**Interpretation and remaining boundary:** P3-06 is PASS for the current app classpaths. “No findings” means no matching advisories in the OSV data used for that run; it is not a warranty of zero security risk or a legal license opinion. Review the four test-only license declarations for CI/test-tool distribution policy. Re-run dependency/license/security checks whenever dependencies change and before release. Audit any future Tilawa/other SDK, Quran content/model, fonts, icons, images and other distributed assets. Gradle/AGP/Kotlin plugin graphs are not represented by this app SBOM; their currently selected versions are pinned and pass the separate toolchain smoke workflow.
