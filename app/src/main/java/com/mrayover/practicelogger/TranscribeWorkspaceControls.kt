package com.mrayover.practicelogger

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable internal fun TranscribeMetronome(vm: ToolsViewModel) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().testTag("transcribe-metronome")) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = vm::toggleClick,
                colors = metronomeButtonColors(vm.metronomePulse, vm.clicking, outlined = true),
                modifier = Modifier.metronomeBeat(vm.metronomePulse, vm.clicking, "transcribe-click")) {
                Text(if (vm.clicking) "Stop click" else "Start click")
            }
            Text("${vm.bpm} BPM", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
            TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Collapse" else "Expand") }
        }
        if (expanded) Column(Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState())) {
            MetronomeOptions(vm.metronomeConfig, vm.metronomePulse, vm.bpm,
                vm::configureMetronome, vm::applyMetronomeBpm, compact = true)
        }
        vm.message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
}

/** Recording ownership is independent of the reference player and the practice clock. */
@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun TranscribeFreeRecord(timer: TranscribeViewModel, vm: RecordingViewModel,
    reference: LibraryAudioController, asset: MediaAsset? = null, section: MasterAudioMarker? = null, blockHost: TranscribeBlockHost? = null, onReview: (Boolean) -> Unit) {
    val all by vm.takes.collectAsStateWithLifecycle()
    val links by vm.transcribeRecordings.collectAsStateWithLifecycle()
    val contexts by vm.transcribeContexts.collectAsStateWithLifecycle()
    fun snapshot(): String = org.json.JSONObject().apply {
        val state = reference.state.value
        put("referenceId", asset?.id ?: org.json.JSONObject.NULL); put("referenceTitle", asset?.title ?: "")
        put("sectionId", section?.id ?: org.json.JSONObject.NULL); put("sectionName", section?.label ?: "")
        put("aMs", state.aMs); put("bMs", state.bMs); put("looping", state.repeatRange); put("repeatFile", state.repeatFile)
        put("speedPercent", state.speedPercent); put("recordedAt", System.currentTimeMillis())
        put("blockId", blockHost?.placement?.sourceBlockId ?: org.json.JSONObject.NULL)
        put("sessionId", blockHost?.bundle?.session?.id ?: org.json.JSONObject.NULL)
        put("placementId", blockHost?.placement?.id ?: org.json.JSONObject.NULL)
    }.toString()
    var history by rememberSaveable { mutableStateOf(false) }
    var activityId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    // Keep the last completed activity accessible until another activity begins.
    LaunchedEffect(timer.activityId) { timer.activityId?.let { activityId = it } }
    val effectiveActivity = timer.activityId ?: activityId ?: all.firstNotNullOfOrNull { take ->
        links.find { it.takeId == take.id }?.activityId
    }
    val ids = links.filter { it.activityId == effectiveActivity }.map { it.takeId }.toSet()
    SideEffect { vm.transcribeContextProvider = ::snapshot }
    DisposableEffect(vm) { onDispose { vm.transcribeContextProvider = null } }
    val contextIds = contexts.filter { runCatching { org.json.JSONObject(it.snapshot).optString("referenceId") == asset?.id }.getOrDefault(false) }.map { it.takeId }.toSet()
    val takes = all.filter { if (blockHost != null) it.blockId == blockHost.placement.sourceBlockId else it.id in contextIds || it.id in ids }
    val selected = takes.find { it.id == selectedId } ?: takes.firstOrNull()
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission(), vm::permissionResult)
    val reviewing = vm.reviewTake != null || history
    LaunchedEffect(reviewing) { onReview(reviewing) }
    DisposableEffect(vm, selected?.id) {
        vm.bindScrubber("transcribe", selected?.id)
        onDispose { vm.unbindScrubber("transcribe", selected?.id) }
    }
    Column(Modifier.fillMaxWidth().testTag("transcribe-free-record")) {
        if (vm.recording) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Recording · ${practiceTime(vm.elapsedMs)}", Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge)
                Button(onClick = { vm.finishCapture() }, enabled = !vm.busy,
                    modifier = Modifier.testTag("transcribe-record-stop")) { Text("Stop") }
            }
        } else if (vm.reviewTake != null) {
            Column(Modifier.heightIn(max = 240.dp).verticalScroll(rememberScrollState())) {
                vm.reviewTranscribeContext?.let { Text(transcribeContextLabel(it), style = MaterialTheme.typography.bodySmall) }
                TakeReviewControls(vm, reference::pause, showWaveform = false)
            }
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(onClick = {
                    if (!vm.hasMicrophonePermission()) permission.launch(Manifest.permission.RECORD_AUDIO)
                    else if (blockHost != null) vm.startCapture(blockHost.placement.sourceBlockId, alongsideReference = true, transcribeContext = snapshot()) else timer.withRecordingActivity { id ->
                        activityId = id
                        vm.startCapture(null, alongsideReference = true, transcribeActivityId = id, transcribeContext = snapshot())
                    }
                }, enabled = vm.ready && !vm.busy && (blockHost != null || timer.ready && !timer.busy && !timer.finishing),
                    modifier = Modifier.testTag("transcribe-record-start")) { Text("Free Record") }
                val playing = selected != null && (vm.playingId == selected.id || vm.preparingId == selected.id)
                TextButton(onClick = {
                    if (playing) vm.stopPlayback() else selected?.let { reference.pause(); vm.play(it) }
                }, enabled = selected != null && !vm.busy, modifier = Modifier.testTag("transcribe-latest-take")) {
                    Text(if (playing) "Stop take" else "Latest take")
                }
                TextButton(onClick = { history = !history }, enabled = !vm.busy) {
                    Text(if (history) "Close takes" else "Takes (${takes.size})")
                }
            }
            if (history) Column(Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState())) {
                RecordingScrubber(selected, "transcribe", vm, !vm.busy, bindSelection = false)
                takes.forEach { take ->
                    TextButton(onClick = {
                        selectedId = take.id
                        vm.bindScrubber("transcribe", take.id)
                        reference.pause()
                        vm.play(take)
                    }, enabled = !vm.busy, modifier = Modifier.fillMaxWidth()) {
                        Text("${contexts.find { it.takeId == take.id }?.let { transcribeContextLabel(it.snapshot) } ?: takeTitle(take)} · ${practiceTime(take.durationMs)}")
                    }
                }
                if (takes.isEmpty()) Text("No takes for this activity.", style = MaterialTheme.typography.bodySmall)
            }
        }
        vm.message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
}

internal fun transcribeContextLabel(snapshot: String): String = runCatching {
    val value = org.json.JSONObject(snapshot)
    listOf(value.optString("referenceTitle"), value.optString("sectionName"),
        "${audioTimestamp(value.getLong("aMs"))}–${audioTimestamp(value.getLong("bMs"))}",
        "${value.getInt("speedPercent")}%", if (value.getBoolean("looping")) "Loop" else "No loop",
        java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT).format(java.util.Date(value.getLong("recordedAt"))))
        .filter { it.isNotBlank() }.joinToString(" · ")
}.getOrDefault("Recording context unavailable")

internal fun validateTranscribeContext(snapshot: String) {
    require(snapshot.length <= 8000)
    val context = org.json.JSONObject(snapshot)
    require(context.getLong("aMs") >= 0 && context.getLong("bMs") >= context.getLong("aMs"))
    require(context.getInt("speedPercent") in 50..100 && context.getLong("recordedAt") >= 0)
    context.getBoolean("looping"); context.getBoolean("repeatFile")
    require(context.getString("referenceTitle").length <= 1000 && context.getString("sectionName").length <= 1000)
}
