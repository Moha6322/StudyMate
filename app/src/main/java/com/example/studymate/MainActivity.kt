package com.example.studymate

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.example.studymate.data.DatabaseHelper
import com.example.studymate.util.DateUtils
import java.util.Calendar

/** Dashboard: welcome message, statistics, quick buttons and upcoming deadlines. */
class MainActivity : BaseActivity() {

    override val navItemId: Int = R.id.nav_home

    private lateinit var db: DatabaseHelper
    private lateinit var tvGreeting: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvNextExam: TextView
    private lateinit var tvTotal: TextView
    private lateinit var tvCompleted: TextView
    private lateinit var tvPending: TextView
    private lateinit var tvNoUpcoming: TextView
    private lateinit var upcomingContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = DatabaseHelper(this)

        tvGreeting = findViewById(R.id.tvGreeting)
        tvDate = findViewById(R.id.tvDate)
        tvNextExam = findViewById(R.id.tvNextExam)
        tvTotal = findViewById(R.id.tvTotal)
        tvCompleted = findViewById(R.id.tvCompleted)
        tvPending = findViewById(R.id.tvPending)
        tvNoUpcoming = findViewById(R.id.tvNoUpcoming)
        upcomingContainer = findViewById(R.id.upcomingContainer)

        setupBottomNav()
        setupQuickButtons()
    }

    /** onResume runs every time the dashboard becomes visible, so the numbers are always fresh. */
    override fun onResume() {
        super.onResume()
        loadDashboard()
    }

    private fun setupQuickButtons() {
        findViewById<Button>(R.id.btnQuickAssignments).setOnClickListener {
            startActivity(Intent(this, AssignmentsActivity::class.java))
        }
        findViewById<Button>(R.id.btnQuickExams).setOnClickListener {
            startActivity(Intent(this, ExamsActivity::class.java))
        }
        findViewById<Button>(R.id.btnQuickTimetable).setOnClickListener {
            startActivity(Intent(this, TimetableActivity::class.java))
        }
        findViewById<Button>(R.id.btnQuickCalendar).setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
        }
        findViewById<Button>(R.id.btnQuickAdd).setOnClickListener {
            startActivity(Intent(this, AddEditAssignmentActivity::class.java))
        }
    }

    private fun loadDashboard() {
        // Greeting depends on the time of day
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        tvGreeting.text = getString(
            when {
                hour < 12 -> R.string.greeting_morning
                hour < 18 -> R.string.greeting_afternoon
                else -> R.string.greeting_evening
            }
        )
        tvDate.text = DateUtils.todayLong()

        // Statistics
        val total = db.countAssignments()
        val completed = db.countCompletedAssignments()
        tvTotal.text = total.toString()
        tvCompleted.text = completed.toString()
        tvPending.text = (total - completed).toString()

        // Next exam
        val nextExam = db.getNextExam()
        tvNextExam.text = if (nextExam == null) {
            getString(R.string.no_upcoming_exam)
        } else {
            getString(
                R.string.next_exam_format,
                nextExam.subject,
                DateUtils.remainingText(this, DateUtils.daysUntil(nextExam.examDate))
            )
        }

        // Upcoming deadlines (rows are created in code from item_upcoming.xml)
        upcomingContainer.removeAllViews()
        val upcoming = db.getUpcomingAssignments(5)
        tvNoUpcoming.visibility = if (upcoming.isEmpty()) View.VISIBLE else View.GONE

        val inflater = LayoutInflater.from(this)
        for (assignment in upcoming) {
            val row = inflater.inflate(R.layout.item_upcoming, upcomingContainer, false)
            row.findViewById<TextView>(R.id.tvUpTitle).text = assignment.title
            row.findViewById<TextView>(R.id.tvUpSubject).text = assignment.subject
            row.findViewById<TextView>(R.id.tvUpDays).text =
                DateUtils.remainingText(this, DateUtils.daysUntil(assignment.dueDate))
            row.setOnClickListener {
                val intent = Intent(this, AddEditAssignmentActivity::class.java)
                intent.putExtra(AddEditAssignmentActivity.EXTRA_ID, assignment.id)
                startActivity(intent)
            }
            upcomingContainer.addView(row)
        }
    }
}
