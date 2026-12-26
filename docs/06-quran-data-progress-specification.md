# Quran Data & Progress Specification

**Status:** Approved direction; official API cost, paid-app use, local-caching, and data-use terms must be confirmed before production integration  
**Product:** Quran First  
**Parent documents:** [Product Vision](01-product-vision.md) · [User Flow](02-user-flow.md) · [Product Requirements](03-product-requirements.md) · [Technical Architecture](05-technical-architecture.md)

## 1. Purpose

This document specifies how Quran First should identify Quran passages, support passage selection, preserve independent tilawah and memorization progress, and build understandable activity history and summaries.

It defines the logical data model and behavior needed by the product. The selected content direction is the Indonesian Mushaf Standar Indonesia (MSI) type Usmani using Hafs 'an 'Asim, with Qur'an Kemenag API as the preferred authoritative provider. API cost and app-use rights must be confirmed in writing before production integration. Audio reference, database engine, and progress-scoring formula remain open.

## 2. Scope and core principles

The initial product must support:

- Passage selection by surah and ayah range.
- Passage selection by page range in the Quran edition supported by the app.
- An optional sequential journey from the beginning of the Quran to the end.
- Free selection of another passage at any time; users must not be forced to follow the sequential journey.
- Separate last-completed positions for tilawah and memorization.
- A continuation suggestion for the next activity of the same type.
- A dated history that distinguishes attempts from successfully verified activities.
- Daily and weekly summaries based on the underlying activity records.

The data model must follow these principles:

1. **Stable identity:** A passage must remain identifiable independently of how it is displayed on screen.
2. **Edition awareness:** Page numbers and some text/display details depend on a selected Quran edition. A page number alone is not a universal passage identifier.
3. **No silent progress:** Only an activity that passes the approved verification/qualification policy may advance verified progress.
4. **Independent activity types:** Tilawah progress must not overwrite memorization progress, and vice versa.
5. **Flexible selection:** A user may continue, choose a different passage, or start a sequential journey without losing the record of what was actually completed.
6. **Traceable history:** Progress summaries must be reproducible from recorded activity, not from manually adjusted totals.
7. **Local-first privacy:** Quran passage and progress data should be usable on-device. Raw recitation audio is not uploaded for cloud inference.
8. **Content integrity:** The app must know which Quran content edition/version was used for a passage and verification attempt.

## 3. Quran content identity

### 3.1 Canonical passage identity

The canonical way to identify a passage is by:

- Quran content edition identifier;
- surah identifier; and
- starting and ending ayah numbers within that surah.

A passage reference therefore needs an edition context and an inclusive ayah range. A single ayah can be represented as a range where the start and end ayah are the same.

This reference is the durable identity used by history, progress, verification requests, and continuation positions. Represent it as an inclusive, contiguous range in canonical Quran order, with an explicit starting `(surah, ayah)` coordinate and ending `(surah, ayah)` coordinate. A range may cross a surah boundary when it is produced by a page-range selection. The initial manual surah/ayah picker may remain limited to a range within one surah. Page numbers are useful for user selection and display, but must be resolved to canonical surah/ayah coordinates before an activity is stored.

### 3.2 Edition identity

Each supported Quran content package must have a stable edition identifier and metadata sufficient to explain what the user is reading and what the verifier is using.

Proposed edition metadata:

| Field | Purpose |
|---|---|
| Edition ID | Stable identifier used by passages and history. |
| Display name | User-facing name of the supported Quran edition. |
| Content language/script | Describes the included text/script representation. |
| Recitation tradition | Identifies the recitation tradition the content/reference is intended to support, initially Hafs 'an 'Asim. |
| Publisher/source | Identifies the source or provider. |
| Version | Identifies the content release/version. |
| Integrity checksum | Allows the app to detect an incomplete or altered content package. |
| License/attribution metadata | Stores the required attribution and usage terms. |
| Page-layout profile | Identifies the page numbering/layout mapping associated with this edition, if supplied. |

**Selected standard:** Mushaf Standar Indonesia (MSI), **jenis Usmani**, for general users and using the Hafs 'an 'Asim recitation tradition. MSI is the Indonesian government-standard reference for mushaf publication and tashih. The Usmani type is the appropriate general-use variant; Bahriyah and Braille are specialized variants.

**Preferred authoritative data provider:** Qur'an Kemenag API operated by Lajnah Pentashihan Mushaf Al-Qur'an (LPMQ), Kementerian Agama RI. Its official API portal describes the service as an API for Mushaf Standar Indonesia and lists Quran text in Rasm Usmani.

