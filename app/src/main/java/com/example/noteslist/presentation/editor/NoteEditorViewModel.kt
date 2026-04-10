package com.example.noteslist.presentation.editor

import android.os.Bundle
import androidx.core.os.bundleOf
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
    val formattedDate: String? = null,
    val showDiscardDialog: Boolean = false,
    val showExitDialog: Boolean = false
)

class NoteEditorViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val dateFormatter =
        DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", Locale.forLanguageTag("ru"))

    private val note: Note? = savedStateHandle[ScreenArgs.EDITOR_ARG_NOTE]
    private val noteId: Long? = note?.id

    private val initialState = if (note != null) {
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

    private val _state = MutableStateFlow(
        savedStateHandle.get<String>(ScreenArgs.EDITOR_ARG_TITLE)?.let { title ->
            initialState.copy(
                title = title,
                text = savedStateHandle[ScreenArgs.EDITOR_ARG_TEXT] ?: initialState.text,
                isImportant = savedStateHandle[ScreenArgs.EDITOR_ARG_IS_IMPORTANT] ?: initialState.isImportant,
                isRead = savedStateHandle[ScreenArgs.EDITOR_ARG_IS_READ] ?: initialState.isRead
            )
        } ?: initialState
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
        if (noteId != null) {
            NoteRepositoryImpl.updateNote(noteId, s.title, s.text, s.isImportant, s.isRead)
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
        _state.value = NoteEditorState()
    }

    fun createTransferBundle(): Bundle {
        val s = _state.value
        return bundleOf(
            ScreenArgs.EDITOR_ARG_NOTE to note,
            ScreenArgs.EDITOR_ARG_TITLE to s.title,
            ScreenArgs.EDITOR_ARG_TEXT to s.text,
            ScreenArgs.EDITOR_ARG_IS_IMPORTANT to s.isImportant,
            ScreenArgs.EDITOR_ARG_IS_READ to s.isRead
        )
    }
}
