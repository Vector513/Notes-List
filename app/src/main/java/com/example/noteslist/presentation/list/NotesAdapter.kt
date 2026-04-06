package com.example.noteslist.presentation.list

import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.domain.Note

class NotesAdapter(
    private var items: List<NoteListItem>,
    onNoteClick: (Note) -> Unit,
    onNoteLongClick: (Note) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val delegates: List<AdapterDelegate> = listOf(
        ImportantNoteDelegate(onNoteClick, onNoteLongClick),
        NoteStackDelegate(onNoteClick, onNoteLongClick),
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

    fun updateItems(newItems: List<NoteListItem>) {
        val diff = DiffUtil.calculateDiff(NoteListDiffCallback(items, newItems))
        items = newItems
        diff.dispatchUpdatesTo(this)
    }
}

private class NoteListDiffCallback(
    private val oldList: List<NoteListItem>,
    private val newList: List<NoteListItem>
) : DiffUtil.Callback() {

    override fun getOldListSize() = oldList.size
    override fun getNewListSize() = newList.size

    override fun areItemsTheSame(oldPos: Int, newPos: Int): Boolean {
        val old = oldList[oldPos]
        val new = newList[newPos]
        return when {
            old is NoteListItem.DateSeparator && new is NoteListItem.DateSeparator ->
                old.date == new.date
            old is NoteListItem.ImportantNote && new is NoteListItem.ImportantNote ->
                old.note.id == new.note.id
            old is NoteListItem.NoteStack && new is NoteListItem.NoteStack ->
                old.notes.map { it.id } == new.notes.map { it.id }
            else -> false
        }
    }

    override fun areContentsTheSame(oldPos: Int, newPos: Int) =
        oldList[oldPos] == newList[newPos]
}
