# Roadmap and Phase Plan

Fase selesai bila exit criteria dibuktikan dan deliverable diterima pemilik.

| Fase | Lingkup | Exit criteria |
|---|---|---|
| 1. Baseline audit | Akses, repo, files, branches, commits, build/test/CI state. | Selesai 16 Des 2026: repo kosong. |
| 2. Documentation foundation | Brief, agent rules, requirements, architecture, keputusan, technical evidence, product research audit, workflow, QA, templates. | Dokumentasi dan audit riset tersedia; keputusan owner, hipotesis, risiko policy, serta gerbang POC terpisah jelas. |
| 3. Android project foundation | Rencana Fase 3 disetujui; minimal Kotlin app, build config, identitas resmi, conventions; UI sementara sederhana. | Identitas dan toolkit sementara sudah disetujui; toolchain lulus smoke build; app dapat build/install pada baseline device; test runnable; tidak mengunci desain visual final. |
| 4. CI/CD foundation | GitHub Actions build/lint/unit tests/artifact; PR workflow dan repository protection. | PR checks jalan; APK QA dapat diunduh/ditelusuri. |
| 5. Baseline APK | Build/test app shell minimal. | Pemilik konfirmasi startup/basic navigation. |
| 6. Blocker spike | Policy/visibility feasibility first, then Accessibility event, package detection, overlay, Activity transition. | Ada jalur policy yang layak; device report; disclosure/consent dirancang; API 24/25 diuji bila kandidat minimum dipertahankan. |
| 7. Audio spike | Audio Focus, mic lifecycle, manual fallback. | TikTok/Instagram pada HP fisik diuji. |
| 8. Tilawa integration | Pin SDK/model, Full tier, telemetry OFF, download/cache, event bridge. | Integration tests dan device performance test. |
| 9. Quran logic & unlock | Cursor, passage builder, completion validator, timer. | Unit edge tests dan semantics disetujui. |
| 10. Full integration | Blocker, Activity, audio, Tilawa, cursor, validator, unlock. | End-to-end lulus; owner test alur penuh. |
| 11. Device QA | OEM matrix, lifecycle, privacy, battery, performance, stability. | Compatibility/limitations jelas; blockers ditutup. |
| 12. Release candidate | Policy, privacy, license, security, signing, release build. | Checklist disetujui. |
| 13. Final release | Versioned artifact dan paket distribusi. | Owner approval/distribution readiness. |

## POC minimum OS dan urutan pembuktian
POC dilakukan sebelum integrasi penuh. Mulai dari API 24/25 karena SDK Tilawa 2.4.0 menetapkan minSdk 24. Uji dependency dan Tilawa Full, lalu blocker/overlay/activity, audio + mic fallback, validator/cursor/unlock, dan akhirnya alur end-to-end. Gunakan UI sementara tanpa keputusan desain visual. Jika API 24/25 tidak lulus untuk fitur inti dengan fallback aman, naikkan minSdk dan catat alasannya dalam ADR.

## Dependency rules
- Jangan membangun blocker lengkap sebelum intersepsi/overlay terbukti pada HP nyata.
- Jangan klaim audio mute sebelum diamati pada app/device/OS bernama.
- Verifikasi exact Tilawa API dan Full tier sebelum UX final.
- Jangan finalisasi unlock sebelum semantik produk disetujui.
- Jangan rilis sebelum Accessibility policy, disclosure, consent, permission, licenses, dan privacy review selesai.


## Phase 3 preparation gate

Proposal teknis dan implementation plan telah disiapkan pada docs/PHASE_3_TECHNICAL_PROPOSAL.md dan docs/PHASE_3_IMPLEMENTATION_PLAN.md. Dokumen ini bukan bukti bahwa aplikasi telah dibuat. Rencana Fase 3 dan arah fondasi telah disetujui pemilik: applicationId/namespace `com.agasmus.quranfirst`; Compose hanya untuk shell sementara; satu modul app; pemisahan tanggung jawab; dependency awal minimal; dan tanpa izin sensitif/fitur blocker pada shell kosong. Kombinasi AGP 8.13.2 / Gradle 8.13 / KGP + Compose plugin 2.3.10 / JDK 17 harus lulus smoke build sebelum digunakan. compileSdk/targetSdk 36 menjadi baseline saat ini; minSdk API 24 tetap POC-ONLY. Target API harus diperiksa ulang sebelum rilis. Tidak boleh ada integrasi Tilawa atau permission sensitif pada shell Phase 3.
