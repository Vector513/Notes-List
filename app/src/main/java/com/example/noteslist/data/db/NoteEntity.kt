package com.example.noteslist.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val text: String,
    val isRead: Boolean,
    val createdTime: String,
    val isImportant: Boolean
)
