# Architecture Decision Records — Quran First

Dokumen ini menyimpan keputusan awal. Template keputusan baru ada di docs/TEMPLATES.md. Setiap perubahan besar harus menambah ADR baru, bukan mengedit sejarah agar tampak tidak pernah berubah.

## ADR-0001 — Android sebagai platform awal
**Status:** ACCEPTED · **Tanggal:** 16 Desember 2026  
**Konteks:** MVP untuk pengguna Android umum yang ingin membaca Al-Qur'an sebelum membuka app hiburan.  
**Keputusan:** Platform awal Android. Persetujuan Kotlin dicatat sebagai keputusan lanjutan pada ADR-0009.  
**Alternatif:** iOS dulu, multi-platform serentak, cross-platform tidak dipilih untuk MVP.  
**Konsekuensi:** Android lifecycle, AccessibilityService, Audio Focus, microphone permission dan OEM behavior jadi fokus. UI framework, pola arsitektur, dan desain visual tetap merupakan keputusan terpisah.  
**Tinjau ulang:** Jika validasi produk atau batas Android menuntut platform lain.

## ADR-0002 — Tilawa v3 Full sebagai engine Technical POC
**Status:** ACCEPTED FOR POC; production decision pending · **Tanggal:** 16 Desember 2026  
**Konteks:** Perlu live on-device tracking terhadap passage. Pemilik memilih Full sebagai tier POC berorientasi kualitas.  
**Keputusan:** Kandidat SDK Android dev.tilawa:tilawa-android:2.4.0; pilih v3 Full eksplisit; memorization mode; Pronunciation Mode OFF; telemetry OFF; audio mono 16 kHz.  
**Kualifikasi:** Upstream menyebut Android SDK experimental. Quickstart menggunakan Lite secara default; runtime harus membuktikan Full. Model/reference version + SHA-256 harus dipin. First download/offline cache diuji. License/attribution wajib diperiksa. Full bukan klaim unggul pada semua metrik/device.  
**Konsekuensi:** Isolasi SDK di Tilawa Adapter. Runtime guard untuk reject Lite. Validator Quran First yang menentukan completion.  
**Tinjau ulang:** Hasil akurasi, latency, memory, battery, license, SDK stability.

## ADR-0003 — Consumer soft blocker dengan AccessibilityService dan full-screen gate
**Status:** ACCEPTED FOR POC; production/policy eligibility pending · **Tanggal:** 16 Desember 2026  
**Konteks:** Pengguna umum, instalasi sederhana, self-control.  
**Keputusan:** Prototype AccessibilityService untuk deteksi package target dan full-screen accessibility overlay. Pengguna tetap dapat disable/revoke/uninstall.  
**Tidak dipilih:** Device Owner/Profile Owner, root, hidden OS method, anti-uninstall, auto-tapping, membaca konten app target tanpa kebutuhan.  
**Kualifikasi:** AccessibilityService bukan API suspend package; overlay/touch/system navigation harus diuji. Overlay tap ke Activity harus diuji terhadap background launch rules. Google Play eligibility tidak dijamin. Quran First bukan accessibility tool disabilitas; jangan set isAccessibilityTool=true. Disclosure, consent, Play Console declaration, policy review wajib.  
**Konsekuensi:** Behavioral gate, bukan OS lock absolut.  
**Tinjau ulang:** Hasil POC, policy, user testing, OEM reliability.

