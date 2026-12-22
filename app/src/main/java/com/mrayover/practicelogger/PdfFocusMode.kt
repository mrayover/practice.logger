package com.mrayover.practicelogger

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

@Composable internal fun PdfIcon(icon: Int, label: String, enabled: Boolean = true, action: () -> Unit) {
    IconButton(onClick = action, enabled = enabled, modifier = Modifier.size(48.dp)) {
        Icon(painterResource(icon), contentDescription = label)
    }
}

/** Presentation only. The caller retains session, audio and persistence ownership. */
@Composable internal fun PdfReferenceSurface(
    identity: String, workspace: OverlayWorkspace, shapes: List<PracticeOverlay>,
    load: suspend (Int) -> ReferencePage, normalHeight: Dp, fitHeight: Boolean, active: Boolean,
    focusControls: (@Composable () -> Unit)? = null, pdf: Boolean = true
) {
    var focus by rememberSaveable(identity) { mutableStateOf(false) }
    var page by rememberSaveable(identity) { mutableIntStateOf(0) }
    var reset by rememberSaveable(identity) { mutableIntStateOf(0) }
    var retry by remember(identity) { mutableIntStateOf(0) }
    val pageStates = rememberSaveableStateHolder()
    // Updated captures keep the movable renderer current without replacing its composition.
    val currentShapes by rememberUpdatedState(shapes)
    val currentControls by rememberUpdatedState(focusControls)
    val currentLoad by rememberUpdatedState(load)
    val currentActive by rememberUpdatedState(active)
    val currentHeight by rememberUpdatedState(normalHeight)
    val currentPdf by rememberUpdatedState(pdf)
    val body = remember(identity, workspace) { movableContentOf<Boolean> { full ->
        val kind = if (currentPdf) "PDF" else "image"
        BoxWithConstraints(Modifier.fillMaxWidth().then(if (full) Modifier.fillMaxHeight() else Modifier.height(currentHeight))) {
            val height = maxHeight
            Column(Modifier.fillMaxSize().testTag(if (currentPdf) { if (full) "pdf-focus" else "pdf-standard" } else { if (full) "image-focus" else "image-standard" })) {
                key(page, retry) {
                    var loaded by remember { mutableStateOf<ReferencePage?>(null) }
                    var failed by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        val owner = coroutineContext
                        withContext(NonCancellable) {
                            try {
                                val result = currentLoad(page)
                                if (owner.isActive) loaded = result else result.bitmap.recycle()
                            } catch (_: Exception) { if (owner.isActive) failed = true }
                        }
                    }
                    val result = loaded
                    val pageShapes = currentShapes.filter { it.page == page }
                    Column(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            PdfIcon(if (full) R.drawable.ic_pdf_exit else R.drawable.ic_pdf_expand,
                                if (full) "Exit $kind Focus Mode" else "Open $kind Focus Mode", !workspace.busy) { focus = !full }
                            if (currentPdf) PdfIcon(R.drawable.ic_pdf_previous, "Previous page", page > 0 && !workspace.busy) {
                                workspace.select(null); workspace.peek(false); page--
                            }
                            Text(if (!currentPdf) "Image" else if (full) "${page + 1}/${result?.pageCount ?: "…"}" else "Page ${page + 1} of ${result?.pageCount ?: "…"}", Modifier.weight(1f),
                                style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            if (currentPdf) PdfIcon(R.drawable.ic_pdf_next, "Next page", result != null && page + 1 < result.pageCount && !workspace.busy) {
                                workspace.select(null); workspace.peek(false); page++
                            }
                            PdfIcon(R.drawable.ic_pdf_reset, "Reset $kind zoom") { reset++ }
                            PdfIcon(R.drawable.ic_pdf_edit, if (workspace.editing) "View $kind" else "Annotate $kind",
                                currentActive && !workspace.busy) {
                                if (workspace.editing) workspace.endEdit()
                                else { workspace.visible = true; workspace.editing = true }
                            }
                        }
                        if (result != null && workspace.editing) {
                            Column(Modifier.fillMaxWidth().heightIn(max = (height * .4f - 48.dp).coerceAtLeast(48.dp))
                                .verticalScroll(rememberScrollState())) {
                                OverlayToolbar(workspace, currentShapes, pageShapes, result.pageCount, currentActive, compact = true)
                            }
                        } else workspace.message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    }
                    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                        when {
                            failed -> Column { Text("Reference is missing or unreadable."); TextButton(onClick = { retry++ }) { Text("Retry reference") } }
                            result == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                            else -> pageStates.SaveableStateProvider(page) {
                                ZoomableReference(result.bitmap, 0.dp, currentPdf, maxHeight, true,
                                    resetKey = reset, overlayEditing = currentActive && workspace.editing) { transform ->
                                    OverlayLayer(workspace, transform, pageShapes, page, result.pageCount, currentActive)
                                }
                            }
                        }
                    }
                }
                if (full) currentControls?.invoke()
            }
        }
    } }
    if (focus) {
        // A Dialog window covers app navigation without replacing the practice composition.
        Dialog(onDismissRequest = { if (!workspace.busy) focus = false }, properties = DialogProperties(
            usePlatformDefaultWidth = false, decorFitsSystemWindows = false,
            dismissOnClickOutside = false
        )) {
            Surface(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) { body(true) }
            }
        }
    } else body(false)
}

@Composable internal fun PdfFocusMetronome(vm: PracticeViewModel, blocked: Boolean) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Surface(color = if (vm.clicking && vm.metronomePulse.lit) MaterialTheme.colorScheme.primaryContainer else PracticeTheme.colors.transportSurface) {
        Column(Modifier.fillMaxWidth()) {
            Row(Modifier.align(Alignment.End), verticalAlignment = Alignment.CenterVertically) {
                PdfIcon(if (vm.clicking) R.drawable.ic_pdf_stop else R.drawable.ic_pdf_play,
                    if (vm.clicking) "Stop click" else "Start click", !vm.busy && (!blocked || vm.clicking)) {
                    if (vm.clicking) vm.stopClick() else vm.startClick()
                }
                Text("${vm.workingBpm} BPM", style = MaterialTheme.typography.labelMedium)
                PdfIcon(R.drawable.ic_expand_more, if (expanded) "Collapse metronome" else "Expand metronome") { expanded = !expanded }
            }
            if (expanded) BoxWithConstraints(Modifier.heightIn(max = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp * .35f).coerceAtMost(230.dp)).fillMaxWidth()) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
                    MetronomeOptions(vm.metronomeConfig, vm.metronomePulse, vm.workingBpm,
                        vm::configureMetronome, vm::changeWorkingBpm, enabled = !vm.busy && !blocked, compact = true)
                }
            }
            vm.clickError?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

@Composable internal fun PdfPracticeControls(vm: PracticeViewModel, recordings: RecordingViewModel) {
    // Retain the existing capture/review escape hatch; no new audio owner or transport.
    if (recordings.recording || recordings.reviewTake != null) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (recordings.recording) "Recording · ${practiceTime(recordings.elapsedMs)}" else "Take · Not saved",
                Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
            if (recordings.recording) TextButton(onClick = { recordings.finishCapture() },
                enabled = recordings.ready && !recordings.busy) { Text(if (recordings.phrasing) "Cancel phrase" else "Stop") }
            else TextButton(onClick = recordings::saveReview, enabled = !recordings.busy) { Text("Save") }
        }
    }
    PdfFocusMetronome(vm, recordings.recording || recordings.busy)
}
