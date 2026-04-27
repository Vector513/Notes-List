package com.example.noteslist.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteslist.domain.Note
import com.example.noteslist.domain.NoteRepository
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class NotesListViewModel @Inject constructor(
    private val repository: NoteRepository
) : ViewModel() {

    private val _expandedDates = MutableStateFlow<Set<LocalDate>>(emptySet())

    val notes: StateFlow<List<NoteListItem>> = combine(
        repository.getNotes(),
        _expandedDates
    ) { notes, expanded ->
        buildNoteListItems(notes, expanded)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun toggleIsRead(noteId: Long) {
        viewModelScope.launch {
            withContext(NonCancellable) {
                repository.toggleIsRead(noteId)
            }
        }
    }

    fun setStackExpanded(date: LocalDate, expanded: Boolean) {
        _expandedDates.update { if (expanded) it + date else it - date }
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
