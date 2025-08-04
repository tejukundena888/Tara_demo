package com.example.tara

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tara.storage.UserScopedDBHelper
import storage.SharedPrefsHelper

/**
 * GuardianAlertsActivity
 * ----------------------
 * Screen for displaying all guardian alerts for the currently logged-in user.
 * Uses RecyclerView to list alerts or a message if there are none.
 */
class GuardianAlertsActivity : AppCompatActivity() {

    // Database helper for accessing guardian alerts in a user-scoped way
    private lateinit var dbHelper: UserScopedDBHelper

    // RecyclerView to display alerts
    private lateinit var alertsRecyclerView: RecyclerView

    // Stores the currently logged-in username from SharedPreferences
    private lateinit var currentUser: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guardian_alerts) // Set the layout for this activity

        // Initialize the database helper
        dbHelper = UserScopedDBHelper(this)

        // Retrieve the username of the currently logged-in user
        currentUser = SharedPrefsHelper.getUsername(this)

        // Bind the RecyclerView from the layout
        alertsRecyclerView = findViewById(R.id.recyclerViewGuardianAlerts)

        // Set the layout manager to display items vertically
        alertsRecyclerView.layoutManager = LinearLayoutManager(this)

        // TODO: Load alerts for the current user
        // This method is commented out right now to avoid runtime issues if dbHelper is incomplete
        // loadAlerts()
    }

    /**
     * Loads guardian alerts from the database for the current user
     * and sets the RecyclerView adapter to display them.
     *
     * Currently commented out to prevent runtime errors if the database method isn't ready.
     */
    /*
    private fun loadAlerts() {
        try {
            // Fetch alerts from database (Pair<Description, GuardianUsername>)
            val alerts = dbHelper.getGuardianAlerts()

            // Set the adapter to display the fetched alerts
            alertsRecyclerView.adapter = AlertsAdapter(alerts)
        } catch (e: Exception) {
            // Show a toast if there's an error fetching alerts
            toast("Trying to load ${e.message}")
        }
    }
    */

    /**
     * Displays a short toast message to the user.
     * @param msg The message to display.
     */
    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    /**
     * RecyclerView Adapter for displaying guardian alerts.
     * Shows either:
     *  - A list of alerts with details
     *  - Or a single "No alerts yet" message if the list is empty
     */
    inner class AlertsAdapter(private val alerts: List<Pair<String, String>>) :
        RecyclerView.Adapter<AlertsAdapter.ViewHolder>() {

        // Check if the alerts list is empty
        private val isEmpty: Boolean = alerts.isEmpty()

        /**
         * Creates a ViewHolder for each row in the RecyclerView.
         * Uses Android's built-in simple_list_item_1 layout.
         */
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_1, parent, false)
            return ViewHolder(view)
        }

        /**
         * Binds data to each row in the RecyclerView.
         * If no alerts exist, shows a placeholder message.
         */
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            if (isEmpty) {
                // Show "No alerts yet" placeholder
                holder.textView.text = "No alerts yet"
                holder.textView.textSize = 14f
                holder.textView.setTextColor(android.graphics.Color.parseColor("#A87C7C"))
                holder.textView.setPadding(8, 8, 8, 8)
            } else {
                // Display the alert details
                val (description, guardian) = alerts[position]
                holder.textView.text = "Alert: $description (sent to guardian $guardian)"
                holder.textView.textSize = 16f
                holder.textView.setTextColor(android.graphics.Color.parseColor("#A87C7C"))
                holder.textView.setPadding(16, 12, 16, 12)
            }
        }

        /**
         * Returns the number of items to display.
         * If no alerts, return 1 so the "No alerts" message shows up.
         */
        override fun getItemCount(): Int = if (isEmpty) 1 else alerts.size

        /**
         * ViewHolder holds reference to the TextView for each row.
         */
        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val textView: TextView = view.findViewById(android.R.id.text1)
        }
    }
}
