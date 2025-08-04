
package com.example.tara

import android.content.ContentValues
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.tara.storage.UserScopedDBHelper
import storage.SharedPrefsHelper
import java.text.SimpleDateFormat
import java.util.*
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.example.tara.utils.SoundHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * MoodJournalActivity - UPDATED WITH CENTRALIZED DB AND DEBUG LOGGING
 * ----------------
 * Modifications:
 * ✅ Uses UserScopedDBHelper for all database operations
 * ✅ Maintains existing UI and logic for journal entries
 * ✅ Scopes all data to current user via SharedPrefsHelper
 * ✅ Adds logging for debugging guardian alerts
 * ✅ Uses insertGuardianAlertForRecipient for storing alerts to guardians
 */
class MoodJournalActivity : AppCompatActivity() {

    // UI Components
    private lateinit var moodSpinner: Spinner
    private lateinit var journalEntry: EditText
    private lateinit var btnSave: Button
    private lateinit var savedText: TextView

    // Centralized DB Helper
    private lateinit var dbHelper: UserScopedDBHelper
    private lateinit var currentUser: String

    // List of negative moods that trigger guardian alerts
    private val negativeMoods = listOf("Sad", "Depressed", "Angry", "Lonely", "Anxious")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mood_journal)
        supportActionBar?.hide()

        // Initialize DB helper and current user
        dbHelper = UserScopedDBHelper(this)
        currentUser = SharedPrefsHelper.getUsername(this)
        Log.d("MoodJournalActivity", "Current user: $currentUser")

        // Connect XML Views
        moodSpinner = findViewById(R.id.spinnerMood)
        journalEntry = findViewById(R.id.editJournalEntry)
        btnSave = findViewById(R.id.btnSaveEntry)
        savedText = findViewById(R.id.tvSavedEntry)

        // Mood options
        val moods = arrayOf("😊 Happy", "😔 Sad", "😠 Angry", "😨 Anxious", "🥱 Tired", "😎 Chill")
        moodSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, moods)

        // Save logic
        btnSave.setOnClickListener {
            val mood = moodSpinner.selectedItem.toString().substringAfter(" ")
            val entry = journalEntry.text.toString()

            if (entry.isBlank()) {
                Toast.makeText(this, "Please enter something first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Current timestamp
            val date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())

            // Save to user-scoped DB
            lifecycleScope.launch(Dispatchers.IO) {
                val success = dbHelper.insertMoodJournalEntry(mood, entry, date)
                withContext(Dispatchers.Main) {
                    if (success) {
                        SoundHelper.playSound(this@MoodJournalActivity, R.raw.save_sound)
                        Toast.makeText(this@MoodJournalActivity, "Journal saved 📝", Toast.LENGTH_SHORT).show()

                        journalEntry.text.clear()
                        moodSpinner.setSelection(0)
                        loadUserJournalEntries()

                        // Check for negative mood and trigger alerts
                        triggerGuardianAlertsIfNegative(mood)
                    } else {
                        Toast.makeText(this@MoodJournalActivity, "Failed to save entry", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        // Load existing entries
        loadUserJournalEntries()
    }

    /**
     * Load and display user-scoped journal entries
     */
    private fun loadUserJournalEntries() {
        lifecycleScope.launch(Dispatchers.IO) {
            val entries = dbHelper.getMoodJournalEntries()
            val formatted = if (entries.isEmpty()) {
                "No entries yet..."
            } else {
                entries.joinToString("\n\n") { (mood, note, timestamp) -> "$timestamp\n$mood: $note" }
            }
            withContext(Dispatchers.Main) {
                savedText.text = formatted
            }
        }
    }

    /**
     * Triggers guardian alerts if the mood is negative and saves to both guardian_alerts and guardian_history
     * @param moodText The mood to check and potentially trigger alerts for
     */
    private fun triggerGuardianAlertsIfNegative(moodText: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                Log.d("MoodJournalActivity", "Checking mood: $moodText")
                // Check if mood is negative
                if (negativeMoods.any { moodText.contains(it, ignoreCase = true) }) {
                    val guardians = dbHelper.getGuardiansForUser()
                    Log.d("MoodJournalActivity", "Guardians found: ${guardians.joinToString()}")
                    if (guardians.isNotEmpty()) {
                        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                        val message = "$currentUser is feeling $moodText. Please check on them."

                        var alertsSent = 0
                        var alertsFailed = 0

                        // Send alert to each guardian and log history
                        for (guardian in guardians) {
                            // Save to guardian_alerts for the guardian (recipient)
                            val alertSuccess = dbHelper.insertGuardianAlertForRecipient(guardian, timestamp, message)
                            // Save to guardian_history
                            val historySuccess = dbHelper.addGuardianAlertHistory(currentUser, guardian, message, timestamp)

                            if (alertSuccess && historySuccess) {
                                alertsSent++
                            } else {
                                alertsFailed++
                                Log.e("MoodJournalActivity", "Sending alert to $guardian or log history")
                            }
                        }

                        // Show confirmation dialog
                        withContext(Dispatchers.Main) {
                            if (alertsSent > 0) {
                                AlertDialog.Builder(this@MoodJournalActivity)
                                    .setTitle("Guardian Alerts Sent ✅")

                                    .setMessage(
                                        "📤 Alerts sent to $alertsSent guardian(s)\n\n" +
                                                "📌 Reason: $message\n" +
                                                "⏰ Time: $timestamp" +
                                                if (alertsFailed > 0) "\n\n⚠️ $alertsFailed alert(s) failed to send" else ""
                                    )
                                    .setPositiveButton("OK", null)
                                    .show()
                            } else if (alertsFailed > 0) {
                                Toast.makeText(
                                    this@MoodJournalActivity,
                                    "Sending alerts to guardians inprogress",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                Toast.makeText(
                                    this@MoodJournalActivity,
                                    "Unable to send alerts to guardians",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    } else {
                        // No guardians available
                        withContext(Dispatchers.Main) {
                            AlertDialog.Builder(this@MoodJournalActivity)
                                .setTitle("No Guardians Available")
                                .setMessage(
                                    "You don't have any guardians set up yet.\n\n" +
                                            "Would you like to add guardians who can receive alerts when you need support?"
                                )
                                .setPositiveButton("Add Guardians") { _, _ ->
                                    startActivity(android.content.Intent(this@MoodJournalActivity, GuardianActivity::class.java))
                                }
                                .setNegativeButton("Later", null)
                                .show()
                        }
                    }
                } else {
                    Log.d("MoodJournalActivity", "Mood $moodText is not negative, no alerts triggered")
                }
            } catch (e: Exception) {
                Log.e("MoodJournalActivity", "Error sending guardian alerts: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@MoodJournalActivity,
                        "Error sending guardian alerts: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
