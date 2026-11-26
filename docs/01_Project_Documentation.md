# StudyMate – Project Documentation

## 1. Project overview
StudyMate is an Android application that helps a university student organise study life in one place:
assignments with deadlines and priorities, an examination tracker, a weekly timetable and a calendar of
important academic dates. All data is stored locally in an SQLite database, so the app works offline and the
data is still there after the app is closed and reopened.

## 2. Objectives
- Apply the topics of the Mobile Application Development course in one complete application:
  activities, XML layouts, RecyclerView, Intents, SQLite, input validation and the activity lifecycle.
- Provide complete CRUD (Create, Read, Update, Delete) for assignments, examinations and timetable entries.
- Keep the architecture simple enough to be fully explained in an oral examination.

## 3. Technologies used
| Item | Choice |
|---|---|
| IDE | Android Studio |
| Language | Kotlin (no Java) |
| UI | XML layouts, Material Components, RecyclerView, CardView (MaterialCardView) |
| Database | SQLite through `SQLiteOpenHelper` |
| Package / name | `com.example.studymate` / StudyMate |
| SDK | Min API 24, compile/target API 34 |
| Build | Gradle (Groovy DSL), AGP 8.5.2, Kotlin 1.9.24 |
| Libraries | core-ktx, appcompat, material, constraintlayout, recyclerview, cardview |

## 4. Main features
**Dashboard** – greeting (morning/afternoon/evening), today's date, next exam, statistics (total / completed /
pending assignments), five quick buttons, list of the 5 nearest pending deadlines. Updates every time the screen
becomes visible.

**Assignments** – add, edit, delete, mark completed (checkbox), title + description + subject + due date
(date picker) + priority (Low/Medium/High), live search (title, subject, description), filter (all, pending,
completed, high, medium, low priority), remaining days ("3 days left", "Due today", "Overdue by 2 day(s)").

**Examinations** – add, edit, delete; subject, date and notes; upcoming exams are shown first, finished exams at the
bottom; colour badge shows days left (red when 7 days or fewer).

**Weekly timetable** – Monday to Sunday with headers, class time, subject and classroom; realistic sample data;
add, edit and delete classes (time pickers, day drop-down, end time must be after start time).

**Calendar** – a calendar view plus a list of all upcoming assignments and exams. Tap a day to see the events of that
day; "Show all upcoming" returns to the full list.

**Navigation** – bottom navigation bar (Home, Assignments, Timetable, Exams, Calendar) on all five main screens
and quick buttons on the dashboard.

## 5. Database structure
Database file: `studymate.db` (version 1). Created in `DatabaseHelper.onCreate()`.

**Table `assignments`**
| Column | Type | Notes |
|---|---|---|
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| title | TEXT | NOT NULL |
| description | TEXT | |
| subject | TEXT | NOT NULL |
| due_date | TEXT | NOT NULL, format `yyyy-MM-dd` |
| priority | INTEGER | NOT NULL, 0 = Low, 1 = Medium, 2 = High |
| is_completed | INTEGER | NOT NULL, 0 = pending, 1 = completed |

**Table `exams`**
| Column | Type | Notes |
|---|---|---|
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| subject | TEXT | NOT NULL |
| exam_date | TEXT | NOT NULL, `yyyy-MM-dd` |
| notes | TEXT | |

**Table `timetable`**
| Column | Type | Notes |
|---|---|---|
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| day_of_week | INTEGER | NOT NULL, 1 = Monday ... 7 = Sunday |
| subject | TEXT | NOT NULL |
| start_time | TEXT | NOT NULL, `HH:mm` |
| end_time | TEXT | NOT NULL, `HH:mm` |
| room | TEXT | "TBA" when left empty |

The tables are independent (no foreign keys) because the calendar combines assignments and exams in code.
On the first start, `seedSampleData()` inserts 11 timetable entries, 3 assignments and 2 exams
(dates relative to the installation day) so the app does not look empty. The user can delete them.

## 6. Architecture
A simple layered structure, without any complicated pattern:

```
 XML layouts (res/layout)            what the user sees
        ▲  findViewById
 Activities (MainActivity, ...)      handle clicks, validation, call the database, update the screen
        │  uses                        ▲ 
 Adapters (RecyclerView)             turn a list of objects into rows on the screen
        │
 DatabaseHelper (SQLiteOpenHelper)   the ONLY class that contains SQL / CRUD methods
        │
 Models.kt (data classes)            Assignment, Exam, TimetableEntry, CalendarEvent
 DateUtils.kt                        date/time helpers (formatting, remaining days, pickers)
```
Flow of an "add" operation: Form (XML) → `AddEditAssignmentActivity.saveAssignment()` validates input →
creates an `Assignment` object → `DatabaseHelper.addAssignment()` inserts the row → `finish()` →
the previous screen's `onResume()` reloads the list from the database.

