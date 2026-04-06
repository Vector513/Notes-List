package com.example.noteslist.presentation.list

import com.example.noteslist.presentation.view.NoteStackView
import com.example.noteslist.domain.Note

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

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

    class ViewHolder(
        private val stackView: NoteStackView,
        private val onNoteClick: (Note) -> Unit,
        private val onNoteLongClick: (Note) -> Unit
    ) : RecyclerView.ViewHolder(stackView) {

        private var boundNotes: List<Note> = emptyList()

        init {
            stackView.onExpandChangeListener = { expanded ->
                stackView.isExpanded = expanded
            }
        }

        fun bind(notes: List<Note>) {
            val isSameNotes = boundNotes.size == notes.size &&
                boundNotes.zip(notes).all { (a, b) -> a.id == b.id }
            if (!isSameNotes) {
                stackView.isExpanded = false
            }
            boundNotes = notes
            stackView.setNotes(notes, onNoteClick, onNoteLongClick)
        }
    }
}