**Access procedure:** The published process requires API registration, a formal application letter addressed to the Head of LPMQ, submission by email to LPMQ (with the stated copy to the Quran Kemenag email), and completion of a survey after activation. LPMQ then provides the token and API endpoints.

**No-cost requirement:** The public API instructions do not publish a fee schedule or explicitly guarantee that API access and application use are free. Therefore, before production integration, Quran First MUST obtain written confirmation from LPMQ that the requested access, app embedding, local caching/offline use, and any redistribution needed by the app are permitted without a fee. The project MUST NOT describe the API as free until this is confirmed. If fees or conditions conflict with the product's free-source requirement, do not proceed with a paid source; return to source selection and validate an alternative before implementation.

**Rights and assets:** LPMQ's published reference to PMA 44/2016 explains that Quran text itself does not have copyright, while the specific calligraphy/typesetting, reading marks, tajwid/qira'at presentation, and ornaments in a published mushaf may be protected by the relevant publisher. Do not copy page images, a publisher's font, decorative assets, or a rendered page layout on the assumption that they are automatically free. Obtain the applicable permission or use a separately cleared asset. The API's own conditions and any provider-specific rights still need written confirmation.

Do not assume that all Quran text datasets, audio files, fonts, calligraphic assets, page-layout data, and translations share the same license.

### 3.3 Quran content entities

The logical content model should provide the following entities:

| Entity | Key information | Notes |
|---|---|---|
| QuranEdition | edition ID, name, version, source, script, recitation tradition, checksum, license metadata | Defines the content package and its identity. |
| Surah | edition ID, surah number, Arabic name, supported display names, metadata | Surah identity is scoped to a content edition. |
| Ayah | edition ID, surah number, ayah number, canonical text reference, optional display text | Must preserve source numbering and text integrity. |
| PageMapping | edition ID, page-layout profile, page number, first and last canonical passage references, optional layout metadata | Page mapping is edition-specific and must come from a verified, cleared MSI Usmani layout dataset. The public API portal does not describe its page-mapping endpoints; obtain confirmation/data from LPMQ rather than scraping undocumented endpoints or assuming a third-party page map matches MSI. |
| PassageReference | edition ID, start surah/ayah coordinate, end surah/ayah coordinate, canonical order/range validation | Canonical contiguous reference for a selected activity; supports a cross-surah range when generated from a verified page range. |
| ContentAsset | asset ID, type, version, checksum, license/attribution | May represent text, audio reference, font, or other content assets if approved. |

The content model must not assume that an ayah is always wholly contained on one page. A page-selection flow must resolve a page range to the exact canonical passage boundaries defined by the approved page-layout dataset. A multi-page selection may cross surah boundaries and must still resolve to one valid contiguous canonical Quran range.

### 3.4 Text and display variants

The canonical content package must identify the exact text/script representation used for the initial release. Potential display variants, translations, transliteration, tajwid coloring, or alternate scripts must not be mixed into the initial scope by assumption.

If multiple display variants are added later, they must map to the same stable passage identity and be clearly labelled. The verifier must use an explicitly selected and validated reference, not whichever text happens to be displayed by the UI.

## 4. Passage selection behavior

### 4.1 Selection by surah and ayah range

The user must be able to:

1. choose a surah;
2. choose a starting ayah;
3. choose an ending ayah in the same surah;
4. review the resolved passage before starting; and
5. begin tilawah or memorization with that passage.

Validation rules:

- The selected surah must exist in the active Quran edition.
- The starting and ending ayah numbers must exist in that surah.
- The ending ayah must not precede the starting ayah.
- The resolved passage must be stored using canonical edition/surah/ayah identifiers.
- A passage spanning multiple surahs is not part of the current minimum selection requirement unless explicitly added later.

### 4.2 Selection by page range

The user must be able to choose a starting page and ending page from the active edition's supported page map.

Validation rules:

- Page selection must be available only when the active content edition has a verified page-layout mapping.
- The start page must not be after the end page.
- The selected page range must resolve to canonical passage boundaries before the activity begins.
- The UI must display the resolved surah/ayah range so the user can confirm what will be read or memorized.
- The activity record must preserve both the canonical passage reference and the selection method/page range used by the user.
- If a page map is unavailable, incomplete, or inconsistent, page-based selection must be disabled with a clear explanation. The app must not guess the passage boundaries.

### 4.3 Sequential journey

The user may choose an ordered journey from the beginning of the Quran to the end.

For a sequential journey:

