package com.example.noteslist

sealed class NoteListItem {
    data class ImportantNote(val note: Note) : NoteListItem()
    data class NoteStack(val notes: List<Note>) : NoteListItem()
}
