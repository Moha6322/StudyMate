package com.example.studymate.adapters

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.studymate.R
import com.example.studymate.data.Assignment
import com.example.studymate.data.Priority
import com.example.studymate.util.DateUtils

/** Shows the list of assignments. The activity passes in what to do on click. */
class AssignmentAdapter(
    private var items: List<Assignment>,
    private val onCompletedChanged: (Assignment, Boolean) -> Unit,
    private val onEdit: (Assignment) -> Unit,
    private val onDelete: (Assignment) -> Unit
) : RecyclerView.Adapter<AssignmentAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cbDone: CheckBox = view.findViewById(R.id.cbDone)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvSubject: TextView = view.findViewById(R.id.tvSubject)
        val tvDescription: TextView = view.findViewById(R.id.tvDescription)
        val tvPriority: TextView = view.findViewById(R.id.tvPriority)
        val tvDue: TextView = view.findViewById(R.id.tvDue)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    fun updateData(newItems: List<Assignment>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_assignment, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val a = items[position]
        val context = holder.itemView.context

        holder.tvTitle.text = a.title
        holder.tvSubject.text = a.subject
        holder.tvDescription.text = a.description
        holder.tvDescription.visibility = if (a.description.isBlank()) View.GONE else View.VISIBLE

        // Priority badge (colour depends on the priority)
        holder.tvPriority.text = Priority.label(a.priority)
        holder.tvPriority.setBackgroundResource(
            when (a.priority) {
                Priority.HIGH -> R.drawable.bg_badge_red
                Priority.LOW -> R.drawable.bg_badge_green
                else -> R.drawable.bg_badge_orange
            }
        )

        // Deadline text with remaining days
        val days = DateUtils.daysUntil(a.dueDate)
        if (a.isCompleted) {
            holder.tvDue.text = context.getString(R.string.due_completed, DateUtils.displayDate(a.dueDate))
            holder.tvDue.setTextColor(ContextCompat.getColor(context, R.color.green))
        } else {
            holder.tvDue.text = context.getString(
                R.string.due_format, DateUtils.displayDate(a.dueDate), DateUtils.remainingText(context, days)
            )
            val color = if (days < 0) R.color.red else R.color.gray_text
            holder.tvDue.setTextColor(ContextCompat.getColor(context, color))
        }

        // Completed assignments: strike-through title and faded card
        if (a.isCompleted) {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.itemView.alpha = 0.65f
        } else {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.itemView.alpha = 1f
        }

        // Remove the old listener first, otherwise setting isChecked would trigger it
        holder.cbDone.setOnCheckedChangeListener(null)
        holder.cbDone.isChecked = a.isCompleted
        holder.cbDone.setOnCheckedChangeListener { _, isChecked -> onCompletedChanged(a, isChecked) }

        holder.btnEdit.setOnClickListener { onEdit(a) }
        holder.btnDelete.setOnClickListener { onDelete(a) }
    }
}
