# Architecture Decision Records — Quran First

Dokumen ini menyimpan keputusan awal. Template keputusan baru ada di docs/TEMPLATES.md. Setiap perubahan besar harus menambah ADR baru, bukan mengedit sejarah agar tampak tidak pernah berubah.

## ADR-0001 — Android sebagai platform awal
**Status:** ACCEPTED · **Tanggal:** 16 Desember 2026  
**Konteks:** MVP untuk pengguna Android umum yang ingin membaca Al-Qur'an sebelum membuka app hiburan.  
**Keputusan:** Platform awal Android. Kotlin adalah rekomendasi teknis awal karena integrasi native Tilawa yang direncanakan; bahasa implementasi belum dikunci dan memerlukan persetujuan pemilik.  
**Alternatif:** iOS dulu, multi-platform serentak, cross-platform tidak dipilih untuk MVP.  
**Konsekuensi:** Android lifecycle, AccessibilityService, Audio Focus, microphone permission dan OEM behavior jadi fokus. Jika Kotlin disetujui, UI framework dan pola arsitektur tetap merupakan keputusan terpisah.  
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

