# AI Recitation Verification Specification

**Status:** Initial draft  
**Product:** Quran First  
**Parent documents:** [Product Vision](01-product-vision.md) · [Product Requirements](03-product-requirements.md) · [Technical Architecture](05-technical-architecture.md) · [Quran Data & Progress Specification](06-quran-data-progress-specification.md)

## 1. Purpose

This document defines how Quran First should capture, evaluate, and explain a user's Quran recitation for tilawah and memorization activities.

The system is intended to provide helpful, bounded feedback about a submitted recitation. It is not a religious authority, a substitute for a qualified Quran teacher, or a judgement of the user's intention, piety, or spiritual reward.

This document defines the verification pipeline, result types, privacy boundaries, quality evaluation, and release gates. It does not select a final model, establish numerical qualification thresholds, or approve any tajwid category that has not been validated for the intended users and devices.

## 2. Confirmed direction and guardrails

The verification system must preserve these current product decisions:

- **Initial recitation tradition:** Hafs 'an 'Asim.
- **Quran reference:** the selected content direction is Mushaf Standar Indonesia (MSI) type Usmani, with Qur'an Kemenag API/LPMQ as the preferred authoritative provider subject to the no-fee and data-use confirmation gate in Document 6.
- **On-device processing:** audio capture, feature processing, model inference, alignment, and verification decisions are intended to happen on the user's device.
- **No cloud audio inference:** Quran audio must not be sent to a server for transcription, recognition, comparison, scoring, or model inference.
- **No hidden recording:** microphone capture must begin only after a clear user action and a visible recording state.
- **Separate responsibilities:** the verifier returns a structured assessment. The application layer applies the approved qualification policy. The verifier does not directly unlock apps, show/hide overlays, or change focus timers.
- **Honest uncertainty:** an unclear recording or ambiguous model result must produce an uncertain or technical-failure result, not an invented pass/fail conclusion.
- **No unsupported religious ruling:** the app must not label a user's recitation invalid in a religious or legal sense based only on automated signals.
- **No premature model commitment:** no model, model runtime, threshold, or third-party SDK is selected for production by this document.

## 3. What the verifier is expected to evaluate

The system should keep three different questions separate.

### 3.1 Passage/content match

Did the user's recitation correspond to the selected passage, in the expected order, without a clearly detected omission, substitution, insertion, or unintended repetition that violates the approved task rules?

This is the core requirement for identifying whether the selected passage was recited.

### 3.2 Pronunciation and recitation signals

Can the system detect specific acoustic or phonetic signals that may help the user notice a pronunciation difference?

Potential signal categories include:

- consonant substitution, deletion, or insertion;
- vowel substitution, deletion, or insertion;
- short-versus-long vowel or madd duration;
- shadda/gemination;
- selected articulation or recitation features such as qalqalah, ghunnah, and tafkhim.

These are candidate categories, not a commitment that all of them will be scored in the first release. Each category must have evidence that it works for the intended population and recording conditions before the app presents it as a reliable correction.

### 3.3 Completion and qualification

Did the submitted activity meet the product's explicitly approved qualification policy?

The verifier's recognition output is not itself the final app-unlock decision. The application layer must combine the assessment with the approved rules for passage completion, confidence, retries, and any allowed exceptions.

A model must not be asked to invent a religious ruling or silently decide what degree of recitation imperfection is acceptable.

## 4. Activity-specific behavior

### 4.1 Tilawah

For a tilawah activity:

1. The user selects a passage using the passage-selection rules in Document 6.
2. Quran First loads the matching canonical reference from the approved Quran edition.
3. The user starts recording through a clear action.
4. The app captures the recitation and processes it locally.
5. The verifier aligns the recitation with the selected passage and returns supported observations.
6. The application layer applies the approved tilawah qualification policy.
7. Quran First displays the outcome and, where evidence is sufficient, concise feedback for the relevant part of the passage.

The app must not require the verifier to infer which surah or ayah the user intended when the user has already selected a passage. The selected passage is the expected reference.

### 4.2 Memorization

For a memorization activity:

1. The user selects the passage to be submitted.
2. Quran First supplies that passage reference to the verifier.
3. The user recites and submits the passage.
4. Audio is captured and evaluated locally against the selected passage.
5. The app reports whether the expected passage could be matched and whether the activity qualifies under the approved memorization policy.

The verifier should not depend on the passage text being displayed to the user during recitation. Whether the UI hides the text, reveals it after submission, or offers other study aids is a UI/UX decision for Document 8.

### 4.3 Shared verification engine

Tilawah and memorization may share the same local audio and model pipeline, but the application must preserve their activity type and qualification policy separately.

