package com.example.studymate

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studymate.adapters.TimetableAdapter
import com.example.studymate.adapters.TimetableRow
import com.example.studymate.data.DatabaseHelper
import com.example.studymate.data.TimetableEntry
import com.google.android.material.floatingactionbutton.FloatingActionButton

/** Weekly timetable, Monday to Sunday. Days without classes show "No classes". */
class TimetableActivity : BaseActivity() {

    override val navItemId: Int = R.id.nav_timetable

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: TimetableAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_timetable)

        db = DatabaseHelper(this)
        setupBottomNav()

        adapter = TimetableAdapter(
            emptyList(),
            onEdit = { entry ->
                val intent = Intent(this, AddEditTimetableActivity::class.java)
                intent.putExtra(AddEditTimetableActivity.EXTRA_ID, entry.id)
                startActivity(intent)
            },
            onDelete = { entry -> confirmDelete(entry) }
        )
        val recyclerView = findViewById<RecyclerView>(R.id.rvTimetable)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            startActivity(Intent(this, AddEditTimetableActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadTimetable()
    }

    /** Builds the list: for each day 1..7 a header, then its classes (or "No classes"). */
    private fun loadTimetable() {
        val all = db.getAllTimetableEntries()
        val rows = mutableListOf<TimetableRow>()
        for (day in 1..7) {
            rows.add(TimetableRow.Header(day))
            val classesOfDay = all.filter { it.dayOfWeek == day }
            if (classesOfDay.isEmpty()) {
                rows.add(TimetableRow.Empty)
            } else {
                classesOfDay.forEach { rows.add(TimetableRow.Entry(it)) }
            }
        }
        adapter.updateData(rows)
    }

    private fun confirmDelete(entry: TimetableEntry) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, entry.subject))
            .setPositiveButton(R.string.delete) { _, _ ->
                db.deleteTimetableEntry(entry.id)
                Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show()
                loadTimetable()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
