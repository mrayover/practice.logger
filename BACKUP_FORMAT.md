# Complete ZIP 18 / JSON 8 — Transcribe integration

Room 33 explicitly migrates 32→33. Existing Blocks/placements default to PRACTICE/TIMED; historical standalone activities default to FREE with a five-minute estimate. New Block/placement mode/type fields and standalone timing mode/duration are included in complete ZIP 18. JSON 8 adds only Block/placement type and timing choice; readers 1–7 retain their defaults. JSON still excludes media, chord documents, activity history and personal takes. It does not recover the full musical workspace; use the complete ZIP.

ZIP 18 adds `chord_documents(id,mediaId,sectionKey,numerator,denominator,items,notes)` and `transcribe_take_context(takeId,snapshot)`. Empty sectionKey denotes the reference scratchpad; otherwise it is the stable master SECTION marker ID. The unique mediaId/sectionKey pair prevents duplicate documents. Ordered JSON items contain stable IDs, CHORD/BAR kind and verbatim free-text symbols; this is structured document content, not a formatted progression string. Bounds: 2,000 items, 160 characters per symbol, 32,000 note characters, meter numerator 1–99 and denominator 1–128. Document original ownership is restrictive; explicitly deleting an original/section removes its documents in the same transaction after confirmation.

Take snapshots are immutable metadata, committed with the ordinary take and removed only with that take. Reference/section titles, IDs, actual loop boundaries, loop flags, speed, date/time, Block/session/placement IDs describe capture start; deletion/renaming does not rewrite them. Current reference playback has no independent pitch adjustment to snapshot. Snapshot validation does not require historical reference or section identities to remain live. It validates timestamps, boundaries, speed and bounded content.

ZIP 1–17 tables, version/schema expectations and readers remain frozen. ZIP 18 validates mode/type enums, ordered document IDs and item kinds, meter/notes bounds, AUDIO ownership and live section identity, unique document association and take-context parents. Existing empty-target, original inventory, staging, witness and recovery behavior remains. No original bytes are duplicated for the chart or snapshot.

# Complete ZIP 17 - Transcribe personal recording context

Transcribe workspace 0.63.0/build 182 uses Room 32 and writes complete ZIP 17. The only new table is `transcribe_recordings(takeId, activityId)`, appended after existing records so both parents restore first. It links an ordinary standalone FREE take to an existing Transcribe activity without copying audio, reclassifying the reference or inferring historical links. Take deletion cascades only its link; activity deletion is restrictive. Save finalizes audio, inserts the take and inserts its link in the existing transaction. Restore rejects duplicate take links, missing parents and links to Block-owned or non-FREE takes. Original take bytes stay in the existing recording inventory. ZIP 1-16 readers and their expected Room versions remain frozen; JSON 7 remains unchanged and excludes recordings and Transcribe activities. PDF Focus markings and all prior practice/reward records retain their format and recovery paths. [Workspace behavior](docs/TRANSCRIBE_WORKSPACE.md) · [Actual delivery and checks](CURRENT_STATE.md).

# Complete ZIP 16 — Library visual markings

PDF Focus candidate 0.62.0/build181 uses Room31 and writes complete ZIP16. Versions1–15 keep their frozen readers and schema expectations. ZIP16 adds `library_visual_overlays` with `id mediaId page type left top right bottom appearance drawOrder`; rows belong to a canonical PDF original and are independent of `practice_overlays`, which remain Block/reference-owned. Originals are archived once through the existing canonical inventory. Validation checks original/category/page existence, normalized finite bounds, supported tool/appearance, unique IDs/page orders and bounded page/original/total capacities. Restore uses the existing empty-target guard, separate validation database, original-byte verification and transactional recovery. The explicit Room30→31 migration adds only the new table/index and restrictive original foreign key. Confirmed Library deletion removes its markings within the existing protected deletion transaction. JSON7 remains unchanged and excludes originals and visual annotations. [PDF behavior](docs/PDF_FOCUS_MODE.md) · [Current delivery and actual checks](CURRENT_STATE.md).

## Complete portable ZIP v15 — Earned Blocks

Room 30 adds a nullable `goalTitle` to `block_completions` and an `earned_block_spends` table. ZIP 15 preserves both. Each spend stores a unique `consumptionId`, the unique earned `placementId`, and a nonnegative `spentAt` timestamp. Restore requires an existing completion for every spend and rejects duplicate placement or consumption IDs. Goal color is derived from the referenced immutable completion. Rows are restored in the same transaction as the existing practice and arrangement data.

