package com.example.noteslist.presentation.list

sealed interface NotesListUiState {
    data object Loading : NotesListUiState
    data class Content(val items: List<NoteListItem>) : NotesListUiState
}
