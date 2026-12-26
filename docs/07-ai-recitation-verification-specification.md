# AI Recitation Verification Specification

**Status:** Approved by product owner; model, licensing, qualification, and validation release gates remain open  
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

The verifier's recognition output is not itself the final temporary-access decision. The application layer must combine the assessment with the approved rules for passage completion, confidence, retries, and any allowed exceptions.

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

### 7.1 Activity outcome model and verifier assessment outcomes

| Outcome | Meaning | Can initiate temporary access? |
|---|---|---|
| **QUALIFIED** | The activity meets the approved qualification policy with sufficient evidence. | May initiate access release only after application orchestration applies the approved policy and the focus controller establishes the applicable access-release condition defined in Documents 3–5. |
| **NOT_QUALIFIED** | The available evidence shows that the activity did not meet the approved task policy. | No. |
| **UNCERTAIN** | The system cannot reliably determine whether the activity qualifies. | No. |
| **TECHNICAL_FAILURE** | Capture, audio quality, model execution, reference loading, or another technical step prevented a valid assessment. | No. |
| **CANCELLED** | The user cancelled the activity before a qualifying result was produced. This is an activity/application-layer terminal status, not an AI verifier assessment outcome. | No. |

The verifier returns only QUALIFIED, NOT_QUALIFIED, UNCERTAIN, or TECHNICAL_FAILURE. The activity history may also contain CANCELLED as a terminal activity status. If the user cancels before a verifier result is produced, the activity/application layer records CANCELLED. The verifier must not return QUALIFIED solely because it recognized some of the selected passage. Passage completion and the approved qualification policy must also be satisfied.

### 7.2 Supporting assessment fields

A structured assessment may include:

| Field | Purpose |
|---|---|
| Activity ID and type | Links the assessment to tilawah or memorization attempt. |
| Passage reference | Identifies the exact Quran edition, surah, and ayah range. |
| Outcome | One of the verifier assessment outcomes above; CANCELLED is recorded separately by the activity/application layer. |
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
- whether the user may proceed with an activity that has been recorded but does not qualify for temporary app access.

Do not assume that all pronunciation deviations should automatically prevent temporary access. That is a product and religious-review decision, not an inference-engine default.

The system must use UNCERTAIN where the evidence is insufficient. A conservative confidence threshold must be calibrated against the intended user population, not chosen to maximize the apparent pass rate.

## 9. Candidate model and runtime evaluation

Quran First is intended to be a **paid commercial application**. Candidate assessment must therefore consider the rights needed to ship software, model weights, tokenizer/vocabulary, runtime libraries, and any supporting datasets/assets to paying users.

A model is not cleared merely because its repository is public, its inference API is free, or its code is MIT/Apache licensed. The license for the actual weight files and every separately distributed dependency must be checked at the exact version to be shipped.

### 9.1 Licensing principles for a paid Android app

For each candidate, maintain a release inventory with:

- model/checkpoint repository, revision, and checksum;
- weight license and permission for commercial use;
- permission to redistribute or bundle weights in an APK/app asset package;
- rights to quantize, convert, modify, or derive model files;
- code/SDK/runtime license and required attribution/NOTICE files;
- tokenizer, vocabulary, lexicon, phonemizer, reference text, and other asset licenses;
- training-data provenance and any known restrictions or unresolved rights;
- telemetry, model-download, license-check, and network behavior; and
- model size, runtime memory, latency, thermal behavior, and target-device evidence.

The relevant distinctions are:

- **Commercial use** allows the product to make money using the model, subject to its terms.
- **Redistribution/bundling** is the permission needed to copy model files and libraries into the app and distribute them to customers.
- **Modification/quantization** is a separate right when the deployed artifact is converted, compressed, or modified.
- **Runtime/source license** does not automatically grant rights to model weights or third-party assets.
- **Training-data license** does not automatically become the model-weight license, but unknown or restricted data provenance remains a diligence issue.
- **No license or unclear scope** means permission has not been established; it is not an implied grant.

Permissive licenses such as MIT and Apache-2.0 are usually compatible with paid distribution when their notice, attribution, patent, and other conditions are followed. CC-BY-4.0 can also permit commercial redistribution with attribution and license notices, but the precise asset and any upstream rights must still be checked. CC-BY-NC, non-profit-only, or no-profit terms are not compatible with the intended paid feature unless the rights holder provides a separate written commercial license.

### 9.2 Quran-specific candidate inventory

The following are credible Quran-recitation candidates and alternatives identified in the research. "Candidate" means worth evaluating or tracking; it does not mean approved for production.

