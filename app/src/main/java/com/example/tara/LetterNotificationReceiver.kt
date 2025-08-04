package com.example.tara

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * LetterNotificationReceiver
 * --------------------------
 * This BroadcastReceiver is triggered when a scheduled letter reminder fires.
 *
 * Functionality:
 * 1. Displays a notification for the letter reminder.
 * 2. Immediately opens the LetterDialogActivity with the letter's content.
 *
 * The letter content is passed via the Intent extra with the key "letter_content".
 */
class LetterNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Retrieve the letter content from the intent extras
        val letterContent = intent.getStringExtra("letter_content")
            ?: "You have an unsent letter."

        // ✅ Check notification permission for Android 13+ (Tiramisu and above)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Exit if permission is not granted
            return
        }

        // Define a notification channel ID
        val channelId = "letters_channel"

        // Notification manager to post the notification
        val notificationManager = NotificationManagerCompat.from(context)

        // ✅ For Android 8.0+ (Oreo and above), create the notification channel
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId, // Channel ID
                "Letter Reminders", // Channel name
                android.app.NotificationManager.IMPORTANCE_HIGH // Importance level
            ).apply {
                description = "Notifications for scheduled letter reminders"
            }
            // Register the channel with the system
            val sysManager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                    as android.app.NotificationManager
            sysManager.createNotificationChannel(channel)
        }

        // ✅ Build the notification
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_letter) // Small icon for the notification
            .setContentTitle("Letter Reminder") // Notification title
            .setContentText(letterContent) // Main message
            .setPriority(NotificationCompat.PRIORITY_HIGH) // High priority for heads-up notifications
            .setAutoCancel(true) // Automatically dismiss when clicked
            .build()

        // ✅ Display the notification with a unique ID based on current time
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)

        // ✅ Also launch the LetterDialogActivity immediately to show the letter content
        val dialogIntent = Intent(context, LetterDialogActivity::class.java).apply {
            putExtra("letter_content", letterContent) // Pass the letter content
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP) // Ensure new task and clear if already open
        }
        context.startActivity(dialogIntent)
    }
}
