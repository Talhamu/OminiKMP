package com.fitfat.user.features.impact.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.fitfat.user.features.impact.model.Feeling
import com.fitfat.user.features.impact.viewmodel.ImpactDetailViewModel
import com.fitfat.user.ui.components.*
import com.fitfat.user.ui.theme.Omni
import omini.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

private val Feeling.label get() = when (this) {
    Feeling.Fine -> Res.string.feeling_fine
    Feeling.Headache -> Res.string.feeling_headache
    Feeling.Dizzy -> Res.string.feeling_dizzy
    Feeling.Nausea -> Res.string.feeling_nausea
    Feeling.Other -> Res.string.feeling_other
}

/** Draft reads are isolated here. Typing does not recompose the mesh or spike chart. */
@Composable
internal fun ImpactNotes(vm: ImpactDetailViewModel, wide: Boolean) {
    val note = vm.draft
    val custom = note.feeling == Feeling.Other
    val focusRequester = remember { FocusRequester() }
    val bringIntoView = remember { BringIntoViewRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var focusRequest by remember { mutableIntStateOf(0) }
    var focused by remember { mutableStateOf(false) }
    var fieldSize by remember { mutableStateOf(IntSize.Zero) }
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)

    // Focus only after an explicit chip tap, never when reopening a saved note.
    LaunchedEffect(focusRequest) {
        if (focusRequest > 0 && custom) {
            focusRequester.requestFocus()
            keyboard?.show()
        }
    }
    LaunchedEffect(focused, imeBottom, fieldSize) {
        if (focused && fieldSize != IntSize.Zero) {
            withFrameNanos { } // Let the inset/rotation layout place the field first.
            bringIntoView.bringIntoView()
        }
    }
    val labels = Feeling.entries.associateWith { stringResource(it.label) }
    Column(Modifier.fillMaxWidth().panel().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Label(stringResource(Res.string.notes), if (wide) 24 else 22, weight = FontWeight.Bold)
        if (custom) {
            OutlinedTextField(value = note.text, onValueChange = vm::edit,
                modifier = Modifier.fillMaxWidth().heightIn(min = 108.dp)
                    .bringIntoViewRequester(bringIntoView).focusRequester(focusRequester)
                    .onFocusChanged { focused = it.isFocused }.onSizeChanged { fieldSize = it },
                minLines = 3, maxLines = 6,
                label = { Text(stringResource(Res.string.other_feeling_label)) },
                placeholder = { Label(stringResource(Res.string.other_feeling_hint), 16, color = Omni.muted) },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); keyboard?.hide() }),
                textStyle = TextStyle(fontSize = 16.sp, color = androidx.compose.ui.graphics.Color.White),
                shape = RoundedCornerShape(14.dp), colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Omni.blue, unfocusedBorderColor = Omni.border, cursorColor = Omni.blue))
        } else {
            Box(Modifier.fillMaxWidth().heightIn(min = 108.dp).panel(14).padding(16.dp)) {
                Label(note.text.ifBlank { stringResource(Res.string.notes_hint) }, 16,
                    color = if (note.text.isBlank()) Omni.muted else androidx.compose.ui.graphics.Color.White)
            }
        }
        Label(stringResource(Res.string.feeling_prompt), 15, color = Omni.muted)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Feeling.entries.forEach { feeling ->
                val selected = note.feeling == feeling
                FilterChip(selected = selected,
                    onClick = {
                        val editOther = feeling == Feeling.Other && !selected
                        if (!editOther) { focusManager.clearFocus(); keyboard?.hide() }
                        vm.feel(feeling, labels.getValue(feeling), note.feeling?.let(labels::get))
                        if (editOther) focusRequest++
                    },
                    label = { Label(labels.getValue(feeling), 14,
                        weight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                    leadingIcon = if (selected) ({ Text("✓", color = androidx.compose.ui.graphics.Color.White) }) else null,
                    shape = RoundedCornerShape(50),
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected,
                        borderColor = Omni.muted, selectedBorderColor = Omni.blue, borderWidth = 1.dp),
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Omni.blue))
            }
        }
        HorizontalDivider(color = Omni.border)
        Row(Modifier.fillMaxWidth().toggleable(note.diagnosedByProfessional, role = Role.Checkbox,
            onValueChange = vm::diagnose).padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Checkbox(checked = note.diagnosedByProfessional, onCheckedChange = null,
                colors = CheckboxDefaults.colors(checkedColor = Omni.blue, uncheckedColor = Omni.muted))
            Column {
                Label(stringResource(Res.string.professional_diagnosis), 14)
                Label(stringResource(Res.string.athlete_reported), 13, color = Omni.muted)
            }
        }
    }
}

@Composable
internal fun ImpactSaveButton(vm: ImpactDetailViewModel, wide: Boolean) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (vm.saveFailed) Label(stringResource(Res.string.note_save_failed), 14, color = Omni.destructive)
        if (vm.saved) Label(stringResource(Res.string.note_saved), 14, color = Omni.muted)
        Button(onClick = { focusManager.clearFocus(); keyboard?.hide(); vm.save() }, enabled = vm.dirty && !vm.saving,
            modifier = (if (wide) Modifier.widthIn(max = 280.dp) else Modifier).fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Omni.blue,
                contentColor = androidx.compose.ui.graphics.Color.White,
                disabledContainerColor = Omni.blue.copy(alpha = .16f), disabledContentColor = Omni.muted.copy(alpha = .4f))) {
            Label(stringResource(if (vm.saving) Res.string.note_saving else Res.string.save_note), 18,
                color = if (vm.dirty && !vm.saving) androidx.compose.ui.graphics.Color.White else Omni.muted.copy(alpha = .4f),
                weight = FontWeight.Bold)
        }
    }
}