| Candidate | Declared model/weight license and commercial status | Technical role and Quran suitability | Mobile/deployment evidence | Current assessment |
|---|---|---|---|---|
| **Abdou/quran-asr-tiny** | Model card declares MIT for code and weights. Commercial use and bundling are generally compatible when notices are retained. Ancillary source-data, tokenizer, and text rights still require audit. | Quran recitation ASR; card explicitly lists Hafs and Warsh. Produces bare Uthmani letters without diacritics, so it cannot assess tajwid, vowel marks, or detailed pronunciation correctness. | 16.4M parameters; about 19 MB int8 ONNX; sherpa-onnx Zipformer CTC interface documented for Android/iOS. Card reports int8 WER 7.08%, CER 2.86%; phone subset WER 18.34%, CER 5.81%. These are author-reported benchmark results, not Quran First results. | **Top compact ASR pilot** for selected-passage/content matching, subject to data/provenance and target-device validation. |
| **Abdou/quran-asr-small** | Model card declares MIT. Commercial redistribution is potentially compatible with required notices; training data and additional assets still need review. | Quran recitation ASR; card explicitly lists Hafs and Warsh. Bare letters, not a tajwid or phoneme assessor. | 33M parameters; about 36 MB int8 ONNX; sherpa-onnx mobile interface documented. Card reports 4.49% WER and 2.17% CER on its benchmark; verify which quantized/test split those headline values represent before comparing. | **Top accuracy/size comparison** against tiny on actual Android devices. |
| **Tarteel AI whisper-tiny-ar-quran** | Model README declares Apache-2.0. This is a positive commercial-use signal, but training corpus/provenance and full asset scope are insufficiently documented in the reviewed README. | Quran Arabic transcription baseline. The model card does not establish a validated Hafs-specific pronunciation scorer or tajwid feedback. | Whisper-tiny-derived; third-party project issue references an approximately 65 MB int8 ONNX artifact, but this packaging claim must be independently confirmed at the exact artifact revision. | **Promising independent ASR baseline**, hold shipment until provenance, model artifact, conversion, and notice audit are complete. |
| **Tarteel AI whisper-base-ar-quran** | Model README declares Apache-2.0. Data/provenance and complete asset rights need clarification. | Quran Arabic transcription baseline; not established as a Hafs phoneme/tajwid assessor. | Whisper-base-derived; a third-party project issue references approximately 170 MB int8 ONNX. Treat as a lead, not a vendor guarantee. | Compare with tiny on accuracy and Android memory/latency. |
| **Quran-Lab TajweedFormer V4** | Quran-Lab No-Profit License 1.3. It prohibits charging for the model, access, or a feature it powers, and restricts extraction, conversion, independent bundling, and use of outputs to train another model without permission. | The most directly relevant phonetic/tajwid-oriented architecture found: Hafs recitation, phonetic token/timing outputs, and selected articulation-related heads. It still has documented categories marked experimental or off. | 65M parameters; first download about 56.5–57 MB; SDK has Android support. The official SDK and current privacy disclosures must be checked as a whole. | **Exclude from current paid/offline-no-telemetry product scope** unless Quran Lab offers a written commercial license and a privacy-compatible integration. |
| **Quran-Lab Zipformer Quran 3 / 3.1** | Quran-Lab No-Profit License 1.3. Commercial feature charging is not allowed under the published terms. | Earlier phoneme-level Quran recognition model line; V4 has replaced it in the official SDK. | About 65.5M parameters and roughly 63 MB iOS package in the published model overview; direct files may still exist for reference. | **Exclude for paid use** under current license. |
| **uabbas79/quran-phoneme-w2v-bert** | Card declares MIT for model/lattice; identified stage-2 data as CC-BY-4.0 and stage-3 data as CC0. Exact included vocabulary and all referenced artifacts need a revision-pinned audit. | More directly relevant to pronunciation than plain ASR: Quran/Hafs-oriented phone/phoneme representation and auxiliary assessment heads. | About 606M parameters; no verified Android performance or memory profile. | **Research/teacher-reference candidate**, not a default phone bundle. |
| **uabbas79/mutqin-phoneme** | Earlier release information reports an Apache-2.0 base/code path, but the exact current checkpoint and auxiliary branches require separate license confirmation. | Large Hafs-oriented phoneme/recitation research model with pronunciation-related outputs. | Around 967M parameters; reported FP32 size in the multi-gigabyte range; no validated ordinary-phone Android profile. | **Research-only pending exact artifact/license audit**; too large as a default Android candidate. |
| **obadx Quran Muaalem / muaalem-model-v3_0** | Project uses custom QML-1.0 conditions rather than plain Apache-2.0; exact current weight terms and conditions require review. | Quran/Hafs recitation and pronunciation-oriented project. | Roughly 660M parameters and a published GPU-memory requirement; no established Android deployment profile. | **Conditional research candidate**, not unrestricted commercial clearance. |
| **KheemP/whisper-base-quran-lora** | Adapter card declares MIT, but base model, upstream weights, and training-data rights remain separate. | Quran-domain adapter for Whisper base; it is an ASR adaptation, not a dedicated tajwid model. | Adapter is small, but the base model is still required; merging/quantizing creates another artifact whose provenance must be recorded. | **Conditional experiment** after parent model and training data are cleared. |
| **rifartboy/mutqin-asr** | Repository declares Apache-2.0 for its export package, but conversion cannot grant rights absent from the upstream model. | Quran ASR conversion/packaging derived from upstream checkpoints. | Offers sherpa-onnx/mobile-style exports; reported int8 package sizes are around 99 MB and 153 MB. | **Packaging reference**, not an independent model license clearance. |
| **TBOGamer22/wav2vec2-quran-phonetics** | Commercial weight and tokenizer redistribution rights not established in the reviewed evidence. | Quran phone/phonetic CTC research lead. | No verified Android package, size, or latency. | **Hold; do not ship without explicit rights.** |
| **rabah2026/wav2vec2-large-xlsr-53-arabic-quran-v_final** | Card declares CC-BY-NC-4.0, which is incompatible with paid use absent separate permission. | Quran/Arabic transcription model; not a verified Hafs pronunciation scorer. | Large XLSR family; no target Android benchmark. | **Exclude from paid use** under current declared license. |
| **tialkan/QuranASR** | Pipeline code declares MIT, but model weights, EveryAyah audio, Quran.com reference text, and other assets need a separate clearance. Repository describes its audio use as noncommercial/educational. | Whisper-small Quran ASR training pipeline. | Primarily an iOS/CoreML/WhisperKit-oriented project; Android is not demonstrated by the reviewed source. | **Hold until all source assets and weights are cleared**; not an Android-first recommendation. |
| **baristiran/whisper-turbo-quran** | Apache-2.0 is declared in the repository, but training data and exact model artifact still need audit. | Quran-oriented Whisper turbo fine-tune. | Around 809M parameters; no proven ordinary Android profile. | **Large research baseline**, not default phone candidate. |
| **Naazimsnh02/whisper-large-v3-turbo-ar-quran** | Project-level Apache-2.0 declaration is a starting point; actual checkpoint and training-data rights need confirmation. | Arabic/Quran Whisper fine-tuning lead. | Turbo-scale model; no verified mobile deployment evidence. | **Hold pending artifact-level review.** |
| **Hafs2Vec** | Paper and a MIT phonemizer do not establish that a commercial-ready checkpoint is available under a redistributable license. | Research specifically on Hafs Quran pronunciation/mispronunciation detection. | XLS-R-1B-class research scale; no validated Android release established. Paper reports research evaluation, not a production phone verifier. | **Important research reference for a future dedicated assessor**, not a cleared deployable model. |
| **IqraEval Whisper speech-to-phoneme work** | Paper publication does not grant checkpoint redistribution rights; no cleared mobile checkpoint established. | Research on Quran pronunciation/mispronunciation detection from speech. | Whisper-large-v3 scale; no verified Android package. | **Research lead only.** |
| **zipformer_p-arabic-v3** | Exact model archive, weight, and supporting reference-data license need confirmation; do not inherit the license of another Zipformer model. | Quran recognition/retrieval baseline appearing in Quran-Lab comparisons. | Reported 66M parameters; exact Android artifact and current support unclear. | **Hold for provenance and license review.** |
| **qArI and other academic Quran ASR systems** | Publication/paper license is not automatically a model-weight or dataset license. | Useful alternative Quran ASR and recitation-assessment research. | No specific cleared Android model package established in this review. | **Literature leads; no production claim.** |

