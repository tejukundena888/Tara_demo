package com.example.tara

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.tara.storage.UserScopedDBHelper

/**
 * BootReceiver
 * ------------
 * This BroadcastReceiver is triggered automatically when the device finishes booting.
 * Its purpose is to re-schedule any pending letter reminders that were stored in the database
 * before the device rebooted, ensuring notifications aren't lost after restart.
 */
class BootReceiver : BroadcastReceiver() {

    /**
     * Called when the BroadcastReceiver receives an Intent broadcast.
     * @param context The Context in which the receiver is running.
     * @param intent  The Intent being received.
     */
    override fun onReceive(context: Context, intent: Intent) {
        // Check if the received broadcast is the "BOOT_COMPLETED" event
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {

            // Initialize database helper to retrieve saved letters for the current user
            val dbHelper = UserScopedDBHelper(context)

            // Fetch all stored letters (Format: Pair<timestamp, content>)
            // timestamp is stored as a string (yyyy-MM-dd HH:mm:ss), content is the letter text
            val letters = dbHelper.getLetters()

            // Create an instance of LettersActivity to use its public scheduling method

            val activity = LettersActivity()

            // Loop through all saved letters and re-schedule reminders
            letters.forEachIndexed { index, letter ->
                val (timestamp, content) = letter // Destructure the Pair into timestamp and content

                // Convert stored timestamp string into milliseconds
                val timeInMillis = parseTimeToMillis(timestamp)

                // Only schedule reminders for future times
                if (timeInMillis > System.currentTimeMillis()) {
                    // Use index + 1000 to generate a unique request code for the alarm
                    activity.scheduleLetterReminderPublic(timeInMillis, content, index + 1000)
                }
            }
        }
    }

    /**
     * Converts a stored timestamp string ("yyyy-MM-dd HH:mm:ss") into milliseconds since epoch.
     * @param timestamp The timestamp string from the database.
     * @return Milliseconds since epoch, or 0 if parsing fails.
     */
    private fun parseTimeToMillis(timestamp: String): Long {
        return try {
            // Define the date format to match the stored format
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())

            // Parse the timestamp and return the time in milliseconds
            sdf.parse(timestamp)?.time ?: 0
        } catch (e: Exception) {
            // Return 0 if parsing fails due to an invalid date format
            0
        }
    }
}
