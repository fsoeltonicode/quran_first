# Best-Practice Research References

**Prepared:** 27 December 2026  
**Purpose:** Record external sources used to improve Quran First specifications. Research references inform engineering and product decisions; they do not replace legal advice, platform policy approval, Quran expert review, or device evidence.

## Android platform and architecture

| Source | Why it matters | Application to Quran First |
|---|---|---|
| [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations) | Official guidance on layered architecture, repositories, unidirectional data flow and testability. | Maintain modular monolith; UI renders state from data/domain, repositories own data access; add domain use cases where complexity justifies. |
| [Android data layer](https://developer.android.com/topic/architecture/data-layer) | Repositories and data sources as data boundary. | Keep persistence, Quran content and capability state behind repository interfaces. |
| [Android modularization](https://developer.android.com/topic/modularization) | Tradeoffs and pitfalls of module splitting. | Start with a few logical modules/packages; do not create one Gradle module per feature prematurely. |
| [UsageStatsManager API](https://developer.android.com/reference/android/app/usage/UsageStatsManager) | App usage events and access requirements. | Treat foreground monitoring as an observation with lag/unknown states, not an app blocking API. |
| [Android special permission request flow](https://developer.android.com/training/permissions/requesting-special) | User explanation, Settings handoff, re-check on return and graceful degradation. | Ask in context, re-check capability every resume, respect denial/revocation. |
| [Android foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types) | FGS type definitions and constraints. | Do not declare arbitrary FGS type; any service requires a valid fit and notification. |
| [Android background-start restrictions](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start) | Starting FGS from background is constrained. | Do not assume a monitor service can always start or run from background. |
| [Android 15 behavior changes](https://developer.android.com/about/versions/15/behavior-changes-15) | Additional conditions for background FGS starts using SYSTEM_ALERT_WINDOW exemption. | A visible application overlay must already exist before relying on this specific exemption, absent another allowed exemption. |
| [Android 16 behavior changes](https://developer.android.com/about/versions/16/behavior-changes-16) | Current background task/JobScheduler behavior changes. | Include OS-version-specific job and background execution tests. |
| [Google Play FGS requirements](https://support.google.com/googleplay/android-developer/answer/13392821?hl=en) | FGS declaration and Play review expectations. | Review exact service purpose and declarations before depending on FGS. |
| [Google Play QUERY_ALL_PACKAGES policy](https://support.google.com/googleplay/android-developer/answer/10158779) | Broad package visibility is restricted. | Prototype narrow visibility and document why any broad query is indispensable. |
| [Google Play sensitive permissions and APIs](https://support.google.com/googleplay/android-developer/answer/16558241?hl=en) | Special access and sensitive API use require allowed purpose and disclosure. | Do not assume Usage Access/overlay package visibility is automatically approved. |
| [Prominent disclosure and consent best practices](https://support.google.com/googleplay/android-developer/answer/11150561?hl=en) | Disclosure must be in-app, clear and specific when required. | Explain what is accessed, why, what leaves device, and user controls before system handoff. |

## Quran data provenance

| Source | Why it matters | Application to Quran First |
|---|---|---|
| [Qur'an Kemenag API — LPMQ](https://quran-api.lpmqkemenag.id/) | Official registration and formal application process; activation then provides token/endpoints. | Request written commercial use, fee, cache/offline, redistribution, and page-map terms. No assumption that access is free. |
| [LPMQ official API overview](https://web.lpmqkemenag.id/berita-artikel/berita/api-qur%E2%80%99an-kemenag-jadi-jembatan-digital-akses-mushaf-standar-indonesia) | Describes API as raw JSON for official MSI Quran text, translation and tafsir. | Prefer source dataset with explicit version, manifest and checksums. |

## AI/ASR evaluation

| Source | Why it matters | Application to Quran First |
|---|---|---|
| [ASR data partitioning / speaker generalization](https://arxiv.org/abs/2208.12888) | Evaluation splits can overstate generalization when speakers/sessions overlap. | Keep speaker-disjoint and, where feasible, session-/passage-disjoint final test sets. |
| [On-device Quran recitation assessment research (2026)](https://aclanthology.org/2026.arabicnlp-main.30.pdf) | Reports resource-constrained Quran recitation assessment and real-world limitations. | Require broader ordinary-device recordings, noise robustness, subgroup reporting and performance measurements. |
| [Towards a Unified Benchmark for Arabic Pronunciation Assessment: Qur'anic Recitation as Case Study](https://www.isca-archive.org/interspeech_2025/elkheir25b_interspeech.pdf) | Quran pronunciation benchmark and known false-acceptance/task difficulty issues. | Use curated challenge data but supplement it with naturally occurring learner recordings. |
| [QuranLab engine calibration documentation](https://sdk.quranlab.ai/docs/engine) | Example of model confidence calibration and configurable strictness. | Calibration is a required method; do not copy vendor thresholds or imply vendor approval. |
| [Abdou Quran-ASR tiny model card](https://huggingface.co/Abdou/quran-asr-tiny) | Compact Quran-specific ASR candidate. | Evaluate for passage/content matching only; audit exact weights, data and asset rights. |
| [Abdou Quran-ASR small model card](https://huggingface.co/Abdou/quran-asr-small) | Larger accuracy/size comparator. | Compare on identical local partitions and target Android devices. |
| [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) | Local inference runtime candidate with mobile support. | Pin exact runtime release/native binaries and inspect for network behaviour. |

## Framework and runtime selection

| Source | Why it matters | Application to Quran First |
|---|---|---|
| [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations) | Current official UI/data architecture recommendations. | Compose, UDF, ViewModel, repositories, coroutines/Flow, lifecycle-aware collection. |
| [Compose UDF architecture](https://developer.android.com/develop/ui/compose/architecture) | State-down/events-up guidance. | Keep UI state and domain policy outside composables. |
| [Offline-first data architecture](https://developer.android.com/topic/architecture/data-layer/offline-first) | Local source-of-truth guidance. | Local data drives user-visible data and core offline reads. |
| [Room](https://developer.android.com/training/data-storage/room) and [DataStore](https://developer.android.com/topic/libraries/architecture/datastore) | Structured SQL versus small typed/key-value preferences. | Room + DataStore candidate split. |
| [Hilt for Android](https://developer.android.com/training/dependency-injection/hilt-android) and [Koin vs Hilt](https://insert-koin.io/docs/intro/koin-vs-hilt/) | DI graph construction, scopes and compile-time validation differences. | Manual constructor injection first; Hilt if complexity warrants; Koin alternative. |
| [sherpa-onnx Android](https://k2-fsa.github.io/sherpa/onnx/android/index.html) and [upstream source](https://github.com/k2-fsa/sherpa-onnx) | Android offline ASR integration and runtime source. | First local ASR runtime candidate; pin exact artifact and ABI. |
| [ONNX Runtime Mobile](https://onnxruntime.ai/docs/tutorials/mobile/) | Model optimization, execution providers and binary-size guidance. | CPU/XNNPACK baseline; hardware execution providers only after measurement. |
| [LiteRT Android](https://ai.google.dev/edge/litert/android) | Alternative Android inference runtime and delegates. | Compare only if model conversion and numerical parity are demonstrated. |
| [Abdou Quran-ASR tiny](https://huggingface.co/Abdou/quran-asr-tiny) and [small](https://huggingface.co/Abdou/quran-asr-small) | Direct ONNX artifacts compatible with sherpa-onnx Zipformer CTC; publisher model cards document limits. | Candidate models; bare Uthmani letters are not tajwid/harakat assessment. |

## Indonesian privacy law and compliance

| Source | Why it matters | Application to Quran First |
|---|---|---|
| [UU No. 27 Tahun 2022 — BPK legal database](https://peraturan.bpk.go.id/Details/229798/uu-no-27-tahun-2022) | Official status and text entry for Indonesia's PDP Law. | Legal/privacy owner maps each purpose, lawful basis, rights, security and incident handling. |
| [JDIH Komdigi — UU PDP](https://jdih.komdigi.go.id/produk_hukum/view/id/832/t/undangundang+nomor+27+tahun+2022) | Government legal-document source. | Prefer official legal text over summaries. |
| [PP No. 33/2026 overview — PwC Indonesia](https://www.pwc.com/id/en/pwc-publications/services-publications/digital-publications/government-regulation-33-2026-personal-data-protection.html) | Secondary legal update reporting a 16 January 2027 effective date. | Verify final official Gazette/JDIH version and transition requirements before that date and before product release; not a substitute for legal advice. |

## Research hygiene

- A source URL does not prove the current version is still applicable; re-check official pages at implementation and store submission.
- Product policy, Android API capability, and Google Play acceptance are separate questions. API availability does not equal Play approval.
- An ASR benchmark does not establish Tajweed or religious correctness.
- A public repository does not establish commercial redistribution rights for weights, tokenizers, datasets or derived assets.
- No external research changes Quran First's no-cloud-audio, no-hidden-recording, local-first, no-telemetry baseline.
