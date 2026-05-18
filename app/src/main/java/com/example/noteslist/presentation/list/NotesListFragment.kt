package com.example.noteslist.presentation.list

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.R
import com.example.noteslist.databinding.FragmentNotesListBinding
import com.example.noteslist.NotesApp
import com.example.noteslist.domain.Note
import com.example.noteslist.presentation.SharedNotesViewModel
import com.example.noteslist.presentation.settings.SettingsBottomSheet
import dev.androidbroadcast.vbpd.viewBinding
import javax.inject.Inject

import kotlinx.coroutines.launch

class NotesListFragment : Fragment(R.layout.fragment_notes_list) {

    @Inject
    lateinit var viewModelFactory: ViewModelProvider.Factory

    private val viewModel: NotesListViewModel by viewModels { viewModelFactory }
    private val sharedNotesViewModel: SharedNotesViewModel by activityViewModels { viewModelFactory }
    private val binding by viewBinding(FragmentNotesListBinding::bind)
    private lateinit var adapter: NotesAdapter

    private val isDualPane: Boolean
        get() = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    override fun onAttach(context: Context) {
        NotesApp.appComponent.notesListComponent().create().inject(this)
        super.onAttach(context)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            v.updatePadding(top = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top)
            if (!insets.isVisible(WindowInsetsCompat.Type.ime())) {
                binding.searchEditText.clearFocus()
            }
            insets
        }

        adapter = NotesAdapter(
            onNoteClick = { note -> navigateToEditor(note) },
            onNoteLongClick = { note -> viewModel.toggleIsRead(note.id) },
            onExpandChange = { date, expanded -> viewModel.setStackExpanded(date, expanded) }
        )

        adapter.stateRestorationPolicy = RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.addItemDecoration(NoteListItemDecoration(requireContext()))
        binding.recyclerView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState
                    .collect { state ->
                        when (state) {
                            NotesListUiState.Loading -> showShimmer()
                            is NotesListUiState.Content -> {
                                hideShimmer()
                                adapter.submitList(state.items) {
                                    if (state.items.isNotEmpty()) {
                                        viewModel.scrollState?.let { saved ->
                                            binding.recyclerView.layoutManager?.onRestoreInstanceState(saved)
                                            viewModel.scrollState = null
                                        }
                                    }
                                }
                            }
                        }
                    }
            }
        }

        binding.searchEditText.doOnTextChanged { text, _, _, _ ->
            viewModel.updateSearchQuery(text?.toString() ?: "")
        }

        binding.fab.setOnClickListener { navigateToCreate() }

        binding.settingsButton.setOnClickListener {
            SettingsBottomSheet().show(parentFragmentManager, SettingsBottomSheet.TAG)
        }

        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0) binding.fab.hide()
                else if (dy < 0) binding.fab.show()
            }
        })
    }

    override fun onStop() {
        super.onStop()
        viewModel.scrollState = binding.recyclerView.layoutManager?.onSaveInstanceState()
    }

    private fun showShimmer() {
        binding.shimmerLayout.visibility = View.VISIBLE
        binding.shimmerLayout.startShimmer()
        binding.recyclerView.visibility = View.GONE
    }

    private fun hideShimmer() {
        if (binding.shimmerLayout.isVisible) {
            binding.shimmerLayout.stopShimmer()
            binding.shimmerLayout.visibility = View.GONE
        }
        binding.recyclerView.visibility = View.VISIBLE
    }

    private fun navigateToCreate() {
        sharedNotesViewModel.createNote()
        if (!isDualPane) findNavController().navigate(R.id.action_list_to_editor)
    }

    private fun navigateToEditor(note: Note) {
        sharedNotesViewModel.openNote(note)
        if (!isDualPane) findNavController().navigate(R.id.action_list_to_editor)
    }
}
