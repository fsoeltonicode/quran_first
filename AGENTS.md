# AGENTS.md — Quran First

Berlaku untuk seluruh repository. Instruksi langsung pemilik proyek memiliki prioritas lebih tinggi. Jika instruksi bertentangan dengan keputusan proyek, jelaskan konflik; jangan memilih sendiri.

## Sumber kebenaran
Sebelum bekerja, baca:
1. README.md.
2. docs/AI_HANDOFF.md — status proyek terakhir, keputusan owner, checklist fase, dan task berikutnya.
3. docs/PROJECT_BRIEF.md dan docs/DECISION_REGISTER.md.
4. Dokumen fitur, ARCHITECTURE, REQUIREMENTS, dokumen test, dan ADR terkait.

Periksa kondisi GitHub dan source aktual sebelum mengandalkan snapshot status di dokumen. Setelah menyelesaikan task, perbarui AI_HANDOFF.md agar AI berikutnya tidak mengulang pekerjaan atau kehilangan konteks.

Status keputusan:
- ACCEPTED: disepakati.
- POC-ONLY: pilihan Technical POC, belum menjadi keputusan produksi.
- PROPOSED: usulan belum disetujui.
- OPEN: belum diputuskan; jangan diasumsikan.
- VERIFIED: dibuktikan dengan implementasi/test yang dapat dirujuk.
- SUPERSEDED: digantikan keputusan baru.

Jangan menaikkan status tanpa persetujuan atau bukti yang sesuai.

## Anti-halusinasi
- Jangan mengarang API, class, method, parameter, dependency, versi library, perilaku Android, atau hasil pengujian.
- Periksa dokumentasi resmi/source tag untuk versi yang benar-benar digunakan. Catat URL, versi, tanggal, dan temuan di docs/TECHNICAL_EVIDENCE.md.
- Jangan menyalin contoh versi lain tanpa memeriksa kompatibilitas.
- Jika bukti tidak tersedia, tulis "belum diverifikasi", berhenti pada bagian yang bergantung padanya, dan ajukan pertanyaan atau eksperimen kecil.
- Bedakan fakta upstream, asumsi, keputusan produk, hasil eksperimen, dan hasil uji perangkat.
- Jangan menyebut build/test/lint/device test lulus kecuali benar-benar dijalankan dan hasilnya diperiksa.
- Tidak adanya error yang terlihat bukan bukti fitur benar.

## Kendali ruang lingkup
- Kerjakan hanya task yang ditugaskan.
- Jangan menambah fitur, dependency, refactor besar, migrasi arsitektur, atau perubahan format data di luar lingkup.
- Jangan memperbaiki modul lain diam-diam; catat sebagai follow-up.
- Jangan mengubah keputusan ACCEPTED tanpa ADR pengganti dan persetujuan.
- Jangan mengubah application ID, minSdk, targetSdk, versi engine, atau permission policy tanpa rencana dan persetujuan.
- Jika spesifikasi tidak lengkap/bertentangan, jangan menebak.

## Git dan PR
- Jangan bekerja langsung pada main.
- Gunakan satu branch terfokus untuk satu fitur/perbaikan.
- Jangan force-push, menghapus branch, mengubah visibility, Secrets, atau pengaturan repo tanpa persetujuan.
- Jangan merge PR; pemilik memutuskan.
- Jangan mengklaim perubahan masuk main sebelum merge dikonfirmasi.
- Jangan commit file generated, build output, atau rahasia.
- Jika repository kosong dan membutuhkan first commit untuk membentuk branch, catat bootstrap exception; setelahnya gunakan branch dan PR.

## Android dan privasi
- Terapkan least privilege. Minta hanya permission yang diperlukan dengan penjelasan yang tepat.
- Quran First bukan accessibility tool untuk penyandang disabilitas. Jangan set isAccessibilityTool=true.
- AccessibilityService harus mengikuti disclosure, consent, dan kebijakan Google Play. Jangan membaca isi aplikasi lain jika kebutuhan hanya mendeteksi package target.
- Jangan mencegah pengguna menonaktifkan service, mencabut izin, atau menghapus app.
- Jangan gunakan root, eksploitasi OS, Device Owner/Profile Owner, atau mekanisme tersembunyi untuk MVP.
- Mikrofon tidak aktif sebelum pengguna memulai sesi secara sadar. Tampilkan status mikrofon/sesi.
- Telemetry Tilawa harus OFF eksplisit. Jangan upload audio, transcript, posisi ayat, atau analytics pihak ketiga tanpa keputusan baru.
- Audio Focus bukan perintah mute universal; uji respons dan sediakan fallback.
- Jangan menyimpan audio mentah tanpa kebutuhan, retensi, dan kontrol hapus yang disetujui.

## Tilawa
- POC menggunakan Tilawa v3 Full, bukan Lite/auto-selection, sesuai ADR-0002.
- Pin versi SDK/model. Jangan mengikuti main/latest diam-diam.
- Verifikasi API Kotlin, opsi tier, konfigurasi model, storage, checksum, dan lifecycle terhadap versi yang digunakan.
- Gunakan input mono 16 kHz untuk jalur POC awal kecuali hasil uji mendukung perubahan.
- Mode memorization; Pronunciation Mode OFF untuk MVP.
- Event posisi saja tidak berarti ayat selesai. Ayah Completion Validator harus punya aturan dan test.
- Jangan memberi penilaian agama atau menjanjikan ketepatan tajwid.

## Cara mengerjakan task
1. Baca konteks dan periksa kode aktual.
2. Ringkas pemahaman, asumsi, batasan, acceptance criteria.
3. Rencanakan file yang disentuh, risiko, dan test.
4. Implementasikan perubahan terkecil yang memenuhi kebutuhan.
5. Tambah/perbarui test.
6. Jalankan pemeriksaan dan catat hasil sebenarnya.
7. Tinjau diff, regresi, permission, privasi, dan scope.
8. Perbarui spec/ADR/evidence bila perlu.
9. Buat PR dengan ringkasan, hasil test, keterbatasan, dan langkah uji.
10. Berikan APK QA hanya jika workflow build berhasil, dengan commit SHA yang cocok.
11. Perbarui docs/AI_HANDOFF.md: status checklist, bukti, commit/PR, hasil test, risiko, dan pekerjaan selanjutnya.

## Build/test dan definisi selesai
Status proyek dapat berubah. Periksa file proyek, Gradle Wrapper, workflows, tests, dan artifacts yang benar-benar ada sebelum menentukan perintah. Pada baseline dokumentasi 16 Desember 2026, repository belum memiliki proyek Android/Gradle wrapper; jangan menganggap perintah build/test sudah tersedia hanya berdasarkan status lama.

Laporan wajib menyebut file berubah, branch/commit/PR, perintah yang dijalankan, hasil test/build/lint, artifact dan SHA-256 jika ada, pengujian yang perlu HP nyata, risiko, dan pekerjaan belum selesai. Task selesai hanya bila acceptance criteria dipenuhi dan buktinya tersedia. Jika belum dapat diverifikasi, tandai partial/blocked.
