package com.example.noteslist.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import dagger.BindsInstance
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [AppModule::class, ViewModelInitializerModule::class])
interface AppComponent {

    fun notesListComponent(): NotesListComponent.Factory
    fun noteEditorComponent(): NoteEditorComponent.Factory
    fun viewModelFactory(): ViewModelProvider.Factory

    @Component.Factory
    interface Factory {
        fun create(@BindsInstance appContext: Context): AppComponent
    }
}