## ADR-0004 — Visible foreground recitation Activity dan Audio Focus
**Status:** SUPERSEDED IN AUDIO-STOP DETAIL BY ADR-0008; visible Activity flow remains accepted · **Tanggal:** 16 Desember 2026  
**Konteks:** Pengguna sadar memulai sesi; perlu mic dan mengurangi audio target.  
**Keputusan awal:** Setelah Start Recitation, tampilkan Quran First Activity di foreground. Minta Audio Focus saat Activity terlihat; mulai mic setelah permission/sesi siap; stop mic dan release focus di semua exit/error. Rincian audio stop diperbarui oleh ADR-0008.  
**Kualifikasi:** Android 15/API 35+ membatasi focus request bila app bukan top/FGS yang memenuhi syarat. Android 14+ membatasi mic while-in-use dan FGS start. Audio Focus bukan mute universal. FGS necessity OPEN. Overlay-to-Activity transition POC REQUIRED.  
**Konsekuensi:** Sesi terlihat/disengaja; tidak ada hidden recording.  
**Tinjau ulang:** Lifecycle Android, device result, SDK microphone behavior.

## ADR-0005 — Local-first recitation dan telemetry OFF
**Status:** ACCEPTED · **Tanggal:** 16 Desember 2026  
**Konteks:** Audio dan praktik keagamaan perlu privacy-first.  
**Keputusan:** Recognition lokal setelah model/reference tersedia; telemetry Tilawa OFF; tidak upload audio/transcript/word positions/user identity; tidak perlu account/backend untuk core flow; data lokal minimum.  
**Konsekuensi:** First use mungkin butuh internet untuk model/reference. UI jelaskan. Network/telemetry audit wajib.  
**Tinjau ulang:** Jika fitur sync/reporting diminta, lakukan privacy review dan consent baru.

## ADR-0006 — Sequential ayah cursor dan configurable unlock
**Status:** ACCEPTED PRODUCT BEHAVIOR; validation pending · **Tanggal:** 16 Desember 2026  
**Konteks:** Jumlah ayat dan durasi ditetapkan pengguna; sesi melanjutkan dari ayat terakhir yang berhasil diverifikasi.  
**Keputusan:** Local sequential cursor; passage dimulai dari ayat berikutnya yang belum selesai; hanya ayat yang diterima validator memajukan cursor; completion memberikan unlock sesuai durasi.  
**Kualifikasi:** Completion rules masih perlu definisi; passage lintas surah perlu adapter; unlock scope/timer saat idle/reboot/force-stop masih OPEN; partial session tidak boleh melompati ayat.  
**Konsekuensi:** Cursor, passage builder, validator, timer harus dapat diuji terpisah.

## ADR-0007 — GitHub PR, CI, QA APK, feedback owner
**Status:** ACCEPTED · **Tanggal:** 16 Desember 2026  
**Konteks:** AI menulis kode/test melalui GitHub, CI menghasilkan APK untuk HP pemilik, feedback menjadi revisi.  
**Keputusan:** Baseline audit → branch → plan/test → implementation → PR → GitHub Actions → QA APK + reports + SHA → owner device test → revisions → owner approval → merge.  
**Konsekuensi:** Main hanya pekerjaan yang disetujui. CI green bukan pengganti device QA. AI tidak merge tanpa approval.


## ADR-0008 — Audio target harus berhenti sebelum mic tilawah aktif
**Status:** ACCEPTED PRODUCT REQUIREMENT; implementation POC REQUIRED · **Tanggal:** 16 Desember 2026

**Konteks:** Pemilik menyatakan suara TikTok dan app hiburan lain mengganggu konsentrasi membaca Al-Qur'an. Menutupi layar target tanpa menghentikan audio tidak memenuhi kebutuhan produk.

**Keputusan produk:** Audio dari app target yang memicu gate harus dihentikan sebelum sesi mic/tilawah dimulai. Jika Quran First tidak dapat mengonfirmasi penghentian, mic tetap OFF; tampilkan instruksi agar pengguna menghentikan audio secara manual dan konfirmasi/retry. Jangan menganggap overlay atau Audio Focus grant saja sudah cukup.

