package com.example.tara

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import storage.SharedPrefsHelper

/**
 * SplashActivity
 * --------------
 * This is the very first activity that runs when the Tāra app launches.
 *
 * Responsibilities:
 * 1. Show the splash screen layout.
 * 2. Request notification permissions on Android 13+ (TIRAMISU) devices.
 * 3. Decide the next screen based on whether the user has an account:
 *    - If account exists → MainScreenActivity
 *    - If no account → DashboardActivity
 */
class SplashActivity : AppCompatActivity() {

    companion object {
        // Request code for identifying notification permission result
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash) // Shows splash screen UI

        // ✅ Request notification permission for Android 13+ (TIRAMISU)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Check if POST_NOTIFICATIONS permission is already granted
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // If not granted, request the permission
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
                return // Stop here — wait for permission result
            }
        }

        // If permission already granted or device < Android 13, move to next screen
        navigateNext()
    }

    /**
     * Handles the result of a permission request (Android runtime permissions).
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
            // Check if the permission was denied
            if (grantResults.isNotEmpty() && grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                // 🚫 User denied permission — show a warning
                Toast.makeText(
                    this,
                    "Notifications are disabled. You may miss letter and guardian alerts.",
                    Toast.LENGTH_LONG
                ).show()
            }
            // Continue to the next screen regardless of permission choice
            navigateNext()
        }
    }

    /**
     * Determines where to navigate next:
     * - If user has an account saved → Go to MainScreenActivity.
     * - If no account found → Go to DashboardActivity (account creation / login).
     */
    private fun navigateNext() {
        val hasAccount = SharedPrefsHelper.hasAccount(this) // Check account existence
        if (hasAccount) {
            startActivity(Intent(this, MainScreenActivity::class.java))
        } else {
            startActivity(Intent(this, DashboardActivity::class.java))
        }
        finish() // Close splash screen so it's not in the back stack
    }
}
