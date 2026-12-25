package com.planificateur.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planificateur.app.data.SubjectProgress
import com.planificateur.app.ui.AddFab
import com.planificateur.app.ui.AppCard
import com.planificateur.app.ui.AppProgress
import com.planificateur.app.ui.ConfirmDialog
import com.planificateur.app.ui.EmptyState
import com.planificateur.app.ui.TabScaffold
import com.planificateur.app.ui.GlowButton
import com.planificateur.app.ui.SubjectBadge
import com.planificateur.app.ui.FieldShape
import com.planificateur.app.ui.CardShape
import com.planificateur.app.ui.glassFieldColors
import androidx.compose.foundation.layout.width
import com.planificateur.app.ui.viewmodel.SubjectsViewModel

@Composable
fun SubjectsScreen(vm: SubjectsViewModel = hiltViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()

    TabScaffold("Matières", fab = { AddFab("Matière", vm::startAdd) }) { pad ->
        if (s.items.isEmpty()) {
            EmptyState(Icons.Rounded.School, "Aucune matière. Touchez « Matière » pour créer la première.",
                Modifier.padding(pad))
        } else {
            LazyColumn(
                modifier = Modifier.padding(pad),
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(s.items, key = { it.id }) { item ->
                    SubjectCard(item, onEdit = { vm.startEdit(item) }, onDelete = { vm.askDelete(item) })
                }
            }
        }
    }

    s.draft?.let { d ->
        AlertDialog(
            onDismissRequest = vm::dismiss,
            shape = CardShape,
            title = { Text(if (d.id == 0L) "Nouvelle matière" else "Modifier la matière") },
            text = {
                OutlinedTextField(
                    value = d.name,
                    onValueChange = vm::onName,
                    label = { Text("Nom de la matière") },
                    singleLine = true,
                    shape = FieldShape,
                    colors = glassFieldColors(),
                    isError = d.error != null,
                    supportingText = { d.error?.let { Text(it) } }
                )
            },
            confirmButton = { GlowButton("Enregistrer", onClick = vm::save) },
            dismissButton = {
                TextButton(
                    onClick = vm::dismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
                ) { Text("Annuler") }
            }
        )
    }

    s.toDelete?.let { del ->
        ConfirmDialog(
            title = "Supprimer la matière ?",
            text = "« ${del.name} » et ses ${del.total} tâche(s) seront supprimées définitivement.",
            onConfirm = vm::confirmDelete,
            onDismiss = vm::cancelDelete
        )
    }
}

@Composable
private fun SubjectCard(item: SubjectProgress, onEdit: () -> Unit, onDelete: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    AppCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            SubjectBadge(item.name, 46.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "${item.done} terminée(s) sur ${item.total}",
                    style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                AppProgress(item.progress)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, "Modifier", tint = cs.onSurfaceVariant) }
            IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, "Supprimer", tint = cs.onSurfaceVariant) }
        }
    }
}
