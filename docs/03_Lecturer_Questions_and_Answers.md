# StudyMate – 30 Possible Lecturer Questions and Answers

Answers match the actual code of this project. File names are given so you can open them if asked "show me".

---

### A. Android basics

**1. What is an Activity, and how many does StudyMate have?**
An Activity is one screen of the app. StudyMate has eight: `MainActivity` (dashboard), `AssignmentsActivity`,
`ExamsActivity`, `TimetableActivity`, `CalendarActivity`, and three add/edit forms
(`AddEditAssignmentActivity`, `AddEditExamActivity`, `AddEditTimetableActivity`). All are declared in
`AndroidManifest.xml`.

**2. Why must every activity be declared in the manifest, and what does `android:exported` mean?**
Android only starts activities it knows about; an undeclared activity causes `ActivityNotFoundException`.
`exported="true"` lets other apps/the launcher start it (needed for `MainActivity`); the other activities are
`false`, so only StudyMate can open them.

**2b. How does Android know which screen to open first?**
`MainActivity` has an intent filter with action `MAIN` and category `LAUNCHER`.

**3. Explain the activity lifecycle methods you used.**
`onCreate` – runs once when the screen is created: set the layout, find views, create the database helper, set
listeners. `onResume` – runs every time the screen becomes visible again; I reload the data there so lists and
statistics are fresh after returning from an add/edit screen. `finish()` closes an activity and goes back.

**4. Why do you reload data in `onResume()` instead of only in `onCreate()`?**
When the user adds an assignment and returns, the previous activity is *resumed*, not created again, so `onCreate`
does not run. `onResume` runs in both cases, so the screen is always up to date.

**5. What is an Intent? What is the difference between explicit and implicit?**
An Intent is a message that asks Android to do something, such as starting an activity. An explicit Intent names the
exact class (`Intent(this, AssignmentsActivity::class.java)`) – used everywhere in StudyMate. An implicit Intent
only describes an action (for example "open a web page") and Android chooses the app.

**6. How do you pass data between activities?**
With Intent extras: `intent.putExtra(AddEditAssignmentActivity.EXTRA_ID, assignment.id)`; the receiving activity reads
`intent.getLongExtra(EXTRA_ID, -1L)`. I pass only the id and reload the full record from the database, which keeps the
data consistent. `-1` is the default meaning "no id = add mode".

**7. How does one form work for both adding and editing?**
The form checks whether an id was passed. `editId == -1L` → add mode, empty form, calls `addAssignment`. Otherwise →
edit mode: it loads the record, fills the fields via `fillForm()`, changes the title to "Edit Assignment", and calls
`updateAssignment` on save.

### B. UI and layouts

**8. Why did you use RecyclerView instead of ListView?**
RecyclerView reuses (recycles) row views that scroll out of the screen, so it is efficient for long lists, and it
is the current standard. The adapter creates a row layout (`item_assignment.xml`) per item.

**9. What does an adapter do? What is a ViewHolder?**
The adapter connects the data list to the RecyclerView: `onCreateViewHolder` inflates a row layout,
`onBindViewHolder` fills it with one item's data, `getItemCount` returns the list size. A ViewHolder keeps references
to the row's views so `findViewById` is not called again and again while scrolling.

**10. What is `findViewById`, and what does `lateinit` mean?**
`findViewById(R.id.x)` links a view from the XML layout to a Kotlin variable by its id. `lateinit var` promises the
compiler the variable is assigned later (in `onCreate`) instead of at declaration, so it need not be nullable.

**11. What do `match_parent`, `wrap_content` and `layout_weight` with `0dp` mean?**
`match_parent` fills the parent, `wrap_content` is only as big as the content. With `layout_width="0dp"` and
`layout_weight="1"` the free space is shared; the three dashboard statistic cards each have weight 1, so they are
equally wide.

**12. How did you build the bottom navigation without copying code five times?**
`layout_bottom_nav.xml` contains the `BottomNavigationView`; the five screens add it with `<include>`. The Kotlin
logic is in `BaseActivity`, which the five main activities extend (inheritance). Each child only defines
`navItemId`.

**13. Why does the timetable adapter have three view types? What is a sealed class?**
The timetable list contains day headers, classes and a "No classes" row, each with a different layout. A `sealed class
TimetableRow` lists exactly these possibilities (Header, Entry, Empty), so the compiler knows all cases, and
`getItemViewType()` returns a different type number for each so the adapter inflates the right layout.

**14. Where are colours, texts and the theme defined, and why not in the layouts?**
`values/colors.xml`, `strings.xml`, `themes.xml`, `styles.xml`. Central resources keep the design consistent (change
the purple once, it changes everywhere) and make translation possible. The theme `Theme.StudyMate` extends a Material
Components theme with `colorPrimary` = purple.

### C. SQLite and data

**15. What is SQLiteOpenHelper and why did you use it?**
A helper class that creates the database file the first time (`onCreate`), upgrades it when the version number
changes (`onUpgrade`) and gives access through `readableDatabase`/`writableDatabase`. It was required by the project
and avoids manually managing the file.

**16. What is the difference between `onCreate` and `onUpgrade`?**
`onCreate` runs once when the database file does not exist yet; it creates the tables. `onUpgrade` runs when
`DATABASE_VERSION` is increased; mine drops and recreates the tables (simple, but it deletes data – a real app would
migrate with `ALTER TABLE`).

