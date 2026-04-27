package com.example.noteslist.di

import com.example.noteslist.presentation.list.NotesListFragment
import dagger.Subcomponent

@ScreenScope
@Subcomponent
interface NotesListComponent {

    fun inject(fragment: NotesListFragment)

    @Subcomponent.Factory
    interface Factory {
        fun create(): NotesListComponent
    }
}
