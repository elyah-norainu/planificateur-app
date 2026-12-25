package com.planificateur.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planificateur.app.data.Status
import com.planificateur.app.data.StudyTask
import com.planificateur.app.data.TaskRepository
import com.planificateur.app.data.TaskWithSubject
import com.planificateur.app.ui.isOverdue
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class DeadlinesUiState(
    val overdue: List<TaskWithSubject> = emptyList(),
    val upcoming: List<TaskWithSubject> = emptyList()
)

@HiltViewModel
class DeadlinesViewModel @Inject constructor(private val repo: TaskRepository) : ViewModel() {
    val state = repo.tasks.map { all ->
        val today = LocalDate.now()
        val open = all.filter { it.task.status != Status.DONE }.sortedBy { it.task.dueDate }
        DeadlinesUiState(
            overdue = open.filter { it.task.isOverdue(today) },
            upcoming = open.filterNot { it.task.isOverdue(today) }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DeadlinesUiState())

    fun setStatus(id: Long, s: Status) { launchSafe { repo.setStatus(id, s) } }
    fun delete(task: StudyTask) { launchSafe { repo.delete(task) } }
}
