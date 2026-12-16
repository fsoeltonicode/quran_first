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
**Status:** ACCEPTED PRODUCT FLOW; POC REQUIRED · **Tanggal:** 16 Desember 2026  
**Konteks:** Pengguna sadar memulai sesi; perlu mic dan mengurangi audio target.  
**Keputusan:** Setelah Start Recitation, tampilkan Quran First Activity di foreground. Minta Audio Focus saat Activity terlihat; mulai mic setelah permission/sesi siap; stop mic dan release focus di semua exit/error. Jika suara tetap ada, gunakan manual-stop fallback. Jangan private API mute.  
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
