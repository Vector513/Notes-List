package com.example.noteslist

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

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

        val noteStackView = findViewById<NoteStackView>(R.id.noteStackView)
        noteStackView.onExpandChangeListener = { expanded ->
            noteStackView.isExpanded = expanded
        }
        noteStackView.setNotes(notes.subList(0, 3).sortedByDescending { it.createdTime }) { note ->
            note.isRead = !note.isRead
            note
        }
    }
}
