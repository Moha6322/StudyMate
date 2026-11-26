package com.example.studymate.data

/** Priority levels stored in the database as integers (0, 1, 2). */
object Priority {
    const val LOW = 0
    const val MEDIUM = 1
    const val HIGH = 2

    fun label(priority: Int): String = when (priority) {
        LOW -> "Low"
        HIGH -> "High"
        else -> "Medium"
    }
}

/** One row of the "assignments" table. Dates are stored as text: yyyy-MM-dd. */
data class Assignment(
    val id: Long = 0,
    val title: String,
    val description: String,
    val subject: String,
    val dueDate: String,
    val priority: Int,
    val isCompleted: Boolean = false
)

/** One row of the "exams" table. */
data class Exam(
    val id: Long = 0,
    val subject: String,
    val examDate: String,
    val notes: String
)

/** One row of the "timetable" table. dayOfWeek: 1 = Monday ... 7 = Sunday. Times are "HH:mm". */
data class TimetableEntry(
    val id: Long = 0,
    val dayOfWeek: Int,
    val subject: String,
    val startTime: String,
    val endTime: String,
    val room: String
)

/** Used only by the calendar screen (built from assignments + exams, not stored). */
data class CalendarEvent(
    val title: String,
    val subtitle: String,
    val date: String,
    val type: String
) {
    companion object {
        const val TYPE_ASSIGNMENT = "assignment"
        const val TYPE_EXAM = "exam"
    }
}
