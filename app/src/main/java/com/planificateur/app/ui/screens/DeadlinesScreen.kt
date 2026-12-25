package com.planificateur.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planificateur.app.ui.EmptyState
import com.planificateur.app.ui.SectionTitle
import com.planificateur.app.ui.TabScaffold
import com.planificateur.app.ui.TaskCard
import com.planificateur.app.ui.viewmodel.DeadlinesViewModel

@Composable
fun DeadlinesScreen(onOpenTask: (Long) -> Unit, vm: DeadlinesViewModel = hiltViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme

    TabScaffold("Échéances") { pad ->
        if (s.overdue.isEmpty() && s.upcoming.isEmpty()) {
            EmptyState(Icons.Rounded.Event, "Aucune échéance en cours. Bravo !", Modifier.padding(pad))
        } else {
            LazyColumn(
                modifier = Modifier.padding(pad),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (s.overdue.isNotEmpty()) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Warning, null, Modifier.size(20.dp), tint = cs.error)
                            Spacer(Modifier.width(6.dp))
                            SectionTitle("En retard (${s.overdue.size})", cs.error)
                        }
                    }
                    items(s.overdue, key = { "retard-${it.task.id}" }) { item ->
                        TaskCard(item, { onOpenTask(item.task.id) }, { vm.setStatus(item.task.id, it) }, { vm.delete(item.task) })
                    }
                }
                if (s.upcoming.isNotEmpty()) {
                    item { SectionTitle("À venir") }
                    items(s.upcoming, key = { "avenir-${it.task.id}" }) { item ->
                        TaskCard(item, { onOpenTask(item.task.id) }, { vm.setStatus(item.task.id, it) }, { vm.delete(item.task) })
                    }
                }
            }
        }
    }
}
