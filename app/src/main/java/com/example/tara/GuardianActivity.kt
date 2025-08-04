package com.example.tara

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.tara.storage.UserScopedDBHelper
import com.example.tara.utils.SoundHelper
import storage.SharedPrefsHelper

/**
 * GuardianActivity - FIXED VERSION
 * ------------------------------------------------
 * FIXES:
 * 1. Properly saves guardians to guardians table after acceptance
 * 2. Added validation to prevent duplicate requests
 * 3. Added debug logging to track guardian storage
 * 4. Improved error handling
 */
class GuardianActivity : AppCompatActivity() {

    // Database helper for user-scoped operations
    private lateinit var dbHelper: UserScopedDBHelper

    // UI elements
    private lateinit var etGuardianUsername: EditText
    private lateinit var btnSendRequest: Button
    private lateinit var requestList: LinearLayout
    private lateinit var guardiansList: LinearLayout

    // Current logged-in username
    private lateinit var currentUser: String

    // Floating bar buttons
    private lateinit var btnHistory: LinearLayout
    private lateinit var btnRules: LinearLayout
    private lateinit var btnAlerts: LinearLayout


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.guardian_activity)

        // Initialize DB helper & fetch current logged-in username
        dbHelper = UserScopedDBHelper(this)
        currentUser = SharedPrefsHelper.getUsername(this)
        // Check if user is anonymous
        val isAnonymous = SharedPrefsHelper.isUserAnonymous(this)

        if (isAnonymous) {
            Toast.makeText(this, "🚫 Guardian features are not available for anonymous accounts.", Toast.LENGTH_LONG).show()
            finish() // Close the activity so they can't use it
            return
        }



        // Bind input fields & buttons
        etGuardianUsername = findViewById(R.id.etGuardianUsername)
        btnSendRequest = findViewById(R.id.btnSendRequest)
        requestList = findViewById(R.id.requestList)
        guardiansList = findViewById(R.id.guardiansList) // Add this to your layout

        // Bind navigation buttons from floating bar
        btnHistory = findViewById(R.id.layoutHistory)
        btnRules = findViewById(R.id.layoutRules)
        btnAlerts = findViewById(R.id.layoutAlerts)

        // 📩 SEND GUARDIAN REQUEST
        btnSendRequest.setOnClickListener {
            val recipient = etGuardianUsername.text.toString().trim()
            SoundHelper.playSound(this, R.raw.send_request)
            when {
                recipient.isEmpty() -> toast("Enter guardian's username")
                recipient.equals(currentUser, ignoreCase = true) -> toast("You can't send a request to yourself")

                else -> sendGuardianRequest(recipient)
            }
        }

        // 📜 View Guardian History
        btnHistory.setOnClickListener {
            startActivity(Intent(this, GuardianHistoryActivity::class.java))
        }

        // 📑 View Guardian Rules
        btnRules.setOnClickListener {
            startActivity(Intent(this, GuardianRulesActivity::class.java))
        }

        // 🚨 View Guardian Alerts
        btnAlerts.setOnClickListener {
            startActivity(Intent(this,GuardianAlertsActivity::class.java))
        }

        // Load data
        loadPendingRequests()
        loadAcceptedGuardians()
    }

    /**
     * FIXED: Send guardian request with proper validation
     */
    private fun sendGuardianRequest(recipient: String) {
        try {
            // Check if request already exists
            val existingRequests = dbHelper.getPendingGuardianRequests(recipient)
            val alreadyRequested = existingRequests.any { it.second == currentUser }

            if (alreadyRequested) {
                toast("Request already sent to $recipient")
                return
            }



            val success = dbHelper.sendGuardianRequest(currentUser, recipient)
            if (success) {
                // ✅ Log this action to Guardian History
                dbHelper.addGuardianHistory("Sent guardian request to $recipient")
                toast("Request sent to $recipient")
                etGuardianUsername.text.clear()
                loadPendingRequests() // Refresh list
            } else {
                toast("Failed to send request")
            }
        } catch (e: Exception) {
            toast("Error sending request: ${e.message}")
        }
    }

    /**
     * FIXED: Load accepted guardians and display them
     */
    private fun loadAcceptedGuardians() {
        // Clear existing views
        guardiansList?.removeAllViews()

        try {
            val guardians = dbHelper.getAcceptedGuardians()

            if (guardians.isEmpty()) {
                guardiansList?.addView(TextView(this).apply {
                    text = "No guardians yet"
                    textSize = 14f
                    setTextColor(android.graphics.Color.parseColor("#A87C7C"))
                    setPadding(8, 8, 8, 8)
                })
                return
            }

            // Display each guardian
            for (guardian in guardians) {
                val guardianView = TextView(this).apply {
                    text = "Guardian: $guardian"
                    textSize = 16f
                    setTextColor(android.graphics.Color.parseColor("#A87C7C"))
                    setPadding(16, 12, 16, 12)
                    setBackgroundResource(android.R.drawable.list_selector_background)
                }
                guardiansList?.addView(guardianView)
            }

            toast("Loaded ${guardians.size} guardians")
        } catch (e: Exception) {
            toast("Error loading guardians: ${e.message}")
        }
    }

    /**
     * Loads all pending guardian requests for the current user
     * and displays them in the request list layout.
     */
    private fun loadPendingRequests() {
        requestList.removeAllViews()

        try {
            val requests = dbHelper.getPendingGuardianRequests(currentUser)

            // If no requests, show message
            if (requests.isEmpty()) {
                requestList.addView(TextView(this).apply {
                    text = "No pending requests"
                    textSize = 14f
                    setTextColor(android.graphics.Color.parseColor("#A87C7C"))
                    setPadding(8, 8, 8, 8)
                })
                return
            }

            val inflater = LayoutInflater.from(this)
            for ((id, sender, _) in requests) {
                val requestView = inflater.inflate(R.layout.item_guardian_request, requestList, false)
                val tvSender = requestView.findViewById<TextView>(R.id.tvRequestSender)
                val btnAccept = requestView.findViewById<Button>(R.id.btnAccept)
                val btnReject = requestView.findViewById<Button>(R.id.btnReject)

                tvSender.text = sender

                // ✅ ACCEPT request - FIXED
                btnAccept.setOnClickListener {
                    confirmAction("Accept request from $sender?") {
                        acceptGuardianRequest(id, sender)
                    }
                }

                // ❌ REJECT request
                btnReject.setOnClickListener {
                    confirmAction("Reject request from $sender?") {
                        rejectGuardianRequest(id, sender)
                    }
                }

                // Add request view to list
                requestList.addView(requestView)
            }
        } catch (e: Exception) {
            toast("Error loading requests: ${e.message}")
        }
    }

    /**
     * FIXED: Accept guardian request and properly save guardian
     */
    private fun acceptGuardianRequest(requestId: Int, sender: String) {
        try {
            // 1. Update request status to accepted
            val statusUpdated = dbHelper.updateGuardianRequestStatus(requestId, "accepted")

            if (statusUpdated) {
                // 2. FIXED: Add guardian to proper guardians table
                val guardianAdded = dbHelper.addGuardian(sender)

                if (guardianAdded) {
                    // 3. Add to connections table (for backward compatibility)
                    dbHelper.addGuardianConnection(currentUser, sender)

                    // 4. Log action
                    dbHelper.addGuardianHistory("Accepted guardian request from $sender")

                    toast("Request accepted! $sender is now your guardian")

                    // 5. Refresh both lists
                    loadPendingRequests()
                    loadAcceptedGuardians()
                } else {
                    toast("Failed to add guardian")
                }
            } else {
                toast("Failed to update request status")
            }
        } catch (e: Exception) {
            toast("Error accepting request: ${e.message}")
        }
    }

    /**
     * Reject guardian request
     */
    private fun rejectGuardianRequest(requestId: Int, sender: String) {
        try {
            if (dbHelper.updateGuardianRequestStatus(requestId, "rejected")) {
                // Log action
                dbHelper.addGuardianHistory("Rejected guardian request from $sender")
                toast("Request rejected")
                loadPendingRequests() // Refresh list
            } else {
                toast("Failed to reject request")
            }
        } catch (e: Exception) {
            toast("Error rejecting request: ${e.message}")
        }
    }

    /**
     * Displays a confirmation dialog for actions like Accept or Reject
     */
    private fun confirmAction(message: String, onConfirm: () -> Unit) {
        AlertDialog.Builder(this)
            .setMessage(message)
            .setPositiveButton("Yes") { _, _ -> onConfirm() }
            .setNegativeButton("No", null)
            .show()
    }

    /**
     * Helper function to show short Toast messages
     */
    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}