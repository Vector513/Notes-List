package com.example.noteslist.presentation.list

import com.example.noteslist.presentation.view.DpProvider

import android.content.Context
import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class NoteListItemDecoration(
    private val context: Context
) : RecyclerView.ItemDecoration(), DpProvider {

    override fun getContext(): Context = context

    private val horizontalOffset = 12.dp.toInt()

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        outRect.left = horizontalOffset
        outRect.right = horizontalOffset
    }
}