**Strategi POC berlapis:**
1. Buka Recitation Activity di foreground melalui aksi pengguna.
2. Minta Audio Focus dengan mode yang tidak mengizinkan ducking; validasi return code/callback. Android 15+ memerlukan app top/eligible FGS untuk focus request.
3. Lakukan eksperimen dedicated media PAUSE pada sesi aktif yang tepat, bukan toggle PLAY/PAUSE. Perintah media key ditujukan ke current media-key consumer dan tidak selalu terikat ke package pemicu.
4. Bandingkan dengan MediaSessionManager/MediaController pause yang menggunakan enabled NotificationListenerService; opsi ini menambah akses notifikasi sensitif dan hanya bekerja bila app mempublikasikan controllable session.
5. PiP handling terpisah, best-effort dan hanya untuk package target yang memicu gate.

**Bukan keputusan:** Belum memilih Notification Listener sebagai izin MVP; belum menjanjikan seluruh perangkat/app dapat dipaksa berhenti. Tidak menggunakan private/system API, root, Device Owner, force-stop proses, global mute/volume-zero, atau manipulasi app target.

**Konsekuensi dan release gates:** Buat Audio Pause Coordinator; pisahkan hasil request, playback-state signal, dan bukti suara benar-benar berhenti. Uji TikTok/Instagram, autoplay, PiP, Android 12/15/17, OEM, speaker/Bluetooth, serta kasus pemutar media yang tidak terkait. App Play eligibility dan izin tambahan perlu review. Status DEVICE VERIFIED hanya setelah ada laporan uji fisik yang dapat direproduksi.

**Sumber utama:**
- https://developer.android.com/media/optimize/audio-focus
- https://developer.android.com/reference/android/media/AudioManager
- https://developer.android.com/reference/android/media/session/MediaSessionManager
- https://developer.android.com/reference/android/media/session/MediaController.TransportControls
- https://developer.android.com/about/versions/15/behavior-changes-15
- https://developer.android.com/about/versions/17/changes/bg-audio
- https://dev.to/tryreclaim/making-a-video-stop-under-a-block-screen-on-android-audio-focus-a-media-key-and-a-1be0



## ADR-0009 — Kotlin disetujui; desain visual tetap terbuka
**Status:** ACCEPTED FOR IMPLEMENTATION LANGUAGE; UI DESIGN OPEN · **Tanggal:** 16 Desember 2026

**Konteks:** Pemilik menyetujui Kotlin. Desain visual aplikasi belum diputuskan.

**Keputusan:**
- Gunakan Kotlin untuk aplikasi Android native.
- POC boleh memakai layar sementara yang sederhana dan fungsional agar risiko teknis dapat diuji lebih dahulu.
- Jangan mengunci Compose vs Views, tema, warna, ikon, ilustrasi, atau layout final sebelum ada keputusan desain terpisah.
- Jangan menganggap UI sementara POC sebagai desain produk final.

**Konsekuensi:** Bahasa implementasi sudah jelas; UI toolkit dan desain visual tetap OPEN. Hindari pekerjaan polish visual sebelum alur teknis inti terbukti.

**Tinjau ulang:** Setelah POC dasar, buat opsi UI toolkit berdasarkan kebutuhan, biaya, aksesibilitas, dan pemeliharaan lalu minta persetujuan pemilik.

## ADR-0010 — Batas minimum Android kandidat API 24
**Status:** POC-ONLY; NOT YET VERIFIED · **Tanggal:** 16 Desember 2026

**Konteks:** Pemilik meminta versi Android paling rendah yang masih dapat menjalankan semua fitur. SDK Tilawa Android yang dipin adalah `dev.tilawa:tilawa-android:2.4.0`.

**Evidence awal:** Pada tag upstream v2.4.0, `packages/tilawa-android/tilawa/build.gradle.kts` menetapkan `minSdk = 24` dengan komentar bahwa ini adalah batas ONNX Runtime Android. Contoh aplikasi upstream juga memakai `minSdk = 24`. API 24 adalah Android 7.0; API 25 adalah Android 7.1. Dokumentasi Android menjelaskan minSdk sebagai batas instalasi, bukan jaminan semua perilaku perangkat.

