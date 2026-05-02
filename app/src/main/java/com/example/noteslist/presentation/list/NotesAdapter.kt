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

    private val noteStackDelegate = NoteStackDelegate(onNoteClick, onNoteLongClick, onExpandChange)

    private val delegates: List<AdapterDelegate> = listOf(
        ImportantNoteDelegate(onNoteClick, onNoteLongClick),
        noteStackDelegate,
        DateSeparatorDelegate()
    )

    private val viewTypes: Map<Int, AdapterDelegate> =
        delegates.associateBy { it.javaClass.name.hashCode() }

    fun updateStackSettings(spacingDp: Float, maxVisible: Int) {
        noteStackDelegate.stackSpacingDp = spacingDp
        noteStackDelegate.stackMaxVisible = maxVisible
        val payload = NoteListPayload.StackSettingsChanged(spacingDp, maxVisible)
        currentList.forEachIndexed { index, item ->
            if (item is NoteListItem.NoteStack) notifyItemChanged(index, payload)
        }
    }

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
        val notePayloads = payloads.filterIsInstance<NoteListPayload>()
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

    override fun getChangePayload(oldItem: NoteListItem, newItem: NoteListItem): Any? =
        when {
            oldItem is NoteListItem.ImportantNote && newItem is NoteListItem.ImportantNote -> {
                val onlyIsReadChanged = oldItem.note.copy(isRead = newItem.note.isRead) == newItem.note
                if (onlyIsReadChanged) NoteListPayload.IsReadChanged(newItem.note.isRead) else null
            }
            oldItem is NoteListItem.NoteStack && newItem is NoteListItem.NoteStack ->
                if (oldItem.isExpanded != newItem.isExpanded &&
                    oldItem.notes.zip(newItem.notes).all { (o, n) -> o == n }
                ) {
                    NoteListPayload.ExpandedChanged(newItem.isExpanded)
                } else {
                    NoteListPayload.NotesContentChanged(newItem.notes)
                }
            else -> null
        }
}
