package com.example.noteslist.presentation.list

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.domain.Note
import com.example.noteslist.presentation.view.NoteStackView

class NoteStackDelegate(
    private val onNoteClick: (Note) -> Unit,
    private val onNoteLongClick: (Note) -> Unit
) : AdapterDelegate {

    override fun isForViewType(items: List<NoteListItem>, position: Int) =
        items[position] is NoteListItem.NoteStack

    override fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val stackView = NoteStackView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT,
                RecyclerView.LayoutParams.WRAP_CONTENT
            )
        }
        return ViewHolder(stackView, onNoteClick, onNoteLongClick)
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        items: List<NoteListItem>,
        position: Int
    ) {
        (holder as ViewHolder).bind((items[position] as NoteListItem.NoteStack).notes)
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        items: List<NoteListItem>,
        position: Int,
        payloads: List<NoteListPayload>
    ) {
        val viewHolder = holder as ViewHolder
        payloads.forEach { payload ->
            if (payload is NoteListPayload.NotesContentChanged) {
                viewHolder.updateNotes(payload.notes)
            }
        }
    }

    class ViewHolder(
        private val stackView: NoteStackView,
        private val onNoteClick: (Note) -> Unit,
        private val onNoteLongClick: (Note) -> Unit
    ) : RecyclerView.ViewHolder(stackView) {

        init {
            stackView.onExpandChangeListener = { expanded ->
                stackView.isExpanded = expanded
            }
        }

        fun bind(notes: List<Note>) {
            stackView.isExpanded = false
            stackView.setNotes(notes, onNoteClick, onNoteLongClick)
        }

        fun updateNotes(notes: List<Note>) {
            stackView.setNotes(notes, onNoteClick, onNoteLongClick)
        }
    }
}