A successful memorization submission must not advance tilawah progress. A successful tilawah activity must not advance memorization progress.

## 5. Proposed verification pipeline

The following is a logical sequence. The implementation may combine or reorder internal stages where model evidence supports it, but it must preserve the user-visible behavior and privacy guarantees.

1. **User-initiated capture:** request microphone access when needed, show a recording indicator, and capture only for the active task.
2. **Input validation:** detect silence, clipping, very low volume, severe noise, unsupported duration, and other conditions that prevent reliable evaluation.
3. **Audio preparation:** convert the captured signal to the sample format required by the selected local model. Do not assume a fixed sample rate or channel format until the model is selected.
4. **Voice/activity segmentation:** identify speech regions and suitable boundaries without silently discarding recited words or legal pauses.
5. **Local acoustic/phonetic inference:** produce observable sound units, timing, confidence, or other outputs supported by the selected model.
6. **Reference alignment:** compare those outputs with the expected sequence for the selected MSI Usmani passage, using approved pause/waqf variants and passage boundaries.
7. **Error-signal analysis:** identify only those differences supported by a validated model head and an approved threshold/calibration policy.
8. **Qualification policy:** determine whether the task qualifies, does not qualify, is uncertain, or failed technically.
9. **User feedback:** explain the outcome with bounded language and supported locations in the passage.
10. **Temporary-data cleanup:** release in-memory audio buffers and temporary files according to the approved retention policy.

The system must not use an unconstrained language model to rewrite, autocomplete, or silently correct the words the user actually recited. If the system cannot distinguish the spoken sequence from an expected sequence, it must report uncertainty.

## 6. Reference alignment requirements

### 6.1 Canonical expected passage

The verifier must receive a canonical passage reference from the Quran content repository, not a display string copied from a UI widget.

The reference must identify:

- Quran edition and content version;
- surah and inclusive ayah range;
- the expected Hafs 'an 'Asim reading sequence;
- any approved legal pause/waqf variants; and
- the relevant passage boundaries.

Document 6 owns the canonical source, edition, passage identity, and page-to-ayah mapping.

### 6.2 Preserve recited evidence

The alignment process must evaluate what the user actually said. It must not let a text language model or Quran language prior make an incorrect or omitted sound appear correct simply because the expected verse is known.

The implementation should preserve enough evidence to distinguish:

- a clearly aligned expected passage;
- a likely omission or substitution;
- an insertion or repetition;
- a legal pause or resumption;
- an unclear or incomplete attempt; and
- a mismatch between the selected reference and the audio.

### 6.3 Waqf and accepted variants

The system must not penalize a user merely for using a pause that is accepted by the approved reference policy. The expected-sequence data must include validated pause/waqf variants where applicable.

The exact set of accepted pause forms and how a user resumes after a pause must be specified and reviewed by qualified Quran experts. It must not be improvised by the model at runtime.

### 6.4 Passage boundaries and completion

The app must distinguish a recitation that covers the full selected passage from a recording that stops early or contains only a partial submission.

The minimum completion behavior for short pauses, breathing, interrupted recording, and resubmission remains to be approved. A partial activity must not silently be recorded as a fully completed passage.

## 7. Result model

The system should separate raw model output, assessment findings, and the final application qualification decision.

### 7.1 Required top-level outcomes

| Outcome | Meaning | Can unlock selected apps? |
|---|---|---|
| **QUALIFIED** | The activity meets the approved qualification policy with sufficient evidence. | Yes, subject to the separate focus-controller confirmation that the overlay has been hidden and the app is usable. |
| **NOT_QUALIFIED** | The available evidence shows that the activity did not meet the approved task policy. | No. |
| **UNCERTAIN** | The system cannot reliably determine whether the activity qualifies. | No. |
| **TECHNICAL_FAILURE** | Capture, audio quality, model execution, reference loading, or another technical step prevented a valid assessment. | No. |
| **CANCELLED** | The user cancelled before a qualifying result was produced. | No. |

The verifier must not return QUALIFIED solely because it recognized some of the selected passage. Passage completion and the approved qualification policy must also be satisfied.

### 7.2 Supporting assessment fields

A structured assessment may include:

