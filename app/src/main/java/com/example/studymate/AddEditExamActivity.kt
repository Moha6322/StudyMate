package com.example.studymate

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studymate.data.DatabaseHelper
import com.example.studymate.data.Exam
import com.example.studymate.util.DateUtils
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/** Add or edit an examination (edit mode when an exam id is passed in the Intent). */
class AddEditExamActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "exam_id"
    }

    private lateinit var db: DatabaseHelper
    private lateinit var tilSubject: TextInputLayout
    private lateinit var tilExamDate: TextInputLayout
    private lateinit var etSubject: TextInputEditText
    private lateinit var etExamDate: TextInputEditText
    private lateinit var etNotes: TextInputEditText

    private var editId: Long = -1L
    private var selectedDate: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_exam)

        db = DatabaseHelper(this)
        tilSubject = findViewById(R.id.tilSubject)
        tilExamDate = findViewById(R.id.tilExamDate)
        etSubject = findViewById(R.id.etSubject)
        etExamDate = findViewById(R.id.etExamDate)
        etNotes = findViewById(R.id.etNotes)

        editId = intent.getLongExtra(EXTRA_ID, -1L)
        if (editId != -1L) {
            val exam = db.getExam(editId)
            if (exam == null) {
                finish()
                return
            }
            findViewById<TextView>(R.id.tvScreenTitle).setText(R.string.edit_exam_title)
            etSubject.setText(exam.subject)
            etNotes.setText(exam.notes)
            selectedDate = exam.examDate
            etExamDate.setText(DateUtils.displayDate(exam.examDate))
        }

        etExamDate.setOnClickListener {
            DateUtils.showDatePicker(this, selectedDate) { picked ->
                selectedDate = picked
                etExamDate.setText(DateUtils.displayDate(picked))
                tilExamDate.error = null
            }
        }
        findViewById<Button>(R.id.btnSave).setOnClickListener { saveExam() }
        findViewById<Button>(R.id.btnCancel).setOnClickListener { finish() }
    }

    private fun saveExam() {
        val subject = etSubject.text.toString().trim()
        val notes = etNotes.text.toString().trim()
        val date = selectedDate

        // ----- Input validation -----
        var valid = true
        if (subject.isEmpty()) {
            tilSubject.error = getString(R.string.error_subject_required)
            valid = false
        } else {
            tilSubject.error = null
        }
        if (date == null) {
            tilExamDate.error = getString(R.string.error_date_required)
            valid = false
        } else {
            tilExamDate.error = null
        }
        if (!valid || date == null) return

        val exam = Exam(
            id = if (editId == -1L) 0 else editId,
            subject = subject,
            examDate = date,
            notes = notes
        )

        val success = if (editId == -1L) db.addExam(exam) != -1L else db.updateExam(exam) > 0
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
