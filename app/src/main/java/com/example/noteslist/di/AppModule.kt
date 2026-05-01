package com.example.noteslist.di

import android.content.Context
import androidx.room.Room
import com.example.noteslist.domain.SettingsRepositoryImpl
import com.example.noteslist.data.db.NoteDao
import com.example.noteslist.data.db.NotesDatabase
import com.example.noteslist.domain.NoteRepository
import com.example.noteslist.domain.NoteRepositoryImpl
import com.example.noteslist.domain.SettingsRepository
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
        fun provideNotesDatabase(context: Context): NotesDatabase =
            Room.databaseBuilder(context, NotesDatabase::class.java, "notes.db").build()

        @Provides
        @Singleton
        fun provideNoteDao(db: NotesDatabase): NoteDao = db.noteDao()
    }
}
