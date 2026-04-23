package com.example.noteslist.di

import androidx.lifecycle.ViewModelProvider
import dagger.Subcomponent

@ActivityScope
@Subcomponent(modules = [ViewModelInitializerModule::class])
interface ActivityComponent {

    val viewModelFactory: ViewModelProvider.Factory

    fun notesListComponent(): NotesListComponent.Factory
    fun noteEditorComponent(): NoteEditorComponent.Factory

    @Subcomponent.Factory
    interface Factory {
        fun create(): ActivityComponent
    }
}
