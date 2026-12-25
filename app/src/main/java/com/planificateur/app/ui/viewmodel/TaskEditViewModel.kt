package com.planificateur.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planificateur.app.data.Priority
import com.planificateur.app.data.Status
import com.planificateur.app.data.StudyTask
import com.planificateur.app.data.Subject
import com.planificateur.app.data.SubjectRepository
import com.planificateur.app.data.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class TaskForm(
    val id: Long = 0,
    val title: String = "",
    val description: String = "",
    val subjectId: Long? = null,
    val dueDate: LocalDate = LocalDate.now(),
    val plannedDate: LocalDate? = null,
    val priority: Priority = Priority.MEDIUM,
    val minutes: String = "60",
    val status: Status = Status.TODO,
    val titleError: String? = null,
    val subjectError: String? = null,
    val minutesError: String? = null,
    val saveError: String? = null
)

data class TaskEditUiState(
    val form: TaskForm = TaskForm(),
    val subjects: List<Subject> = emptyList(),
    val isEdit: Boolean = false,
    val confirmDelete: Boolean = false,
    val closed: Boolean = false
)

@HiltViewModel
class TaskEditViewModel @Inject constructor(
    handle: SavedStateHandle,
    private val repo: TaskRepository,
    subjects: SubjectRepository
) : ViewModel() {
    private val taskId: Long = handle.get<Long>("taskId") ?: -1L
    // Date prédéfinie quand on crée une tâche depuis le planning.
    private val presetDate: LocalDate? = handle.get<String>("date")
        ?.takeIf { it.isNotBlank() }
        ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    private val form = MutableStateFlow(
        (presetDate ?: LocalDate.now()).let { TaskForm(dueDate = it, plannedDate = it) }
    )
    private val confirmDelete = MutableStateFlow(false)
    private val closed = MutableStateFlow(false)

    val state = combine(form, subjects.subjects, confirmDelete, closed) { f, subs, c, cl ->
        TaskEditUiState(f, subs, taskId > 0, c, cl)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskEditUiState())

    init {
        if (taskId > 0) launchSafe {
            repo.get(taskId)?.let { t ->
                form.value = TaskForm(
                    id = t.id, title = t.title, description = t.description, subjectId = t.subjectId,
                    dueDate = t.dueDate, plannedDate = t.plannedDate, priority = t.priority,
                    minutes = t.estimatedMinutes.toString(), status = t.status
                )
            }
        }
    }

    fun onTitle(v: String) = form.update { it.copy(title = v, titleError = null) }
    fun onDescription(v: String) = form.update { it.copy(description = v) }
    fun onSubject(id: Long) = form.update { it.copy(subjectId = id, subjectError = null) }
    fun onDue(d: LocalDate) = form.update {
        // Pour une nouvelle tâche, le jour planifié suit l'échéance tant qu'on ne l'a pas changé.
        it.copy(dueDate = d, plannedDate = if (it.id == 0L && it.plannedDate == it.dueDate) d else it.plannedDate)
    }
    fun onPlanned(d: LocalDate?) = form.update { it.copy(plannedDate = d) }
    fun onPriority(p: Priority) = form.update { it.copy(priority = p) }
    fun onStatus(s: Status) = form.update { it.copy(status = s) }
    fun onMinutes(v: String) = form.update { it.copy(minutes = v.filter(Char::isDigit).take(4), minutesError = null) }

    fun save() {
        val f = form.value
        val minutes = f.minutes.toIntOrNull()
        val titleError = if (f.title.isBlank()) "Le titre est obligatoire" else null
        val subjectError = if (f.subjectId == null) "Choisissez une matière" else null
        val minutesError = if (minutes == null || minutes !in 1..1440) "Entrez une durée entre 1 et 1440 minutes" else null
        if (titleError != null || subjectError != null || minutesError != null) {
            form.value = f.copy(titleError = titleError, subjectError = subjectError, minutesError = minutesError, saveError = null)
            return
        }
        launchSafe(onError = { form.update { it.copy(saveError = "Impossible d'enregistrer la tâche. Réessayez.") } }) {
            repo.save(f.toTask(minutes!!))
            closed.value = true
        }
    }

    fun askDelete() { confirmDelete.value = true }
    fun cancelDelete() { confirmDelete.value = false }
    fun confirmDelete() {
        val f = form.value
        launchSafe {
            f.subjectId?.let { repo.delete(f.toTask(f.minutes.toIntOrNull() ?: 60)) }
            closed.value = true
        }
    }

    private fun TaskForm.toTask(minutes: Int) = StudyTask(
        id = id, subjectId = subjectId!!, title = title.trim(), description = description.trim(),
        dueDate = dueDate, priority = priority, estimatedMinutes = minutes, status = status, plannedDate = plannedDate
    )
}
