# Development Workflow — Quran First

**Model kerja resmi:** GitHub-only development. AI mengerjakan source code melalui branch dan Pull Request di GitHub; GitHub Actions menjalankan build/test/audit serta menghasilkan artifacts; pemilik mengunduh dan meninjau APK QA pada HP Android. Pemilik tidak diwajibkan melakukan development, Gradle build, atau Android Studio sync secara lokal.

## Peran

**AI / implementer:** audit repository; baca instruksi/spec; rencanakan task; coding di branch; tambah/perbarui test; review diff; jalankan pemeriksaan melalui GitHub Actions; perbarui dokumentasi; siapkan link run, APK, laporan, dan checksum; tindak lanjuti feedback.

**Pemilik:** menentukan keputusan berstatus OPEN; meninjau scope, PR, risiko dan hasil CI; mengunduh APK QA; memasang/menguji APK pada HP nyata; memberikan feedback; menyetujui atau menolak merge.

**Batas penting:** pemilik tidak perlu memasang Android Studio, JDK, Android SDK, Gradle, atau menjalankan perintah build. Pengujian lokal oleh kontributor lain boleh dilakukan sebagai jalur tambahan, tetapi bukan prasyarat alur kerja resmi.

## Satu task pada satu waktu

Setiap task memiliki ID, requirement IDs, feature spec, non-goals, acceptance criteria, test plan, dan batas perubahan. Hindari task "buat seluruh aplikasi"; pecah menjadi perubahan kecil.

## Branch dan PR

- `main` adalah branch stabil yang disetujui pemilik.
- Setiap fitur/perbaikan memakai branch khusus.
- Jangan coding langsung di `main`.
- Semua perubahan diajukan lewat PR; AI tidak merge.
- PR harus menyebut tujuan, file yang berubah, acceptance criteria, test yang dijalankan, hasil/laporan, artifact (bila ada), commit SHA, risiko, dan batasan.
- Nama branch: `docs/<topic>`, `feature/<name>`, `fix/<issue>`, `test/<scope>`, `build/<pipeline>`.

## Urutan wajib

1. Read: instruksi, requirement, arsitektur, ADR, kode, test.
2. Baseline: cek branch/commit, status PR dan workflow run terkini.
3. Clarify: catat unknown; jangan mengarang.
4. Plan: file, desain, risiko, test, rollback.
5. Implement: perubahan terkecil yang memenuhi AC pada branch.
6. Test: jalankan pemeriksaan dengan GitHub Actions; jangan mengklaim hasil sebelum run selesai dan log/report diperiksa.
7. Review: diff, API, permission, privacy, lifecycle, errors, scope.
8. Document: update spec/ADR/evidence jika perlu.
9. PR: ringkasan, test, risiko, langkah uji, commit, artifact.
10. Owner validation: sediakan APK QA dan langkah uji pada HP nyata.
11. Revise: perbaiki feedback di branch dan rerun CI.
12. Approve/merge: pemilik yang memutuskan; AI tidak merge tanpa izin eksplisit.

## GitHub Actions, APK, dan laporan

- Workflow Android wajib menjalankan build debug, unit tests, lint, merged-manifest audit, dan instrumented UI tests emulator yang relevan.
- Workflow dependency audit menghasilkan SBOM/inventaris dependency, laporan lisensi, dan hasil vulnerability scan.
- Nama artifact harus mengandung commit SHA pendek atau identitas run agar dapat ditelusuri.
- Laporan harus menyebut workflow run URL, commit SHA penuh, build variant, application ID, versionName/versionCode, SHA-256 APK, dan hasil test.
- Pemilik mengunduh artifact dari **Actions → workflow run → Artifacts**. Gunakan run yang selesai dengan status **Success**; cocokkan commit SHA dan checksum sebelum memasang APK.
- APK debug/QA bukan APK/AAB release Play Store dan tidak boleh disebut production-ready.
- Pada workflow Android saat ini, APK dapat diunggah sebelum instrumented emulator test selesai. Jangan menyatakan run lolos penuh sampai seluruh job sukses dan laporan instrumented test tersedia.
- Uji emulator/CI tidak menggantikan uji fisik untuk perilaku perangkat/OEM, audio, mikrofon, AccessibilityService, atau overlay.

## Feedback dan revisi

Feedback menyebut artifact/commit, model HP, Android version, langkah, expected/actual, pass/fail/partial, screenshot/video/log yang aman. Klasifikasikan product mismatch, bug, OEM/platform, usability, atau environment issue. Usulkan perbaikan kecil plus regression test. Jangan mengubah requirement diam-diam untuk menyamarkan kegagalan.

## Laporan wajib

Goal/task ID; perubahan; file berubah; branch/PR; workflow run URL; commit SHA; test/build/lint/security/license status PASS/FAIL/NOT RUN; artifact dan SHA-256 jika ada; manual check owner; risiko/keterbatasan; rekomendasi berikutnya.

**Definisi selesai P3-07:** README dan panduan workflow menjelaskan proses GitHub-only; perubahan dokumentasi ikut tervalidasi melalui GitHub Actions; ada run sukses yang menghasilkan APK serta test reports dengan commit yang dapat dicocokkan. Android Studio sync lokal atau clean build oleh kontributor kedua tidak wajib untuk model kerja ini.