- The app offers the next unfinished passage based on that activity type's saved sequential position.
- The user can accept the suggestion or freely choose another passage.
- The app must not force sequential use or prevent passage selection outside the suggested next position.
- The sequential journey state must be stored separately for tilawah and memorization.
- The journey may only advance after a passage has successfully qualified under the approved verification rules.
- An interrupted, cancelled, failed, or uncertain attempt must not be treated as completed.
- The exact passage size or chunking rule for the sequential journey is **OPEN**. It may not be assumed to be one page, one surah, or a fixed number of ayat until approved.

The app must avoid describing the full journey as completed unless all required passages under the chosen completion definition have verified records. The definition of completion, including how skipped or manually selected passages affect the sequential journey, remains open.

### 4.4 Free passage selection

At any time, the user may select a different surah/ayah range or page range. A manual selection must not be blocked because it is not the next sequential passage.

After a manually selected passage qualifies, Quran First must update the last-completed record for that activity type. The rule for how a manual selection affects the separate sequential journey cursor remains an explicit open decision; the system must retain enough information to support either an independent sequential cursor or a cursor recalculated from verified coverage.

## 5. Independent tilawah and memorization progress

Quran First must store independent progress for:

- **Tilawah:** the last successfully verified tilawah passage and its continuation suggestion.
- **Memorization:** the last successfully verified memorization passage and its continuation suggestion.

The two progress tracks must never overwrite one another.

### 5.1 Last completed passage

For each activity type, store the most recently completed qualifying passage, including:

- canonical edition and passage reference;
- original selection method (surah/ayah or page range);
- verification outcome and qualification-policy version;
- completion timestamp; and
- associated activity-history identifier.

This answers: "What passage did I most recently complete successfully in this activity type?"

### 5.2 Sequential journey cursor

If sequential journey mode is supported, store a separate cursor for the next suggested passage in that journey.

This answers: "Where should I continue if I choose to follow the ordered Quran journey?"

Keeping this separate from the last-completed passage prevents a free passage choice from being confused with sequential completion. The product decision governing how manual selections affect this cursor remains open.

### 5.3 Continuation experience

When the user starts tilawah or memorization again:

1. Quran First checks the saved progress for that activity type.
2. If a last-completed passage exists, the app may offer a distinct "continue from the last completed passage" suggestion for that activity type.
3. If a sequential-journey cursor exists, the app may offer a separate "continue the ordered journey" suggestion.
4. Each suggestion must identify the surah/ayah range and, where applicable, the page range.
5. The user can accept either available suggestion or choose a different passage.
6. The app must not change either saved position merely because a suggestion was displayed or selected.
7. The relevant last-completed passage and sequential cursor change only after the activity qualifies and the applicable journey rule is satisfied.

For the first activity of a type, when no progress exists, the user may select any passage or choose to start the sequential journey from the beginning.

## 6. Activity and verification records

### 6.1 Attempt versus verified completion

An activity attempt and a verified completion are different concepts.

The history model must preserve an attempt even when it does not qualify, is cancelled, is uncertain, or fails for a technical reason, according to the approved retention policy. A failed attempt must never be counted as verified progress.

Proposed activity outcomes:

| Outcome | Meaning | Advances verified progress? |
|---|---|---|
| QUALIFIED | The activity satisfies the approved qualification policy. | Yes. |
| NOT_QUALIFIED | The activity does not satisfy the qualification policy. | No. |
| UNCERTAIN | The system cannot determine whether it qualifies. | No. |
| TECHNICAL_FAILURE | The activity could not be evaluated due to a technical problem. | No. |
| CANCELLED | The user cancelled before a qualifying result was produced. | No. |

These are proposed data-level outcomes. Their exact user-facing wording and retention rules must align with Document 7 and the privacy specification.

### 6.2 Activity record fields

A logical activity record should contain:

| Field | Purpose |
|---|---|
| Activity ID | Unique identifier for the attempt. |
| Activity type | Tilawah or memorization. |
| Passage reference | Canonical Quran edition and inclusive surah/ayah range. |
| Selection method | Surah/ayah, page range, or sequential journey. |
| Page range | Original selected page range when page selection was used. |
| Started timestamp | When the user began the activity. |
| Submitted timestamp | When the user submitted the activity, if applicable. |
| Completed timestamp | When a qualifying completion was confirmed, if applicable. |
| Outcome | Qualified, not qualified, uncertain, technical failure, or cancelled. |
| Qualification policy version | Identifies the rules applied to the activity. |
| Verifier version | Identifies the local verification engine/model version where needed for reproducibility. |
| Content edition/version | Identifies the Quran reference used. |
| Result summary | Minimal user-understandable explanation and approved diagnostics. |

Do not store raw audio in the activity record. Any audio-retention feature requires a separate, explicit product and privacy decision.

### 6.3 Attempts and retries