**17. Where is the database stored, and why does the data persist?**
In the app's private storage: `/data/data/com.example.studymate/databases/studymate.db`. It is a file on the
phone, not in memory, so it survives closing the app. It is deleted only if the app is uninstalled or its data cleared.

**18. What is `ContentValues` and what does `insert` return?**
`ContentValues` is a key–value map (column → value). `insert()` builds the SQL for me and returns the new row id,
or -1 if it failed. `update()` and `delete()` return the number of affected rows.

**19. How do you protect against SQL injection?**
I never put user text directly into SQL. Values go through `ContentValues` or `?` placeholders with `selectionArgs`
(for example `"$COL_ID = ?", arrayOf(id.toString())` and the search `LIKE ?`). SQLite treats them as data, not code.
The only values inserted into the SQL string are my own constants.

**20. What is a Cursor and why do you use `.use { }`?**
A Cursor points to the rows of a query result; `moveToNext()` goes to the next row. Cursors must be closed, otherwise
resources leak; Kotlin's `.use { }` closes it automatically, even if an exception occurs.

**21. Why are dates stored as text `yyyy-MM-dd`?**
SQLite has no date type. In this format alphabetical order equals chronological order, so `ORDER BY due_date` and
comparisons like `exam_date >= today` work directly. Times are `HH:mm` for the same reason. I also use
`SimpleDateFormat`, which works on API 24; `java.time` needs API 26 or desugaring.

**22. How does the search and filter work?**
`searchAssignments(query, filter)` builds a `WHERE` clause. Text: `title LIKE ? OR subject LIKE ? OR description LIKE ?`
with `%text%`. Filter: one extra condition (`is_completed = 0`, `priority = 2`, ...). Conditions are joined with
`AND`, and results are ordered pending-first, then by nearest due date.

**23. How are the remaining days calculated?**
`DateUtils.daysUntil()` parses the due date and today's date (both at midnight), subtracts the milliseconds, divides by
86 400 000 and rounds. Negative means overdue. `remainingText()` turns it into "3 days left", "Due today", "Due
tomorrow" or "Overdue by N day(s)".

**24. How is the UI refreshed after a database change?**
After `add/update/delete/setCompleted` the activity calls `loadAssignments()` (or the exam/timetable equivalent), which
queries the database again and calls `adapter.updateData(list)` → `notifyDataSetChanged()`. After returning from a
form, `onResume()` does the same.

### D. Kotlin and design

**25. What is a data class and why did you use it?**
A data class (`Assignment`, `Exam`, `TimetableEntry`, `CalendarEvent`) is a class mainly holding data; Kotlin
generates `equals`, `toString`, `copy` automatically. It gives a clear object model between the database rows and the
UI instead of passing loose values around.

**26. Explain `?`, `?:` and `!!` in your code.**
`String?` can be null. `?:` (Elvis) gives a default: `getString(...) ?: ""`. `!!` forces non-null and would crash if
null; I only use it in `existing!!` right after checking `existing == null` and finishing the activity.

**27. Why do you have a `BaseActivity`? What is inheritance here?**
To avoid duplicating the navigation bar logic: `MainActivity`, `AssignmentsActivity`, `ExamsActivity`,
`TimetableActivity` and `CalendarActivity` extend `BaseActivity`, which extends `AppCompatActivity`. `navItemId` is an
`abstract val` every child must define; `setupBottomNav()` and `navigateTo()` are inherited.

**28. Why is the checkbox listener set to `null` before `isChecked` is set in the adapter?**
RecyclerView recycles rows. When a recycled row is bound to another assignment I set `isChecked` in code; if the old
listener were still attached it would fire and wrongly update the database. Removing it first avoids that bug.

### E. Evaluation and improvement

**29. What are the limitations of your app, and how would you improve it?**
No notifications or reminders; no overlap detection in the timetable; `notifyDataSetChanged()` has no animations
(improve with `DiffUtil`/`ListAdapter`); each activity creates its own `DatabaseHelper` (improve with a singleton or
Repository); the database runs on the main thread, which is fine for tiny data but a bigger app should use background
threads or Room with coroutines; no cloud backup. These were left out on purpose to keep the project explainable.

**30. Why SQLiteOpenHelper and XML and not Room or Jetpack Compose?**
The assignment required the techniques taught in the course: XML layouts and SQLite with `SQLiteOpenHelper`. Room
adds an abstraction (annotations, DAOs) over the same SQLite; Compose replaces XML. Using the traditional approach
shows I understand what happens underneath: tables, SQL, cursors and views.

---

### Extra quick questions you might get
- **What does `finish()` do?** Closes the current activity and returns to the previous one.
- **What does a `Toast` do?** Shows a short message that disappears automatically.
- **What is `AlertDialog` for?** The delete confirmation so the user cannot delete by accident.
- **What is `companion object`?** Kotlin's replacement for Java `static`: constants such as table names and `EXTRA_ID`.
- **What is `minSdk 24`?** The app runs on Android 7.0 and newer.
- **What is Gradle?** The build system; `build.gradle` lists the SDK versions and dependencies (libraries).
- **What is the R class?** Generated list of resource ids: `R.id.btnSave`, `R.layout.activity_main`, `R.string.save`.
