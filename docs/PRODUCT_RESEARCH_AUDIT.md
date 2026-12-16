# Product Research Audit — Quran First

**Audit date:** 16 December 2026  
**Purpose:** Re-evaluate product and technical decisions captured in the owner conversation against research, Android platform documentation, upstream SDK evidence, and Google Play policy.

> Owner preferences remain product constraints. Research assesses feasibility, likely behavior, risks and validation needs; it does not override explicit preferences without a strong reason.

## Executive conclusion

The repository is still a documentation-only foundation. PR #1 contains 14 documentation files. There is no Android source code, Gradle project, automated test suite, GitHub Actions workflow or APK yet. No workflow run is attached to the current PR head.

The product direction is coherent enough to begin a carefully scoped Android project foundation, but three high-risk areas must be treated as blockers before promising a finished app:
1. Google Play eligibility for AccessibilityService-based app interception and broad installed-app discovery.
2. Reliable stopping of third-party audio before microphone capture.
3. Quran recitation recognition quality and the exact supported use case of the pinned SDK on physical devices.

## Audit of owner decisions

| Decision | Research assessment | Recommendation / status |
|---|---|---|
| Android-only, consumer self-control | Product positioning, not an empirical claim. Keeps MVP focused. | KEEP. |
| Kotlin | Reasonable native Android implementation choice; does not establish user value by itself. | KEEP. |
| Protected apps include social/video, games and film/drama streaming | Matches owner intent. Categories are product requirements, not research conclusions. | KEEP; build an editable curated list and validate coverage. |
| Recommended apps + search for other installed apps | Valuable UX, but broad installed-app visibility is sensitive. Android 11+ filters visibility. Google Play only permits QUERY_ALL_PACKAGES for eligible core uses such as device search, antivirus, file managers and browsers; app-blocking is not explicitly listed. Alternative ways that approximate broad visibility can also be restricted. | HIGH RISK. Start with a curated package allowlist and narrowly scoped visibility. Do not add QUERY_ALL_PACKAGES or simulate broad discovery until policy review confirms an acceptable route. Custom search may need to be limited. |
| One successful tilawah opens every selected target app | Explicit owner preference; not a claim supported by behavioral research. A shared grant is simpler and consistent. | KEEP; test that users understand one shared allowance applies to all selected apps. |
| Timer starts immediately at successful completion and runs while idle | Explicit owner preference. It is a strict elapsed-time rule; it can mean time is consumed before the person uses it. | KEEP; persist absolute expiry rather than decrement-only counters. Reboot, force-stop and clock changes still need specification and tests. |
| Presets 15/30/60/120 minutes; custom 1–30 minutes | Custom limit and longer presets are technically possible but create an asymmetry: 60/120 can be selected only through presets, not entered manually. No research establishes these exact values as optimal. | KEEP AS RECORDED FOR NOW. Make clear that custom input is capped at 30 while longer options are preset-only. Re-evaluate in usability testing; do not silently reinterpret the owner's 30-minute answer as a total cap. |
| Ayah presets 3/5/10 plus free numeric input | User control and self-set goals align with habit-support patterns. No reviewed study establishes these exact ayah counts as optimal. | KEEP. Validate input boundaries and passage handling before implementation. |
| Initial ayah default = 3 | General default research shows defaults influence choices, but effects vary by context. No direct evidence compares 3 vs 5 vs 10 ayat for app-blocking or Qur'an habit apps. The UPI survey of 54 respondents only indicates varied Qur'an-app use frequency; it does not identify an ideal target. | KEEP AS A TESTABLE PRODUCT HYPOTHESIS, NOT A SCIENTIFIC OPTIMUM. Set 3 initially because it is the smallest owner-approved count preset, not because it guarantees the shortest session. Ayah lengths vary substantially, so three ayat can represent very different reading effort and time depending on the passage. Remember the user's later choice. Measure first-session completion, opt-out and repeat use in consented/local-first tests. |
| Sequential ayah cursor and only completed ayat advance | Strong deterministic integrity principle; essential to prevent partial attempts from skipping content. SDK position events alone are not proof of completion. | KEEP; validator requires Quran reference/version pinning and explicit uncertainty handling. |
| Tilawa v3 Full SDK 2.4.0 | Upstream Android README labels the SDK Experimental; Quickstart defaults to Lite; Full must be requested explicitly. Telemetry is ON by default and must be explicitly set OFF. Input recommendation is mono 16 kHz. Model files are cached and hash-checked; first use downloads model/reference. | POC CANDIDATE ONLY. Verify exact Kotlin API at pinned tag, runtime Full model ID, telemetry-off network behavior, license/attribution, cached/offline operation and device performance. |
| Tilawa recognition is enough to decide unlock | Not supported. Upstream model-card reports evaluation-specific measures on held-out learner data, not a universal guarantee that every recitation/ayah was correctly read. Its stated use is following recitation and flagging memorization mistakes; it is not a religious authority. Limitations include Hafs reference, mostly adult data, and reduced performance with noise, echo and fast recitation. | DO NOT UNLOCK from a raw model position or single event. Use Quran First validator, conservative completion criteria, friendly retry and physical-device evaluation. Position the model as a technical passage/progress tracker, never as a religious verdict or certification. Do not claim tajweed assessment with Pronunciation Mode OFF. Clarify whether users read from a physical mushaf, on-screen ayah text, or memory; the current Memorization mode means a declared passage is tracked and does not by itself establish that the user must memorize. |
| AccessibilityService + accessibility overlay for blocker | Android provides event and overlay APIs, but this is not a package-suspension API or an unbreakable system lock. Google Play says only apps whose primary purpose supports people with disabilities may set isAccessibilityTool=true. Other uses need clear in-app disclosure, affirmative consent and Play Console declaration/review. Approval is not guaranteed. | POC ONLY. Never set isAccessibilityTool=true for this consumer app. Keep exits, Settings, emergency/system navigation and disable/uninstall under user control. Prepare a fallback if Play policy rejects the use case. |
| Audio from target app must stop before mic starts | Important product requirement. Android Audio Focus is cooperative; older apps can ignore it. Android 15 targeting API 35+ requires the caller to be the top app or an eligible foreground service to request focus; Android 17 adds further background-audio lifecycle restrictions. Android 14+ restricts microphone foreground-service starts from background because mic permission is while-in-use. | KEEP REQUIREMENT. Start visible Recitation Activity from user action, inspect focus result/callback, attempt only safe targeted pause, and keep mic OFF until target audio is stopped or user manually confirms stop. Never claim universal mute. |
| Local-first, no account/backend, no uploaded audio/transcripts/app inventory | Strong privacy principle and consistent with expectations for sensitive religious/audio data. | KEEP. Audit actual SDK network traffic; Tilawa telemetry must be OFF. First-run model/reference download still requires network unless assets are bundled. |
| User may disable/revoke/uninstall; no anti-disable/root/DPC | Preserves autonomy and avoids managed-device enforcement. Fits consumer self-control boundaries. | KEEP. The intervention can be firm at the point of distraction without trying to seize device control. |
| minSdk API 24 / Android 7.0 | Tilawa 2.4.0 sets minSdk 24 due to ONNX Runtime. This is a dependency floor, not device compatibility proof. | POC-ONLY. API 24/25 must pass end-to-end physical testing; raise minimum if not. |

