package com.example.noteslist.presentation.list

import com.example.noteslist.presentation.view.NoteView
import com.example.noteslist.domain.Note

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class ImportantNoteDelegate : AdapterDelegate {

    override fun isForViewType(items: List<NoteListItem>, position: Int) =
        items[position] is NoteListItem.ImportantNote

    override fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val noteView = NoteView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT,
                RecyclerView.LayoutParams.WRAP_CONTENT
            )
        }
        return ViewHolder(noteView)
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        items: List<NoteListItem>,
        position: Int
    ) {
        (holder as ViewHolder).bind((items[position] as NoteListItem.ImportantNote).note)
    }

    class ViewHolder(private val noteView: NoteView) : RecyclerView.ViewHolder(noteView) {

        init {
            noteView.onNoteClickListener = { n -> n.also { it.isRead = !it.isRead } }
        }

        fun bind(note: Note) {
            noteView.note = note
        }
    }
}