**Keputusan sementara:**
- Gunakan API 24 (Android 7.0) sebagai kandidat minimum untuk POC.
- Uji API 24 dan 25 secara khusus untuk dependency/model Full, mic, AccessibilityService/overlay, perpindahan Activity, audio stop/fallback manual, dan unlock.
- AudioFocusRequest modern tersedia mulai API 26; jalur API 24–25 harus memakai kompatibilitas API yang sesuai dan diuji. Jangan menganggap hasilnya setara.
- Jika dependency tambahan atau hasil uji menunjukkan ada fitur inti yang tidak dapat didukung dengan aman pada API 24/25, naikkan minSdk ke API terendah berikutnya yang benar-benar lulus.
- targetSdk adalah keputusan berbeda dan mengikuti kewajiban Android/Google Play saat rilis; jangan disamakan dengan minSdk.

**Bukan keputusan:** Belum menyatakan Android 7.0/7.1 DEVICE VERIFIED atau berjanji seluruh perangkat Android kompatibel.

**Konsekuensi dan bukti wajib:** Catat model HP, API/build, dependency graph, hasil instalasi, model Full, audio, mic, blocker, lifecycle, dan hasil end-to-end. Emulator boleh membantu, tetapi tidak menggantikan uji fisik untuk suara, mic, dan perilaku OEM.

**Sumber:**
- https://github.com/yazinsai/tilawa/blob/v2.4.0/packages/tilawa-android/tilawa/build.gradle.kts
- https://github.com/yazinsai/tilawa/blob/v2.4.0/packages/tilawa-android/example/build.gradle.kts
- https://developer.android.com/studio/publish/versioning
- https://developer.android.com/media/optimize/audio-focus

## ADR-0011 — POC teknis bertahap adalah gerbang sebelum build penuh
**Status:** ACCEPTED · **Tanggal:** 16 Desember 2026

**Konteks:** Sejumlah kemampuan bergantung pada perilaku OS, app pihak ketiga, SDK eksperimental, dan modifikasi OEM. Build sukses tidak membuktikan semuanya.

**Keputusan:** Lakukan POC kecil per risiko sebelum membangun integrasi penuh:
1. Minimum Android dan dependency Tilawa Full.
2. Deteksi app target, AccessibilityService, overlay, dan transisi ke Activity.
3. Audio Focus, perintah pause yang aman, PiP, dan fallback manual stop; mic tidak boleh aktif jika audio belum terkonfirmasi berhenti.
4. Tilawa Full di perangkat nyata, cache/offline, lifecycle mic, dan penggunaan resource.
5. Validator ayat, urutan cursor, dan unlock dengan unit tests.
6. Integrasi end-to-end dan APK QA.

Setiap POC menghasilkan kode minimal, test IDs, perintah yang dijalankan, device/OS yang diuji, PASS/FAIL/BLOCKED/NOT RUN, bukti yang aman, dan keputusan lanjut/perbaiki/naikkan minimum OS.

**Konsekuensi:** Kegagalan POC menghentikan implementasi bagian terkait; jangan menutupi keterbatasan dengan klaim bahwa fitur sudah selesai.

**Tinjau ulang:** Saat semua gerbang POC inti sudah memiliki bukti dan pemilik menerima batas dukungannya.


## ADR-0012 — Pemilihan aplikasi target: rekomendasi + pencarian aplikasi terpasang
**Status:** ACCEPTED PRODUCT FLOW; IMPLEMENTATION / PLAY POLICY REVIEW REQUIRED · **Tanggal:** 16 Desember 2026

**Konteks:** Pemilik memilih gabungan daftar rekomendasi dan kemampuan memilih aplikasi lain sendiri.

