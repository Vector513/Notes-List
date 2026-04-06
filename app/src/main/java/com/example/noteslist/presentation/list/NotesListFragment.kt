package com.example.noteslist.presentation.list

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.R
import com.example.noteslist.domain.Note
import com.example.noteslist.presentation.NotesViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.time.ZoneId

class NotesListFragment : Fragment(R.layout.fragment_notes_list) {

    private val viewModel: NotesViewModel by activityViewModels()
    private lateinit var adapter: NotesAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = NotesAdapter(
            items = buildNoteListItems(viewModel.notes.value),
            onNoteClick = { note -> navigateToEditor(note) },
            onNoteLongClick = { note ->
                viewModel.toggleIsRead(note.id)
                adapter.updateItems(buildNoteListItems(viewModel.notes.value))
            }
        )

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.addItemDecoration(NoteListItemDecoration(requireContext()))
        recyclerView.adapter = adapter

        val fab = view.findViewById<FloatingActionButton>(R.id.fab)
        fab.setOnClickListener {
            findNavController().navigate(R.id.action_list_to_create)
        }

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy != 0) fab.hide()
            }

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE) fab.show()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        adapter.updateItems(buildNoteListItems(viewModel.notes.value))
    }

    private fun navigateToEditor(note: Note) {
        findNavController().navigate(
            R.id.action_list_to_edit,
            bundleOf("note" to note)
        )
    }

    private fun buildNoteListItems(notes: List<Note>): List<NoteListItem> {
        val zone = ZoneId.systemDefault()
        return buildList {
            notes
                .groupBy { it.createdTime.atZoneSameInstant(zone).toLocalDate() }
                .entries
                .sortedByDescending { it.key }
                .forEach { (date, notesForDate) ->
                    add(NoteListItem.DateSeparator(date))
                    val (importantNotes, regularNotes) = notesForDate.partition { it.isImportant }
                    importantNotes
                        .sortedByDescending { it.createdTime }
                        .forEach { add(NoteListItem.ImportantNote(it)) }
                    val sortedRegular = regularNotes.sortedByDescending { it.createdTime }
                    if (sortedRegular.isNotEmpty()) add(NoteListItem.NoteStack(sortedRegular))
                }
        }
    }
}
