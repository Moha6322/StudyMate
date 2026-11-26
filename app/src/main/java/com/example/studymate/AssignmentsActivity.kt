package com.example.studymate

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studymate.adapters.AssignmentAdapter
import com.example.studymate.data.Assignment
import com.example.studymate.data.DatabaseHelper
import com.google.android.material.floatingactionbutton.FloatingActionButton

/** Lists all assignments with search and filter. */
class AssignmentsActivity : BaseActivity() {

    override val navItemId: Int = R.id.nav_assignments

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: AssignmentAdapter
    private lateinit var etSearch: EditText
    private lateinit var spFilter: Spinner
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assignments)

        db = DatabaseHelper(this)
        etSearch = findViewById(R.id.etSearch)
        spFilter = findViewById(R.id.spFilter)
        tvEmpty = findViewById(R.id.tvEmpty)

        setupBottomNav()

        // Filter drop-down
        val filterAdapter = ArrayAdapter.createFromResource(
            this, R.array.filter_options, android.R.layout.simple_spinner_item
        )
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spFilter.adapter = filterAdapter

        // RecyclerView + adapter
        adapter = AssignmentAdapter(
            emptyList(),
            onCompletedChanged = { assignment, isDone ->
                db.setAssignmentCompleted(assignment.id, isDone)
                loadAssignments()
            },
            onEdit = { assignment ->
                val intent = Intent(this, AddEditAssignmentActivity::class.java)
                intent.putExtra(AddEditAssignmentActivity.EXTRA_ID, assignment.id)
                startActivity(intent)
            },
            onDelete = { assignment -> confirmDelete(assignment) }
        )
        val recyclerView = findViewById<RecyclerView>(R.id.rvAssignments)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            startActivity(Intent(this, AddEditAssignmentActivity::class.java))
        }

        // Reload the list whenever the search text or the filter changes
        etSearch.doAfterTextChanged { loadAssignments() }
        spFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                loadAssignments()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    /** Runs when returning from the add/edit screen, so the list shows the latest data. */
    override fun onResume() {
        super.onResume()
        loadAssignments()
    }

    private fun loadAssignments() {
        val list = db.searchAssignments(etSearch.text.toString(), spFilter.selectedItemPosition)
        adapter.updateData(list)
        tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun confirmDelete(assignment: Assignment) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, assignment.title))
            .setPositiveButton(R.string.delete) { _, _ ->
                db.deleteAssignment(assignment.id)
                Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show()
                loadAssignments()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
