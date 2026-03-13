package com.example.noteslist

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    private val notes = NoteRepository.getNotes()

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
        recyclerView.adapter = NotesAdapter(buildNoteListItems())
    }

    private fun buildNoteListItems(): List<NoteListItem> {
        val (importantNotes, regularNotes) = notes.partition { it.isImportant }
        return buildList {
            importantNotes.mapTo(this) { NoteListItem.ImportantNote(it) }
            val sortedRegular = regularNotes.sortedByDescending { it.createdTime }
            if (sortedRegular.isNotEmpty()) add(NoteListItem.NoteStack(sortedRegular))
        }
    }
}
