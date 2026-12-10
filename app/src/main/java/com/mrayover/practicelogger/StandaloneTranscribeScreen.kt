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
                hideReferenceWaveform = false, workspaceBusy = recordingBusy, chordVm = chords, blockId = blockHost?.placement?.sourceBlockId)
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
    if (confirmExit && blockHost != null) AlertDialog(onDismissRequest = { confirmExit = false; blockHost.onNavigationCancelled() }, title = { Text("Leave practice?") }, text = { Text("Save this session for later?") }, confirmButton = { TextButton(onClick = { confirmExit = false; blockHost.practice.saveForLater(blockHost.bundle.session.id, blockHost.placement.id, blockHost.placement.note, preserveNote = true) }) { Text("Back to Main") } }, dismissButton = { TextButton(onClick = { confirmExit = false; blockHost.onNavigationCancelled() }) { Text("Continue") } })
    if (recordingReference) RecordReferenceDialog(null, null,
        onClose = { recordingReference = false }, onKept = { if (blockHost == null) timer.selectAudio(it) else { blockHost.images.addAudio(blockHost.placement.sourceBlockId, it) { added -> blockAudioId = added } }; recordingReference = false })
    if (choosing) LibraryMediaPicker(MediaRole.AUDIO, selectedId, onClose = { choosing = false },
        allowAudioImport = true, onChoose = { if (blockHost == null) timer.selectAudio(it) else { blockHost.images.addAudio(blockHost.placement.sourceBlockId, it) { added -> blockAudioId = added } }; choosing = false })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TranscribeStopwatch(timer: TranscribeViewModel, goals: List<GoalBundle>, recordingBusy: Boolean = false) {
    var chooseGoal by remember { mutableStateOf(false) }
    val goal = goals.find { it.goal.id == timer.goalId }?.goal
    val display = if (timer.timingMode == "TIMED") kotlin.math.abs(timer.configuredMs - timer.elapsedMs) else timer.elapsedMs
    val seconds = display / 1000
    val time = (if (timer.timeReached) "+" else "") + String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)
    var timingSettings by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalArrangement = Arrangement.Center) {
            TextButton(onClick = { timingSettings = true }, enabled = !timer.hasActivity && !timer.busy,
                contentPadding = PaddingValues(horizontal = 2.dp)) { Text(time, style = MaterialTheme.typography.titleMedium) }
            if (!timer.finishing) TextButton(onClick = { if (timer.running) timer.pause() else timer.start() }, enabled = timer.ready && !timer.busy,
                contentPadding = PaddingValues(horizontal = 5.dp)) {
                Text(if (timer.running) "Pause" else if (timer.timeReached) "Continue" else "Start")
            }
            Box {
                TextButton(onClick = { chooseGoal = true }, enabled = timer.ready && !timer.busy && !timer.finishing,
                    contentPadding = PaddingValues(horizontal = 4.dp), modifier = Modifier.widthIn(max = 120.dp)) {
                    Text(goal?.title ?: "No Goal", maxLines = 1)
                }
                DropdownMenu(chooseGoal, { chooseGoal = false }) {
                    DropdownMenuItem(text = { Text("No Goal") }, onClick = { timer.selectGoal(null); chooseGoal = false })
                    activeGoals(goals).forEach { entry ->
                        DropdownMenuItem(text = { Text(entry.goal.title) }, onClick = { timer.selectGoal(entry.goal.id); chooseGoal = false })
                    }
                }
            }
            if (timer.hasActivity) TextButton(onClick = timer::stop, enabled = !timer.busy && !recordingBusy,
                contentPadding = PaddingValues(horizontal = 4.dp)) { Text("Finish") }
            else TextButton(onClick = { timingSettings = true }, contentPadding = PaddingValues(horizontal = 2.dp)) { Text(if (timer.timingMode == "FREE") "Free" else "Timed") }
        }
        timer.message?.let { Text(it, style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
        if (!timer.ready && !timer.busy) TextButton(onClick = timer::reload) { Text("Retry") }
    }
    if (timingSettings) {
        var mode by rememberSaveable { mutableStateOf(timer.timingMode) }
        var minutes by rememberSaveable { mutableStateOf((timer.configuredMs / 60000).toString()) }
        AlertDialog(onDismissRequest = { timingSettings = false }, title = { Text("Practice timing") }, text = { Column {
            TimingModePicker(mode) { mode = it }
            if (mode == "TIMED") OutlinedTextField(minutes, { minutes = it }, label = { Text("Minutes") }, singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
        } }, confirmButton = { TextButton(onClick = { timer.configure(mode, minutes.toIntOrNull() ?: 5); timingSettings = false },
            enabled = mode == "FREE" || minutes.toIntOrNull() in 1..1440) { Text("Apply") } },
            dismissButton = { TextButton(onClick = { timingSettings = false }) { Text("Cancel") } })
    }
}