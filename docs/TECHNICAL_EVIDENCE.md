# Technical Evidence Register

**Terakhir ditinjau:** 16 Desember 2026. Link sumber bukan bukti fitur Quran First sudah dibangun atau lulus test.

## 1. Tilawa v3 — Android SDK

Sumber:
- Proyek: https://github.com/yazinsai/tilawa
- Android README: https://github.com/yazinsai/tilawa/blob/main/packages/tilawa-android/README.md
- Core changelog: https://github.com/yazinsai/tilawa/blob/main/packages/tilawa-core/CHANGELOG.md

SDK artifact yang didokumentasikan: dev.tilawa:tilawa-android:2.4.0. Upstream menyebut native Android SDK **Experimental**.

Poin yang terdokumentasi:
- Engine berjalan melalui QuickJS dan ONNX Runtime.
- minSdk SDK adalah 24.
- API mencakup Tilawa.create, startMemorization, session.events, session.listen, pushAudio, end/dispose.
- Input mono 16 kHz direkomendasikan; rate lain diproses melalui JS resampler yang dapat lebih lambat.
- RECORD_AUDIO perlu dideklarasikan/diminta aplikasi bila memakai microphone listener bawaan.
- Model dan Quran reference diunduh/dicache di noBackupFilesDir/tilawa; dokumentasi menyebut SHA-256 saat download.
- Quickstart memakai Lite 24.7 MB dan reference 8.5 MB secara default. Changelog v3 mencantumkan Full 68 MB dan Lite sekitar 25 MB. Quran First wajib memilih Full secara eksplisit dan memverifikasi model runtime; jangan menganggap default Full.
- Telemetry aktif secara default. README mendokumentasikan TilawaOptions(telemetry = false). Quran First harus mematikannya dan menguji tidak ada request telemetry.
- Event Flow menyediakan capability, position, checker. API/schema harus dicek pada versi yang dipin.
- Full adalah pilihan POC berorientasi kualitas, bukan jaminan unggul pada semua metrik/device.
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

## 2. Android AccessibilityService dan overlay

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

## 4. Android Audio Focus

- https://developer.android.com/media/optimize/audio-focus
- https://developer.android.com/reference/android/media/AudioManager

Android 12+ menerapkan fade-out pada skenario media/game tertentu bila app lain berhasil memperoleh focus dan kondisi terdokumentasi terpenuhi. Perilaku bergantung pada usage attributes, hasil request, OS, dan app sumber. App target Android 15/API 35+ tidak dapat meminta focus kecuali menjadi top app atau menjalankan foreground service yang memenuhi syarat. Audio Focus bukan perintah universal untuk mute aplikasi pihak ketiga.

Quran First meminta focus saat Activity tampak di foreground, memeriksa hasil/callback, dan release pada semua exit/error paths. Uji TikTok/Instagram. Bila suara tetap terdengar, gunakan manual-stop fallback. Jangan gunakan private API.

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
