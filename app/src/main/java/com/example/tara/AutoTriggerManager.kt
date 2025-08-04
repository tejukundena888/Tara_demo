package com.example.tara

import android.content.Context
import android.widget.Toast

/** For future work
 * AutoTriggerManager is a helper class that:
 * - Checks for emotional triggers
 * - Loads confirmed guardians
 * - Sends alert when user is emotionally vulnerable
 */
object AutoTriggerManager {

    private const val PREFS_NAME = "guardian_prefs"

    /**
     * Triggers a guardian alert if one of the app-defined conditions is met.
     *
     * @param context - needed for SharedPreferences and Toast.
     * @param reason - e.g., "panic", "rescue_timeout", etc.
     */
    fun checkAndAlertGuardians(context: Context, reason: String) {
        val sharedPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val confirmed = sharedPrefs.getString("confirmed_guardians", "")

        // Only proceed if guardians exist
        if (!confirmed.isNullOrEmpty()) {

            // 🔔 Loop over guardians and show simulated alert
            val alerts = confirmed.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
            for (guardian in alerts) {
                // In real app, you'd send SMS/email/notification here
                Toast.makeText(
                    context,
                    "🚨 Alert sent to $guardian\nReason: $reason",
                    Toast.LENGTH_LONG
                ).show()
            }

        } else {
            Toast.makeText(context, "No confirmed guardians to alert.", Toast.LENGTH_SHORT).show()
        }
    }
}
