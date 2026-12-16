# Roadmap and Phase Plan

Fase selesai bila exit criteria dibuktikan dan deliverable diterima pemilik.

| Fase | Lingkup | Exit criteria |
|---|---|---|
| 1. Baseline audit | Akses, repo, files, branches, commits, build/test/CI state. | Selesai 16 Des 2026: repo kosong. |
| 2. Documentation foundation | Brief, agent rules, requirements, architecture, decisions, evidence, workflow, QA, templates. | Dokumentasi PR direview/diterima. |
| 3. Android project foundation | Minimal Kotlin app, build config, proposal package ID, conventions. | Build/install pada baseline device; test runnable. |
| 4. CI/CD foundation | GitHub Actions build/lint/unit tests/artifact; PR workflow dan repository protection. | PR checks jalan; APK QA dapat diunduh/ditelusuri. |
| 5. Baseline APK | Build/test app shell minimal. | Pemilik konfirmasi startup/basic navigation. |
| 6. Blocker spike | Accessibility event, package detection, overlay, Activity transition. | Device report; policy/lifecycle risk ditinjau. |
| 7. Audio spike | Audio Focus, mic lifecycle, manual fallback. | TikTok/Instagram pada HP fisik diuji. |
| 8. Tilawa integration | Pin SDK/model, Full tier, telemetry OFF, download/cache, event bridge. | Integration tests dan device performance test. |
| 9. Quran logic & unlock | Cursor, passage builder, completion validator, timer. | Unit edge tests dan semantics disetujui. |
| 10. Full integration | Blocker, Activity, audio, Tilawa, cursor, validator, unlock. | End-to-end lulus; owner test alur penuh. |
| 11. Device QA | OEM matrix, lifecycle, privacy, battery, performance, stability. | Compatibility/limitations jelas; blockers ditutup. |
| 12. Release candidate | Policy, privacy, license, security, signing, release build. | Checklist disetujui. |
| 13. Final release | Versioned artifact dan paket distribusi. | Owner approval/distribution readiness. |

## Dependency rules
- Jangan membangun blocker lengkap sebelum intersepsi/overlay terbukti pada HP nyata.
- Jangan klaim audio mute sebelum diamati pada app/device/OS bernama.
- Verifikasi exact Tilawa API dan Full tier sebelum UX final.
- Jangan finalisasi unlock sebelum semantik produk disetujui.
- Jangan rilis sebelum Accessibility policy, disclosure, consent, permission, licenses, dan privacy review selesai.
