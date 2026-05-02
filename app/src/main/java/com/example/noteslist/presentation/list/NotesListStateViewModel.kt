package com.example.noteslist.presentation.list

import android.os.Parcelable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class NotesListStateViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    var scrollState: Parcelable?
        get() = savedStateHandle[KEY_SCROLL]
        set(value) { savedStateHandle[KEY_SCROLL] = value }

    private val _expandedDates = MutableStateFlow<Set<LocalDate>>(emptySet())
    val expandedDates: StateFlow<Set<LocalDate>> = _expandedDates

    fun setStackExpanded(date: LocalDate, expanded: Boolean) {
        _expandedDates.update { if (expanded) it + date else it - date }
    }

    private companion object {
        const val KEY_SCROLL = "scroll"
    }
}
