package com.example.noteslist.presentation.editor.create

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.noteslist.presentation.NotesViewModel

class NoteCreateFragment : Fragment() {

    private val notesViewModel: NotesViewModel by activityViewModels()
    private val createViewModel: NoteCreateViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            val state by createViewModel.state.collectAsState()

            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            ) {
                NoteCreateScreen(
                    state = state,
                    onTitleChange = createViewModel::updateTitle,
                    onTextChange = createViewModel::updateText,
                    onImportantChange = createViewModel::toggleImportant,
                    onAddClick = {
                        if (createViewModel.validate()) {
                            notesViewModel.addNote(state.title, state.text, state.isImportant)
                            findNavController().popBackStack()
                        }
                    }
                )
            }
        }
    }
}
