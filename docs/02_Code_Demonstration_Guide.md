# StudyMate – Code Demonstration Guide

How to use this guide: when the lecturer asks "show me how X works", open the file named under **File** in
Android Studio (`Ctrl+Shift+N` = search file, `Ctrl+F12` = list of functions in the file, `Ctrl+B` = jump to a
declaration), find the **Function**, and read the **Simple answer** aloud.
All Kotlin files are in `app/src/main/java/com/example/studymate/`, layouts in `app/src/main/res/layout/`.

---

## 1. Application entry point
- **File:** `app/src/main/AndroidManifest.xml`
- **Class/Element:** `<activity android:name=".MainActivity">` with the `MAIN` / `LAUNCHER` intent filter
```xml
<activity android:name=".MainActivity" android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
```
- **How it works:** Android reads the manifest to learn which screen to open when the user taps the app icon.
  The intent filter with `MAIN` + `LAUNCHER` marks `MainActivity` as the start screen. Every other activity is
  declared too (`android:exported="false"` = other apps cannot open them); an undeclared activity would crash
  with `ActivityNotFoundException`. The manifest also sets the icon (`@mipmap/ic_launcher`), app name and theme.
- **Simple answer:** "The entry point is `MainActivity`, because the manifest gives it the MAIN action and LAUNCHER
  category. That tells Android to open it when the user taps the icon."

## 2. MainActivity and application startup
- **File:** `MainActivity.kt`
- **Class:** `MainActivity` (extends `BaseActivity`, which extends `AppCompatActivity`)
- **Functions:** `onCreate()`, `onResume()`
```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    db = DatabaseHelper(this)
    tvGreeting = findViewById(R.id.tvGreeting)
    ...
    setupBottomNav()
    setupQuickButtons()
}

override fun onResume() {
    super.onResume()
    loadDashboard()
}
```
- **How it works:** `onCreate` runs once when the activity is created: it inflates the XML layout, creates the
  `DatabaseHelper`, finds the views and sets up the buttons. The first time `DatabaseHelper` opens the database
  (when `readableDatabase`/`writableDatabase` is first used) `onCreate` of the helper creates the tables.
  `onResume` runs every time the screen becomes visible again (for example after adding an assignment), so the
  dashboard always reloads fresh data.
- **Simple answer:** "In `onCreate` I load the layout, create the database helper and connect the views. In
  `onResume` I reload the statistics so the dashboard is always up to date."

## 3. Dashboard implementation
- **File:** `MainActivity.kt` (+ `DatabaseHelper.kt`)
- **Function:** `MainActivity.loadDashboard()`; database methods `countAssignments()`,
  `countCompletedAssignments()`, `getUpcomingAssignments(limit)`, `getNextExam()`
```kotlin
val total = db.countAssignments()
val completed = db.countCompletedAssignments()
tvTotal.text = total.toString()
tvCompleted.text = completed.toString()
tvPending.text = (total - completed).toString()
```
```kotlin
// DatabaseHelper.kt
fun countAssignments(): Int =
    DatabaseUtils.queryNumEntries(readableDatabase, TABLE_ASSIGNMENTS).toInt()
```
- **How it works:** the statistics are not stored; they are calculated from the database each time. Pending =
  total − completed. The greeting uses `Calendar.HOUR_OF_DAY` (before 12 → morning, before 18 → afternoon, else
  evening). The "Upcoming deadlines" rows are created in code: for each assignment `LayoutInflater` inflates
  `item_upcoming.xml`, the texts are filled in and the row is added to `upcomingContainer`.
- **Simple answer:** "The dashboard asks the database for the counts every time the screen appears, calculates the
  pending number, and builds the deadline rows from `item_upcoming.xml`."

## 4. XML layouts and UI components
- **Files:** `res/layout/activity_main.xml`, `activity_assignments.xml`, `item_assignment.xml`,
  `layout_bottom_nav.xml`; styles in `res/values/styles.xml`; colors in `res/values/colors.xml`
- **Components used:** `LinearLayout`, `FrameLayout`, `ScrollView`, `NestedScrollView`, `TextView`, `Button`,
  `EditText`/`TextInputEditText`, `Spinner`, `CheckBox`, `RadioGroup`, `ImageButton`, `CalendarView`,
  `RecyclerView`, `MaterialCardView` (rounded corners + shadow via `app:cardCornerRadius`, `app:cardElevation`),
  `FloatingActionButton`, `BottomNavigationView`
