package com.example.noteslist.presentation.list

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.domain.Note
import com.example.noteslist.presentation.view.NoteStackView
import java.time.LocalDate

class NoteStackDelegate(
    private val onNoteClick: (Note) -> Unit,
    private val onNoteLongClick: (Note) -> Unit,
    private val onExpandChange: (LocalDate, Boolean) -> Unit
) : AdapterDelegate {

    var stackSpacingDp: Float = 20f
    var stackMaxVisible: Int = 3

    override fun isForViewType(items: List<NoteListItem>, position: Int) =
        items[position] is NoteListItem.NoteStack

    override fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val stackView = NoteStackView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT,
                RecyclerView.LayoutParams.WRAP_CONTENT
            )
        }
        return ViewHolder(stackView, onNoteClick, onNoteLongClick, onExpandChange)
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        items: List<NoteListItem>,
        position: Int
    ) {
        (holder as ViewHolder).bind(items[position] as NoteListItem.NoteStack, stackSpacingDp, stackMaxVisible)
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        items: List<NoteListItem>,
        position: Int,
        payloads: List<NoteListPayload>
    ) {
        val viewHolder = holder as ViewHolder
        payloads.forEach { payload ->
            when (payload) {
                is NoteListPayload.NotesContentChanged -> viewHolder.updateNotes(payload.notes)
                is NoteListPayload.ExpandedChanged -> viewHolder.updateExpanded(payload.isExpanded)
                is NoteListPayload.StackSettingsChanged -> viewHolder.updateStackSettings(payload.spacingDp, payload.maxVisible)
                else -> Unit
            }
        }
    }

    class ViewHolder(
        private val stackView: NoteStackView,
        private val onNoteClick: (Note) -> Unit,
        private val onNoteLongClick: (Note) -> Unit,
        private val onExpandChange: (LocalDate, Boolean) -> Unit
    ) : RecyclerView.ViewHolder(stackView) {

        private var currentDate: LocalDate? = null

        init {
            stackView.onExpandChangeListener = { expanded ->
                stackView.isExpanded = expanded
                currentDate?.let { onExpandChange(it, expanded) }
            }
        }

        fun bind(item: NoteListItem.NoteStack, spacingDp: Float, maxVisible: Int) {
            currentDate = item.date
            stackView.updateStackConfig(spacingDp, maxVisible)
            stackView.restoreExpanded(item.isExpanded)
            stackView.setNotes(item.notes, onNoteClick, onNoteLongClick)
        }

        fun updateNotes(notes: List<Note>) {
            stackView.setNotes(notes, onNoteClick, onNoteLongClick)
        }

        fun updateExpanded(isExpanded: Boolean) {
            stackView.restoreExpanded(isExpanded)
        }

        fun updateStackSettings(spacingDp: Float, maxVisible: Int) {
            stackView.updateStackConfig(spacingDp, maxVisible)
        }
    }
}
