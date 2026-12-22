# Existing Block visual compatibility - build 184 candidate

The current assignment fixes missing Focus controls for displayed image references in existing Blocks. Reuse the shared PDF Focus renderer, original attachment and annotation ownership; no migration or manual Block update. See [CURRENT_STATE.md](CURRENT_STATE.md) for exact verification, delivery and next action. Build 183 is the preserved signed baseline until patch packaging completes.
# Transcribe integration and Chord Notepad foundation — delivered build 183

The owner assigns the shared Transcribe workspace refinement, section-specific ordered chord documents/notes, permanent piano/footer, recording-context snapshots, selectable Practice/Transcribe Blocks and Timed/Free practice. Reuse existing audio, Room, practice accounting, completion/reflection and earned rewards. This assignment supersedes the earlier deferral of selectable Block types and I1D. Harmonic interpretation, chord playback and Composer integration remain deferred. Compile and run one focused smoke pass; no comprehensive regression, new CI workflow or device matrix. See [workspace contract](docs/TRANSCRIBE_WORKSPACE.md) and [actual delivery](CURRENT_STATE.md).

# Transcribe workspace refinement

The assigned workspace refinement adds compact metronome and personal Free Record/history to dedicated Transcribe and removes regular Block waveforms. [Behavior and ownership](docs/TRANSCRIBE_WORKSPACE.md) · [Actual verification and delivery](CURRENT_STATE.md). PDF Focus remains preserved. Full Transcribe Block types and Timed/Free handling follow separately.

# PDF Focus Mode

PDFs in Block references and the Library have a full-screen reading and marking surface. Annotate exposes the existing tools immediately; each completed edit saves without leaving the document. Active practice keeps the same timer and metronome, with compact collapsible click controls. Block and Library markings have independent ownership. [Behavior and storage](docs/PDF_FOCUS_MODE.md) · [Verification and delivery](CURRENT_STATE.md).

