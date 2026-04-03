package com.example.noteslist.domain

interface NoteRepository {
    fun getNotes(): List<Note>
}