**Interpretation:** the strongest compact commercial starting point is Abdou Quran-ASR tiny/small plus sherpa-onnx for content recognition. This is not equivalent to judging the phonetic accuracy of every recited sound. Quran-Lab V4 is technically more focused on pronunciation but fails the current paid-product licensing/privacy constraints.

### 9.3 General Arabic ASR and acoustic-model candidates

General Arabic ASR can provide an independent baseline, but Arabic speech competence does not establish Hafs recitation competence. These models should not be treated as Quran verification engines until tested against the MSI Usmani/Hafs reference and recitation-specific recordings.

| Candidate | Declared weight license / commercial status | Technical suitability and limitation | Mobile/deployment assessment | Decision |
|---|---|---|---|---|
| **OpenAI Whisper multilingual tiny/base/small** | Official OpenAI repository declares MIT for code and released weights; retain MIT notices. Converted third-party artifacts still need exact provenance review. | Arabic ASR baseline. Sequence generation can normalize or hallucinate expected text, so output alone must not qualify a recitation. Not a Tajweed scorer. | whisper.cpp is MIT and supports Android, CPU inference, quantization, and offline use. Approximate upstream model memory varies significantly by size; small is substantially heavier than Quran-ASR models. | **General ASR fallback/baseline**, prioritize tiny/base and evaluate Arabic/Hafs performance. |
| **OpenAI Whisper medium/large-v3/large-v3-turbo** | Official release license is MIT; notices required. Third-party conversion and model packages need separate checks. | Strong multilingual baseline, but not Quran-specific and not a phoneme/tajwid assessor. | Large models are generally impractical as a default for ordinary Android phones due to storage and memory; use only for high-end/offline benchmarking if needed. | Research baseline, not default app model. |
| **NVIDIA FastConformer Hybrid Large Arabic (PC)** | Hugging Face card declares CC-BY-4.0 for the model, permitting commercial use subject to attribution and license conditions. | Arabic transcription, CTC and Transducer heads; not Quran/Hafs-specific. Can be useful for CTC/alignment experiments. | About 115M parameters; non-streaming model. An int8 sherpa-onnx export exists around 174 MB, but Android runtime/memory/latency must be measured. | **Strong commercial Arabic baseline** for CTC experiments. |
| **NVIDIA FastConformer Hybrid Large Arabic (standard)** | Card declares CC-BY-4.0. Audit exact checkpoint and any tokenizer/lexicon files. | General Arabic transcription without diacritics; card warns about word-level transcription limitations and recording variation. | About 115M parameters; no validated Quran First Android results. | Secondary Arabic baseline; prefer PCD variant if its CTC path suits the experiment. |
| **Jais-ASR** | Official model card declares Apache-2.0 weights; preserve notices and check any plugin/dependencies independently. | Arabic MSA/dialect ASR. It is not a Quran/Hafs model and a 4B-class generative model may use language priors that obscure recitation mistakes. | About 11.4 GB bf16 as published; designed for Transformers/vLLM serving, not ordinary Android deployment. | **Commercially licensed but not a realistic phone candidate**; reference baseline only. |
| **Cohere Transcribe Arabic** | Official model card declares Apache-2.0. Verify exact model version and dependency licenses. | Arabic-focused ASR, but general Arabic, not Quran/Hafs pronunciation assessment. | 2B parameter architecture in the reviewed release; Transformers offline inference described, but mobile packaging is not established. Newer Cohere Transcribe 2 nano/2.0 variants may be more efficient and should be checked separately at selection time. | **Potential high-end/general baseline**, not default Android. |
| **Sabeq-ASR** | Model card declares CC-BY-4.0. Preserve attribution; training-data provenance is a separate check. | Arabic FastConformer hybrid ASR. | 113M parameters; published model memory around 0.63 GB and peak inference memory around 0.45 GB; ordinary Android feasibility not established. | Secondary Arabic baseline. |
| **Meta Omnilingual ASR CTC 300M** | Card and project declare Apache-2.0 for model/code; dataset has its own CC-BY-4.0 license. | Multilingual CTC model including many languages; verify the exact supported Arabic locale/script, tokenizer, and decoding. No Hafs claim. | About 325M parameters and roughly 1.3 GiB FP32 published; sherpa-onnx exports exist, including int8. Still large compared with Quran-specific compact models. | **Useful multilingual CTC comparison**, not first choice. |
| **Meta Omnilingual ASR 1B–7B / LLM variants** | Check exact model cards; family names alone are not a file-level license manifest. | Broad multilingual recognition, no Quran/Hafs assessment guarantee. LLM output may use strong text priors. | Multiple-gigabyte to tens-of-gigabytes model files, unsuitable as normal Android bundle. | Research/server comparison only. |
| **Jonatas Grosman wav2vec2-large-xlsr-53-arabic** | Repository declares Apache-2.0. Model, tokenizer, vocabulary, and training data must still be reviewed at pinned revision. | Arabic CTC model based on XLSR-53. Useful as an independent acoustic baseline; not Quran/Hafs validated. | Large XLSR model, around 2.5 GB for the published files in the reviewed index; no practical default Android footprint. | Training/alignment baseline on desktop, not mobile default. |
| **Nouamanetazi wav2vec2-xls-r-300m-ar** | Repository declares Apache-2.0. Check exact checkpoint and data provenance. | Arabic CTC baseline, not Quran/Hafs-specific. | 300M-class model; mobile latency/quantization NP. | Alternative acoustic baseline. |
| **Meta XLS-R 300M** | Model card declares Apache-2.0. Training corpus and task-specific fine-tuned head retain separate checks. | Self-supervised multilingual acoustic foundation; not turnkey Arabic ASR or Quran verifier. | 300M-class; must fine-tune/export; not an out-of-box mobile app feature. | **Potential basis for a dedicated phone-CTC model** if data rights are cleared. |
| **Meta HuBERT large** | Model card declares Apache-2.0. | General pretrained acoustic representation; no Arabic/Quran output vocabulary as released. | Large research model, no Android ready package. | Research foundation only. |
| **Meta MMS ASR / MMS_FA** | MMS model cards use CC-BY-NC-4.0; commercial use is not established. | Supports many languages and forced alignment, but does not make it a cleared commercial Quran assessor. | Large model family; Android package would be heavy. | **Exclude from paid product** unless rights holder grants a commercial license. |
| **SpeechBrain Arabic Whisper/wav2vec models** | Review each Hugging Face model card; licenses vary by checkpoint and base. Some are Apache-2.0, but do not infer it for the whole family. | General Arabic speech models and recipes; no automatic Hafs or Tajweed support. | Primarily research/desktop frameworks; Android deployment requires conversion and benchmarking. | Additional Arabic baselines, exact checkpoint review required. |
| **Audar-ASR-V1-Flash** | AudarAI Open License v1.0 reportedly permits commercial use, redistribution, fine-tuning and quantization with notices; this is a custom license, so legal review must confirm all conditions. | Arabic-first general ASR, not Quran/Hafs-specific. Generative decoder may normalize expected Quran phrases. | About 0.78B total parameters; Q4 decoder reported around 0.40 GB plus a separate BF16 audio projector around 0.38 GB. Edge support is claimed but ordinary Android memory remains a concern. | **Interesting custom-license research candidate**, not first phone default. |
| **Marmalade STT / Cohere Transcribe Nano** | Marmalade project itself is Apache-2.0, but each engine has its own license and NOTICE. Cohere Nano is declared Apache-2.0. Earlier project releases had MIT; respect the version shipped. | Offline Arabic ASR engine integration example; not Quran-specific and must not be confused with a new Quran ASR checkpoint. | Android app demonstrates offline engines; Cohere Transcribe Nano package is around 420 MB in the reviewed listing. | Useful deployment reference, not a Quran verifier. |
| **Vosk Arabic/Arabic MGB2 models** | Runtime API is Apache-2.0, but individual acoustic model downloads may be AGPL-licensed or otherwise restricted. Check each exact model's license, not just the API. | Older general Arabic ASR; no Hafs-specific training claim. | Mature Android API and offline usage, but model accuracy and size vary by individual model. | Conditional compatibility fallback only when a specific model's license allows paid distribution. |
| **Audar, Jais and other newer Arabic models** | Require exact custom license review; an open-weight label is not enough. | Useful Arabic benchmarks, no Hafs validation. | Many are hundreds of MB to multiple GB. | Monitor model releases; do not assume mobile readiness. |

