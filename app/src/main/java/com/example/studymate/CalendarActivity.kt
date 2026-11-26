package com.example.studymate

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CalendarView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studymate.adapters.EventAdapter
import com.example.studymate.data.CalendarEvent
import com.example.studymate.data.DatabaseHelper
import com.example.studymate.util.DateUtils

/**
 * Shows important academic dates. By default it lists all upcoming assignments and exams.
 * Tapping a day in the calendar shows only the events of that day.
 */
class CalendarActivity : BaseActivity() {

    override val navItemId: Int = R.id.nav_calendar

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: EventAdapter
    private lateinit var tvEventsTitle: TextView
    private lateinit var tvNoEvents: TextView

    /** null = show all upcoming events, otherwise yyyy-MM-dd of the tapped day */
    private var selectedDate: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        db = DatabaseHelper(this)
        tvEventsTitle = findViewById(R.id.tvEventsTitle)
        tvNoEvents = findViewById(R.id.tvNoEvents)
        setupBottomNav()

        adapter = EventAdapter(emptyList())
        val recyclerView = findViewById<RecyclerView>(R.id.rvEvents)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<CalendarView>(R.id.calendarView).setOnDateChangeListener { _, year, month, day ->
            selectedDate = DateUtils.format(year, month, day)
            showEvents()
        }
        findViewById<Button>(R.id.btnShowAll).setOnClickListener {
            selectedDate = null
            showEvents()
        }
    }

    override fun onResume() {
        super.onResume()
        showEvents()
    }

    /** Combines pending assignments and exams into one list sorted by date. */
    private fun loadAllEvents(): List<CalendarEvent> {
        val events = mutableListOf<CalendarEvent>()

        db.searchAssignments("", DatabaseHelper.FILTER_PENDING).forEach { a ->
            events.add(CalendarEvent(a.title, a.subject, a.dueDate, CalendarEvent.TYPE_ASSIGNMENT))
        }
        db.getAllExams().forEach { e ->
            val subtitle = e.notes.ifBlank { getString(R.string.exam_subtitle_default) }
            events.add(CalendarEvent(e.subject, subtitle, e.examDate, CalendarEvent.TYPE_EXAM))
        }
        return events.sortedBy { it.date }
    }

    private fun showEvents() {
        val all = loadAllEvents()
        val day = selectedDate

        val shown: List<CalendarEvent>
        if (day == null) {
            tvEventsTitle.setText(R.string.events_upcoming)
            val today = DateUtils.today()
            shown = all.filter { it.date >= today }  // text comparison works for yyyy-MM-dd
        } else {
            tvEventsTitle.text = getString(R.string.events_on, DateUtils.displayDate(day))
            shown = all.filter { it.date == day }
        }

        adapter.updateData(shown)
        tvNoEvents.visibility = if (shown.isEmpty()) View.VISIBLE else View.GONE
    }
}
