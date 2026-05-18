package com.example.noteslist

import android.app.Application
import com.example.noteslist.di.AppComponent
import com.example.noteslist.di.DaggerAppComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NotesApp : Application() {

    private val applicationScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    companion object {
        lateinit var appComponent: AppComponent
            private set
    }

    override fun onCreate() {
        super.onCreate()
        appComponent = DaggerAppComponent.factory().create(applicationContext)
        applicationScope.launch {
            appComponent.demoNotesSeeder().seedIfNeeded()
        }
    }
}