### 9.4 Alignment, phonemizer, and rule-data candidates

Recognition, forced alignment, and pronunciation assessment are separate tasks:

- **ASR** estimates what text or sound sequence was spoken.
- **Forced alignment** estimates where a supplied reference sequence aligns with an audio recording. It can align an incorrect reading to a supplied expected sequence unless the underlying acoustic evidence and scoring are examined.
- **Phonemization/G2P** maps a canonical Quran passage into an expected sound sequence. It does not itself hear the user.
- **Pronunciation assessment** needs an acoustic model and a validated method to compare expected and observed sound evidence.

Potential components:

| Component | License/rights signal | Useful role | Limitation / action |
|---|---|---|---|
| **Quran-Lab MFA Quran Hafs** | Apache-2.0 declared for model | Hafs-specific forced alignment and pronunciation-rule position mapping. | Not an ASR or correctness judge by itself. Verify dictionary/lexicon and training-data provenance, and validate alignment against MSI Usmani. |
| **Montreal Forced Aligner** | Project code license must be recorded at the exact release; model/dictionary artifacts are separately licensed. | General forced alignment framework. | A standard Arabic model/dictionary is not automatically Hafs-aware. |
| **QUD-Technologies quranic-phonemizer** | Repository license must be checked at pinned revision and for any linked rule data. | Potential source for expected Quran phoneme sequences and tajwid-rule expansion. | Verify scholarly references, MSI Usmani compatibility, redistribution permission, and expert-reviewed outputs. |
| **Tanzil Quran text** | Published text license allows verbatim redistribution with attribution/link/notice and prohibits changing the text. | Potential canonical Quran text/reference asset. | For phonetic/normalized derivatives, do not assume the same redistribution rights; use the selected LPMQ/MSI terms and get clarification. |
| **NVIDIA NeMo / sherpa-onnx / ONNX Runtime** | Each runtime/toolkit has its own license; sherpa-onnx is Apache-2.0 and ONNX Runtime is MIT. | Local inference and model-export routes for compatible models. | Runtime permission does not grant model/data permission. Measure actual Android behavior. |

