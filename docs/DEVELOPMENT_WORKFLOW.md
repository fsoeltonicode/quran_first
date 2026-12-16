# Development Workflow — Quran First

**Model kerja:** AI mengerjakan melalui GitHub; pemilik memasang dan menguji APK QA; feedback menentukan revisi.

## Peran
**AI:** audit repo; baca instruksi/spec; usulkan lingkup; coding dan test di branch; jalankan pemeriksaan; buka/update PR; sediakan APK bila build berhasil; jelaskan tes yang butuh perangkat nyata.

**Pemilik:** menentukan keputusan OPEN; review PR/risiko/CI; download/install APK; test HP nyata; beri feedback; menyetujui merge.

## Satu task pada satu waktu
Setiap task memiliki ID, requirement IDs, feature spec, non-goals, acceptance criteria, test plan, dan batas perubahan. Hindari task "buat seluruh aplikasi"; pecah menjadi perubahan kecil.

## Branch dan PR
- main adalah branch stabil yang disetujui pemilik.
- Setiap fitur/perbaikan memakai branch khusus.
- Jangan coding langsung di main.
- Semua perubahan diajukan lewat PR; AI tidak merge.
- PR kecil dan koheren.
- Repo kosong mungkin memerlukan bootstrap first commit sebelum branch ada; catat exception. Setelahnya kerja substantif menggunakan branch/PR.

Nama branch: docs/<topic>, feature/<name>, fix/<issue>, test/<scope>, build/<pipeline>.

## Urutan wajib
1. Read: instruksi, requirement, arsitektur, ADR, kode, test.
2. Baseline: cek branch/commit dan jalankan test awal bila ada.
3. Clarify: catat unknown; jangan mengarang.
4. Plan: file, desain, risiko, test, rollback.
5. Implement: perubahan terkecil yang memenuhi AC.
6. Test: unit/instrumented/lint/build; tambah regression tests.
7. Review: diff, API, permission, privacy, lifecycle, errors, scope.
8. Document: update spec/ADR/evidence jika perlu.
9. PR: ringkasan, test, risiko, langkah manual, artifact.
10. Owner validation: berikan APK dan langkah uji.
11. Revise: perbaiki feedback dan rerun CI.
12. Approve/merge: pemilik yang memutuskan.

## CI dan APK
Fase CI/CD akan menyiapkan workflow PR, unit tests, Android lint, QA/debug build, instrumented test jika stabil/tersedia, serta upload APK dan test reports setelah build/test berhasil. Nama artifact memuat commit pendek/build number. PR menunjuk artifact dan SHA-256.

APK adalah build penuh, bukan patch file fitur. Gunakan debug/QA signing; keystore tidak masuk repo. Application ID/signing identity harus konsisten agar update QA dapat dipasang. Debug APK bukan Play Store release. Catat build variant, version, commit SHA, workflow run, instruksi instalasi.

## Feedback dan revisi
Feedback menyebut artifact/commit, model HP, Android version, langkah, expected/actual, pass/fail/partial, screenshot/video/log yang aman. Klasifikasikan product mismatch, bug, OEM/platform, usability, atau environment issue. Usulkan perbaikan kecil plus regression test. Jangan mengubah requirement diam-diam untuk menyamarkan kegagalan.

## Laporan wajib
Goal/task ID; perubahan; file berubah; commit/branch/PR; perintah yang dijalankan; PASS/FAIL/NOT RUN; APK/artifact/SHA-256 atau alasan tidak ada; manual check owner; risiko/keterbatasan; rekomendasi berikutnya.

Jangan menjanjikan kerja background atau APK yang belum benar-benar dibuat oleh workflow.