A retry should create a distinguishable attempt record or attempt revision so the history does not imply that an earlier failed attempt qualified. The exact retry grouping and how retries appear to users remains open.

The product must not silently overwrite a previous outcome. If a later attempt qualifies, that qualifying attempt should be identifiable as the event that advanced progress.

## 7. Progress summaries and reporting

### 7.1 Source of truth

The activity history is the source of truth. Progress summaries are derived from qualifying records and must not be maintained as unrelated counters that can drift from history.

At minimum, the app should support:

- a dated activity history;
- a daily summary; and
- a weekly summary.

Each view must distinguish tilawah from memorization.

### 7.2 Summary rules

- Only qualified records contribute to verified-completion totals.
- Attempted, not-qualified, uncertain, cancelled, and technical-failure records may appear in history but must not be counted as verified completion.
- A report must identify the period it covers.
- The app must use a consistent and documented local-date boundary for daily and weekly summaries.
- A record must be counted once in its relevant summary, even if the UI shows it in multiple places.
- Editing or deleting a history record, if ever permitted, must cause derived summaries to be recalculated consistently.
- A missing or unavailable Quran reference must not be silently interpreted as zero progress.

Exact progress measures—such as completed ayat, passages, pages, recitation duration, consistency, or streaks—remain open. Do not create a combined score for tilawah and memorization without a separately approved definition.

### 7.3 Date and timezone handling

Store activity timestamps in a timezone-safe form, such as UTC instants, and calculate local daily/weekly groupings using the user's applicable local timezone.

The product must define how historical records are grouped if the user changes timezone. The rule must be consistent and documented; it must not silently move activity between reporting periods in a way that misleads the user.

The exact start of the week for weekly reports is an **OPEN** product decision.

## 8. Data integrity and content validation

Quran content is a high-integrity reference dataset. The initial content import/build process must be repeatable and verifiable.

Before a content package can be used, validate at least:

- every expected surah identifier is present exactly once for the selected edition;
- surah ordering and metadata are internally consistent;
- ayah identifiers are unique within each surah and edition;
- ayah text is present and conforms to the source package;
- passage references resolve to existing ayat;
- page mappings resolve to valid passage boundaries;
- page numbers do not have unexplained gaps or duplicates within the approved page-layout profile;
- content version and checksum match the packaged manifest;
- required source attribution and license metadata are present; and
- verifier references, if bundled, match the same approved content edition and recitation assumptions.

The expected counts, exact textual validation procedure, and source reconciliation method must be derived from the approved LPMQ MSI Usmani dataset. Do not hard-code assumed counts or use an unverified third-party mirror as the production reference.

A failed integrity check must prevent the affected content package or page-selection feature from being marked ready. It must not silently fall back to a different edition or text source.

## 9. Local storage and privacy boundaries

For the initial on-device product:

- Quran content may be bundled with the app or installed as a separately versioned local content package, subject to source license and update requirements.
- User activity history and progress positions should be stored locally.
- Raw recitation audio should be processed locally and not uploaded for cloud inference.
- Raw audio should not be retained by default after verification buffers are no longer needed.
- Diagnostics should not include raw audio or unnecessary user-linked passage details.
- The app should be able to identify the content edition/version associated with each history record even after a content package update.
- Content updates must not silently rewrite the meaning of previously stored activity records.

Document 9 defines the approved baseline privacy and data-handling policy. The exact local database, encryption implementation, key lifecycle, backup configuration, deletion/export implementation, and content-update delivery mechanism remain technical decisions to close before production. For Quran content, use the approved MSI Usmani source package and do not bundle publisher-rendered page images, fonts, or decorative assets unless the required rights are confirmed.

## 10. Functional acceptance criteria

The initial implementation should pass these scenarios:

1. A user can select a surah and a valid starting/ending ayah within that surah.
2. Invalid or reversed ayah ranges are rejected with a clear explanation.
3. A user can select a supported starting/ending page when a verified page map exists.
4. A page range resolves to canonical surah/ayah boundaries and displays those boundaries before the activity starts.
5. Page selection is unavailable when the active edition has no verified page map.
6. A user can choose an optional sequential journey from the beginning of the Quran.
7. A user can freely select another passage without being forced to use the sequential suggestion.
8. A qualified tilawah activity updates tilawah history and tilawah progress only.
9. A qualified memorization activity updates memorization history and memorization progress only.
10. A failed, cancelled, uncertain, or technically failed activity does not advance verified progress.
11. On the next tilawah activity, the app offers the saved tilawah continuation suggestion when one exists.
12. On the next memorization activity, the app offers the saved memorization continuation suggestion when one exists.
13. Changing tilawah progress does not modify memorization progress, and changing memorization progress does not modify tilawah progress.
14. History distinguishes attempts from qualified completions.
15. Daily and weekly summaries are derived from qualified records and distinguish tilawah from memorization.
16. Each activity record identifies the Quran edition/version and qualification policy used.
17. Invalid or corrupted content packages are not marked ready for use.
18. Content updates do not silently change the interpretation of older history records.

