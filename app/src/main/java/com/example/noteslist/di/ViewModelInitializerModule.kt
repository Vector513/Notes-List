package com.example.noteslist.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.ViewModelInitializer
import com.example.noteslist.domain.NoteRepository
import com.example.noteslist.domain.SettingsRepository
import com.example.noteslist.presentation.SharedNotesViewModel
import com.example.noteslist.presentation.editor.NoteEditorViewModel
import com.example.noteslist.presentation.list.NotesListViewModel
import com.example.noteslist.presentation.settings.SettingsViewModel
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoSet
import javax.inject.Provider

@Module
object ViewModelInitializerModule {

    @Provides
    @IntoSet
    fun provideNotesListViewModelInitializer(
        noteRepository: NoteRepository,
        settingsRepository: SettingsRepository
    ): ViewModelInitializer<*> =
        ViewModelInitializer(NotesListViewModel::class) {
            NotesListViewModel(
                repository = noteRepository,
                settingsRepository = settingsRepository,
                savedStateHandle = createSavedStateHandle()
            )
        }

    @Provides
    @IntoSet
    fun provideNoteEditorViewModelInitializer(
        provider: Provider<NoteEditorViewModel>
    ): ViewModelInitializer<*> =
        ViewModelInitializer(NoteEditorViewModel::class) { provider.get() }

    @Provides
    @IntoSet
    fun provideSharedNotesViewModelInitializer(
        provider: Provider<SharedNotesViewModel>
    ): ViewModelInitializer<*> =
        ViewModelInitializer(SharedNotesViewModel::class) { provider.get() }

    @Provides
    @IntoSet
    fun provideSettingsViewModelInitializer(
        provider: Provider<SettingsViewModel>
    ): ViewModelInitializer<*> =
        ViewModelInitializer(SettingsViewModel::class) { provider.get() }

    @Provides
    fun provideViewModelFactory(
        initializers: Set<@JvmSuppressWildcards ViewModelInitializer<*>>
    ): ViewModelProvider.Factory =
        ViewModelProvider.Factory.from(*initializers.toTypedArray())
}
