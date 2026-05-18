package com.example.noteslist.domain

import com.example.noteslist.data.db.NoteDao
import com.example.noteslist.data.db.toDomain
import com.example.noteslist.data.db.toEntity
import java.time.OffsetDateTime
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class NoteRepositoryImpl @Inject constructor(
    private val dao: NoteDao
) : NoteRepository {

    private val msk = ZoneOffset.ofHours(3)

    override fun getNotes(): Flow<List<Note>> =
        dao.getAllNotes().map { entities -> entities.map { it.toDomain() } }

    override suspend fun addNote(title: String, text: String, isImportant: Boolean) =
        withContext(Dispatchers.IO) {
            dao.insert(
                Note(
                    title = title,
                    text = text,
                    isRead = false,
                    createdTime = OffsetDateTime.now(msk),
                    isImportant = isImportant
                ).toEntity()
            )
        }

    override suspend fun updateNote(
        id: Long,
        title: String,
        text: String,
        isImportant: Boolean,
        isRead: Boolean
    ) = withContext(Dispatchers.IO) {
        dao.updateNote(id, title, text, isImportant, isRead)
    }

    override suspend fun toggleIsRead(noteId: Long) =
        withContext(Dispatchers.IO) {
            dao.toggleIsRead(noteId)
        }
}
