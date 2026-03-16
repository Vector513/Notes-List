package com.example.noteslist

import java.time.LocalDate

sealed class NoteListItem {
    data class ImportantNote(val note: Note) : NoteListItem()
    data class NoteStack(val notes: List<Note>) : NoteListItem()
    data class DateSeparator(val date: LocalDate) : NoteListItem()
}
