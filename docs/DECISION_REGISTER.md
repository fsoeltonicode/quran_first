# Decision Register — Quran First

Indeks status keputusan. Alasan, alternatif, konsekuensi, dan trigger peninjauan ada di docs/ADR_LOG.md.

## Status
- ACCEPTED: keputusan produk/arah disepakati.
- POC-ONLY: pilihan Technical POC, belum otomatis keputusan produksi.
- PROPOSED: usulan belum disetujui.
- OPEN: belum diputuskan; AI tidak boleh mengasumsikan.
- VERIFIED: dibuktikan melalui implementasi/test yang dapat dirujuk.
- SUPERSEDED: digantikan keputusan yang lebih baru.

## Keputusan
| ID | Keputusan | Status | Catatan |
|---|---|---|---|
| D-001 | Android sebagai platform awal. | ACCEPTED | Platform lain di luar MVP. |
| D-002 | Target pengguna umum/self-control. | ACCEPTED | Bukan parental/enterprise. |
| D-003 | Kotlin sebagai bahasa implementasi. | ACCEPTED | Pemilik menyetujui Kotlin; UI toolkit dan desain visual tetap keputusan terpisah. |
| D-004 | Tilawa v3 Full engine utama Technical POC. | POC-ONLY | Bukan klaim terbaik untuk semua metrik/device. |
| D-005 | SDK Android Tilawa 2.4.0 kandidat awal. | POC-ONLY | Upstream menyebut experimental; pin/audit API. |
| D-006 | Memorization mode; Pronunciation Mode OFF. | ACCEPTED FOR MVP | Bukan penilaian tajwid. |
| D-007 | Audio mono 16 kHz untuk POC. | POC-ONLY | Verifikasi mic/performa. |
| D-008 | AccessibilityService untuk deteksi target. | POC-ONLY | Policy/OEM reliability belum VERIFIED. |
| D-009 | Full-screen Accessibility Overlay sebagai gate. | POC-ONLY | Bukan system lock. |
| D-010 | Recitation Activity foreground selama tilawah. | ACCEPTED FLOW / POC REQUIRED | Overlay-to-Activity harus diuji. |
| D-011 | Audio dari app target harus berhenti sebelum mic tilawah aktif. | ACCEPTED PRODUCT REQUIREMENT | Penghentian aktual dan fallback belum terbukti; lihat ADR-0008. |
| D-012 | Audio Focus dari Recitation Activity yang foreground. | POC-ONLY | Android 12+ enforcement bersyarat; Android 15+ top app/eligible FGS rule. |
| D-021 | Dedicated media PAUSE sebagai lapisan kedua. | POC-ONLY | Tidak package-scoped; risiko mem-pause sesi yang salah. |
| D-022 | MediaController melalui NotificationListenerService. | OPEN / POC COMPARISON | Izin notifikasi sensitif; hanya sesi yang dipublikasikan dan dikontrol. |
| D-023 | Jika audio target belum terkonfirmasi berhenti, mic tetap OFF dan pengguna diminta manual stop + retry. | ACCEPTED SAFETY BEHAVIOR | Jangan anggap UI gate atau request grant sebagai bukti audio hening. |
| D-024 | Desain visual final belum ditentukan. | OPEN | POC boleh memakai UI sementara yang sederhana; jangan mengunci warna, aset, atau layout final. Toolkit Compose untuk shell sementara sudah ACCEPTED terpisah melalui D-032. |
| D-025 | minSdk API 24 (Android 7.0) sebagai batas minimum kandidat. | POC-ONLY | Tilawa Android 2.4.0 menetapkan minSdk 24 karena batas ONNX Runtime; wajib buktikan alur inti pada device API 24/25 sebelum final. |
| D-026 | POC teknis bertahap wajib sebelum implementasi penuh. | ACCEPTED | POC membuktikan blocker, audio, engine Full, validator, dan unlock; hasil harus punya test report dan batas dukungan yang jelas. |
| D-027 | Pemilihan aplikasi target memakai daftar rekomendasi dan pencarian aplikasi lain di HP. | ACCEPTED PRODUCT FLOW; IMPLEMENTATION POC REQUIRED | Contoh awal mencakup media sosial/video (TikTok, Instagram, Facebook, YouTube), game, dan streaming film/drama; pengguna dapat mencari serta menambahkan aplikasi terpasang lain. Visibilitas paket dan kebijakan Play harus diuji; jangan langsung meminta izin melihat semua aplikasi. |
| D-028 | Satu sesi tilawah yang berhasil membuka seluruh aplikasi target sekaligus. | ACCEPTED PRODUCT BEHAVIOR | Semua app yang dipilih pengguna dibuka selama satu jatah waktu bersama; bukan hanya app yang memicu gate. |
| D-029 | Timer bebas bersama mulai tepat saat tilawah berhasil selesai. | ACCEPTED PRODUCT BEHAVIOR | Waktu tetap berjalan walaupun pengguna belum membuka aplikasi target atau HP sedang tidak dipakai. |\n| D-030 | Pengaturan durasi memakai preset dan custom. | ACCEPTED PRODUCT BEHAVIOR | Preset awal 15, 30, 60, 120 menit; input custom dibatasi 1–30 menit. Batas ini merupakan keputusan awal dan dapat ditinjau setelah POC/feedback. |
| D-031 | Application ID dan namespace aplikasi. | ACCEPTED | Pemilik memilih `com.agasmus.quranfirst` pada 17 Desember 2026; gunakan persis untuk applicationId dan namespace, serta pertahankan setelah aplikasi diterbitkan. |
| D-032 | Jetpack Compose untuk tampilan sementara Phase 3. | ACCEPTED | Dipakai hanya untuk kerangka layar awal; bukan persetujuan warna, logo, navigasi final, atau desain visual produksi. |
| D-033 | Toolchain Android Phase 3. | ACCEPTED FOR SMOKE TEST; NOT VERIFIED | Uji AGP 8.13.2, Gradle 8.13, KGP/Compose plugin 2.3.10, JDK 17. Jangan klaim kompatibel sebelum clean sync/build berhasil. |
| D-034 | Fondasi satu modul app dengan pemisahan tanggung jawab. | ACCEPTED | Mulai dari satu modul aplikasi; pisahkan UI, data, aturan aplikasi, dan adapter Android sesuai kebutuhan tanpa membuat abstraksi kosong. |
| D-035 | Izin Android pada shell awal. | ACCEPTED SAFETY BASELINE | Shell tidak meminta izin sensitif/khusus; tiap izin ditambahkan hanya saat fitur membutuhkannya, dengan alasan, disclosure/consent, dan policy review yang sesuai. |
| D-036 | Baseline Android SDK Phase 3. | ACCEPTED WITH GATES | compileSdk 36 dan targetSdk 36 sebagai baseline saat ini; minSdk 24 hanya kandidat POC sampai API 24/25 dan alur inti diuji. Recheck target policy sebelum rilis. |
| D-037 | Dependency awal dibuat minimal. | ACCEPTED | Tidak memasukkan Tilawa, database, DataStore, atau framework DI ke shell kosong; tambahkan saat fitur terkait benar-benar memerlukan. |
| D-038 | Pengujian dan bukti pekerjaan Phase 3. | ACCEPTED WORKFLOW | Build, unit test, lint, instrumented smoke test, permission audit, dan uji perangkat wajib dilaporkan sesuai bukti aktual; NOT RUN bukan PASS. |
| D-013 | Jumlah ayat menggunakan input bebas dan pilihan cepat 3/5/10; default awal 3 ayat. | ACCEPTED PRODUCT BEHAVIOR | Pengguna dapat mengganti kapan saja; aplikasi mengingat pilihan terakhir. Batas min/maks input manual masih OPEN. Default 3 adalah rekomendasi berbasis riset perilaku dan perlu divalidasi lewat POC/usability test. |
| D-014 | Bacaan berurutan dari posisi terakhir sukses. | ACCEPTED | Edge case/passage lintas surah perlu spec. |
| D-015 | Ayah Completion Validator milik Quran First. | ACCEPTED DESIGN PRINCIPLE | Event posisi bukan completion. |
| D-016 | Core flow lokal tanpa akun/backend wajib. | ACCEPTED PRINCIPLE | Model/reference bisa perlu download awal. |
| D-017 | Telemetry Tilawa OFF eksplisit. | ACCEPTED | Perlu implementasi dan network test. |
| D-018 | User dapat mencabut izin/menonaktifkan/menghapus. | ACCEPTED | Tidak ada anti-disable/uninstall. |
| D-019 | Branch + PR + owner approval sebelum merge main. | ACCEPTED WORKFLOW | Tidak coding langsung di main. |
| D-020 | Tiap fitur punya test evidence dan APK QA bila build berhasil. | ACCEPTED WORKFLOW | APK ditautkan ke commit/run SHA. |