### 9.5 Runtime and distribution candidates

| Runtime | Code license signal | Platforms/role | Quran First assessment |
|---|---|---|---|
| **sherpa-onnx** | Apache-2.0 | Android/iOS, offline ASR and streaming/non-streaming CTC/Zipformer models. | First-choice runtime for Quran-ASR tiny/small and compatible CTC/Conformer exports; check included native binaries and notices at pinned release. |
| **whisper.cpp** | MIT | Android/iOS and other platforms; quantized Whisper inference, CPU and supported accelerators. | First-choice runtime for Whisper-derived Quran ASR baselines; include MIT notices and verify the chosen GGML model file source/license. |
| **ONNX Runtime** | MIT | Cross-platform inference engine, including Android. | Viable runtime where the model exports cleanly. |
| **LiteRT** | Apache-2.0 | Android/edge inference with CPU/GPU/NPU delegates. | Potential runtime for an appropriately converted model; model conversion and numerical equivalence must be tested. |
| **ExecuTorch** | BSD-style permissive project license; use its exact LICENSE/NOTICE at pinned version. | PyTorch mobile/edge inference. | Candidate if chosen model has a well-supported export path; benchmark before adopting. |
| **NVIDIA NeMo** | Project code is permissively licensed, but checkpoint, tokenizer, dataset, and export assets are separately licensed. | Training/fine-tuning and model export for FastConformer models. | Useful research/training toolkit; generally not a lightweight Android runtime. |
| **CTranslate2 / faster-whisper** | MIT declarations for project code; converted checkpoint and tokenizer terms need their own audit. | Optimized Whisper inference, primarily server/desktop/native environments. | Research or desktop conversion baseline; confirm Android build/ABI and artifact redistribution before mobile use. |
| **Vosk API** | Apache-2.0 API code. Individual model files carry their own license. | Mature offline Android speech recognition. | Keep as an alternative only when the selected Arabic model's exact license is commercially compatible. |
| **Picovoice Leopard/Cheetah** | Proprietary/commercial agreement and AccessKey terms, not a permissive model grant. | Offline speech recognition SDK. | Arabic model coverage, key validation/network behavior, redistribution and telemetry need written confirmation; not selected. |
| **Marmalade STT** | App project Apache-2.0; every downloaded engine keeps its own terms and must be recorded in NOTICE. | Reference implementation for Android on-device offline engines. | Useful integration example; do not inherit app license for bundled engines. |

