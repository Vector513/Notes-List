package com.example.noteslist.presentation

import androidx.lifecycle.ViewModel
import com.example.noteslist.domain.Note
import com.example.noteslist.domain.NoteRepositoryImpl

class NotesViewModel : ViewModel() {

    private val _notes: MutableList<Note> = NoteRepositoryImpl.getNotes().toMutableList()
    val notes: List<Note> get() = _notes
}