| Field | Purpose |
|---|---|
| Activity ID and type | Links the assessment to tilawah or memorization attempt. |
| Passage reference | Identifies the exact Quran edition, surah, and ayah range. |
| Outcome | One of the top-level outcomes above. |
| Passage coverage | Indicates which expected portions were aligned, unclear, or not detected. |
| Findings | List of supported observations, each linked to a passage location or time range. |
| Confidence/calibration state | Indicates whether the result is within a validated operating range. |
| Input quality status | Explains whether noise, clipping, silence, or another input issue affected the result. |
| Model ID and version | Identifies the exact model build used. |
| Reference version | Identifies the content and expected-sequence version. |
| Qualification policy version | Identifies the product rules that produced the final outcome. |
| Processing metadata | Minimal duration/performance diagnostics, without raw audio. |

The implementation must not expose raw logits or model-specific tensors as user-facing explanations. Detailed diagnostics may be retained locally only when justified and defined by the privacy specification.

### 7.3 Feedback language

Feedback should be respectful, specific, and appropriately cautious.

Preferred examples:

- "Bacaan belum dapat diperiksa dengan jelas. Coba rekam ulang di tempat yang lebih tenang."
- "Ada bagian yang belum cocok dengan ayat yang dipilih. Periksa kembali bagian yang ditandai."
- "Bagian ini belum bisa dinilai dengan yakin. Coba ulangi."
- "Bacaan berhasil diperiksa dan memenuhi ketentuan sesi ini."

Avoid definitive religious or personal judgments such as "bacaan Anda salah menurut agama", "Anda tidak bisa membaca Al-Qur'an", or claims that an automated result proves religious validity.

The exact Indonesian wording and feedback detail belong in Document 8.

## 8. Qualification policy and unresolved rules

The numerical thresholds and exact qualification policy are **OPEN**. The product must not choose them based solely on a model vendor's default settings.

Before implementation is considered production-ready, the product and qualified reviewers must decide:

- what counts as completion of the selected passage;
- which detectable content differences prevent qualification;
- whether and how pronunciation observations affect qualification;
- which tajwid-related categories are feedback-only versus qualification-relevant;
- how legal waqf and resumption are handled;
- how partial completion is treated;
- how many retries are allowed and whether a retry starts a new attempt;
- how low-confidence findings are handled;
- what happens when the model cannot evaluate one word or ayah; and
- whether the user may proceed with an activity that has been recorded but does not unlock selected apps.

Do not assume that all pronunciation deviations should automatically prevent temporary access. That is a product and religious-review decision, not an inference-engine default.

The system must use UNCERTAIN where the evidence is insufficient. A conservative confidence threshold must be calibrated against the intended user population, not chosen to maximize the apparent pass rate.

## 9. Candidate model and runtime evaluation

No model or runtime is selected for production by this document.

### 9.1 Candidate: TajweedFormer V4

TajweedFormer V4 is a relevant candidate for a controlled prototype because its published model card describes a streaming, on-device model for Quran recitation in Hafs 'an 'Asim. The model exposes phonetic/token and timing-related outputs, while the application is responsible for comparing those outputs with the expected passage and constructing feedback.

However, its published evidence also describes significant limitations: shadda scoring is disabled, qalqalah is experimental, ghunnah and tafkhim have no validated thresholds in the release, and phone recordings show higher false-flag rates than studio recordings. These claims are vendor-published measurements and must be independently reproduced on the Quran First target population and devices.

The model's published **Quran-Lab No-Profit License 1.3** permits use through its SDK but prohibits charging for the model, access to it, or features it powers; it also restricts extracting, converting, or bundling the model and prohibits using the model or its outputs to train another model. The SDK downloads its model from Quran Lab's servers, requires a first connection, may update in the background, and reports anonymous usage/failure telemetry. Its documentation says recitation audio is shared only when a learner agrees to share it.

Therefore, this candidate may be evaluated in a prototype, but it MUST NOT be selected for production until all of the following are confirmed:

- the no-profit license is compatible with Quran First's intended distribution and business model;
- the SDK's optional audio sharing can be disabled or never invoked so Quran audio is never uploaded;
- the required telemetry is compatible with Quran First's privacy requirements and can be disabled where required;
- its first-download and update behavior is acceptable for the offline experience;
- its performance and calibration are independently validated on adult Indonesian reciters using ordinary Android phones; and
- its passage-reference and legal-pause assumptions can be reconciled with the selected MSI Usmani reference.

A model card or an SDK's use of the words "on-device" and "free" does not, by itself, establish fitness for this product.

### 9.2 Runtime candidates

Possible on-device runtimes include:

- **LiteRT:** an Android-oriented inference runtime with CPU and hardware-acceleration options. The current documentation recommends the newer CompiledModel API for modern deployments. It is a runtime option, not a Quran recitation model.
- **sherpa-onnx / ONNX Runtime:** supports offline inference and Android deployment for compatible models. It is a runtime/toolchain option, not proof that a suitable Hafs-specific verifier is available.