## Research synthesis

### Digital self-control and friction
- A systematic review of 28 interventions found mixed effects and low overall confidence because studies were often small, short and context-specific. Pure awareness/usage visualizations were often weak. Blocking/friction worked better when it was not trivial to dismiss; studies also found users preferred some ability to negotiate a block rather than only time-based blocking.
- A 2023 meta-analysis of digital self-control tools estimated a small-to-medium reduction in time spent (Hedges g about 0.47 across 7 studies, 255 participants), with limited/short study durations. This supports testing a meaningful gate, not promising lasting habit change.
- A randomized field experiment (N=112) found grayscale design friction reduced objective screen time immediately; time-limit goal setting produced smaller, more gradual change. It did not find immediate causal gains in wellbeing or academic performance.
- A systematic review of 41 digital behavior-change studies found self-monitoring, goal setting and prompts/cues were commonly used. Those studies were mainly physical-activity interventions, so this is adjacent evidence, not direct proof for Qur'an recitation.
- Product implication: use clear self-set targets, a purposeful gate, understandable feedback and respectful retry. Do not rely on charts/stats alone or claim the app will permanently cure scrolling.

### Qur'an app use and trust
- A 2024 UPI student sample (54 respondents) reported varied Qur'an-app usage frequency. It is small and population-specific, and does not determine the ideal ayah target.
- A 2026 survey of 140 active Quranly users found application features associated with user satisfaction and trust; the paper highlights reliability, content credibility and consistency. It is a study of active users and satisfaction—not a controlled test of habit formation or ideal ayah count.
- Product implication: Qur'an reference accuracy, reliable recitation behavior, clear privacy and trustworthy feedback matter more than adding gamification early.

### Android and distribution constraints
- Android 11/API 30+ filters app visibility by default. Targeted queries entries can expose known packages/intent matches; QUERY_ALL_PACKAGES is a restricted permission. Google Play says installed-app inventory is personal/sensitive data and lists specific permitted core uses; a consumer app blocker is not explicitly listed.
- AccessibilityService use in a general consumer app is not automatically prohibited, but requires accurate disclosure, affirmative consent and Play declaration/review. It cannot be declared an accessibility tool unless the app's primary purpose is helping people with disabilities.
- Microphone permissions and foreground-service rules depend on visible lifecycle. Quran First must not rely on starting microphone work from a background service.

