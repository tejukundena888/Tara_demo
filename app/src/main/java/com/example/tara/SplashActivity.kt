package com.example.tara

// Import necessary Android classes
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

// Import your SharedPreferences helper to check if an account exists
import storage.SharedPrefsHelper

// 🌟 SplashActivity shows the app's logo or intro screen briefly when the app launches
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set the layout for the splash screen (defined in activity_splash.xml)
        setContentView(R.layout.activity_splash)

        // ⏳ Use Handler to delay execution for 2 seconds (2000ms)
        Handler(Looper.getMainLooper()).postDelayed({

            // ✅ Check if user has an account saved in SharedPreferences
            val nextActivity = if (SharedPrefsHelper.hasAccount(this)) {
                // 👉 If account exists, go to CheckInActivity
                CheckInActivity::class.java
            } else {
                // 👉 If no account exists, go to MainScreenActivity (to create account)
                MainScreenActivity::class.java
            }

            // 🚀 Start the chosen activity
            startActivity(Intent(this, nextActivity))

            // ❌ Finish SplashActivity so user can’t return to it by pressing back
            finish()

        }, 2000) // ⏰ Delay duration: 2 seconds to show splash screen
    }
}