`BaseActivity` is the parent of the five main screens and contains the bottom navigation code once.

## 7. Adding the app icon (already done)
The icon (purple background, white graduation cap, yellow checkmark) is already wired into the project:
- `res/drawable/ic_launcher_foreground.xml` – vector artwork (cap + checkmark)
- `res/values/colors.xml` – `ic_launcher_background` (purple)
- `res/mipmap-anydpi-v26/ic_launcher.xml` and `ic_launcher_round.xml` – adaptive icons (Android 8+)
- `res/mipmap-mdpi … xxxhdpi/ic_launcher.png` and `ic_launcher_round.png` – real PNG files (Android 7.x)
- `icon/ic_launcher_512.png` – a 512×512 picture for your report or slides
- `AndroidManifest.xml` – `android:icon="@mipmap/ic_launcher"` and `android:roundIcon="@mipmap/ic_launcher_round"`

To replace it with your own artwork in Android Studio: right-click `res` → *New* → *Image Asset* → choose
*Launcher Icons (Adaptive and Legacy)*, select your image, and click *Next → Finish*.

## 8. Opening and running the project
1. Open Android Studio → `File > Open` → select the `StudyMate` folder.
2. Wait until "Gradle sync" finishes (first time: downloads Gradle 8.7 and libraries; internet required).
3. If asked, install the Android SDK Platform 34 (SDK Manager).
4. Select an emulator (e.g. Pixel 6, API 34) or a real phone and press **Run ▶**.
5. If sync fails: *File → Invalidate Caches → Invalidate and Restart*, or use the alternative approach in `README.md`.

## 9. Manual testing checklist
Tick every line when you have tested it on the emulator.

**Startup / dashboard**
- [ ] App starts and shows the StudyMate icon in the launcher.
- [ ] Greeting and today's date are shown; next exam text is shown.
- [ ] Statistics show Total 3, Completed 0, Pending 3 on a fresh install.
- [ ] Upcoming deadlines list shows the 3 sample assignments, nearest first.
- [ ] Each quick button opens the correct screen; "Add Assignment" opens an empty form.
- [ ] Tapping a deadline row opens that assignment in edit mode.

**Assignments**
- [ ] Add: leaving title/subject/date empty shows error messages and does not save.
- [ ] Add: a valid assignment appears in the list, and the dashboard numbers change.
- [ ] Edit: values are pre-filled; after saving the list shows the changes.
- [ ] Delete: a confirmation dialog appears; after "Delete" the item disappears; "Cancel" keeps it.
- [ ] Checkbox: marks completed (strike-through, faded); dashboard Completed/Pending numbers update.
- [ ] Un-checking returns it to pending.
- [ ] Search by part of a title, subject and description works; clearing the text shows all again.
- [ ] Each filter option (pending, completed, high, medium, low) shows the right items.
- [ ] Remaining days text: future date, tomorrow, today and a past date ("Overdue", red text).

**Exams**
- [ ] Add exam with subject + date (+ notes); empty subject/date is rejected.
- [ ] Edit and delete work; list is sorted with upcoming exams first.
- [ ] An exam with a past date shows "Finished".
- [ ] Dashboard "Next exam" changes when you add an earlier exam.

**Timetable**
- [ ] Monday–Sunday headers are visible; Sunday shows "No classes".
- [ ] Add a class (choose day, times, room); it appears under the right day in time order.
- [ ] End time earlier than start time is rejected.
- [ ] Empty room is saved as "TBA".
- [ ] Edit and delete a class.

**Calendar**
- [ ] Upcoming assignments and exams are listed with badges (Assignment / Exam).
- [ ] Tapping a date with an event shows only that event; a date without events shows the empty message.
- [ ] "Show all upcoming" restores the full list.
- [ ] Completed assignments are not listed.

**Navigation and persistence**
- [ ] Every bottom-navigation tab works from every main screen; the correct tab is highlighted.
- [ ] Back from a tab returns to the dashboard.
- [ ] Rotate the phone: the app does not crash and the data is still shown.
- [ ] Close the app completely (swipe it away) and reopen: all data is still there.

## 10. Known limitations
- Not compiled or run by the author of this package: build it once and run the checklist above.
- No reminders or notifications.
- The calendar widget cannot draw dots under days that have events; events are shown in the list below it.
- Overdue assignments stay in the pending list (shown in red) until the student completes them.
- Timetable does not detect overlapping classes.
- Lists are refreshed with `notifyDataSetChanged()` (simple, but without item animations).
- The sample data is added once at database creation; if you want a fresh start, uninstall the app
  (or *Settings → Apps → StudyMate → Storage → Clear data*) and the sample data is created again.
- `onUpgrade()` drops and recreates tables (acceptable for a student project, not for a production app).
- Portrait layouts are optimised; landscape works but is not specially designed.
