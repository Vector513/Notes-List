package com.example.noteslist.presentation.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteslist.domain.Note
import com.example.noteslist.domain.NoteRepository
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import java.util.Locale

sealed interface TitleError {
    data object Required : TitleError
    data object TooLong : TitleError
}

data class NoteEditorState(
    val title: String = "",
    val text: String = "",
    val isImportant: Boolean = false,
    val isRead: Boolean = false,
    val titleError: TitleError? = null,
    val formattedDate: String? = null,
    val showDiscardDialog: Boolean = false
)

class NoteEditorViewModel @Inject constructor(
    private val repository: NoteRepository
) : ViewModel() {

    private val dateFormatter = DateTimeFormatter.ofPattern(DATE_FORMAT_PATTERN, Locale.forLanguageTag("ru"))

    private var lastEventId: Long = -1
    private var currentNote: Note? = null
    private val noteId: Long? get() = currentNote?.id
    private var initialState = NoteEditorState()

    private val _state = MutableStateFlow(NoteEditorState())
    val state: StateFlow<NoteEditorState> = _state

    val shouldHandleOnBackPressed = MutableStateFlow(false)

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
        checkIsDirty()
    }

    fun openNewNote(eventId: Long) {
        if (eventId == lastEventId) return
        lastEventId = eventId
        resetState()
    }

    fun updateTitle(title: String) {
        _state.update { it.copy(title = title, titleError = null) }
        checkIsDirty()
        viewModelScope.launch(Dispatchers.Default) {
            val error = if (title.length > MAX_TITLE_LENGTH) TitleError.TooLong else null
            _state.update { it.copy(titleError = error) }
        }
    }

    fun updateText(text: String) {
        _state.update { it.copy(text = text) }
        checkIsDirty()
    }

    fun toggleImportant(isImportant: Boolean) {
        _state.update { it.copy(isImportant = isImportant) }
        checkIsDirty()
    }

    fun toggleIsRead(isRead: Boolean) {
        _state.update { it.copy(isRead = isRead) }
        checkIsDirty()
    }

    private fun checkIsDirty() {
        val s = _state.value
        shouldHandleOnBackPressed.value = if (noteId != null) {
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
            _state.update { it.copy(titleError = TitleError.Required) }
            return false
        }
        if (_state.value.titleError == TitleError.TooLong) return false
        return true
    }

    fun saveNote() {
        val s = _state.value
        val id = noteId
        viewModelScope.launch {
            if (id != null) {
                repository.updateNote(id, s.title, s.text, s.isImportant, s.isRead)
            } else {
                repository.addNote(s.title, s.text, s.isImportant)
            }
        }
    }

    fun showDiscardDialog() {
        _state.update { it.copy(showDiscardDialog = true) }
    }

    fun dismissDiscardDialog() {
        _state.update { it.copy(showDiscardDialog = false) }
    }

    fun resetState() {
        currentNote = null
        initialState = NoteEditorState()
        _state.value = NoteEditorState()
        shouldHandleOnBackPressed.value = false
    }

    private companion object {
        const val DATE_FORMAT_PATTERN = "d MMMM yyyy, HH:mm"
        const val MAX_TITLE_LENGTH = 50
    }
}
