package com.example.noteslist.presentation.list

import android.os.Parcelable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

class NotesListStateViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    var scrollState: Parcelable?
        get() = savedStateHandle[KEY_SCROLL]
        set(value) { savedStateHandle[KEY_SCROLL] = value }

    private companion object {
        const val KEY_SCROLL = "scroll"
    }
}
