package com.planificateur.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planificateur.app.data.Subject
import com.planificateur.app.data.SubjectProgress
import com.planificateur.app.data.SubjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SubjectDraft(val id: Long = 0, val name: String = "", val error: String? = null)

data class SubjectsUiState(
    val items: List<SubjectProgress> = emptyList(),
    val draft: SubjectDraft? = null,
    val toDelete: SubjectProgress? = null
)

@HiltViewModel
class SubjectsViewModel @Inject constructor(private val repo: SubjectRepository) : ViewModel() {
    private val draft = MutableStateFlow<SubjectDraft?>(null)
    private val toDelete = MutableStateFlow<SubjectProgress?>(null)

    val state = combine(repo.progress, draft, toDelete) { items, d, del -> SubjectsUiState(items, d, del) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SubjectsUiState())

    fun startAdd() { draft.value = SubjectDraft() }
    fun startEdit(s: SubjectProgress) { draft.value = SubjectDraft(s.id, s.name) }
    fun onName(value: String) { draft.update { it?.copy(name = value, error = null) } }
    fun dismiss() { draft.value = null }

    fun save() {
        val d = draft.value ?: return
        val name = d.name.trim()
        if (name.isEmpty()) {
            draft.value = d.copy(error = "Le nom de la matière est obligatoire")
            return
        }
        launchSafe(onError = { draft.update { it?.copy(error = "Impossible d'enregistrer la matière. Réessayez.") } }) {
            repo.save(Subject(d.id, name))
            draft.value = null
        }
    }

    fun askDelete(s: SubjectProgress) { toDelete.value = s }
    fun cancelDelete() { toDelete.value = null }
    fun confirmDelete() {
        val s = toDelete.value ?: return
        launchSafe {
            repo.delete(Subject(s.id, s.name))
            toDelete.value = null
        }
    }
}
