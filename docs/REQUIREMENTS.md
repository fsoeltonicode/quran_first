# Product Requirements — Quran First MVP

**Status:** Baseline untuk review pemilik. FR=functional; NFR=non-functional; AC=acceptance criteria.

## Functional requirements

| ID | Persyaratan | Acceptance criteria minimum | Status |
|---|---|---|---|
| FR-001 | Pengguna memilih app target. | Tambah/hapus app; pilihan lokal. | ACCEPTED |
| FR-002 | Atur jumlah ayat per sesi. | Default awal 3 ayat; pilihan cepat 3, 5, 10; pengguna dapat memasukkan jumlah sendiri. Pilihan terakhir disimpan dan digunakan pada sesi berikutnya; batas min/maks input manual masih OPEN. Default 3 adalah hipotesis usability, bukan angka optimum yang terbukti. | ACCEPTED PRODUCT BEHAVIOR; VALIDATION RULE OPEN |
| FR-003 | Atur durasi akses. | Pengguna dapat memilih preset 15, 30, 60, atau 120 menit, atau memasukkan durasi custom 1–30 menit. Batas custom tidak menghapus preset 60/120 menit. | ACCEPTED; INPUT VALIDATION REQUIRED |
| FR-004 | Deteksi app target foreground. | Package target memicu satu gate tanpa loop. | POC REQUIRED |
| FR-005 | Full-screen gate. | Menutup interaksi target pada skenario yang didukung. | POC REQUIRED |
| FR-006 | Sesi tilawah dimulai secara sadar. | Mic off sebelum aksi pengguna; status mic terlihat. | ACCEPTED |
| FR-007 | Quran First Activity foreground saat tilawah. | Activity terlihat sebelum meminta Audio Focus; alur sesuai batas Android 15+ dan lifecycle OS. | POC REQUIRED |
| FR-008 | Hentikan audio dari app target sebelum tilawah. | Saat gate dipicu oleh app yang sedang memutar media, Quran First mencoba menghentikan playback melalui strategi audio berlapis; hanya lanjut ke mic/tilawah setelah pause terkonfirmasi atau pengguna menghentikan audio secara manual dan mengonfirmasi. | POC REQUIRED |
| FR-009 | Engine tilawah lokal. | Tidak upload rekaman/teks/posisi ayat; telemetry OFF. | ACCEPTED; VERIFY |
| FR-010 | Tilawa v3 Full untuk POC. | Runtime membuktikan Full, bukan Lite/auto. | POC REQUIRED |
| FR-011 | Progres passage. | Position/checker events diproses; position bukan completion. | ACCEPTED |
| FR-012 | Validator completion. | Test ayat lengkap, parsial, terlewat, pengulangan, ketidakpastian. | DESIGN REQUIRED |
| FR-013 | Bacaan berurutan. | Sesi berikut dari ayat pertama yang belum selesai. | ACCEPTED |
| FR-014 | Passage lintas surah. | Urutan mushaf dijaga dan sesuai batasan SDK. | DESIGN REQUIRED |
| FR-015 | Unlock setelah target selesai. | Hanya completion valid membuka akses. | ACCEPTED; UX fallback OPEN |
| FR-016 | Unlock berdurasi. | Satu jatah waktu bersama mulai dihitung langsung saat tilawah berhasil selesai, tetap berkurang saat HP tidak dipakai, dan semua aplikasi target kembali terlindungi saat waktunya habis. Durasi dipilih melalui preset atau input custom. | ACCEPTED PRODUCT BEHAVIOR; RESTART RULE OPEN |
| FR-017 | Pemulihan ke app tujuan. | Mic stop, sesi ditutup, focus dilepas, gate hilang. | POC REQUIRED |
| FR-018 | Gate kembali setelah expiry. | Pembukaan berikutnya memicu gate. | POC REQUIRED |
| FR-019 | Pengguna dapat mematikan perlindungan. | Izin/layanan tetap dapat dicabut melalui Android. | ACCEPTED |
| FR-020 | Pengaturan/cursor bertahan. | State pulih sesuai recovery rules yang disetujui. | DESIGN REQUIRED |
| FR-021 | Pemilihan aplikasi target gabungan rekomendasi + pencarian. | Pengguna dapat mencentang rekomendasi kategori media sosial/video (contoh: TikTok, Instagram, Facebook, YouTube), game, dan streaming film/drama; mencari aplikasi lain yang terpasang; menambah/menghapus pilihan; dan menyimpan pilihan secara lokal. | ACCEPTED FLOW; POC REQUIRED |
| FR-022 | Satu sesi tilawah membuka semua aplikasi target. | Setelah satu sesi tilawah berhasil diverifikasi, seluruh aplikasi yang dipilih pengguna mendapat akses dalam satu periode unlock bersama, bukan hanya app yang memicu gate. Timer dimulai segera dengan durasi preset/custom yang dipilih. | ACCEPTED PRODUCT BEHAVIOR |