### 9.6 Candidates that should not be used in the current paid release

- **TajweedFormer V4 and Zipformer Quran 3.x:** published No-Profit License 1.3 prohibits a paid feature powered by the model and restricts extraction/conversion/bundling. The current SDK privacy documentation also describes SDK telemetry behavior that conflicts with the no-data-sharing requirement. A written commercial and privacy-compatible agreement would be required before reconsideration.
- **MMS / MMS_FA:** reviewed model weights are CC-BY-NC-4.0, incompatible with the paid release absent a commercial grant.
- **Quran-Lab datasets with NPL-1.2 and QuranTTS with non-commercial terms:** do not bundle or train on them in a commercial project without separate rights.
- **SAWT V4/V5/V6 restoration models and associated datasets:** published terms are non-commercial. They are also audio-restoration models, not the core recognition/verification engine.
- **Tashkeela GPLv2 corpus:** do not embed it into a closed paid application without legal review and a compatible licensing plan; its paper's license does not replace the corpus license.
- **Vosk models marked AGPL:** do not assume the Apache API license changes a model's AGPL obligations.
- **No-license or unverified-weight repositories:** hold until the rights holder grants the needed permissions.

### 9.7 Commercial model-selection decision rule

A model/runtime combination can be selected for production only if all the following are satisfied:

1. The exact model files have an explicit commercial-use grant.
2. The grant allows redistribution/bundling in the paid app, not only hosted use or research.
3. The grant permits required quantization, conversion, optimization, and device packaging.
4. All runtime, native library, tokenizer, lexicon, reference-data, and model assets have compatible licenses and recorded notices.
5. The training-data provenance has been assessed, including unknown terms; no restricted source is silently treated as cleared.
6. Inference can run locally without sending audio, transcripts, phoneme sequences, embeddings, or recitation-specific diagnostics to a server.
7. The integration requires no undisclosed or non-disableable telemetry that conflicts with the privacy specification.
8. Model downloads, license checks, and updates do not require ongoing connectivity for recitation processing after any user-approved model installation.
9. The model is accurate for adult Indonesian users reciting Hafs against the selected MSI Usmani reference, measured on an independently reviewed dataset.
10. It meets the approved Android storage, RAM, thermal, latency, and battery requirements.
11. A qualified Quran reviewer has approved the enabled feedback categories and the exact language shown to users.
12. False-accept, false-reject, uncertainty, and technical-failure rates satisfy thresholds explicitly approved by the product owner and qualified reviewers.

Do not interpret “on-device inference” as proof of zero data egress. Inspect SDK behavior, dependencies, Android manifests, network permissions, and actual traffic for the exact release build. Do not bypass a model's license or SDK privacy controls to obtain a desired integration.

### 9.8 Ranked recommendation for Quran First

The research suggests a staged approach rather than choosing one model to do every job:

