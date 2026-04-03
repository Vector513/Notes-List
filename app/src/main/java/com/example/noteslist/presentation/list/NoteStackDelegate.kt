package com.example.noteslist.presentation.list

import com.example.noteslist.presentation.view.NoteStackView
import com.example.noteslist.domain.Note

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class NoteStackDelegate : AdapterDelegate {

    override fun isForViewType(items: List<NoteListItem>, position: Int) =
        items[position] is NoteListItem.NoteStack

    override fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val stackView = NoteStackView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT,
                RecyclerView.LayoutParams.WRAP_CONTENT
            )
        }
        return ViewHolder(stackView)
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        items: List<NoteListItem>,
        position: Int
    ) {
        (holder as ViewHolder).bind((items[position] as NoteListItem.NoteStack).notes)
    }

    class ViewHolder(private val stackView: NoteStackView) : RecyclerView.ViewHolder(stackView) {

        private val onNoteClick: (Note) -> Note = { note -> note.also { it.isRead = !it.isRead } }

        init {
            stackView.onExpandChangeListener = { expanded ->
                stackView.isExpanded = expanded
            }
        }

        fun bind(notes: List<Note>) {
            stackView.isExpanded = false
            stackView.setNotes(notes, onNoteClick)
        }
    }
}