```xml
<com.google.android.material.card.MaterialCardView
    app:cardBackgroundColor="@color/white"
    app:cardCornerRadius="16dp"
    app:cardElevation="4dp"> ...
```
```xml
<include layout="@layout/layout_bottom_nav" />   <!-- reused navigation bar -->
```
- **How it works:** every screen = one layout file. `layout_weight` with `0dp` splits space (three equal stat
  cards). `style="@style/ScreenTitle"` gives every screen the same purple header. The bottom navigation bar is
  written once in `layout_bottom_nav.xml` and added to five screens with `<include>`. Colours and texts are in
  resource files (`@color/...`, `@string/...`) instead of being typed into the layouts.
- **Simple answer:** "Each screen has an XML layout. Cards are `MaterialCardView` with rounded corners and
  elevation. Repeated parts, such as the navigation bar, are separate layouts that I reuse with `<include>`."

## 5. Buttons and click listeners
- **File:** `MainActivity.kt`
- **Function:** `setupQuickButtons()`
```kotlin
findViewById<Button>(R.id.btnQuickAssignments).setOnClickListener {
    startActivity(Intent(this, AssignmentsActivity::class.java))
}
```
- **How it works:** `findViewById` links the Kotlin code to the XML view by its `android:id`.
  `setOnClickListener { ... }` registers a lambda that runs when the button is tapped. Inside, an `Intent` says
  "from this activity (`this`) go to `AssignmentsActivity`" and `startActivity` performs it.
  Other listeners in the project: `FloatingActionButton` (add), `ImageButton` (edit/delete in adapters),
  `CheckBox.setOnCheckedChangeListener`, `Spinner.onItemSelectedListener`, `CalendarView.setOnDateChangeListener`.
- **Simple answer:** "I find the button with `findViewById`, attach a click listener lambda and inside it start the
  next activity with an explicit Intent."

## 6. Collecting user input (and validation)
- **File:** `AddEditAssignmentActivity.kt`
- **Function:** `saveAssignment()` (first part)
```kotlin
val title = etTitle.text.toString().trim()
val subject = etSubject.text.toString().trim()
val description = etDescription.text.toString().trim()
val date = selectedDate

var valid = true
if (title.isEmpty()) {
    tilTitle.error = getString(R.string.error_title_required)
    valid = false
} else {
    tilTitle.error = null
}
...
if (!valid || date == null) return
```
- **How it works:** the text of each `TextInputEditText` is read with `.text.toString()`; `.trim()` removes leading and
  trailing spaces so " " is not accepted. The date is not typed; it comes from a `DatePickerDialog` and is kept in
  `selectedDate` (format `yyyy-MM-dd`). Each field is validated; the error is shown under the field through
  `TextInputLayout.error`; if anything is invalid the method returns and nothing is saved. Priority is read from the
  `RadioGroup` (`rgPriority.checkedRadioButtonId`). Similar validation exists in `AddEditExamActivity.saveExam()` and
  `AddEditTimetableActivity.saveEntry()` (which also checks that the end time is after the start time).
- **Simple answer:** "I read the fields, trim them, check that title, subject and date are not empty, show an error
  on the field if they are, and stop before the database is touched."

## 7. Adding assignments
- **Files:** `AddEditAssignmentActivity.kt`, `res/layout/activity_add_edit_assignment.xml`
- **Function:** `saveAssignment()` (second part); date picker in `onCreate()`
```kotlin
val assignment = Assignment(
    id = if (editId == -1L) 0 else editId,
    title = title, description = description, subject = subject,
    dueDate = date, priority = priority,
    isCompleted = existing?.isCompleted ?: false
)
val success = if (editId == -1L) {
    db.addAssignment(assignment) != -1L
} else {
    db.updateAssignment(assignment) > 0
}
if (success) { Toast...show(); finish() }
```
- **How it works:** the form fields become one `Assignment` object (a Kotlin data class). In "add" mode
  (`editId == -1`) `db.addAssignment()` is called; it returns the new row id, or -1 if the insert failed. On success a
  Toast is shown and `finish()` closes the form, which returns to the list; the list reloads in its `onResume()`.
