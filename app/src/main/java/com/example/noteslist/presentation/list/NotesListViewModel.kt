package com.example.noteslist.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteslist.domain.Note
import com.example.noteslist.domain.NoteRepository
import com.example.noteslist.domain.SettingsRepository
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotesListViewModel @Inject constructor(
    private val repository: NoteRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")

    @OptIn(FlowPreview::class)
    fun notes(expandedDates: StateFlow<Set<LocalDate>>): StateFlow<List<NoteListItem>> = combine(
        repository.getNotes(),
        expandedDates,
        _searchQuery.debounce(SEARCH_DEBOUNCE_MS).distinctUntilChanged(),
        settingsRepository.stackSpacing,
        settingsRepository.stackMaxVisible
    ) { notes, expanded, query, spacing, maxVisible ->
        val filteredNotes = if (query.isBlank()) notes
        else notes.filter { it.title.contains(query, ignoreCase = true) }
        buildNoteListItems(filteredNotes, expanded, spacing, maxVisible)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun toggleIsRead(noteId: Long) {
        viewModelScope.launch {
            repository.toggleIsRead(noteId)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    private fun buildNoteListItems(
        notes: List<Note>,
        expandedDates: Set<LocalDate>,
        stackSpacingDp: Float,
        stackMaxVisible: Int
    ): List<NoteListItem> {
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
                        add(
                            NoteListItem.NoteStack(
                                notes = sortedRegular,
                                date = date,
                                isExpanded = date in expandedDates,
                                stackSpacingDp = stackSpacingDp,
                                stackMaxVisible = stackMaxVisible
                            )
                        )
                    }
                }
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
