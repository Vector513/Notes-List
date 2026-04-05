package com.example.noteslist.presentation.editor.edit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.platform.ComposeView
import androidx.core.os.BundleCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.noteslist.domain.Note
import com.example.noteslist.presentation.NotesViewModel

class NoteEditFragment : Fragment() {

    private val viewModel: NotesViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            val note = BundleCompat.getParcelable(requireArguments(), "note", Note::class.java)
                ?: return@setContent

            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            ) {
                NoteEditScreen(
                    note = note,
                    onSave = { title, text, isImportant, isRead ->
                        viewModel.updateNote(note.id, title, text, isImportant, isRead)
                        findNavController().popBackStack()
                    }
                )
            }
        }
    }
}
