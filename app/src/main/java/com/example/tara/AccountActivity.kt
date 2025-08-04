package com.example.tara

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.tara.storage.UserScopedDBHelper
import storage.SharedPrefsHelper

/**
 * AccountActivity - UNIFIED GUARDIAN SYSTEM
 * ------------------
 * UPDATED FOR UNIFIED GUARDIAN SYSTEM:
 * ✅ Uses ONLY UserScopedDBHelper for all data operations
 * ✅ Gets guardian data from unified getGuardiansForUser() method
 * ✅ Auto-refreshes data in onResume() for real-time updates
 * ✅ Shows accurate statistics and guardian lists
 * ✅ No more duplicate database helpers or inconsistent data
 */
class AccountActivity : AppCompatActivity() {

    private lateinit var guardianListLayout: LinearLayout
    private lateinit var tvLetterStats: TextView
    private lateinit var etSearchUsername: EditText
    private lateinit var btnSendGuardianRequest: Button
    private lateinit var btnSyncContacts: Button
    private lateinit var tvGuardianStats: TextView

    // UNIFIED: Single database helper for all operations
    private lateinit var dbHelper: UserScopedDBHelper
    private lateinit var currentUser: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_account)

        initializeComponents()
        setupClickListeners()
        loadAllData()
    }

    override fun onResume() {
        super.onResume()
        // CRITICAL: Auto-refresh data when returning to activity
        // This ensures newly accepted guardians appear immediately
        loadAllData()
    }

    /**
     * Initialize all components
     */
    private fun initializeComponents() {
        // UNIFIED: Single DB helper for all operations
        dbHelper = UserScopedDBHelper(this)
        currentUser = SharedPrefsHelper.getUsername(this)

        // Bind views
        guardianListLayout = findViewById(R.id.guardianList)
        tvLetterStats = findViewById(R.id.tvLetterStats)
        btnSyncContacts = findViewById(R.id.btnSyncContacts)

        // Create guardian stats TextView if it doesn't exist in XML
        tvGuardianStats = TextView(this).apply {
            textSize = 16f
            setTextColor(resources.getColor(android.R.color.black))
            setPadding(16, 12, 16, 12)
        }
    }

    /**
     * Setup click listeners
     */
    private fun setupClickListeners() {
        // Send Guardian Request

        // Sync Contacts (placeholder)
        btnSyncContacts.setOnClickListener {
            Toast.makeText(this, "Sync with contacts feature coming soon!", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Load all data using unified methods
     */
    private fun loadAllData() {
        loadLetterStats()
        loadGuardianData()
        loadGuardianStats()
    }

    /**
     * Load letter statistics
     */
    private fun loadLetterStats() {
        try {
            val savedLettersCount = dbHelper.getLettersCountForUser()
            tvLetterStats.text = "Letters Saved: $savedLettersCount"
        } catch (e: Exception) {
            tvLetterStats.text = "Letters Saved: Error loading"
        }
    }

    /**
     * UNIFIED: Load guardian data using single source method
     */
    private fun loadGuardianData() {
        guardianListLayout.removeAllViews()

        try {
            // CRITICAL: Use unified method for guardian data
            val guardians = dbHelper.getGuardiansForUser()

            // Add guardian stats at the top
            guardianListLayout.addView(tvGuardianStats)

            if (guardians.isEmpty()) {
                val emptyView = createEmptyGuardianView()
                guardianListLayout.addView(emptyView)
                return
            }

            // Display each guardian
            guardians.forEach { guardianName ->
                val guardianView = createGuardianItemView(guardianName)
                guardianListLayout.addView(guardianView)
            }

        } catch (e: Exception) {
            val errorView = TextView(this).apply {
                text = "Error loading guardians: ${e.message}"
                textSize = 14f
                setTextColor(resources.getColor(android.R.color.holo_red_dark))
                setPadding(16, 8, 16, 8)
            }
            guardianListLayout.addView(errorView)
        }
    }

    /**
     * Load guardian statistics
     */
    private fun loadGuardianStats() {
        try {
            val acceptedCount = dbHelper.getGuardianCount()
            val pendingCount = dbHelper.getPendingRequestsCount()
            val usersIGuard = dbHelper.getUsersIAmGuardianFor().size

            tvGuardianStats.text =
                "👥 My Guardians: $acceptedCount | " +
                        "📥 Pending Requests: $pendingCount | " +
                        "🛡️ Users I Guard: $usersIGuard"

        } catch (e: Exception) {
            tvGuardianStats.text = "Guardian Stats: Error loading"
        }
    }

    /**
     * Create empty guardian view
     */
    private fun createEmptyGuardianView(): TextView {
        return TextView(this).apply {
            text = "No guardians yet.\nSend requests to trusted friends to add guardians! 💙"
            textSize = 14f
            setTextColor(resources.getColor(android.R.color.darker_gray))
            gravity = android.view.Gravity.CENTER
            setPadding(24, 32, 24, 32)
        }
    }

    /**
     * Create guardian item view
     */
    private fun createGuardianItemView(guardianName: String): LinearLayout {
        val guardianLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(16, 12, 16, 12)
            background = resources.getDrawable(android.R.drawable.list_selector_background, theme)
        }

        // Guardian icon
        val iconView = TextView(this).apply {
            text = "🛡️"
            textSize = 18f
            setPadding(0, 0, 12, 0)
        }

        // Guardian name
        val nameView = TextView(this).apply {
            text = guardianName
            textSize = 16f
            setTextColor(resources.getColor(android.R.color.black))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        // Status
        val statusView = TextView(this).apply {
            text = "Active"
            textSize = 12f
            setTextColor(resources.getColor(android.R.color.holo_green_dark))
        }

        guardianLayout.addView(iconView)
        guardianLayout.addView(nameView)
        guardianLayout.addView(statusView)

        return guardianLayout
    }

    /**
     * Handle sending guardian request
     */
    private fun handleSendGuardianRequest(targetUsername: String) {
        when {
            targetUsername.isEmpty() -> {
                Toast.makeText(this, "Please enter a username", Toast.LENGTH_SHORT).show()
                return
            }
            targetUsername.equals(currentUser, ignoreCase = true) -> {
                Toast.makeText(this, "You can't send a request to yourself", Toast.LENGTH_SHORT).show()
                return
            }
        }

        try {
            // Check if request already exists
            val existingRequests = dbHelper.getPendingGuardianRequests(targetUsername)
            val alreadyRequested = existingRequests.any { it.second == currentUser }

            if (alreadyRequested) {
                Toast.makeText(this, "Request already sent to $targetUsername", Toast.LENGTH_SHORT).show()
                return
            }

            val success = dbHelper.sendGuardianRequest(currentUser, targetUsername)
            if (success) {
                dbHelper.addGuardianHistory("Sent guardian request to $targetUsername")
                Toast.makeText(this, "Request sent to $targetUsername ✨", Toast.LENGTH_SHORT).show()
                etSearchUsername.text.clear()

                // Refresh stats to show updated pending count
                loadGuardianStats()
            } else {
                Toast.makeText(this, "Failed to send request", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error sending request: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}