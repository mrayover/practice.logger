package com.mrayover.practicelogger

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PracticeTransportModes(transcribing: Boolean, onRecordLoop: () -> Unit, onTranscribe: () -> Unit,
    onClose: (() -> Unit)? = null, modifier: Modifier = Modifier, enabled: Boolean = true) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedSelectionChip(!transcribing, onRecordLoop, enabled = enabled, modifier = Modifier.testTag("practice-mode-record"),
            label = { Text("Record Loop") })
        OutlinedSelectionChip(transcribing, onTranscribe, modifier = Modifier.testTag("practice-mode-transcribe"),
            label = { Text("Transcribe") })
        if (onClose != null) TextButton(onClick = onClose, enabled = enabled, modifier = Modifier.heightIn(min = 48.dp)) { Text("Close") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TranscribePanel(blockId: String, images: ImageReferenceViewModel, vm: LibraryAudioViewModel,
    audioBusy: Boolean, recordTake: @Composable () -> Unit,
    onRecordLoop: () -> Unit, onClose: () -> Unit, modifier: Modifier = Modifier, onBeforeRecording: () -> Unit) {
    val links by images.links.collectAsStateWithLifecycle()
    val assets by images.assets.collectAsStateWithLifecycle()
    val references = links.filter { it.blockId == blockId && it.role == MediaRole.AUDIO.name }.sortedBy { it.position }
    var selectedId by rememberSaveable(blockId) { mutableStateOf<String?>(null) }
    var keptId by rememberSaveable(blockId) { mutableStateOf<String?>(null) }
    val mediaId = selectedId ?: references.firstOrNull()?.mediaId
    val asset = assets.find { it.id == mediaId }
    val player = vm.controller
    val state by rememberAudioDisplayState(player)
    val canSwitch = !audioBusy && !vm.switching && !vm.sourceEditBusy && !vm.saving && !images.busy
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var recordingReference by rememberSaveable(blockId) { mutableStateOf(false) }
    var recordingPreviousId by rememberSaveable(blockId) { mutableStateOf<String?>(null) }
    var recordingPreviousOrder by rememberSaveable(blockId) { mutableStateOf(emptyList<String>()) }
    var choice by rememberSaveable(blockId) { mutableStateOf(false) }
    var picker by rememberSaveable(blockId) { mutableStateOf(false) }
    var pickerError by rememberSaveable(blockId) { mutableStateOf(false) }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) images.importLibrary(blockId, MediaRole.AUDIO, uri, append = true) { keptId = it }
    }
    DisposableEffect(lifecycle, player) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                player.setForeground(true)
                player.state.value.mediaId?.let { id ->
                    if (player.state.value.error == null) player.open(id)
                }
            }
            if (event == Lifecycle.Event.ON_PAUSE) {
                player.setForeground(false)
                vm.checkpoint()
            }
        }
        lifecycle.addObserver(observer)
        player.setForeground(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
        onDispose {
            lifecycle.removeObserver(observer)
            player.setForeground(false)
            vm.close()
        }
    }
    LaunchedEffect(blockId, asset?.id) {
        if (asset != null) vm.openBlock(blockId, asset.id, asset.durationMs ?: 1L) { selectedId = asset.id }
    }
    LaunchedEffect(keptId, assets) {
        val incoming = assets.find { it.id == keptId } ?: return@LaunchedEffect
        vm.openBlock(blockId, incoming.id, incoming.durationMs ?: 1L) { selectedId = incoming.id; keptId = null }
    }
    if (choice) AlertDialog(
        onDismissRequest = { choice = false },
        title = { Text("Add audio reference") },
        text = {
            Column {
                TextButton(onClick = { choice = false; picker = true }) { Text("Choose from Library") }
                TextButton(onClick = {
                    choice = false
                    try { importer.launch(libraryAudioMimeTypes) }
                    catch (_: Exception) { pickerError = true }
                }) { Text("Import New into Library") }
            }
        },
        confirmButton = { TextButton(onClick = { choice = false }) { Text("Cancel") } }
    )
    if (picker) LibraryMediaPicker(MediaRole.AUDIO, mediaId, onClose = { picker = false }, onChoose = {
        picker = false
        images.addAudio(blockId, it) { id -> keptId = id }
    })
    ConfirmBlockAudioChange(blockId, images)
    if (recordingReference) RecordReferenceDialog(blockId, recordingPreviousId,
        onClose = { recordingReference = false }, onKept = { keptId = it; recordingReference = false }, reviewedOrder = recordingPreviousOrder)
    val title: @Composable () -> Unit = {
        Column {
        ReferenceSourceSelector("Audio reference", references.map { reference ->
            reference.mediaId to (assets.find { it.id == reference.mediaId }?.title ?: "Unavailable audio")
        }, mediaId, canSwitch && !recordingReference) { id ->
            val incoming = assets.find { it.id == id }
            if (incoming != null) vm.openBlock(blockId, id, incoming.durationMs ?: 1L) { selectedId = id; keptId = null }
        }
        if (audioBusy) Text("Finish recording, review or Save before switching audio.", style = MaterialTheme.typography.bodySmall)
        if (selectedId != null && references.none { it.mediaId == selectedId })
            Text("The selected audio reference was removed. Choose an available reference.", color = MaterialTheme.colorScheme.error)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(asset?.title ?: if (mediaId == null) "No audio reference" else "Audio reference unavailable",
                Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleSmall)
            TextButton(onClick = { player.pause(); vm.checkpoint(); pickerError = false; choice = true },
                enabled = canSwitch, modifier = Modifier.heightIn(min = 48.dp).testTag("transcribe-choose-audio")) {
                Text(if (asset == null) "Choose Audio" else "Add Audio")
            }
        }
        }
    }
    val recordReference: @Composable () -> Unit = {
        TextButton(onClick = {
            vm.checkpointBefore {
            onBeforeRecording()
            recordingPreviousId = mediaId
            recordingPreviousOrder = links.filter { it.blockId == blockId && it.role == "AUDIO" }.map { "library:${it.mediaId}" }
            recordingReference = true
            }
        }, enabled = canSwitch) { Text("Record Reference") }
    }
    val messages: @Composable () -> Unit = {
        if (images.busy) Text("Saving reference…")
        vm.blockAudioError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        images.message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        if (pickerError) Text("File picker unavailable. Try choosing audio from Library.", color = MaterialTheme.colorScheme.error)
    }
    val modes: @Composable () -> Unit = { PracticeTransportModes(true, onRecordLoop, {}, onClose, enabled = !audioBusy) }
    if (asset == null) {
        PracticeScrollPanel(modifier, tag = "transcribe-panel") { modes(); title(); recordTake(); recordReference(); messages() }
        return
    }

    val duration = asset.durationMs ?: 1L
    val markerFlow = remember(blockId, asset.id) { vm.blockAudio.observe(blockId, asset.id) }
    val markers by markerFlow.collectAsStateWithLifecycle(BlockMarkerSet())
    var start by rememberSaveable(asset.id) { mutableDoubleStateOf(0.0) }
    var span by rememberSaveable(asset.id) { mutableDoubleStateOf(duration.toDouble()) }
    val timeline = AudioTimeline(duration, start, span)
    fun viewport(value: AudioTimeline) { start = value.startMs; span = value.spanMs }
    var rangeDialog by rememberSaveable(asset.id) { mutableStateOf(false) }
    var seekDialog by rememberSaveable(asset.id) { mutableStateOf(false) }
    var pianoExpanded by rememberSaveable(blockId) { mutableStateOf(false) }
    val ready = state.mediaId == asset.id && state.durationMs > 0 && !state.preparing && !vm.switching && references.any { it.mediaId == asset.id }

    val controls: @Composable () -> Unit = {
        AudioPlaybackControls(player, state, asset.id, enabled = ready)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { seekDialog = true }, enabled = ready, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("${audioTimestamp(state.positionMs)} / ${audioTimestamp(duration)}")
            }
            OutlinedSelectionChip(state.repeatRange, { player.repeatRange(!state.repeatRange) }, enabled = ready,
                modifier = Modifier.testTag("transcribe-repeat"), label = { Text("Repeat A–B") })
        }
        Text("A ${audioTimestamp(state.aMs)} · B ${audioTimestamp(state.bMs)}", style = MaterialTheme.typography.bodySmall)
    }
    val waveform: @Composable () -> Unit = {
        AudioWaveformView(vm.waveform, state, markers.visible.map { it.marker }, timeline, ::viewport, player::seek,
            { a, b -> player.range(a, b) })
    }
    val details: @Composable (Dp, Boolean, @Composable () -> Unit) -> Unit =
        { keyHeight, waveformInDetails, markerControls ->
            recordTake()
            recordReference()
            messages()
            if (state.preparing) Text("Preparing audio…")
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { player.open(asset.id) }) { Text("Retry playback") }
            }
            if (vm.waveform == null && vm.waveformError == null) Text("Analyzing waveform…", style = MaterialTheme.typography.bodySmall)
            vm.waveformError?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = vm::retryWaveform) { Text("Retry waveform") }
            }
            OutlinedSelectionChip(pianoExpanded, { pianoExpanded = !pianoExpanded },
                modifier = Modifier.testTag("transcribe-piano"), label = { Text("Piano") })
            if (pianoExpanded) EmbeddedReferencePiano(player, keyHeight)
            if (waveformInDetails) waveform()
            AudioZoomControls(timeline, state.positionMs, duration, ::viewport)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(onClick = { player.range(player.state.value.positionMs, state.bMs) }, enabled = ready && state.positionMs < state.bMs) { Text("Set A here") }
                OutlinedButton(onClick = { player.range(state.aMs, player.state.value.positionMs) }, enabled = ready && state.positionMs > state.aMs) { Text("Set B here") }
                OutlinedButton(onClick = { rangeDialog = true }, enabled = ready) { Text("Edit A–B") }
                OutlinedButton(onClick = player::playSelection, enabled = ready) { Text("Play phrase once") }
            }
            markerControls()
        }
    key(blockId, asset.id) {
        BlockMarkerControls(blockId, asset.id, duration, ready, markers, vm, jump = { marker ->
            player.repeatRange(false)
            marker.endMs?.let { player.range(marker.startMs, it) }
            player.seek(marker.startMs)
            vm.selectBlockMarker(marker.id)
            viewport(timeline.copy(startMs = (marker.startMs - timeline.spanMs / 4)
                .coerceIn(0.0, (duration - timeline.spanMs).coerceAtLeast(0.0))))
        }) { markerControls ->
            BoxWithConstraints(modifier.testTag("transcribe-panel")) {
                val keyHeight = (maxHeight - 8.dp).coerceIn(72.dp, 184.dp)
                if (maxWidth >= 560.dp && maxHeight < 370.dp) {
                    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PracticeScrollPanel(Modifier.weight(1f).fillMaxHeight(), tag = "transcribe-controls") {
                            modes(); title(); controls()
                        }
                        PracticeScrollPanel(Modifier.weight(1f).fillMaxHeight(), tag = "transcribe-details") {
                            waveform(); details(keyHeight, false, markerControls)
                        }
                    }
                } else if (maxHeight >= 370.dp && maxWidth >= 350.dp && LocalDensity.current.fontScale < 1.4f) {
                    Column(Modifier.fillMaxSize()) {
                        modes(); title(); controls()
                        if (!pianoExpanded) waveform()
                        PracticeScrollPanel(Modifier.weight(1f).fillMaxWidth(), tag = "transcribe-details") {
                            details(136.dp, pianoExpanded, markerControls)
                        }
                    }
                } else {
                    PracticeScrollPanel(Modifier.fillMaxSize(), tag = "transcribe-details") {
                        modes(); title(); controls(); waveform(); details(keyHeight, false, markerControls)
                    }
                }
            }
        }
    }
    if (rangeDialog) AudioRangeDialog(state, { rangeDialog = false }) { a, b -> player.range(a, b); rangeDialog = false }
    if (seekDialog) AudioSeekDialog(state.positionMs, duration, { seekDialog = false }) { player.seek(it); seekDialog = false }
}

@Composable
internal fun EmbeddedReferencePiano(player: LibraryAudioController, keyHeight: Dp, compact: Boolean = false) {
    val context = LocalContext.current
    var reset by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    val engine = remember(context, player) { PianoAudioEngine(context, player) { error = it; reset++ } }
    DisposableEffect(engine) { onDispose { engine.close() } }
    PianoKeyboard({ token, note -> engine.noteOn(token, note); Unit }, engine::noteOff, engine::stopAll, resetToken = reset, keyHeight = keyHeight, compact = compact)
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}
