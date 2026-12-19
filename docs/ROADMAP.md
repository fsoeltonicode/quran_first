# Roadmap and Phase Plan

Fase selesai bila exit criteria dibuktikan dan deliverable diterima pemilik.

| Fase | Lingkup | Exit criteria |
|---|---|---|
| 1. Baseline audit | Akses, repo, files, branches, commits, build/test/CI state. | Selesai 16 Des 2026: repo kosong. |
| 2. Documentation foundation | Brief, agent rules, requirements, architecture, keputusan, technical evidence, product research audit, workflow, QA, templates. | Dokumentasi dan audit riset tersedia; keputusan owner, hipotesis, risiko policy, serta gerbang POC terpisah jelas. |
| 3. Android project foundation | Implementasi shell Kotlin satu modul, Gradle config, identitas resmi dan Compose sementara pada PR #4. | **IMPLEMENTASI + CI PASS**: clean CI build, 2 unit tests, lint (8 warning triaged), merged manifest audit dan 2 instrumented tests Android 36 lulus. **EXIT BELUM DITUTUP**: uji HP fisik pemilik, review/approval PR #4 dan reproduksi lokal masih pending; minSdk 24 tetap POC-only. |
| 4. CI/CD foundation | Dua workflow GitHub Actions untuk toolchain smoke dan app validation; artifact/report upload pada PR #4. | **BASELINE CI PASS** pada run #50067775663/#50067775676; commit, run, artifact dan APK SHA-256 dapat ditelusuri. Branch protection, required-check rules, secret scanning, release signing dan release automation belum diverifikasi. |
| 5. Baseline APK | Debug QA APK shell minimal dan test startup/interaksi pada emulator. | **PARTIAL**: QA APK artifact `17122707448` dibangun; 2 UI tests Android 36 PASS. Pemilik belum menguji instalasi/startup/close/relaunch pada HP fisik atau memberi sign-off. |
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


## Current Phase 3 verification — 19 December 2026

Implementasi shell Fase 3 tersedia di branch `feat/android-project-foundation`, PR [#4](https://github.com/fsoeltonicode/quran_first/pull/4), status OPEN/DRAFT/NOT MERGED. `main` belum berisi implementasi ini. Toolchain smoke [run #50485620175](https://github.com/fsoeltonicode/quran_first/actions/runs/50485620175) dan dependency/license/OSV audit [run #50485620560](https://github.com/fsoeltonicode/quran_first/actions/runs/50485620560) berstatus SUCCESS pada source SHA `3b99b3853e0d7cd8dc4313e377f130ce4cd109be`. Android app validation pada SHA tersebut sudah melewati build, unit test, lint, manifest, checksum dan upload artifact; emulator test sedang divalidasi ulang pada run terbaru.

Bukti: `:app:assembleDebug`, dua JVM unit tests, lint (8 warning yang ditriage), merged manifest audit, dan dua instrumented UI tests Android 36 lulus. APK QA artifact `17122707448`, SHA-256 `03d80ec3e4315edb017583e1872d29dbb58980028bba4780898097bc79e937ae`. Instrumented XML report artifact `17124991103` menunjukkan 2/2 tanpa failure.

P3-06 PASS untuk app classpath: SBOM 260 komponen, 132 baris license inventory tanpa lisensi kosong, OSV exit code 0/tanpa temuan setelah remediasi dependency test-only. P3-07 dokumentasi GitHub-only sudah diselaraskan; run final perlu menyelesaikan instrumented emulator test pada SHA terbaru. Fase 3 belum formally CLOSED karena uji manual HP fisik dan approval/merge pemilik pending. Android Studio lokal dan reproduksi kontributor kedua bukan prasyarat model GitHub-only. minSdk 24 tetap POC-ONLY. Fitur blocker, app picker, audio/microphone, Tilawa, validator, unlock dan timer belum termasuk implementasi shell.
