package com.example.studymate.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.studymate.util.DateUtils

/**
 * The only class that talks to SQLite.
 * It creates the database and offers CRUD methods (Create, Read, Update, Delete)
 * for assignments, exams and timetable entries.
 */
class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "studymate.db"
        private const val DATABASE_VERSION = 1

        // Table names
        const val TABLE_ASSIGNMENTS = "assignments"
        const val TABLE_EXAMS = "exams"
        const val TABLE_TIMETABLE = "timetable"

        // Column names
        const val COL_ID = "id"
        const val COL_TITLE = "title"
        const val COL_DESCRIPTION = "description"
        const val COL_SUBJECT = "subject"
        const val COL_DUE_DATE = "due_date"
        const val COL_PRIORITY = "priority"
        const val COL_COMPLETED = "is_completed"
        const val COL_EXAM_DATE = "exam_date"
        const val COL_NOTES = "notes"
        const val COL_DAY = "day_of_week"
        const val COL_START = "start_time"
        const val COL_END = "end_time"
        const val COL_ROOM = "room"

        // Filter options for the assignment list (same order as R.array.filter_options)
        const val FILTER_ALL = 0
        const val FILTER_PENDING = 1
        const val FILTER_COMPLETED = 2
        const val FILTER_HIGH = 3
        const val FILTER_MEDIUM = 4
        const val FILTER_LOW = 5
    }

    // ------------------------------------------------------------------
    // Database creation
    // ------------------------------------------------------------------

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLE_ASSIGNMENTS (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_TITLE TEXT NOT NULL, " +
                "$COL_DESCRIPTION TEXT, " +
                "$COL_SUBJECT TEXT NOT NULL, " +
                "$COL_DUE_DATE TEXT NOT NULL, " +
                "$COL_PRIORITY INTEGER NOT NULL DEFAULT 1, " +
                "$COL_COMPLETED INTEGER NOT NULL DEFAULT 0)"
        )
        db.execSQL(
            "CREATE TABLE $TABLE_EXAMS (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_SUBJECT TEXT NOT NULL, " +
                "$COL_EXAM_DATE TEXT NOT NULL, " +
                "$COL_NOTES TEXT)"
        )
        db.execSQL(
            "CREATE TABLE $TABLE_TIMETABLE (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_DAY INTEGER NOT NULL, " +
                "$COL_SUBJECT TEXT NOT NULL, " +
                "$COL_START TEXT NOT NULL, " +
                "$COL_END TEXT NOT NULL, " +
                "$COL_ROOM TEXT)"
        )
        seedSampleData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Simple strategy for a student project: drop and recreate the tables.
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ASSIGNMENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXAMS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TIMETABLE")
        onCreate(db)
    }

    /** Inserts demo data the first time the database is created. */
    private fun seedSampleData(db: SQLiteDatabase) {
        val timetable = listOf(
            TimetableEntry(dayOfWeek = 1, subject = "Mobile Application Development", startTime = "08:00", endTime = "10:00", room = "Room B204"),
            TimetableEntry(dayOfWeek = 1, subject = "Data Structures", startTime = "10:15", endTime = "12:00", room = "Room A101"),
            TimetableEntry(dayOfWeek = 2, subject = "Database Systems", startTime = "09:00", endTime = "11:00", room = "Lab C3"),
            TimetableEntry(dayOfWeek = 2, subject = "Web Development", startTime = "13:00", endTime = "15:00", room = "Lab C1"),
            TimetableEntry(dayOfWeek = 3, subject = "Mobile Application Development Lab", startTime = "10:00", endTime = "12:00", room = "Lab C2"),
            TimetableEntry(dayOfWeek = 3, subject = "Operating Systems", startTime = "14:00", endTime = "16:00", room = "Room A205"),
            TimetableEntry(dayOfWeek = 4, subject = "Algorithms", startTime = "08:30", endTime = "10:00", room = "Room A101"),
            TimetableEntry(dayOfWeek = 4, subject = "Software Engineering", startTime = "11:00", endTime = "13:00", room = "Room B110"),
            TimetableEntry(dayOfWeek = 5, subject = "Computer Networks", startTime = "09:00", endTime = "11:00", room = "Room B204"),
            TimetableEntry(dayOfWeek = 5, subject = "Project Seminar", startTime = "12:00", endTime = "13:30", room = "Room A301"),
            TimetableEntry(dayOfWeek = 6, subject = "Study Group", startTime = "10:00", endTime = "12:00", room = "Library, Room 2")
        )
        timetable.forEach { db.insert(TABLE_TIMETABLE, null, timetableValues(it)) }

        val assignments = listOf(
            Assignment(title = "Kotlin Lab Report", description = "Write the report for lab 4 about activities and intents.", subject = "Mobile Application Development", dueDate = DateUtils.daysFromToday(3), priority = Priority.HIGH),
            Assignment(title = "SQL Worksheet", description = "Complete exercises 1-10 about joins and grouping.", subject = "Database Systems", dueDate = DateUtils.daysFromToday(6), priority = Priority.MEDIUM),
            Assignment(title = "Reading: Process Scheduling", description = "Read chapter 5 and prepare three questions.", subject = "Operating Systems", dueDate = DateUtils.daysFromToday(10), priority = Priority.LOW)
        )
        assignments.forEach { db.insert(TABLE_ASSIGNMENTS, null, assignmentValues(it)) }

        val exams = listOf(
            Exam(subject = "Database Systems", examDate = DateUtils.daysFromToday(14), notes = "Chapters 1-6. Bring student ID."),
            Exam(subject = "Data Structures", examDate = DateUtils.daysFromToday(21), notes = "Trees, graphs and sorting algorithms.")
        )
        exams.forEach { db.insert(TABLE_EXAMS, null, examValues(it)) }
    }

    // ------------------------------------------------------------------
    // Helpers: object -> ContentValues, Cursor -> object
    // ------------------------------------------------------------------

    private fun assignmentValues(a: Assignment) = ContentValues().apply {
        put(COL_TITLE, a.title)
        put(COL_DESCRIPTION, a.description)
        put(COL_SUBJECT, a.subject)
        put(COL_DUE_DATE, a.dueDate)
        put(COL_PRIORITY, a.priority)
        put(COL_COMPLETED, if (a.isCompleted) 1 else 0)
    }

    private fun examValues(e: Exam) = ContentValues().apply {
        put(COL_SUBJECT, e.subject)
        put(COL_EXAM_DATE, e.examDate)
        put(COL_NOTES, e.notes)
    }

    private fun timetableValues(t: TimetableEntry) = ContentValues().apply {
        put(COL_DAY, t.dayOfWeek)
        put(COL_SUBJECT, t.subject)
        put(COL_START, t.startTime)
        put(COL_END, t.endTime)
        put(COL_ROOM, t.room)
    }

    private fun Cursor.toAssignment() = Assignment(
        id = getLong(getColumnIndexOrThrow(COL_ID)),
        title = getString(getColumnIndexOrThrow(COL_TITLE)) ?: "",
        description = getString(getColumnIndexOrThrow(COL_DESCRIPTION)) ?: "",
        subject = getString(getColumnIndexOrThrow(COL_SUBJECT)) ?: "",
        dueDate = getString(getColumnIndexOrThrow(COL_DUE_DATE)) ?: "",
        priority = getInt(getColumnIndexOrThrow(COL_PRIORITY)),
        isCompleted = getInt(getColumnIndexOrThrow(COL_COMPLETED)) == 1
    )

    private fun Cursor.toExam() = Exam(
        id = getLong(getColumnIndexOrThrow(COL_ID)),
        subject = getString(getColumnIndexOrThrow(COL_SUBJECT)) ?: "",
        examDate = getString(getColumnIndexOrThrow(COL_EXAM_DATE)) ?: "",
        notes = getString(getColumnIndexOrThrow(COL_NOTES)) ?: ""
    )

    private fun Cursor.toTimetableEntry() = TimetableEntry(
        id = getLong(getColumnIndexOrThrow(COL_ID)),
        dayOfWeek = getInt(getColumnIndexOrThrow(COL_DAY)),
        subject = getString(getColumnIndexOrThrow(COL_SUBJECT)) ?: "",
        startTime = getString(getColumnIndexOrThrow(COL_START)) ?: "",
        endTime = getString(getColumnIndexOrThrow(COL_END)) ?: "",
        room = getString(getColumnIndexOrThrow(COL_ROOM)) ?: ""
    )

    /** Runs a SELECT and converts every row to an object with [mapper]. */
    private fun <T> queryList(
        table: String,
        selection: String?,
        args: Array<String>?,
        orderBy: String?,
        limit: String? = null,
        mapper: (Cursor) -> T
    ): List<T> {
        val result = mutableListOf<T>()
        readableDatabase.query(table, null, selection, args, null, null, orderBy, limit).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(mapper(cursor))
            }
        }
        return result
    }

    // ------------------------------------------------------------------
    // ASSIGNMENTS: Create / Read / Update / Delete
    // ------------------------------------------------------------------

    /** CREATE: returns the new row id, or -1 if the insert failed. */
    fun addAssignment(a: Assignment): Long =
        writableDatabase.insert(TABLE_ASSIGNMENTS, null, assignmentValues(a))

    /** READ one assignment by id. */
    fun getAssignment(id: Long): Assignment? =
        queryList(TABLE_ASSIGNMENTS, "$COL_ID = ?", arrayOf(id.toString()), null, "1") { it.toAssignment() }
            .firstOrNull()

    /** READ with search text + filter. Pending first, then by due date. */
    fun searchAssignments(query: String, filter: Int): List<Assignment> {
        val conditions = mutableListOf<String>()
        val args = mutableListOf<String>()

        if (query.isNotBlank()) {
            conditions.add("($COL_TITLE LIKE ? OR $COL_SUBJECT LIKE ? OR $COL_DESCRIPTION LIKE ?)")
            val like = "%${query.trim()}%"
            repeat(3) { args.add(like) }
        }
        when (filter) {
            FILTER_PENDING -> conditions.add("$COL_COMPLETED = 0")
            FILTER_COMPLETED -> conditions.add("$COL_COMPLETED = 1")
            FILTER_HIGH -> conditions.add("$COL_PRIORITY = ${Priority.HIGH}")
            FILTER_MEDIUM -> conditions.add("$COL_PRIORITY = ${Priority.MEDIUM}")
            FILTER_LOW -> conditions.add("$COL_PRIORITY = ${Priority.LOW}")
        }
        val where = if (conditions.isEmpty()) null else conditions.joinToString(" AND ")
        return queryList(
            TABLE_ASSIGNMENTS, where, args.toTypedArray(),
            "$COL_COMPLETED ASC, $COL_DUE_DATE ASC"
        ) { it.toAssignment() }
    }

    /** UPDATE: returns the number of rows changed (1 on success). */
    fun updateAssignment(a: Assignment): Int =
        writableDatabase.update(
            TABLE_ASSIGNMENTS, assignmentValues(a), "$COL_ID = ?", arrayOf(a.id.toString())
        )

    /** UPDATE only the completed flag (used by the checkbox). */
    fun setAssignmentCompleted(id: Long, completed: Boolean): Int {
        val values = ContentValues().apply { put(COL_COMPLETED, if (completed) 1 else 0) }
        return writableDatabase.update(TABLE_ASSIGNMENTS, values, "$COL_ID = ?", arrayOf(id.toString()))
    }

    /** DELETE: returns the number of rows deleted. */
    fun deleteAssignment(id: Long): Int =
        writableDatabase.delete(TABLE_ASSIGNMENTS, "$COL_ID = ?", arrayOf(id.toString()))

    // Dashboard statistics
    fun countAssignments(): Int =
        DatabaseUtils.queryNumEntries(readableDatabase, TABLE_ASSIGNMENTS).toInt()

    fun countCompletedAssignments(): Int =
        DatabaseUtils.queryNumEntries(readableDatabase, TABLE_ASSIGNMENTS, "$COL_COMPLETED = 1").toInt()

    /** Pending assignments with the nearest deadline first. */
    fun getUpcomingAssignments(limit: Int): List<Assignment> =
        queryList(TABLE_ASSIGNMENTS, "$COL_COMPLETED = 0", null, "$COL_DUE_DATE ASC", limit.toString()) {
            it.toAssignment()
        }

    // ------------------------------------------------------------------
    // EXAMS: Create / Read / Update / Delete
    // ------------------------------------------------------------------

    fun addExam(e: Exam): Long = writableDatabase.insert(TABLE_EXAMS, null, examValues(e))

    fun getExam(id: Long): Exam? =
        queryList(TABLE_EXAMS, "$COL_ID = ?", arrayOf(id.toString()), null, "1") { it.toExam() }
            .firstOrNull()

    fun getAllExams(): List<Exam> =
        queryList(TABLE_EXAMS, null, null, "$COL_EXAM_DATE ASC") { it.toExam() }

    /** The closest exam that has not happened yet (or null). */
    fun getNextExam(): Exam? =
        queryList(TABLE_EXAMS, "$COL_EXAM_DATE >= ?", arrayOf(DateUtils.today()), "$COL_EXAM_DATE ASC", "1") {
            it.toExam()
        }.firstOrNull()

    fun updateExam(e: Exam): Int =
        writableDatabase.update(TABLE_EXAMS, examValues(e), "$COL_ID = ?", arrayOf(e.id.toString()))

    fun deleteExam(id: Long): Int =
        writableDatabase.delete(TABLE_EXAMS, "$COL_ID = ?", arrayOf(id.toString()))

    // ------------------------------------------------------------------
    // TIMETABLE: Create / Read / Update / Delete
    // ------------------------------------------------------------------

    fun addTimetableEntry(t: TimetableEntry): Long =
        writableDatabase.insert(TABLE_TIMETABLE, null, timetableValues(t))

    fun getTimetableEntry(id: Long): TimetableEntry? =
        queryList(TABLE_TIMETABLE, "$COL_ID = ?", arrayOf(id.toString()), null, "1") { it.toTimetableEntry() }
            .firstOrNull()

    /** All classes ordered by weekday and then by start time. */
    fun getAllTimetableEntries(): List<TimetableEntry> =
        queryList(TABLE_TIMETABLE, null, null, "$COL_DAY ASC, $COL_START ASC") { it.toTimetableEntry() }

    fun updateTimetableEntry(t: TimetableEntry): Int =
        writableDatabase.update(TABLE_TIMETABLE, timetableValues(t), "$COL_ID = ?", arrayOf(t.id.toString()))

    fun deleteTimetableEntry(id: Long): Int =
        writableDatabase.delete(TABLE_TIMETABLE, "$COL_ID = ?", arrayOf(id.toString()))
}