> **December 4, 2026 — forward roadmap:** See [Integrated Musician's Workspace and Study Packs](PRACTICE_LOGGER_INTEGRATION_ROADMAP.md) for remaining practice.logger development, including Block/Transcribe/visual refinements, live Composer accompaniment and C7 recovery, Chord Notepad, portable .pl Study Packs, adaptive courses and the separate Homestead integration boundary. It supersedes earlier remaining-feature sequencing and isolated-Composer restrictions only where explicitly extended. Existing delivery history and data/verification policies remain; each implementation increment and F1 require separate owner authorization.

# Earned Blocks history and inventory

Log shows the completion-backed lifetime record and Playground shows available inventory. Room 30 adds a frozen completion Goal title and a durable one-reward consumption contract for future gameplay integration. Complete ZIP 15 carries both. [Behavior and integration](docs/PLAYGROUND_SPEC.md) · [Verification and delivery](CURRENT_STATE.md).

# Initial and between-Block practice history

Before the first Block and between Blocks, the same component reads the latest saved text answers and Security rating independently by the upcoming Block's stable ID. It uses the existing Free Recording playback controls and falls back to an earlier standalone recording when a newer file is missing. [Delivery and verification](CURRENT_STATE.md).

# Playground Home Foundation

The portrait Home provides eight-direction walking in one room and a live, read-only completion inventory. The owner's PNGs furnish the floor, walls and decorative door, and Batel uses the original Aseprite idle and walk poses. Movement and collision use the logical room geometry. Room 29 and portable backups continue to carry legacy arrangement data. Later environments and gameplay require a separate assignment. [Behavior](docs/PLAYGROUND_SPEC.md) · [Delivery and verification](CURRENT_STATE.md).

# Weekly planned and actual practice minutes

Home and Goal views use weekly Block durations and repetitions for planned minutes. Actual time uses existing G3 facts and saved Goal attribution. The Home editing action opens Prepare Week. Legacy Goal assessments and manual targets remain in Room and supported backups. [Accounting](docs/PRACTICE_STATISTICS.md#weekly-planned-and-actual-minutes) · [Delivery and verification](CURRENT_STATE.md).

# C6B — Editable MIDI export

Build 159 adds Standard MIDI File Type 1 for the live Current Loop or Full Arrangement, with a 960 PPQ conductor track and separate named instrument tracks. The existing Android picker, WAV and M4A formats remain available through Export. [MIDI behavior and limits](docs/COMPOSER_C6B.md) · [Delivery and verification](CURRENT_STATE.md).

C7 owns explicit Media Library integration and portable Composer recovery and requires a separate assignment. MusicXML is deferred from embedded Composer V1.

# Block and Source organization

Categories and Sources organize existing Blocks across practice entry points. Sources also group canonical Library assets. Room29/ZIP14 preserves associations while reading older backups. Source landing pages remain deferred. [Scope and behavior](docs/BLOCK_ORGANIZATION.md) · [Delivery and verification](CURRENT_STATE.md).

# Assigned bounded increment - This Week repetitions

Implement weekly repetition targets, collapsed progress indicators, uncapped existing completion rewards, and configured Planned Minutes. Room28/ZIP13 preserves existing memberships at target1 and creates new memberships at3. No recommendation, Composer, scheduling, Playground redesign or regression campaign. [Behavior](docs/WEEK_REPETITIONS.md) · [Actual verification/delivery](CURRENT_STATE.md).

# M4A compatibility fix

Build 156 added an M4A provider-MIME correction. The focused API 35 import check passed on the published build 157 source. [Release history and verification](CURRENT_STATE.md).

---

# C6A delivered

Signed build 155 implemented offline Current Loop and Full Arrangement backing tracks in AAC-LC M4A and PCM16 WAV, with the Composer mix, bounded release tails and Android document export. Five focused host tests and three API 35 methods passed for that release. [Delivery history](CURRENT_STATE.md) · [Behavior and limits](docs/COMPOSER_C6A.md).

MusicXML is deferred from embedded compose.logger V1 planning. Library integration and portable recovery belong to C7.

---

# C5C complete — signed build152

Signed **0.57.0/build152** delivers atomic Make Unique, direct Edit Pattern navigation into the existing Loop editor and preserved Arrange view/selection. Reuses duplication, immutable Undo, checkpoint/atomic save and existing audio ownership. [Behavior](docs/COMPOSER_C5C.md) · [Authoritative delivery/source/results/limits](CURRENT_STATE.md).

Eight focused host methods, release/vital lint, Android-test assembly and one bounded API35 workflow plus exact cold reopen pass. Original/unique/Loop/returned/cold screenshots inspected; source/variation independence, single Undo, correct navigation, one-bar fit, both-axis view retention, playback, save/reopen and Save As checked. Mandatory efficiency procedure reviewed; signed candidate prepared early. Source f7a8f67d0cae4215bc33910c03ac13449d765418; final workflow source 19fcdfd73d5342d426e0a2895f5d24acec2046b3. Previous715 packages and production signing/data preserved. Phone acceptance/cloud sync unobserved.

**Exact next task: owner-phone C5C acceptance of build152.** Hard stop; C6A offline WAV and M4A/AAC backing-track export needs separate assignment. No deferred C4E campaign, broad regression/F1 or exports. Composer projects/presets remain outside practice backups until C7.

---

# Loop UX mini-increment complete — signed build151

Signed **0.56.1/build151** adds independent next-cycle live notes during Loop Repeat and measured one-bar default fit, retaining relative zoom/scroll, existing gestures, mixer and song snapshots. [Behavior](docs/COMPOSER_LOOP_LIVE.md) · [Authoritative delivery/results/limitations](CURRENT_STATE.md).

Fourteen focused host methods pass across initial/corrected runs; release/vital lint and Android-test assembly pass. Native scheduled PCM and retained real-worker/touch checks pass; final isolated151 pinch/7/8/narrow viewport44013141015 passes15.271s. Screenshots inspected. Fixture/CI failures and reused passed portions are recorded. Source f35f7e40ef2ed85247c568578ce4e3209b6f0085; final viewport test dc73178fc78d5c1a0186333429f94ee58fdfa620. Canonical checkout/block-ux-stage1 preserved; permanent-key APK/ZIP and evidence copied to OneDrive/Practice Log development/Compose Loop UX delivery/build151. Phone acceptance/cloud sync unobserved.

Mandatory efficiency procedure reviewed; early signed150/151 retained and focused failure isolation used. Signing, data, projects/presets and711 prior package hashes preserved. Repeat-off edits may wait for next Play; Arrange remains snapshot-based. No format change, deferred C4E campaign or F1. **Exact next task: owner acceptance of this Loop increment. Hard stop before C5C or exports.**

---

# C5B complete — signed build149

Signed **0.56.0/build149** delivers compact all-track Arrange, direct instrument-filtered lane placement, actual song playback/audio-clock playhead, existing live mixer, Duplicate / 2–8 Repeat and existing Undo/persistence. [Behavior](docs/COMPOSER_C5B.md) · [Authoritative source/delivery/checks/limitations](CURRENT_STATE.md).

13 focused host checks, compilation/vital lint, packaged native PCM, bounded API35 editing/playback/Mixer/save/Save As/recreation, cold reopening and isolated rendered transport checks pass. Two-track/eight-track/scrolled/narrow layouts inspected. Initial silence-window test error and cancelled probe are recorded; final 149 changes only version and Loop Repeat owner gating relative to the passed148 workflow. Physical phone acceptance/cloud sync unobserved.

Mandatory efficiency procedure reviewed and applied: signed 149 prepared early; passed checks reused; unresolved rendered playhead isolated. Canonical checkout/branch preserved; older OneDrive source untouched. Prior distributions/signing/data preserved. Composer projects/presets remain outside practice backups until C7. Exact next task: owner-phone C5B acceptance. Stop before separately authorized **C5C — Make Unique and Edit Pattern from Arrangement Clip**. Deferred C4E testing stays stopped; no broad regression/F1.

---

# Retained C5A handoff — build147

Signed **0.55.0/build147** implements numbered-bar Arrange timeline, existing-pattern placement, populated instrument lanes, whole-bar same-track drag preview/commit, deletion, Undo and existing atomic save/reopen. Reuses ArrangementClip and supported project v1–v4. No new format/audio owner. [Behavior](docs/COMPOSER_C5A.md) · [Authoritative delivery/source/tests](CURRENT_STATE.md).

Five focused host methods, compilation/vital lint, one API35 editing/save/recreation workflow and exact cold-process reopen pass. Normal/narrow landscape screenshots inspected. Save As remapping is host-tested. Physical phone acceptance/cloud sync unobserved. Canonical C:/Users/mrove/Projects/practice.logger, block-ux-stage1; app/test sourcef290561f1a2b843b0e30910b880b516ade03bbf6. Delivery: OneDrive/Practice Log development/Compose C5A delivery/build147. Older OneDrive source unchanged; distributions/signing/data preserved.

Mandatory efficiency procedure reviewed. C4E deferred UI testing remains stopped. Composer projects/presets remain outside practice ZIP/JSON until C7. Exact next task: await owner feedback on C5A build147. **Stop before C5B**; song playback, duplicate/repeat, Make Unique and pattern editing from clips require separate authorization. No broad regression/F1.

---

C4E build146 signed delivery is complete. Owner reports it works and explicitly stops further testing; new EQ UI/cold workflow remains incomplete. Resume only on request; no C5/FX/F1 started. CURRENT_STATE.md is authoritative.

## November15 C4E — signed build146, owner testing stop

Owner assigned functional four-band channel EQ, bypass,0–200% stereo width, strict v4 persistence/Undo, focused verification, permanent-key APK/ZIP and commit/push on block-ux-stage1. C4D rendering/clock/mixing remains the foundation. Stop after delivery; C5A Arrange foundation requires a separate assignment. No FX/F1 or practice storage changes. [C4E](docs/COMPOSER_C4E.md) · [Actual status](CURRENT_STATE.md).

# C4D — delivered build145

Signed0.53.0/build145 delivers isolated channels, separate live Mixer Pan, durable track/master mixing and Save As ownership. C4C final verification gap is closed. Focused host/native/UI/cold-reopen/touch checks pass; actual Mixer screenshots inspected. Sourcefa6b5625152f4c4c01c378370168493e68252496. [Authoritative evidence/delivery](CURRENT_STATE.md) · [Technical behavior](docs/COMPOSER_C4D.md).

Canonical C:/Users/mrove/Projects/practice.logger, block-ux-stage1. Delivery: OneDrive/Practice Log development/Compose C4D delivery/build145. Install over the existing app without uninstalling/clearing data. Phone acceptance/cloud sync unobserved. v1/v2 read with defaults; mixer edits use v3. Composer projects/presets remain outside practice ZIP/JSON until C7. Earlier signed distributions preserved.

Exact next task: await a separate C4E assignment. Stop before the next separately authorized C4E four-band EQ/stereo width, FX, C5 Arrange, exports or F1. Read AGENTS and mandatory WORK_LOG efficiency procedure before new work.

---

# compose.logger C4B — delivered build140

Signed 0.51.0/build140 delivers actual instrument identities plus compact256-pattern/eight-track management, logical Undo, arrangement dependency refusal and stable-ID session/snapshot channel mapping. Four-row layout, C4A/custom snapshots,960PPQ, strict project v1/v2 and practice data stay intact.34 focused host checks, compilation/vital lint, one API35 UI/playback/recreation workflow and exact cold reopening pass; rendered screenshots inspected. Application source d3d0ef4af16d91088b136d13913121af1a1bc5a2; test source d3d0ef4af16d91088b136d13913121af1a1bc5a2. [Authoritative delivery/evidence](CURRENT_STATE.md) · [Implementation](docs/COMPOSER_C4B.md) · [Phone checklist](MANUAL_TESTS.md#composelogger-c4b--owner-phone-check).

Canonical C:/Users/mrove/Projects/practice.logger on block-ux-stage1; older OneDrive source checkout untouched. Delivery: OneDrive/Practice Log development/Compose C4B delivery/build140. Exact next task: owner-phone checklist, especially compact fit/touch, track deletion/mixer/sound and independent loops. Physical acceptance/cloud sync remain unobserved. Composer projects and presets remain excluded from practice ZIP/JSON. Stop before C5–C7/F1. Initial138 and earlier distributions remain retained. Read AGENTS and mandatory WORK_LOG efficiency procedure before further work.

---

# C4A instrument editor — delivered build137

The November15 owner assignment is implemented and delivered with six functional per-voice controls, independent immutable preset storage, explicit compatible projectv2 sound snapshots and the reused keyboard in a full-screen overlay. Four-row piano roll, single audio owner, notes/identities/960PPQ and practice data remain.29 focused checks, compilation/vital lint, API35 native PCM/UI/lifecycle and exact project/preset cold reopen pass; actual screenshots inspected. [Authoritative delivery/verification](CURRENT_STATE.md) · [C4A implementation](docs/COMPOSER_C4A.md).

Next: C4A owner-phone acceptance. Stop before expanded C4B patterns, C5 Arrange, C6 exports, C7 Library/recovery and F1. Composer projects and presets remain excluded from practice ZIP/JSON. No preset rename/delete/overwrite system or effects processing was added.

---

# Compact Composer UI and Save As — delivered build133

Four measured rows and explicit overflow consolidate the existing C3 editor; Save As copies the live draft into an independent editable composition. Disabled Edit Instrument/Velocity reserve positions. No C4, Arrange editing, exports, engine changes or F1. [Behavior/ownership](docs/COMPOSER_COMPACT_UI.md) · [Actual signed delivery and verification](CURRENT_STATE.md). Signed0.49.1/build133 passes focused host/native/visual/cold-reopen verification. Exact next task: owner phone checklist; no C4–C7/F1.

Earlier phase entries below are historical where superseded by CURRENT_STATE.

# compose.logger C2 corrections + C3 — delivered

Signed0.49.0/build132 delivers keyboard drag scrolling/Hand/Actions and nine CC0 SF2 instruments through TinySoundFont, selected-instrument audition and synchronized multitrack Loop playback. C2 was verified before C3; final24 host checks, compilation and API35 audio/lifecycle workflow plus exact cold reopen pass. Source2d6a95e; focused test source72b8239/CI43745345404. [Authoritative delivery/results/limits](CURRENT_STATE.md) · [C3/licenses](docs/COMPOSER_C3.md) · [Phone checklist](MANUAL_TESTS.md#composelogger-c3--owner-phone-check). Owner phone touch/acoustic acceptance is next. Stop before C4–C7/F1. Existing practice backups exclude Composer. Earlier handoffs below are historical.

---

# compose.logger C1 refinement + C2 — delivered

Signed0.48.0/build129 implements the three-second displayed entrance and functional touch piano roll, grids/snap/free ticks, selection/cross-pattern and cross-instrument clipboard, project Undo, minimal A/B/C navigation/lengths and Reference Piano audition. Strict v1/960-PPQ atomic projects remain compatible; note drafts checkpoint outside Activity bundles.19 host checks and four native workflow executions on one API35 configuration pass; actual screenshots reviewed. Source 359383ac27612ef7e26d3e36139c896b3fc506c9; CI43736793657. [Authoritative delivery/verification/limits](CURRENT_STATE.md) · [Technical behavior](docs/COMPOSER_C2.md) · [Phone checklist](MANUAL_TESTS.md#composelogger-c2--owner-phone-check).

Delivery: OneDrive/Practice Log development/Compose C2 delivery/build129. Physical acceptance pending. Exact next task: owner phone checklist and concrete C2 fixes only. Stop after C2; no C3/F1/main merge. Practice backups still exclude Composer. Historical handoffs below are superseded for current scope/status.

---
# Historical C1 delivery — build127

Signed0.47.0/build127 delivers C1. Owner reports it works and requests closeout. Ten host checks and compilation/signing/integrity pass; native functional assertions complete but final synthetic capture assertion fails, so cold-process phase is unrun. No complete automated pass claimed. [Approved contract](docs/COMPOSE_LOGGER_V1_SPEC.md). November14 owner clarification authorizes registration plus C1 implementation/delivery/publication. C1 covers Tools library, create/open/rename/confirmed delete, black transition, separate landscape shell, independent versioned model and durable saving/lifecycle. C2 was unassigned at this C1 delivery and is now delivered above; C3–C7 remain future separate assignments. No full regression/F1. Existing ZIP12/JSON7 exclude Composer; C7 must complete recovery before V1 acceptance. [Actual results and next task](CURRENT_STATE.md).

---

# Native typing assistance — build125

Owner-assigned quality-of-life increment: shared Android sentence-capitalization/autocorrect options applied to20 prose field/helper declarations, with structured/search input options retained. No text rewriting/dependencies/storage changes. Local release/vital lint/instrumentation assembly and2 focused Android input-connection checks pass. Owner-reported phone confirmation received November14; all pending Home/typing changes and records are committed together on block-ux-stage1. Individual physical checklist results were not supplied. Home retains build124. [Current delivery and exact next task](CURRENT_STATE.md). No F1 or further scope.

---

# Screenshot-directed Home correction — build124

The later owner screenshot supersedes build123. Percentage-only compact Goals, seven full-width buttons with56dp minimum heights/8–10dp gaps and a minimal weekly footer now fit normal opening layouts at360x800 and411x886 in focused host-rendered checks, including reserved system bars. No footer clipping mask; square-ended weekly bar. Local release/vital lint/instrumentation assembly and3/3 focused checks pass; previews inspected. Phone acceptance/publication pending. Room27/ZIP12/JSON7 unchanged. [Current evidence and next task](CURRENT_STATE.md). Stop at Home; no F1.

---

# Compact Home — delivered follow-up

Owner-requested Home fit correction delivered in signed0.46.1/build122: single-line Goals, Edit beside heading, compact spacing/buttons, paired secondary destinations on short screens and compact Statistics/weekly footer. One API35 fixture passes normal-text no-scroll fit at three sizes,36 callbacks and200% reachability. Local/CI compilation/vital lint pass. [Current delivery/evidence](CURRENT_STATE.md). Room27/ZIP12/JSON7 unchanged. Next: phone fit confirmation. Stop here; no F1.

---

# UI-C1 — complete focused development delivery

Signed0.46.0/build121 delivered on block-ux-stage1. Centered primary headings and opt-in persistent Cosmic use the existing semantic theme/preferences/native architecture and one static procedural background. Eight focused checks pass on Windows/Linux, plus one API35 visual workflow and compilation/vital lint. Room27/ZIP12/JSON7 unchanged; physical acceptance pending. [Coverage/design](docs/COSMIC_UI.md) · [Exact delivery/evidence](CURRENT_STATE.md). Next: UI-C1 phone checklist. Stop after UI-C1; no automatic F1/main merge.

---

## PG1 / PG1.1 — complete development delivery

PG1 foundation and owner-assigned PG1.1 refinements are implemented; signed0.44.1/build119 delivered. PG1.1 adds world-space faint dots,20% closer default camera with full Overview, stronger selection halo, collision-validated absolute45°/0° presets and relative selected-square background dragging. Existing completion history, one-unit geometry, expansion, free rotation, pan/pinch and persistence remain. Room27/ZIP12/JSON7 unchanged.16 focused checks pass on Windows/Linux; compilation/vital lint and one API35 Playground workflow pass. Physical acceptance pending. [Actual delivery and limits](CURRENT_STATE.md) · [Contract](docs/PLAYGROUND_SPEC.md). Next: owner-phone PG1.1 checklist; stop here, no PG2/F1.

## W2 — weekly practice target (complete development delivery)

Owner-assigned after completed G3/LGE and RW1. One optional target per Sunday–Saturday week; uses G3 committed actual time without affecting manual musical Goal progress. Compact Home progress retains cumulative Statistics; This Week sets/edits/clears current/future targets and preserves read-only past weeks. Signed 0.43.0/build116 delivered after7 scoped tests on each Windows/Linux, compilation/vital lint and one API35 UI/atomic-restore workflow. Room26/ZIP11, unchanged JSON7; physical acceptance pending. See [current verification and delivery](CURRENT_STATE.md) and [accounting contract](docs/PRACTICE_STATISTICS.md#w2--weekly-practice-target). Stop after W2; Playground/F1 require separate assignment.

## RW1 — recording waveform and scrubbing

Owner-assigned bounded increment adds actual waveform, cursor/timestamps and tap/drag seeking to the existing Focused Practice saved free/loop transport. Reuses waveform drawing/decoding and existing MediaPlayer/static AudioTrack engines; no Room25/ZIP10/JSON7 changes. Signed0.42.0/build115 is delivered after local/CI compilation, release vital lint, two focused host checks on each platform and one API35 recording seek/scrub workflow. Physical-phone acceptance remains pending. [Current evidence](CURRENT_STATE.md) · [Owner-phone checks](MANUAL_TESTS.md#rw1--saved-recording-waveform-scrubbing). RW1 stopped at its assigned boundary; W2 was later separately assigned. No further audio feature, Playground or F1 is authorized.

## LGE-1/LGE-2 — focused development delivery

The owner assigned LGE-1 after the November12 Stage4 deferral. Signed0.40.0/build113 delivers Room25/ZIP9 with16 focused tests passing on each of Windows/Linux and one API35 workflow/media recovery check. Owner phone acceptance remains pending. Optional placement observations and manual scheduling reuse existing practice/history; G3 accounting and transport/media behavior remain unchanged. LGE-2 is owner-assigned and implemented in0.41.0/build114: deterministic comparable returns, optional picker suggestions and explicit accepted provenance in ZIP10, with Room25 unchanged. Its focused signed development delivery is complete. See CURRENT_STATE.md for actual verification and delivery.

## Approved next phases — Stage4 and Learning Guidance Extension

**G3 → Stage 4 practical-use review → LGE-1 → LGE-2 → remaining owner-approved V1 features → F1 → F2.** G3 is already delivered in build112; Stage3C.2/scoped Stage3D remain complete in build111. Stage4 prerequisite is resolved by the November12 owner-approved deferral in EVALUATION.md (0/10 sessions; no usability review or phone acceptance claimed). LGE-1/build113 and LGE-2/build114 are implemented; next is the owner decision on remaining V1 features, especially Playground. Feature completion and explicit F1 authorization remain owner decisions.

LGE-1 is delivered in build113 and LGE-2 is implemented in build114. LGE-1 adds optional placement-specific first-attempt evidence, stable comparable criteria, and optional Return Soon/revisit scheduling with clearing/declining and provenance. LGE-2 adds explainable deterministic suggestions from comparable delayed-retention evidence; confidence alone or early success never implies retention. Preserve Goals, manual progress, exploration, G3 accounting and current transport/media safety. [Architecture, proposed migration/ZIP contract, acceptance and non-goals](docs/LEARNING_GUIDANCE_EXTENSION.md).

## G3 — Truthful practice statistics

**G3 functional implementation, focused verification and signed development delivery are complete in0.39.0/build112, source58a13bd.** Nine scoped units pass on Windows/Linux, with one API35 navigation check and launch smoke. Owner phone acceptance is pending; exact delivery evidence is in CURRENT_STATE.md. Shared time facts preserve snapshot-based Goal attribution, distinguish No Goal/unknown/legacy session time, include committed unfinished/overtime work and completed standalone Transcribe once, and expose Home Statistics and Goal history. [Data/UI contract](docs/PRACTICE_STATISTICS.md). Comprehensive regression belongs to separately owner-authorized F1; next feature selection follows G3 phone checks, not automatic feature freeze.

## Owner policy — development verification and F1 regression (2026-11-12)

During ordinary development, compile the changed application and run only focused checks for the assigned feature, critical data integrity, and signed delivery. Comprehensive cross-feature regression, device matrices, historical migration/backup compatibility campaigns, broad UI/accessibility suites and baseline lint investigations are deferred to F1. Retain all tests and verification infrastructure. Investigate failures directly affecting the assigned change; document unrelated failures for F1.

Comprehensive workflows are manual and require explicit owner authorization for each campaign. G3 completion does not authorize F1 or feature freeze. The owner decides when remaining features, including future check-ins/revisit suggestions, Playground and other approved or pending work, justify F1. This directive supersedes older per-stage broad-regression requirements, including the full-suite wording in the efficiency procedure; its other rules remain applicable.

# Stage 3 scoped delivery — build111

Checkpoint A passes on Android8/API26 and Android15/API35; compact selectors, independent source state, awaited checkpoints/failure retry, paused restores and Record Reference append-and-select are implemented. Stage3C.1 editor and Stage3B preservation remain complete. Stage3D signed install-over and scoped delivery are complete in0.38.0/build111. The owner explicitly stopped broad regression; its original full gate remains incomplete, with partial failures/cancellations disclosed. Physical acceptance remains pending. Exact evidence is in CURRENT_STATE.md.


The current source and verified gate status are maintained in [CURRENT_STATE.md](CURRENT_STATE.md). Older milestone records below retain their historical meaning.

---

# practice.logger — Current approved build plan

## RW2 — complete waveform and seekable playback coverage

Owner-assigned bounded integration after RW1: one selected-take waveform in the shared Block/standalone recording sheet, plus temporary Free/Loop and both Record Reference review waveforms with exact pending identity guards. Reuses existing rendering, bounded decoding/cache and MediaPlayer/AudioTrack paths. Capture, promotion, canonical Library/Transcribe transport, Room27/ZIP12/JSON7 remain. Focused host checks and one Android configuration only; full regression/F1 remains deferred. [Contract](docs/RECORDING_WAVEFORMS.md) · [Actual verification/delivery](CURRENT_STATE.md).

Updated 2026-11-12 (America/Los_Angeles). This records implemented scope and historical deliveries; the [V1 master plan](PRACTICE_LOGGER_V1_MASTER_PLAN.md) is the authoritative forward roadmap. Planned phases are not implemented features and require an explicit assignment. **Increment 1 (0.13.0/build 25 Daily Log) is complete. Increment 2 (0.14.0/build 26 images) is complete and delivered, with actual verification/limits in CURRENT_STATE.md.** Exact artifacts, source/CI evidence and limitations are maintained in [CURRENT_STATE.md](CURRENT_STATE.md), not repeated here. Increment 3 is delivered in 0.15.0/build 30 with PDF and recording-sheet integration; full API26/API35 and enlarged-text gates pass. The original Stage 0 first-build task is complete.

## Block UX normalization

**Stage3A — architecture and verification preparation complete:** [data contract, dependency inventory, migration sequence, backup/UI contracts, risks and acceptance gates](docs/MULTI_REFERENCE_ARCHITECTURE.md) and a populated frozen Room23 fixture are ready. All13 focused checks pass; no production schema, archive or UI behavior changes. [Actual checks and limitations](CURRENT_STATE.md#stage-3a-multiple-reference-preparation)

**Stage3B — complete:** Room24 child-first migration, ordered exact associations/legacy union, source-local state, scalar adapters, ZIP8/frozen1–7 compatibility and Android8/15 migration/backup/recovery are implemented.57 focused units and32 native persistence checks per API pass. All19 relevant cross-feature native checks also have passing results per API; actual evidence and investigated failures are in CURRENT_STATE.md.

**Stage3C.1 — complete:** independent ordered collection editor, per-item previews/confirmed removal/reorder, versioned staging/scalar upgrade, all-item receipts and atomic difference saves. **Stage3C.2 is complete** with the checkpoint evidence above. **Stage3D scoped delivery is complete in build111**; broad regression was stopped at owner request and physical acceptance remains pending. Stage1/1.5/2/3A history is retained.

Stage 1 implements the expandable Block pills and context actions in the Library, This Week and Prepare Week. Weekly markers read committed completion snapshots and leave Room and backup formats unchanged. See [implementation and verification](CURRENT_STATE.md#stage-1-source-and-verification) and the [forward dependency order](PRACTICE_LOGGER_V1_MASTER_PLAN.md#block-ux-normalization).

Stage 1.5 is implemented and scoped verification is complete in signed 0.36.3/build108. The Session Builder uses snapshot-based placement pills, an on-demand active Block picker, independent repeated placements and a pinned Start Session action. All 25 focused unit tests and 11 native test executions passed, including 320dp/200% text. Existing full-lint errors and pending physical acceptance are recorded in [current state](CURRENT_STATE.md#stage-15-session-builder-delivery-and-verification). Stage2 implementation, signed delivery and scoped automated verification are complete in0.37.0/build110: compact form, pinned Save, one visual/one audio staged before first Save, atomic Goal/week/builder/media persistence, protected cancellation and retry/recreation recovery. Physical acceptance remains pending; no blanket acceptance checkbox is asserted. See [delivery and verification](CURRENT_STATE.md#stage-2-compact-block-editor-delivery-and-verification) and [staging/recovery](docs/BLOCK_EDITOR_STAGING.md). Stage 3 remains multiple visual and audio references with migration and backup compatibility.

## Inspirations and Playground navigation

Library offers Media and a personal Inspirations collection. Inspirations supports writing, UTF-8 TXT/Markdown import, camera capture, PDF and image viewing, and protected edit and delete flows. Room 23 stores stable records and complete ZIP v7 preserves originals and metadata. I2 expands the offline included collection to five read-only works using the same packaged TXT reader. Log offers Journal and the Playground placeholder. See [storage and bundled sources](docs/INSPIRATIONS.md), [future Playground specification](docs/PLAYGROUND_SPEC.md), and [verification](CURRENT_STATE.md).

## G2 — Shared Goal Filtering

Build99 delivers the same primary Goal filter alongside text search in Manage Blocks, the Session Builder, the saved Routine editor, and This Week → Prepare Week → Add existing Blocks. Results retain the existing active/archived rules and Goal indicators. [Scope](PRACTICE_LOGGER_V1_MASTER_PLAN.md#g2--shared-goal-filtering-medium) · [Delivery and checks](CURRENT_STATE.md)

## G1 — Goal priority colors and primary Block associations

Room 19 adds a primary link and a first-accrual placement snapshot. Goal indicators and Block caps follow the current active priority. Complete ZIP v3 carries both new record types. Existing Goal session totals still use their established attribution. [Scope](PRACTICE_LOGGER_V1_MASTER_PLAN.md#10-g1g3--v1-goal-colors-block-filtering-and-truthful-statistics) · [Verification and delivery](CURRENT_STATE.md)

## O1 — Block-Local Practice Overlay Implementation

Build95 delivers Highlight, Cover with Peek and Focus in the existing Block reference viewer. Room 18 stores editable Block-owned shapes and complete ZIP v2 preserves them with the original media. [Overlay scope](docs/PRACTICE_OVERLAY_SPEC.md) · [Verification and delivery](CURRENT_STATE.md)

## S2 — Complete Portable ZIP Backup and Verified Restore

S2 delivers ZIP v1 with original media, committed practice data, editable audio annotations and portable preferences. Restore validates and previews the archive, enforces an empty target and recovers across interrupted file promotion and database commit. [Format and recovery](BACKUP_FORMAT.md#complete-portable-zip-v1) · [Delivery and focused verification](CURRENT_STATE.md)

## T3D — Concurrent Transcribe Playback and Free Record

Block Transcribe adds **Record Take** using the existing Free Record capture and review workflow. The reference transport stays mounted and independently controllable. Preview pauses the source. Save keeps one Block-owned take and practice time stays with the active Block placement. [Implementation details](docs/MEDIA_AUDIO_WORKSPACE.md#record-take-in-block-transcribe) · [Delivery and focused verification](CURRENT_STATE.md) · [Owner-phone checklist](MANUAL_TESTS.md#t3d--concurrent-transcribe-playback-and-free-record).

## T3C — Record Reference Directly in Transcribe

Record and review AAC/M4A directly in standalone or Block Transcribe with playback paused. Keep saves one canonical Library original and immediately selects it or attaches it to the Block. Protected replacement uses the existing confirmation. T3C shipped with Room 16 and JSON 7. See [current state](CURRENT_STATE.md) for delivery and verification.

## T3B — Standalone Timer and Goal Attribution

Standalone Transcribe records open-ended foreground activity with an optional Goal. The timer shares exclusive clock ownership with Block practice. Completed activities contribute to Home, Weekly View and Goal totals. Room 16 introduced activity history. JSON 7 excludes it. The S2 ZIP includes it. See [current state](CURRENT_STATE.md) for verification and delivery.

## T3A — Practice Now and standalone Transcribe

Practice Now offers saved unfinished sessions, the existing Add Blocks builder, direct Routine start, and standalone Transcribe. Standalone uses canonical Library audio, the shared waveform and transport, global master annotations, and the embedded Reference Piano. T3A shipped with Room 15 and JSON 7. See [CURRENT_STATE](CURRENT_STATE.md) for delivery and verification.

## T3-0 — Standalone Transcribe roadmap lock


The November 3 Media Library roadmap amendment established the dependency chain through T2. The November 4 owner handoff splits the remaining T3 work.

Sequence: **P5 → L1 → L2 → L3 → K1 → T1 → T2 → T3-0 → T3A → T3B → T3C → T3D → S0 → S1 → O0 → S2 → O1 → G1 → W1 → G2 → P1 Intentional Practice Lifecycle → P2 Block and Session Reflection → G3 → Stage 4 practical-use review → LGE-1 → LGE-2 → remaining owner-approved V1 features → F1 → F2**.

T2 is delivered in signed build86. T3-0 is a documentation checkpoint. The owner assigned **T3A — Standalone Transcribe Workspace** on November 4, 2026. The [Standalone Transcribe plan](docs/T3_STANDALONE_TRANSCRIBE_PLAN.md) defines T3A–T3D, their checks and their dependencies. S2 includes standalone activity history, Goal associations, canonical microphone references, and global and local annotations alongside its approved recovery scope.

## T2 - Block-local audio and marker publication

T2 extends Transcribe with Room 15 playback checkpoints and Block-local annotations tied to the active canonical AUDIO link. Blocks inherit Library markers, can customize or hide them, and can publish individual changes with explicit confirmation. See [audio workspace architecture](docs/MEDIA_AUDIO_WORKSPACE.md#block-local-audio-in-t2) and [CURRENT_STATE](CURRENT_STATE.md) for actual verification and delivery.

## T1 — Record Loop / Transcribe

Implemented in the existing Focused Practice transport. T1 uses the Block's canonical audio association, shared Library playback and waveform, read-only master annotations, and the K1 keyboard. The Library player owns shared audio focus during paused audition and play-along. Room 14 and JSON 7 remain in use. See [CURRENT_STATE](CURRENT_STATE.md) for delivery and verification, and [audio workspace architecture](docs/MEDIA_AUDIO_WORKSPACE.md) for ownership. T2 extends this baseline above.

## K1 — Reference Piano Tool

Delivered permanent-key0.21.0/build81: independent16-voice PCM engine, reusable native-multitouch Compose keyboard and small Tools wrapper; C1–C7 registers, compact/wider layouts and safe foreground/focus cleanup. Build 81 embedded mode borrowed the playing reference controller's focus; note release/close leaves the reference intact. Room14/JSON7/media ownership unchanged. Scoped unit/native results, setup diagnostics, signed artifacts and owner confirmation are in CURRENT_STATE; [reuse contract](docs/REFERENCE_PIANO.md). T1 is documented above.

## L3 — Shared Block media associations

Delivered permanent-key0.20.0/build80: independent canonical visual/audio links, explicit13→14 restrictive role relationships, shared Library picker/imports and existing practice/recording visual viewer. Legacy visual replacement is deliberate and atomic; imported takes retain exclusive ownership. Referenced Library deletion is refused, including rollback of master markers. JSON7 remains media/association-excluding. Scoped results and package/phone status are in CURRENT_STATE; [ownership details](docs/BLOCK_MEDIA_ASSOCIATIONS.md). K1 and T1 are documented above.

## L2 — Media preview and master audio annotation workspace

Explicitly assigned November3,2026. Implements dedicated Library image/PDF previews through shared bounded renderers/gestures; one reusable canonical-audio controller/waveform with source-time seeking, pitch-preserving 50–100% speed, A–B ranges/repeat and master point/section CRUD. Room13 adds restrictive master-marker ownership via12→13. Streamed signal-derived waveform cache is expendable; JSON7 still excludes media/annotations. Delivered as permanent-key0.19.0/build76 with focused automated verification; phone acceptance remains pending. Actual results and signed-delivery status are in [CURRENT_STATE](CURRENT_STATE.md). [Technical details](docs/MEDIA_AUDIO_WORKSPACE.md). L3 now adds Block links above. K1 and T1–T2 are delivered above. S2 delivers complete ZIP recovery.

## L1 — Canonical Media Library/storage

Owner explicitly assigned L1 and confirmed build69 camera/gallery works on their phone on November3,2026. Room12 adds indexed media_assets through11→12, with independent originals in files/media-library and shared existing validators. Home Library now imports/manages/searches/filters/sorts/renames/deletes supported visual/audio media. Legacy references, takes, playback/export and deletion restrictions remain unchanged; L3 retains safe legacy take coexistence and only retires legacy visuals after confirmed canonical replacement; no automatic adoption or byte copying. JSON7/readers1–7 stay media-excluding; Library-only installs now block restore. See [storage implementation](docs/MEDIA_LIBRARY_STORAGE.md) and CURRENT_STATE for actual focused verification/delivery. L2 now delivers previews/master annotations; Block links are delivered in L3; S2 later delivered complete ZIP backup.

## Owner-assigned reference photo refinement

Delivered0.17.3/build69 before Media Library: split files / Or / camera-gallery actions in the saved Block editor, private full-resolution camera output and selected gallery image through existing validation. Targeted release build and 11 reference/capture tests pass; full P5 is not rerun. Signed delivery, evidence and phone checklist: [CURRENT_STATE](CURRENT_STATE.md).

## Owner-assigned Submarine refinement

One dark red palette through existing semantic/native roles and stable persisted ID; Submarine immediately before System Default at the bottom. Existing palettes, Light default and saved choices remain. Owner clarified delivery requires a new signed install-over release: 0.17.2/build68, using the permanent key. Seven theme tests and release compilation pass; no P5 rerun. Verification: CURRENT_STATE.

## P5 — complete and owner accepted

Full pre-Library automated regression and normalization are complete: all nine required CI41329443572 jobs pass, with 111 unit tests and 168 native executions on API26/API35. Signed build67 fixes native-theme API qualification, full-width references and enlarged-text controls; tests follow current Notes/transport/management behavior. Exact source, package, attempt history, 18 lint advisories and physical limitations are in [CURRENT_STATE](CURRENT_STATE.md) and [P5 report](docs/P5_REGRESSION_REPORT.md). Owner accepted build67 on November 1, 2026: “Confirmed complete and running correctly”. P5 is closed. L1 is now explicitly assigned; its scoped implementation/status is recorded above and in CURRENT_STATE.

The bounded-delivery verification statements below describe each earlier increment at its delivery time. The current P5 evidence supersedes those earlier scoped-test limits; it does not imply phone acceptance.

## Owner-assigned Orchid theme

Build65 adds dark plum surfaces and light purple accents through existing theme roles, Settings and matching native window/accent styles. Layout/Lato/control state behavior remains shared. Verification and signed-delivery status: CURRENT_STATE. Phone acceptance pending; no later phase/full regression.

## Owner-assigned Sunny theme

Build64 adds a persisted yellow/orange Sunny palette through existing semantic roles, Settings and matching native window/accent styles. Layout/Lato/control state behavior remains shared. Verification and signed-delivery status: CURRENT_STATE. Phone acceptance pending; no later phase/full regression.

## Owner-assigned Smooth theme

0.17.0/build63 adds a persisted Smooth teal palette through existing semantic roles and Settings, with matching native window/accent defaults. Same Lato, geometry and control states; no data/audio-engine changes. Scoped contrast/persistence/native selector/recreation/practice-flash checks and signed delivery are recorded in CURRENT_STATE. Phone acceptance pending; no later phase/full regression.

## Owner-assigned imported backing audio

0.17.0/build62 adds per-Block imported MP3/M4A/PCM16 WAV as explicit file-repeat loops in the existing collection, through Focused Practice Loop Setup. Supported format/resource limits, private staged Save/selection, shared management, unchanged recorded sample-loop path and JSON exclusion are documented in docs/IMPORTED_AUDIO.md. This direct owner assignment narrowly supersedes the old P4 no-MP3 exclusion; it does not start Media Library, backup, P5 stabilization or other roadmap work. Exact scoped evidence/delivery/phone next task: CURRENT_STATE.

## P4 targeted visual/navigation/transport and historical Notes refinement

Build60 retains selection outlines outside practice, shares Recent Practice/Block Library pills, replaces Home Settings with a Library placeholder and restores the shared-header Settings gear through existing leave/save guards. Filled Notes/Skip and compact BPM/meter/Accent/chevrons reuse existing transport/audio behavior. Historical summaries now read existing timestamped/legacy notes by exact session placement and reuse editing; Room11/JSON7 remain. Scoped evidence, delivery and phone acceptance limits are in CURRENT_STATE; no P5/P6/P7 or roadmap change.

Build59's phone follow-up adjusts only metronome name/signature fit and action alignment, preserving the chevron and existing behavior. Focused130%-text geometry/control check and signed delivery are recorded in CURRENT_STATE.

Build60 only centers/nudges the click bubble at the recording boundary and matches Accent/checkbox to primary green. Existing owner-approved row layout remains; one scoped check and signed delivery in CURRENT_STATE.

## Generalized themes — complete; owner accepted

Build55 originally placed Settings below Log on Home; the current owner refinement moves it to the shared-header gear. Light/Dark/System choices, central Material/app semantic roles and platform chrome now share one root resolver; build55 is signed and the owner accepted Light/Dark as complete. Recheck themes at the next assigned P5/F1 regression. Existing cream/green/Lato/transport ownership and original media remain; no G1 identity migration or broader phase starts. Actual results and delivery are maintained in CURRENT_STATE.

## Home gear removal — owner-requested bounded follow-up

Build48 removes only the duplicate Goal gear; existing Edit opens Manage Goals. This historical increment introduced no global Settings screen; the current shared-header Settings gear was added later. Existing preview workflow checks compile/launch/Home navigation and Log saving; exact delivery and pending P4/P5 gates in CURRENT_STATE.

## P4 automatic completed-loop audition

Build53 reuses existing preview playback once after successful foreground loop capture cleanup, before explicit Keep. Incomplete/cancelled/stale/background capture never auditions; background/recomposition never restarts it. Stop/manual Preview and Keep/Re-record/Discard retain temporary ownership. Free preview remains manual and the owner-accepted build52 layout is unchanged. Scoped compilation/seven phrase unit checks/two API35 playback/lifecycle/layout scenarios pass. Signed debug delivery/phone audible confirmation in CURRENT_STATE; no new milestone/full regression.

## P4 loop spacing follow-up

Build52 fixes the owner phone screenshot’s clipped digits and unused lower setup area: intrinsic/minimum field height, proportional vertical distribution and recording/review footer at the transport boundary. Existing loop behavior/engine remains. Scoped compilation/seven phrase unit checks and an expanded compact/tall API35 path pass. Permanent-key debug delivery and phone confirmation pending in CURRENT_STATE. No new milestone/full regression.

## P4 loop recorder screenshot refinement

Build51 compacts three fields/eight shortcuts/duration/green Record Loop and execution budget, always enables the existing phrase click, and replaces Record Loop with inline Keep/Re-record plus small Preview/Discard. Free/Loop action columns align; selectors/footer retained. Scoped compilation, seven phrase audio/storage unit checks and one API35 native layout/capture/review path pass. Permanent-key debug APK and pending phone acceptance in CURRENT_STATE. No new milestone/P5/full regression.

## P4 targeted practice interface refinement

Build50 adds practice-specific compact metronome options and one-row output modes, removes explanatory text there, and allows workspace header taps to collapse transport and select that section while preserving live audio/capture and retained viewers. Collapsed temporary review retains Save/full-review access. Four focused preview UI tests and compilation pass; physical phone fit/switching acceptance pending in CURRENT_STATE. No new milestone, P5, Media Library or full regression cycle.

## P4 metronome button feedback refinement

Build49 replaces both metronome dots with full Stop click button background pulses, using the existing consumed-audio beat/90ms decay and cream/green palette. Button geometry, audio, modes and controls are retained. Compilation and two focused API35 surface-pixel/start-stop/BPM checks pass; no separate milestone or regression gate. Actual results/delivery in CURRENT_STATE.

## P4 audio Settings and bounded UI polish — scoped candidate delivered

Build47 persists four click timbres, shared output default and completion alarms (two-tone/bell/rising chime/short beep/Off), with previews in Tools Audio Settings. Block and foreground countdown alarms share one-shot/capture/Off safeguards without clock changes. Existing count-in/recording-click and compact retained Notes/reference/transport behaviors remain; Settings adds overflow/large-text/landscape checks. At that historical checkpoint cream/green/Lato remained; centralized themes subsequently shipped in build55 and expanded through build65. No storage/Library/analytics features. P1–P3 generally accepted; P4 phone checklist pending. Exact scoped results/delivery in CURRENT_STATE. P5 full regression is now assigned and active; CURRENT_STATE records its execution.

## P3 metronome — scoped candidate delivered

Build46 extends the existing sample-clock engine and shared practice/Tools controls: six meters, default-Off first-beat accent, Sound + Flash / Sound only / Flash only, compact pulse/running meter and exclusive expanded transport panel. /8 BPM counts each eighth note without grouped/dotted-quarter mode. Config changes apply at the next beat; tempo phase and practice timing remain independent. Native playback progress drives flash events, with zero click PCM in silent mode. Exact scoped results, signed delivery and physical acceptance limits are in CURRENT_STATE.md. P2 is generally owner-accepted; P3 detailed phone checks remain pending. P4 subsequently delivers global sound/output/alarm defaults; see above.

## P2 flexible phrase loops/count-ins — scoped candidate delivered

Build45 adds any whole loop length 1–64, positive user-entered count-in, persistent default 4 in minimal Tools → Audio Settings and per-loop override. BPM 30–300 remains. A 15-minute count-in execution budget guards resources/overflow with a reason; no fixed musical count-in menu. Streaming guide output and chunked WAV IO retain exact sample boundaries without giant guide/file buffers. Current P1 review/explicit Save remains; Room11/JSON7 unchanged. 13 scoped audio/storage tests, 7 API35 native checks and 1 API26 max-playback probe pass; exact signed delivery and phone limits are in CURRENT_STATE.md. P3 metronome is now delivered separately; P4 subsequently delivers broader sound/settings features; see above.

## P1 temporary audio take review — scoped candidate delivered

Build44 adds shared temporary Review Take to Focused Practice, saved-Block and standalone free recordings, and complete phrase loops. Preview, explicit Save, Re-record and Discard reuse the existing engines/private-file ownership. Saved rows appear only after a successful commit; failed commits retain temporary bytes for retry. Background stops audio, no automatic saving/playback/resume; incomplete phrases remain invalid. Review is in-process temporary state, not durable saved audio. Room11/JSON7 and existing saved data are unchanged. Exact tests, signing and phone limitations are in [CURRENT_STATE.md](CURRENT_STATE.md). Owner generally accepted P1 (“works”); individual phone results are not inferred. P2 is delivered with scoped checks; P3 and later phases do not start automatically.

## Delivered Home button removal build42

Remove standalone Back to Home/Home buttons throughout the app and their rows; move following content up. Retain banner/Android Back with current save/discard barriers and parent-specific navigation. Compile/one launch/one targeted navigation and Log-save scenario only; full release gates unchanged. Delivery in CURRENT_STATE.

## Existing workspace/footer behavior

Description defaults expanded; one section remains open outside transport panels. Notes moves to the pinned footer; remove Save for later and its row. Keep existing notes/PDF/audio/session behavior. Scoped existing storage/native checks and compilation/one launch; full release gates unchanged. Delivery evidence is in CURRENT_STATE.

## Existing Block note history and workspace behavior

Build40 adds multiple timestamped Block/session practice notes, immediate collapsible history, explicit new/legacy note editing and draft safeguards. Room11 adds only practice_notes; legacy placement notes read through without copying. JSON7/readers1–7 preserve both forms. Descriptions/reference notes, overall session notes and daily Log remain distinct. Transport panels temporarily suppress and restore the saved upper workspace while retaining PDF page/zoom and the existing audio/session owner. This scope supersedes the earlier multi-note/migration exclusions; the owner explicitly added Edit during implementation. Limited compile/one launch/focused storage/UI checks only. Actual signed delivery is in CURRENT_STATE. Temporary Accept/Re-record/Discard take review was absent from build40/build42 and is now delivered as the P1 build44 scoped candidate. Concurrent loop playback/free capture, mixing, YouTube and unrelated work remain excluded; no subsequent assignment begins automatically.

## Product and implemented scope

A small offline Android practice tool for one musician: reusable concrete Blocks, ordered practice, accurate foreground time, notes and truthful history. Keep Kotlin/Compose/Room/Lifecycle, bundled Lato Regular/Bold, central Light/Dark/System/Smooth/Sunny/Orchid styling and the current navigation. Every visible action must work; Home Goals are functional, not placeholders.

| Area | Approved, implemented behavior |
|---|---|
| Blocks | Required Name/Action, validated positive duration/optional BPM, notes, literal search, Active/Archived, confirmed reversible Archive/Restore. |
| Permanent deletion | Saved editor action below Archive/Restore, both active/archived; inspect persistent Goal links, distinct saved Routines, takes and every session sourceBlockId placement. Explicit confirmation; atomic fresh recheck/delete; real blocker counts; protected completed history; navigation only on actual success. An image or PDF attachment also blocks deletion until confirmed removal. No automatic detachment, media removal or history rewriting. |
| Practice | One builder draft plus multiple independent unfinished sessions under Practice Now; order/duration overrides; Start/Pause/Resume, Complete/Skip, explicit overtime, saved notes and paused recovery; completed summaries/Recent Practice under Routines. |
| Click and audio | Shared practice/Tools metronome with six meters, optional accent and sound/flash modes, per-Block free takes and 1–64-beat fixed-tempo loops, configurable positive whole-beat count-in and always-enabled loop recording click, playback/rename/delete/export. Standalone free recordings reuse recording infrastructure without synthetic Blocks. Foreground lifecycle cleanup and no automatic audio restart. |
| Tools | Standalone metronome, actual chromatic tuner (single notes, A4=440), stopwatch and rolled whole-minute countdown; no background alarm or persistent tool log. |
| Saved Routines | Stable ordered Block references, independent duration overrides, management/confirmed deletion, builder save and fresh independent practice. Archived/unavailable links prevent the entire start; no silent skipping. |
| Goals | Five active Goals maximum, manual 0–100% progress/outcome/notes, ordering/top-two Home bars, completed/reopen, shared existing Blocks, fresh Goal practice and explicit session attribution of actual committed time. |
| Daily Log / Weekly View | Independent editable local-date plain text, autosave, date picker, Monday–Sunday weekly aggregation/navigation; no practice links or separate weekly records. |
| Reference image/PDF and audio | Ordered independent visual/audio collections per Block, staged before first Save, with a legacy visual retained alongside canonical visuals. Exact preview, confirmed saved removal, independent reorder/defaults and all-item recovery retain shared originals and local work. Existing image/PDF viewing and recording integration remain; practice switching and append-and-select are implemented in Stage3C.2. Verification is in CURRENT_STATE.md. |
| Backup | JSON writer 7/readers 1–7, protected empty-target transactional restore, complete relationship/order/state/overflow validation. All image/PDF bytes and attachment metadata and audio/take metadata/labels excluded; per-take export remains available. |

## Data and release acceptance rules

- Preserve app ID, permanent certificate, existing data/audio/IDs, all prior migrations and distribution packages. Current Room schema is14; explicit13→14 adds restrictive Block media links after12→13 master markers; explicit11→12 adds canonical media_assets, after10→11 practice_notes and9→10 block_images. Migrations/schemas1–11 retained. Never use destructive fallback.
- Session placements deliberately lack a Block foreign key; safe deletion must check their saved sourceBlockId explicitly. Completed history remains protected even after Goal/Routine links are removed. Keep original FK restrictions and strict JSON references.
- Never report a failed database operation as success. Cancellation changes no persistent data. Restore never clears, merges or overwrites a nonempty installation, including an app containing only Logs, Goals or standalone takes.
- Keep the practice timer independent of audio; count only committed foreground active time. Saved snapshots/notes/history must survive Block edits/archive and app updates. Do not promise lossless abrupt-kill recovery or seamless/latency-free acoustic loops without evidence.
- For an authorized app increment: focused tests/compilation first, early clearly labeled signed candidate, evidence-driven isolated diagnostics, then the checks required by the assigned master-plan phase. P1–P4 use scoped checks and signed delivery, not a full regression per increment; P5 and F1–F2 retain full regression and real-device gates. P0 uses documentation checks only, with automatic build CI skipped and no compilation, signing, Gradle tests/lint or emulator runs. Package with the existing publisher, validate signature/identity/version/integrity and preserve older files. Include actual limitations and a phone checklist. See the mandatory efficiency procedure in WORK_LOG.md.
- The safe-deletion increment required no schema migration or backup semantic change. Focused acceptance covers unused active/archived removal, all four blocker categories, exact counts, cancellation/recreation/recheck, database errors, restart persistence, remaining-data integrity and JSON export/restore.

## Milestone status

| Milestone | Current status |
|---|---|
| Stages 0–2: foundation/catalog/practice | Implemented and automated engineering checks completed in earlier releases; general owner acceptance recorded. |
| Stage 3: backup/recovery/hardening | Implemented; prior automated engineering verification retained. Detailed owner phone/provider/TalkBack acceptance remains pending. Current release verification and any limits are in CURRENT_STATE.md. |
| Stage 4: real-world evaluation | Next practical-use review after G3; **0/10 documented real sessions**. Only real owner sessions count; no broad regression authorization. |
| Stage 5: integrated metronome | Implemented; owner generally accepted. Detailed acoustic results not supplied. |
| Stage 6A/6B: free takes/phrase loops | Implemented; owner generally accepted. Detailed physical timing/quality/lifecycle checks remain unverified individually. |
| Tools, standalone recording, saved Routines, Goals, visual polish | Owner-approved extensions, implemented. Earlier stage deferrals do not prohibit these shipped features. |
| Safe permanent deletion | Delivered in 0.12.0/build 23 and retained. Historical evidence is in WORK_LOG.md; current verification is in CURRENT_STATE.md. Phone acceptance pending. |
| Increment 2: collapsible Block image reference | Complete: signed 0.14.0/build 26 delivered; exact native results and remaining phone acceptance in CURRENT_STATE.md. Build27 delivered the portrait/layout refinement; Increment 3 delivers PDF and recording integration; current verification is in CURRENT_STATE.md. |
| Daily Log and Weekly View (Increment 1, complete) | Delivered in 0.13.0/build25; exact tests/package status in CURRENT_STATE.md. |

The owner explicitly approved later features while Stage 3 phone acceptance and Stage 4 evaluation remained deferred. Do not mark those gates completed or turn their deferral into a blanket prohibition on an explicit new owner request.


## Forward V1 scope and retained boundaries

The [V1 master plan](PRACTICE_LOGGER_V1_MASTER_PLAN.md) supersedes older future exclusions only for its explicitly described phases: P1 temporary take review; P2 custom 1–64-beat loops and positive whole-beat count-ins; P3 metronome meter/accent/flash; P4 persistent audio Settings and bounded UI polish; P5 full pre-Library regression; L1–L3 canonical visual/audio Media Library; K1 Reference Piano; T1–T2 Block Transcribe and local annotations; T3A–T3D standalone Transcribe, shared time attribution and recording integration; S0–S2 provider feasibility, organized copies and complete ZIP backup/restore; G1–G3 Goal identity/filtering/historical time attribution; F1–F2 final verification and phone signoff. Centralized themes are delivered; verification is in CURRENT_STATE. P0 implemented none of these extensions; P1 temporary take review, P2 flexible loops/count-ins and P3 metronome have since been delivered, with evidence in CURRENT_STATE.md. P4 and P5 are also delivered. L1 canonical storage, L2 previews/master annotations and L3 independent Block associations are implemented; L3 verification/delivery is tracked in CURRENT_STATE. K1 and T1–T2 are delivered. T3A–T3D are implemented. S0 is documented and S1 implements organized recording export. O0 and S2 are complete. O1 and G1–G3 are delivered; Stage4 was explicitly owner-deferred and LGE-1/LGE-2 are implemented; remaining owner-approved features precede separately authorized F1–F2.

L1 adds canonical independent Media Library imports/management with Room12; legacy single Block-owned image/PDF references, P1 review/P2 custom loops/count-ins, existing Goal links/manual progress and JSON7 data-only backup remain intact. S2 provides verified media-inclusive recovery. Legacy JSON excludes media bytes and metadata. Per-take export remains available.

Preserve existing data, media, stable IDs, migrations and distributions. The L1 handoff supersedes the old test-only disposal exception: all legacy visual references/takes are preserved; safe in-place adoption requires L3 ownership/linking changes documented in docs/MEDIA_LIBRARY_STORAGE.md. P0 performs no disposal or migration. Restore remains empty-target and atomic; no populated-installation overwrite/merge is approved.

Master-plan §12 defines V1 non-goals. Long-press/historical-reference redesign, multitrack/overdub/mixing/effects/trimming, grouped subdivisions/tempo maps, automatic transcription/auto tempo, YouTube, notifications/background recording, automated skill diagnosis, advanced predictive analytics, accounts/backend/sync, subscriptions/sharing, desktop/integrations and automatic updates remain outside this assignment and the described V1 scope. Meter/accent, concise actual-time statistics, SAF copies and complete recovery are implemented exceptions to the older blanket exclusions, not approval for those broader systems. Tags, OCR, general document editing and unrestricted multiple references remain outside V1. The master plan includes delivered O1 Block-local Practice Overlay, audio annotations and Stage3 ordered visual/audio reference collections; imported backing takes are already implemented. Manual Block/standalone Transcribe is implemented; automatic note transcription remains excluded. Ordered multiple references are implemented in Stage3; historical single-reference exclusions do not govern that shipped scope. The narrowly approved LGE-1/LGE-2 local optional guidance is an explicit exception to earlier blanket learning-guidance exclusions; all broader models remain deferred.

Stage 3 phone acceptance and Stage 4's 0/10 real sessions remain pending. Evaluation feedback informs later owner decisions; it does not limit the already-approved V1 roadmap to one further feature. Follow the roadmap dependencies and stop after each assigned phase.

## Owner-requested image refinement

The owner’s 2026-10-29 phone screenshot authorizes compact Focused Practice top matter, upright camera-photo orientation and full safe-width image display. Signed0.14.1/build27 delivers these refinements; Room10/JSON6, private originals and timer/recording architecture stay unchanged. Delivery/testing status is in CURRENT_STATE.md.

## P1 Intentional Practice Lifecycle — delivered in build100

The shared Block practice screen gates entry and advancement with Start or Prep. Existing placements reopen Ready and active practice resumes only by explicit action. Prep retains the existing workspace, audio ownership and note/recording safeguards. Room 21 adds placement preparation time. Complete ZIP v5 preserves it and reads v1–v4. Session and Goal totals use active practice only. [Current verification and delivery](CURRENT_STATE.md)

Build103 gives the Focused Practice metronome row more room and uses a measured compact Start/Stop click button when it allows one row at enlarged text. Controls wrap with narrow widths or enlarged text. [Delivery and verification](CURRENT_STATE.md)

## P2 Block and Session Reflection — build104

Completion commits the outcome and its immutable Goal snapshot before a skippable Block review. The final placement commits the session before optional prompts and the existing session note. Session Summary displays saved reflections. Room 22 adds the completion and reflection tables. Complete ZIP v6 preserves those records and reads v1–v5. See the [authoritative phase](PRACTICE_LOGGER_V1_MASTER_PLAN.md#p2-block-and-session-reflection) and [delivery evidence](CURRENT_STATE.md).

## Next action

The next task is Stage4 practical-use review on the current signed build112, recording actual owner sessions and focused G3/Stage3 phone observations. Stage2, Stage3C.2/scoped Stage3D and G3 are complete. Review [EVALUATION](EVALUATION.md) and [current verification](CURRENT_STATE.md); do not start LGE implementation or broad regression.

## Increment 3 — delivered 2026-10-29

Build26 single-image references and build27 portrait/layout refinement are both complete. The authorized scope is one image OR PDF per saved Block, bounded local PdfRenderer page viewing and inline recording-sheet reference viewing during capture/count-in. Preserve original bytes, ownership/deletion, recording lifecycle and JSON6 exclusions. Delivered 0.15.0/build 30; permanent-key packaging, full API26/API35 release and 200% PDF/image checks pass. Physical-phone acceptance was pending at this historical increment. Its original exclusion of multiple attachments/annotations is superseded only by the approved independent visual/audio links and audio marker scope; PDF/image markup, OCR and background recording remain excluded. Media-inclusive backup was deferred at this historical increment. S2 later delivered it through the complete ZIP. Legacy JSON remains data-only.


## Increment 4 — focused reliability/UI refinement, authorized 2026-10-29

Scope is the missing short Block-duration audio cue, compact one-screen Focused Practice matching the owner's hand-drawn sketch and safe interactive header/Home navigation. Reuse the sample-clock metronome, recorder/phrase setup, bounded reference viewer and saved-session workflow. Preserve exact BPM/history, foreground-only timing, explicit overtime and Complete/Skip, snapshot instructions/reference notes, expandable Quick notes and full take management. Exit confirmation saves/checkpoints before Home and keeps failed drafts recoverable; other editors retain discard guards. No schema/backup/audio-engine redesign. Implemented as signed0.16.0/build34 candidate; focused checks pass as recorded in CURRENT_STATE.md, with final image checks passed and complete release regression incomplete. The owner stopped further development/testing for that increment. The later V1 master plan now governs assigned forward work; it does not retroactively complete these verification gaps. Candidates31–33 are retained. Physical speaker/mixing and owner-phone usability remain separate acceptance requirements.


## Build35 — owner-authorized layout preview, 2026-10-30

The owner confirmed shorter Practice Description, expanded Reference Material and secondary controls moved toward pinned primary actions. Scope is layout only plus versionCode35 and existing permanent-key packaging. Explicit preview-only exception: compile debug/release, one API35 launch smoke check and verify signed package/identity/version/integrity; skip full units/lint/API26/35/regression/screenshot automation and unrelated legacy investigations. Added a separate manual owner-preview workflow; the normal android.yml and release verification rules are unchanged. Delivered as an owner-test preview with full regression and phone layout/data acceptance pending; CURRENT_STATE.md records actual evidence.


## Build36 — owner-requested compact reference, 2026-10-30

Owner accepted build35's expanded size and requested Reference Material small until clicked. Build36 starts with an Expand header, opens the approved area/media in one tap, and offers Collapse while retaining lower controls and existing scrolling. Only presentation/versionCode changed. Reused one manual preview compilation/API35 debug launch smoke run and permanent-key publisher. Full regression and owner compact/expand/collapse/data acceptance remain pending; normal release rules unchanged. Exact package/check evidence is in CURRENT_STATE.md.
