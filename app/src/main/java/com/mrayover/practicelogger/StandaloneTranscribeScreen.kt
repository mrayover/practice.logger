package com.mrayover.practicelogger

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.*
import java.util.Locale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalContext
import android.app.Activity

@Composable
internal fun StandaloneTranscribeScreen(
    media: MediaLibraryViewModel, timer: TranscribeViewModel, goals: List<GoalBundle>, onBack: () -> Unit, blockHost: TranscribeBlockHost? = null
) {
    val chords: ChordDocumentViewModel = viewModel(key = "transcribe-chord-documents")
    val recorder: RecordingViewModel = viewModel(key = "transcribe-personal-recorder")
    val click: ToolsViewModel = viewModel(key = "transcribe-metronome")
    val audio: LibraryAudioViewModel = viewModel(key = "transcribe-reference-player")
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val activity = LocalContext.current as? Activity
    var reviewingTake by remember { mutableStateOf(false) }
    val audioState by rememberAudioDisplayState(audio.controller)
    LaunchedEffect(audioState.playing) { if (audioState.playing) recorder.stopPlayback() }
    DisposableEffect(lifecycle, recorder, click) {
        recorder.enterBlock(blockHost?.placement?.sourceBlockId)
        click.enter("metronome")
        val unbindClick = click.bindTranscribeOutput(audio.controller)
        val unbindRecorder = recorder.bindTranscribeOutput(audio.controller)
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) { recorder.setForeground(true); click.setForeground(true); audio.controller.setForeground(true) }
            if (event == Lifecycle.Event.ON_PAUSE) { recorder.setForeground(false); click.setForeground(false) }
        }
        lifecycle.addObserver(observer)
        val foreground = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        recorder.setForeground(foreground); click.setForeground(foreground); audio.controller.setForeground(foreground)
        onDispose {
            lifecycle.removeObserver(observer)
            unbindClick(); unbindRecorder()
            recorder.setForeground(false); click.setForeground(false)
            if (activity?.isChangingConfigurations != true) { recorder.leaveBlock(); click.leave() }
        }
    }
    val recordingBusy = recorder.recording || recorder.busy || recorder.reviewTake != null
    val assets by media.assets.collectAsStateWithLifecycle()
    var blockAudioId by rememberSaveable(blockHost?.placement?.id) { mutableStateOf<String?>(null) }
    val blockLinks = blockHost?.images?.links?.collectAsStateWithLifecycle()?.value.orEmpty()
    val selectedId = if (blockHost == null) timer.audioId else blockAudioId ?: blockLinks.filter { it.blockId == blockHost.placement.sourceBlockId && it.role == "AUDIO" }.minByOrNull { it.position }?.mediaId
    val markerFlow = remember(selectedId) { audio.markers.observe(selectedId.orEmpty()) }
    val markers by markerFlow.collectAsStateWithLifecycle(emptyList())
    val recording: @Composable () -> Unit = {
        TranscribeFreeRecord(timer, recorder, audio.controller, assets.find { it.id == selectedId }, markers.find { it.id == audio.selectedMarkerId }, blockHost) { reviewingTake = it }
    }

    var recordingReference by rememberSaveable { mutableStateOf(false) }
    val stopwatch: @Composable () -> Unit = { if (blockHost == null) TranscribeStopwatch(timer, goals, recordingBusy) else TranscribeBlockClock(blockHost, recordingBusy, chords::leave) }
    var confirmExit by rememberSaveable { mutableStateOf(false) }
    fun leave() {
        if (recordingBusy) return
        recorder.stopPlayback()
        chords.leave {
            if (blockHost == null) { timer.leaveWorkspace(); onBack() }
            else { blockHost.practice.pause(); confirmExit = true }
        }
    }
    var choosing by rememberSaveable { mutableStateOf(false) }
    val asset = assets.find { it.id == selectedId && it.category == "AUDIO" }
    if (asset != null) {
        key(asset.id) {
            LibraryAudioScreen(asset, ::leave, vm = audio,
                onChangeAudio = { if (!recordingBusy) choosing = true }, stopwatch = stopwatch,
                onRecordReference = { if (!recordingBusy) recordingReference = true },
                workspaceControls = { TranscribeMetronome(click) }, recordingControls = recording,
                hideReferenceWaveform = false, workspaceBusy = recordingBusy, chordVm = chords)
        }
    } else {
        BackHandler(onBack = ::leave)
        Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = ::leave, modifier = Modifier.heightIn(min = 48.dp)) { Text("Back to Practice Now") }
            PageHeading("Transcribe", style = MaterialTheme.typography.headlineLarge)
            if (selectedId != null) {
                Text(when {
                    media.readError -> "The Library could not load."
                    !media.ready -> "Loading audio…"
                    else -> "This recording is unavailable. Choose another audio file."
                })
            }
            ActionButton("Choose Audio", { if (!recordingBusy) choosing = true })
            TextButton(onClick = { recordingReference = true }, enabled = !recordingBusy) { Text("Record Reference") }
            stopwatch()
            TranscribeMetronome(click)
            EmbeddedReferencePiano(audio.controller, 84.dp, compact = true)
            recording()
        }
    }
    if (confirmExit && blockHost != null) AlertDialog(onDismissRequest = { confirmExit = false }, title = { Text("Leave practice?") }, text = { Text("Save this session for later?") }, confirmButton = { TextButton(onClick = { confirmExit = false; blockHost.practice.saveForLater(blockHost.bundle.session.id, blockHost.placement.id, blockHost.placement.note, preserveNote = true) }) { Text("Back to Main") } }, dismissButton = { TextButton(onClick = { confirmExit = false }) { Text("Continue") } })
    if (recordingReference) RecordReferenceDialog(null, null,
        onClose = { recordingReference = false }, onKept = { if (blockHost == null) timer.selectAudio(it) else { blockAudioId = it; blockHost.images.choose(blockHost.placement.sourceBlockId, MediaRole.AUDIO, it) }; recordingReference = false })
    if (choosing) LibraryMediaPicker(MediaRole.AUDIO, selectedId, onClose = { choosing = false },
        allowAudioImport = true, onChoose = { if (blockHost == null) timer.selectAudio(it) else { blockAudioId = it; blockHost.images.choose(blockHost.placement.sourceBlockId, MediaRole.AUDIO, it) }; choosing = false })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TranscribeStopwatch(timer: TranscribeViewModel, goals: List<GoalBundle>, recordingBusy: Boolean = false) {
    var chooseGoal by remember { mutableStateOf(false) }
    val goal = goals.find { it.goal.id == timer.goalId }?.goal
    val seconds = (if (timer.timingMode == "TIMED") (timer.configuredMs - timer.elapsedMs).coerceAtLeast(0) else timer.elapsedMs) / 1000
    val time = String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)
    Column(Modifier.fillMaxWidth()) {
        if (!timer.hasActivity) Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            TimingModePicker(timer.timingMode, !timer.busy) { timer.configure(it, (timer.configuredMs / 60000).toInt()) }
            if (timer.timingMode == "TIMED") {
                var minutes by rememberSaveable { mutableStateOf("5") }
                OutlinedTextField(minutes, { minutes = it; it.toIntOrNull()?.let { value -> timer.configure("TIMED", value) } }, label = { Text("Min") }, singleLine = true, modifier = Modifier.width(80.dp))
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(time, style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(androidx.compose.ui.Alignment.CenterVertically))
            if (!timer.running && !timer.finishing) {
                TextButton(onClick = timer::start, enabled = timer.ready && !timer.busy) {
                    Text(if (timer.hasActivity) "Resume" else "Start")
                }
            }
            if (timer.running) TextButton(onClick = timer::pause) { Text("Pause") }
            if (timer.hasActivity) {
                TextButton(onClick = timer::stop, enabled = !timer.busy && !recordingBusy) { Text("Stop & Save") }
            }
            Box {
                TextButton(onClick = { chooseGoal = true }, enabled = timer.ready && !timer.busy && !timer.finishing) {
                    Text(goal?.title?.let { "Goal · $it" } ?: "No Goal")
                }
                DropdownMenu(expanded = chooseGoal, onDismissRequest = { chooseGoal = false }) {
                    DropdownMenuItem(text = { Text("No Goal") }, onClick = { timer.selectGoal(null); chooseGoal = false })
                    activeGoals(goals).forEach { entry ->
                        DropdownMenuItem(text = { Text(entry.goal.title) },
                            onClick = { timer.selectGoal(entry.goal.id); chooseGoal = false })
                    }
                }
            }
        }
        timer.message?.let { Text(it, style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
        if (!timer.ready && !timer.busy) TextButton(onClick = timer::reload) { Text("Retry") }
    }
}
