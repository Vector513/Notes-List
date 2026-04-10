package com.example.noteslist.presentation

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import com.example.noteslist.R
import com.example.noteslist.presentation.editor.NoteEditorFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private val isDualPane: Boolean
        get() = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        onBackPressedDispatcher.addCallback(this) {
            MaterialAlertDialogBuilder(this@MainActivity)
                .setTitle(R.string.dialog_exit_title)
                .setMessage(R.string.dialog_exit_message)
                .setPositiveButton(R.string.dialog_exit_positive) { _, _ -> finish() }
                .setNegativeButton(R.string.dialog_exit_negative, null)
                .show()
        }

        setContentView(R.layout.activity_main)

        if (isDualPane) {
            onDualPaneCreated(savedInstanceState)
        } else if (savedInstanceState != null) {
            supportFragmentManager.findFragmentById(R.id.editor_nav_host)?.let {
                supportFragmentManager.beginTransaction().remove(it).commitNow()
            }
        }
    }

    private fun onDualPaneCreated(savedInstanceState: Bundle?) {
        if (savedInstanceState != null) {
            val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
            val transferBundle = navHostFragment
                ?.childFragmentManager
                ?.primaryNavigationFragment
                ?.takeIf { it is NoteEditorFragment }
                ?.let { (it as NoteEditorFragment).createTransferBundle() }

            navHostFragment?.navController?.popBackStack(R.id.notesListFragment, false)

            val editorFragment = NoteEditorFragment().apply {
                if (transferBundle != null) arguments = transferBundle
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.editor_nav_host, editorFragment)
                .commitNow()
        } else if (supportFragmentManager.findFragmentById(R.id.editor_nav_host) == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.editor_nav_host, NoteEditorFragment())
                .commitNow()
        }
    }

    fun showEditorFragment(fragment: NoteEditorFragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.editor_nav_host, fragment)
            .commit()
    }
}