**Keputusan produk:**
- Pada pengaturan awal, tampilkan daftar rekomendasi dalam kategori: media sosial/video (contoh TikTok, Instagram, Facebook, YouTube), game, dan streaming film/drama.
- Kategori game dan streaming film/drama adalah bagian inti daftar rekomendasi, bukan tambahan opsional di kemudian hari.
- Pengguna dapat mencentang atau membatalkan pilihan rekomendasi tersebut.
- Sediakan pencarian untuk menemukan dan menambahkan aplikasi lain yang terpasang di HP.
- Pengguna dapat melihat, menambah, dan menghapus pilihan aplikasi target kapan saja.
- Pilihan disimpan di perangkat. Jangan mengirim daftar aplikasi terpasang atau pilihan target ke server, iklan, atau analitik.

**Batas teknis dan privasi:** Android 11/API 30+ membatasi aplikasi yang dapat dilihat melalui package queries. Android menyediakan deklarasi `<queries>` untuk visibilitas yang ditargetkan; `QUERY_ALL_PACKAGES` membuka inventaris aplikasi yang luas dan dibatasi kebijakan Google Play. Jangan menambahkan izin luas itu sebagai jalan pintas. Lakukan POC untuk pencarian yang diperlukan, mulai dari visibilitas seminimal mungkin, lalu evaluasi apakah fungsi pencarian semua aplikasi benar-benar memerlukan izin luas dan apakah layak untuk Play Store.

**Bukan keputusan:** Belum diputuskan cara implementasi package picker, apakah izin `QUERY_ALL_PACKAGES` akan diminta, daftar rekomendasi final, dan apakah distribusi Play Store akan menerima kebutuhan visibilitasnya.

**Acceptance criteria POC:** Daftar rekomendasi menampilkan kategori media sosial/video, game, dan streaming film/drama; aplikasi terpasang yang relevan dapat ditemukan; aplikasi yang dipilih tersimpan lokal; aplikasi yang tidak dipilih tidak memunculkan gate; pencarian tidak mengirim inventory ke internet; hasil diuji pada Android 7.0 sampai Android baru, terutama Android 11+.

**Sumber:**
- https://developer.android.com/training/package-visibility
- https://developer.android.com/training/package-visibility/declaring
- https://support.google.com/googleplay/android-developer/answer/10158779?hl=en


## ADR-0013 — Satu sesi tilawah membuka semua aplikasi target
**Status:** ACCEPTED PRODUCT BEHAVIOR; TIMER SEMANTICS OPEN · **Tanggal:** 16 Desember 2026

**Konteks:** Pemilik memilih agar setelah satu sesi tilawah selesai, pengguna tidak perlu mengulang tilawah untuk tiap aplikasi yang dibatasi.

**Keputusan produk:**
- Satu sesi tilawah yang berhasil diverifikasi memberikan akses ke SELURUH aplikasi yang telah dipilih pengguna sebagai aplikasi target.
- Akses berlaku bersama untuk semua aplikasi itu, bukan hanya aplikasi yang memicu gate.
- Semua aplikasi target menggunakan satu periode unlock bersama dan satu masa kedaluwarsa.
- Setelah masa kedaluwarsa berakhir, perlindungan berlaku kembali untuk seluruh aplikasi target.

**Belum diputuskan:** Kapan hitungan durasi dimulai—langsung setelah tilawah selesai, atau saat pertama kali pengguna membuka salah satu aplikasi yang dilindungi. Jangan mengasumsikan salah satunya sebelum pemilik menjawab.

**Konsekuensi teknis:** Unlock Manager menyimpan satu grant global untuk kumpulan target yang aktif. Perubahan daftar aplikasi selama masa unlock dan perilaku saat HP restart masih perlu ditentukan.

**Acceptance criteria:** Selesaikan tilawah saat mencoba membuka satu app target; pastikan app target lain juga dapat dibuka tanpa tilawah tambahan; pastikan semua kembali terkunci setelah grant bersama habis.


## ADR-0014 — Timer bebas mulai segera setelah tilawah selesai
**Status:** ACCEPTED PRODUCT BEHAVIOR; RESTART/TIME-CHANGE HANDLING OPEN · **Tanggal:** 16 Desember 2026

