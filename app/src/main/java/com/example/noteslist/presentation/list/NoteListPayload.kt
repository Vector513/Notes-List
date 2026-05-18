package com.example.noteslist.presentation.list

import com.example.noteslist.domain.Note

sealed class NoteListPayload {
    data class IsReadChanged(val isRead: Boolean) : NoteListPayload()
    data class NotesContentChanged(val notes: List<Note>) : NoteListPayload()
    data class ExpandedChanged(val isExpanded: Boolean) : NoteListPayload()
    data class StackSettingsChanged(val spacingDp: Float, val maxVisible: Int) : NoteListPayload()
}
