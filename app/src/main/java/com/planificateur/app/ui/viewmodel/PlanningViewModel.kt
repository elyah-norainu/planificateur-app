package com.planificateur.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planificateur.app.data.Status
import com.planificateur.app.data.StudyTask
import com.planificateur.app.data.TaskRepository
import com.planificateur.app.data.TaskWithSubject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

data class PlanningUiState(
    val selected: LocalDate = LocalDate.now(),
    val weekMode: Boolean = false,
    val weekDays: List<LocalDate> = emptyList(),
    val byDay: Map<LocalDate, List<TaskWithSubject>> = emptyMap(),
    val candidates: List<TaskWithSubject> = emptyList()
)

@HiltViewModel
class PlanningViewModel @Inject constructor(private val repo: TaskRepository) : ViewModel() {
    private val selected = MutableStateFlow(LocalDate.now())
    private val weekMode = MutableStateFlow(false)

    val state = combine(repo.tasks, selected, weekMode) { tasks, sel, wm ->
        val start = sel.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val days = (0L..6L).map { start.plusDays(it) }
        val byDay = tasks
            .filter { val d = it.task.plannedDate; d != null && d in days }
            .sortedByDescending { it.task.priority.ordinal }
            .groupBy { it.task.plannedDate!! }
        // Toutes les tâches non terminées qui ne sont pas déjà planifiées ce jour-là
        // (les non planifiées d'abord), pour pouvoir les planifier ou les déplacer.
        val candidates = tasks
            .filter { it.task.status != Status.DONE && it.task.plannedDate != sel }
            .sortedWith(compareBy<TaskWithSubject>({ it.task.plannedDate != null }, { it.task.dueDate }))
        PlanningUiState(sel, wm, days, byDay, candidates)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlanningUiState())

    fun select(d: LocalDate) { selected.value = d }
    fun shiftWeek(n: Long) { selected.value = selected.value.plusWeeks(n) }
    fun setWeekMode(w: Boolean) { weekMode.value = w }
    fun plan(task: StudyTask, date: LocalDate) { launchSafe { repo.save(task.copy(plannedDate = date)) } }
    fun setStatus(id: Long, s: Status) { launchSafe { repo.setStatus(id, s) } }
    fun delete(task: StudyTask) { launchSafe { repo.delete(task) } }
}
