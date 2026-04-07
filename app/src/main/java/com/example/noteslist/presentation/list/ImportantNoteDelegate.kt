package com.example.noteslist.presentation.list

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.domain.Note
import com.example.noteslist.presentation.view.NoteView

class ImportantNoteDelegate(
    private val onNoteClick: (Note) -> Unit,
    private val onNoteLongClick: (Note) -> Unit
) : AdapterDelegate {

    override fun isForViewType(items: List<NoteListItem>, position: Int) =
        items[position] is NoteListItem.ImportantNote

    override fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val noteView = NoteView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT,
                RecyclerView.LayoutParams.WRAP_CONTENT
            )
        }
        return ViewHolder(noteView, onNoteClick, onNoteLongClick)
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        items: List<NoteListItem>,
        position: Int
    ) {
        (holder as ViewHolder).bind((items[position] as NoteListItem.ImportantNote).note)
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        items: List<NoteListItem>,
        position: Int,
        payloads: List<NoteListPayload>
    ) {
        val viewHolder = holder as ViewHolder
        payloads.forEach { payload ->
            if (payload is NoteListPayload.IsReadChanged) {
                viewHolder.bind((items[position] as NoteListItem.ImportantNote).note)
            }
        }
    }

    class ViewHolder(
        private val noteView: NoteView,
        onNoteClick: (Note) -> Unit,
        onNoteLongClick: (Note) -> Unit
    ) : RecyclerView.ViewHolder(noteView) {

        init {
            noteView.onNoteClickListener = onNoteClick
            noteView.onNoteLongClickListener = onNoteLongClick
        }

        fun bind(note: Note) {
            noteView.note = note
        }
    }
}