ZIP 1–14 retain their existing formats. Earlier complete backups carry the historical facts their formats supported, with no spend receipts or frozen Goal titles. The Room 29 migration adds the new fields without inferring titles or issuing rewards. JSON 7 continues to omit completion snapshots, arrangements, and spending. [Earned Blocks and Playground](docs/PLAYGROUND_SPEC.md).

## Complete portable ZIP v14 - Block organization

Room29/ZIP14 preserves Block categories, Sources, optional Source locations and links between Sources and Library assets. Each canonical Library original is stored once, including when several Sources reference it. ZIP13 and earlier retain their historical formats and restore Blocks with empty organization fields. JSON7 remains unchanged. See [Block organization](docs/BLOCK_ORGANIZATION.md) and [delivery status](CURRENT_STATE.md).

## Complete portable ZIP v13 - weekly repetition targets

Room28/ZIP13 appends `plannedRepetitions` (positive whole Int) to `week_blocks` after weekStart/blockId/position. Invalid zero/negative or non-integer values are rejected. Frozen ZIP1-12 readers retain their original columns/envelopes; ZIP12 still requires Room27, while ZIP13 requires Room28. Restoring older weekly memberships uses SQL default1, preserving their previous single-practice meaning. New memberships default to3 through the application. Completion/reward/layout records and JSON7 are unchanged. The additive27→28 migration changes no existing history. See [weekly repetitions](docs/WEEK_REPETITIONS.md) and [actual checks/delivery](CURRENT_STATE.md).

## Complete portable ZIP v12 - Playground arrangement

Room27/ZIP12 adds playground_layouts with placementId, x, y, rotationDegrees. Coordinates and angle are finite doubles; keys must be unique and refer to existing block_completions. The centered world derives capacity20/40/80/160… from completion count at15% theoretical coverage and3:2 aspect ratio. Validate rotated boundaries, bounded normalized angle and pairwise actual oriented nonintersection before restore. Contact is valid. Exact saved doubles survive round trip. Layouts are optional. The historical arrangement generated missing positions on first view. The current Home inventory reads completion colors and leaves layouts untouched. Never infer completion snapshots from older placement outcomes.

Frozen ZIP1–11 readers remain; ZIP11 has no layouts and accepts only Room26 envelopes. ZIP12 requires Room27. JSON7/readers1–7 remain unchanged and exclude completions/layouts. Existing transactional empty-target restore, media locks/ownership, journal/witness rollback and recovery are retained. The sole26→27 migration adds the completion-owned layout table; schemas1–26 remain. See [PG1 geometry and recovery](docs/PLAYGROUND_SPEC.md). Actual delivery verification is in CURRENT_STATE.

# Backup format and safety — current implementation

W2 uses Room26 and complete ZIP11/readers1–11. ZIP11 adds only weekly practice targets; legacy JSON7/readers1–7 stays data-only and excludes targets. Current signed-delivery status is in [CURRENT_STATE](CURRENT_STATE.md).

Historical signed build114 complete portable ZIP10 uses the existing Room25 columns for explicitly accepted LGE-2 suggestions. ZIP9 stays frozen/manual-only; readers1–9 and JSON7 are retained. No Room migration or second scheduling-state table is added. See the ZIP10 contract below and [CURRENT_STATE](CURRENT_STATE.md) for actual verification/delivery.
Historical signed build113 complete portable ZIP v9 adds placement learning observations and explicit guidance event history (Room25). ZIP1–8 retain their frozen readers; JSON7 excludes learning/guidance data. See the v9 contract below. Prior complete portable ZIP v8 preserves ordered multiple visual/audio associations and legacy visual order, plus user Inspirations and their originals alongside Block completions, Block and session reflections, per-placement preparation time, weekly plans, primary Goal assignments, placement attribution snapshots, editable Block practice overlays, original media and standalone Transcribe activity. ZIP v1–v7 remain readable under frozen historical rules. Legacy JSON7 remains data-only and is independent of Room24. Signed build111 delivers Room24/ZIP8. Build110 is the preserved Room23/ZIP7 pre-upgrade baseline; APK downgrade cannot reopen Room24. Actual signed delivery and verification are recorded in [CURRENT_STATE.md](CURRENT_STATE.md).

## Stage3B portable compatibility

Room24/ZIP8 and historical compatibility are implemented and verified on API26/API35; exact evidence/limits are in CURRENT_STATE.md. The Stage3C.1 collection editor is implemented and its newly saved collections round-trip through the unchanged ZIP8 format. Unsaved editor drafts remain excluded; Stage3C.2 practice selection/checkpointing is complete without a format change. JSON7/readers1–7 are unchanged.

## Format and records

