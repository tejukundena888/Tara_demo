package com.example.tara

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import storage.SharedPrefsHelper

/**
 * MainScreenActivity:
 * -------------------
 * Main dashboard after login.
 * Uses SharedPrefs for session info and DB for storing user data.
 */
class MainScreenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_screen)

        // ✅ Ensure session exists
        if (!SharedPrefsHelper.hasAccount(this)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // 🧠 Get session details
        val username = SharedPrefsHelper.getUsername(this) ?: "beautiful soul"
        val isAnon = SharedPrefsHelper.isUserAnonymous(this)

        // ✨ Greeting
        findViewById<TextView>(R.id.tvGreeting).text = "✨ Welcome, $username!"


        // 🛡 Guardian feature
        val btnGuardianAlert = findViewById<Button>(R.id.btnGuardianAlert)
        btnGuardianAlert.isEnabled = !isAnon  // Disable if anonymous
        btnGuardianAlert.setOnClickListener {
            if (!isAnon) {
                startActivity(Intent(this, GuardianActivity::class.java))
            } else {
                // Optional: You can still show a toast if clicked, but since disabled, it won't be clickable
                Toast.makeText(this, "Guardian feature not available for anonymous users", Toast.LENGTH_SHORT).show()
            }
        }

        // 📔 Mood Journal
        findViewById<Button>(R.id.btnMoodJournal).setOnClickListener {
            startActivity(Intent(this, MoodJournalActivity::class.java))
        }

        // 👤 My Account
        findViewById<Button>(R.id.btnMyAccount).setOnClickListener {
            startActivity(Intent(this, AccountActivity::class.java))
        }

        // 💌 Letters
        findViewById<Button>(R.id.btnUnsentLetters).setOnClickListener {
            startActivity(Intent(this, LettersActivity::class.java))
        }

        // ✅ Check-In
        findViewById<Button>(R.id.btnMain).setOnClickListener {
            startActivity(Intent(this, CheckInActivity::class.java))
        }
    }

    // ✅ Inflate menu
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu) // make sure you have main_menu.xml in res/menu

        return true
    }

    // ✅ Handle menu clicks (logout here)
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                // Clear session
                SharedPrefsHelper.clearCredentials(this)

                // Redirect to DashboardActivity
                val intent = Intent(this, DashboardActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
