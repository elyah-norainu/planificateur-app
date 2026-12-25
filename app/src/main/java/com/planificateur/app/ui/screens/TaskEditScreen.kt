@file:OptIn(ExperimentalMaterial3Api::class)

package com.planificateur.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planificateur.app.data.Priority
import com.planificateur.app.data.Status
import com.planificateur.app.ui.AppTopBar
import com.planificateur.app.ui.ConfirmDialog
import com.planificateur.app.ui.DatePickerDialogCompat
import com.planificateur.app.ui.FieldButton
import com.planificateur.app.ui.short
import com.planificateur.app.ui.AppCard
import com.planificateur.app.ui.FieldShape
import com.planificateur.app.ui.GlowButton
import com.planificateur.app.ui.glassFieldColors
import com.planificateur.app.ui.glassSegmentColors
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Box
import com.planificateur.app.ui.viewmodel.TaskEditViewModel
import java.time.LocalDate

private enum class PickTarget { DUE, PLANNED }

@Composable
fun TaskEditScreen(onClose: () -> Unit, vm: TaskEditViewModel = hiltViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val f = s.form
    val cs = MaterialTheme.colorScheme
    var picker by remember { mutableStateOf<PickTarget?>(null) }
    var subjectMenu by remember { mutableStateOf(false) }

    LaunchedEffect(s.closed) { if (s.closed) onClose() }

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = Color.Transparent,
        contentColor = cs.onBackground,
        topBar = {
            AppTopBar(
                title = if (s.isEdit) "Modifier la tâche" else "Nouvelle tâche",
                onBack = onClose,
                actions = {
                    if (s.isEdit) IconButton(onClick = vm::askDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Supprimer la tâche")
                    }
                }
            )
        },
        bottomBar = {
            Column(Modifier.navigationBarsPadding().padding(16.dp)) {
                f.saveError?.let {
                    Text(it, color = cs.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 8.dp))
                }
                GlowButton("Enregistrer", onClick = vm::save, modifier = Modifier.fillMaxWidth())
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp)) {
        AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = f.title, onValueChange = vm::onTitle,
                label = { Text("Titre") }, singleLine = true,
                isError = f.titleError != null,
                supportingText = { f.titleError?.let { Text(it) } },
                shape = FieldShape, colors = glassFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Column {
                FieldButton(
                    label = "Matière",
                    value = s.subjects.firstOrNull { it.id == f.subjectId }?.name ?: "Choisir une matière",
                    error = f.subjectError ?: if (s.subjects.isEmpty()) "Créez d'abord une matière dans l'onglet Matières" else null
                ) { subjectMenu = true }
                DropdownMenu(expanded = subjectMenu, onDismissRequest = { subjectMenu = false }) {
                    s.subjects.forEach { sub ->
                        DropdownMenuItem(text = { Text(sub.name) }, onClick = { subjectMenu = false; vm.onSubject(sub.id) })
                    }
                }
            }

            OutlinedTextField(
                value = f.description, onValueChange = vm::onDescription,
                label = { Text("Description (facultatif)") }, minLines = 3,
                shape = FieldShape, colors = glassFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FieldButton("Échéance", f.dueDate.short(), Modifier.weight(1f)) { picker = PickTarget.DUE }
                FieldButton("Jour planifié", f.plannedDate?.short() ?: "Non planifiée", Modifier.weight(1f)) { picker = PickTarget.PLANNED }
            }
            if (f.plannedDate != null) {
                TextButton(onClick = { vm.onPlanned(null) }) { Text("Retirer la planification", color = cs.onBackground) }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Priorité", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    Priority.entries.forEachIndexed { i, p ->
                        SegmentedButton(
                            selected = f.priority == p, onClick = { vm.onPriority(p) },
                            shape = SegmentedButtonDefaults.itemShape(i, Priority.entries.size), colors = glassSegmentColors(),
                            label = { Text(p.label) }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Statut", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    Status.entries.forEachIndexed { i, st ->
                        SegmentedButton(
                            selected = f.status == st, onClick = { vm.onStatus(st) },
                            shape = SegmentedButtonDefaults.itemShape(i, Status.entries.size), colors = glassSegmentColors(),
                            label = { Text(st.label, maxLines = 1) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = f.minutes, onValueChange = vm::onMinutes,
                label = { Text("Temps d'étude estimé (minutes)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = f.minutesError != null,
                supportingText = { f.minutesError?.let { Text(it) } },
                shape = FieldShape, colors = glassFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        }
        }
    }

    picker?.let { target ->
        DatePickerDialogCompat(
            initial = if (target == PickTarget.DUE) f.dueDate else f.plannedDate ?: LocalDate.now(),
            onPick = { if (target == PickTarget.DUE) vm.onDue(it) else vm.onPlanned(it) },
            onDismiss = { picker = null }
        )
    }

    if (s.confirmDelete) ConfirmDialog(
        title = "Supprimer la tâche ?",
        text = "« ${f.title} » sera supprimée définitivement.",
        onConfirm = vm::confirmDelete,
        onDismiss = vm::cancelDelete
    )
}
