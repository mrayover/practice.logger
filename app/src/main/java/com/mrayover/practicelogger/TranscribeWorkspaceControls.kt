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
    reference: LibraryAudioController, onReview: (Boolean) -> Unit) {
    val all by vm.takes.collectAsStateWithLifecycle()
    val links by vm.transcribeRecordings.collectAsStateWithLifecycle()
    var history by rememberSaveable { mutableStateOf(false) }
    var activityId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    // Keep the last completed activity accessible until another activity begins.
    LaunchedEffect(timer.activityId) { timer.activityId?.let { activityId = it } }
    val effectiveActivity = timer.activityId ?: activityId ?: all.firstNotNullOfOrNull { take ->
        links.find { it.takeId == take.id }?.activityId
    }
    val ids = links.filter { it.activityId == effectiveActivity }.map { it.takeId }.toSet()
    val takes = all.filter { it.id in ids }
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
                TakeReviewControls(vm, reference::pauseForOtherOutput, showWaveform = true)
            }
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(onClick = {
                    if (!vm.hasMicrophonePermission()) permission.launch(Manifest.permission.RECORD_AUDIO)
                    else timer.withRecordingActivity { id ->
                        activityId = id
                        vm.startCapture(null, alongsideReference = true, transcribeActivityId = id)
                    }
                }, enabled = vm.ready && !vm.busy && timer.ready && !timer.busy && !timer.finishing,
                    modifier = Modifier.testTag("transcribe-record-start")) { Text("Free Record") }
                val playing = selected != null && (vm.playingId == selected.id || vm.preparingId == selected.id)
                TextButton(onClick = {
                    if (playing) vm.stopPlayback() else selected?.let { reference.pauseForOtherOutput(); vm.play(it) }
                }, enabled = selected != null && !vm.busy, modifier = Modifier.testTag("transcribe-latest-take")) {
                    Text(if (playing) "Stop take" else "Latest take")
                }
                TextButton(onClick = { history = !history }, enabled = !vm.busy) {
                    Text(if (history) "Close takes" else "Takes (${takes.size})")
                }
            }
            if (history) Column(Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState())) {
                RecordingScrubber(selected, "transcribe", vm, !vm.busy)
                takes.forEach { take ->
                    TextButton(onClick = {
                        selectedId = take.id
                        vm.bindScrubber("transcribe", take.id)
                        reference.pauseForOtherOutput()
                        vm.play(take)
                    }, enabled = !vm.busy, modifier = Modifier.fillMaxWidth()) {
                        Text("${takeTitle(take)} · ${practiceTime(take.durationMs)}")
                    }
                }
                if (takes.isEmpty()) Text("No takes for this activity.", style = MaterialTheme.typography.bodySmall)
            }
        }
        vm.message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
}
