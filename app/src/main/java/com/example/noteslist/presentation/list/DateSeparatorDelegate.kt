package com.example.noteslist.presentation.list

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.noteslist.R
import com.example.noteslist.presentation.view.DateSeparatorView
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class DateSeparatorDelegate : AdapterDelegate {

    override fun isForViewType(items: List<NoteListItem>, position: Int) =
        items[position] is NoteListItem.DateSeparator

    override fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val view = DateSeparatorView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT,
                RecyclerView.LayoutParams.WRAP_CONTENT
            )
        }
        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        items: List<NoteListItem>,
        position: Int
    ) {
        (holder as ViewHolder).bind((items[position] as NoteListItem.DateSeparator).date)
    }

    class ViewHolder(private val view: DateSeparatorView) : RecyclerView.ViewHolder(view) {

        private val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
        private val today = LocalDate.now()
        private val yesterday = today.minusDays(1)

        fun bind(date: LocalDate) {
            view.text = when (date) {
                today -> view.context.getString(R.string.date_today)
                yesterday -> view.context.getString(R.string.date_yesterday)
                else -> date.format(formatter)
            }
        }
    }
}
