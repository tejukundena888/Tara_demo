package com.example.tara

// Import necessary Android classes
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

// Import custom helper class for SharedPreferences (if you're using one)
import storage.SharedPrefsHelper

// 🎬 This activity represents the main dashboard screen after login or check-in
class MainScreenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set the content view to the associated XML layout
        setContentView(R.layout.activity_main_screen)

        // 🧠 This is where you can initialize your views, set button listeners, or load data
        // Example (if you have a button and want to handle a click):
        // val myButton = findViewById<Button>(R.id.btnUnsentLetters)
        // myButton.setOnClickListener {
        //     startActivity(Intent(this, UnsentLettersActivity::class.java))
        // }

        // 📦 You can also use SharedPrefsHelper to get user data if needed:
        // val username = SharedPrefsHelper.getUsername(this)
        // Toast.makeText(this, "Welcome, $username!", Toast.LENGTH_SHORT).show()
    }
}
