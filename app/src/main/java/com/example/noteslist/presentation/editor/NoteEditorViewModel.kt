package com.example.noteslist.presentation.editor

import androidx.lifecycle.ViewModel
import com.example.noteslist.domain.Note
import com.example.noteslist.domain.NoteRepositoryImpl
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
    val formattedDate: String? = null,
    val showDiscardDialog: Boolean = false,
    val showExitDialog: Boolean = false
)

class NoteEditorViewModel : ViewModel() {

    private val dateFormatter =
        DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", Locale.forLanguageTag("ru"))

    private var lastEventId: Long = -1
    private var currentNote: Note? = null
    private val noteId: Long? get() = currentNote?.id
    private var initialState = NoteEditorState()

    private val _state = MutableStateFlow(NoteEditorState())
    val state: StateFlow<NoteEditorState> = _state

    fun loadNote(note: Note, eventId: Long) {
        if (eventId == lastEventId) return
        lastEventId = eventId
        currentNote = note
        initialState = NoteEditorState(
            title = note.title,
            text = note.text,
            isImportant = note.isImportant,
            isRead = note.isRead,
            formattedDate = note.createdTime.format(dateFormatter)
        )
        _state.value = initialState
    }

    fun openNewNote(eventId: Long) {
        if (eventId == lastEventId) return
        lastEventId = eventId
        resetState()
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

    fun isDirty(): Boolean {
        val s = _state.value
        return if (noteId != null) {
            s.title != initialState.title ||
                    s.text != initialState.text ||
                    s.isImportant != initialState.isImportant ||
                    s.isRead != initialState.isRead
        } else {
            s.title.isNotEmpty() || s.text.isNotEmpty() || s.isImportant
        }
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
        val id = noteId
        if (id != null) {
            NoteRepositoryImpl.updateNote(id, s.title, s.text, s.isImportant, s.isRead)
        } else {
            NoteRepositoryImpl.addNote(s.title, s.text, s.isImportant)
        }
    }

    fun onBackPressed(isDualPane: Boolean): Boolean {
        return when {
            isDirty() -> {
                _state.update { it.copy(showDiscardDialog = true) }
                true
            }
            isDualPane && noteId == null -> {
                _state.update { it.copy(showExitDialog = true) }
                true
            }
            else -> false
        }
    }

    fun dismissDiscardDialog() {
        _state.update { it.copy(showDiscardDialog = false) }
    }

    fun dismissExitDialog() {
        _state.update { it.copy(showExitDialog = false) }
    }

    fun resetState() {
        currentNote = null
        initialState = NoteEditorState()
        _state.value = NoteEditorState()
    }

}
