# Architecture Baseline — Quran First

**Status:** Logical architecture. Kotlin ACCEPTED; UI toolkit dan desain visual tetap OPEN. Proposal Fase 3 merekomendasikan Compose hanya untuk shell sementara, menunggu persetujuan pemilik. Dokumen ini menetapkan tanggung jawab, bukan memaksakan framework UI, DI, database, atau pola tertentu.

## Baseline implementasi yang disetujui
- Bahasa: Kotlin.
- UI POC: layar sementara paling sederhana yang cukup untuk membuktikan alur; bukan desain final.
- UI toolkit (Compose/Views), tema, aset, dan layout final: belum diputuskan. Jetpack Compose diusulkan untuk shell sementara pada docs/PHASE_3_TECHNICAL_PROPOSAL.md; ini belum menjadi keputusan ACCEPTED dan tidak menyetujui desain visual final.
- Batas OS kandidat: minSdk API 24 (Android 7.0), POC-ONLY berdasarkan batas SDK Tilawa 2.4.0; belum VERIFIED.

## Komponen logis
1. **Settings & App Selection:** menampilkan daftar rekomendasi aplikasi dalam kategori media sosial/video, game, dan streaming film/drama; menyediakan pencarian aplikasi terpasang yang dibatasi oleh package visibility yang diizinkan; dan menyimpan package target, jumlah ayat (input bebas atau preset cepat), serta pilihan durasi secara lokal. Default awal jumlah ayat adalah 3; preset cepat 3/5/10; pilihan manual terakhir disimpan dan dipakai kembali. Batas input manual masih OPEN. Durasi menyediakan preset 15/30/60/120 menit dan input custom 1–30 menit; batas custom berlaku hanya pada input manual.
2. **App Detection:** AccessibilityService menerima event relevan dan mencocokkan package target.
3. **Gate Presentation:** menampilkan Full-Screen Accessibility Overlay.
4. **Recitation Activity:** Activity Quran First yang terlihat di foreground selama tilawah.
5. **Audio Pause Coordinator:** mengatur strategi pause audio dari target (Audio Focus + percobaan PAUSE/media-session yang aman), status hasil, dan instruksi manual bila belum terkonfirmasi.
6. **Recitation Audio Session:** Audio Focus Quran First, mic permission/capture, interruption, stop/release.
7. **Tilawa Adapter:** membungkus SDK/model/session/events/errors.
8. **Sequential Quran Cursor:** menentukan passage berikutnya.
9. **Ayah Completion Validator:** mengubah event engine menjadi progress/completion/uncertain/error.
10. **Unlock Manager:** saat validator menyatakan tilawah selesai, langsung membuat satu grant bersama untuk seluruh aplikasi target dengan waktu mulai dan waktu kedaluwarsa. Hitungan tetap berjalan saat app target belum dibuka atau HP idle; bukan grant terpisah untuk aplikasi pemicu saja.
11. **Local Persistence:** preferensi, cursor, unlock, statistik minimum.

## Alur runtime target
1. AccessibilityService menerima event window/foreground terkonfigurasi.
2. App Detection mencocokkan package dengan target.
3. Jika target dan tidak ada unlock, Gate ditampilkan.
4. Pengguna menekan Mulai Tilawah.
5. Interaksi itu membuka/menampilkan Recitation Activity; kemampuan Activity start dari overlay harus diuji terhadap background activity launch restrictions.
6. Activity yang terlihat meminta Audio Focus dengan strategi yang tidak mengizinkan ducking dan memeriksa hasilnya.
7. Audio Pause Coordinator membuat percobaan PAUSE yang aman untuk sesi media target bila dapat dicocokkan; hasil pause/state diperiksa.
8. Bila audio target belum terkonfirmasi berhenti, mic tetap OFF dan UI meminta pengguna mematikan audio secara manual lalu retry/konfirmasi.
9. Setelah audio berhenti, permission dan sesi siap, mic diaktifkan.
10. Tilawa Adapter membuat memorization session berdasarkan passage dari Cursor.
11. Validator memproses event dan menentukan progress/completion/uncertain/error.
12. Jika lengkap, mic dihentikan dan seluruh Audio Focus/resource sesi dilepas.
13. Unlock Manager memberi satu grant bersama kepada seluruh aplikasi target untuk durasi preset/custom yang dipilih dan tervalidasi.
14. Timer grant bersama sudah berjalan sejak tilawah dinyatakan selesai; gate ditutup dan pengguna dapat membuka aplikasi target mana pun tanpa tilawah tambahan selama grant masih berlaku.
15. Setelah durasi habis, gate kembali berlaku untuk seluruh aplikasi target pada pembukaan berikutnya, sekalipun pengguna belum pernah memakai jatah bebas tersebut.

