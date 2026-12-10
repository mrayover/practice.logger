package com.mrayover.practicelogger

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

internal data class TranscribeBlockHost(val bundle: SessionBundle, val practice: PracticeViewModel,
    val images: ImageReferenceViewModel, val goalName: String?, val onHome: () -> Unit, val onNavigationCancelled: () -> Unit) {
    val placement get() = checkNotNull(bundle.current)
}

@Composable internal fun TranscribeBlockWorkspace(host: TranscribeBlockHost) {
    val media: MediaLibraryViewModel = viewModel()
    val timer: TranscribeViewModel = viewModel()
    val p = host.placement
    DisposableEffect(p.id) {
        host.practice.enterFocusedPlacement(p)
        onDispose { host.practice.leaveFocusedPlacement() }
    }
    StandaloneTranscribeScreen(media, timer, emptyList(), host.onHome, host)
}

@Composable internal fun TranscribeBlockClock(host: TranscribeBlockHost, busy: Boolean, saveNotes: (() -> Unit) -> Unit) {
    val p = host.placement; val vm = host.practice
    var leaving by remember { mutableStateOf(false) }
    val reached = p.timingMode != "FREE" && !p.overtimeAccepted && p.activeMs >= p.configuredMs
    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Text(if (p.timingMode == "FREE") practiceTime(p.activeMs) else if (p.overtimeAccepted)
            "+${practiceTime(p.activeMs - p.configuredMs)}" else practiceTime(p.configuredMs - p.activeMs, roundUp = true),
            style = MaterialTheme.typography.titleMedium)
        TextButton(onClick = { if (vm.running) vm.pause() else vm.resume(overtime = reached) }, enabled = !vm.busy) {
            Text(if (vm.running) "Pause" else if (reached) "Continue" else "Start")
        }
        Text(host.goalName ?: LocalGoalIndicators.current.block(p.sourceBlockId)?.goal?.title ?: "No Goal", Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, maxLines = 1)
        var actions by remember { mutableStateOf(false) }
        Box {
            TextButton(onClick = { actions = true }, enabled = !busy && !vm.busy) { Text("Finish") }
            DropdownMenu(actions, { actions = false }) {
                for ((label, outcome) in listOf("Complete Block" to "COMPLETED", "Skip Block" to "SKIPPED"))
                    DropdownMenuItem(text = { Text(label) }, onClick = { actions = false; saveNotes { vm.finish(outcome, p.note, preserveNote = true) } })
            }
        }
    }
    if (reached) Text("Time reached. Continue or finish.", style = MaterialTheme.typography.bodySmall)
}
