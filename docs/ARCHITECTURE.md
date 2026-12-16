# Architecture Baseline — Quran First

**Status:** Logical architecture; implementation choices intentionally open. Dokumen ini menetapkan tanggung jawab, bukan memaksakan framework UI, DI, database, atau pola tertentu.

## Komponen logis
1. **Settings & App Selection:** menyimpan package target, jumlah ayat, durasi.
2. **App Detection:** AccessibilityService menerima event relevan dan mencocokkan package target.
3. **Gate Presentation:** menampilkan Full-Screen Accessibility Overlay.
4. **Recitation Activity:** Activity Quran First yang terlihat di foreground selama tilawah.
5. **Audio Session:** Audio Focus, mic permission/capture, interruption, stop/release.
6. **Tilawa Adapter:** membungkus SDK/model/session/events/errors.
7. **Sequential Quran Cursor:** menentukan passage berikutnya.
8. **Ayah Completion Validator:** mengubah event engine menjadi progress/completion/uncertain/error.
9. **Unlock Manager:** menyimpan grant dan waktu kedaluwarsa.
10. **Local Persistence:** preferensi, cursor, unlock, statistik minimum.

## Alur runtime target
1. AccessibilityService menerima event window/foreground terkonfigurasi.
2. App Detection mencocokkan package dengan target.
3. Jika target dan tidak ada unlock, Gate ditampilkan.
4. Pengguna menekan Mulai Tilawah.
5. Interaksi itu membuka/menampilkan Recitation Activity; kemampuan Activity start dari overlay harus diuji terhadap background activity launch restrictions.
6. Activity yang terlihat meminta Audio Focus dan memeriksa hasilnya.
7. Setelah permission dan sesi siap, mic diaktifkan.
8. Tilawa Adapter membuat memorization session berdasarkan passage dari Cursor.
9. Validator memproses event dan menentukan progress/completion/uncertain/error.
10. Jika lengkap, mic dihentikan dan Audio Focus dilepas.
11. Unlock Manager menyimpan grant untuk durasi yang disetujui.
12. Gate ditutup dan pengguna kembali ke app tujuan.
13. Setelah grant expired, gate muncul pada pemicu berikutnya.

## Batas tanggung jawab
- AccessibilityService mendeteksi event; bukan tempat menjalankan AI/audio processing.
- Gate tidak melakukan klik otomatis pada app target.
- Recitation Activity mengelola sesi terlihat.
- Audio Session tidak menggunakan private API untuk memanipulasi audio app lain.
- Tilawa Adapter tidak memutuskan unlock.
- Engine bukan satu-satunya penentu completion; validator memutuskan dengan aturan eksplisit.
- Unlock Manager tidak menilai agama/tajwid.
- Tidak ada pengiriman audio/transkrip/posisi ke server.

## Data dan privasi
Rencana data lokal minimum: selected package, target jumlah ayat/durasi, cursor ayat terakhir selesai, status/waktu unlock, statistik minimum yang disetujui.

Audio hanya aktif selama sesi dimulai pengguna, diproses lokal, tidak disimpan setelah pemrosesan tanpa keputusan baru, dan tidak dikirim. Accessibility memakai package identity/event minimum; jangan membaca konten target app bila tidak perlu. Telemetry Tilawa OFF eksplisit. Model/reference mungkin perlu diunduh pertama kali lalu dicache.

## Failure/lifecycle
Rancang dan uji service dicabut, event berulang, overlay gagal, process death, Home/Back, Activity start ditolak, Audio Focus gagal/hilang, suara sumber tetap ada, permission mic ditolak/dicabut, mic unavailable, model/inference error, sesi terputus, reboot/jam berubah, dan passage lintas surah.

Fail-safe: jangan unlock dari hasil tidak diketahui; perangkat tetap dapat digunakan dan pengguna dapat keluar/menonaktifkan perlindungan.

## Masih terbuka
Compose/Views; MVVM/MVI; DI; persistence; navigation; package/module layout; app picker/Package Visibility; mekanisme membuka Activity dari overlay; kebutuhan foreground service; minSdk/targetSdk; process-death/reboot semantics.

Jangan pilih otomatis. Buat technical spike dan ADR untuk keputusan lintas modul.

## Gerbang arsitektur produksi
Freeze produksi setelah blocker POC, Play policy review, audio/microphone lifecycle, Tilawa evaluation, dan privacy/security review selesai.
