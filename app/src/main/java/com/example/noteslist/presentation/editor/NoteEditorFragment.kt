package com.example.noteslist.presentation.editor

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.noteslist.presentation.MainActivity
import com.example.noteslist.presentation.NoteEditorEvent
import com.example.noteslist.presentation.SharedNotesViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

class NoteEditorFragment : Fragment() {

    @Inject
    lateinit var viewModelFactory: ViewModelProvider.Factory

    private val viewModel: NoteEditorViewModel by activityViewModels { viewModelFactory }
    private val sharedNotesViewModel: SharedNotesViewModel by activityViewModels { viewModelFactory }

    private val isDualPane: Boolean
        get() = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    private val onBackPressedCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            viewModel.showDiscardDialog()
        }
    }

    override fun onAttach(context: Context) {
        (requireActivity() as MainActivity).activityComponent
            .noteEditorComponent()
            .create()
            .inject(this)
        super.onAttach(context)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            onBackPressedCallback
        )

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.shouldHandleOnBackPressed.collect { isEnabled ->
                    onBackPressedCallback.isEnabled = isEnabled
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                sharedNotesViewModel.editorEvents.collect { event ->
                    when (event) {
                        is NoteEditorEvent.OpenNote -> viewModel.loadNote(event.note, event.id)
                        is NoteEditorEvent.CreateNote -> viewModel.openNewNote(event.id)
                    }
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            val state by viewModel.state.collectAsState()

            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            ) {
                NoteEditorScreen(
                    state = state,
                    onTitleChange = viewModel::updateTitle,
                    onTextChange = viewModel::updateText,
                    onImportantChange = viewModel::toggleImportant,
                    onIsReadChange = viewModel::toggleIsRead,
                    onSaveClick = {
                        if (viewModel.validate()) {
                            viewModel.saveNote()
                            if (isDualPane) viewModel.resetState()
                            else findNavController().popBackStack()
                        }
                    },
                    onDiscardConfirm = {
                        viewModel.dismissDiscardDialog()
                        if (isDualPane) {
                            viewModel.resetState()
                        } else {
                            findNavController().popBackStack()
                        }
                    },
                    onDiscardDismiss = viewModel::dismissDiscardDialog
                )
            }
        }
    }
}