- **Simple answer:** "I build an `Assignment` object from the form and give it to `DatabaseHelper.addAssignment`. If
  the insert returns an id I show a Toast and close the screen; the list refreshes itself when it becomes visible."

## 8. Saving data to SQLite
- **File:** `data/DatabaseHelper.kt`
- **Class:** `DatabaseHelper : SQLiteOpenHelper`
- **Functions:** `addAssignment()`, `assignmentValues()`
```kotlin
fun addAssignment(a: Assignment): Long =
    writableDatabase.insert(TABLE_ASSIGNMENTS, null, assignmentValues(a))

private fun assignmentValues(a: Assignment) = ContentValues().apply {
    put(COL_TITLE, a.title)
    put(COL_DESCRIPTION, a.description)
    put(COL_SUBJECT, a.subject)
    put(COL_DUE_DATE, a.dueDate)
    put(COL_PRIORITY, a.priority)
    put(COL_COMPLETED, if (a.isCompleted) 1 else 0)
}
```
- **How it works:** `ContentValues` is a map of column name → value. `insert()` generates the SQL `INSERT` for us and
  uses bound values, so there is no string concatenation of user input (no SQL injection). `id` is not included
  because `AUTOINCREMENT` creates it. SQLite has no boolean, so `isCompleted` is stored as 0/1.
- **Simple answer:** "I put the values into a `ContentValues` object and call `insert` on the writable database; the
  id is generated automatically and `insert` returns it."

## 9. Retrieving information from SQLite
- **Files:** `data/DatabaseHelper.kt`, `AssignmentsActivity.kt`
- **Functions:** `DatabaseHelper.queryList()`, `searchAssignments()`, `Cursor.toAssignment()`;
  `AssignmentsActivity.loadAssignments()`
```kotlin
private fun <T> queryList(table: String, selection: String?, args: Array<String>?,
                          orderBy: String?, limit: String? = null, mapper: (Cursor) -> T): List<T> {
    val result = mutableListOf<T>()
    readableDatabase.query(table, null, selection, args, null, null, orderBy, limit).use { cursor ->
        while (cursor.moveToNext()) {
            result.add(mapper(cursor))
        }
    }
    return result
}
```
```kotlin
// AssignmentsActivity.kt
val list = db.searchAssignments(etSearch.text.toString(), spFilter.selectedItemPosition)
adapter.updateData(list)
tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
```
- **How it works:** `query()` returns a `Cursor` (a pointer over the result rows). `moveToNext()` moves row by row;
  `toAssignment()` reads each column with `getColumnIndexOrThrow` and builds an `Assignment`. `.use { }` closes the
  cursor automatically. The result list is given to the adapter, which redraws the RecyclerView; if it is empty the
  "No assignments found" text is shown.
- **Simple answer:** "I run a query, loop through the Cursor, convert each row to an `Assignment` object and return a
  list. The activity gives that list to the RecyclerView adapter."

## 10. Updating assignments
- **Files:** `AssignmentsActivity.kt` (opens edit), `AddEditAssignmentActivity.kt`, `DatabaseHelper.kt`
- **Functions:** `onEdit` lambda, `AddEditAssignmentActivity.onCreate()/fillForm()`, `DatabaseHelper.updateAssignment()`
```kotlin
// AssignmentsActivity: the Edit button
val intent = Intent(this, AddEditAssignmentActivity::class.java)
intent.putExtra(AddEditAssignmentActivity.EXTRA_ID, assignment.id)
startActivity(intent)
```
```kotlin
// AddEditAssignmentActivity.onCreate
editId = intent.getLongExtra(EXTRA_ID, -1L)
if (editId != -1L) {
    existing = db.getAssignment(editId)
    ...
    fillForm(existing!!)
}
```
```kotlin
// DatabaseHelper
fun updateAssignment(a: Assignment): Int =
    writableDatabase.update(TABLE_ASSIGNMENTS, assignmentValues(a), "$COL_ID = ?", arrayOf(a.id.toString()))
```
- **How it works:** the same form is used for add and edit. The list passes the assignment id through the Intent
  (`putExtra`). The form reads it (`getLongExtra`); if it is not -1 it loads the record, fills the fields and the
  title changes to "Edit Assignment". On save, `update()` changes the row whose `id` matches (`WHERE id = ?`) and
  returns the number of changed rows (1 = success). The `isCompleted` value is preserved from the existing record.
