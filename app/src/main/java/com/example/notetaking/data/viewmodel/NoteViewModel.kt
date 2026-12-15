package com.example.notetaking.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notetaking.data.model.Note
import com.example.notetaking.data.model.NoteModel
import com.example.notetaking.data.model.toEntity
import com.example.notetaking.data.repository.NoteRepository
import com.example.notetaking.utils.SortOrder
import com.example.notetaking.utils.parseNoteDateMillis
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val repository: NoteRepository
) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    private val _isSelectionMode = MutableStateFlow(false)
    val isSelectionMode: StateFlow<Boolean> = _isSelectionMode.asStateFlow()

    private val _selectedIds = MutableStateFlow<Set<Int>>(emptySet())
    val selectedIds: StateFlow<Set<Int>> = _selectedIds.asStateFlow()
    private val _sortOrder = MutableStateFlow(SortOrder.DATE_NEWEST)

    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }
    private val filteredNotesFlow = _searchQuery
        .map { it.trim() }
        .debounce(350L)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            repository.notes.map { notes ->
                if (query.isEmpty()) {
                    notes
                } else {
                    notes.filter { note ->
                        note.title.contains(query, ignoreCase = true) ||
                                note.description.contains(query, ignoreCase = true) || note.tag.contains(query, ignoreCase = true)
                    }
                }
            }
        }

    val uiNotes: StateFlow<List<Note>> = combine(
        filteredNotesFlow,
        _sortOrder,
        _isSelectionMode,
        _selectedIds
    ) { notes, sortOrder, selectionMode, selectedIds ->
        val sorted = when (sortOrder) {
            SortOrder.TITLE_ASC -> notes.sortedBy { it.title.lowercase() }
            SortOrder.TITLE_DESC -> notes.sortedByDescending { it.title.lowercase() }
            SortOrder.DATE_NEWEST -> notes.sortedByDescending { parseNoteDateMillis(it.date) }
            SortOrder.DATE_OLDEST -> notes.sortedBy { parseNoteDateMillis(it.date) }
        }

        sorted.map { note ->
            note.copy(
                isViewVisible = selectionMode,
                isSelected = note.id in selectedIds
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun enterSelectionMode() {
        _isSelectionMode.value = true
    }

    fun exitSelectionMode() {
        _isSelectionMode.value = false
        _selectedIds.value = emptySet()
    }

    fun toggleNoteSelection(noteId: Int, isChecked: Boolean) {
        _isSelectionMode.value = true
        _selectedIds.update { current ->
            if (isChecked) current + noteId else current - noteId
        }
    }

    fun setSelectAll(selectAll: Boolean) {
        _isSelectionMode.value = true
        _selectedIds.value = if (selectAll) {
            uiNotes.value.map { it.id }.toSet()
        } else {
            emptySet()
        }
    }

    fun addNote(noteModel: NoteModel) {
        viewModelScope.launch {
            repository.insetNote(noteModel)
        }
    }

    fun updateNote(noteModel: NoteModel) {
        viewModelScope.launch {
            repository.updateNote(noteModel)
        }
    }

    fun deleteNote(note: NoteModel) {
        viewModelScope.launch {
            repository.delete(note)
        }
    }

    fun deleteSelectedNotes() {
        val currentSelectedIds = _selectedIds.value
        if (currentSelectedIds.isEmpty()) return

        val notesToDelete = uiNotes.value.filter { it.id in currentSelectedIds }
        viewModelScope.launch {
            val models = notesToDelete.map { it.toEntity() }
            repository.deleteNotes(models)
            exitSelectionMode()
        }
    }
}