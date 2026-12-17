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

## Android developer setup

### Toolchain yang dipin
| Komponen | Versi |
|---|---|
| JDK | 17 |
| Android Gradle Plugin | 8.13.2 |
| Gradle Wrapper | 8.13 |
| Kotlin Gradle Plugin | 2.3.10 |
| Kotlin Compose compiler plugin | 2.3.10 |
| compileSdk | 36 |
| targetSdk | 36 |
| minSdk | 24 (kandidat POC; kompatibilitas perangkat belum boleh diasumsikan) |
| Compose BOM | 2026.04.01 |

Gunakan Android Studio stable yang mendukung AGP 8.13.2 dan pasang Android SDK Platform 36. Build pertama memerlukan akses internet untuk mengunduh Gradle dan dependency Maven. Jalankan Gradle dengan JDK 17.

### Windows PowerShell
Dari direktori utama repository:

```powershell
java -version
.\gradlew.bat --version
.\gradlew.bat projects
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

### macOS / Linux
Dari direktori utama repository:

```bash
java -version
./gradlew --version
./gradlew projects
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

Perintah `connectedDebugAndroidTest` memerlukan emulator Android atau perangkat fisik yang terhubung. Unit test JVM dan lint dapat dijalankan tanpa emulator.

### Memasang APK debug
Setelah `:app:assembleDebug` berhasil, file APK berada di:

- Windows: `app\build\outputs\apk\debug\app-debug.apk`
- macOS / Linux: `app/build/outputs/apk/debug/app-debug.apk`

Dengan perangkat/emulator terhubung dan USB debugging aktif:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

APK debug adalah build QA, bukan release yang ditandatangani untuk distribusi publik. Artifact APK debug akan tersedia setelah langkah upload selesai (sesudah build, unit test, lint, dan merged-manifest audit lulus). Instrumented UI test emulator berjalan sebagai gerbang terpisah sesudah upload; artifact build-verified bukan klaim bahwa seluruh UI test atau uji HP fisik sudah lulus. Cocokkan commit SHA dan SHA-256 sebelum memasang APK.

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
