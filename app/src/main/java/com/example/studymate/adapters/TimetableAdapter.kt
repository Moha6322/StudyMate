package com.example.studymate.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.studymate.R
import com.example.studymate.data.TimetableEntry
import com.example.studymate.util.DateUtils

/** The timetable list contains three kinds of rows. */
sealed class TimetableRow {
    data class Header(val day: Int) : TimetableRow()             // "Monday"
    data class Entry(val entry: TimetableEntry) : TimetableRow() // one class
    object Empty : TimetableRow()                                // "No classes"
}

class TimetableAdapter(
    private var rows: List<TimetableRow>,
    private val onEdit: (TimetableEntry) -> Unit,
    private val onDelete: (TimetableEntry) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ENTRY = 1
        private const val TYPE_EMPTY = 2
    }

    class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDayName: TextView = view.findViewById(R.id.tvDayName)
    }

    class EntryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvSubject: TextView = view.findViewById(R.id.tvClassSubject)
        val tvTime: TextView = view.findViewById(R.id.tvClassTime)
        val tvRoom: TextView = view.findViewById(R.id.tvClassRoom)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    class EmptyViewHolder(view: View) : RecyclerView.ViewHolder(view)

    fun updateData(newRows: List<TimetableRow>) {
        rows = newRows
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = rows.size

    override fun getItemViewType(position: Int): Int = when (rows[position]) {
        is TimetableRow.Header -> TYPE_HEADER
        is TimetableRow.Entry -> TYPE_ENTRY
        is TimetableRow.Empty -> TYPE_EMPTY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderViewHolder(inflater.inflate(R.layout.item_day_header, parent, false))
            TYPE_ENTRY -> EntryViewHolder(inflater.inflate(R.layout.item_timetable, parent, false))
            else -> EmptyViewHolder(inflater.inflate(R.layout.item_no_classes, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is TimetableRow.Header -> {
                (holder as HeaderViewHolder).tvDayName.text = DateUtils.DAYS[row.day - 1]
            }
            is TimetableRow.Entry -> {
                val h = holder as EntryViewHolder
                val context = h.itemView.context
                val e = row.entry
                h.tvSubject.text = e.subject
                h.tvTime.text = context.getString(R.string.time_format, e.startTime, e.endTime)
                h.tvRoom.text = context.getString(R.string.room_format, e.room)
                h.btnEdit.setOnClickListener { onEdit(e) }
                h.btnDelete.setOnClickListener { onDelete(e) }
            }
            is TimetableRow.Empty -> {
                // Nothing to bind: the layout is fixed text
            }
        }
    }
}
