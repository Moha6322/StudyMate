package com.example.studymate.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.studymate.R
import com.example.studymate.data.Exam
import com.example.studymate.util.DateUtils

/** Shows the list of examinations. */
class ExamAdapter(
    private var items: List<Exam>,
    private val onEdit: (Exam) -> Unit,
    private val onDelete: (Exam) -> Unit
) : RecyclerView.Adapter<ExamAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvSubject: TextView = view.findViewById(R.id.tvExamSubject)
        val tvDate: TextView = view.findViewById(R.id.tvExamDate)
        val tvDays: TextView = view.findViewById(R.id.tvExamDays)
        val tvNotes: TextView = view.findViewById(R.id.tvExamNotes)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    fun updateData(newItems: List<Exam>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_exam, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val exam = items[position]
        val context = holder.itemView.context
        val days = DateUtils.daysUntil(exam.examDate)

        holder.tvSubject.text = exam.subject
        holder.tvDate.text = DateUtils.displayDate(exam.examDate)
        holder.tvNotes.text = exam.notes
        holder.tvNotes.visibility = if (exam.notes.isBlank()) View.GONE else View.VISIBLE

        if (days < 0) {
            holder.tvDays.text = context.getString(R.string.exam_finished)
            holder.tvDays.setBackgroundResource(R.drawable.bg_badge_purple)
            holder.itemView.alpha = 0.65f
        } else {
            holder.tvDays.text = DateUtils.remainingText(context, days)
            holder.tvDays.setBackgroundResource(if (days <= 7) R.drawable.bg_badge_red else R.drawable.bg_badge_orange)
            holder.itemView.alpha = 1f
        }

        holder.btnEdit.setOnClickListener { onEdit(exam) }
        holder.btnDelete.setOnClickListener { onDelete(exam) }
    }
}