Identifier: `practice.logger.backup`. Writer version **7**, readers **1–7**. UTF-8 JSON; independent of current Room schema **27**. Top-level fields are `format`, `version`, `blocks`, `sessions`, `placements`, `routines`, `routinePlacements`, `goals`, `goalBlocks`, `sessionGoals`, `logs`, `practiceNotes`. Required fields for the declared version include explicit JSON null for nullable values; unknown extra fields are ignored and unknown versions rejected. Stable IDs are preserved.

| Array | Fields |
|---|---|
| blocks | id, name, action, durationMinutes, tempo(nullable), notes, archived, createdAt, updatedAt |
| sessions | id, startedAt, endedAt(nullable), status, currentIndex, note |
| placements | id, sessionId, sourceBlockId, name, action, tempo(nullable), referenceNotes, position, configuredMs, activeMs, outcome, overtimeAccepted, note, lastUsedBpm(nullable) |
| routines | id, name, createdAt, updatedAt |
| routinePlacements | id, routineId, sourceBlockId, position, configuredMs |
| goals | id, title, description, progress, notes, completed, priority, createdAt, updatedAt |
| goalBlocks | goalId, blockId, position |
| sessionGoals | sessionId, goalId |
| logs | date (canonical local YYYY-MM-DD), text (untrimmed plain text, including empty text) |
| practiceNotes | id, blockId, sessionId, placementId, createdAt, text |

| Version | Compatibility |
|---|---|
| 1 | Legacy session rules: at most one unfinished session; no lastUsedBpm/Routines/Goals. |
| 2 | Multiple IN_PROGRESS sessions plus at most one DRAFT. |
| 3 | Nullable placement lastUsedBpm added; old files import it as null. |
| 4 | Routines and routinePlacements required; older files import no Routines. |
| 5 | Goals, goalBlocks and sessionGoals required; older files import no Goals or attribution. Existing history is not retroactively attributed. |

Version **6** requires `logs`, an array of unique date/text pairs with no practice associations. Versions 1–5 import no Logs. Dates must be real Gregorian calendar dates in years 0001–9999, with exact four-digit year and two-digit month/day; invalid dates, duplicates and non-string text are rejected. Weekly collections are derived and never serialized separately.

Version **7** requires `practiceNotes`, independent nonblank timestamped entries with unique IDs and matching existing Block/session/placement ownership. Versions1–6 import no new entries; their original placement notes remain readable in combined Block history. New rows and legacy notes stay separate on export; no copied/backfilled duplicates. Editing changes text, retaining creation time and association fields. Older apps cannot read format7. Descriptions (`blocks.action`/textual references), placement practice notes, overall session notes and daily Logs stay distinct.

## Snapshot, validation and restore

Export takes a consistent Room transaction, including all saved daily Logs and saved archived Blocks, Routines, Goals/links, historical snapshots, notes and saved draft/unfinished recovery state. No monotonic clock anchor or running flag is exported. Restored practice resumes paused. Save new Block notes via Save Note and edits via Save Changes before export; overall session notes still use Save note. Unsaved new/edit drafts are not exported.

Limits: 8 MiB, 20,000 records per type, nesting 32. Oversize export fails explicitly before opening the destination stream; it never silently drops Log entries. Log navigation flushes autosave before returning Home, so a subsequent export includes those edits. Validation rejects malformed UTF-8/trailing data, unsupported versions, missing/wrong types, duplicate/blank IDs, broken references, invalid order/status/outcome/position, nonpositive durations/tempo, negative elapsed time and overflowing totals. Overtime requires reaching configured time; lastUsedBpm is null or 30–300. Every session placement's sourceBlockId must reference an existing Block even for completed history. Routine names are trimmed 1–120 characters, routines nonempty, entries contiguous with positive durations and valid Block references. Archived links are retained; the app refuses new Routine practice until repaired/restored.

Goals require a nonblank title, manual 0–100% progress and ordered nonnegative timestamps. At most five active Goals have contiguous zero-based priority; completed priority is -1. Goal/Block pairs are unique with contiguous link order and valid references. One Goal attribution is allowed per existing non-draft session; per-Goal time totals cannot overflow.

The UI parses/validates the entire file and shows counts before confirmation. The repository validates again and, in the same transaction, requires an empty target across **user Inspirations, standalone Transcribe activities, canonical Media Library assets, practice notes, Logs, Goals, Blocks, sessions, Routines and all take metadata (including standalone takes)** before inserting everything. Failures roll back all inserts. Restore never clears, replaces or merges data. Use a spare empty installation; never clear/uninstall the main app to test it.

