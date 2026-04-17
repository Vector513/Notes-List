package com.example.noteslist.domain

import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun getNotes(): Flow<List<Note>>
    fun addNote(title: String, text: String, isImportant: Boolean)
    fun updateNote(id: Long, title: String, text: String, isImportant: Boolean, isRead: Boolean)
    fun toggleIsRead(noteId: Long)
}
