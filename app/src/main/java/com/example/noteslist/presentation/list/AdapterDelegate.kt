package com.example.noteslist.presentation.list

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

interface AdapterDelegate {
    fun isForViewType(items: List<NoteListItem>, position: Int): Boolean
    fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder
    fun onBindViewHolder(holder: RecyclerView.ViewHolder, items: List<NoteListItem>, position: Int)
    fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        items: List<NoteListItem>,
        position: Int,
        payloads: List<NoteListPayload>
    ) = onBindViewHolder(holder, items, position)
}
