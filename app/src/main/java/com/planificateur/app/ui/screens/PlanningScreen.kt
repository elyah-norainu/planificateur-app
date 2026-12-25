@file:OptIn(ExperimentalMaterial3Api::class)

package com.planificateur.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.planificateur.app.data.TaskWithSubject
import com.planificateur.app.ui.AddFab
import com.planificateur.app.ui.AppCard
import com.planificateur.app.ui.EmptyState
import com.planificateur.app.ui.SectionTitle
import com.planificateur.app.ui.TabScaffold
import com.planificateur.app.ui.TaskCard
import com.planificateur.app.ui.CardShape
import com.planificateur.app.ui.GlowButton
import androidx.compose.material.icons.rounded.Add
import androidx.compose.foundation.layout.heightIn
import com.planificateur.app.ui.glassSegmentColors
import com.planificateur.app.ui.theme.Glass
import com.planificateur.app.ui.theme.Ink
import com.planificateur.app.ui.theme.accentBrush
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import com.planificateur.app.ui.full
import com.planificateur.app.ui.short
import com.planificateur.app.ui.viewmodel.PlanningViewModel
import java.time.LocalDate
import java.time.format.TextStyle as DayStyle
import java.util.Locale

@Composable
fun PlanningScreen(
    onOpenTask: (Long) -> Unit,
    onCreateTask: (LocalDate) -> Unit,
    vm: PlanningViewModel = hiltViewModel()
) {
    val s by vm.state.collectAsStateWithLifecycle()
    var planDialog by remember { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme

    @Composable
    fun card(item: TaskWithSubject) = TaskCard(
        item = item,
        onClick = { onOpenTask(item.task.id) },
        onStatus = { vm.setStatus(item.task.id, it) },
        onDelete = { vm.delete(item.task) }
    )

    TabScaffold("Planning", fab = { AddFab("Planifier") { planDialog = true } }) { pad ->
        LazyColumn(
            modifier = Modifier.padding(pad),
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    listOf("Jour" to false, "Semaine" to true).forEachIndexed { i, (label, week) ->
                        SegmentedButton(
                            selected = s.weekMode == week,
                            onClick = { vm.setWeekMode(week) },
                            shape = SegmentedButtonDefaults.itemShape(i, 2),
                            colors = glassSegmentColors(),
                            label = { Text(label) }
                        )
                    }
                }
            }
            item {
                if (s.weekDays.isNotEmpty()) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { vm.shiftWeek(-1) }) { Icon(Icons.Rounded.ChevronLeft, "Semaine précédente") }
                        Text(
                            "${s.weekDays.first().short()} – ${s.weekDays.last().short()}",
                            Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold,
                            color = cs.onBackground
                        )
                        IconButton(onClick = { vm.shiftWeek(1) }) { Icon(Icons.Rounded.ChevronRight, "Semaine suivante") }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    s.weekDays.forEach { day ->
                        DayCell(
                            day = day,
                            selected = day == s.selected,
                            hasTasks = s.byDay[day].orEmpty().isNotEmpty(),
                            modifier = Modifier.weight(1f)
                        ) { vm.select(day) }
                    }
                }
            }

            if (!s.weekMode) {
                item { SectionTitle(s.selected.full()) }
                val dayTasks = s.byDay[s.selected].orEmpty()
                if (dayTasks.isEmpty()) {
                    item { EmptyState(Icons.Rounded.CalendarMonth, "Rien de prévu ce jour. Touchez « Planifier » pour ajouter une tâche.") }
                } else {
                    items(dayTasks) { card(it) }
                }
            } else {
                s.weekDays.forEach { day ->
                    val dayTasks = s.byDay[day].orEmpty()
                    item { SectionTitle("${day.short()} (${dayTasks.size})") }
                    if (dayTasks.isEmpty()) {
                        item { Text("Rien de prévu", color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
                    } else {
                        items(dayTasks) { card(it) }
                    }
                }
            }
        }
    }

    if (planDialog) {
        AlertDialog(
            onDismissRequest = { planDialog = false },
            shape = CardShape,
            title = { Text("Planifier le ${s.selected.short()}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (s.candidates.isEmpty()) {
                        Text(
                            "Aucune autre tâche à planifier. Créez-en une nouvelle pour ce jour.",
                            color = cs.onSurfaceVariant
                        )
                    } else {
                        Text("Choisissez une tâche existante :", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                        LazyColumn(Modifier.heightIn(max = 280.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(s.candidates) { item ->
                                AppCard(Modifier.fillMaxWidth(), onClick = {
                                    vm.plan(item.task, s.selected)
                                    planDialog = false
                                }, containerColor = cs.surfaceVariant) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(item.task.title, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                        Text(
                                            "${item.subject.name} · " + (item.task.plannedDate?.let { "planifiée le ${it.short()}" } ?: "non planifiée"),
                                            style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                GlowButton("Nouvelle tâche", onClick = { planDialog = false; onCreateTask(s.selected) }, icon = Icons.Rounded.Add)
            },
            dismissButton = {
                TextButton(
                    onClick = { planDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = cs.onSurface)
                ) { Text("Fermer") }
            }
        )
    }
}

@Composable
private fun DayCell(day: LocalDate, selected: Boolean, hasTasks: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val isToday = day == LocalDate.now()
    val shape = RoundedCornerShape(18.dp)
    val fg = if (selected) Ink else cs.onSurface
    Column(
        modifier = modifier
            .then(if (selected) Modifier.shadow(10.dp, shape, ambientColor = Glass.glow, spotColor = Glass.glow) else Modifier)
            .clip(shape)
            .then(if (selected) Modifier.background(accentBrush) else Modifier.background(Glass.fill))
            .border(1.dp, if (isToday && !selected) SolidColor(cs.primary) else Glass.border, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            day.dayOfWeek.getDisplayName(DayStyle.SHORT, Locale.FRANCE).take(3),
            style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.8f)
        )
        Text("${day.dayOfMonth}", fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.SemiBold, color = fg)
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier.size(6.dp).clip(CircleShape)
                .background(if (hasTasks) (if (selected) Ink else cs.primary) else Color.Transparent)
        )
    }
}
