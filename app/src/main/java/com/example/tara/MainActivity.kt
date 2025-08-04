package com.example.tara

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

/**
 * MainActivity (Splash / Launcher)
 * --------------------------------
 * Responsibilities:
 * 1. Create the notification channel for all app notifications (Oreo+).
 * 2. Optionally display a splash screen.
 * 3. Redirect the user to CheckInActivity after a short delay.
 *
 * NOTE: This activity is acting as a splash/entry point.
 *       You can change the redirect target if needed (e.g., LoginActivity).
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Optional: Set the splash screen layout
        // If you want a dedicated splash XML, replace with: setContentView(R.layout.activity_splash)
        setContentView(R.layout.activity_main_screen)

        /**
         * ✅ Step 1: Create Notification Channel (Android O+)
         * --------------------------------------------------
         * This ensures notifications work properly for scheduled reminders (letters, guardian alerts, etc.)
         * Only needs to be created once — system keeps it even if app restarts.
         */
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "tara_channel", // Unique channel ID
                "Tāra Notifications", // User-visible name
                NotificationManager.IMPORTANCE_HIGH // High importance → shows heads-up notifications
            ).apply {
                description = "For scheduled letter notifications"
            }

            // Register the channel with the system
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        /**
         * ✅ Step 2: Redirect after Delay
         * -------------------------------
         * Handler with postDelayed is used to simulate a splash screen effect (2 seconds).
         * After the delay → Move to CheckInActivity.
         *
         * TIP: If you want to skip the splash, remove the delay and directly startActivity().
         */
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, CheckInActivity::class.java)
            startActivity(intent)
            finish() // Prevent back navigation to splash
        }, 2000) // Delay in milliseconds (2 seconds)
    }
}
