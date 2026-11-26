# StudyMate – Your Personal Student Planner

Android student planner written in **Kotlin**, **XML layouts** and **SQLite (SQLiteOpenHelper)**.
Package: `com.example.studymate` · Min SDK: 24 (Android 7.0) · Target/Compile SDK: 34

No Java, no Jetpack Compose, no Firebase, no external database.

## Quick start

1. Install **Android Studio** (any recent version).
2. `File > Open` and select this `StudyMate` folder. Wait for *Gradle sync* to finish.
   (Android Studio downloads Gradle 8.7 and the dependencies automatically; internet is needed once.)
3. Create/choose an emulator (Device Manager) or plug in a phone with USB debugging.
4. Press the green **Run** button.

If Android Studio offers to "Upgrade" the Android Gradle Plugin, you can accept; the code does not depend on the exact version.

**Alternative (if opening the folder gives problems):** create a new *Empty Views Activity* project
(Language: Kotlin, Package: `com.example.studymate`, Min SDK: API 24, Build config: Groovy DSL), delete the generated
`MainActivity`/layout/theme files, then copy `app/src/main/java`, `app/src/main/res`, `AndroidManifest.xml`
and the `dependencies { }` block of `app/build.gradle` from this project.

## Project structure

```
StudyMate/
├── settings.gradle, build.gradle, gradle.properties
├── gradle/wrapper/gradle-wrapper.properties
├── icon/ic_launcher_512.png                  (the app icon as a normal picture)
├── docs/
│   ├── 01_Project_Documentation.md           (overview, database, run + test instructions)
│   ├── 02_Code_Demonstration_Guide.md        (18 topics: file, class, function, code, explanation, short answer)
│   └── 03_Lecturer_Questions_and_Answers.md  (30 questions with answers)
└── app/
    ├── build.gradle, proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/example/studymate/
        │   ├── MainActivity.kt                (Dashboard)
        │   ├── BaseActivity.kt                (bottom navigation shared by 5 screens)
        │   ├── AssignmentsActivity.kt         (list, search, filter)
        │   ├── AddEditAssignmentActivity.kt   (add + edit form)
        │   ├── ExamsActivity.kt / AddEditExamActivity.kt
        │   ├── TimetableActivity.kt / AddEditTimetableActivity.kt
        │   ├── CalendarActivity.kt
        │   ├── data/   Models.kt, DatabaseHelper.kt
        │   ├── util/   DateUtils.kt
        │   └── adapters/ AssignmentAdapter, ExamAdapter, TimetableAdapter, EventAdapter
        └── res/
            ├── layout/   (activity_*.xml, item_*.xml, layout_bottom_nav.xml)
            ├── drawable/ (vector icons, rounded shapes, ic_launcher_foreground.xml)
            ├── mipmap-*/ (launcher icon: PNG for every density + adaptive icon)
            ├── values/   (colors, strings, themes, styles)
            ├── menu/     (bottom_nav_menu.xml)
            └── color/    (nav_item_color.xml)
```

## Honest note about testing

This project was generated and checked **statically** (all XML files are well-formed, every `R.id`, `R.string`,
`R.layout`, `R.drawable` ... reference exists, every `findViewById` id exists in the matching layout, all activities are
declared in the manifest). It has **not been compiled or run on an emulator or device** by the author of this
package. Build it once in Android Studio and walk through the checklist in `docs/01_Project_Documentation.md`
before your presentation.
