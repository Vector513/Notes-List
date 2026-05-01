package com.example.noteslist.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Query("SELECT * FROM notes")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<NoteEntity>)

    @Query("UPDATE notes SET title = :title, text = :text, isImportant = :isImportant, isRead = :isRead WHERE id = :id")
    suspend fun updateNote(id: Long, title: String, text: String, isImportant: Boolean, isRead: Boolean)

    @Query("UPDATE notes SET isRead = CASE WHEN isRead = 1 THEN 0 ELSE 1 END WHERE id = :id")
    suspend fun toggleIsRead(id: Long)

    @Query("SELECT COUNT(*) FROM notes")
    suspend fun count(): Int
}
