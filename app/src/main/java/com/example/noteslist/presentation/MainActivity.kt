package com.example.noteslist.presentation

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.example.noteslist.NotesApp
import com.example.noteslist.R
import com.example.noteslist.di.ActivityComponent
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    lateinit var activityComponent: ActivityComponent
        private set

    private val isDualPane: Boolean
        get() = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    override fun onCreate(savedInstanceState: Bundle?) {
        activityComponent = (application as NotesApp).appComponent
            .activityComponent()
            .create()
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

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        val targetId = if (isDualPane) R.id.dualPaneFragment else R.id.notesListFragment

        val navGraph = navController.navInflater.inflate(R.navigation.nav_graph)
        navGraph.setStartDestination(targetId)
        navController.setGraph(navGraph, null)

        if (savedInstanceState != null) {
            val savedOrientation = savedInstanceState.getInt(KEY_ORIENTATION, -1)
            if (savedOrientation != resources.configuration.orientation) {
                navController.navigate(
                    targetId, null,
                    NavOptions.Builder()
                        .setPopUpTo(navController.graph.id, true)
                        .build()
                )
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_ORIENTATION, resources.configuration.orientation)
    }

    companion object {
        private const val KEY_ORIENTATION = "orientation"
    }
}
