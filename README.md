# Quran First

Quran First adalah aplikasi Android untuk membantu pengguna mendahulukan tilawah sebelum membuka aplikasi media sosial atau hiburan yang dipilih sendiri.

## Mulai dari sini
1. Baca **AGENTS.md** sebelum mengubah apa pun.
2. Baca **docs/AI_HANDOFF.md** untuk mengetahui posisi terakhir proyek, keputusan pemilik, pekerjaan berikutnya, dan seluruh checklist lintas fase.
3. Baca **docs/PROJECT_BRIEF.md** untuk memahami produk.
4. Baca **docs/DECISION_REGISTER.md** untuk membedakan keputusan yang disepakati, pilihan khusus POC, dan hal yang masih terbuka.
5. Baca **docs/ARCHITECTURE.md** dan **docs/REQUIREMENTS.md** sebelum mengerjakan fitur.
6. Ikuti **docs/DEVELOPMENT_WORKFLOW.md** dan **docs/QUALITY_GATES.md** untuk setiap perubahan.

## Dokumen inti
- AGENTS.md — aturan AI coding agent.
- docs/AI_HANDOFF.md — **panduan serah-terima AI dan tracker proyek**: status terakhir, riwayat kerja, keputusan owner, semua fase/checklist dengan penjelasan, dan task selanjutnya.
- docs/PROJECT_BRIEF.md — tujuan, pengguna, ruang lingkup, prinsip.
- docs/REQUIREMENTS.md — kebutuhan yang dapat diuji.
- docs/ARCHITECTURE.md — tanggung jawab komponen.
- docs/DECISION_REGISTER.md dan docs/ADR_LOG.md — keputusan, alasan, dan status.
- docs/TECHNICAL_EVIDENCE.md — sumber primer, versi, batasan, verifikasi.
- docs/PHASE_3_TECHNICAL_PROPOSAL.md — rekomendasi fondasi Android, matriks kompatibilitas, sumber, acceptance criteria, dan risiko.
- docs/PHASE_3_IMPLEMENTATION_PLAN.md — urutan kerja, owner gates, cakupan file, test plan, dan completion report.
- docs/PRODUCT_RESEARCH_AUDIT.md — audit keputusan produk/teknis berbasis riset dan gerbang POC.
- docs/DEVELOPMENT_WORKFLOW.md — branch, PR, CI, APK, feedback.
- docs/QUALITY_GATES.md dan docs/TEST_STRATEGY.md — standar bukti dan test.
- docs/MANUAL_DEVICE_TEST_MATRIX.md — test perangkat fisik.
- docs/ROADMAP.md — urutan fase dan exit criteria.
- docs/TEMPLATES.md — template feature spec, implementation plan, ADR, bug.

## Status repository
Fondasi dokumentasi PR #1, tracker PR #2, serta proposal dan implementation plan Fase 3 PR #3 sudah merged ke `main`. Implementasi Android Fase 3 sedang dikerjakan pada branch `feat/android-project-foundation`; belum ada perubahan implementasi yang digabung ke `main`. Status build, tes, emulator, dan APK harus dibaca dari GitHub Actions run terbaru dan `docs/AI_HANDOFF.md`, bukan disimpulkan dari keberadaan source code saja.

## Model kerja dan QA — GitHub-only

Quran First dikembangkan melalui GitHub. **Pemilik tidak perlu memasang Android Studio, menjalankan Gradle, atau membangun APK di komputer lokal.** Perubahan source code dibuat pada branch melalui Pull Request; GitHub Actions menjalankan build dan pengujian; pemilik mengunduh APK QA untuk ditinjau pada HP Android.

### Alur utama

