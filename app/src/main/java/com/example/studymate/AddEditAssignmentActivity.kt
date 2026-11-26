package com.example.studymate

import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studymate.data.Assignment
import com.example.studymate.data.DatabaseHelper
import com.example.studymate.data.Priority
import com.example.studymate.util.DateUtils
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/**
 * One screen for BOTH adding and editing an assignment.
 * If an assignment id is passed in the Intent we are in "edit" mode.
 */
class AddEditAssignmentActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "assignment_id"
    }

    private lateinit var db: DatabaseHelper
    private lateinit var tilTitle: TextInputLayout
    private lateinit var tilSubject: TextInputLayout
    private lateinit var tilDueDate: TextInputLayout
    private lateinit var etTitle: TextInputEditText
    private lateinit var etSubject: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var etDueDate: TextInputEditText
    private lateinit var rgPriority: RadioGroup

    private var editId: Long = -1L          // -1 means "add new"
    private var existing: Assignment? = null
    private var selectedDate: String? = null // yyyy-MM-dd

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_assignment)

        db = DatabaseHelper(this)
        tilTitle = findViewById(R.id.tilTitle)
        tilSubject = findViewById(R.id.tilSubject)
        tilDueDate = findViewById(R.id.tilDueDate)
        etTitle = findViewById(R.id.etTitle)
        etSubject = findViewById(R.id.etSubject)
        etDescription = findViewById(R.id.etDescription)
        etDueDate = findViewById(R.id.etDueDate)
        rgPriority = findViewById(R.id.rgPriority)

        editId = intent.getLongExtra(EXTRA_ID, -1L)
        if (editId != -1L) {
            existing = db.getAssignment(editId)
            if (existing == null) {
                finish() // the record no longer exists
                return
            }
            findViewById<TextView>(R.id.tvScreenTitle).setText(R.string.edit_assignment_title)
            fillForm(existing!!)
        }

        etDueDate.setOnClickListener {
            DateUtils.showDatePicker(this, selectedDate) { picked ->
                selectedDate = picked
                etDueDate.setText(DateUtils.displayDate(picked))
                tilDueDate.error = null
            }
        }
        findViewById<Button>(R.id.btnSave).setOnClickListener { saveAssignment() }
        findViewById<Button>(R.id.btnCancel).setOnClickListener { finish() }
    }

    /** Puts the values of an existing assignment into the form (edit mode). */
    private fun fillForm(a: Assignment) {
        etTitle.setText(a.title)
        etSubject.setText(a.subject)
        etDescription.setText(a.description)
        selectedDate = a.dueDate
        etDueDate.setText(DateUtils.displayDate(a.dueDate))
        rgPriority.check(
            when (a.priority) {
                Priority.LOW -> R.id.rbLow
                Priority.HIGH -> R.id.rbHigh
                else -> R.id.rbMedium
            }
        )
    }

    private fun saveAssignment() {
        val title = etTitle.text.toString().trim()
        val subject = etSubject.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val date = selectedDate

        // ----- Input validation -----
        var valid = true
        if (title.isEmpty()) {
            tilTitle.error = getString(R.string.error_title_required)
            valid = false
        } else {
            tilTitle.error = null
        }
        if (subject.isEmpty()) {
            tilSubject.error = getString(R.string.error_subject_required)
            valid = false
        } else {
            tilSubject.error = null
        }
        if (date == null) {
            tilDueDate.error = getString(R.string.error_date_required)
            valid = false
        } else {
            tilDueDate.error = null
        }
        if (!valid || date == null) return

        val priority = when (rgPriority.checkedRadioButtonId) {
            R.id.rbLow -> Priority.LOW
            R.id.rbHigh -> Priority.HIGH
            else -> Priority.MEDIUM
        }

        val assignment = Assignment(
            id = if (editId == -1L) 0 else editId,
            title = title,
            description = description,
            subject = subject,
            dueDate = date,
            priority = priority,
            isCompleted = existing?.isCompleted ?: false
        )

        // ----- Save to SQLite -----
        val success = if (editId == -1L) {
            db.addAssignment(assignment) != -1L
        } else {
            db.updateAssignment(assignment) > 0
        }

        if (success) {
            Toast.makeText(
                this,
                if (editId == -1L) R.string.msg_saved else R.string.msg_updated,
                Toast.LENGTH_SHORT
            ).show()
            finish() // go back; the previous screen refreshes itself in onResume()
        } else {
            Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_LONG).show()
        }
    }
}
