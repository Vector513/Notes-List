package com.example.noteslist

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

interface AdapterDelegate {
    fun isForViewType(items: List<NoteListItem>, position: Int): Boolean
    fun getViewType(): Int
    fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder
    fun onBindViewHolder(holder: RecyclerView.ViewHolder, items: List<NoteListItem>, position: Int)
}