1. **Perubahan kode:** AI mengerjakan task pada branch terfokus dan mengajukan/memperbarui Pull Request. Branch `main` tidak diubah langsung.
2. **Build dan pengujian:** GitHub Actions menjalankan workflow validasi Android untuk commit/PR, termasuk build debug APK, unit test, lint, audit merged manifest, dan instrumented UI test emulator.
3. **Periksa hasil CI:** buka tab **Actions**, pilih workflow **Phase 3 Android App Validation**, lalu pilih run untuk commit/PR yang sedang direview. Gunakan run yang selesai dengan status **Success**; jangan memakai run yang masih berjalan atau gagal.
4. **Unduh APK dan laporan:** pada halaman run yang berhasil, buka bagian **Artifacts**. Unduh artifact `quran-first-qa-<commit SHA>` untuk APK dan laporan build/unit test/lint. Unduh juga `quran-first-instrumented-results-<commit SHA>` untuk laporan UI test emulator.
5. **Cocokkan identitas build:** pastikan commit SHA pada run sama dengan commit yang disebut di PR/laporan. Ekstrak ZIP APK dan cocokkan nilai di `SHA256SUMS.txt` dengan checksum yang disampaikan pada laporan QA.
6. **Review pada HP:** pasang `app-debug.apk`, buka aplikasi, dan coba skenario yang diminta pada task. APK ini adalah build debug/QA, bukan release untuk Play Store.
7. **Kirim feedback:** sebutkan artifact/commit, model HP, versi Android, langkah uji, hasil yang diharapkan dan aktual, serta screenshot/video/log yang aman bila diperlukan. AI memperbaiki melalui GitHub dan GitHub Actions menguji commit baru.
8. **Persetujuan:** pemilik meninjau PR dan menentukan kapan perubahan boleh digabung ke `main`. AI tidak melakukan merge tanpa persetujuan eksplisit.

> **Penting:** artifact APK diunggah sebelum langkah instrumented emulator test pada workflow. Karena itu, tunggu sampai seluruh run berstatus **Success** dan periksa artifact laporan instrumented test sebelum menganggap satu run lolos validasi otomatis. Uji emulator tidak menggantikan uji HP fisik oleh pemilik.

### Cara memberi laporan review

Gunakan format berikut saat menyampaikan hasil:

- **PR / commit / nama artifact:**
- **Model HP dan versi Android:**
- **Versi aplikasi / versionCode** (bila terlihat):
- **Langkah yang dilakukan:**
- **Hasil yang diharapkan:**
- **Hasil aktual:** PASS / FAIL / PARTIAL
- **Bukti:** screenshot/video/log yang aman (jangan sertakan data pribadi atau rahasia).

### Jalur kontributor teknis (opsional)

Perintah Gradle dan persyaratan Android Studio/JDK di bawah ini hanya untuk kontributor yang secara sukarela ingin melakukan pemeriksaan lokal. Jalur ini **bukan prasyarat bagi pemilik**, bukan acceptance criterion P3-07, dan tidak menggantikan CI GitHub Actions.

## Android developer setup opsional

### Catatan repository
- Gunakan Gradle Wrapper dari repository; jangan mengandalkan Gradle system-wide.
- Jangan commit `local.properties`, file konfigurasi mesin lokal, signing keystore, token, password, atau hasil build.
- Compose hanya dipakai untuk shell sementara. Desain visual final belum diputuskan.
- Shell Fase 3 tidak memerlukan AccessibilityService, overlay, microphone, Notification Listener, `QUERY_ALL_PACKAGES`, foreground service, Tilawa SDK, database, atau backend.
- minSdk 24 adalah batas kandidat POC, bukan jaminan bahwa semua fitur/HP Android 7.0+ kompatibel.

## Aturan perubahan
Perubahan dilakukan pada branch terfokus dan diajukan melalui pull request. Setiap PR melaporkan file yang berubah, perintah/test yang benar-benar dijalankan, keterbatasan, dan APK QA jika build berhasil. Penggabungan ke branch utama menunggu persetujuan pemilik.

## Keamanan
Repository ini publik. Jangan commit token, password, signing keystore, konfigurasi rahasia, data pribadi, rekaman audio, atau artefak build lokal. Rahasia CI disimpan di GitHub Actions Secrets/Variables, bukan source control.
