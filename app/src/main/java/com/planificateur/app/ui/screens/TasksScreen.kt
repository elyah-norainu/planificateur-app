package com.planificateur.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planificateur.app.data.Status
import com.planificateur.app.ui.AddFab
import com.planificateur.app.ui.DropdownChip
import com.planificateur.app.ui.EmptyState
import com.planificateur.app.ui.TabScaffold
import com.planificateur.app.ui.TaskCard
import com.planificateur.app.ui.viewmodel.SortMode
import com.planificateur.app.ui.viewmodel.TasksViewModel

@Composable
fun TasksScreen(onOpenTask: (Long) -> Unit, vm: TasksViewModel = hiltViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()

    TabScaffold("Tâches d'étude", fab = { AddFab("Tâche") { onOpenTask(-1L) } }) { pad ->
        Column(Modifier.padding(pad)) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val subjectOptions: List<Pair<String, Long?>> =
                    listOf("Toutes les matières" to null) + s.subjects.map { it.name to it.id }
                DropdownChip(
                    label = s.subjects.firstOrNull { it.id == s.subjectFilter }?.name ?: "Toutes les matières",
                    active = s.subjectFilter != null,
                    options = subjectOptions,
                    onSelect = vm::setSubject
                )
                val statusOptions: List<Pair<String, Status?>> =
                    listOf("Tous les statuts" to null) + Status.entries.map { it.label to it }
                DropdownChip(
                    label = s.statusFilter?.label ?: "Tous les statuts",
                    active = s.statusFilter != null,
                    options = statusOptions,
                    onSelect = vm::setStatusFilter
                )
                DropdownChip(
                    label = "Tri : ${s.sort.label}",
                    active = false,
                    options = SortMode.entries.map { "Par ${it.label.lowercase()}" to it },
                    onSelect = vm::setSort
                )
            }
            if (s.items.isEmpty()) {
                EmptyState(Icons.Rounded.Checklist, "Aucune tâche à afficher. Touchez « Tâche » pour en créer une.")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(s.items, key = { "tache-${it.task.id}" }) { item ->
                        TaskCard(
                            item = item,
                            onClick = { onOpenTask(item.task.id) },
                            onStatus = { vm.setStatus(item.task.id, it) },
                            onDelete = { vm.delete(item.task) }
                        )
                    }
                }
            }
        }
    }
}
