package com.example.tara

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import storage.SharedPrefsHelper
import com.example.tara.storage.UserDatabaseHelper

/**
 * LoginActivity
 * -------------
 * Responsibilities:
 * 1. Allow a user to log in with an existing **identified** account (username + password).
 * 2. Allow a user to log in as **anonymous** without credentials.
 * 3. Store the logged-in session in SharedPreferences for later use.
 */
class LoginActivity : AppCompatActivity() {

    // 🔹 UI Elements for login inputs & buttons
    private lateinit var usernameInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnAnonymousLogin: Button

    // 🔹 Database helper for interacting with the "users" table
    private lateinit var dbHelper: UserDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        supportActionBar?.hide() // Hide action bar for a cleaner login screen

        // ✅ Bind UI components from layout XML
        usernameInput = findViewById(R.id.editLoginUsername)
        passwordInput = findViewById(R.id.editLoginPassword)
        btnLogin = findViewById(R.id.btnLoginNow)
        btnAnonymousLogin = findViewById(R.id.btnAnonymousLogin)

        // ✅ Initialize the database helper
        dbHelper = UserDatabaseHelper(this)

        /**
         * 📌 IDENTIFIED LOGIN BUTTON
         * -------------------------
         * Triggered when the user taps the "Login" button.
         * Steps:
         * 1. Validate that both username and password fields are filled.
         * 2. Query DB to check if credentials exist for a non-anonymous account.
         * 3. If valid → Save credentials in SharedPreferences and navigate to MainScreenActivity.
         */
        btnLogin.setOnClickListener {
            val username = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            // 🛑 Step 1: Check empty fields
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both username and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 🔹 This login attempt is for identified users (not anonymous)
            val isAnonymous = false

            // Step 2: Validate against database
            if (dbHelper.validateUser(username, password, isAnonymous)) {
                // Step 3: Save session to SharedPreferences
                SharedPrefsHelper.saveCredentials(this, username, password, false)

                Toast.makeText(this, "✅ Welcome back, $username!", Toast.LENGTH_SHORT).show()

                // Navigate to main dashboard
                startActivity(Intent(this, MainScreenActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "❌ Invalid username or password", Toast.LENGTH_SHORT).show()
            }
        }

        /**
         * 📌 ANONYMOUS LOGIN BUTTON
         * ------------------------
         * Triggered when the user taps "Continue as Anonymous".
         * Steps:
         * 1. Generate a random username starting with "anon_".
         * 2. Store with a default password (since it won't be used).
         * 3. Mark as anonymous in DB.
         * 4. Store the data and go to MainScreenActivity.
         */
        btnAnonymousLogin.setOnClickListener {
            val randomUsername = "anon_${System.currentTimeMillis()}" // unique ID
            val defaultPassword = "nopass" // placeholder, not used for anonymous logins

            // Insert into DB as an anonymous account
            dbHelper.insertUser(randomUsername, defaultPassword, true)

            // Save session to SharedPreferences (marked as anonymous)
            SharedPrefsHelper.saveCredentials(this, randomUsername, defaultPassword, true)

            Toast.makeText(this, "👻 Continuing as Anonymous", Toast.LENGTH_SHORT).show()

            // Go to main screen
            startActivity(Intent(this, MainScreenActivity::class.java))
            finish()
        }
    }

    /**
     * validateUser()
     * --------------
     * This is a backup method for checking if a user exists
     * using only username & password (no account type filter).
     * Currently unused in main login logic (we use dbHelper.validateUser instead).
     *
     * @param username The input username
     * @param password The input password
     * @return Boolean - true if credentials are valid, false otherwise
     */
    private fun validateUser(username: String, password: String): Boolean {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT 1 FROM users WHERE username = ? AND password = ?",
            arrayOf(username, password)
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        db.close()
        return exists
    }
}
