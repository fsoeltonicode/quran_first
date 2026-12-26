# AI Recitation Verification Feasibility Prototype Plan

**Status:** Research and evaluation specification — no production model is approved
**Target:** Adult Indonesian users, Hafs 'an 'Asim, MSI Usmani reference subject to rights clearance
**Deployment objective:** On-device inference only
**Decision authority:** Product owner + qualified Quran reviewers + ML/Android engineering + privacy/legal reviewer

## 1. Purpose and non-goals

This plan prepares a bounded AI feasibility study before the verifier is allowed to affect user access or verified progress.

The prototype must answer:
- Can an on-device model distinguish a selected passage being recited from incomplete, out-of-order, omitted, substituted, inserted, or repeated content?
- How do ordinary Indonesian phone microphones, real rooms, user experience levels, speaking pace, voice diversity, and device tiers affect results?
- What does the model actually measure: text/content match, phonetic evidence, timing, or a validated recitation feature?
- Does the model meet a pre-agreed false-qualified risk target and useful uncertainty rate?
- Can inference run offline within approved memory, latency, battery, storage, and thermal budgets?
- Are all exact model weights, tokenizer, runtime, lexicon, reference data, and derived files legally usable and redistributable in the intended commercial app?

The prototype is not a religious authority or substitute for a qualified Quran teacher; it does not certify religious validity; it is not a tajwid scorer unless each enabled category is separately validated and approved; it is not a cloud service or production access-unlock mechanism.

## 2. Non-negotiable privacy commitments

- Raw audio remains on the test device and is never uploaded to a server for inference, transcription, scoring, alignment, debugging, model training, review, or support.
- No transcript, phoneme sequence, embedding, confidence score, passage-linked diagnostics, voice-derived representation, or raw model tensor is transmitted.
- No analytics, remote crash reporting, ads, device fingerprinting, or hidden telemetry.
- The microphone starts only after explicit user action and clear recording UI; it stops on completion, cancellation, or lifecycle interruption.
- Prefer in-memory audio buffers. If temporary files are technically required, use app-private, non-shared, excluded-from-backup storage and erase after terminal state and crash recovery.
- Diagnostic summaries remain local by default and omit raw audio, transcripts, full Quran passages, personal identity, and direct identifiers.
- Test-set recordings require explicit informed consent, documented purpose, lawful basis, access controls, retention/deletion date, and no secondary training use without separate permission.
- Prototype datasets must be stored separately from app-user data. Never add sample recordings to the app package or public repository unless rights and explicit release permission exist.
- Network tests must confirm no audio or voice-derived data leaves the device; model/content download traffic is a separate documented flow and must not contain user recitation.

## 3. Separate the technical tasks

| Task | What it establishes | What it does not establish |
|---|---|---|
| Passage/content ASR | An estimated text/sound sequence and likely passage coverage | Correct pronunciation, tajwid, religious validity |
| Sequence/completion analysis | Whether expected content appears to be covered and ordered | That each sound was correctly articulated |
| Forced alignment | Where a supplied reference may align in audio | Whether supplied words were actually spoken correctly |
| Phoneme/acoustic assessment | Evidence about specific sound contrasts when validated | Universal recitation correctness or a religious ruling |
| Tajwid feature assessment | Only the explicitly trained/reviewed features and contexts | Categories that have not been separately validated |

An unconstrained language model must not autocorrect a learner's utterance to the expected verse and then treat the corrected text as evidence of success. Preserve uncertainty and acoustic evidence.

## 4. Candidate evaluation strategy

### 4.1 Stage A — compact Quran-specific ASR baseline

Pilot Abdou/quran-asr-tiny and compare with Abdou/quran-asr-small, subject to exact revision and artifact review. A declared permissive model license is a useful lead, not complete clearance.

These candidates are ASR/content-matching baselines. Their model cards describe bare Uthmani-letter outputs without full diacritics; therefore they must not be treated as stand-alone tajwid or fine-grained pronunciation assessors.

Evaluate with sherpa-onnx or another reviewed local runtime only after exact code, native binary, model-weight, tokenizer, vocabulary, conversion, quantization, and dataset rights have been pinned.

### 4.2 Stage B — independent Arabic/Quran ASR baseline

Compare one independent architecture, such as an appropriately licensed Tarteel Whisper tiny/base derivative, only after exact model and training-data provenance and redistribution rights are cleared.

A general Arabic model is a benchmark comparator, not a Quran/Hafs verifier by assumption. Generative ASR output can normalize or hallucinate expected words; evaluate against raw acoustic evidence and challenge samples.

### 4.3 Stage C — pronunciation assessment

Treat pronunciation/phoneme/tajwid assessment as a separate research workstream. Do not enable categories merely because a research paper or model card reports high aggregate accuracy.

