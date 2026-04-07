package com.example.noteslist.presentation.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.noteslist.domain.Note
import com.example.noteslist.domain.NoteRepositoryImpl
import com.example.noteslist.presentation.ScreenArgs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import java.time.format.DateTimeFormatter
import java.util.Locale

data class NoteEditorState(
    val title: String = "",
    val text: String = "",
    val isImportant: Boolean = false,
    val isRead: Boolean = false,
    val titleError: Boolean = false,
    val formattedDate: String? = null
)

class NoteEditorViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val dateFormatter =
        DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", Locale.forLanguageTag("ru"))

    private val note: Note? = savedStateHandle[ScreenArgs.EDIT_SCREEN_ARG_NOTE]
    private val noteId: Long? = note?.id

    private val _state = MutableStateFlow(
        if (note != null) {
            NoteEditorState(
                title = note.title,
                text = note.text,
                isImportant = note.isImportant,
                isRead = note.isRead,
                formattedDate = note.createdTime.format(dateFormatter)
            )
        } else {
            NoteEditorState()
        }
    )
    val state: StateFlow<NoteEditorState> = _state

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

    fun saveNote() {
        val s = _state.value
        if (noteId != null) {
            NoteRepositoryImpl.updateNote(noteId, s.title, s.text, s.isImportant, s.isRead)
        } else {
            NoteRepositoryImpl.addNote(s.title, s.text, s.isImportant)
        }
    }
}