- **Simple answer:** "Edit passes the assignment id in the Intent. The same form loads that record, and on Save I call
  `update` with `WHERE id = ?`."

## 11. Deleting assignments
- **Files:** `AssignmentsActivity.kt`, `DatabaseHelper.kt`
- **Functions:** `AssignmentsActivity.confirmDelete()`, `DatabaseHelper.deleteAssignment()`
```kotlin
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
```
```kotlin
fun deleteAssignment(id: Long): Int =
    writableDatabase.delete(TABLE_ASSIGNMENTS, "$COL_ID = ?", arrayOf(id.toString()))
```
- **How it works:** the delete button in the card calls `onDelete`, which shows a confirmation dialog so nothing is
  deleted by accident. Only the "Delete" button runs `db.deleteAssignment`, then `loadAssignments()` reloads the
  list so the item disappears immediately.
- **Simple answer:** "A confirmation dialog protects the user; when confirmed I call `delete` with the id and reload
  the list."

## 12. Marking tasks as completed
- **Files:** `adapters/AssignmentAdapter.kt`, `AssignmentsActivity.kt`, `DatabaseHelper.kt`
- **Functions:** `AssignmentAdapter.onBindViewHolder()`, `DatabaseHelper.setAssignmentCompleted()`
```kotlin
holder.cbDone.setOnCheckedChangeListener(null)
holder.cbDone.isChecked = a.isCompleted
holder.cbDone.setOnCheckedChangeListener { _, isChecked -> onCompletedChanged(a, isChecked) }
```
```kotlin
fun setAssignmentCompleted(id: Long, completed: Boolean): Int {
    val values = ContentValues().apply { put(COL_COMPLETED, if (completed) 1 else 0) }
    return writableDatabase.update(TABLE_ASSIGNMENTS, values, "$COL_ID = ?", arrayOf(id.toString()))
}
```
- **How it works:** the checkbox in each row calls back to the activity (`onCompletedChanged`), which updates only the
  `is_completed` column and reloads the list. The listener is set to `null` before `isChecked` is assigned, because
  RecyclerView reuses row views and otherwise setting the checkbox in code would fire the listener by mistake. In
  `onBindViewHolder` completed items get a strike-through title and reduced opacity.
- **Simple answer:** "The checkbox updates the `is_completed` column to 1 or 0 for that id; the list reloads, and the
  dashboard shows the new counts when it resumes."

## 13. Search and filtering
- **Files:** `AssignmentsActivity.kt`, `DatabaseHelper.kt`
- **Functions:** `onCreate()` (listeners), `DatabaseHelper.searchAssignments()`
```kotlin
etSearch.doAfterTextChanged { loadAssignments() }
spFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
        loadAssignments()
    }
    override fun onNothingSelected(parent: AdapterView<*>?) {}
}
```
```kotlin
if (query.isNotBlank()) {
    conditions.add("($COL_TITLE LIKE ? OR $COL_SUBJECT LIKE ? OR $COL_DESCRIPTION LIKE ?)")
    val like = "%${query.trim()}%"
    repeat(3) { args.add(like) }
}
when (filter) {
    FILTER_PENDING -> conditions.add("$COL_COMPLETED = 0")
    FILTER_COMPLETED -> conditions.add("$COL_COMPLETED = 1")
    FILTER_HIGH -> conditions.add("$COL_PRIORITY = ${Priority.HIGH}")
    ...
}
val where = if (conditions.isEmpty()) null else conditions.joinToString(" AND ")
```
- **How it works:** every keystroke or filter change calls `loadAssignments()`. `searchAssignments` builds a SQL
  `WHERE` clause from a list of conditions joined with `AND`: text search uses `LIKE '%text%'` on title, subject
  and description (user text is passed through `?` placeholders), and the filter adds one fixed condition. Results
  are ordered `is_completed ASC, due_date ASC` (pending first, nearest deadline first).
- **Simple answer:** "Typing or choosing a filter calls the same method, which builds a `WHERE` clause with `LIKE`
  for the text and an extra condition for the filter, then returns the matching list."

