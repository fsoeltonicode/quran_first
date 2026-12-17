# AI Handoff & Project Tracker — Quran First

> **Dokumen operasional utama untuk AI/kontributor berikutnya. Baca dokumen ini sebelum melanjutkan pekerjaan.**
>
> Dokumen ini mencatat posisi proyek yang terakhir diverifikasi, keputusan pemilik, seluruh tahapan, checklist beserta alasan/hasil yang diharapkan, dan urutan tindakan selanjutnya. Tujuannya agar pergantian AI tidak mengulang riset, mengubah keputusan yang sudah disepakati, atau mengklaim pekerjaan yang belum dilakukan.

**Snapshot terakhir diverifikasi:** 17 Desember 2026  
**Repository:** `fsoeltonicode/quran_first`  
**Branch utama:** `main`  
**Commit main (merge PR #3):** `40c139b9b5dc64f234d23f22aa66c47032312dab`  
**PR fondasi:** [#1 — merged](https://github.com/fsoeltonicode/quran_first/pull/1)  
**PR tracker administrasi:** [#2 — merged](https://github.com/fsoeltonicode/quran_first/pull/2)  
**PR dokumentasi Fase 3:** [#3 — merged](https://github.com/fsoeltonicode/quran_first/pull/3)  
**Branch dokumentasi Fase 3 (historis):** `docs/phase-3-project-foundation-plan`  
**Branch implementasi aktif:** `feat/android-project-foundation` — implementasi shell Android, Gradle Wrapper, test, workflow, dan README developer setup sudah ditambahkan; `main` tidak diubah.  
**Commit implementasi yang diuji:** `6a629f1a9c550cdc9051aac1cd071a90c3f0a480` pada branch `feat/android-project-foundation`.  
**Validasi toolchain:** PASS — [PR run #50058251772](https://github.com/fsoeltonicode/quran_first/actions/runs/50058251772).  
**Validasi aplikasi utama:** build debug, 2 unit test JVM, lint, merged manifest audit, SHA-256, dan upload APK PASS — [PR run #50058251760](https://github.com/fsoeltonicode/quran_first/actions/runs/50058251760). Instrumented UI test emulator Android 36 masih berjalan pada snapshot ini.  
**APK QA build-verified:** artifact `17117599339`, SHA-256 `b6e2817b1568e984a91d0415407547dab49f5949374a13c554ea581345575725`.  
**PR Fase 3:** [#4 — OPEN, DRAFT, NOT MERGED](https://github.com/fsoeltonicode/quran_first/pull/4). Branch `main` tidak diubah. Uji HP fisik belum dilakukan.

---

## 1. Mulai di sini — instruksi untuk AI berikutnya

Sebelum mengubah repository atau memberi saran teknis:

- [ ] Baca `AGENTS.md`. Dokumen itu berisi aturan wajib coding agent, keamanan, privasi, Git, dan standar klaim.
  - **Keterangan:** Aturan di dalamnya berlaku untuk seluruh repository. Jangan mengabaikan aturan hanya karena konteks percakapan sebelumnya tidak tersedia.
- [ ] Baca dokumen ini sampai bagian “Pekerjaan berikutnya”.
  - **Keterangan:** Gunakan status di bawah sebagai baseline, lalu periksa GitHub lagi. Snapshot bisa menjadi usang setelah ada commit/PR baru.
- [ ] Baca `README.md`, `docs/PROJECT_BRIEF.md`, `docs/DECISION_REGISTER.md`, dan ADR terkait sebelum merancang fitur.
  - **Keterangan:** README adalah indeks; Project Brief menjelaskan produk; Decision Register membedakan keputusan final dari eksperimen dan hal terbuka; ADR menjelaskan alasan serta konsekuensi.
- [ ] Periksa kondisi repository aktual: branch `main`, commit terbaru, PR aktif, file Android/Gradle, workflow, test, dan artifact.
  - **Keterangan:** Jangan mengandalkan tulisan status di dokumen tanpa memverifikasi keadaan GitHub saat mulai bekerja. Jangan menyatakan build, test, atau APK tersedia jika belum benar-benar ada.
- [ ] Lanjutkan dari task pertama yang berstatus **NEXT**, bukan mengulang Fase 1–2.
  - **Keterangan:** Audit awal dan dokumentasi sudah dikerjakan serta digabungkan melalui PR #1.
- [ ] Setelah menyelesaikan task, perbarui checklist, status, commit/PR, test, dan risiko di dokumen ini.
  - **Keterangan:** Dokumen ini adalah catatan hidup. Perubahan status harus didukung bukti, bukan perkiraan.

### Cara berbicara dan bekerja dengan pemilik proyek

- Pemilik bukan programmer. Jelaskan hasil, risiko, dan keputusan dengan bahasa Indonesia yang sederhana; boleh gunakan gaya percakapan “gue/lu” bila sesuai.
- Jangan menyuruh pemilik membaca kode, diff, log teknis, atau mengerjakan GitHub secara manual sebagai cara utama. AI yang bertugas harus memeriksa dan merangkum hasilnya.
- Pemilik meminta AI melakukan riset perilaku pengguna dan riset teknis sebelum memberi rekomendasi. Jangan melempar pertanyaan UX/teknis kecil kepada pemilik bila dapat dijawab melalui riset yang layak.
- Jangan menanyakan ulang keputusan yang sudah tercatat sebagai ACCEPTED. Tanyakan hanya keputusan penting yang memang membutuhkan persetujuan pemilik, misalnya perubahan tujuan produk, privasi/permission, biaya, atau identitas aplikasi.
- Jangan menjanjikan pekerjaan di belakang layar atau menyuruh pemilik menunggu hasil nanti. Kerjakan yang dapat diselesaikan dalam giliran saat ini dan laporkan keterbatasannya.
- Jangan menggabungkan PR ke `main` tanpa persetujuan eksplisit pemilik. Persetujuan pada isi dokumen atau rekomendasi **bukan** otomatis izin merge.

---

## 2. Posisi proyek terakhir yang benar-benar diketahui

### Yang sudah dilakukan

- [x] **Audit baseline repository.**
  - **Hasil:** Pada awal proyek repository belum memiliki implementasi Android. Status awal kode, build, test, CI, dan APK dicatat di fondasi dokumentasi.
- [x] **Menyusun fondasi dokumentasi dan keputusan.**
  - **Hasil:** PR #1 menambahkan/memperbarui 15 file dokumentasi, termasuk brief, aturan AI, requirements, architecture, decision register, ADR, technical evidence, research audit, roadmap, test strategy, quality gates, device matrix, dan workflow.
- [x] **Meninjau dan menyetujui PR #1.**
  - **Hasil:** Pemilik menyatakan setuju pada percakapan 16 Desember 2026.
- [x] **Menggabungkan PR #1 ke `main`.**
  - **Hasil terverifikasi:** GitHub mengonfirmasi `merged=true`, PR ditutup sebagai merged, metode squash, commit `092fbc4016ca550f8e0f535e8e27d689cdfce206`.
- [x] **Menggabungkan PR #2 (AI Handoff & Project Tracker) ke `main`.**
  - **Hasil terverifikasi:** PR #2 merged pada 16 Desember 2026; merge commit `8c10e12250c67a1fcc5a90a6693a955f6f74fa3d`.
- [x] **Mereview dan menggabungkan PR #3 (proposal dan implementation plan Fase 3).**
  - **Hasil terverifikasi:** Pemilik menyetujui rencana; PR #3 merged pada 17 Desember 2026 melalui squash, merge commit `40c139b9b5dc64f234d23f22aa66c47032312dab`.
- [x] **Membuat branch implementasi Fase 3.**
  - **Hasil terverifikasi:** `feat/android-project-foundation` dibuat dari `main` pada commit `40c139b9b5dc64f234d23f22aa66c47032312dab`. Branch ini belum berisi kode aplikasi; tidak ada perubahan langsung ke `main`.

### Yang belum dilakukan — jangan diklaim selesai

- [ ] Instrumented Compose UI test Android 36 belum selesai.
  - **Keterangan:** Dua instrumented test sudah dibuat; CI menjalankan `:app:connectedDebugAndroidTest` pada PR run #50058251760. Jangan tandai PASS sebelum langkah 11 selesai.
- [ ] Uji manual pada HP fisik pemilik belum dilakukan.
  - **Keterangan:** Emulator tidak membuktikan perilaku OEM/HP nyata. Pemilik perlu install APK dan memeriksa startup, background/return, relaunch, counter, dan tidak ada permission prompt tak terduga.
- [ ] PR #4 belum disetujui/di-merge.
  - **Keterangan:** PR #4 masih OPEN/DRAFT. Jangan merge tanpa persetujuan eksplisit pemilik.
- [ ] Belum ada implementasi fitur produk inti (blocker, app picker, audio, microphone, Tilawa, validator, unlock, timer).
  - **Keterangan:** Seluruh fitur itu berada pada fase POC/implementasi berikutnya; jangan masukkan diam-diam ke shell Fase 3.

**Yang sudah terbukti pada CI:**
- Smoke fixture Compose dibangun dan APK ditemukan: [PR run #50058251772](https://github.com/fsoeltonicode/quran_first/actions/runs/50058251772) — SUCCESS.
- Aplikasi utama menjalankan `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug` — SUCCESS, 2 unit test passed, pada [PR run #50058251760](https://github.com/fsoeltonicode/quran_first/actions/runs/50058251760).
- Audit merged manifest — SUCCESS. Satu-satunya requested permission adalah permission internal AndroidX package-local dengan protectionLevel `signature`; tidak ada service atau package visibility query.
- APK debug + reports terunggah sebagai artifact ID `17117599339`; SHA-256 APK `b6e2817b1568e984a91d0415407547dab49f5949374a13c554ea581345575725`.
- Instrumented emulator test masih IN PROGRESS pada snapshot ini.

**Kesimpulan posisi:** Shell Android Fase 3 dan build QA tersedia. Toolchain, build, unit test JVM, lint, manifest audit, dan artifact upload sudah PASS. Sisa gerbang otomatis adalah instrumented UI test; uji HP fisik dan persetujuan PR pemilik juga belum dilakukan.
---

## 3. Keputusan pemilik yang sudah disepakati — jangan ditanyakan ulang

### Produk dan platform

- [x] **Android saja untuk MVP; Kotlin untuk implementasi.**
  - **Keterangan:** Jangan membuat versi iOS, web, atau desktop pada tahap ini. Kotlin sudah disetujui. Bahasa pemrograman tidak sama dengan keputusan framework UI.
- [x] **Pengguna umum yang ingin mengendalikan kebiasaan membuka aplikasi hiburan.**
  - **Keterangan:** Ini bukan parental control, enterprise device management, atau perangkat yang dikelola administrator.
- [x] **Pengguna tetap memiliki kendali atas perangkat.**
  - **Keterangan:** Pengguna harus dapat keluar, mencabut izin, menonaktifkan perlindungan, dan menghapus aplikasi. Tidak boleh ada anti-uninstall, anti-disable, root, Device Owner/Profile Owner, atau teknik tersembunyi untuk mengambil alih perangkat.

### Pemilihan aplikasi target

- [x] **Gabungan daftar rekomendasi dan pencarian aplikasi terpasang.**
  - **Keterangan:** Daftar rekomendasi wajib mencakup kategori media sosial/video (contoh TikTok, Instagram, Facebook, YouTube), game, dan streaming film/drama. Pengguna dapat memilih/membatalkan rekomendasi serta menambahkan aplikasi lain melalui pencarian.
- [x] **Daftar target disimpan lokal.**
  - **Keterangan:** Jangan mengirim inventaris aplikasi atau pilihan target ke server, iklan, maupun analytics. Implementasi pencarian tetap harus menghormati package visibility Android dan kebijakan Google Play; keputusan produk ini bukan izin untuk meminta `QUERY_ALL_PACKAGES` secara otomatis.

### Tilawah, ayat, dan progres

- [x] **Default awal adalah 3 ayat; pilihan cepat 3, 5, dan 10; tersedia input manual.**
  - **Keterangan:** Simpan pilihan terakhir pengguna dan jangan reset setiap sesi. Default 3 adalah hipotesis onboarding yang dapat diubah, bukan jumlah yang terbukti paling efektif. Panjang ayat bervariasi sehingga jumlah ayat bukan jaminan durasi.
- [x] **Progres bacaan berurutan dari ayat terakhir yang berhasil diselesaikan.**
  - **Keterangan:** Sesi parsial tidak boleh melompati ayat. Event posisi dari engine tidak otomatis berarti satu ayat sudah selesai.
- [x] **Quran First memiliki Ayah Completion Validator sendiri.**
  - **Keterangan:** Engine memberikan sinyal/prediksi; validator aplikasi menentukan completion berdasarkan aturan yang eksplisit dan dapat diuji. Jangan mengklaim menilai kesahihan agama atau tajwid secara komprehensif.
- [x] **Tilawa v3 Full dipilih sebagai Technical POC utama.**
  - **Keterangan:** Ini pilihan eksperimen, bukan keputusan bahwa SDK paling baik atau siap produksi. SDK Android upstream ditandai experimental. Gunakan versi yang dipin, verifikasi runtime benar-benar Full, dan jangan diam-diam memakai Lite/auto-selection.
- [x] **Mode memorization; Pronunciation Mode OFF untuk MVP; input awal mono 16 kHz.**
  - **Keterangan:** Ikuti keputusan dan batas SDK di ADR/Technical Evidence. Ini bukan penilaian tajwid. Performa dan lifecycle harus diuji dengan data uji yang sah.
- [x] **Telemetry Tilawa harus OFF secara eksplisit; pemrosesan lokal.**
  - **Keterangan:** Jangan upload audio, transkrip, posisi ayat, atau identitas pengguna. Model/reference mungkin perlu download pertama kali dan harus diuji cache/offline.

### Gate, suara, dan jatah waktu

- [x] **Satu sesi tilawah yang berhasil membuka seluruh aplikasi target sekaligus.**
  - **Keterangan:** Tidak perlu mengulang tilawah untuk setiap aplikasi. Semua target memakai satu grant unlock bersama.
- [x] **Timer dimulai langsung ketika tilawah berhasil selesai.**
  - **Keterangan:** Timer terus berkurang meskipun pengguna belum membuka aplikasi target, sedang memakai aplikasi lain, layar mati, atau HP tidak digunakan. Setelah habis, semua target kembali terlindungi.
- [x] **Durasi gabungan preset + custom.**
  - **Keterangan:** Preset: 15, 30, 60, 120 menit. Input custom: 1–30 menit. Batas custom tidak menghapus preset 60/120 menit.
- [x] **Audio aplikasi target harus berhenti sebelum mikrofon tilawah aktif.**
  - **Keterangan:** Audio Focus bukan mute universal. Bila Quran First belum dapat memastikan audio berhenti, mic wajib tetap OFF dan UI meminta pengguna menghentikan audio secara manual lalu konfirmasi/retry. Jangan mengorbankan keselamatan privasi mikrofon demi membuka gate.
- [x] **Core flow lokal tanpa akun/backend wajib.**
  - **Keterangan:** Jangan menambah layanan cloud, login, analytics, atau sinkronisasi tanpa keputusan privasi baru.

### Aturan desain dan distribusi

- [x] **Desain visual belum diputuskan.**
  - **Keterangan:** UI POC boleh sederhana dan sementara. Jangan mengunci warna, aset, branding, layout final, atau menganggap screenshot POC sebagai desain final.
- [x] **Tidak mengklaim gate sebagai penguncian OS absolut.**
  - **Keterangan:** Intervensi berbasis AccessibilityService/overlay bisa memiliki batas OS, OEM, dan kebijakan. Jelaskan batas dukungan secara jujur.

---

## 4. Keputusan POC dan hal OPEN — jangan ubah menjadi keputusan produksi

| Topik | Status saat snapshot | Apa yang harus dilakukan |
|---|---|---|
| Tilawa Android SDK `2.4.0`, Tilawa v3 Full | POC-ONLY | Audit API dan dependency tepat pada tag versi; bukti runtime Full, telemetry OFF, cache/offline, stabilitas, lisensi, performa. |
| minSdk API 24 / Android 7.0 | POC-ONLY | Ini batas awal dependency, bukan jaminan kompatibilitas. Uji API 24 dan 25; naikkan minimum bila fitur inti tidak lulus dengan fallback aman. |
| AccessibilityService + overlay | POC-ONLY | Uji deteksi, reliability OEM, disclosure, consent, declaration/review Play; jangan mengklaim pasti disetujui. |
| Package visibility dan pencarian seluruh app | OPEN / policy gate | Mulai dari curated list dan `<queries>` paling terbatas. Teliti apakah pencarian arbitrer butuh cakupan lebih luas dan apakah dapat didistribusikan melalui Play. |
| Audio Focus / dedicated PAUSE / Notification Listener | POC comparison | Bandingkan opsi pada perangkat nyata. Notification Listener membawa izin sensitif; jangan menambahnya tanpa bukti kebutuhan dan review privasi/policy. |
| Compose atau Views | ACCEPTED: Compose hanya untuk shell sementara | Pemilik menyetujui Compose untuk layar awal. Desain visual final, tema, aset, dan layout produksi tetap OPEN. |
| Application ID / package name | ACCEPTED: `com.agasmus.quranfirst` | Dipilih pemilik pada 17 Desember 2026. Gunakan persis untuk applicationId dan namespace; jangan mengganti setelah publikasi. |
| targetSdk | ACCEPTED: API 36 untuk baseline saat ini | Per 17 Des 2026, Play mensyaratkan API 36+ untuk app baru/update; recheck sebelum release. Target API harus diperiksa ulang sebelum setiap release. |
| Toolchain Android Phase 3 | ACCEPTED FOR SMOKE TEST: AGP 8.13.2 / Gradle 8.13 / KGP + Compose plugin 2.3.10 / JDK 17 | Pemilik menyetujui kombinasi ini untuk diuji. Belum smoke-tested/VERIFIED. Pemeriksaan resmi 17 Desember 2026 menunjukkan AGP 9.5.0 sudah Stable, tetapi kandidat 8.13.2 tetap dipertahankan karena berada dalam rentang dukungan resmi KGP 2.3.10 dan cocok dengan generasi build SDK Tilawa v2.4.0; lihat TECHNICAL_EVIDENCE. |
| Batas min/max input ayat manual | OPEN | Ajukan rekomendasi berdasar UX dan batas data/engine; jangan menolak input sah tanpa definisi. |
| Aturan completion validator | OPEN / design required | Definisikan confidence, partial, missed/wrong/repeated words, koreksi diri, noise, timeout, dan retry; buat unit tests sebelum unlock nyata. |
| Passage lintas surah dan akhir mushaf | OPEN / design required | Tentukan sumber indeks Quran/reference yang tervalidasi dan berlisensi; uji batas surah dan akhir mushaf. |
| Arti “memorization mode” pada UX | OPEN | Pastikan apakah pengguna membaca teks yang tampil di Quran First, menggunakan mushaf fisik, atau menghafal. Jangan mengasumsikan tanpa uji dan spesifikasi. |
| Timer saat reboot, force-stop, perubahan jam | OPEN | Rancang strategi tahan perubahan wall clock dan process death; uji lifecycle sebelum produksi. |
| UI toolkit, UI final, navigation, state/DI, persistence | Sebagian ACCEPTED, sebagian OPEN | Compose diterima hanya untuk shell sementara; satu modul dan pendekatan manual sederhana diterima. Desain visual final, pilihan detail navigation/state, DI framework, dan persistence tetap mengikuti kebutuhan fitur. |
| Lisensi SDK/model/reference/aset Quran | RELEASE GATE | Audit lisensi tiap komponen yang dipakai; jangan menganggap lisensi model otomatis mencakup teks Quran/reference/audio/aset lain. |

---

## 5. Roadmap lengkap dan checklist dengan keterangan

Status yang digunakan:
- **DONE** — selesai dan ada bukti.
- **NEXT** — langkah aktif berikutnya.
- **PENDING** — belum dikerjakan, menunggu fase sebelumnya.
- **GATED** — tidak boleh lanjut sebelum prasyarat/gerbang tertentu lulus.
- **OPEN** — keputusan/eksperimen belum diselesaikan.

### Fase 1 — Baseline audit
**Status: DONE**

- [x] Periksa repository, branch, commit, struktur file, dan akses GitHub.
  - **Keterangan:** Audit awal memastikan kondisi repository sebelum implementasi agar AI tidak menganggap ada kode yang sebenarnya belum ada.
- [x] Catat kondisi awal build, test, CI, dan APK.
  - **Keterangan:** Kondisi awal tidak mempunyai proyek Android/Gradle, automated test, workflow, atau APK. Catatan ini mencegah klaim palsu bahwa fitur telah diuji.

### Fase 2 — Fondasi dokumentasi dan keputusan
**Status: DONE — PR #1 sudah merged ke `main`**

- [x] Buat Project Brief, Requirements, Architecture, Decision Register, ADR, Technical Evidence, dan Product Research Audit.
  - **Keterangan:** Semua keputusan produk, asumsi, risiko, bukti teknis, dan hal terbuka memiliki tempat rujukan.
- [x] Buat aturan AI, Development Workflow, Quality Gates, Test Strategy, Manual Device Test Matrix, Roadmap, dan Templates.
  - **Keterangan:** Ini mengatur bagaimana AI bekerja, menguji, melaporkan, membuat PR, menyediakan APK QA, dan mencatat feedback.
- [x] Review dan merge PR #1.
  - **Keterangan:** Merge terverifikasi pada 16 Desember 2026. Commit merge/squash: `092fbc4016ca550f8e0f535e8e27d689cdfce206`. Ini hanya merge dokumen, bukan aplikasi.

### Fase 3 — Android project foundation
**Status: IMPLEMENTED — build-verified APK QA tersedia; instrumented UI test masih berjalan**

- [x] Riset dan smoke test toolchain AGP 8.13.2, Gradle 8.13, KGP/Compose plugin 2.3.10, JDK 17.
  - **Bukti:** [PR run #50058251772](https://github.com/fsoeltonicode/quran_first/actions/runs/50058251772) SUCCESS pada commit `6a629f1a9c550cdc9051aac1cd071a90c3f0a480`, termasuk Wrapper validation, Gradle check, build Compose fixture, dan verifikasi APK smoke. Compose BOM `2026.04.01` cocok dengan compileSdk36/AGP8.13.2.
- [x] Buat proyek native Android Kotlin satu modul dengan Gradle Wrapper dan Version Catalog.
  - **Bukti:** `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, Wrapper Gradle8.13, dan satu modul `:app`.
- [x] Terapkan application ID/namespace `com.agasmus.quranfirst`, compileSdk36, targetSdk36, minSdk24 (POC-only), Java/Kotlin target17.
  - **Bukti:** `app/build.gradle.kts`. Dukungan API24/25 pada perangkat belum diverifikasi.
- [x] Buat MainActivity dan layar Compose sementara.
  - **Bukti:** `app/src/main/java/com/agasmus/quranfirst/MainActivity.kt`, layar sederhana dengan judul, keterangan, dan counter.
- [x] Jaga arsitektur shell tetap sederhana tanpa abstraksi yang belum diperlukan.
  - **Bukti:** Tidak ada ViewModel/DI/repository/database untuk state contoh yang hanya satu counter lokal.
- [x] Tambahkan dua unit test JVM dan dua instrumented Compose UI tests.
  - **Bukti:** `InteractionCounterTest.kt` dan `MainActivitySmokeTest.kt`. Unit tests PASS di [run #50058251760](https://github.com/fsoeltonicode/quran_first/actions/runs/50058251760); instrumented UI tests masih IN PROGRESS pada snapshot.
- [x] Tambahkan pemeriksaan lint dan audit merged manifest/dependency.
  - **Bukti:** `:app:lintDebug` PASS. Merged manifest audit PASS menggunakan parser XML. Izin internal AndroidX `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` diizinkan hanya karena package-local dan protectionLevel `signature`; tidak ada permission sensitif, service, atau package visibility query. Dependency dipin di Version Catalog.
- [x] Tambahkan dokumentasi developer setup.
  - **Bukti:** README memuat toolchain, kebutuhan SDK, perintah Windows PowerShell dan Unix/macOS, lokasi APK, adb install, dan batas minSdk.
- [x] Hasilkan dan unggah APK QA build-verified beserta SHA-256.
  - **Bukti:** Artifact ID `17117599339`, run #50058251760. APK SHA-256: `b6e2817b1568e984a91d0415407547dab49f5949374a13c554ea581345575725`. Artifact ZIP digest: `0fff0e95152a9a9dd14cd835360e701fd7f0760d6e8fc3c273bdaecd6923912b`.
- [ ] Selesaikan instrumented UI test Android 36.
  - **Keterangan:** Step `:app:connectedDebugAndroidTest` masih berjalan saat snapshot. Jika gagal karena runner/emulator, catat sebagai BLOCKED dan sertakan log; jangan samakan dengan unit test.
- [ ] Uji APK pada HP fisik pemilik dan catat model/versi Android/hasil.
  - **Keterangan:** Belum dilakukan; emulator/CI tidak menggantikan uji fisik.
- [ ] Review dan merge PR #4 hanya setelah pemilik menyetujui.
  - **Keterangan:** [PR #4](https://github.com/fsoeltonicode/quran_first/pull/4) masih OPEN/DRAFT; jangan merge tanpa persetujuan eksplisit owner.

**Batas scope:** Tidak ada AccessibilityService, overlay, microphone, Notification Listener, `QUERY_ALL_PACKAGES`, foreground service, Tilawa SDK, Quran logic, validator, unlock, backend, atau analytics.

### Fase 4 — CI/CD foundation
**Status: BASELINE CI/CD SUDAH ADA — perlu dipelihara dan diperluas sesuai kebutuhan fase berikutnya**

- [x] Buat GitHub Actions untuk build debug, unit test, lint, merged manifest audit, APK artifact, dan instrumented UI test.
  - **Keterangan:** Run #50058251760 membuktikan jalur build/unit/lint/manifest/artifact; instrumented test masih berjalan.
- [x] Publikasikan APK QA setelah build, unit test, lint, dan merged manifest audit sukses.
  - **Keterangan:** Artifact ID 17117599339 berasal dari commit yang diuji pada PR run #50058251760; instrumented UI test dilaporkan terpisah.
- [ ] Sertakan commit SHA, workflow run, version/build metadata, dan SHA-256 APK.
  - **Keterangan:** Ini memastikan APK yang diuji dapat ditelusuri ke source code yang tepat.
- [ ] Pastikan secret/signing key tidak masuk repository.
  - **Keterangan:** Simpan secret pada GitHub Actions Secrets/Variables hanya bila benar-benar diperlukan; jangan commit keystore/password/token.
- [ ] Uji workflow pada branch/PR dan perbaiki kegagalan yang nyata.
  - **Keterangan:** Workflow file yang ada tetapi belum pernah berjalan bukan CI yang terbukti berfungsi.

**Deliverable baseline:** Build/unit/lint/manifest workflow dan APK artifact terbukti berjalan; instrumented test dan uji perangkat tetap harus diselesaikan.

### Fase 5 — Baseline APK
**Status: PENDING — setelah Fase 3–4**

- [ ] Hasilkan baseline QA APK dari proyek shell.
  - **Keterangan:** APK ini hanya membuktikan instalasi dan startup, bukan blocker atau tilawah.
- [ ] Uji install, launch, close, relaunch, dan basic navigation pada emulator serta minimal satu HP fisik bila tersedia.
  - **Keterangan:** Catat merek/model, versi Android/API, dan semua hasil. Jangan menyebut “kompatibel semua Android”.
- [ ] Kirim APK dan instruksi uji sederhana kepada pemilik.
  - **Keterangan:** Pengguna cukup memasang dan memberi feedback yang mudah dipahami; AI mengurus build dan diagnosis.
- [ ] Rekam feedback dan buat perbaikan melalui branch/PR.
  - **Keterangan:** Jangan menggabungkan perubahan ke main tanpa persetujuan.

**Deliverable fase:** APK dasar yang dapat dipasang dan konfirmasi bahwa shell berjalan.

### Fase 6 — Blocker, app detection, dan app picker POC
**Status: GATED — risiko kebijakan/OS harus diperiksa sebelum implementasi penuh**

- [ ] Audit kebijakan Google Play terbaru untuk AccessibilityService pada aplikasi self-control non-disability.
  - **Keterangan:** Harus ada prominent disclosure dan affirmative consent serta deklarasi/review yang diperlukan. Jangan set `isAccessibilityTool=true`. Kelayakan Play tidak dijamin; siapkan alternatif distribusi/arsitektur jika tidak layak.
- [ ] Audit Android Package Visibility dan kebutuhan pencarian aplikasi terpasang.
  - **Keterangan:** Mulai dari daftar rekomendasi yang diketahui dan deklarasi `<queries>` paling sempit. Jangan langsung memakai `QUERY_ALL_PACKAGES`; dokumentasikan manfaat, privasi, dan kemungkinan penolakan Play.
- [ ] Buat POC daftar rekomendasi: media sosial/video, game, streaming film/drama.
  - **Keterangan:** Kategori game dan film/drama wajib ada karena sudah disetujui pemilik, bukan backlog opsional.
- [ ] Uji pencarian aplikasi yang dapat dilihat tanpa cakupan permission berlebihan.
  - **Keterangan:** Jika pencarian semua aplikasi tidak mungkin tanpa akses luas, jelaskan batasan dan rekomendasi ke pemilik sebelum mengubah komitmen privasi atau kebijakan produk.
- [ ] Uji AccessibilityService untuk mendeteksi package target dan menghindari event berulang.
  - **Keterangan:** Catat event-to-gate latency, duplicate event, dan perilaku saat service dimatikan/dicabut.
- [ ] Uji overlay, system navigation, dan transisi ke Recitation Activity.
  - **Keterangan:** Android membatasi background activity launch. Pastikan pengguna melakukan aksi sadar dan Home/Settings/emergency flow tetap dapat dipakai.
- [ ] Uji API 24/25 serta beberapa versi Android/OEM yang tersedia.
  - **Keterangan:** API 24 adalah kandidat dependency floor, bukan janji dukungan. Bila gagal, tentukan minimum paling rendah yang lulus dan catat melalui ADR.
- [ ] Susun disclosure dan consent yang jelas dalam bahasa pengguna.
  - **Keterangan:** Jelaskan kenapa Accessibility dibutuhkan, data apa yang diakses, dan bagaimana menonaktifkannya.

**Exit gate:** Ada jalur implementasi yang layak dari sisi Android dan kebijakan distribusi, serta device report yang dapat direproduksi. Jangan lanjut membangun blocker lengkap bila gerbang ini gagal.

### Fase 7 — Audio pause dan microphone POC
**Status: GATED — harus aman sebelum tilawah mic dijalankan**

- [ ] Uji Audio Focus dari Activity yang terlihat/foreground.
  - **Keterangan:** Catat request result dan callback. Audio Focus bukan bukti universal bahwa suara sumber telah berhenti.
- [ ] Bandingkan metode PAUSE yang aman untuk media target.
  - **Keterangan:** Jangan gunakan toggle yang dapat memulai playback. Jangan menjeda media lain yang tidak terkait. Notification Listener/MediaController hanya dipertimbangkan bila benar-benar diperlukan dan izin sensitifnya dibenarkan.
- [ ] Uji TikTok, Instagram, dan variasi pemutaran/PiP sesuai perangkat yang tersedia.
  - **Keterangan:** Catat app, versi app, Android/API, OEM, speaker/headset/Bluetooth, dan apakah suara masih terdengar.
- [ ] Implementasikan fallback manual stop + retry/confirmation.
  - **Keterangan:** Saat suara belum dapat dipastikan berhenti, mikrofon tidak boleh aktif. Ini requirement wajib, bukan sekadar kenyamanan UI.
- [ ] Uji izin mikrofon, lifecycle, interruption, call, focus loss, dan stop/dispose.
  - **Keterangan:** Mic hanya aktif selama sesi yang dimulai pengguna dan terlihat. Pastikan mic benar-benar berhenti saat sesi dibatalkan/selesai.
- [ ] Audit log, penyimpanan, dan network agar tidak ada rekaman/audio yang bocor.
  - **Keterangan:** Audio tidak disimpan atau dikirim ke server pada core flow.

**Exit gate:** Penghentian audio/fallback dan mic lifecycle aman pada kombinasi app/device/OS yang dicatat. Jangan mengklaim semua aplikasi dapat dihentikan.

### Fase 8 — Integrasi Tilawa v3 Full POC
**Status: GATED — gunakan versi pin, bukan latest**

- [ ] Integrasikan SDK `dev.tilawa:tilawa-android:2.4.0` sesuai tag/source yang diaudit.
  - **Keterangan:** Jangan mengandalkan README versi lain atau API yang tidak diverifikasi. SDK disebut experimental.
- [ ] Minta/konfigurasi Full tier secara eksplisit dan periksa model ID saat runtime.
  - **Keterangan:** Quickstart dapat memakai Lite sebagai default. Jangan menyamakan “SDK berhasil init” dengan “Full berhasil digunakan”.
- [ ] Set telemetry OFF secara eksplisit dan buktikan melalui konfigurasi/network test.
  - **Keterangan:** Jangan mengandalkan default SDK. Pastikan tidak ada pengiriman telemetry, audio, transcript, atau posisi ayat.
- [ ] Verifikasi model/reference version, checksum, license, storage, first download, cache, dan offline reload.
  - **Keterangan:** Download pertama mungkin perlu internet; sesi berikutnya harus diuji setelah cache tersedia. Catat ukuran dan kebutuhan ruang.
- [ ] Uji input mono 16 kHz, mic session lifecycle, inference latency, memory/CPU/thermal, dan error recovery.
  - **Keterangan:** Mulai dengan konfigurasi POC yang sudah dicatat; perubahan harus berdasarkan pengukuran.
- [ ] Uji ketahanan pengenalan pada noise/echo/kecepatan bicara dan variasi pengguna dengan consent.
  - **Keterangan:** Model memiliki batasan bahasa/riwayat evaluasi; jangan menganggap hasil uji terbatas berlaku untuk semua pembaca.

**Exit gate:** Full teridentifikasi runtime, telemetry OFF terbukti, model/cache/offline dan performa terdokumentasi, dan lisensi ditinjau.

### Fase 9 — Quran logic, validator, cursor, passage, dan unlock
**Status: PENDING — spesifikasi logic harus ditulis sebelum unlock produksi**

- [ ] Definisikan data passage dan sumber indeks Quran/reference berlisensi.
  - **Keterangan:** Ayat harus berurutan dan konsisten sampai batas surah/akhir mushaf. Simpan sumber dan versi.
- [ ] Definisikan aturan Ayah Completion Validator.
  - **Keterangan:** Buat aturan yang dapat diuji untuk ayat lengkap, parsial, salah/terlewat, kata berulang, koreksi diri, ketidakpastian, dan kondisi audio buruk. Jangan membuka akses dari event posisi saja.
- [ ] Implementasikan cursor yang hanya maju setelah ayat diterima validator.
  - **Keterangan:** Sesi dihentikan di tengah tidak boleh melompati ayat; sesi berikut berlanjut dari ayat terakhir yang sukses.
- [ ] Implementasikan passage builder termasuk lintas surah dan akhir mushaf.
  - **Keterangan:** Jangan mengasumsikan SDK bisa menerima passage lintas batas tanpa memeriksa API dan batasannya.
- [ ] Implementasikan validasi jumlah ayat: preset 3/5/10, manual input, default 3, ingat pilihan terakhir.
  - **Keterangan:** Batas min/max manual masih harus direkomendasikan dan diputuskan. Jangan mengubah default 3 tanpa persetujuan/ADR.
- [ ] Implementasikan Unlock Manager untuk satu grant seluruh aplikasi target.
  - **Keterangan:** Grant dimulai tepat ketika validator menyatakan sesi selesai dan berlaku bersama untuk semua aplikasi.
- [ ] Implementasikan preset durasi 15/30/60/120 dan custom 1–30 menit.
  - **Keterangan:** Validasi input custom tidak boleh menghapus pilihan preset 60/120 menit.
- [ ] Definisikan reboot, force-stop, process death, perubahan jam/timezone, dan pemulihan timer.
  - **Keterangan:** Timer harus terus berjalan saat idle. Buat strategi yang tidak mudah diperpanjang secara tidak sengaja oleh perubahan jam dan uji lifecycle sebelum dianggap siap produksi.
- [ ] Tambahkan unit test untuk semua batas/edge cases.
  - **Keterangan:** Sertakan timer expiry, idle time, shared unlock/expiry, partial recitation, repeated/missed events, boundary surah, dan invalid settings.

**Exit gate:** Aturan validator dan passage dapat dijelaskan, logic deterministic mempunyai unit tests, dan aturan pemulihan waktu disetujui/teruji.

### Fase 10 — Integrasi end-to-end
**Status: PENDING — setelah masing-masing POC lulus**

- [ ] Sambungkan app detection → gate → Recitation Activity → audio pause/fallback → mic → Tilawa → validator → cursor → shared unlock.
  - **Keterangan:** Setiap modul harus punya kontrak dan error state. Jangan menaruh seluruh logika di AccessibilityService.
- [ ] Pastikan satu sesi yang berhasil membuka semua aplikasi target.
  - **Keterangan:** Uji dengan app pemicu pertama dan app target lain; tidak boleh meminta tilawah kedua dalam jatah waktu yang sama.
- [ ] Pastikan timer mulai tepat setelah tilawah selesai dan terus berjalan saat idle.
  - **Keterangan:** Uji dengan sengaja tidak membuka aplikasi target setelah unlock.
- [ ] Pastikan semua target kembali terlindungi ketika grant bersama kedaluwarsa.
  - **Keterangan:** Uji seluruh aplikasi target, bukan hanya yang memicu gate pertama.
- [ ] Uji semua jalan keluar/error/interruption tanpa false unlock.
  - **Keterangan:** Home, Back, permission revoked, mic unavailable, model failure, Activity transition failure, dan process death tidak boleh memberi akses palsu.
- [ ] Buat APK QA end-to-end untuk pemilik.
  - **Keterangan:** Berikan langkah uji yang jelas dan minta feedback dari pengalaman nyata, bukan meminta pemilik membaca log.

### Fase 11 — Device QA, stabilitas, dan privasi
**Status: PENDING**

- [ ] Uji pada API 24/25 (jika kandidat minimum dipertahankan), API 26+, Android 11+, Android 12+, Android 15+, serta Android versi baru yang relevan.
  - **Keterangan:** Catat setiap model HP dan Android/API. Jangan mengklaim cakupan berdasarkan emulator saja.
- [ ] Cakup Samsung, Xiaomi/Redmi, OPPO/realme, Vivo, atau OEM yang tersedia.
  - **Keterangan:** Perilaku battery saver, Accessibility, overlay, dan lifecycle dapat berbeda antar OEM.
- [ ] Jalankan matrix audio, Bluetooth, PiP, notification, call, mic, permission, reboot, force-stop, dan battery saver.
  - **Keterangan:** Kumpulan pengujian terperinci berada di `docs/MANUAL_DEVICE_TEST_MATRIX.md`.
- [ ] Audit privacy/security: permission, network, local storage, logs, telemetry, crash reporting, dan data deletion.
  - **Keterangan:** Pastikan prinsip local-first tetap benar setelah semua SDK dan dependency diintegrasikan.
- [ ] Ukur performance, crash/stability, false completion/rejection, battery, thermal, dan latency.
  - **Keterangan:** Gunakan hasil pengukuran, bukan asumsi bahwa model “ringan” atau fitur “cepat”.
- [ ] Perbarui compatibility statement dan daftar known limitations.
  - **Keterangan:** Klaim dukungan harus sesuai perangkat/OS yang benar-benar diuji.

### Fase 12 — Release candidate
**Status: PENDING / RELEASE GATE**

- [ ] Review kelayakan Google Play dan seluruh deklarasi/consent Accessibility serta package visibility.
  - **Keterangan:** Jangan menganggap lulus POC lokal berarti app diterima Play Store.
- [ ] Review lisensi seluruh SDK, model, Quran reference/text, font, ikon, gambar, dan dependency.
  - **Keterangan:** Lisensi tiap aset berdiri sendiri; simpan attribution/notice yang diwajibkan.
- [ ] Review privacy policy, permission rationale, data safety, security, dan retention.
  - **Keterangan:** Pernyataan privasi harus cocok dengan perilaku aplikasi dan network audit.
- [ ] Konfigurasikan signing/release secrets dengan aman.
  - **Keterangan:** Private key tidak boleh masuk repository atau artifact publik tanpa kontrol.
- [ ] Jalankan regression test dan build release candidate yang dapat direproduksi.
  - **Keterangan:** Catat commit, version code/name, artifact hash, test report, dan batas kompatibilitas.
- [ ] Minta persetujuan pemilik untuk release candidate.
  - **Keterangan:** Approval diperlukan sebelum distribusi luas atau perubahan produk besar.

### Fase 13 — Rilis
**Status: PENDING**

- [ ] Siapkan paket distribusi sesuai kanal yang disetujui pemilik.
  - **Keterangan:** Play Store hanya bila kebijakan dan proses review benar-benar memungkinkan; jangan janjikan sebelum keputusan Google.
- [ ] Terbitkan release notes, known limitations, privacy disclosures, dan instruksi dukungan.
  - **Keterangan:** Pengguna harus mengetahui izin yang diperlukan, cara mematikan perlindungan, dan batas perangkat yang didukung.
- [ ] Simpan artifact release dan bukti commit/build.
  - **Keterangan:** Setiap versi harus bisa dilacak dan direproduksi.
- [ ] Buat rencana feedback, bug triage, dan pembaruan keamanan.
  - **Keterangan:** Rilis bukan akhir pemeliharaan.

---

## 6. Pekerjaan berikutnya — instruksi task aktif

**Task aktif: P3-01 — buktikan toolchain Android yang sudah disetujui, lalu lanjutkan shell minimal pada branch `feat/android-project-foundation`.** Rencana Fase 3 sudah disetujui dan PR #3 sudah merged; jangan mengulang review atau meminta persetujuan untuk keputusan yang sudah tercatat.

Urutan kerja:
1. Periksa lingkungan build yang benar-benar tersedia (JDK, Gradle/Wrapper, Android SDK, Android Studio bila ada). Jangan menyatakan toolchain lolos hanya dari tabel kompatibilitas.
2. Jalankan smoke test untuk AGP 8.13.2 / Gradle 8.13 / KGP + Compose plugin 2.3.10 / JDK 17. Catat command dan output aktual. Bila lingkungan tidak memiliki Android SDK/IDE yang diperlukan, tandai bagian terkait BLOCKED/NOT RUN; jangan mengganti hasil dengan asumsi.
3. Bila smoke test lulus, kunci konfigurasi minimal untuk satu modul `app` dengan applicationId dan namespace `com.agasmus.quranfirst`, compileSdk/targetSdk 36, serta minSdk 24 sebagai kandidat POC saja.
4. Buat layar Compose sementara yang sangat sederhana. Tidak ada desain visual final dan tidak ada fitur blocker/tilawah pada tahap ini.
5. Tambahkan unit test yang bermakna, instrumented launch smoke test, Compose UI test, dan pemeriksaan manifest/permission sesuai plan.
6. Tambahkan README developer setup dan catat versi serta hasil aktual di `docs/TECHNICAL_EVIDENCE.md`, `docs/TEST_STRATEGY.md`, `docs/ROADMAP.md`, dan dokumen ini.
7. Tinjau seluruh perubahan, lalu buat PR menuju `main`. Berhenti sebelum merge; persetujuan merge tetap milik pemilik.

**Hasil pemeriksaan lingkungan P3-01 pada 17 Desember 2026:** BLOCKED / NOT RUN. Runtime yang tersedia memakai Java 21 dan tidak menyediakan JDK 17, Gradle, Android SDK, atau Android Studio; host unduhan Gradle/JDK/SDK juga tidak dapat dijangkau. Rincian dicatat di `docs/TECHNICAL_EVIDENCE.md` dan `docs/PHASE_3_IMPLEMENTATION_PLAN.md`. Jangan mengklaim toolchain gagal atau lulus; ulangi smoke test saat tersedia lingkungan Android yang terkonfigurasi.

Jangan tambahkan AccessibilityService, overlay, microphone, Audio Focus, app picker, Tilawa runtime, Quran logic, unlock manager, database, DataStore, atau framework DI ke shell kosong. CI/CD penuh dan artifact APK QA mengikuti urutan Fase 4; jangan klaim APK tersedia bila belum dibuat dan diverifikasi.

**Hal yang belum boleh dianggap terbukti:** toolchain sebelum smoke build dan dukungan nyata API 24/25. Keputusan pemilik yang sudah tercatat: application ID `com.agasmus.quranfirst`, Compose untuk shell sementara, satu modul app, pembatasan izin, dependency minimal, dan kewajiban bukti pengujian. Desain visual final tetap OPEN.

**Jangan mulai blocker/AccessibilityService, audio pause, integrasi Tilawa, atau validator pada task shell pertama.** Ikuti urutan POC agar risiko paling mahal diketahui sebelum seluruh aplikasi dibangun.

---

## 7. Aturan alur kerja setiap fitur/PR

- [ ] Satu branch untuk satu fitur atau satu perbaikan yang terfokus.
  - **Keterangan:** Branch memudahkan review dan rollback; jangan menggabungkan banyak perubahan yang tidak berhubungan.
- [ ] Tulis task ID, requirement ID, scope, non-goals, acceptance criteria, risiko, dan rencana test sebelum implementasi.
  - **Keterangan:** Perubahan harus punya alasan dan definisi selesai yang bisa diperiksa.
- [ ] Periksa versi dokumentasi resmi/source tag sebelum menggunakan library/API.
  - **Keterangan:** Simpan URL, versi, tanggal cek, dan hasil di `docs/TECHNICAL_EVIDENCE.md`.
- [ ] Tambah atau perbarui automated test untuk logic yang dapat diuji.
  - **Keterangan:** UI/platform behavior yang tidak dapat diuji otomatis harus punya instrumented atau manual test.
- [ ] Jalankan semua pemeriksaan yang tersedia dan catat command serta hasil asli.
  - **Keterangan:** Yang tidak dijalankan harus ditulis NOT RUN; kegagalan harus ditulis FAIL/BLOCKED.
- [ ] Tinjau diff untuk scope, secrets, permission, privasi, data, dan regresi.
  - **Keterangan:** Jangan commit audio, data pribadi, token, password, keystore, build output, atau file sementara.
- [ ] Buat PR dengan penjelasan mudah dimengerti dan bukti.
  - **Keterangan:** Pemilik tidak diwajibkan membaca diff; AI harus menjelaskan apa yang berubah dan apa yang perlu dicoba.
- [ ] Lampirkan APK QA setiap fitur yang mengubah aplikasi apabila build berhasil.
  - **Keterangan:** APK harus cocok dengan commit PR dan disertai SHA-256, workflow run, versi, serta instruksi pemasangan/uji.
- [ ] Catat feedback pemilik, bug, keputusan baru, dan status checklist.
  - **Keterangan:** Feedback menjadi sumber kebenaran untuk revisi. Keputusan baru harus masuk Decision Register/ADR.
- [ ] Jangan merge tanpa persetujuan eksplisit.
  - **Keterangan:** Approval terhadap rekomendasi atau konten dokumen tidak boleh ditafsirkan sebagai perintah merge.

### Format wajib laporan setelah pekerjaan

Setiap laporan kemajuan/PR harus menyebut:

1. Apa yang selesai, apa yang belum, dan kenapa.
2. Branch, commit SHA, PR URL, dan status merge.
3. File yang berubah.
4. Command build/test/lint yang benar-benar dijalankan dan hasilnya.
5. APK QA link + SHA-256 + workflow run, bila berhasil dibuat.
6. Apa yang masih harus diuji pada HP fisik.
7. Risiko, batasan, dan keputusan pemilik yang benar-benar dibutuhkan.
8. Bagian mana dari dokumen ini yang diperbarui.

---

## 8. Dokumen rujukan berdasarkan kebutuhan

- `AGENTS.md` — aturan wajib AI/coding agent.
- `docs/PROJECT_BRIEF.md` — masalah, sasaran, pengalaman inti, scope MVP.
- `docs/REQUIREMENTS.md` — requirement dan acceptance criteria.
- `docs/DECISION_REGISTER.md` — keputusan accepted, POC-only, open.
- `docs/ADR_LOG.md` — alasan dan konsekuensi keputusan.
- `docs/ARCHITECTURE.md` — tanggung jawab komponen dan alur runtime.
- `docs/TECHNICAL_EVIDENCE.md` — dokumentasi teknis, versi, sumber, batasan.
- `docs/PRODUCT_RESEARCH_AUDIT.md` — riset perilaku, keputusan yang ditinjau, kekuatan/batas bukti.
- `docs/ROADMAP.md` — daftar fase dan exit criteria.
- `docs/QUALITY_GATES.md` — gerbang task, POC, implementasi, test, dan QA APK.
- `docs/TEST_STRATEGY.md` — test unit, instrumented, integrasi, dan skenario inti.
- `docs/MANUAL_DEVICE_TEST_MATRIX.md` — matriks HP/Android/OEM yang harus diuji.
- `docs/DEVELOPMENT_WORKFLOW.md` — branch, PR, CI/CD, APK, dan siklus feedback.
- `docs/TEMPLATES.md` — template spec, ADR, implementation plan, dan bug report.

---

## 9. Riwayat perubahan tracker

| Tanggal | Perubahan | Bukti |
|---|---|---|
| 16 Desember 2026 | Fondasi dokumentasi PR #1 digabungkan ke `main`. | Merge commit `092fbc4016ca550f8e0f535e8e27d689cdfce206`; [PR #1](https://github.com/fsoeltonicode/quran_first/pull/1). |
| 16 Desember 2026 | Dokumen AI Handoff & Project Tracker dibuat dan digabung. | [PR #2](https://github.com/fsoeltonicode/quran_first/pull/2), branch `docs/ai-handoff-project-tracker`; merged, commit `8c10e12250c67a1fcc5a90a6693a955f6f74fa3d`. |
| 17 Desember 2026 | Proposal dan implementation plan Fase 3 disetujui dan digabung ke `main`. | [PR #3](https://github.com/fsoeltonicode/quran_first/pull/3); merged, commit `40c139b9b5dc64f234d23f22aa66c47032312dab`. |
| 17 Desember 2026 | Branch implementasi Fase 3 dibuat dari `main`; task aktif beralih ke P3-01 toolchain smoke test. | `feat/android-project-foundation`, base `40c139b9b5dc64f234d23f22aa66c47032312dab`; belum ada source code aplikasi.
| 17 Desember 2026 | Catatan administrasi PR #2/#3 diselaraskan; keputusan Compose dikoreksi; riset toolchain diperbarui berdasarkan rilis stabil terbaru dan smoke test ditandai BLOCKED / NOT RUN karena runtime tidak memiliki JDK17/Gradle/Android SDK/Android Studio. | Commit branch implementasi `feat/android-project-foundation`; rincian sumber dan pemeriksaan lingkungan di `docs/TECHNICAL_EVIDENCE.md` serta `docs/PHASE_3_IMPLEMENTATION_PLAN.md`. |

**Aturan pemeliharaan:** Setiap kali PR di-merge, fase berubah, APK dibuat, uji perangkat dijalankan, atau keputusan owner berubah, update bagian status dan riwayat di dokumen ini. Jangan menghapus sejarah; tambahkan entri baru dan tandai keputusan lama SUPERSEDED bila diganti.


## 10. Snapshot implementasi Fase 3 — 17 Desember 2026 (pembaruan)

| Bukti | Status saat snapshot |
|---|---|
| Toolchain smoke JDK17 / AGP8.13.2 / Gradle8.13 / KGP2.3.10 / Compose2.3.10 | PASS — PR run #50058251772 |
| Wrapper validation dan checksum distribusi Gradle | PASS |
| `:app:assembleDebug` | PASS — PR run #50058251760 |
| `:app:testDebugUnitTest` | PASS — 2 tests |
| `:app:lintDebug` | PASS |
| Merged manifest audit | PASS — parser XML + allowlist permission AndroidX signature-only |
| APK QA + SHA-256 artifact | PASS — artifact ID `17117599339` |
| SHA-256 APK | `b6e2817b1568e984a91d0415407547dab49f5949374a13c554ea581345575725` |
| Instrumented UI test API36 | IN PROGRESS saat snapshot |
| Uji HP fisik | NOT RUN |
| PR Fase 3 | OPEN/DRAFT — [PR #4](https://github.com/fsoeltonicode/quran_first/pull/4), NOT MERGED |

Branch utama `main` tidak diubah. Implementasi berada di `feat/android-project-foundation`; merge tetap menunggu persetujuan eksplisit pemilik.

## Latest verification update — 17 December 2026 (supersedes earlier pending emulator snapshots)

**Current Phase 3 CI result: PASS.** The latest Android app validation is [GitHub Actions run #50062895423](https://github.com/fsoeltonicode/quran_first/actions/runs/50062895423), on PR branch commit 51ede08a35a7f00f1e42c9fa35603f485919d4f0.

- The original emulator failure was infrastructure-related: the hosted runner had no hardware CPU accelerator, so the Android emulator could not boot with acceleration disabled. It was not a failure in the app UI assertions.
- The workflow was updated with ANDROID_I_WANT_MY_TCG=yes to enable the emulator's software CPU fallback and a longer boot timeout.
- Android 36 emulator booted successfully (runner log: “Boot completed in 717785 ms”).
- :app:connectedDebugAndroidTest: PASS — 2 tests started, 2/2 completed, 0 skipped, 0 failed; Gradle reported BUILD SUCCESSFUL.
- The same run also passed build, JVM unit tests, lint, merged manifest audit, APK checksum and artifact upload.
- Toolchain smoke workflow also PASS: [run #50062895460](https://github.com/fsoeltonicode/quran_first/actions/runs/50062895460).
- QA APK artifact ID: 17121511550; instrumented test result artifact ID: 17123425860, from run #50062895423.

**Remaining owner/device gates:** physical Android handset test remains NOT RUN. PR #4 remains OPEN/DRAFT and is not merged; main remains unchanged. Do not merge without explicit owner approval. Phase 3 covers only the Android project shell, not the blocker/Tilawa/validator/timer product features.