**Konteks:** Setelah pemilik memilih satu sesi tilawah membuka semua aplikasi target, pemilik memilih agar jatah waktu bebas langsung dihitung sejak tilawah berhasil selesai.

**Keputusan produk:**
- Saat Ayah Completion Validator menyatakan sesi selesai dengan sah, Quran First langsung memulai satu timer bersama untuk seluruh aplikasi target.
- Timer tetap berjalan ketika pengguna belum membuka aplikasi target, sedang memakai aplikasi lain, layar mati, atau HP tidak digunakan.
- Membuka satu atau beberapa aplikasi target tidak menghentikan, mengulang, atau memperpanjang timer.
- Saat waktu habis, semua aplikasi target kembali terlindungi.
- Sesi tilawah berikutnya yang berhasil akan membuat periode bebas baru sesuai durasi yang dipilih pengguna.

**Belum diputuskan:** Perilaku timer ketika perangkat restart, jam sistem berubah, waktu otomatis dinonaktifkan, atau proses aplikasi dihentikan paksa. Jangan memakai perubahan jam yang dapat memperpanjang periode secara tidak sengaja; definisikan strategi teknis setelah POC dan uji lifecycle.

**Acceptance criteria:** Jika durasi 30 menit diset, waktu mulai tercatat tepat setelah tilawah selesai; setelah 10 menit idle, sisa sekitar 20 menit; setelah waktu habis, semua aplikasi target kembali menampilkan gate.

**Konsekuensi:** Unlock Manager harus menyimpan waktu mulai/kedaluwarsa yang dapat diaudit dan memeriksa kedaluwarsa sebelum mengizinkan aplikasi target. Perubahan clock/reboot harus mempunyai aturan pemulihan eksplisit sebelum produksi.


## ADR-0015 — Pilihan durasi preset dan custom
**Status:** ACCEPTED PRODUCT BEHAVIOR · **Tanggal:** 16 Desember 2026

**Konteks:** Pemilik memilih gabungan pilihan durasi cepat dan durasi yang dapat diatur sendiri.

**Keputusan:**
- Sediakan preset cepat: 15, 30, 60, dan 120 menit.
- Sediakan input durasi custom dengan batas minimum 1 menit dan maksimum 30 menit (keputusan awal pemilik; dapat ditinjau setelah POC/feedback). Contoh yang valid: 1, 7, atau 30 menit.
- Durasi yang dipilih menjadi satu jatah unlock bersama untuk seluruh aplikasi target.
- Timer mulai tepat ketika sesi tilawah berhasil diverifikasi dan tetap berjalan saat pengguna idle atau belum membuka aplikasi target.

**Belum diputuskan:** Detail validasi input dan pemulihan timer setelah reboot, force-stop, atau perubahan jam sistem. Batas 1–30 menit berlaku untuk input custom saja; preset 60 dan 120 menit tetap tersedia.

**Konsekuensi:** Settings menyimpan pilihan durasi; Unlock Manager menerima durasi final tervalidasi. UI POC boleh sederhana dan tidak menetapkan desain visual final.


## ADR-0016 — Jumlah ayat: input bebas dan pilihan cepat
**Status:** ACCEPTED PRODUCT FLOW; PRESET VALUES OPEN · **Tanggal:** 16 Desember 2026

**Konteks:** Pemilik menginginkan pengguna bebas menentukan jumlah ayat untuk satu sesi, tetapi tetap tersedia pilihan cepat agar tidak perlu mengetik setiap kali.

**Keputusan:**
- Pengaturan jumlah ayat menyediakan input angka bebas.
- Sediakan pilihan cepat/preset jumlah ayat 3, 5, dan 10 yang dapat dipilih sekali sentuh.
- Jumlah ayat yang dipilih menjadi target sesi; cursor tetap berurutan dan hanya ayat yang dinyatakan selesai oleh Ayah Completion Validator yang memajukan progress.
- Sesi parsial tidak boleh melewati ayat yang belum selesai.

