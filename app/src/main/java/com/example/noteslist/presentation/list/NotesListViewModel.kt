package com.example.noteslist.presentation.list

import android.os.Parcelable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteslist.domain.Note
import com.example.noteslist.domain.NoteRepository
import com.example.noteslist.domain.SettingsRepository
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotesListViewModel(
    private val repository: NoteRepository,
    private val settingsRepository: SettingsRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _expandedDates = MutableStateFlow(
        savedStateHandle.get<ArrayList<String>>(KEY_EXPANDED)
            ?.map(LocalDate::parse)
            ?.toSet()
            ?: emptySet()
    )

    var scrollState: Parcelable?
        get() = savedStateHandle[KEY_SCROLL]
        set(value) { savedStateHandle[KEY_SCROLL] = value }

    @OptIn(FlowPreview::class)
    val notes: StateFlow<List<NoteListItem>> = combine(
        repository.getNotes(),
        _expandedDates,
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

    fun setStackExpanded(date: LocalDate, expanded: Boolean) {
        _expandedDates.update {
            val updated = if (expanded) it + date else it - date
            savedStateHandle[KEY_EXPANDED] = ArrayList(updated.map(LocalDate::toString))
            updated
        }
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
        const val KEY_SCROLL = "scroll"
        const val KEY_EXPANDED = "expanded_dates"
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