## 14. Deadline calculations
- **File:** `util/DateUtils.kt`
- **Functions:** `daysUntil()`, `remainingText()`, `today()`, `format()`
```kotlin
fun daysUntil(date: String): Int {
    val target = parse(date) ?: return 0
    val todayDate = parse(today()) ?: return 0
    return Math.round((target.time - todayDate.time) / MILLIS_PER_DAY).toInt()
}

fun remainingText(context: Context, days: Int): String = when {
    days < 0 -> context.getString(R.string.overdue_by_days, -days)
    days == 0 -> context.getString(R.string.due_today)
    days == 1 -> context.getString(R.string.due_tomorrow)
    else -> context.getString(R.string.days_left, days)
}
```
- **How it works:** dates are stored as `yyyy-MM-dd` text. To count days, both the due date and today are parsed to
  midnight timestamps (milliseconds); their difference divided by 86 400 000 (ms per day) gives the days. `round`
  protects against daylight-saving hour changes. Negative = overdue. The adapter shows the text in red when it is
  overdue. Because the format is year-month-day, plain text comparison and sorting (`ORDER BY due_date`,
  `it.date >= today`) also give the correct chronological order.
- **Simple answer:** "I convert both dates to milliseconds at midnight, subtract, divide by the milliseconds in a
  day, and turn the number into text such as '3 days left' or 'Overdue by 2 day(s)'."

## 15. Examination management
- **Files:** `ExamsActivity.kt`, `AddEditExamActivity.kt`, `adapters/ExamAdapter.kt`, `DatabaseHelper.kt`,
  layouts `activity_exams.xml`, `item_exam.xml`, `activity_add_edit_exam.xml`
- **Functions:** `ExamsActivity.loadExams()`, `AddEditExamActivity.saveExam()`, `DatabaseHelper.addExam() / getAllExams() /
  getNextExam() / updateExam() / deleteExam()`
```kotlin
// ExamsActivity.loadExams
val (past, upcoming) = db.getAllExams().partition { DateUtils.daysUntil(it.examDate) < 0 }
val sorted = upcoming + past
adapter.updateData(sorted)
```
```kotlin
// DatabaseHelper
fun getNextExam(): Exam? =
    queryList(TABLE_EXAMS, "$COL_EXAM_DATE >= ?", arrayOf(DateUtils.today()), "$COL_EXAM_DATE ASC", "1") {
        it.toExam()
    }.firstOrNull()
```
- **How it works:** exams follow exactly the same pattern as assignments (list → form → database). `partition`
  splits the list into past and upcoming exams so upcoming exams are shown first. `getNextExam()` (used on the
  dashboard) selects exams from today onwards, sorted by date, with `LIMIT 1`. The badge in `ExamAdapter` is red
  when 7 days or fewer remain.
- **Simple answer:** "Exams use the same CRUD pattern as assignments. I sort upcoming exams first, and the dashboard
  asks the database for the nearest future exam with `LIMIT 1`."

## 16. Timetable implementation
- **Files:** `TimetableActivity.kt`, `AddEditTimetableActivity.kt`, `adapters/TimetableAdapter.kt`,
  `DatabaseHelper.kt` (`seedSampleData`, timetable CRUD)
- **Functions:** `TimetableActivity.loadTimetable()`, `TimetableAdapter.onBindViewHolder()`,
  `AddEditTimetableActivity.saveEntry()`