### Recitation engine
- The pinned dev.tilawa:tilawa-android:2.4.0 README calls the SDK Experimental, states minSdk 24, recommends 16 kHz mono, and says telemetry is enabled by default unless explicitly disabled.
- Its Quickstart uses Lite by default. Full needs an explicit tier choice and runtime identity check.
- The v3 model card describes a 68.1 MB Full model and 24.9 MB Lite model, both CC BY 4.0; SDK code is MIT. The Android artifact adds substantial native ONNX Runtime size per ABI. Use ABI-specific APKs/App Bundle for distribution.
- Evaluation results are dataset/task-specific; they must not be described as overall accuracy or proof every ayah completion will be detected. Model-card limitations include Hafs-only reference and evaluation skew toward adult reciters; noisy/echoey/fast recitation can reduce performance.
- Alternative reviewed: Quran-Lab TajweedFormer Android 4.x is Android 8/API 26+, requires a vendor key/lease and sends anonymous usage/failure telemetry; its NPL license forbids charging for the SDK or any feature it powers. It is not a drop-in substitute for Quran First's privacy/monetization requirements without a separate licensing and data-flow decision.

## Decisions to keep separate from research

Research cannot decide the owner's values or intended trade-offs. Keep these as explicit owner constraints unless changed: Android-first; general consumers; selected categories; all selected apps share one unlock; timer starts immediately; local-first; users retain device control; use Kotlin. Record exact options and assumptions; do not present them as empirically optimal.

## Additional product specification gap\n\nThe current technical choice is Tilawa Memorization mode with a declared passage. That describes how the engine tracks a specific sequence; it does not settle the reader experience. Before polishing recitation UX, define whether the user can read from a physical mushaf, read ayah text shown by Quran First, recite from memory, or use any of these. Do not market the engine as a tajweed grader or judge of religious correctness. Ayah-count targets are not equivalent to fixed reading time; very long and very short ayat make session effort variable.\n\n## POC gates before full implementation

1. **Distribution/policy spike:** obtain a clear path for AccessibilityService disclosure/declaration and installed-app picker visibility; determine whether Google Play distribution is viable. Do not code broad permissions speculatively.
2. **Blocker spike:** test target package detection, gate overlay, visible activity transition, Settings/Home/Back and disable recovery on physical OEM devices.
3. **Audio/mic spike:** test target audio pause/focus and PiP for TikTok/Instagram/YouTube/streaming apps; mic remains OFF when audio status is uncertain.
4. **Tilawa spike:** pin SDK/model/reference hashes; prove Full runtime identity; prove telemetry OFF; test first download/cache/offline, API 24/25 and current Android physical devices; measure false warnings/missed warnings, latency, RAM, battery and audio quality.
5. **Qur'an/validator spike:** test recitation in supported Hafs mode with adult and diverse reciters, noise conditions and surah boundaries; never label outputs as a religious verdict.
6. **Timer/unlock spike:** shared unlock, immediate start, idle expiry, persistence after process death/reboot, wall-clock changes and force-stop.
7. **User validation:** conduct small consented usability tests with new and experienced readers. Test onboarding comprehension, time-to-first-success, retries, disabling and whether 3 ayat feels approachable. Treat pilot results as directional, not population estimates.

## Sources reviewed
- Jachimowicz et al. (2019), meta-analysis of 58 default studies (n=73,675): https://www.cambridge.org/core/journals/behavioural-public-policy/article/when-and-why-defaults-influence-decisions/67AF6972CFB52698A60B6BD94B70C2C0
- Biedermann et al. (2021), systematic review of digital self-control interventions: https://onlinelibrary.wiley.com/doi/10.1111/jcal.12581
- Roffarello & De Russis (2023), systematic review and meta-analysis of digital self-control tools: https://dl.acm.org/doi/full/10.1145/3571810
- Zimmermann & Sobolev (2023), randomized field experiment (N=112): https://pubmed.ncbi.nlm.nih.gov/36577008/
- Zhu et al. (2024), systematic review of digital behavior-change intervention design (41 studies): https://www.jmir.org/2024/1/e54375/
- Maulana et al. (2024), Digital Al-Qur'an application use frequency among UPI students: https://journal.uinsgd.ac.id/index.php/atthulab/issue/download/1204/pdf_3
- Hamas et al. (2026), Digital Quran Application Features and User Satisfaction (140 active Quranly users): https://doi.org/10.21070/acopen.11.2026.13594
- Android package visibility: https://developer.android.com/training/package-visibility/declaring
- Google Play QUERY_ALL_PACKAGES policy: https://support.google.com/googleplay/android-developer/answer/10158779
- Google Play AccessibilityService policy: https://support.google.com/googleplay/android-developer/answer/10964491
- Android foreground-service/microphone restrictions: https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
- Android audio focus: https://developer.android.com/media/optimize/audio-focus
- Android 15 audio focus behavior: https://developer.android.com/about/versions/15/behavior-changes-15
- Android 17 background audio: https://developer.android.com/about/versions/17/changes/bg-audio
- Tilawa Android v2.4.0 README: https://github.com/yazinsai/tilawa/blob/v2.4.0/packages/tilawa-android/README.md
- Tilawa v3 model card: https://github.com/yazinsai/tilawa/blob/main/docs/model-card.md
- Quran-Lab TajweedFormer Android SDK: https://github.com/Quran-Lab/tajweedformer-android

## Audit status

This document is a research audit, not a Play policy approval, religious assessment, device-compatibility certificate, or implementation test report. Claims must be refreshed at release because Android and Play requirements change.
