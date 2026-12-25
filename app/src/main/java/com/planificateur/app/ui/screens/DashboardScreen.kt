package com.planificateur.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planificateur.app.data.SubjectProgress
import com.planificateur.app.data.TaskWithSubject
import com.planificateur.app.ui.AppCard
import com.planificateur.app.ui.AppProgress
import com.planificateur.app.ui.CardShape
import com.planificateur.app.ui.EmptyState
import com.planificateur.app.ui.SectionTitle
import com.planificateur.app.ui.SubjectBadge
import com.planificateur.app.ui.TabScaffold
import com.planificateur.app.ui.full
import com.planificateur.app.ui.isOverdue
import com.planificateur.app.ui.short
import com.planificateur.app.ui.theme.AccentStart
import com.planificateur.app.ui.theme.Violet
import com.planificateur.app.ui.theme.heroBrush
import com.planificateur.app.ui.viewmodel.DashboardUiState
import com.planificateur.app.ui.viewmodel.DashboardViewModel
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(onOpenTask: (Long) -> Unit, vm: DashboardViewModel = hiltViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val hello = if (LocalTime.now().hour < 18) "Bonjour" else "Bonsoir"

    TabScaffold("Planificateur", subtitle = "$hello · ${LocalDate.now().full()}", showLogo = true) { pad ->
        LazyColumn(
            modifier = Modifier.padding(pad),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { HeroCard(s) }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("À faire aujourd'hui", s.today, Modifier.weight(1f))
                    StatCard("En retard", s.overdue, Modifier.weight(1f), alert = s.overdue > 0)
                }
            }
            item { SectionTitle("Progression par matière") }
            if (s.subjects.isEmpty()) {
                item { EmptyState(Icons.Rounded.School, "Ajoutez une matière dans l'onglet Matières pour commencer.") }
            } else {
                items(s.subjects, key = { "matiere-${it.id}" }) { SubjectLine(it) }
            }
            item { SectionTitle("Prochaines échéances") }
            if (s.upcoming.isEmpty()) {
                item { EmptyState(Icons.Rounded.Checklist, "Aucune échéance à venir.") }
            } else {
                items(s.upcoming, key = { "tache-${it.task.id}" }) { MiniTaskRow(it) { onOpenTask(it.task.id) } }
            }
        }
    }
}

@Composable
private fun HeroCard(s: DashboardUiState) {
    AppCard(
        modifier = Modifier.fillMaxWidth().shadow(18.dp, CardShape, ambientColor = Violet, spotColor = Violet),
        containerColor = Color.Transparent,
        border = null
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(heroBrush)
                .drawBehind {
                    drawCircle(Color.White.copy(alpha = 0.08f), radius = size.height, center = Offset(size.width, 0f))
                }
                .padding(22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { s.progress },
                        modifier = Modifier.size(100.dp),
                        color = AccentStart,
                        trackColor = Color.White.copy(alpha = 0.18f),
                        strokeWidth = 11.dp
                    )
                    Text(
                        "${(s.progress * 100).roundToInt()} %", color = Color.White,
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(Modifier.width(22.dp))
                Column {
                    Text("Ma progression", color = Color.White.copy(alpha = 0.8f))
                    Text(
                        "${s.done} / ${s.total}", color = Color.White,
                        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold
                    )
                    Text("tâches terminées", color = Color.White.copy(alpha = 0.8f))
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: Int, modifier: Modifier, alert: Boolean = false) {
    val cs = MaterialTheme.colorScheme
    AppCard(modifier) {
        Column(Modifier.padding(18.dp)) {
            Text(
                "$value", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold,
                color = if (alert) cs.error else cs.onSurface
            )
            Text(label, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
    }
}

@Composable
private fun SubjectLine(s: SubjectProgress) {
    AppCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            SubjectBadge(s.name, 42.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(s.name, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text("${s.done}/${s.total}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(8.dp))
                AppProgress(s.progress)
            }
        }
    }
}

@Composable
private fun MiniTaskRow(item: TaskWithSubject, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val overdue = item.task.isOverdue()
    AppCard(Modifier.fillMaxWidth(), onClick) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.task.title, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(item.subject.name, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
            Text(
                if (overdue) "En retard · ${item.task.dueDate.short()}" else item.task.dueDate.short(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (overdue) FontWeight.Bold else FontWeight.Normal,
                color = if (overdue) cs.error else cs.onSurfaceVariant
            )
        }
    }
}