The final runtime must be selected only after the model format, Android support range, model license, hardware compatibility, offline behavior, app size, and measured performance are known.

### 9.3 Model-selection rule

A candidate model is eligible for production only if:

1. its license and commercial/use restrictions are compatible with the approved product model;
2. it can run locally without sending Quran audio to a server;
3. its required network behavior and telemetry are transparent and acceptable;
4. its reference assumptions match the approved Quran edition and Hafs 'an 'Asim target;
5. its error detection is independently validated on real target users and mobile recordings;
6. its performance fits the agreed supported-device baseline; and
7. it can return sufficient evidence for the product to distinguish pass, fail, uncertain, and technical failure.

If no candidate passes, the team must reduce the verification scope, develop/train a suitable model under approved data rights, or delay automated qualification. Do not replace this decision with a generic cloud speech API.

## 10. Validation dataset and evaluation method

A model must be evaluated on recordings representative of the adults who will use Quran First, not only on studio recordings or a dataset that overlaps with model training.

### 10.1 Data collection

Any recordings collected specifically for development or testing must use explicit consent and a documented purpose. They must be stored with access controls, have a defined deletion date, and not be reused for model training unless that separate use has been approved.

The validation set should include:

- adult Indonesian speakers with different levels of Quran recitation experience;
- a range of Indonesian regional accents and speaking/recitation characteristics;
- different voice characteristics;
- different ordinary Android phone microphones;
- quiet and realistic home environments with background noise;
- near/far microphone positions and normal recording-volume variation;
- short and longer selected passages; and
- examples of accepted waqf, pauses, and resumptions reviewed by qualified annotators.

The dataset must not be limited to one reciter, one phone, one room, or clean studio speech.

### 10.2 Ground truth

Where recitation errors or pronunciation observations are used as labels:

- use qualified Quran teachers/reviewers with a documented review rubric;
- have ambiguous cases independently reviewed;
- record disagreements and adjudication rather than hiding them;
- label only the categories the reviewers can consistently assess; and
- keep the assessment aligned with the approved MSI Usmani / Hafs 'an 'Asim reference.

A model must not be validated against its own output or against automatically generated labels that have not been independently checked.

### 10.3 Evaluation metrics

At minimum, the evaluation must report:

- false acceptance: an activity that should not qualify is marked QUALIFIED;
- false rejection: a qualifying activity is marked NOT_QUALIFIED;
- uncertainty rate: the proportion of attempts returned as UNCERTAIN;
- passage/ayah coverage and sequence-matching accuracy;
- detection precision and recall for each enabled pronunciation category;
- false-flag rate on correct recitation for each enabled category;
- calibration quality across confidence bands;
- technical failure and unsupported-input rates;
- processing time and end-to-end latency;
- peak memory, model storage, CPU/GPU/NPU use, and battery impact; and
- offline behavior and confirmation that audio does not leave the device.

Results must be broken down by relevant recording conditions and user groups. A single overall accuracy number is insufficient.

### 10.4 Release gate

No numerical production threshold is established here. The product owner and qualified reviewers must approve the acceptable false-accept, false-reject, uncertainty, and device-performance levels before the model can control temporary app access.

The initial prototype may use test-only outcomes to validate the technical pipeline, but it must not be presented as a reliable Quran assessment feature to real users until the release gate passes.

## 11. Audio privacy and lifecycle

- Request microphone permission only when the user begins a recitation feature that needs it.
- Show a visible recording state for the entire capture period.
- Stop capture when the user stops, cancels, leaves the supported task flow, or the app enters a lifecycle state that requires capture to end.
- Do not record in the background or continue recording after the task has ended.
- Perform audio pre-processing and inference locally.
- Do not send audio to analytics, crash reporting, model providers, cloud storage, or a remote speech service.
- Do not upload spectrograms, embeddings, phoneme sequences, or other derived data if those data could expose the user's recitation, unless a separate privacy decision and explicit consent approve a specific purpose.
- Do not persist raw recordings by default. Keep audio in memory or a temporary protected location only as long as needed for the current verification.
- Delete temporary audio after the result is produced or the task is cancelled, subject to the approved technical cleanup strategy.
- If a selected model requires downloading model files, download only model assets, verify their integrity, and explain the first-use network requirement. This must not create an audio-upload path.
- Any optional diagnostic sharing must be off by default and must never include Quran audio or identifiable recitation content.

The detailed data-retention, deletion, consent, and local-storage policy belongs in Document 9.

## 12. Failure and recovery behavior

