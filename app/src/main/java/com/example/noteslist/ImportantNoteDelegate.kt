package com.example.noteslist

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class ImportantNoteDelegate : AdapterDelegate {

    override fun isForViewType(items: List<NoteListItem>, position: Int) =
        items[position] is NoteListItem.ImportantNote

    override fun getViewType() = VIEW_TYPE

    override fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val noteView = NoteView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT,
                RecyclerView.LayoutParams.WRAP_CONTENT
            )
            val h = 12.dp.toInt()
            setPadding(h, 0, h, 0)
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

    companion object {
        const val VIEW_TYPE = 1
    }
}
