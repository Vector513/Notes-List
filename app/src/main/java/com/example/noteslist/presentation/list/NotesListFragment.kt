package com.example.noteslist.presentation.list

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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
import com.example.noteslist.presentation.settings.SettingsViewModel
import dev.androidbroadcast.vbpd.viewBinding
import javax.inject.Inject
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class NotesListFragment : Fragment(R.layout.fragment_notes_list) {

    @Inject
    lateinit var viewModelFactory: ViewModelProvider.Factory

    private val viewModel: NotesListViewModel by viewModels { viewModelFactory }
    private val sharedNotesViewModel: SharedNotesViewModel by activityViewModels { viewModelFactory }
    private val stateViewModel: NotesListStateViewModel by activityViewModels { viewModelFactory }
    private val settingsViewModel: SettingsViewModel by viewModels { viewModelFactory }
    private val binding by viewBinding(FragmentNotesListBinding::bind)
    private lateinit var adapter: NotesAdapter

    private val isDualPane: Boolean
        get() = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    private var hasResumed = false

    override fun onAttach(context: Context) {
        NotesApp.appComponent.notesListComponent().create().inject(this)
        super.onAttach(context)
    }

    override fun onResume() {
        super.onResume()
        hasResumed = true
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
            onExpandChange = { date, expanded -> stateViewModel.setStackExpanded(date, expanded) }
        )

        adapter.stateRestorationPolicy = RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.addItemDecoration(NoteListItemDecoration(requireContext()))
        binding.recyclerView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.notes(stateViewModel.expandedDates).collect { items ->
                        adapter.submitList(items) {
                            if (items.isNotEmpty()) {
                                stateViewModel.scrollState?.let { state ->
                                    binding.recyclerView.layoutManager?.onRestoreInstanceState(state)
                                    stateViewModel.scrollState = null
                                }
                            }
                        }
                    }
                }
                launch {
                    combine(
                        settingsViewModel.stackSpacing,
                        settingsViewModel.stackMaxVisible
                    ) { spacing, maxVisible -> spacing to maxVisible }
                        .collect { (spacing, maxVisible) ->
                            adapter.updateStackSettings(spacing, maxVisible)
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
        if (hasResumed) {
            stateViewModel.scrollState = binding.recyclerView.layoutManager?.onSaveInstanceState()
        }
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
