package com.example.noteslist.data.db

import com.example.noteslist.domain.Note
import java.time.OffsetDateTime

fun NoteEntity.toDomain() = Note(
    id = id,
    title = title,
    text = text,
    isRead = isRead,
    createdTime = OffsetDateTime.parse(createdTime),
    isImportant = isImportant
)

fun Note.toEntity() = NoteEntity(
    id = id,
    title = title,
    text = text,
    isRead = isRead,
    createdTime = createdTime.toString(),
    isImportant = isImportant
)
