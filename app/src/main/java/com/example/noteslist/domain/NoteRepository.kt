package com.example.noteslist.domain

import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun getNotes(): Flow<List<Note>>
    suspend fun addNote(title: String, text: String, isImportant: Boolean)
    suspend fun updateNote(id: Long, title: String, text: String, isImportant: Boolean, isRead: Boolean)
    suspend fun toggleIsRead(noteId: Long)
}