## Batas tanggung jawab
- AccessibilityService mendeteksi event; bukan tempat menjalankan AI/audio processing.
- Gate tidak melakukan klik otomatis pada app target.
- Recitation Activity mengelola sesi terlihat.
- Audio Pause Coordinator hanya memakai API publik, tidak mematikan proses app lain, tidak melakukan global volume-zero, tidak merekam audio target, dan tidak menjeda sesi media yang tidak terkait bila identitas sesi tidak dapat dicocokkan.
- Recitation Audio Session meminta focus dari Activity yang terlihat; focus grant dan laporan pause bukan bukti universal bahwa semua speaker/perangkat sudah hening.
- Tilawa Adapter tidak memutuskan unlock.
- Engine bukan satu-satunya penentu completion; validator memutuskan dengan aturan eksplisit.
- Unlock Manager tidak menilai agama/tajwid.
- Tidak ada pengiriman audio/transkrip/posisi ke server.

## Data dan privasi
Daftar aplikasi: gunakan package visibility Android paling terbatas yang tetap dapat memenuhi fitur pencarian. Jangan menambahkan `QUERY_ALL_PACKAGES` tanpa POC teknis dan policy review terpisah. Daftar aplikasi terpasang/target adalah informasi sensitif; proses hanya seperlunya dan simpan pilihan lokal, tanpa upload/ads/analytics. Android 11/API 30+ menyaring hasil query secara default. Mulai dari daftar rekomendasi/package yang diketahui dan deklarasi paling sempit; jangan mengasumsikan QUERY_ALL_PACKAGES atau trik yang meniru visibilitas luas akan disetujui Google Play. Kelayakan app picker dengan pencarian arbitrer adalah gerbang policy review.

Rencana data lokal minimum: selected package, target jumlah ayat/durasi, cursor ayat terakhir selesai, status/waktu unlock, statistik minimum yang disetujui.

Audio hanya aktif selama sesi dimulai pengguna, diproses lokal, tidak disimpan setelah pemrosesan tanpa keputusan baru, dan tidak dikirim. Accessibility memakai package identity/event minimum; jangan membaca konten target app bila tidak perlu. Telemetry Tilawa OFF eksplisit. Model/reference mungkin perlu diunduh pertama kali lalu dicache.

## Failure/lifecycle
Rancang dan uji service dicabut, event berulang, overlay gagal, process death, Home/Back, Activity start ditolak, Audio Focus gagal/hilang, perintah PAUSE gagal/tidak tersedia, sesi media tidak cocok, suara sumber tetap ada, PiP tetap aktif, permission mic ditolak/dicabut, mic unavailable, model/inference error, sesi terputus, reboot/jam berubah, dan passage lintas surah.

Fail-safe: jangan unlock dari hasil tidak diketahui; perangkat tetap dapat digunakan dan pengguna dapat keluar/menonaktifkan perlindungan.

## Masih terbuka
Compose/Views (Compose diusulkan hanya untuk shell sementara, menunggu owner approval); pola state; DI; persistence; navigation; package/module layout; targetSdk (API 36 diusulkan, belum ACCEPTED); app picker/Package Visibility; mekanisme membuka Activity dari overlay; kebutuhan foreground service; verifikasi minSdk API 24 melalui POC; desain visual; process-death/reboot semantics.

Jangan pilih otomatis. Buat technical spike dan ADR untuk keputusan lintas modul.

## Gerbang arsitektur produksi
Freeze produksi setelah blocker POC, Play policy review, audio/microphone lifecycle, Tilawa evaluation, dan privacy/security review selesai.


## Phase 3 project foundation proposal

Proposal dan implementation plan Fase 3 tersedia di:
- docs/PHASE_3_TECHNICAL_PROPOSAL.md
- docs/PHASE_3_IMPLEMENTATION_PLAN.md

Usulan toolchain konservatif: AGP 8.13.2, Gradle 8.13, Kotlin Gradle Plugin/Compose compiler plugin 2.3.10, JDK 17, compileSdk 36, targetSdk 36, dan minSdk 24 sebagai kandidat POC-only. Kombinasi ini masih harus lulus smoke build sebelum diberi status VERIFIED. Application ID/namespace telah disetujui sebagai `com.agasmus.quranfirst`; penggunaan Compose untuk shell sementara juga telah disetujui. Desain visual final tetap terbuka. Fase 3 dimulai dengan satu modul app; jangan menambahkan engine Tilawa atau permission sensitif ke shell kosong.