Canceling picker/confirmation changes nothing. Rotation retains an in-memory preview/operation; process death loses an unconfirmed preview, requiring reselection. Export does not mutate database contents. Android owns the system picker and chooses a distinct document name rather than replacing a same-name document. Failed exports may leave partial documents; retry to a new file and wait for success. Plain text provides no encryption/authentication: keep it private and use trusted files. Provider/full-disk/TalkBack behavior still needs phone checks.

## Image/PDF exclusion and private storage

**JSON versions 1–7 include no image/PDF bytes, Block reference metadata, private filenames or picker URIs.** Restoring JSON retains all structured data and Logs but creates no attachment rows or broken media references. Keep every original image and PDF separately, then attach it again to its restored Block. Use complete ZIP for media-inclusive recovery. Clearing/uninstalling/device loss destroys app-owned copies; Android cloud/device-transfer backup remains excluded.

One `block_images` row per stable Block ID points to a generated UUID `.img` (image) or `.pdf` file under `files/block-images`. Historical table/type names are retained; the existing mimeType and dimension fields support either format, so that PDF increment did not add a migration. The current10→11 notes migration leaves all reference rows and originals unchanged. For PDFs, width/height record the first page’s dimensions; live page count comes from PdfRenderer. The system picker’s source is read only and never deleted. Import copies at most 20 MiB to a generated pending file, checks decoded JPEG/PNG/WebP content, at most 40 million pixels/16384 per side, and verifies sampled decoding at about 2048 pixels per side. File copy/decode run on IO. The original bytes are retained. Display decoding reads rotation/flip metadata through AndroidX ExifInterface and orients the sampled bitmap; it does not rewrite originals, change attachment rows or require reattaching existing images. The file is synced/renamed before the transactional metadata upsert; old attachment/file remain until that commit succeeds. Failed/canceled imports preserve the old image. Confirmed removal deletes metadata, then the private file. A shared media mutex serializes replacement/removal/recovery; known unreferenced generated files (including interrupted pending files) are retried at startup only after successfully reading metadata. Unknown files and other media directories are untouched.

PDF imports copy at most20MiB, require1–100 pages and supported page dimensions (1–14400 points per side), and open/render every page through Android PdfRenderer using one temporary256px bitmap. Validation and page rendering run on IO. An IO scan conservatively rejects PDF encryption names (including hex-escaped names); this also excludes owner-encrypted PDFs that Android15 can open without an opening password. PDFs containing these reserved encryption markers are unsupported. Invalid, password-protected/unreadable or unsupported documents are rejected before replacement commits. Display opens only the requested page, renders its longest edge to2048px and closes page/renderer/descriptor. Only one page bitmap per visible viewer is retained; page changes replace UI references and stale results are discarded. Temporary transport/workspace hiding now retains the current viewer subtree/page/zoom rather than reloading it. No PDF dependency or extra permission is added.

Missing/corrupt references report an inline error with Retry reference; metadata remains until deliberate replacement/removal. Archive preserves image/PDF references. Practice resolves live ownership by sourceBlockId without copying images into historical text snapshots. Permanent deletion rechecks attachment dependencies with all earlier protections in the same transaction; the restrictive foreign key additionally prevents silent loss.

## Audio exclusion and storage

**No JSON version includes recordings, imported backing tracks, take metadata or labels.** JSON restore creates no missing-media take references. Export desired takes individually: FREE as AAC/M4A; LOOP as one normal WAV phrase; IMPORTED_LOOP in its original MP3, AAC/M4A or PCM16 WAV format, with unchanged bytes. Complete ZIP recovers saved recordings and backing tracks together with their metadata. Failed/canceled export preserves the source but can leave a partial destination. Clearing/uninstalling/device loss destroys unexported audio/labels; platform backup/device transfer is explicitly excluded.

Private audio uses generated UUID names under `files/recordings`, with validated duration/frame data, file sync and rename before metadata commit. Interrupted/unreferenced generated files are recovered/removed after metadata is successfully read, retaining saved/current capture files. Missing/corrupt files report errors rather than fabricate playback. A very short/failed unsaved capture may be discarded. Per-take deletion removes its metadata/file; interrupted cleanup is retried at startup. Archive/Restore retains takes by Block ID. Standalone FREE takes have null Block ownership; LOOP captures retain immutable recorded BPM/beats and PCM16 mono 48 kHz WAV frames rounded from 60×48000×beats/BPM.

## Database compatibility and safe Block deletion

