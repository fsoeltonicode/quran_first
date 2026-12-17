# Quality Gates — Quran First

Status hijau tanpa bukti tidak cukup.

## Gate 0 — Task ready
- [ ] Task ID dan tujuan tunggal.
- [ ] Requirement IDs terkait.
- [ ] Kode/test baseline diperiksa.
- [ ] Scope/non-goals tertulis.
- [ ] Acceptance criteria dapat diuji.
- [ ] Unknown ditandai OPEN; keputusan blocker disetujui.
- [ ] API/library claims punya sumber dan versi.
- [ ] File, risiko, dan test diidentifikasi.

## Gate 0.25 — Phase 3 project foundation approval
- [x] PHASE_3_TECHNICAL_PROPOSAL.md and PHASE_3_IMPLEMENTATION_PLAN.md reviewed and accepted by owner on 17 Dec 2026.
- [x] Owner selected `com.agasmus.quranfirst`; implementation must use it consistently for applicationId and namespace.
- [x] Compose is accepted for the temporary shell only; final visual design remains OPEN.
- [ ] Run the compatibility smoke build for the owner-approved AGP/Gradle/Kotlin/JDK tuple; pin/mark VERIFIED only after a clean result.
- [x] API 24 remains POC-ONLY; compileSdk/targetSdk 36 are the approved current baseline, with target policy to be rechecked before release.
- [x] Phase 3 shell scope excludes Accessibility, overlay, microphone, broad package visibility, Notification Listener, Tilawa runtime, and blocker logic.

## Gate 0.5 — Minimum Android + technical POC
- [ ] minSdk kandidat bersumber dari dependency yang dipin; saat ini API 24 berdasarkan Tilawa Android 2.4.0 / ONNX Runtime Android.
- [ ] Build/install dan init Tilawa Full diuji pada API 24/25 (emulator untuk smoke test; HP nyata wajib untuk mic, audio, dan OEM behavior).
- [ ] App target detection, overlay, transisi ke Activity, mic permission/lifecycle, audio stop/fallback manual, completion validator, cursor, dan unlock masing-masing punya test ID.
- [ ] Recitation Full dipastikan melalui identitas model saat runtime; bukan asumsi dari konfigurasi.
- [ ] Bila salah satu fitur wajib gagal pada API 24/25 dan tidak ada fallback aman, minSdk dinaikkan ke batas paling rendah yang lulus dan ADR diperbarui.
- [ ] UI yang dipakai hanya UI sementara untuk POC; desain final tidak dianggap disetujui.
- [ ] Hasil POC memuat device/OS, command, hasil, log/screenshot yang aman, batas dukungan, dan keputusan lanjut/perbaiki.

## Gate 1 — Implementasi
- [ ] Perubahan sesuai scope.
- [ ] Tidak ada dependency/permission/schema/API/arsitektur baru tanpa persetujuan.
- [ ] Error dan lifecycle ditangani.
- [ ] Logic baru punya unit test bila dapat diuji.
- [ ] Platform behavior punya instrumented/manual test.
- [ ] Dampak privacy/permission ditinjau.
- [ ] Dokumentasi diperbarui.
- [ ] Diff bebas secrets, generated build, debug logs, perubahan tak relevan.

## Gate 2 — Automated verification
Jalankan yang tersedia/relevan: Gradle build, unit tests, Android lint/static analysis, instrumented/emulator tests, dependency/license/security checks. Laporkan command, exit status, ringkasan. Yang tidak ada tandai NOT RUN. Jangan tandai PASS.

## Gate 3 — QA APK readiness
- [ ] APK dibangun dari commit PR.
- [ ] APK terpasang di minimal satu test environment.
- [ ] Version/build metadata dicatat.
- [ ] Commit SHA/workflow run dicatat.
- [ ] APK SHA-256 dicatat.
- [ ] Test reports dilampirkan.
- [ ] Artifact link diverifikasi.
- [ ] Application ID/signing identity konsisten dengan update QA.
- [ ] Known limitations ditulis.

Hanya setelah gate ini APK boleh dinyatakan siap diuji pemilik.

## Gate 4 — Owner device validation
- [ ] Pemilik menguji artifact tepat.
- [ ] Model HP dan Android version dicatat.
- [ ] Manual tests lulus atau exception ditulis.
- [ ] Feedback ditangani/diterima sebagai known issue.
- [ ] Tidak ada blocker kritis/privacy/security issue.

AI tidak boleh mengklaim device verification tanpa bukti HP nyata.

## Gate 5 — Merge readiness
- [ ] Pemilik approve PR.
- [ ] Required CI checks lulus.
- [ ] PR conversations diselesaikan.
- [ ] Spec/ADR berubah bila perlu.
- [ ] Target main benar.
- [ ] AI tidak merge tanpa approval eksplisit.

## Batas klaim kompatibilitas
- minSdk hanya menentukan batas perangkat yang boleh memasang; bukan bukti semua fitur bekerja di setiap model HP.
- Klaim dukungan hanya boleh mencantumkan kombinasi Android/API dan model perangkat yang benar-benar diuji, beserta fitur yang lulus.
- Emulator/CI tidak menggantikan validasi fisik untuk audio, mikrofon, AccessibilityService, overlay, dan perilaku OEM.
- Jika pengujian belum mencakup merek/model tertentu, nyatakan sebagai belum diuji—bukan kompatibel.

## Release candidate
Selain gate di atas: Accessibility policy/declaration; permission/disclosure/privacy; dependency/model licenses; supported device/OS; audio/mic lifecycle; crash/stability/battery/performance; signing release terpisah; release APK/AAB berasal dari commit reviewed/tagged.

## Label evidence
PASS = dijalankan/lulus; FAIL = dijalankan/gagal; NOT RUN = tidak dijalankan; BLOCKED = prasyarat tidak ada; DEVICE VERIFIED = diuji pada HP nyata dengan langkah; POLICY REVIEW REQUIRED = review policy belum selesai. Jangan samakan "diperkirakan berfungsi" dengan verified.
