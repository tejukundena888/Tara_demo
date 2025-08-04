package com.example.tara

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

/**
 * NotificationHelper
 * ------------------
 * This object is a utility to create and manage notification channels for the Tāra app.
 *
 * Why a notification channel?
 * - From Android 8.0 (API level 26, Oreo) onward, you must register at least one
 *   notification channel before posting notifications.
 * - Without a channel, notifications will not be shown on these devices.
 * - A channel groups related notifications together and allows the user to control
 *   their behavior (sound, vibration, etc.).
 *
 * Here, we create a single channel for "letters" notifications — used when sending
 * reminders about scheduled unsent letters.
 */
object NotificationHelper {

    // Unique ID for the notification channel
    // This must remain constant for the same channel to avoid creating duplicates.
    const val CHANNEL_ID = "tara_letters_channel"

    /**
     * Creates the notification channel for Tāra Letters.
     *
     * @param context The context from which this method is called (e.g., Application, Activity).
     *
     * - Safe to call multiple times; if the channel already exists, nothing changes.
     * - Only creates the channel on Android O (API 26) or higher — older devices don't need it.
     */
    fun createNotificationChannel(context: Context) {

        // Only create notification channels on Android 8.0+ (Oreo and above)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            // Human-readable name for the channel (visible in system settings)
            val name = "Tāra Letters"

            // Description of the channel's purpose
            val descriptionText = "Notifications for scheduled unsent letters"

            // Importance determines how interruptive the notification will be.
            // IMPORTANCE_HIGH shows notifications with heads-up display and sound.
            val importance = NotificationManager.IMPORTANCE_HIGH

            // Create the channel instance
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText // Set description
            }

            // Register the channel with the system's NotificationManager
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
