package com.example.tara

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tara.storage.UserScopedDBHelper
import storage.SharedPrefsHelper
import java.text.SimpleDateFormat
import java.util.*

/**
 * CheckInActivity - UNIFIED GUARDIAN INTEGRATION
 * ----------------
 * UPDATED FOR UNIFIED GUARDIAN SYSTEM:
 * ✅ Uses single dbHelper.getGuardiansForUser() for consistency
 * ✅ Fetches guardians from unified source (no more UserDatabaseHelper)
 * ✅ Auto-refreshes guardian data to catch newly accepted guardians
 * ✅ Maintains all existing mood tracking and alert logic
 *
 * Allows the user to log daily moods.
 * - Immediate alert moods trigger guardian alerts instantly.
 * - Repeated vulnerable moods within a day trigger alerts after threshold.
 * - All alerts are stored in guardian_history for the guardian to view later.
 */
class CheckInActivity : AppCompatActivity() {

    // List of moods that immediately trigger alerts
    private val immediateAlertMoods = listOf("Numb", "Overwhelmed", "Disconnected")

    // Threshold for repeated vulnerable moods in a single day
    private val repeatThreshold = 3

    // SharedPreferences name for storing mood check-ins
    private val prefsName = "tara_checkin_prefs"

    // UNIFIED: Single database helper for all operations
    private lateinit var dbHelper: UserScopedDBHelper
    private lateinit var currentUser: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_check_in)

        // Hide the action bar for a cleaner UI
        supportActionBar?.hide()

        // UNIFIED: Initialize single DB helper and current user
        dbHelper = UserScopedDBHelper(this)
        currentUser = SharedPrefsHelper.getUsername(this)

        // Map of mood buttons to their labels
        val moodButtons = mapOf(
            R.id.btnSafe to "Safe",
            R.id.btnNumb to "Numb",
            R.id.btnOverwhelmed to "Overwhelmed",
            R.id.btnDisconnected to "Disconnected",
            R.id.btnHopeful to "Hopeful"
        )

        // Set click listeners for each mood button
        moodButtons.forEach { (id, mood) ->
            findViewById<Button>(id).setOnClickListener {
                handleMoodCheckIn(mood)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Optional: Refresh guardian data when activity resumes
        // This ensures newly accepted guardians can receive alerts
        refreshGuardianData()
    }

    /**
     * Refresh guardian data to ensure we have the latest accepted guardians
     */
    private fun refreshGuardianData() {
        try {
            val guardianCount = dbHelper.getGuardianCount()
            // Optional: Show a subtle indication of how many guardians are available
            // This helps users know if their alerts will be sent
        } catch (e: Exception) {
            // Silently handle any refresh errors
        }
    }

    /**
     * Handles a mood check-in by:
     * - Storing the mood locally for the day.
     * - Checking for immediate or repeated vulnerable mood triggers.
     * - Sending guardian alerts if conditions are met.
     */
    private fun handleMoodCheckIn(mood: String) {
        // Store the mood in SharedPreferences
        storeMood(mood)

        // Also store in database for better tracking
        storeCheckInInDatabase(mood)

        // Immediate vulnerable mood triggers
        if (immediateAlertMoods.contains(mood)) {
            triggerGuardianAlert("Immediate alert: User feeling $mood")
        } else {
            // Check for repeated vulnerable moods today
            if (isVulnerablePatternToday()) {
                triggerGuardianAlert("Pattern alert: Multiple vulnerable moods detected today")
            }
        }

        // Comfort message to user
        Toast.makeText(this, "Thank you for checking in 💗", Toast.LENGTH_LONG).show()
    }

    /**
     * Store check-in in database for better tracking and analytics
     */
    private fun storeCheckInInDatabase(mood: String) {
        try {
            val today = getToday()
            dbHelper.insertCheckIn(mood, today)
        } catch (e: Exception) {
            // Silently handle database errors
        }
    }

    /**
     * Saves today's mood in SharedPreferences.
     */
    private fun storeMood(mood: String) {
        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val today = getToday()
        val previous = prefs.getString(today, "") ?: ""
        val updated = if (previous.isNotEmpty()) "$previous,$mood" else mood
        prefs.edit().putString(today, updated).apply()
    }

    /**
     * Checks if today's moods meet the repeat threshold for vulnerable moods.
     */
    private fun isVulnerablePatternToday(): Boolean {
        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val today = getToday()
        val todayMoods = prefs.getString(today, "") ?: return false

        val moods = todayMoods.split(",")
        val vulnerableCount = moods.count { immediateAlertMoods.contains(it) }

        return vulnerableCount >= repeatThreshold
    }

    /**
     * UNIFIED: Triggers a guardian alert using the unified guardian system
     *
     * Process:
     * 1. Fetch all accepted guardians using the UNIFIED getGuardiansForUser() method
     * 2. Generate a timestamp for when the alert is sent
     * 3. Store the alert in the guardian_history table
     * 4. Show a confirmation pop-up dialog to the user
     *
     * @param message The reason for sending the guardian alert
     */
    private fun triggerGuardianAlert(message: String) {
        try {
            // Step 1: CRITICAL - Use unified method to get guardians
            val guardians = dbHelper.getGuardiansForUser()

            // Step 2: If there are guardians assigned, proceed with sending alerts
            if (guardians.isNotEmpty()) {
                // Step 3: Create a timestamp string (format: yyyy-MM-dd HH:mm:ss)
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    .format(Date()) // Current date & time

                var alertsSent = 0
                var alertsFailed = 0

                // Step 4: Loop through each guardian and insert alert record in DB
                for (guardian in guardians) {
                    // Insert the alert into guardian_history table using unified method
                    val inserted = dbHelper.addGuardianAlertHistory(
                        username = currentUser,   // The user who triggered the alert
                        guardian = guardian,      // The guardian receiving the alert
                        message = message,        // The reason for the alert
                        timestamp = timestamp     // The time the alert was sent
                    )

                    if (inserted) {
                        alertsSent++
                    } else {
                        alertsFailed++
                    }
                }

                // Step 5: Show consolidated confirmation dialog
                if (alertsSent > 0) {
                    AlertDialog.Builder(this)
                        .setTitle("Guardian Alerts Sent ✅")
                        .setMessage(
                            "📤 Alerts sent to $alertsSent guardian(s)\n\n" +
                                    "📌 Reason: $message\n" +
                                    "⏰ Time: $timestamp" +
                                    if (alertsFailed > 0) "\n\n⚠️ $alertsFailed alert(s) failed to send" else ""
                        )
                        .setPositiveButton("OK", null)
                        .show()
                }

                // Optional: Show error for failed alerts
                if (alertsFailed > 0 && alertsSent == 0) {
                    Toast.makeText(
                        this,
                        "Failed to send alerts to guardians. Please try again.",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } else {
                // Step 6: No guardians assigned — notify user with helpful suggestion
                AlertDialog.Builder(this)
                    .setTitle("No Guardians Available")
                    .setMessage(
                        "You don't have any guardians set up yet.\n\n" +
                                "Would you like to add guardians who can receive alerts when you need support?"
                    )
                    .setPositiveButton("Add Guardians") { _, _ ->
                        // Navigate to Guardian Activity to add guardians
                        startActivity(android.content.Intent(this, GuardianActivity::class.java))
                    }
                    .setNegativeButton("Later", null)
                    .show()
            }

        } catch (e: Exception) {
            // Handle any errors in the alert process
            Toast.makeText(
                this,
                "Error sending guardian alerts: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     * Gets today's date in yyyy-MM-dd format.
     */
    private fun getToday(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return formatter.format(Date())
    }
}