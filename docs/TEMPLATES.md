# Project Templates

Gunakan template ini sebagai titik awal. Isi hanya informasi yang diketahui; tandai hal yang belum diketahui sebagai OPEN.

## 1. Feature Specification

- Feature ID:
- Status: PROPOSED / READY FOR PLAN / APPROVED / IMPLEMENTED / VERIFIED
- Owner / last updated:
- Requirement IDs:
- Related ADRs:

### User problem and goal
Apa masalah pengguna dan hasil yang ingin dicapai?

### Non-goals
Apa yang tidak dilakukan fitur ini?

### User flow
1.
2.
3.

### Functional behavior and failure states
Jelaskan normal flow, boundary cases, loading, denied, unavailable, uncertain, interrupted, recovery.

### Acceptance criteria
| ID | Given | When | Then | Test ID |
|---|---|---|---|---|

### Data and privacy
Data dibaca/ditulis/disimpan/dikirim; permission dan alasan; disclosure/consent; deletion/reset.

### Platform/API constraints
Fakta Android/library, versi, URL. Tandai yang belum diverifikasi.

### Risks and mitigations
| Risk | Impact | Mitigation | Evidence |
|---|---|---|---|

### Test plan and demo notes
Petakan setiap AC ke test dan perilaku APK yang perlu diamati owner.

### Open questions
Feature tidak READY FOR PLAN bila ada pertanyaan blocker.

## 2. Implementation Plan

- Feature ID:
- Branch / PR:
- Status: PROPOSED / APPROVED / IN PROGRESS / VERIFIED

### Baseline
Current commit; files; existing tests; observed behavior; baseline results.

### Proposed approach
Perubahan terkecil yang memenuhi spec dan cocok dengan arsitektur.

### Expected file changes
| Path | Change | Why |
|---|---|---|

### Interface/data changes
API, model, persistence, permission, manifest, dependencies, migrations.

### Alternatives and risks
| Option/risk | Benefit/impact | Decision/mitigation |
|---|---|---|

### Tests
| Test ID | Type | Expected | Command/device |
|---|---|---|---|

### Evidence and approvals
Source/version checked; approval required; owner decision.

### Completion report
Files, commit, PR, commands, test results, build, APK artifact/SHA, manual checks, limitations.

## 3. Architecture Decision Record (ADR)

- ADR ID/title:
- Status: PROPOSED / ACCEPTED / SUPERSEDED
- Date / decision owner:

### Context
Mengapa keputusan diperlukan?

### Decision
Satu keputusan yang jelas.

### Alternatives
| Option | Benefit | Cost/risk | Why selected/rejected |
|---|---|---|---|

### Evidence
Official docs, version, experiment, test report, URLs.

### Consequences
Apa yang menjadi lebih mudah/sulit/berisiko?

### Revisit when
Bukti/peristiwa pemicu peninjauan ulang.

### Supersedes
ADR lama atau pengganti.

## 4. Bug Report

- Bug ID / feature / requirement:
- Severity: Critical / High / Medium / Low
- APK version/build, commit SHA, workflow/artifact:
- Phone brand/model, Android/API, date/time:

### Summary
Satu kalimat.

### Steps to reproduce
1.
2.
3.

### Expected / Actual
Apa yang seharusnya vs apa yang terjadi?

### Reproducibility
Always / Sometimes / Once / Unable to reproduce.

### Evidence and impact
Screenshot/video/log yang aman; dampak ke setup/blocker/audio/tilawah/unlock/recovery.

Jangan sertakan password, token, signing key, data pribadi, notifikasi, atau audio mentah kecuali diminta untuk test spesifik dengan consent.
