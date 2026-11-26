package com.example.studymate

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

/**
 * Parent class of the five main screens (Home, Assignments, Timetable, Exams, Calendar).
 * It contains the bottom navigation bar logic so we write it only once.
 */
abstract class BaseActivity : AppCompatActivity() {

    /** The menu item id (R.id.nav_...) that belongs to the child screen. */
    protected abstract val navItemId: Int

    /** Call this in onCreate() after setContentView(). */
    protected fun setupBottomNav() {
        val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
        nav.selectedItemId = navItemId
        nav.setOnItemSelectedListener { item ->
            if (item.itemId != navItemId) {
                navigateTo(item.itemId)
            }
            true
        }
    }

    override fun onResume() {
        super.onResume()
        // Make sure the correct tab is highlighted when coming back to this screen
        findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId = navItemId
    }

    private fun navigateTo(itemId: Int) {
        val target = when (itemId) {
            R.id.nav_home -> MainActivity::class.java
            R.id.nav_assignments -> AssignmentsActivity::class.java
            R.id.nav_timetable -> TimetableActivity::class.java
            R.id.nav_exams -> ExamsActivity::class.java
            else -> CalendarActivity::class.java
        }
        val intent = Intent(this, target)
        if (itemId == R.id.nav_home) {
            // Go back to the existing dashboard instead of creating a new one
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
        } else {
            startActivity(intent)
            // Keep the back stack short: Home -> current tab
            if (this !is MainActivity) finish()
        }
        overridePendingTransition(0, 0)
    }
}
