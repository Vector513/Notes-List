package com.example.noteslist.presentation.list

import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

object ExpandedStacksStore {

    private val _expandedDates = MutableStateFlow<Set<LocalDate>>(emptySet())
    val expandedDates: StateFlow<Set<LocalDate>> = _expandedDates

    fun setExpanded(date: LocalDate, expanded: Boolean) {
        _expandedDates.update { if (expanded) it + date else it - date }
    }
}
