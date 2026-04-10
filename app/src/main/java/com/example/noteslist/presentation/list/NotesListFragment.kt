package com.example.noteslist.presentation.list

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.R
import com.example.noteslist.databinding.FragmentNotesListBinding
import com.example.noteslist.domain.Note
import com.example.noteslist.presentation.MainActivity
import com.example.noteslist.presentation.ScreenArgs
import com.example.noteslist.presentation.editor.NoteEditorFragment
import dev.androidbroadcast.vbpd.viewBinding
import kotlinx.coroutines.launch

class NotesListFragment : Fragment(R.layout.fragment_notes_list) {

    private val viewModel: NotesListViewModel by viewModels()
    private val binding by viewBinding(FragmentNotesListBinding::bind)
    private lateinit var adapter: NotesAdapter

    private val isDualPane: Boolean
        get() = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = NotesAdapter(
            onNoteClick = { note -> navigateToEditor(note) },
            onNoteLongClick = { note -> viewModel.toggleIsRead(note.id) }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.addItemDecoration(NoteListItemDecoration(requireContext()))
        binding.recyclerView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.notes.collect { items ->
                    adapter.submitList(items)
                }
            }
        }

        binding.fab.setOnClickListener { navigateToCreate() }

        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0) binding.fab.hide()
                else if (dy < 0) binding.fab.show()
            }
        })
    }

    private fun navigateToCreate() {
        if (isDualPane) {
            (requireActivity() as MainActivity).showEditorFragment(NoteEditorFragment())
        } else {
            findNavController().navigate(R.id.action_list_to_editor)
        }
    }

    private fun navigateToEditor(note: Note) {
        if (isDualPane) {
            val fragment = NoteEditorFragment().apply {
                arguments = bundleOf(ScreenArgs.EDITOR_ARG_NOTE to note)
            }
            (requireActivity() as MainActivity).showEditorFragment(fragment)
        } else {
            findNavController().navigate(
                R.id.action_list_to_editor,
                bundleOf(ScreenArgs.EDITOR_ARG_NOTE to note)
            )
        }
    }
}