**Belum diputuskan:** Batas minimum/maksimum input, nilai default, dan perilaku ketika jumlah yang diminta melewati batas akhir surah/mushaf.

**Konsekuensi:** Settings perlu menyimpan jumlah ayat target; validasi input dan passage builder harus diuji. Nilai preset tidak boleh diasumsikan sebelum dikonfirmasi pemilik.


## ADR-0017 — Default awal jumlah ayat adalah 3
**Status:** ACCEPTED PRODUCT DEFAULT; VALIDATION THROUGH POC/USABILITY TEST · **Tanggal:** 16 Desember 2026

**Konteks:** Quran First ditujukan kepada pengguna umum dengan kebiasaan membaca Al-Qur'an yang beragam. Tilawah menjadi langkah wajib sebelum seluruh aplikasi hiburan yang dipilih terbuka. Target pertama yang terlalu berat berisiko menambah friksi dan membuat pengguna baru berhenti memakai perlindungan, sedangkan target terlalu ringan mungkin tidak cocok bagi pengguna yang sudah rutin membaca.

**Keputusan:**
- Pada instalasi/pengaturan awal, pilihan jumlah ayat terisi default **3 ayat**.
- Pilihan cepat tetap 3, 5, dan 10 ayat; pengguna dapat mengetik jumlah sendiri.
- Setelah pengguna mengubah target, Quran First mengingat pilihan terakhir dan tidak mengembalikannya ke 3 setiap sesi.
- Default ini tidak mengunci pengguna, tidak otomatis menaikkan target, dan tidak memberi penilaian moral/agama.
- Nilai ini adalah hipotesis desain awal yang akan dievaluasi lewat usability test dan feedback pengguna, bukan angka universal.

**Dasar riset dan batas bukti:**
1. Meta-analisis 58 studi (n=73.675) menemukan efek default yang cukup besar secara rata-rata (d=0,68), tetapi bervariasi antar konteks. Karena itu default harus dipilih hati-hati dan mudah diubah. Jachimowicz et al., *When and why defaults influence decisions*, Behavioural Public Policy. https://www.cambridge.org/core/journals/behavioural-public-policy/article/when-and-why-defaults-influence-decisions-a-metaanalysis-of-default-effects/67AF6972CFB52698A60B6BD94B70C2C0
2. Tinjauan sistematis 41 studi intervensi kebiasaan digital menyoroti goal setting, self-monitoring, dan prompts/cues sebagai teknik yang umum dipakai. Bukti ini mendukung target dan feedback yang jelas, tetapi mayoritas konteks bukan tilawah. Zhu et al., *Digital Behavior Change Intervention Designs for Habit Formation*, JMIR 2024. https://www.jmir.org/2024/1/e54375/
3. Studi aplikasi Al-Qur'an pada mahasiswa FPTK UPI (sekitar 54 responden) melaporkan frekuensi penggunaan yang beragam: 17% harian, 41,5% beberapa kali seminggu, dan 20,8% jarang. Ini sampel kecil dan spesifik; tidak mengukur jumlah ayat ideal, sehingga hanya menjadi pengingat agar produk tidak mengasumsikan semua pengguna sudah rutin. Maulana et al., *Digital Al-Qur'an: A Medium to Assist...*, Atthulab 9(2), 2024. https://journal.uinsgd.ac.id/index.php/atthulab/issue/download/1204/pdf_3

**Alasan pemilihan 3:** dari preset yang disepakati pemilik (3/5/10), 3 adalah pilihan awal dengan komitmen terendah. Karena pengguna baru mungkin berbeda tingkat rutinitas dan aplikasi muncul pada momen ingin membuka hiburan, pilihan awal yang ringan diperkirakan mengurangi friksi onboarding. Pengguna tetap dapat memilih 5/10 atau jumlah custom sesuai kebiasaannya.

