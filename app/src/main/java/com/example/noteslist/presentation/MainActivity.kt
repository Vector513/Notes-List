package com.example.noteslist.presentation

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.R
import com.example.noteslist.domain.NoteRepositoryImpl
import com.example.noteslist.presentation.list.NoteListItem
import com.example.noteslist.presentation.list.NoteListItemDecoration
import com.example.noteslist.presentation.list.NotesAdapter
import java.time.ZoneId

class MainActivity : AppCompatActivity() {
    private val notes = NoteRepositoryImpl.getNotes()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.addItemDecoration(NoteListItemDecoration(this))
        recyclerView.adapter = NotesAdapter(buildNoteListItems())
    }

    private fun buildNoteListItems(): List<NoteListItem> {
        val zone = ZoneId.systemDefault()
        return buildList {
            notes
                .groupBy { it.createdTime.atZoneSameInstant(zone).toLocalDate() }
                .entries
                .sortedByDescending { it.key }
                .forEach { (date, notesForDate) ->
                    add(NoteListItem.DateSeparator(date))
                    val (importantNotes, regularNotes) = notesForDate.partition { it.isImportant }
                    importantNotes
                        .sortedByDescending { it.createdTime }
                        .forEach { add(NoteListItem.ImportantNote(it)) }
                    val sortedRegular = regularNotes.sortedByDescending { it.createdTime }
                    if (sortedRegular.isNotEmpty()) add(NoteListItem.NoteStack(sortedRegular))
                }
        }
    }
}