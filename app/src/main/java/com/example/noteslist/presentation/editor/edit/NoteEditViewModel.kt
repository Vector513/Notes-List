package com.example.noteslist.presentation.editor.edit

import androidx.lifecycle.ViewModel
import com.example.noteslist.domain.Note
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import java.time.format.DateTimeFormatter
import java.util.Locale

data class NoteEditState(
    val title: String = "",
    val text: String = "",
    val isImportant: Boolean = false,
    val isRead: Boolean = false,
    val titleError: Boolean = false,
    val formattedDate: String = ""
)

class NoteEditViewModel : ViewModel() {

    private val _state = MutableStateFlow(NoteEditState())
    val state: StateFlow<NoteEditState> = _state

    private val dateFormatter =
        DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", Locale.forLanguageTag("ru"))

    fun initFromNote(note: Note) {
        _state.value = NoteEditState(
            title = note.title,
            text = note.text,
            isImportant = note.isImportant,
            isRead = note.isRead,
            formattedDate = note.createdTime.format(dateFormatter)
        )
    }

    fun updateTitle(title: String) {
        _state.update { it.copy(title = title, titleError = false) }
    }

    fun updateText(text: String) {
        _state.update { it.copy(text = text) }
    }

    fun toggleImportant(isImportant: Boolean) {
        _state.update { it.copy(isImportant = isImportant) }
    }

    fun toggleIsRead(isRead: Boolean) {
        _state.update { it.copy(isRead = isRead) }
    }

    fun validate(): Boolean {
        if (_state.value.title.isBlank()) {
            _state.update { it.copy(titleError = true) }
            return false
        }
        return true
    }
}
