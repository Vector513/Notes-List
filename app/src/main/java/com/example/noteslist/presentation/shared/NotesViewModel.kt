package com.example.noteslist.presentation.shared

import androidx.lifecycle.ViewModel
import com.example.noteslist.domain.Note
import com.example.noteslist.domain.NoteRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import java.time.OffsetDateTime
import java.time.ZoneOffset

class NotesViewModel : ViewModel() {

    private val _notes = MutableStateFlow(NoteRepositoryImpl.getNotes())
    val notes: StateFlow<List<Note>> = _notes

    fun addNote(title: String, text: String, isImportant: Boolean) {
        _notes.update { current ->
            current + Note(
                title = title,
                text = text,
                isRead = false,
                createdTime = OffsetDateTime.now(ZoneOffset.ofHours(3)),
                isImportant = isImportant
            )
        }
    }

    fun updateNote(id: Long, title: String, text: String, isImportant: Boolean, isRead: Boolean) {
        _notes.update { current ->
            current.map { note ->
                if (note.id == id) note.copy(
                    title = title,
                    text = text,
                    isImportant = isImportant,
                    isRead = isRead
                ) else note
            }
        }
    }

    fun toggleIsRead(noteId: Long) {
        _notes.update { current ->
            current.map { note ->
                if (note.id == noteId) note.copy(isRead = !note.isRead) else note
            }
        }
    }
}
