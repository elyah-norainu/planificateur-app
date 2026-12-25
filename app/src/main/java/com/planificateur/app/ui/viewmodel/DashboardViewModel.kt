package com.planificateur.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planificateur.app.data.Status
import com.planificateur.app.data.SubjectProgress
import com.planificateur.app.data.SubjectRepository
import com.planificateur.app.data.TaskRepository
import com.planificateur.app.data.TaskWithSubject
import com.planificateur.app.ui.isOverdue
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

data class DashboardUiState(
    val total: Int = 0,
    val done: Int = 0,
    val overdue: Int = 0,
    val today: Int = 0,
    val subjects: List<SubjectProgress> = emptyList(),
    val upcoming: List<TaskWithSubject> = emptyList()
) {
    val progress: Float get() = if (total == 0) 0f else done / total.toFloat()
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    tasks: TaskRepository,
    subjects: SubjectRepository
) : ViewModel() {
    val state = combine(tasks.tasks, subjects.progress) { all, subs ->
        val today = LocalDate.now()
        val open = all.filter { it.task.status != Status.DONE }
        DashboardUiState(
            total = all.size,
            done = all.count { it.task.status == Status.DONE },
            overdue = open.count { it.task.isOverdue(today) },
            today = open.count { it.task.plannedDate == today },
            subjects = subs,
            upcoming = open.sortedBy { it.task.dueDate }.take(3)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())
}
