package com.example.noteslist.di

import com.example.noteslist.presentation.editor.NoteEditorFragment
import dagger.Subcomponent

@ScreenScope
@Subcomponent
interface NoteEditorComponent {

    fun inject(fragment: NoteEditorFragment)

    @Subcomponent.Factory
    interface Factory {
        fun create(): NoteEditorComponent
    }
}
