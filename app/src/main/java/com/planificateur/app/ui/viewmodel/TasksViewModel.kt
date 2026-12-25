package com.planificateur.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planificateur.app.data.Status
import com.planificateur.app.data.StudyTask
import com.planificateur.app.data.Subject
import com.planificateur.app.data.SubjectRepository
import com.planificateur.app.data.TaskRepository
import com.planificateur.app.data.TaskWithSubject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SortMode(val label: String) { DUE("Échéance"), PRIORITY("Priorité") }

data class TasksUiState(
    val items: List<TaskWithSubject> = emptyList(),
    val subjects: List<Subject> = emptyList(),
    val subjectFilter: Long? = null,
    val statusFilter: Status? = null,
    val sort: SortMode = SortMode.DUE
)

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val tasks: TaskRepository,
    subjects: SubjectRepository
) : ViewModel() {
    private val subjectFilter = MutableStateFlow<Long?>(null)
    private val statusFilter = MutableStateFlow<Status?>(null)
    private val sort = MutableStateFlow(SortMode.DUE)

    val state = combine(tasks.tasks, subjects.subjects, subjectFilter, statusFilter, sort) { all, subs, sf, st, so ->
        val filtered = all.filter {
            (sf == null || it.task.subjectId == sf) && (st == null || it.task.status == st)
        }
        val sorted = when (so) {
            SortMode.DUE -> filtered.sortedWith(
                compareBy<TaskWithSubject>({ it.task.dueDate }, { -it.task.priority.ordinal })
            )
            SortMode.PRIORITY -> filtered.sortedWith(
                compareBy<TaskWithSubject>({ -it.task.priority.ordinal }, { it.task.dueDate })
            )
        }
        TasksUiState(sorted, subs, sf, st, so)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TasksUiState())

    fun setSubject(id: Long?) { subjectFilter.value = id }
    fun setStatusFilter(s: Status?) { statusFilter.value = s }
    fun setSort(s: SortMode) { sort.value = s }
    fun setStatus(id: Long, s: Status) { launchSafe { tasks.setStatus(id, s) } }
    fun delete(task: StudyTask) { launchSafe { tasks.delete(task) } }
}
