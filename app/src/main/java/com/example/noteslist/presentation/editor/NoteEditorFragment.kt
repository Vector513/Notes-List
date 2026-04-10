package com.example.noteslist.presentation.editor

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
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.noteslist.presentation.MainActivity

class NoteEditorFragment : Fragment() {

    private val viewModel: NoteEditorViewModel by viewModels()

    fun createTransferBundle() = viewModel.createTransferBundle()

    private val isDualPane: Boolean
        get() = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val handled = viewModel.onBackPressed(isDualPane)
                    if (!handled) {
                        if (isDualPane) {
                            (requireActivity() as MainActivity)
                                .showEditorFragment(NoteEditorFragment())
                        } else {
                            findNavController().popBackStack()
                        }
                    }
                }
            }
        )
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
                            (requireActivity() as MainActivity)
                                .showEditorFragment(NoteEditorFragment())
                        } else {
                            findNavController().popBackStack()
                        }
                    },
                    onDiscardDismiss = viewModel::dismissDiscardDialog,
                    onExitConfirm = { requireActivity().finish() },
                    onExitDismiss = viewModel::dismissExitDialog
                )
            }
        }
    }
}