## OPEN — jangan diasumsikan
state/DI/persistence/navigation; desain visual final; cara teknis pencarian aplikasi lain dan kebutuhan Package Visibility/izin luas (POC/policy review); daftar final aplikasi rekomendasi; reboot/force-stop/time-change; interruption recovery; completion thresholds/self-correction; Audio Focus fallback UX; statistics/retention; kebutuhan RAM/perangkat minimum. minSdk API 24 masih POC-ONLY sampai lolos uji; lisensi SDK/model/reference/Quran assets; eligibility AccessibilityService untuk Play Store.

## Mengubah keputusan
Ajukan opsi, evidence, biaya migrasi, risiko, dan dampak pengguna. Buat ADR baru yang mengganti keputusan lama. Tandai keputusan lama SUPERSEDED. Persetujuan pemilik wajib untuk perubahan produk, permission, privasi, atau arsitektur lintas modul.


## Status keputusan Fase 3

Arah fondasi Fase 3 telah disetujui pemilik dan rencana telah digabung melalui PR #3. Compose hanya untuk shell sementara; satu modul app dengan pemisahan tanggung jawab; izin sensitif tidak diminta oleh shell kosong; dependency awal tetap minimal; dan rencana pengujian wajib dibuktikan. Toolchain AGP 8.13.2 / Gradle 8.13 / KGP + Compose plugin 2.3.10 / JDK 17 disetujui untuk smoke test, belum VERIFIED. compileSdk/targetSdk 36 menjadi baseline saat ini; minSdk 24 tetap POC-ONLY. Application ID/namespace `com.agasmus.quranfirst` sudah ACCEPTED. AGP 9.5.0 kini tercatat sebagai rilis stabil terbaru; kandidat AGP 8.13.2 / Gradle 8.13 / KGP 2.3.10 tetap dipakai untuk smoke test pertama karena kecocokan rentang dukungan resminya lebih jelas. Lihat TECHNICAL_EVIDENCE; jangan menaikkan versi tanpa review dan smoke test baru.
