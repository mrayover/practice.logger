package com.mrayover.practicelogger

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable internal fun TimingModePicker(mode: String, enabled: Boolean = true, change: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (value in listOf("TIMED", "FREE")) FilterChip(selected = mode == value, onClick = { change(value) },
            label = { Text(if (value == "TIMED") "Timed" else "Free") }, enabled = enabled)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun ChordNotepad(vm: ChordDocumentViewModel, mediaId: String, section: MasterAudioMarker?, loop: LibraryAudioState) {
    LaunchedEffect(mediaId, section?.id) { vm.open(mediaId, section?.id) }
    var expanded by rememberSaveable { mutableStateOf(true) }
    val document = vm.document?.takeIf { it.mediaId == mediaId && it.sectionKey == section?.id.orEmpty() }
    Column(Modifier.fillMaxWidth().testTag("chord-notepad")) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { expanded = !expanded }, contentPadding = PaddingValues(horizontal = 2.dp)) {
                Text(if (expanded) "Chord Notepad −" else "Chord Notepad +")
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(section?.label ?: "Reference scratchpad", style = MaterialTheme.typography.labelSmall)
                Text(section?.let { "${audioTimestamp(it.startMs)}–${audioTimestamp(it.endMs ?: it.startMs)}" }
                    ?: "A ${audioTimestamp(loop.aMs)} · B ${audioTimestamp(loop.bMs)}", style = MaterialTheme.typography.labelSmall)
                if (section != null && (section.startMs != loop.aMs || section.endMs != loop.bMs))
                    Text("Loop adjusted", style = MaterialTheme.typography.labelSmall)
            }
        }
        if (expanded && document != null) key(document.id) {
            ChordDocumentEditor(document, vm::edit)
        }
        vm.message?.let { Text(it, color = MaterialTheme.colorScheme.error); TextButton(onClick = vm::retry) { Text("Retry") } }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun ChordDocumentEditor(document: ChordDocument, save: (ChordDocument) -> Unit) {
    val items = remember(document.items) { decodeChordItems(document.items) }
    var editIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var insertAt by rememberSaveable { mutableIntStateOf(items.size) }
    var entering by rememberSaveable { mutableStateOf(false) }
    var symbol by rememberSaveable { mutableStateOf("") }
    var menu by remember { mutableStateOf(false) }
    var meter by rememberSaveable { mutableStateOf(false) }
    fun write(next: List<ChordItem>) { if (next.size <= 2000) save(document.copy(items = encodeChordItems(next))) }
    fun enter(index: Int, edit: Boolean) {
        insertAt = index; editIndex = index.takeIf { edit }
        symbol = if (edit) items[index].text else ""; entering = true
    }
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Surface(border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape = MaterialTheme.shapes.extraSmall,
            modifier = Modifier.clickable { meter = true }.heightIn(min = 36.dp)) {
            Box(Modifier.padding(horizontal = 6.dp), contentAlignment = Alignment.Center) { Text("${document.numerator}/${document.denominator}", style = MaterialTheme.typography.labelMedium) }
        }
        items.forEachIndexed { index, item ->
            Box {
                Surface(border = if (item.kind == "BAR") null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = MaterialTheme.shapes.extraSmall, modifier = Modifier.heightIn(min = 36.dp).clickable { editIndex = index; menu = false }) {
                    Box(Modifier.padding(horizontal = if (item.kind == "BAR") 2.dp else 7.dp, vertical = 8.dp)) {
                        Text(if (item.kind == "BAR") "│" else item.text, style = MaterialTheme.typography.labelMedium)
                    }
                }
                DropdownMenu(expanded = editIndex == index && !entering, onDismissRequest = { editIndex = null }) {
                    if (item.kind == "CHORD") DropdownMenuItem(text = { Text("Edit chord") }, onClick = { enter(index, true) })
                    DropdownMenuItem(text = { Text("Insert before") }, onClick = { enter(index, false) })
                    DropdownMenuItem(text = { Text("Insert after") }, onClick = { enter(index + 1, false) })
                    DropdownMenuItem(text = { Text("Bar line before") }, onClick = { write(items.toMutableList().apply { add(index, ChordItem(kind = "BAR")) }); editIndex = null })
                    if (index > 0) DropdownMenuItem(text = { Text("Move left") }, onClick = {
                        write(items.toMutableList().apply { add(index - 1, removeAt(index)) }); editIndex = null
                    })
                    if (index < items.lastIndex) DropdownMenuItem(text = { Text("Move right") }, onClick = {
                        write(items.toMutableList().apply { add(index + 1, removeAt(index)) }); editIndex = null
                    })
                    DropdownMenuItem(text = { Text("Delete") }, onClick = { write(items.filterIndexed { i, _ -> i != index }); editIndex = null })
                }
            }
        }
        Box {
            OutlinedButton(onClick = { insertAt = items.size; menu = true }, contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.heightIn(min = 36.dp).testTag("chord-add")) { Text("+") }
            DropdownMenu(menu, { menu = false }) {
                DropdownMenuItem(text = { Text("Add Chord") }, onClick = { menu = false; enter(insertAt, false) })
                DropdownMenuItem(text = { Text("Next Measure") }, onClick = { write(items.toMutableList().apply { add(insertAt, ChordItem(kind = "BAR")) }); menu = false })
            }
        }
    }
    HorizontalDivider(Modifier.padding(vertical = 6.dp))
    TextField(document.notes, { if (it.length <= 32000) save(document.copy(notes = it)) }, placeholder = { Text("Add notes") },
        keyboardOptions = ProseKeyboardOptions, modifier = Modifier.fillMaxWidth().testTag("section-notes"),
        textStyle = MaterialTheme.typography.bodySmall, minLines = 1, maxLines = 8,
        colors = TextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surface, focusedContainerColor = MaterialTheme.colorScheme.surface))
    if (entering) AlertDialog(onDismissRequest = { entering = false; editIndex = null }, title = { Text(if (editIndex == null) "Add chord" else "Edit chord") },
        text = { OutlinedTextField(symbol, { if (it.length <= 160) symbol = it }, label = { Text("Chord symbol") }, singleLine = true, modifier = Modifier.testTag("chord-symbol")) },
        confirmButton = { TextButton(onClick = {
            val next = items.toMutableList(); val index = editIndex
            if (index == null) next.add(insertAt.coerceIn(0, next.size), ChordItem(kind = "CHORD", text = symbol))
            else next[index] = next[index].copy(text = symbol)
            write(next); entering = false; editIndex = null
        }, enabled = symbol.isNotBlank() && items.size < 2000) { Text("Save") } },
        dismissButton = { TextButton(onClick = { entering = false; editIndex = null }) { Text("Cancel") } })
    if (meter) {
        var numerator by rememberSaveable { mutableStateOf(document.numerator.toString()) }
        var denominator by rememberSaveable { mutableStateOf(document.denominator.toString()) }
        AlertDialog(onDismissRequest = { meter = false }, title = { Text("Time signature") }, text = { Column {
            FlowRow { for ((n, d) in listOf(2 to 4, 3 to 4, 4 to 4, 5 to 4, 6 to 8, 7 to 8)) TextButton(onClick = { numerator = "$n"; denominator = "$d" }) { Text("$n/$d") } }
            OutlinedTextField(numerator, { numerator = it }, label = { Text("Numerator") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(denominator, { denominator = it }, label = { Text("Denominator") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        } }, confirmButton = { TextButton(onClick = { save(document.copy(numerator = numerator.toInt(), denominator = denominator.toInt())); meter = false },
            enabled = numerator.toIntOrNull() in 1..99 && denominator.toIntOrNull() in 1..128) { Text("Apply") } },
            dismissButton = { TextButton(onClick = { meter = false }) { Text("Cancel") } })
    }
}
