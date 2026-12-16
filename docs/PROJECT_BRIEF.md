# Project Brief — Quran First

**Status:** Baseline produk untuk MVP | **Platform:** Android | **Tanggal:** 16 Desember 2026

## Ringkasan
Quran First membantu pengguna membangun kebiasaan membaca Al-Qur'an sebelum membuka aplikasi media sosial/hiburan yang dipilih sendiri. Saat aplikasi target dibuka, Quran First menampilkan full-screen recitation gate. Pengguna memulai sesi mikrofon secara sadar; engine pengenalan berjalan di perangkat. Setelah target ayat diterima oleh validator aplikasi, pengguna mendapat akses selama durasi yang dipilih.

Quran First adalah alat self-control untuk pengguna umum, bukan parental control, enterprise device management, atau pengunci OS yang tidak bisa dilewati.

## Masalah dan target
Masalah: membuka aplikasi hiburan secara otomatis dan scrolling tanpa keputusan yang disengaja. Target: pengguna Android umum yang ingin mengurangi scrolling tanpa sadar dan bersedia mengaktifkan izin yang diperlukan. Instalasi harus sederhana dan kendali HP tetap di tangan pengguna.

## Prinsip
1. Qur'an first, bukan punishment: UI mengajak, bukan mempermalukan.
2. User-controlled: pengguna memilih app, jumlah ayat, durasi dan bisa menonaktifkan perlindungan.
3. Privacy-first: audio diproses lokal; core flow tidak membutuhkan akun/backend.
4. Honest enforcement: gate adalah intervensi perilaku, bukan system lock absolut.
5. Small and dependable: fitur MVP sederhana dan diuji pada perangkat nyata.
6. No religious overclaim: AI melacak bacaan terhadap passage, bukan menetapkan validitas agama atau menggantikan guru/qari.

## Pengalaman inti
1. Install Quran First.
2. Pilih aplikasi yang ingin dibatasi.
3. Baca disclosure AccessibilityService dan beri persetujuan sebelum diarahkan ke Settings.
4. Atur jumlah ayat per sesi dan durasi akses.
5. Gunakan HP seperti biasa.
6. Saat app target dibuka, sistem mendeteksi package dan menampilkan gate.
7. Pengguna menekan Mulai Tilawah; Quran First Activity menjadi foreground.
8. Quran First meminta Audio Focus dan memulai mikrofon setelah permission/sesi siap.
9. Tilawa v3 Full mengikuti bacaan; validator Quran First menentukan completion.
10. Setelah target selesai, mikrofon dihentikan, Audio Focus dilepas, dan akses diberikan sesuai durasi.
11. Setelah akses berakhir, gate muncul lagi saat app target dibuka berikutnya.

Perilaku intersepsi, perpindahan Activity, Audio Focus, dan recovery harus dibuktikan di perangkat. Ini adalah target UX, bukan jaminan OS.

## Ruang lingkup MVP
**Termasuk:** Android; pemilihan app target; full-screen gate; tilawah langsung via mic; Tilawa v3 Full untuk Technical POC; jumlah ayat dan durasi dapat diatur; bacaan berurutan dari posisi terakhir yang berhasil; timed unlock; penyimpanan lokal minimum; test permission/audio/lifecycle/device.

**Tidak termasuk:** iOS/web/desktop; akun/cloud sync/backend wajib; parental/enterprise DPC/Device Owner/Profile Owner/root; anti-uninstall; penilaian tajwid komprehensif; screenshot atau baca isi postingan/pesan; fitur sosial/leaderboard kompleks.

## Ukuran nilai
Ukur gate-to-tilawah-start, target completion, unlock correctness, audio/mic usability, retensi, dan perubahan waktu penggunaan dalam uji terkontrol. Jangan klaim efektivitas sebelum ada data.

## Batas penting
- Android membatasi background activity launch, akses mikrofon, lifecycle service, dan overlay.
- AccessibilityService untuk app non-aksesibilitas memerlukan disclosure, consent, deklarasi Play Console dan review kebijakan; kelayakan Google Play belum disetujui.
- Audio Focus tidak menjamin semua app pihak ketiga berhenti bersuara.
- Upstream menandai Tilawa Android SDK experimental; integrasi tetap POC sampai stabilitas, lisensi, dan performa dibuktikan.