1. **First pilot — Abdou Quran-ASR tiny + sherpa-onnx.** Smallest strong Quran-specific commercial-license lead found. Use it to test content matching, verse coverage, and whether selected-passage recognition works on ordinary phones. Keep its lack of diacritics/tajwid assessment explicit.
2. **Accuracy comparison — Abdou Quran-ASR small + sherpa-onnx.** Compare on the same Indonesian-phone dataset and device matrix before selecting the shipped model.
3. **Independent baseline — Tarteel Whisper tiny/base + whisper.cpp.** Evaluate only after data provenance and exact artifacts have been cleared. This provides an independent architecture/recognition baseline.
4. **Arabic CTC baseline — NVIDIA FastConformer PCD in CTC mode.** Evaluate a traceable int8 export for alignment and orthographic/diacritic experiments; do not treat generated diacritics as acoustic proof.
5. **Pronunciation assessment — dedicated smaller Hafs phone-assessment model.** Use a licensed phonemizer/rule set and a separately cleared/trained mobile-sized acoustic model. Research systems such as uabbas79/quran-phoneme-w2v-bert and Hafs2Vec can guide evaluation, but are not presently established as production-ready phone bundles.
6. **High-end/research comparisons — Whisper medium/turbo, Jais-ASR, Cohere Transcribe Arabic, Sabeq-ASR, and Omnilingual CTC.** Their commercial license signals are promising, but the size and/or lack of Quran/Hafs specialization makes them secondary.
7. **Alternative offline stack — Vosk.** Consider only a specific Arabic model whose own weight license permits paid redistribution.

There is currently no confirmed off-the-shelf candidate in this inventory that combines a fully cleared paid-app weight bundle, independently validated Hafs pronunciation/Tajweed scoring, ordinary Android-device performance, and zero telemetry. Do not claim otherwise.

### 9.9 Model and license sources

The following primary sources were reviewed during candidate discovery. They are a research starting point, not legal advice or a substitute for pinning the exact release files and notices before shipment.

