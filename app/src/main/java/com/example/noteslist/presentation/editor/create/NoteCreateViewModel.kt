package com.example.noteslist.presentation.editor.create

import androidx.lifecycle.ViewModel
import com.example.noteslist.domain.NoteRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class NoteCreateState(
    val title: String = "",
    val text: String = "",
    val isImportant: Boolean = false,
    val titleError: Boolean = false
)

class NoteCreateViewModel : ViewModel() {

    private val _state = MutableStateFlow(NoteCreateState())
    val state: StateFlow<NoteCreateState> = _state

    fun updateTitle(title: String) {
        _state.update { it.copy(title = title, titleError = false) }
    }

    fun updateText(text: String) {
        _state.update { it.copy(text = text) }
    }

    fun toggleImportant(isImportant: Boolean) {
        _state.update { it.copy(isImportant = isImportant) }
    }

    fun validate(): Boolean {
        if (_state.value.title.isBlank()) {
            _state.update { it.copy(titleError = true) }
            return false
        }
        return true
    }

    fun saveNote() {
        val s = _state.value
        NoteRepositoryImpl.addNote(s.title, s.text, s.isImportant)
    }
}