| Situation | Expected result |
|---|---|
| No microphone permission | TECHNICAL_FAILURE; explain the permission needed and offer a direct system-supported permission flow. |
| Silence or no usable speech | TECHNICAL_FAILURE or UNCERTAIN, depending on the validated input rules; do not count as a successful attempt. |
| Severe noise or clipping | Ask the user to retry; do not treat poor input as a pronunciation error. |
| User pauses or breathes | Handle according to the approved pause/segmentation policy; do not automatically treat silence as missing recitation. |
| Passage/reference data unavailable | TECHNICAL_FAILURE; do not evaluate against a different edition or guessed reference. |
| Model not installed or model files fail integrity checks | TECHNICAL_FAILURE; repair or download the approved model asset without uploading audio. |
| Unsupported device or runtime | Show an unsupported/unavailable state; do not silently fall back to cloud inference. |
| Model confidence is insufficient | UNCERTAIN; do not automatically unlock selected apps. |
| Model detects a possible error in an unvalidated category | Do not use that signal to fail qualification; keep it out of user-facing correction until validated. |
| App is interrupted or goes to background | End or cancel the recording safely; preserve only the minimal task state required for a user-controlled retry. |
| A later retry qualifies | Record the retry as its own identifiable attempt and advance progress only under the approved policy. |

An uncertain or technical-failure result must not be described as proof that the user's recitation was incorrect.

## 13. Acceptance criteria

Before a production release, the verification implementation must demonstrate:

1. Tilawah and memorization activities each provide the correct selected passage reference to the verifier.
2. The model processes audio locally and the application does not send Quran audio to a server.
3. The user explicitly starts capture and sees when recording is active.
4. Capture stops on user stop/cancel and on relevant lifecycle interruption.
5. The result distinguishes QUALIFIED, NOT_QUALIFIED, UNCERTAIN, TECHNICAL_FAILURE, and CANCELLED.
6. The verifier cannot directly control the focus controller, overlay, timer, or progress state.
7. Only the application layer applies the approved qualification policy.
8. A qualified result does not start the app-access timer until the focus controller confirms that the overlay is hidden and the selected app is usable.
9. Failed, uncertain, technical-failure, and cancelled attempts do not advance verified Quran progress.
10. Each result can be traced to the exact model, reference content, and qualification-policy versions.
11. The enabled feedback categories pass the approved validation gate on representative adult Indonesian phone recordings.
12. The app does not show corrections for experimental, disabled, or unvalidated model outputs.
13. Model and reference updates cannot silently change the interpretation of historical activity.
14. The user can retry after poor audio or an uncertain result without losing the previous attempt record.
15. Audio privacy checks confirm no recording, feature vector, or recitation content is transmitted to a server.
16. Performance, memory, storage, battery, and offline behavior meet the device requirements approved for the first release.

## 14. Decisions still open

1. Final model and model license.
2. Final inference runtime and supported model format.
3. Whether to use a third-party SDK or develop/train a Quran-specific model under approved data rights.
4. Exact qualification thresholds for passage matching and pronunciation.
5. Which pronunciation/tajwid categories are enabled in the initial release.
6. Whether any pronunciation finding affects qualification or is feedback-only.
7. Exact rules for waqf, pause, resumption, partial completion, and recording segmentation.
8. Retry limits and whether multiple takes can be combined into a single task.
9. Supported Android device performance baseline and model-size limit.
10. First-use model download, background model update, and offline operation requirements.
11. Whether memorization mode hides the selected text during the attempt.
12. Exact diagnostic and anonymous telemetry policy, if any.
13. Validation-dataset governance, consent, access, retention, and expert-review process.
14. User-facing Indonesian wording and feedback detail.

These decisions must be resolved through prototype evidence, licensing review, privacy review, and qualified Quran review. Do not infer a decision from a model's default behavior.

## 15. References

- [Quran Kemenag API — LPMQ](https://quran-api.lpmqkemenag.id/)
- [LPMQ FAQ — Mushaf Standar Indonesia](https://tashih.lpmqkemenag.id/faq)
- [TajweedFormer V4 model card](https://huggingface.co/Quran-Lab/tajweedformer-v4)
- [TajweedFormer Android SDK and license](https://github.com/Quran-Lab/tajweedformer-android)
- [LiteRT — getting started](https://developers.google.com/edge/litert/overview)
- [LiteRT on Android](https://developer.android.com/ai/custom)
- [sherpa-onnx documentation](https://k2-fsa.github.io/sherpa/onnx/index.html)
- [Android AudioRecord API](https://developer.android.com/reference/android/media/AudioRecord)
- [Android microphone permission guidance](https://developer.android.com/training/permissions/requesting)

