package com.example.tara

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * GuardianAlertsAdapter is not used now but functional and used it before
 * ---------------------
 * RecyclerView adapter for displaying a list of guardian alerts.
 *
 * Each alert is represented as a Pair<String, String>:
 *  1. First value  → Timestamp of the alert.
 *  2. Second value → Alert message/description.
 *
 * This adapter is designed to update dynamically when a new list is submitted.
 */
class GuardianAlertsAdapter : RecyclerView.Adapter<GuardianAlertsAdapter.AlertViewHolder>() {

    // List to store alert data in memory.
    // Each entry is a Pair<timestamp, message>.
    private val alertsList = mutableListOf<Pair<String, String>>()

    /**
     * Replaces the current list of alerts with a new one and refreshes the UI.
     * @param newList A new list of alerts (timestamp, message).
     */
    fun submitList(newList: List<Pair<String, String>>) {
        alertsList.clear()         // Remove all existing alerts
        alertsList.addAll(newList) // Add all new alerts
        notifyDataSetChanged()     // Refresh RecyclerView to show updated list
    }

    /**
     * Called when RecyclerView needs a new ViewHolder for displaying an item.
     * @param parent The parent ViewGroup in which the new View will be added.
     * @param viewType Type of the view (only one type here).
     * @return A new instance of AlertViewHolder containing the inflated view.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlertViewHolder {
        // Inflate the layout for a single alert item
        // NOTE: Here it uses "activity_guardian_alerts" which is unusual for a single item layout.
        //       Normally, this should be an "item_alert.xml" layout, but keeping the logic as requested.
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_guardian_alerts, parent, false)
        return AlertViewHolder(view)
    }

    /**
     * Binds alert data to the ViewHolder at the specified position.
     * @param holder The ViewHolder which should be updated.
     * @param position Position of the alert item in the list.
     */
    override fun onBindViewHolder(holder: AlertViewHolder, position: Int) {
        val (timestamp, message) = alertsList[position] // Destructure into timestamp & message
        holder.textTimestamp.text = timestamp           // Set timestamp in TextView
        holder.textMessage.text = message               // Set alert message in TextView
    }

    /**
     * Returns the total number of alert items in the list.
     */
    override fun getItemCount() = alertsList.size

    /**
     * ViewHolder for a single guardian alert.
     * Holds references to TextViews for timestamp and message.
     */
    class AlertViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textTimestamp: TextView = itemView.findViewById(R.id.textTimestamp) // Timestamp view
        val textMessage: TextView = itemView.findViewById(R.id.textMessage)     // Message view
    }
}
