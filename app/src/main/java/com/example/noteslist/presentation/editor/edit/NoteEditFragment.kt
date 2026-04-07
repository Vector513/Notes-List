package com.example.noteslist.presentation.editor.edit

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
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController

class NoteEditFragment : Fragment() {

    private val editViewModel: NoteEditViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            val state by editViewModel.state.collectAsState()

            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            ) {
                NoteEditScreen(
                    state = state,
                    onTitleChange = editViewModel::updateTitle,
                    onTextChange = editViewModel::updateText,
                    onImportantChange = editViewModel::toggleImportant,
                    onIsReadChange = editViewModel::toggleIsRead,
                    onSaveClick = {
                        if (editViewModel.validate()) {
                            editViewModel.saveNote()
                            findNavController().popBackStack()
                        }
                    }
                )
            }
        }
    }
}
