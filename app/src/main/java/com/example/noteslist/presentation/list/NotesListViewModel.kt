package com.example.noteslist.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteslist.domain.Note
import com.example.noteslist.domain.NoteRepositoryImpl
import java.time.ZoneId
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class NotesListViewModel : ViewModel() {

    val notes: StateFlow<List<NoteListItem>> = NoteRepositoryImpl.getNotes()
        .map { notes -> buildNoteListItems(notes) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun toggleIsRead(noteId: Long) {
        NoteRepositoryImpl.toggleIsRead(noteId)
    }

    private fun buildNoteListItems(notes: List<Note>): List<NoteListItem> {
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
                    if (sortedRegular.isNotEmpty()) add(NoteListItem.NoteStack(sortedRegular))
                }
        }
    }
}