**Quran-specific models and research**
- [Abdou Quran-ASR tiny](https://huggingface.co/Abdou/quran-asr-tiny)
- [Abdou Quran-ASR small](https://huggingface.co/Abdou/quran-asr-small)
- [Tarteel Whisper tiny Arabic Quran](https://huggingface.co/tarteel-ai/whisper-tiny-ar-quran)
- [Tarteel Whisper base Arabic Quran](https://huggingface.co/tarteel-ai/whisper-base-ar-quran)
- [Quran-Lab model/license overview](https://quranlab.ai/models)
- [TajweedFormer V4 model card](https://huggingface.co/Quran-Lab/tajweedformer-v4)
- [Quran-Lab license](https://sdk.quranlab.ai/licence)
- [Quran-Lab SDK privacy](https://sdk.quranlab.ai/privacy)
- [uabbas79 Quran phoneme Wav2Vec2Bert](https://huggingface.co/uabbas79/quran-phoneme-w2v-bert)
- [Hafs2Vec research](https://aclanthology.org/2025.arabicnlp-sharedtasks.62/)
- [IqraEval speech-to-phoneme research](https://doi.org/10.18653/v1/2025.arabicnlp-sharedtasks.64)
- [Quran Muaalem project](https://github.com/obadx/quran-muaalem)
- [QML-1.0 license](https://github.com/obadx/quran-muaalem/blob/main/LICENSE)

**General Arabic and multilingual models**
- [OpenAI Whisper repository and license](https://github.com/openai/whisper)
- [whisper.cpp repository and license](https://github.com/ggml-org/whisper.cpp)
- [Tarteel tiny README](https://huggingface.co/tarteel-ai/whisper-tiny-ar-quran/blob/main/README.md)
- [Tarteel base README](https://huggingface.co/tarteel-ai/whisper-base-ar-quran/blob/main/README.md)
- [NVIDIA FastConformer Arabic PCD](https://huggingface.co/nvidia/stt_ar_fastconformer_hybrid_large_pcd_v1.0)
- [NVIDIA FastConformer Arabic](https://huggingface.co/nvidia/stt_ar_fastconformer_hybrid_large_pc_v1.0)
- [Jais-ASR](https://huggingface.co/IFM/Jais-ASR)
- [Cohere Transcribe Arabic](https://huggingface.co/CohereLabs/cohere-transcribe-arabic-07-2026)
- [Sabeq-ASR](https://huggingface.co/MostafaAhmed98/Sabeq-ASR)
- [Meta Omnilingual CTC 300M](https://huggingface.co/facebook/omniASR-CTC-300M)
- [Meta XLS-R 300M](https://huggingface.co/facebook/wav2vec2-xls-r-300m)
- [Arabic XLS-R fine-tune](https://huggingface.co/jonatasgrosman/wav2vec2-large-xlsr-53-arabic)
- [Arabic XLS-R 300M fine-tune](https://huggingface.co/nouamanetazi/wav2vec2-xls-r-300m-ar)
- [Meta MMS weights](https://huggingface.co/facebook/mms-1b-all)
- [Audar-ASR V1 Flash](https://huggingface.co/audarai/Audar-ASR-V1-Flash)

**Runtimes and component licenses**
- [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx)
- [ONNX Runtime license](https://onnxruntime.ai/LICENSE)
- [LiteRT](https://developers.google.com/edge/litert/overview)
- [ExecuTorch license](https://github.com/pytorch/executorch/blob/main/LICENSE)
- [NVIDIA NeMo](https://github.com/NVIDIA/NeMo)
- [Vosk API and license](https://github.com/alphacep/vosk-api)
- [Vosk model license list](https://alphacephei.com/vosk/models)
- [Tanzil text license](https://tanzil.net/docs/text_license)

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
| Model confidence is insufficient | UNCERTAIN; do not automatically grant temporary app access. |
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
5. The activity history distinguishes QUALIFIED, NOT_QUALIFIED, UNCERTAIN, TECHNICAL_FAILURE, and CANCELLED. CANCELLED is recorded by the activity/application layer, not emitted as an AI assessment.
6. The verifier cannot directly control the focus controller, overlay, timer, or progress state.
7. Only the application layer applies the approved qualification policy.
8. A qualified result does not start the app-access timer until the focus controller establishes the applicable access-release condition defined in Documents 3–5: when a selected app is foregrounded, confirm no overlay remains attached or is scheduled (and confirm removal/app-state checks if an overlay was attached); when no selected app is foregrounded, confirm that no overlay is attached or scheduled to cover a selected app.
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
12. Baseline telemetry/analytics is excluded under Document 9. Any future optional diagnostic sharing must be user-initiated, separately approved, and exclude audio, transcripts, voice-derived data, Quran activity details, and selected-app history.
13. Validation-dataset governance, consent, access, retention, and expert-review process.
14. User-facing Indonesian wording and feedback detail.

These decisions must be resolved through prototype evidence, licensing review, privacy review, and qualified Quran review. Do not infer a decision from a model's default behavior.


## 14A. Mandatory prototype protocol

Use the separate [AI Verification Prototype Plan](PROTOTYPE-AI-VERIFICATION.md). The plan is the controlling protocol for model comparison and must be versioned with each evaluation run.

Additional requirements:
- Pin exact checkpoint, tokenizer/vocabulary, decoder, runtime, native binaries, preprocessing, reference edition and checksums before scoring.
- Compare compact Quran-ASR tiny and small using identical speaker/session-disjoint partitions. A general Arabic/Whisper model is an independent baseline only after exact assets and data rights are cleared.
- ASR output is evidence of estimated content, not a pronunciation or tajwid verdict. Bare-letter output without diacritics cannot establish detailed vowel, madd, or tajwid correctness by itself.
- Forced alignment is not proof that the supplied reference was actually spoken. Preserve acoustic evidence and test omission/substitution challenge samples.
- Separate train, development, calibration, final held-out test and critical false-qualified challenge sets. No speaker may occur in both training and final test; report session/passage overlap.
- Include naturally occurring consented learner recordings and hard valid variants. Planted-error examples may add coverage but must not dominate the final test distribution.
- Report false-qualified and false-not-qualified rates, uncertainty and technical-failure rates, class-wise errors, calibration, confidence intervals, sample counts, subgroup/device/condition results, quantization impact and latency/memory/thermal/battery use.
- Freeze challenge-set size, statistical design and release thresholds before the final run. A small test set with zero observed false accepts is not evidence of zero risk; report the upper confidence bound and whether it meets the pre-registered risk target.
- A prototype result must never update progress, release app access, or be displayed as religious validation.

## 14B. Commercial and data-rights controls

A model card's project license does not clear weights, datasets, tokenizer, vocabulary, phonemizer, lexicon, runtime, native binaries, converted/quantized artifacts, or upstream model. Maintain an exact version/checksum/notice inventory and obtain legal review where scope is unclear. Non-commercial or no-profit terms are excluded from a paid product absent written permission.

Reference source and output rules:
- Prefer official LPMQ/MSI reference data only after written permission covers the intended commercial app, local cache/offline operation and redistribution where applicable.
- Do not scrape undocumented API endpoints or generate a page map from an unverified edition.
- No transcript, phoneme, embedding, audio or recitation diagnostic may be sent to remote analytics, crash reporting, model providers or license-check services.
- Test network behavior of the exact production-like binary and all model/runtime dependencies.



## 14C. Prototype result vocabulary

The isolated feasibility prototype MUST use only:
- PROTOTYPE_MATCH
- PROTOTYPE_MISMATCH
- PROTOTYPE_UNCERTAIN
- TECHNICAL_FAILURE

These values must never be serialized into production activity outcome fields as `QUALIFIED` or used to trigger focus-controller transitions. Production `QUALIFIED` remains reserved for the approved product qualification policy after every applicable human, model, rights, privacy and release gate has passed.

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