```kotlin
for (day in 1..7) {
    rows.add(TimetableRow.Header(day))
    val classesOfDay = all.filter { it.dayOfWeek == day }
    if (classesOfDay.isEmpty()) rows.add(TimetableRow.Empty)
    else classesOfDay.forEach { rows.add(TimetableRow.Entry(it)) }
}
```
```kotlin
sealed class TimetableRow {
    data class Header(val day: Int) : TimetableRow()
    data class Entry(val entry: TimetableEntry) : TimetableRow()
    object Empty : TimetableRow()
}
```
- **How it works:** the table stores `day_of_week` (1–7) and `HH:mm` times. The list is ordered
  `day_of_week ASC, start_time ASC`. The activity builds a list of three row types (day header, class, "No
  classes"), and `TimetableAdapter` uses `getItemViewType()` to inflate a different layout for each type. The 11
  sample classes are inserted by `seedSampleData()`. The form uses a `Spinner` for the day, `TimePickerDialog` for
  times, and rejects an end time that is not after the start time (`end <= start` — valid because zero-padded
  `HH:mm` text compares correctly).
- **Simple answer:** "Classes are stored with a weekday number and times. I build a list with a header for each day
  and the classes under it, and the adapter shows three different row layouts."

## 17. Navigation between activities
- **Files:** `BaseActivity.kt`, `res/menu/bottom_nav_menu.xml`, `res/layout/layout_bottom_nav.xml`, each main activity
- **Functions:** `BaseActivity.setupBottomNav()`, `BaseActivity.navigateTo()`
```kotlin
protected fun setupBottomNav() {
    val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
    nav.selectedItemId = navItemId
    nav.setOnItemSelectedListener { item ->
        if (item.itemId != navItemId) navigateTo(item.itemId)
        true
    }
}
```
```kotlin
val intent = Intent(this, target)
if (itemId == R.id.nav_home) {
    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    startActivity(intent)
} else {
    startActivity(intent)
    if (this !is MainActivity) finish()
}
```
- **How it works:** the five main activities extend `BaseActivity`, which holds the navigation code once; each child
  only declares `override val navItemId = R.id.nav_...`. Tapping a tab starts the matching activity with an
  explicit Intent. Going Home uses `CLEAR_TOP | SINGLE_TOP` to return to the existing dashboard; going to another
  tab finishes the current tab screen so the back stack stays `Home → current tab`. Add/edit screens are opened
  with Intents (with `putExtra` for the record id) and close with `finish()`.
- **Simple answer:** "A BaseActivity contains the bottom-navigation code. Each tab starts its activity with an
  explicit Intent; the old tab is finished so the back button always returns to the dashboard."

## 18. Database creation and table structure
- **File:** `data/DatabaseHelper.kt`
- **Functions:** `onCreate()`, `onUpgrade()`, `seedSampleData()`
```kotlin
class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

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
        ... // exams and timetable tables
        seedSampleData(db)
    }
}
```
- **How it works:** `SQLiteOpenHelper` manages the database file `studymate.db` (stored privately at
  `/data/data/com.example.studymate/databases/`). `onCreate` runs only once, the first time the database is
  opened; it creates three tables and inserts sample data. If `DATABASE_VERSION` is increased, `onUpgrade` runs
  (here it drops and recreates the tables). Table and column names are constants in the companion object, so a
  typo can't make Kotlin and SQL disagree. The full column list is in `docs/01_Project_Documentation.md`.
- **Simple answer:** "`DatabaseHelper` extends `SQLiteOpenHelper`. Its `onCreate` runs the first time the app opens
  the database and creates the assignments, exams and timetable tables with an auto-increment primary key."

---

## Bonus: Calendar screen (if asked)
- **File:** `CalendarActivity.kt`, `adapters/EventAdapter.kt`
- **Functions:** `loadAllEvents()`, `showEvents()`
```kotlin
db.searchAssignments("", DatabaseHelper.FILTER_PENDING).forEach { a ->
    events.add(CalendarEvent(a.title, a.subject, a.dueDate, CalendarEvent.TYPE_ASSIGNMENT))
}
db.getAllExams().forEach { e -> ... events.add(CalendarEvent(e.subject, subtitle, e.examDate, CalendarEvent.TYPE_EXAM)) }
return events.sortedBy { it.date }
```
- **Simple answer:** "I convert pending assignments and all exams into one `CalendarEvent` list, sort it by date,
  and either show all upcoming ones or filter by the day tapped in the `CalendarView`."

## Quick map: "Where is...?"
| Question | Open |
|---|---|
| Which screen starts first? | `AndroidManifest.xml` |
| SQL `CREATE TABLE` | `DatabaseHelper.onCreate()` |
| Insert / update / delete | `DatabaseHelper.addAssignment / updateAssignment / deleteAssignment` |
| Search SQL | `DatabaseHelper.searchAssignments()` |
| Input validation | `AddEditAssignmentActivity.saveAssignment()` |
| RecyclerView row layout | `item_assignment.xml` + `AssignmentAdapter` |
| Days remaining | `DateUtils.daysUntil()` |
| Bottom navigation | `BaseActivity.kt`, `bottom_nav_menu.xml` |
| Colors / theme | `values/colors.xml`, `values/themes.xml` |
| App icon | `drawable/ic_launcher_foreground.xml`, `mipmap-*` |