All explicit Room migrations and compiler schemas through 23 are retained. Room 23 adds Inspirations. Room 22 adds completion and reflection records. Room 21 adds preparation time. Room 20 adds weekly Block membership. Room 19 adds Block primary Goal assignments and first-accrual placement snapshots. Room 18 adds Block practice overlays. Room 17 added the internal portable restore witness. T3B adds standalone activity records through 15→16. T2 added Block-local audio state and markers through 14→15. L3 adds restrictive Block media links through13→14 after L2 master markers through12→13. L1 adds only indexed media_assets through11→12; all prior tables/rows/files remain. Earlier migrations: sessions(2), used BPM(3), takes(4), phrase metadata(5), nullable standalone take ownership(6), Routines(7), Goals(8), independent daily_logs(9), Block images(10), independent practice notes(11). The 10→11 migration only creates the new note table; legacy rows read through unchanged. The 9→10 migration only adds the restrictive image table. The 8→9 migration only adds the date-keyed table; all prior tables and recordings remain intact. Existing data/audio are preserved; no destructive fallback.

Safe permanent Block deletion originally shipped with Room 8/JSON 5 and preserves those protections with Room 11/JSON 7 and includes image/PDF references as one attachment blocker. It refuses attached images/PDFs, Goal links, saved Routine references, takes and **all** session placements in a transaction, preserving strict backup integrity. A successfully deleted eligible Block is absent from subsequent snapshots; remaining data restore normally. Completed-history references are not detached or weakened.

Automated unit coverage includes round trips/reopen, legacy compatibility, validation limits/references/states/overflow, nonempty guards and injected write-failure rollback. Native tests exercise actual document pickers, export/cancel/restore/reopen. See CURRENT_STATE.md for the exact current-release unit/native outcomes and limits; earlier release results are historical evidence in WORK_LOG.md. Phone acceptance remains pending in MANUAL_TESTS.md.


PDF support requires a complete standard startxref/EOF trailer and a cross-reference table or stream at its declared offset; truncated or repair-dependent documents are unsupported. This bounded preflight prevents the observed API26 renderer state failure for incomplete files. Deep native parsing errors may require reopening the app before retrying; retained original bytes/metadata are preserved.


## Room10→11 note-history migration

Only practice_notes is created: six non-null fields listed above, primary ID and indices on blockId/sessionId/placementId, restrictive foreign keys to blocks/sessions/placements. No legacy rows are copied or rewritten. Combined history reads existing nonblank placements.note once per placement, with an internal legacy key and session ended/start timestamp marked Earlier session; an exact old note-creation time is unavailable. New note rows have true save timestamps and independent IDs. Every new/edit operation updates the intended note text only; original descriptions, logs, session notes and active metrics stay separate. Compiler schema11 is retained beside1–10. Focused verification/limitations are authoritative in CURRENT_STATE.md.


## Complete portable ZIP v1

Tools → Backup and restore prepares a private complete archive and verifies it before enabling destination selection. The archive covers all 18 durable tables in Room 16/17, including practice history, interrupted and draft sessions, Logs, Goals, Routines, notes, Transcribe activity, canonical assets, legacy visuals, takes, Block links and master/local annotations and playback state. Each canonical original is stored once regardless of the number of links. Restored original names, IDs and ownership are preserved. The internal restore witness is excluded.

The archive also includes the saved theme, click sound, default output mode, completion alarm and count-in. Keyboard settings are runtime-only. Export-folder URIs and grants are specific to the device and must be selected again. Unsaved edits and captures, playback/clock runtime state, caches, secrets and signing material are excluded.

### Files and resource bounds

- `manifest.json` identifies `practice.logger.portable` v1, the producing app version and build, Room version, counts by durable record type, and an inventory of all other ZIP entries. Each inventory item has its logical path, type, owner ID, expanded byte count and SHA-256.
- `records.json` contains a `tables` object with the frozen v1 columns for each durable record type and an allowlisted `preferences` object. Records store stable IDs and relationship columns explicitly. A restore constructs the database through validated records.
- Original bytes use `originals/media-library/<name>`, `originals/block-images/<name>` or `originals/recordings/<name>`, with the existing generated storage filenames. Canonical hashes also match the stored asset metadata.
- The format uses a single-disk ZIP32 with no archive comment and caps both archive bytes and expanded bytes at 3 GiB, with up to 12,000 entries. Manifest and records each have a 16 MiB cap, a 500,000-value cap and maximum JSON depth 12. Each table has up to 20,000 rows. Existing 20 MiB visual and 50 MiB audio file limits also apply. Staging keeps an 8 MiB free-space reserve and needs space for the input plus expanded media during validation.

The writer reads committed rows in a Room transaction while the image, Library and recording file locks protect originals from replacement or cleanup. It validates referenced originals and streams them into the private ZIP. It then reopens the archive and verifies the directory, counts, logical relationships, byte lengths, CRC and SHA-256. Missing or corrupt required originals stop creation.

### Destination behavior

