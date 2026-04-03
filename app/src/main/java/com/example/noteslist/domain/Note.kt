package com.example.noteslist.domain

import java.time.OffsetDateTime

data class Note(
    val title: String,
    val text: String,
    var isRead: Boolean,
    val createdTime: OffsetDateTime = OffsetDateTime.now(),
    val isImportant: Boolean
)
