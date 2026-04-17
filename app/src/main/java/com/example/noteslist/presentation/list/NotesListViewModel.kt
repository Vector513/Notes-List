package com.example.noteslist.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteslist.domain.Note
import com.example.noteslist.domain.NoteRepositoryImpl
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class NotesListViewModel : ViewModel() {

    val notes: StateFlow<List<NoteListItem>> = combine(
        NoteRepositoryImpl.getNotes(),
        ExpandedStacksStore.expandedDates
    ) { notes, expanded ->
        buildNoteListItems(notes, expanded)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun toggleIsRead(noteId: Long) {
        NoteRepositoryImpl.toggleIsRead(noteId)
    }

    fun setStackExpanded(date: LocalDate, expanded: Boolean) {
        ExpandedStacksStore.setExpanded(date, expanded)
    }

    private fun buildNoteListItems(notes: List<Note>, expandedDates: Set<LocalDate>): List<NoteListItem> {
        val zone = ZoneId.systemDefault()
        return buildList {
            notes
                .groupBy { it.createdTime.atZoneSameInstant(zone).toLocalDate() }
                .entries
                .sortedByDescending { it.key }
                .forEach { (date, notesForDate) ->
                    add(NoteListItem.DateSeparator(date))
                    val (importantNotes, regularNotes) = notesForDate.partition { it.isImportant }
                    importantNotes
                        .sortedByDescending { it.createdTime }
                        .forEach { add(NoteListItem.ImportantNote(it)) }
                    val sortedRegular = regularNotes.sortedByDescending { it.createdTime }
                    if (sortedRegular.isNotEmpty()) {
                        add(NoteListItem.NoteStack(sortedRegular, date, date in expandedDates))
                    }
                }
        }
    }
}
