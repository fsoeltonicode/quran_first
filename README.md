# Quran First

Quran First adalah aplikasi Android untuk membantu pengguna mendahulukan tilawah sebelum membuka aplikasi media sosial atau hiburan yang dipilih sendiri.

## Mulai dari sini
1. Baca **AGENTS.md** sebelum mengubah apa pun.
2. Baca **docs/AI_HANDOFF.md** untuk mengetahui posisi terakhir proyek, keputusan pemilik, pekerjaan berikutnya, dan seluruh checklist lintas fase.
3. Baca **docs/PROJECT_BRIEF.md** untuk memahami produk.
4. Baca **docs/DECISION_REGISTER.md** untuk membedakan keputusan yang disepakati, pilihan khusus POC, dan hal yang masih terbuka.
5. Baca **docs/ARCHITECTURE.md** dan **docs/REQUIREMENTS.md** sebelum mengerjakan fitur.
6. Ikuti **docs/DEVELOPMENT_WORKFLOW.md** dan **docs/QUALITY_GATES.md** untuk setiap perubahan.

## Dokumen inti
- AGENTS.md — aturan AI coding agent.
- docs/AI_HANDOFF.md — **panduan serah-terima AI dan tracker proyek**: status terakhir, riwayat kerja, keputusan owner, semua fase/checklist dengan penjelasan, dan task selanjutnya.
- docs/PROJECT_BRIEF.md — tujuan, pengguna, ruang lingkup, prinsip.
- docs/REQUIREMENTS.md — kebutuhan yang dapat diuji.
- docs/ARCHITECTURE.md — tanggung jawab komponen.
- docs/DECISION_REGISTER.md dan docs/ADR_LOG.md — keputusan, alasan, dan status.
- docs/TECHNICAL_EVIDENCE.md — sumber primer, versi, batasan, verifikasi.
- docs/PHASE_3_TECHNICAL_PROPOSAL.md — rekomendasi fondasi Android, matriks kompatibilitas, sumber, acceptance criteria, dan risiko.
- docs/PHASE_3_IMPLEMENTATION_PLAN.md — urutan kerja, owner gates, cakupan file, test plan, dan completion report.
- docs/PRODUCT_RESEARCH_AUDIT.md — audit keputusan produk/teknis berbasis riset dan gerbang POC.
- docs/DEVELOPMENT_WORKFLOW.md — branch, PR, CI, APK, feedback.
- docs/QUALITY_GATES.md dan docs/TEST_STRATEGY.md — standar bukti dan test.
- docs/MANUAL_DEVICE_TEST_MATRIX.md — test perangkat fisik.
- docs/ROADMAP.md — urutan fase dan exit criteria.
- docs/TEMPLATES.md — template feature spec, implementation plan, ADR, bug.

## Status repository
Snapshot 17 Desember 2026: fondasi dokumentasi sudah digabung ke main melalui PR #1 (squash commit `092fbc4016ca550f8e0f535e8e27d689cdfce206`). Fondasi ini belum merupakan aplikasi. Branch dokumentasi Fase 3 menambahkan proposal teknis dan implementation plan; belum ada kode Android, konfigurasi Gradle, automated tests, GitHub Actions workflow, atau APK. **Gunakan docs/AI_HANDOFF.md sebagai sumber status operasional dan periksa GitHub untuk kondisi terbaru sebelum bekerja.**

## Aturan perubahan
Perubahan dilakukan pada branch terfokus dan diajukan melalui pull request. Setiap PR melaporkan file yang berubah, perintah/test yang benar-benar dijalankan, keterbatasan, dan APK QA jika build berhasil. Penggabungan ke branch utama menunggu persetujuan pemilik.

## Keamanan
Repository ini publik. Jangan commit token, password, signing keystore, konfigurasi rahasia, data pribadi, rekaman audio, atau artefak build lokal. Rahasia CI disimpan di GitHub Actions Secrets/Variables, bukan source control.