**Keterbatasan:** Tidak ditemukan studi representatif yang membandingkan 3 vs 5 vs 10 ayat sebagai default untuk pengguna aplikasi self-control. Oleh karena itu, jangan menyebut 3 sebagai angka yang terbukti paling efektif. Ukur melalui uji kegunaan: apakah pengguna menyelesaikan sesi pertama, memahami cara mengganti target, dan tetap mengaktifkan perlindungan. Pengumpulan data harus mengikuti prinsip local-first dan persetujuan; jangan mengirim data ayat/aktivitas ibadah ke server secara default.


## ADR-0017 — Default awal jumlah ayat adalah 3
**Status:** ACCEPTED PRODUCT DEFAULT; VALIDATION THROUGH POC/USABILITY TEST · **Tanggal:** 16 Desember 2026

**Konteks:** Quran First ditujukan kepada pengguna umum dengan kebiasaan membaca Al-Qur'an yang beragam. Tilawah menjadi langkah sebelum aplikasi hiburan yang dipilih terbuka. Target awal yang terlalu berat berisiko menambah friksi; target terlalu ringan mungkin tidak cocok bagi pengguna yang sudah rutin membaca.

**Keputusan:**
- Pada instalasi/pengaturan awal, pilihan jumlah ayat terisi default **3 ayat**.
- Pilihan cepat tetap 3, 5, dan 10 ayat; pengguna dapat mengetik jumlah sendiri.
- Setelah pengguna mengubah target, Quran First mengingat pilihan terakhir dan tidak mengembalikannya ke 3 setiap sesi.
- Default ini tidak mengunci pengguna, tidak otomatis menaikkan target, dan tidak memberi penilaian moral/agama.
- Nilai ini adalah hipotesis desain awal yang akan dievaluasi lewat usability test dan feedback pengguna, bukan angka universal.

**Dasar riset dan batas bukti:**
1. Meta-analisis 58 studi (n=73.675) menemukan efek default rata-rata yang cukup besar (d=0,68), tetapi bervariasi antar konteks. Ini mendukung pemikiran hati-hati tentang default yang mudah diubah, bukan angka 3 ayat. Jachimowicz et al. (2019): https://www.cambridge.org/core/journals/behavioural-public-policy/article/when-and-why-defaults-influence-decisions/67AF6972CFB52698A60B6BD94B70C2C0
2. Tinjauan sistematis 41 studi intervensi perubahan perilaku digital menyoroti goal setting, self-monitoring, dan prompts/cues. Konteksnya terutama aktivitas fisik, sehingga bukti ini bersifat berdekatan, bukan bukti langsung untuk tilawah. Zhu et al. (2024): https://www.jmir.org/2024/1/e54375/
3. Studi aplikasi Al-Qur'an pada mahasiswa FPTK UPI (54 responden) menunjukkan frekuensi penggunaan yang beragam. Studi ini tidak mengukur jumlah ayat ideal. Maulana et al. (2024): https://journal.uinsgd.ac.id/index.php/atthulab/issue/download/1204/pdf_3

**Alasan pemilihan 3:** dari preset yang disepakati pemilik (3/5/10), 3 adalah pilihan awal dengan komitmen terendah. Karena aplikasi muncul pada momen pengguna ingin membuka hiburan, pilihan awal ringan diperkirakan mengurangi hambatan memulai. Pengguna tetap dapat memilih 5/10 atau jumlah custom.

**Keterbatasan:** Tidak ditemukan studi representatif yang membandingkan 3 vs 5 vs 10 ayat sebagai default untuk aplikasi self-control. Jangan menyebut 3 sebagai angka yang terbukti paling efektif. Uji apakah pengguna menyelesaikan sesi pertama, memahami cara mengganti target, dan tetap mengaktifkan perlindungan. Pengumpulan data harus mengikuti prinsip local-first dan consent; jangan mengirim data aktivitas ibadah ke server secara default.
