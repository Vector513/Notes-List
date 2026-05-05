package com.example.noteslist.presentation.list

import com.example.noteslist.domain.Note
import java.time.LocalDate

sealed class NoteListItem {
    data class ImportantNote(val note: Note) : NoteListItem()
    data class NoteStack(
        val notes: List<Note>,
        val date: LocalDate,
        val isExpanded: Boolean = false,
        val stackSpacingDp: Float,
        val stackMaxVisible: Int
    ) : NoteListItem()
    data class DateSeparator(val date: LocalDate) : NoteListItem()
}