The acceptance criteria do not establish verification accuracy thresholds or the exact sequential-journey chunk size. Those belong to later approved specifications.

## 11. Decisions still open

The following decisions are intentionally unresolved:

1. Written confirmation from LPMQ that Qur'an Kemenag API access and the required app use (including local caching/offline availability if needed) are available without a fee and under terms Quran First can satisfy. This is a release gate because the public portal does not publish pricing.
2. The exact MSI Usmani content/API version and script representation to pin for the first release.
3. The exact MSI Usmani page-layout profile and whether LPMQ can provide a free, authorized page-to-ayah mapping for page-range selection.
4. Required metadata such as juz, hizb, rub', sajdah, or other navigation markers in the initial release.
5. Whether translation, transliteration, tajwid coloring, or alternate display scripts are in scope.
6. Audio reference source, reciter selection, licensing, segmentation, and alignment with the selected MSI Usmani text edition.
7. Exact content package format, update process, checksum/signature strategy, and offline installation behavior.
8. Sequential journey chunk size and the rule for advancing to the next passage.
9. How a manually selected passage affects the separate sequential journey cursor.
10. Whether sequential journey completion means every ayah was verified, and how gaps, repeats, or out-of-order selections are represented.
11. Exact progress metrics and units for tilawah and memorization.
12. Daily/weekly date boundaries and the first day of the week.
13. Retry grouping and the presentation of repeated attempts in history.
14. Retention, deletion, backup, and export behavior for activity history and progress.
15. Whether users may edit or delete activity records and, if so, how derived progress is recalculated.

These decisions must be made explicitly with content, licensing, product, verification, and privacy evidence. Do not fill them by assumption.


## 11A. Content acquisition and validation gates

Do not begin production integration from public-page descriptions alone. Obtain written provider confirmation from LPMQ covering:
- API access and commercial application use;
- fees or explicit no-fee terms;
- local caching and offline use;
- redistribution/bundling, attribution and update rights;
- permitted request volume and token lifecycle;
- availability, rights and versioning of the exact MSI Usmani page-to-ayah map.

Do not call undocumented endpoints, scrape pages to reconstruct page mappings, or substitute a third-party mushaf layout. If a verified authorized page map is unavailable, keep page selection disabled and explain why. Surah/ayah selection may proceed only with the approved content source/version.

For every imported package, keep a manifest with provider, edition, script, recitation tradition, content version, retrieval date, checksum, license/terms and attribution. Validate canonical identifiers, exact text integrity, surah ordering, duplicate/missing ayat, page boundary references, and compatibility with the verifier reference. A content update must be reviewed as a new immutable edition; historical activity records retain the edition/version originally used.

## 11B. Journey and progress decision dependencies

Document 03 must define, before implementation:
- the sequential chunk unit and how it resolves to a contiguous canonical passage;
- what happens when a user manually selects an out-of-order passage;
- whether journey completion means full verified coverage, how gaps/repeats are handled, and whether a cursor advances by the next unverified canonical passage;
- progress units separately for tilawah and memorization;
- local day/week boundary, week-start, and timezone-change grouping rule.

Until these are approved, store both the last-qualified passage and optional sequential cursor separately, but do not fabricate a percentage, streak, khatam completion, or next sequential passage.


## Audit remediation links

- [Decision Register](DECISION-REGISTER.md)
- [Android Feasibility Prototype](PROTOTYPE-ANDROID-FEASIBILITY.md)
- [AI Verification Prototype](PROTOTYPE-AI-VERIFICATION.md)
- [Best-Practice Research References](RESEARCH-REFERENCES.md)

The register is the single source of truth for unresolved decisions. Prototype specifications are evidence plans; they do not approve production permissions, model deployment, automatic access grants, or changes to the privacy baseline.

## 12. Relationship to following documents

- **Document 7 — AI Recitation Verification Specification:** defines local audio handling, verifier outcomes, qualification policy, retries, uncertainty, and the relationship between Quran reference content and model evaluation.
- **Document 8 — UI/UX Specification:** defines how users choose passages, review continuation suggestions, view history, and understand progress.
- **Document 9 — Data & Privacy Specification:** defines storage protection, retention, deletion, backup, export, and privacy controls.

