package com.example.tara

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Optionally set a splash layout here, or leave it blank
        setContentView(R.layout.activity_main_screen) // Optional

        // Redirect to CheckInActivity after a delay (you can skip delay if not needed)
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, CheckInActivity::class.java)
            startActivity(intent)
            finish()
        }, 2000) // 2 seconds
    }
}