**Save ZIP as…** writes a new document through Android's picker. The app reports a verified destination only after closing and reading back bytes that match the private ZIP. A provider that accepts the write but denies reopening produces an explicit unverified-copy result and leaves the private ZIP available for another destination. The selected folder option writes under `Backups/` using a new pending document, verifies the bytes and renames it when supported. If verification or publication fails, it offers Save As and attempts to remove only the new incomplete document. Interrupted copies may still be present at the provider. Read-back verifies the provider-visible copy. Cloud synchronization depends on the provider and account.

### Empty-installation restore and interruption recovery

Restore stages the input privately, validates version and paths, rejects duplicates and undeclared entries, checks bounds and hashes, validates all record types and relationships, and verifies original media with the existing image, PDF and audio validators. The preview shows validated record counts and media size. Cancellation before confirmation leaves the target data and settings intact.

Confirmation rechecks all durable tables for emptiness in the same Room transaction that inserts restored records. Media locks exclude concurrent file mutations and orphan cleanup. A synced journal records the unique transaction token, previously absent destination paths, media hashes and desired settings. Synced staged files are promoted into the existing private stores before references are committed. The witness is inserted with the restored rows. Room 17 adds only this internal table through a non-destructive 16→17 migration.

Startup resolves a pending journal before opening the catalog or running orphan cleanup. An absent witness rolls back only the journal's newly promoted files. A committed witness keeps the restored rows and files, verifies the promoted bytes and finishes the saved settings. Settings are written after commit, so pre-commit rollback leaves the target settings alone. Finalization is retryable and the app gates normal navigation while recovery is required. Unfinished Block practice and Transcribe reopen paused.

## Completion and reflection in ZIP v6

`block_completions` records placement, session and source Block IDs, wall-clock completion time, nullable historical Goal ID, nullable 1–5 priority and nullable signed ARGB color. `block_reflections` stores optional 1–5 security and four prompt answers keyed by completion placement. `session_reflections` stores five prompt answers keyed by completed session. The freeform note remains in the existing session row. Restore validates completion ownership and outcome, distinct identities, rating ranges and answer limits. A historical completion Goal ID is a snapshot and can outlive a Goal.

ZIP v1–v5 and JSON v1–v7 restore without completion or reflection rows. The legacy JSON session note remains portable.

## Preparation time in ZIP v5

The manifest declares ZIP version 5 and Room schema 21. The records payload declares version 5 and appends a nonnegative integer `prepMs` to each placement row. Only a placement already reached in a started session can hold prep time. Complete ZIP v1–v4, legacy JSON v1–v7 and the Room 20→21 migration initialize prep to zero. Measured practice and Goal totals continue to use active time.

## Weekly plans in ZIP v4

The manifest declares ZIP version 4 and Room schema 20. The records payload declares version 4 and extends ZIP v3 with `week_blocks`. Each row stores `weekStart`, `blockId`, and zero-based `position`, in that order. The start is an ISO local Sunday date. Restore validates permanent Block IDs, unique membership and contiguous order within each week before applying the existing atomic restore. Archived Block membership survives. ZIP v1–v3 and legacy JSON restore without weekly plans. Journal date records follow their existing format.

## Goal attribution ZIP v3

The manifest declares ZIP version 3 and Room schema 19. The records payload also declares version 3. It extends the ZIP v2 tables with these positional rows:

| Table | Ordered fields |
|---|---|
| block_primary_goals | blockId, goalId |
| placement_goal_snapshots | placementId, goalId (nullable), priority (nullable integer 1–5) |

A primary assignment requires its matching Goal/Block link. Each snapshot requires a unique placement with positive committed time. A non-null Goal ID must exist. A null Goal ID requires a null priority. An assigned snapshot with a null priority records a Goal that was completed at capture. An absent snapshot leaves attribution unknown for legacy positive practice, or pending for a placement that has yet to accrue time. Restore validates these rules and relationships before target mutation and uses the same empty-target check, staged originals, journal and transaction witness.

ZIP v1, ZIP v2 and legacy JSON v1–v7 restore their original links and practice records with empty primary and snapshot tables. The adoption of a sole legacy link applies to an on-device Room upgrade. Recovered older archives lack a stored primary decision.

## Practice Overlay ZIP v2

The v2 manifest identifies `practice.logger.portable` with `version: 2` and `roomSchema: 18`. The `records.json` root declares `version: 2` alongside the existing `tables` and `preferences`. The frozen v1 tables, paths, media inventory and hash checks carry forward. The new `practice_overlays` table and count are required in v2, including when empty.

