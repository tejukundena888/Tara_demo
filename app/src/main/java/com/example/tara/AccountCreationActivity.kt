package com.example.tara

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.tara.storage.UserDatabaseHelper
import storage.SharedPrefsHelper

// 🌟 Global variable to hold logged-in username for session tracking
var CURRENT_LOGGED_IN_USER: String? = null

class AccountCreationActivity : AppCompatActivity() {

    // UI Elements
    private lateinit var usernameInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var btnCreate: Button
    private lateinit var radioGroup: RadioGroup
    private lateinit var radioIdentified: RadioButton
    private lateinit var radioAnonymous: RadioButton

    // Database Helper
    private lateinit var dbHelper: UserDatabaseHelper

    // Track selected account type
    private var isAnonymous = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_account_creation)
        supportActionBar?.hide()

        // Bind UI
        usernameInput = findViewById(R.id.editUsername)
        passwordInput = findViewById(R.id.editPassword)
        btnCreate = findViewById(R.id.btnCreateAccountNow)
        radioGroup = findViewById(R.id.radioGroupUserType)
        radioIdentified = findViewById(R.id.radioIdentified)
        radioAnonymous = findViewById(R.id.radioAnonymous)

        // Init DB
        dbHelper = UserDatabaseHelper(this)

        // Listen for account type selection
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            isAnonymous = (checkedId == R.id.radioAnonymous)
            if (isAnonymous) {
                Toast.makeText(
                    this,
                    "👻 Anonymous selected — Guardian features will be disabled.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Create account button
        btnCreate.setOnClickListener {
            val username = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            // Validation for both types
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both username and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Check if already exists
            if (dbHelper.userExists(username)) {
                Toast.makeText(this, "Username already exists. Please choose another.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Insert user into DB
            val success = dbHelper.insertUser(username, password, isAnonymous)
            if (!success) {
                Toast.makeText(this, "Failed to create account. Try again.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Save current session in global variable
            CURRENT_LOGGED_IN_USER = username

            // ✅ Save credentials in SharedPreferences (with isAnonymous flag)
            SharedPrefsHelper.saveCredentials(this, username, password, isAnonymous)

            Toast.makeText(this, "✨ Welcome, $username!", Toast.LENGTH_SHORT).show()

            // Go to main screen
            startActivity(Intent(this, MainScreenActivity::class.java))
            finish()
        }
    }
}