For every proposed feature (e.g. consonant identity, vowel, madd duration, shadda, ghunnah, qalqalah, tafkhim), require a written definition and supported context from qualified Quran reviewers; a separately annotated evaluation set; class-specific precision/recall and false-flag rates; accepted variants and waqf/resumption rules; robustness results across user groups and recording conditions; calibrated confidence and an explicit uncertain outcome; and user-facing language reviewed by qualified experts.

Do not use a non-commercial model, non-commercial dataset, or SDK with incompatible telemetry/terms in a paid product without written permission and a separate privacy approval. No bypass of a model's license or telemetry restrictions.

## 5. Dataset governance and partitions

### 5.1 Data collection

Collect only from consenting adults for the intended Hafs 'an 'Asim scope. Before any recording: explain the specific research purpose, local handling, access group, and deletion date; record affirmative consent separately from microphone permission; allow withdrawal where legally and technically applicable; record source, recitation context, device class, recording conditions, and label provenance without collecting unnecessary identity; protect recordings and labels in access-controlled encrypted storage; and do not re-use the recordings for training or another purpose without separate permission and legal review.

The validation set must reflect the intended use: Indonesian adults with varied recitation experience, voices, accents, phones, distances, realistic indoor noise, and ordinary recording behavior. Include accepted pause/waqf/resumption variants only after qualified review.

### 5.2 Partition design

Maintain distinct train, development, calibration, and final held-out test sets. Split by speaker, and where practical recording session and passage, to reduce leakage. A speaker must not appear across train and final test. Report any unavoidable overlap explicitly.

Use a separate adversarial/critical challenge set for false-qualified analysis. Do not tune model weights, thresholds, rules, or prompt logic on the final held-out test set. Lock its manifest and checksum before final evaluation.

Use a mix of naturally occurring learner recordings with consent and expert labels; controlled correct examples; controlled error examples for coverage of rare conditions; and accepted variants and difficult but valid recordings. Planted errors are useful for coverage but must not dominate the test set or be treated as equivalent to natural learner mistakes.

### 5.3 Expert review and ground truth

- Use at least two qualified reviewers for ambiguous or qualification-relevant examples where feasible.
- Use an adjudication procedure and retain disagreement labels rather than silently forcing consensus.
- Define an explicit rubric per task and category.
- Review the canonical Quran reference and reading tradition version.
- Do not use the model's own output as ground truth.
- A qualified human reviewer, not the model, approves which categories and variants are eligible for user-facing feedback.

## 6. Evaluation protocol

### 6.1 Passage matching / completion

Measure passage/ayah coverage and sequence accuracy; omission, insertion, substitution, repetition, and out-of-order detection; incomplete passage/early stop detection; confusion between a correct variant and an actual content mismatch; WER/CER only as supporting ASR diagnostics, not as the access policy itself.

### 6.2 Safety-critical decision metrics

Report false-qualified rate on attempts that should not qualify; false-not-qualified rate on attempts that should qualify; uncertain rate and reasons; technical failure / unsupported input rate; precision/recall by error type and passage length; calibration quality (e.g. reliability curves and expected calibration error, with method disclosed); confidence intervals and sample counts, especially for false-qualified outcomes.

The false-qualified rate is the key safety measure because a false pass may grant temporary access. The false-not-qualified rate matters for fairness and user trust. UNCERTAIN is a legitimate result, not a defect to suppress.

Set acceptance thresholds and the minimum critical challenge-set size before the final test run, based on a stated risk tolerance and a statistical rationale. Do not invent thresholds after seeing test results or select a threshold solely to maximize pass rate. If sample size is too small to support the desired risk bound, report that the risk is unproven.

### 6.3 Pronunciation/tajwid categories

For each enabled class and phonetic context, report number of examples, speakers, sessions, and devices; precision, recall, false-flag rate on valid recitation, and missed-error rate; performance on held-out speakers; performance under noise, distance, different microphones, and pace; accepted-variant handling; per-group limitations and confidence intervals.

No overall accuracy number may hide weak performance in a specific class or user group.

### 6.4 Device performance

On representative low-, mid-, and high-tier Android phones, measure model/package size and first installation/download size; peak resident memory and load time; end-to-end latency by passage length; p50/p90/p95/worst-case latency; sustained thermal behavior and battery use across repeated sessions; behaviour under memory pressure and competing foreground load; offline inference with network disabled after approved assets are installed; numerical/decision impact of INT8 or other quantization compared with FP32.

A model that only meets a benchmark on clean studio audio or a single high-end handset is not production-ready.

## 7. Qualification policy and human governance

