package com.example.noteslist

data class Note(
    val title: String,
    val text: String,
    var isRead: Boolean,
    val createdTime: String,
    val isImportant: Boolean
)
