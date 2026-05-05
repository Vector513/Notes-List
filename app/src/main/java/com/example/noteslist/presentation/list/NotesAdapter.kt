package com.example.noteslist.presentation.list

import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.domain.Note
import java.time.LocalDate

class NotesAdapter(
    onNoteClick: (Note) -> Unit,
    onNoteLongClick: (Note) -> Unit,
    onExpandChange: (LocalDate, Boolean) -> Unit
) : ListAdapter<NoteListItem, RecyclerView.ViewHolder>(DiffCallback) {

    private val delegates: List<AdapterDelegate> = listOf(
        ImportantNoteDelegate(onNoteClick, onNoteLongClick),
        NoteStackDelegate(onNoteClick, onNoteLongClick, onExpandChange),
        DateSeparatorDelegate()
    )

    private val viewTypes: Map<Int, AdapterDelegate> =
        delegates.associateBy { it.javaClass.name.hashCode() }

    override fun getItemViewType(position: Int): Int =
        delegates.first { it.isForViewType(currentList, position) }.javaClass.name.hashCode()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
        viewTypes.getValue(viewType).onCreateViewHolder(parent)

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) =
        viewTypes.getValue(holder.itemViewType).onBindViewHolder(holder, currentList, position)

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        val notePayloads = payloads
            .filterIsInstance<List<*>>()
            .flatMap { it.filterIsInstance<NoteListPayload>() }
        if (notePayloads.isEmpty()) {
            onBindViewHolder(holder, position)
        } else {
            viewTypes.getValue(holder.itemViewType)
                .onBindViewHolder(holder, currentList, position, notePayloads)
        }
    }
}

private object DiffCallback : DiffUtil.ItemCallback<NoteListItem>() {

    override fun areItemsTheSame(oldItem: NoteListItem, newItem: NoteListItem): Boolean =
        when {
            oldItem is NoteListItem.DateSeparator && newItem is NoteListItem.DateSeparator ->
                oldItem.date == newItem.date
            oldItem is NoteListItem.ImportantNote && newItem is NoteListItem.ImportantNote ->
                oldItem.note.id == newItem.note.id
            oldItem is NoteListItem.NoteStack && newItem is NoteListItem.NoteStack ->
                oldItem.notes.size == newItem.notes.size &&
                        oldItem.notes.zip(newItem.notes).all { (o, n) -> o.id == n.id }
            else -> false
        }

    override fun areContentsTheSame(oldItem: NoteListItem, newItem: NoteListItem): Boolean =
        oldItem == newItem

    override fun getChangePayload(oldItem: NoteListItem, newItem: NoteListItem): List<NoteListPayload>? =
        when {
            oldItem is NoteListItem.ImportantNote && newItem is NoteListItem.ImportantNote -> {
                val onlyIsReadChanged = oldItem.note.copy(isRead = newItem.note.isRead) == newItem.note
                if (onlyIsReadChanged) listOf(NoteListPayload.IsReadChanged(newItem.note.isRead)) else null
            }
            oldItem is NoteListItem.NoteStack && newItem is NoteListItem.NoteStack -> {
                buildList {
                    if (oldItem.notes != newItem.notes) {
                        add(NoteListPayload.NotesContentChanged(newItem.notes))
                    }
                    if (oldItem.isExpanded != newItem.isExpanded) {
                        add(NoteListPayload.ExpandedChanged(newItem.isExpanded))
                    }
                    if (oldItem.stackSpacingDp != newItem.stackSpacingDp ||
                        oldItem.stackMaxVisible != newItem.stackMaxVisible
                    ) {
                        add(NoteListPayload.StackSettingsChanged(newItem.stackSpacingDp, newItem.stackMaxVisible))
                    }
                }.takeIf { it.isNotEmpty() }
            }
            else -> null
        }
}
