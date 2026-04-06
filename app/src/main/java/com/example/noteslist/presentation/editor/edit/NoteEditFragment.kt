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
import androidx.core.os.BundleCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.noteslist.domain.Note
import com.example.noteslist.presentation.NotesViewModel

class NoteEditFragment : Fragment() {

    private val notesViewModel: NotesViewModel by activityViewModels()
    private val editViewModel: NoteEditViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            val note = BundleCompat.getParcelable(requireArguments(), "note", Note::class.java)
                ?: return
            editViewModel.initFromNote(note)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            val state by editViewModel.state.collectAsState()
            val noteId = BundleCompat.getParcelable(requireArguments(), "note", Note::class.java)?.id
                ?: return@setContent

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
                            notesViewModel.updateNote(
                                noteId, state.title, state.text, state.isImportant, state.isRead
                            )
                            findNavController().popBackStack()
                        }
                    }
                )
            }
        }
    }
}