## Non-functional requirements

| ID | Persyaratan | Verifikasi |
|---|---|---|
| NFR-001 | Privasi lokal. | Audit permission, network calls, telemetry, log, storage. |
| NFR-002 | Least privilege. | Tiap API/permission sensitif punya alasan dan bukti kebutuhan. |
| NFR-003 | Responsivitas gate. | Ukur event-to-gate pada device; target angka ditetapkan setelah baseline. |
| NFR-004 | Stabilitas sesi. | Uji durasi, lifecycle, interruption, engine errors. |
| NFR-005 | Tidak memblokir sistem. | Home, Settings, emergency calling, permission dialogs tetap dapat digunakan. |
| NFR-006 | Testability. | Logic punya unit tests; platform behavior punya instrumented/manual tests. |
| NFR-007 | QA reproducible. | APK terkait commit SHA, workflow run, versi, SHA-256. |
| NFR-008 | Transparansi. | UI menjelaskan kapan mic aktif, data diproses, dan data tidak dikirim. |
| NFR-009 | Batas minimum OS harus serendah mungkin tanpa mengorbankan fitur inti. | Kandidat awal API 24 (Android 7.0) berdasarkan batas Tilawa SDK 2.4.0; wajib lulus POC seluruh alur inti pada API 24/25. Bila tidak, naikkan ke API paling rendah yang teruji lulus. | POC REQUIRED |
| NFR-010 | Privasi daftar aplikasi. | Daftar aplikasi terpasang dan pilihan target diproses seperlunya, disimpan lokal, tidak dikirim untuk iklan/analitik; package visibility meminta cakupan paling kecil yang layak. | ACCEPTED PRINCIPLE; VERIFY |

## Aturan audio sebelum tilawah

- Audio dari app target yang memicu gate harus berhenti; overlay visual saja tidak memenuhi kebutuhan.
- Minta Audio Focus dari Recitation Activity yang terlihat; evaluasi hasil/callback.
- POC membandingkan dedicated media PAUSE dengan kontrol MediaSession/MediaController yang memerlukan Notification Listener.
- Jangan menggunakan toggle PLAY/PAUSE yang berpotensi memulai audio.
- Jangan menjeda pemutar yang tidak terkait dengan app target secara sembarangan.
- Bila status pause tidak dapat dipastikan atau suara masih terdengar, hentikan proses sebelum mic aktif; minta pengguna menghentikan audio secara manual lalu mengonfirmasi/retry.
- Hasil “pause terkonfirmasi” dan “suara benar-benar tidak terdengar” dicatat terpisah; telemetry audio hanya untuk QA lokal dan tidak boleh mengandung rekaman audio.
- Keberhasilan baru dapat berstatus VERIFIED setelah uji fisik pada kombinasi app/Android/OEM yang dicatat.

## Aturan AI bacaan
- MVP membangun kebiasaan, bukan menguji qari.
- Jangan mensyaratkan tanpa kesalahan sama sekali tanpa evaluasi usability dan false rejection.
- Engine memberi posisi/kesalahan/uncertainty; validator Quran First menentukan completion.
- Aturan completion eksplisit, dapat diuji, dan dapat dijelaskan.
- Jika tidak yakin, jangan menebak completion; beri retry yang ramah dan opsi keluar.
- Jangan tampilkan skor agama atau label mempermalukan.

## Open questions — jangan diasumsikan
1. Batas minimum/maksimum input manual jumlah ayat per sesi.
2. targetSdk; minSdk API 24 masih kandidat sampai POC lulus.
3. Compose atau Views; state management/DI/database/navigation; desain visual final belum ditentukan.
4. Cara teknis pencarian aplikasi lain, kebutuhan package visibility/izin luas, dan kelayakan kebijakan Google Play.
5. Daftar final aplikasi rekomendasi (contoh awal sudah disetujui: TikTok, Instagram, Facebook, YouTube).
6. Bagaimana jatah waktu bersama dipulihkan saat HP restart, jam sistem berubah, atau Quran First dihentikan paksa.
8. Recovery saat force-stop/reboot/perubahan jam.
9. Sesi terputus, panggilan, Bluetooth, layar mati, permission dicabut.
10. Completion rules: confidence, self-correction, repeat, wrong/skipped/added words, noise.
11. Metode pause tambahan, izin yang diperlukan, dan kriteria konfirmasi bahwa audio target benar-benar berhenti.
12. Statistik dan retensi lokal.
13. Lisensi SDK/model/reference/aset Quran.
14. Kelayakan AccessibilityService untuk distribusi Google Play.

Setiap feature spec menyebut requirement IDs; setiap AC dipetakan ke test. Requirement tanpa test evidence belum VERIFIED.
