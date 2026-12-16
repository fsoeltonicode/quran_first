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

## Release candidate
Selain gate di atas: Accessibility policy/declaration; permission/disclosure/privacy; dependency/model licenses; supported device/OS; audio/mic lifecycle; crash/stability/battery/performance; signing release terpisah; release APK/AAB berasal dari commit reviewed/tagged.

## Label evidence
PASS = dijalankan/lulus; FAIL = dijalankan/gagal; NOT RUN = tidak dijalankan; BLOCKED = prasyarat tidak ada; DEVICE VERIFIED = diuji pada HP nyata dengan langkah; POLICY REVIEW REQUIRED = review policy belum selesai. Jangan samakan "diperkirakan berfungsi" dengan verified.
