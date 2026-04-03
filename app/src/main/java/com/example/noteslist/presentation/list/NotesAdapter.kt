package com.example.noteslist.presentation.list

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class NotesAdapter(private val items: List<NoteListItem>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val delegates: List<AdapterDelegate> = listOf(
        ImportantNoteDelegate(),
        NoteStackDelegate(),
        DateSeparatorDelegate()
    )

    private val viewTypes: Map<Int, AdapterDelegate> =
        delegates.associateBy { it.javaClass.name.hashCode() }

    override fun getItemViewType(position: Int): Int =
        delegates.first { it.isForViewType(items, position) }.javaClass.name.hashCode()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
        viewTypes.getValue(viewType).onCreateViewHolder(parent)

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) =
        viewTypes.getValue(holder.itemViewType).onBindViewHolder(holder, items, position)

    override fun getItemCount() = items.size
}
