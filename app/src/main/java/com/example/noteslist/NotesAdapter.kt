package com.example.noteslist

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class NotesAdapter(private val items: List<NoteListItem>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val delegates: List<AdapterDelegate> = listOf(
        ImportantNoteDelegate(),
        NoteStackDelegate(),
        DateSeparatorDelegate()
    )

    override fun getItemViewType(position: Int): Int =
        delegates.first { it.isForViewType(items, position) }.getViewType()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
        delegates.first { it.getViewType() == viewType }.onCreateViewHolder(parent)

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) =
        delegates.first { it.getViewType() == holder.itemViewType }.onBindViewHolder(holder, items, position)

    override fun getItemCount() = items.size
}
