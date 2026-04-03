package com.example.noteslist.presentation.view

import android.content.Context

interface DpProvider {
    fun getContext(): Context

    val Int.dp: Float
        get() = this * getContext().resources.displayMetrics.density

    val Float.dp: Float
        get() = this * getContext().resources.displayMetrics.density
}