Before a model may return production QUALIFIED for access decisions: Product owner defines the activity-specific completion policy; qualified Quran reviewers approve accepted variants, waqf/resumption, partial coverage, and any pronunciation-related qualification rules; ML engineering locks model/runtime/asset revisions and validation protocol; final held-out results meet thresholds approved before the test; privacy/legal approves dataset governance, model network behavior, retention, and notices; Android engineering demonstrates offline inference on supported devices; product owner accepts documented limitations and keeps a human/support pathway for user concerns.

Initial prototype outputs must be PROTOTYPE_MATCH, PROTOTYPE_MISMATCH, PROTOTYPE_UNCERTAIN, or TECHNICAL_FAILURE. They must not trigger access, update verified progress, or be presented as religious judgments.

For production, the activity/application layer may map a reviewed assessment to QUALIFIED, NOT_QUALIFIED, UNCERTAIN, or TECHNICAL_FAILURE. CANCELLED remains an application-layer terminal attempt status. The model itself does not change focus-controller state.

If the quality gate fails, automatic qualification and app access remain disabled. The product may still offer non-gating reading/practice or teacher-supported activity where the product owner explicitly approves it.

## 8. Prototype execution stages

### Stage A — Offline smoke and packaging

- Pin candidate model revision and checksums.
- Verify model, tokenizer, runtime, and dataset license inventory.
- Run a small local smoke set for loading, output shape, and deterministic repeatability.
- Confirm no model/runtime network activity during inference.

### Stage B — Comparative baseline

- Evaluate tiny and small on the same development and held-out partitions.
- Compare content-match coverage, error types, uncertainty, latency, memory, and quantization loss.
- Keep all scores diagnostic; no access decisions.

### Stage C — Real-world recording validation

- Test ordinary phone recordings, quiet/noisy rooms, near/far microphone positions, short/long passages, voice diversity, accents, and user experience levels.
- Add natural learner recordings only under the consent and governance protocol.
- Conduct expert adjudication.

### Stage D — Calibration and challenge-set evaluation

- Fit calibration only on the calibration set.
- Freeze model, runtime, preprocessing, and policy versions.
- Run once on the locked challenge and final test sets.
- Report confidence intervals and subgroup limitations.
- Any post-test change requires a new versioned evaluation run.

### Stage E — Release decision

Issue one of: PASS_FOR_LIMITED_SHADOW_EVALUATION, REVISE_AND_RETEST, or NO_GO_FOR_AUTOMATIC_QUALIFICATION. Even a pass does not by itself authorize release: product, religious, legal/privacy, Android, and Play gates must all pass.

## 9. Output artifacts

The prototype must produce a pinned model/runtime/asset manifest with license and checksum inventory; dataset governance and split manifest (metadata only, not raw recordings in Git); annotation rubric and adjudication log; model evaluation report with subgroup metrics and confidence intervals; calibration report; critical challenge-set report; Android device performance report; local network/privacy test report; and signed decision record with limitations and owners.

## 10. Privacy test checklist

- Capture local network traffic during first launch, asset download, recording, inference, errors, cancellation, and cleanup.
- Confirm that no raw audio, transcript, phonemes, embeddings, results, passage data, selected-app identifiers, or diagnostics are transmitted.
- Confirm model assets can run offline after installation.
- Check manifest/network permissions and SDK behavior at exact pinned revisions.
- Confirm audio files/buffers are erased on success, failure, cancellation, process interruption, and next-start cleanup.
- Confirm there are no remote analytics, crash, ad, or support SDKs in the baseline build.
- Keep all validation artifacts under local/test access controls and apply the approved deletion schedule.

## 11. References and best-practice basis

- ASR data partitioning and speaker/session generalization: https://arxiv.org/abs/2208.12888
- Mobile on-device Quran recitation assessment and limitations: https://aclanthology.org/2026.arabicnlp-main.30.pdf
- Quranic pronunciation assessment benchmark: https://www.isca-archive.org/interspeech_2025/elkheir25b_interspeech.pdf
- QuranLab calibration methodology (method reference only, not a model/SDK endorsement): https://sdk.quranlab.ai/docs/engine
- sherpa-onnx: https://github.com/k2-fsa/sherpa-onnx
- Abdou Quran-ASR tiny: https://huggingface.co/Abdou/quran-asr-tiny
- Abdou Quran-ASR small: https://huggingface.co/Abdou/quran-asr-small
- Android microphone capture API: https://developer.android.com/reference/android/media/AudioRecord
- Android microphone permission guidance: https://developer.android.com/training/permissions/requesting

## 12. Open decisions

- Final candidate model and exact revision.
- Commercial use, bundling, conversion, redistribution, and training-data rights for every artifact.
- Runtime and supported ABI/device profile.
- Qualification policy approved by qualified reviewers.
- Accepted waqf/resumption and partial-completion behavior.
- Final challenge-set size and statistical design.
- Numeric quality and performance thresholds.
- Dataset access, consent, retention, and deletion owners.
- Initial feedback categories; tajwid remains off until separately validated.
