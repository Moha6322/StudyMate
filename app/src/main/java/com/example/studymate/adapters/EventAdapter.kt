package com.example.studymate.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.studymate.R
import com.example.studymate.data.CalendarEvent
import com.example.studymate.util.DateUtils

/** Shows assignments and exams as one list of dated events (calendar screen). */
class EventAdapter(
    private var items: List<CalendarEvent>
) : RecyclerView.Adapter<EventAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvEventTitle)
        val tvSubtitle: TextView = view.findViewById(R.id.tvEventSubtitle)
        val tvDate: TextView = view.findViewById(R.id.tvEventDate)
        val tvType: TextView = view.findViewById(R.id.tvEventType)
    }

    fun updateData(newItems: List<CalendarEvent>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_event, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val event = items[position]
        val context = holder.itemView.context

        holder.tvTitle.text = event.title
        holder.tvSubtitle.text = event.subtitle
        holder.tvDate.text = context.getString(
            R.string.due_format,
            DateUtils.displayDate(event.date),
            DateUtils.remainingText(context, DateUtils.daysUntil(event.date))
        )

        if (event.type == CalendarEvent.TYPE_EXAM) {
            holder.tvType.text = context.getString(R.string.type_exam)
            holder.tvType.setBackgroundResource(R.drawable.bg_badge_red)
        } else {
            holder.tvType.text = context.getString(R.string.type_assignment)
            holder.tvType.setBackgroundResource(R.drawable.bg_badge_purple)
        }
    }
}
