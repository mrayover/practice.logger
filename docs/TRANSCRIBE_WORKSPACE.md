# Transcribe integration and Chord Notepad foundation

December 10 owner assignment. Actual compilation, smoke results, source and signed delivery belong in [CURRENT_STATE.md](../CURRENT_STATE.md).

## Shared workspace

Standalone and Transcribe Blocks use the same dedicated workspace: centered Back/Transcribe header; compact practice timer/Start-Pause/Goal row; reference title/Change and compact interactive waveform; loop/zoom; collapsible Chord Notepad; expandable markers/sections; compact shared metronome; reference Play/Stop/−5%/speed/+5% and position/A-B readouts. The existing Reference Piano engine and octave/range control are pinned above Free Record/Latest Take/Takes. Upper content scrolls independently; text entry may yield to Android's keyboard. The recording footer has no waveform, including temporary review. Existing capture focus, Keep/Discard/Preview/re-record and foreground safeguards remain.

Tap the standalone timer (or Free/Timed label) before starting to choose timing and duration. Explicit Start acquires the existing timing lease; Pause checkpoints actual foreground time; Finish saves the existing activity. Timed practice stops at zero and requires explicit Continue for overtime. Opening or playing reference audio accrues no practice time. Recording without a running practice timer creates only a zero-time activity context.

## Musical document

A shared, screen-independent Room entity stores stable document identity, meter, ordered CHORD/BAR items and notes. Chord text is unrestricted notation and is retained verbatim. Compact content-width cells wrap without creating measures. The trailing + menu offers Add Chord and Next Measure; Next Measure inserts a thin separator, never a measure card or forced line break. Tap an item to edit/delete, insert before/after, add a separator or move it left/right. Meter offers common choices and custom positive values. Notes sit below a subtle divider and autosave in place.

Each saved master section owns one document by reference ID and stable section ID. Creating a section initializes an empty document in the existing marker transaction; older sections initialize on selection. Renaming or boundary edits preserve it. The reference scratchpad is separate from all saved sections. Temporary A/B changes do not mint documents or copy/replace notes. A selected section shows its saved range, with Loop adjusted when playback boundaries differ. Reference scratchpad remains directly selectable under markers/sections.

The activity-owned document view model serializes saves across section changes. Pending edits survive panel collapse/navigation attempts and failed writes in process; errors expose Retry and prevent deliberate exit until the save succeeds. No debounced draft is silently discarded. Section/original deletion explicitly includes charts and notes in confirmation and transaction.

## Recordings and Blocks

Recording context is captured at capture start, travels with temporary review and commits atomically with explicit Save. It contains reference/section IDs and titles, actual A/B boundaries, loop flags, speed, timestamp and optional Block/session/placement IDs. Review/history shows concise context. Historical values do not change when sections or references change. Existing playback has no separate pitch control. Reference sound is not mixed into personal microphone takes.

Block editing adds Practice/Transcribe and Timed/Free choices while retaining existing fields and references. Existing data migrates to Practice/Timed. New placement snapshots retain the selected type and mode, including Routine/Goal launches. Transcribe Blocks pass Ready/Prep, reuse PracticeViewModel and the existing placement clock, and complete through existing reflection/history/earned Block transactions; they never start a standalone clock. Free practice counts upward beyond the configured planning estimate. Weekly planned minutes remain based on that estimate; actual time remains committed active time. Back and banner navigation protect capture/review and save the session for later through the existing practice flow. New reference selection appends through existing Library associations to retain earlier references and settings.

## Recovery and scope

Room 33 / complete ZIP 18 / data-only JSON 8 preserve compatible older readers. See [backup format](../BACKUP_FORMAT.md). PDF Focus and ordinary compact Block recording are preserved. Chord parsing, voicings, harmonic rhythm, analysis, chart playback, MIDI/Composer generation, standalone Notepad navigation, multitrack and automatic alignment are deferred. This assignment authorizes one focused smoke pass, not regression or a device matrix.