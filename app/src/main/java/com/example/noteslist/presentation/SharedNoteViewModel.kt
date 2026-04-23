package com.example.noteslist.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteslist.domain.Note
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

sealed class NoteEditorEvent {
    abstract val id: Long

    data class OpenNote(
        val note: Note,
        override val id: Long = System.nanoTime()
    ) : NoteEditorEvent()

    data class CreateNote(
        override val id: Long = System.nanoTime()
    ) : NoteEditorEvent()
}

class SharedNotesViewModel @Inject constructor() : ViewModel() {

    private val _editorEvents = MutableSharedFlow<NoteEditorEvent>(replay = 1)
    val editorEvents: SharedFlow<NoteEditorEvent> = _editorEvents

    fun openNote(note: Note) {
        viewModelScope.launch {
            _editorEvents.emit(NoteEditorEvent.OpenNote(note = note))
        }
    }

    fun createNote() {
        viewModelScope.launch {
            _editorEvents.emit(NoteEditorEvent.CreateNote())
        }
    }
}
