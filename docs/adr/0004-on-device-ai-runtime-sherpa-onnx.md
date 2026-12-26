# ADR-0004: On-Device Speech Runtime — sherpa-onnx / ONNX Runtime Evaluation Path

- **Status:** PROPOSED — runtime candidate for evaluation only; not a production approval
- **Date:** 27 December 2026
- **Decision owner:** Product owner + ML/Android lead + qualified Quran reviewers for acceptance policy
- **Scope:** Android on-device Quran recitation content-ASR prototype

## Context

Quran First requires local/offline recitation processing. The runtime must support the selected model's tensor/operator interface, audio preprocessing, CPU fallback and measurable performance across real devices. It must not transmit user audio, transcript, phonemes, embeddings or scores.

The current AI feasibility specification identifies the Abdou Quran-ASR tiny/small models as candidates. Current model cards state that both provide an ONNX artifact compatible with the sherpa-onnx Zipformer CTC interface and an offline Android usage path. This is a particularly direct route compared with converting the model to another runtime before basic model quality is known.

## Options considered

| Option | Advantages | Trade-offs / risks | Assessment |
|---|---|---|---|
| sherpa-onnx with ONNX Runtime | Direct Android Kotlin/Java integration; offline ASR/audio pipelines; current Quran ASR candidates publish compatible ONNX artifacts; CPU baseline and execution-provider paths; mature upstream Android examples | Native C++/JNI libraries and ABI packaging; runtime/APK size; audio preprocessing/tokenizer contracts; provider/operator support varies by model/device; exact model weights/data licence must be checked separately | Preferred first evaluation path |
| ONNX Runtime Mobile directly | Broad model support, Android Java/Kotlin API, CPU/XNNPACK and optional NNAPI; can build custom reduced runtime | More application-owned audio preprocessing, decoding and ASR pipeline; supported operators/provider partitioning must be checked; model code may need adaptation | Comparator/fallback if sherpa wrapper is too restrictive |
| LiteRT | Google-supported Android inference runtime; CPU/GPU/NPU delegate ecosystem and quantization tools; attractive for models exported/converted to LiteRT | Candidate Quran ONNX model is not a LiteRT artifact; conversion may need unsupported operators/custom ops and numerical parity proof; no reason to convert until model is benchmarked | Do not select as initial runtime; keep as alternative only if conversion is validated |
| MediaPipe Tasks | Convenient packaged task APIs for supported task formats, especially vision/text/audio task families | It is not a generic drop-in runtime for arbitrary ONNX Conformer-CTC models; model/task packaging and supported task contract must match | Not a direct fit for current model candidate |

## Recommendation

For the first local AI evaluation and Android prototype, evaluate **sherpa-onnx Android bindings with the published Abdou Quran-ASR tiny and small ONNX artifacts**. Start with CPU-only inference as the reproducible baseline. Treat NNAPI/QNN/NPU or other delegates as optional experimental optimizations only after CPU correctness and performance are measured.

Do not directly approve any model as a verifier:
- The tiny/small ASR outputs are bare Uthmani Arabic letters without harakat.
- Model cards explicitly say that the models cannot judge tajwid/vowelling.
- Benchmark results are the model publisher's reported results and contain dataset composition/overlap caveats; they are not independent evidence for Quran First's users.
- Phone recordings are more difficult than studio audio in the published benchmark.
- ASR content match does not establish all pronunciation/tajwid details or religious validity.

The runtime interface must be isolated behind `LocalRecitationVerifier` / `InferenceEngine` app-owned contracts. The runtime must not know about Focus Controller, overlay permissions or access timers. All audio/model input stays local. Any model asset download is an inbound-only operation without user-linked metadata.

### Artifact and license separation

The sherpa-onnx repository states Apache-2.0 for the runtime code. This does **not** automatically license model weights or training data. The Abdou model cards currently state MIT for the quran-asr-tiny and quran-asr-small model code/weights, but the datasets listed by the model authors have separate terms; some dataset permissions are not stated in the model card. Check every exact artifact/revision and data source before shipping. Pin Hugging Face commit revisions and SHA-256 checksums. Preserve NOTICE/attribution and upstream licence texts.

### Model candidates

| Candidate | Reported int8 artifact size | Parameters | Reported held-out benchmark (WER/CER) | Important caveat |
|---|---:|---:|---:|---|
| Abdou/quran-asr-tiny | about 19 MB | 16M | about 7.08 / 2.86 (int8) | Phone subset harder; 18.34 / 5.81 in the reported phone subset; bare letters only |
| Abdou/quran-asr-small | about 36 MB | 33M | about 4.49 / 2.17 | Benchmark caveats, no harakat/tajwid assessment; memory and latency must be measured |

The table reproduces model-publisher claims for candidate prioritization, not independently validated Quran First outcomes.

## Consequences

Positive:
- Direct model-to-runtime integration path with less conversion work.
- Offline Android speech-recognition support and CPU reference baseline.
- Runtime is replaceable behind an app-owned interface.

Costs/risks:
- Native runtime libraries add APK/AAB size by ABI.
- Execution-provider performance and operator coverage vary by device.
- ASR quality remains distinct from qualification-policy accuracy.
- Model artefact/data rights and test corpus provenance require per-item review.

## Validation before ACCEPTED

1. Pin exact ONNX model revision, tokens, sherpa-onnx release, Android AAR/native libraries, NDK/ABI and licences.
2. Demonstrate inference with network disabled on a low/mid/high Android device.
3. Test exact tensor/audio contract (16 kHz mono, 80-dimensional Kaldi-compatible fbank and Zipformer CTC input/output); verify audio preprocessing parity.
4. Compare FP32 and INT8 predictions; report differences and false mismatch/false match outcomes.
5. Measure app/AAB plus model download size, peak memory, first-load time, p50/p90/p95 latency, sustained thermal load, and battery per task.
6. Run with CPU baseline first; evaluate XNNPACK/NNAPI/QNN only as separate measured experiments. Check partial operator assignment and fallback; a provider registration message is not proof that the whole model runs on the accelerator.
7. Confirm no network egress for audio, transcript, phonemes, embeddings, confidence or result; capture and inspect network traffic.
8. Evaluate on the governed speaker/session-disjoint Quran First challenge set, including ordinary learner phone recordings.
9. Do not produce production `QUALIFIED` and do not connect results to the Focus Controller until qualification-policy and expert review gates pass.

## Sources

- sherpa-onnx Android: https://k2-fsa.github.io/sherpa/onnx/android/index.html
- sherpa-onnx upstream repository and Apache-2.0 runtime code: https://github.com/k2-fsa/sherpa-onnx
- ONNX Runtime Mobile: https://onnxruntime.ai/docs/tutorials/mobile/
- ONNX Runtime Android build: https://onnxruntime.ai/docs/build/android.html
- ONNX Runtime XNNPACK execution provider: https://onnxruntime.ai/docs/execution-providers/Xnnpack-ExecutionProvider.html
- ONNX Runtime NNAPI execution provider: https://onnxruntime.ai/docs/execution-providers/NNAPI-ExecutionProvider.html
- LiteRT Android: https://ai.google.dev/edge/litert/android
- LiteRT delegates: https://ai.google.dev/edge/litert/performance/delegates
- Abdou Quran-ASR tiny model card: https://huggingface.co/Abdou/quran-asr-tiny
- Abdou Quran-ASR small model card: https://huggingface.co/Abdou/quran-asr-small
- Small Conformer-CTC Models for On-Device Quranic Recitation Recognition: https://doi.org/10.5281/zenodo.23761690
