package com.example.noteslist.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.time.OffsetDateTime

@Parcelize
data class Note(
    val id: Long = System.nanoTime(),
    val title: String,
    val text: String,
    val isRead: Boolean,
    val createdTime: OffsetDateTime = OffsetDateTime.now(),
    val isImportant: Boolean
) : Parcelable
