package com.example.studymate

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studymate.adapters.ExamAdapter
import com.example.studymate.data.DatabaseHelper
import com.example.studymate.data.Exam
import com.example.studymate.util.DateUtils
import com.google.android.material.floatingactionbutton.FloatingActionButton

/** Lists examinations: upcoming ones first, finished ones at the bottom. */
class ExamsActivity : BaseActivity() {

    override val navItemId: Int = R.id.nav_exams

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: ExamAdapter
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exams)

        db = DatabaseHelper(this)
        tvEmpty = findViewById(R.id.tvEmpty)
        setupBottomNav()

        adapter = ExamAdapter(
            emptyList(),
            onEdit = { exam ->
                val intent = Intent(this, AddEditExamActivity::class.java)
                intent.putExtra(AddEditExamActivity.EXTRA_ID, exam.id)
                startActivity(intent)
            },
            onDelete = { exam -> confirmDelete(exam) }
        )
        val recyclerView = findViewById<RecyclerView>(R.id.rvExams)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            startActivity(Intent(this, AddEditExamActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadExams()
    }

    private fun loadExams() {
        // partition splits the list in two: (past exams, upcoming exams)
        val (past, upcoming) = db.getAllExams().partition { DateUtils.daysUntil(it.examDate) < 0 }
        val sorted = upcoming + past
        adapter.updateData(sorted)
        tvEmpty.visibility = if (sorted.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun confirmDelete(exam: Exam) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, exam.subject))
            .setPositiveButton(R.string.delete) { _, _ ->
                db.deleteExam(exam.id)
                Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show()
                loadExams()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
