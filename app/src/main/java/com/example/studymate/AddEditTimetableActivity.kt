package com.example.studymate

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studymate.data.DatabaseHelper
import com.example.studymate.data.TimetableEntry
import com.example.studymate.util.DateUtils
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/** Add or edit one class in the weekly timetable. */
class AddEditTimetableActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "timetable_id"
    }

    private lateinit var db: DatabaseHelper
    private lateinit var spDay: Spinner
    private lateinit var tilSubject: TextInputLayout
    private lateinit var tilStartTime: TextInputLayout
    private lateinit var tilEndTime: TextInputLayout
    private lateinit var etSubject: TextInputEditText
    private lateinit var etStartTime: TextInputEditText
    private lateinit var etEndTime: TextInputEditText
    private lateinit var etRoom: TextInputEditText

    private var editId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_timetable)

        db = DatabaseHelper(this)
        spDay = findViewById(R.id.spDay)
        tilSubject = findViewById(R.id.tilSubject)
        tilStartTime = findViewById(R.id.tilStartTime)
        tilEndTime = findViewById(R.id.tilEndTime)
        etSubject = findViewById(R.id.etSubject)
        etStartTime = findViewById(R.id.etStartTime)
        etEndTime = findViewById(R.id.etEndTime)
        etRoom = findViewById(R.id.etRoom)

        // Day drop-down: Monday ... Sunday
        val dayAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, DateUtils.DAYS)
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spDay.adapter = dayAdapter

        editId = intent.getLongExtra(EXTRA_ID, -1L)
        if (editId != -1L) {
            val entry = db.getTimetableEntry(editId)
            if (entry == null) {
                finish()
                return
            }
            findViewById<TextView>(R.id.tvScreenTitle).setText(R.string.edit_class_title)
            spDay.setSelection(entry.dayOfWeek - 1)
            etSubject.setText(entry.subject)
            etStartTime.setText(entry.startTime)
            etEndTime.setText(entry.endTime)
            etRoom.setText(entry.room)
        }

        etStartTime.setOnClickListener {
            DateUtils.showTimePicker(this, etStartTime.text.toString()) { picked ->
                etStartTime.setText(picked)
                tilStartTime.error = null
            }
        }
        etEndTime.setOnClickListener {
            DateUtils.showTimePicker(this, etEndTime.text.toString()) { picked ->
                etEndTime.setText(picked)
                tilEndTime.error = null
            }
        }
        findViewById<Button>(R.id.btnSave).setOnClickListener { saveEntry() }
        findViewById<Button>(R.id.btnCancel).setOnClickListener { finish() }
    }

    private fun saveEntry() {
        val subject = etSubject.text.toString().trim()
        val start = etStartTime.text.toString().trim()
        val end = etEndTime.text.toString().trim()
        val room = etRoom.text.toString().trim().ifEmpty { getString(R.string.room_tba) }

        // ----- Input validation -----
        var valid = true
        if (subject.isEmpty()) {
            tilSubject.error = getString(R.string.error_subject_required)
            valid = false
        } else {
            tilSubject.error = null
        }
        if (start.isEmpty()) {
            tilStartTime.error = getString(R.string.error_time_required)
            valid = false
        } else {
            tilStartTime.error = null
        }
        if (end.isEmpty()) {
            tilEndTime.error = getString(R.string.error_time_required)
            valid = false
        } else if (start.isNotEmpty() && end <= start) {
            // "HH:mm" strings can be compared directly because they are zero-padded
            tilEndTime.error = getString(R.string.error_end_after_start)
            valid = false
        } else {
            tilEndTime.error = null
        }
        if (!valid) return

        val entry = TimetableEntry(
            id = if (editId == -1L) 0 else editId,
            dayOfWeek = spDay.selectedItemPosition + 1, // position 0 = Monday = 1
            subject = subject,
            startTime = start,
            endTime = end,
            room = room
        )

        val success = if (editId == -1L) {
            db.addTimetableEntry(entry) != -1L
        } else {
            db.updateTimetableEntry(entry) > 0
        }
        if (success) {
            Toast.makeText(
                this,
                if (editId == -1L) R.string.msg_saved else R.string.msg_updated,
                Toast.LENGTH_SHORT
            ).show()
            finish()
        } else {
            Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_LONG).show()
        }
    }
}
