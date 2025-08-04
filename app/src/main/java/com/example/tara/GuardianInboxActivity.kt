package com.example.tara

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

/**
 * GuardianInboxActivity allows a guardian user to:
 * - View incoming guardian requests sent by an Identified User.
 * - Accept or Reject each request.
 * - Accepted entries are stored in 'confirmed_guardians'.
 */
class GuardianInboxActivity : AppCompatActivity() {

    // Container that holds dynamically added request cards
    private lateinit var container: LinearLayout

    // Placeholder for accessibility (removed when real data is added)
    private lateinit var placeholderText: TextView

    // SharedPreferences file name
    private val prefsName = "guardian_prefs"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.guardian_inbox_activity)

        // Access the container inside the ScrollView
        container = findViewById(R.id.guardianRequestContainer)

        // Optional: add placeholder TextView for accessibility
        placeholderText = TextView(this).apply {
            id = View.generateViewId()
            text = "Guardian requests will appear here."
            textSize = 16f
            setTextColor(resources.getColor(android.R.color.darker_gray, null))
            contentDescription = "Guardian requests placeholder"
        }
        container.addView(placeholderText)

        // Load and show all pending requests
        loadPendingRequests()
    }

    /**
     * Loads pending guardian requests from SharedPreferences
     * and adds interactive cards to the screen.
     */
    private fun loadPendingRequests() {
        val sharedPrefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val pendingList = sharedPrefs.getString("pending_guardians", "") ?: ""

        // If no pending requests, keep the placeholder visible
        if (pendingList.isBlank()) return

        // Hide placeholder once we add real content
        placeholderText.visibility = View.GONE

        // Convert pending list into individual requests
        val requests = pendingList.split("\n").toMutableList()

        // Add each request with Accept and Reject options
        for (request in requests) {
            if (request.isBlank()) continue

            // Layout for each request block
            val requestLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 16, 16, 16)
                setBackgroundResource(android.R.drawable.dialog_holo_light_frame)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, 32)
                }
            }

            // Display the request text
            val requestText = TextView(this).apply {
                text = request
                textSize = 18f
            }

            // Accept Button logic
            val acceptBtn = Button(this).apply {
                text = "Accept"
                setOnClickListener {
                    moveToConfirmed(request)
                    requests.remove(request)
                    savePendingRequests(sharedPrefs, requests)
                    container.removeView(requestLayout)
                    Toast.makeText(
                        this@GuardianInboxActivity,
                        "Accepted ✅",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            // Reject Button logic
            val rejectBtn = Button(this).apply {
                text = "Reject"
                setOnClickListener {
                    requests.remove(request)
                    savePendingRequests(sharedPrefs, requests)
                    container.removeView(requestLayout)
                    Toast.makeText(
                        this@GuardianInboxActivity,
                        "Rejected ❌",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            // Add elements to the container layout
            requestLayout.addView(requestText)
            requestLayout.addView(acceptBtn)
            requestLayout.addView(rejectBtn)
            container.addView(requestLayout)
        }
    }

    /**
     * Moves an accepted request from pending to confirmed guardians list.
     */
    private fun moveToConfirmed(request: String) {
        val sharedPrefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val confirmed = sharedPrefs.getString("confirmed_guardians", "") ?: ""
        val updated = if (confirmed.isNotEmpty()) "$confirmed\n$request" else request
        sharedPrefs.edit().putString("confirmed_guardians", updated).apply()
    }

    /**
     * Saves the updated pending requests list back to SharedPreferences.
     */
    private fun savePendingRequests(sharedPrefs: SharedPreferences, requests: List<String>) {
        val joined = requests.joinToString("\n").trim()
        sharedPrefs.edit().putString("pending_guardians", joined).apply()
    }
}
