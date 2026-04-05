package com.example.noteslist.presentation

import androidx.lifecycle.ViewModel
import com.example.noteslist.domain.Note
import com.example.noteslist.domain.NoteRepositoryImpl
import java.time.OffsetDateTime
import java.time.ZoneOffset

class NotesViewModel : ViewModel() {

    private val _notes: MutableList<Note> = NoteRepositoryImpl.getNotes().toMutableList()
    val notes: List<Note> get() = _notes

    fun addNote(title: String, text: String, isImportant: Boolean) {
        _notes.add(
            Note(
                title = title,
                text = text,
                isRead = false,
                createdTime = OffsetDateTime.now(ZoneOffset.ofHours(3)),
                isImportant = isImportant
            )
        )
    }
}