Each overlay row contains, in order, `id`, `blockId`, `reference`, `page`, `type`, `left`, `top`, `right`, `bottom`, `appearance` and `drawOrder`. Source identities are `library:<mediaId>` or `legacy:<generated filename>`. Geometry uses finite JSON numbers representing normalized coordinates. Validation checks the original numbers and the app’s stored precision, accepted types and appearances, unique IDs and draw order, existing Block and exact visual relationships, and the page count from the staged original. Images use page 0. Each PDF keeps its own zero-based page numbers.

The archive and interactive limits are 64 markings per page, 256 per Block and 10,000 per installation. Draw order ranges from 0 to 1,000,000,000 and is unique within a Block, reference and page. Overlay IDs are nonblank and at most 64 characters. The existing ZIP size and metadata limits also apply.

ZIP v1 from Room 16 or 17 restores through its frozen format with zero markings. JSON writer v7 and readers v1–v7 remain data-only. ZIP v2 stages and validates the full archive before applying the existing empty-target check, synchronized file promotion, transaction witness and startup recovery. The same transaction restores the overlay records and their Block/media ownership. [Overlay behavior and limits](docs/PRACTICE_OVERLAY_SPEC.md#persistence-and-recovery)

## L1 canonical media exclusion and restore guard

JSON7 and readers1–7 exclude all media_assets metadata/UUIDs/titles and all canonical originals. files/media-library owns one generated original per asset, independently of legacy block-images/recordings. A Library-only installation is nonempty and rejects legacy JSON restore in the same transaction, with existing assets retained. Use the complete ZIP to recover Library originals and metadata. See [L1 storage/legacy ownership](docs/MEDIA_LIBRARY_STORAGE.md).

## L2 master audio annotations

Room13 master point/section markers are canonical Library metadata and remain excluded from unchanged JSON7 (readers1–7), together with canonical originals/metadata. The current JSON backup is data-only and cannot transport Library annotations. Derived waveform caches are expendable and are not backup content. The complete ZIP preserves stable media/marker identities and shared originals once. Current Library-only nonempty restore protection remains.

## L3 Block associations remain excluded

Room14 adds restrictive Block VISUAL/AUDIO media links; JSON writer7/readers1–7 do not serialize them or canonical assets. Restoring a legacy JSON backup into an empty installation creates no media links or dangling references. The existing transactional nonempty guard includes media_assets (and Blocks), so a linked or Library-only installation cannot be overwritten. Legacy JSON excludes originals, Block associations and master annotations. The complete ZIP preserves stable asset/link/annotation IDs and each original once. Legacy visual/take ownership and current per-take export remain intact. See [L3 ownership](docs/BLOCK_MEDIA_ASSOCIATIONS.md).


**T2 portability.** JSON 7 excludes Block-local playback settings, locally created markers, master-marker overrides and hides. Restore creates no Block/audio associations. Complete media-inclusive recovery belongs to S2.


## Complete portable ZIP v7

ZIP v7 declares Room 23 and adds the inspirations table. Each user entry has a stable UUID, title, author, source, category and personal note. Optional content is either an owned original or a reference to an existing canonical image or PDF. Owned originals use the inventory store inspirations and the path originals/inspirations/<UUID>.<extension>. Restore verifies lengths, SHA-256 digests, UTF-8 or visual content, PDF page counts and canonical references. Shared originals remain in the Media Library inventory and are archived once. Files are promoted through the existing restore journal before the database transaction commits. The included works are packaged app assets. ZIP v1–v6 restore with an empty personal collection. Legacy JSON v1–v7 excludes Inspirations and refuses restore over a personal collection.

## Complete portable ZIP v8

ZIP8 declares Room24 and records version8. Relative to frozen7 it appends integer position to block_media_links (blockId,role,mediaId,position) and block_images (blockId,fileName,mimeType,width,height,byteCount,position). Canonical identity is the triple. Positions are unique and dense from zero per Block/role; legacy participates in the VISUAL union. AUDIO order is independent. Links serialize by Block,role,position,mediaId; saved positions determine reads, not array order. No explicit default/selection table is stored.

Reject duplicate triples, wrong role/category, missing owners/assets, negative/fractional/duplicate/gapped positions, duplicate original ownership, invalid source/page annotations and missing/corrupt required originals. Links restore before audio children/overlays. Playback and local/master/hidden/overridden marker IDs remain source-local. Overlay values bind without Float rounding, preserving persisted coordinates exactly.

ZIP1–7 retain frozen fields, single (blockId,role) uniqueness and canonical-versus-legacy visual exclusion. Validate historical rules BEFORE inserting normalized position0 rows into24; the wider Room24 key is insufficient. Fixed archives/provenance/SHA256 are in app/src/androidTest/assets/stage3b. Earlier version descriptions remain historical contracts.

Inventory remains once per canonical asset or exclusive legacy/take/Inspiration owner. No new store. Size/value/entry limits, empty-target rule, image→Library→takes→database lock order, synced journal, atomic witness and startup recovery before orphan cleanup remain unchanged. JSON7 contains no media/association/overlay/order fields. Build110 cannot read ZIP8 or open committed Room24; retain a pre-upgrade ZIP7 and use a compatible future application for ZIP8 recovery.


## Complete portable ZIP v9

ZIP9 declares Room25 and records version9. It appends learning_observations (placementId,outcome,observedAt,context,criterionToken,criterion,anchorId,correctedAt) and guidance_events (id,blockId,revision,recordedAt,action,returnSoon,dueDate,baseDate,intervalDays,origin,offeredSuggestion). These are the same typed columns as Room25. Each table retains the20,000-record bound and the archive's existing metadata/value limits. offeredSuggestion is null for LGE-1; no adaptive provenance is fabricated.

Observation outcomes and contexts are bounded enums; criterion token/text are both absent or both bounded, anchors must refer to earlier same-Block evidence with the same criterion, and cycles are rejected. Repeated placements remain independent. Saved timestamp and immutable criterion identity survive corrections. Guidance revisions are contiguous per Block; action transitions cannot silently change an unrelated flag/date. Canonical local dates, selected base/interval, manual origin, cleared/declined state and operation IDs are validated. Missing owners, duplicate IDs and invalid restrictive relationships are rejected before restore.

Restore inserts anchors before dependent observations, retains the existing journal/witness, media locks and transaction rollback, and considers both stores when requiring an empty target. Old archives restore without invented observations or schedules. Original media inventory and bytes are unchanged. JSON7 remains data-only and excludes all LGE records; use a complete ZIP for their recovery. Build112 cannot open Room25 or read ZIP9: install updates without uninstalling, preserve the previous backup, and do not use APK downgrade as rollback.

## Complete portable ZIP v10 — accepted LGE-2 suggestions

Writer10/readers1–10. Room25 and the ZIP9 learning/guidance table columns are unchanged. This is a new portable version because ZIP9's frozen contract forbids non-null offeredSuggestion and only permits MANUAL for saved dates; its reader still rejects suggested records. ZIP1–8 retain their original rules, and legacy JSON7/readers1–7 remain unchanged/exclude learning and guidance.

ZIP10 additionally accepts origin ACCEPTED_SUGGESTION with bounded fixed-key JSON in offeredSuggestion: policy LGE2_INTERVAL_V1, acceptance=true, reason STARTING/HELD/PARTIAL/NOT_YET, original Block and optional evidence IDs, criterion token/text, qualifying delay/outcome when comparable, base date, proposed interval/date and starting-data explanation. The saved due/base/interval must exactly match the provenance; adaptive intervals are1–30days, starting intervals exactly3days, and comparison arithmetic must match the recorded elapsed interval. Evidence IDs/criteria must belong to the same existing original Block; outcome/context corrections do not invalidate historical accepted snapshots. Unknown fields/policy, wrong types, invalid dates, out-of-bounds values or inconsistent evidence ownership are rejected.

Manual DATE_SET has null provenance. Flag/decline events retain the current date's origin/provenance; Clear date clears it. The per-Block contiguous revision transition contract and append-only history remain intact. Existing media inventory/original-byte verification, locks, empty-target checks, anchor-first insertion, recovery journal and atomic commit witness are unchanged. ZIP10 requires a ZIP10-capable reader, so an older APK is not a backup rollback method. Install-over uses the same permanent key/package and unchanged Room25.

## Complete portable ZIP v11 — weekly practice targets

Writer11/readers1–11. Manifest roomSchema26; records version11 appends required table/count weekly_practice_targets, including when empty. Positional row fields: weekStart (canonical ISO local Sunday date), targetMinutes (integer1–10,080). Reject malformed/noncanonical/non-Sunday dates, invalid types/bounds and duplicate week identities before mutation. Restore every row with its original week identity. No cached time, daily schedule or target inheritance.

Frozen ZIP1–10 contracts remain unchanged; older archives restore zero targets. JSON7 remains unchanged and excludes targets. Target-only installations count as nonempty for complete ZIP and legacy JSON restore, including the transaction recheck after preview. Existing media ownership, locks, original-byte inventory, synced journal, rollback, atomic witness and startup recovery are unchanged. Room25→26 adds only the target table; preserve schemas1–25. Build115 cannot read ZIP11/open Room26: retain a complete pre-update backup and install over the same permanent-key app; APK downgrade is not rollback.
