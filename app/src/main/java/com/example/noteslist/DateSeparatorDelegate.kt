package com.example.noteslist

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class DateSeparatorDelegate : AdapterDelegate {

    override fun isForViewType(items: List<NoteListItem>, position: Int) =
        items[position] is NoteListItem.DateSeparator

    override fun getViewType() = VIEW_TYPE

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

        fun bind(date: LocalDate) {
            val today = LocalDate.now()
            view.text = when (date) {
                today -> "Сегодня"
                today.minusDays(1) -> "Вчера"
                else -> date.format(formatter)
            }
        }
    }

    companion object {
        const val VIEW_TYPE = 3
    }
}
