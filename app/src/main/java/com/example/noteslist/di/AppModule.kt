package com.example.noteslist.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.noteslist.data.appDataStore
import androidx.room.Room
import com.example.noteslist.data.db.NoteDao
import com.example.noteslist.data.db.NotesDatabase
import com.example.noteslist.domain.NoteRepository
import com.example.noteslist.domain.NoteRepositoryImpl
import com.example.noteslist.domain.SettingsRepository
import com.example.noteslist.domain.SettingsRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindNoteRepository(impl: NoteRepositoryImpl): NoteRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    companion object {

        @Provides
        @Singleton
        fun provideDataStore(context: Context): DataStore<Preferences> =
            context.appDataStore

        @Provides
        @Singleton
        fun provideNotesDatabase(context: Context): NotesDatabase =
            Room.databaseBuilder(context, NotesDatabase::class.java, "notes.db").build()

        @Provides
        @Singleton
        fun provideNoteDao(db: NotesDatabase): NoteDao = db.noteDao()
    }
}
