package com.example.tara

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tara.storage.UserScopedDBHelper
import storage.SharedPrefsHelper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

/**
 * GuardianHistoryActivity - GUARDIAN HISTORY DISPLAY
 * ----------------
 * Displays a list of guardian history entries for the current user.
 * - Uses RecyclerView to show timestamp and action for each history entry
 * - Fetches data from guardian_history table via UserScopedDBHelper
 * - Orders entries by timestamp, most recent first
 * - Maintains user scoping for data separation
 */
class GuardianHistoryActivity : AppCompatActivity() {

    // Database helper and current user
    private lateinit var dbHelper: UserScopedDBHelper
    private lateinit var currentUser: String
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: GuardianHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guardian_history)

        // Hide action bar for cleaner UI
        supportActionBar?.hide()

        // Initialize DB helper and current user
        dbHelper = UserScopedDBHelper(this)
        currentUser = SharedPrefsHelper.getUsername(this)

        // Setup RecyclerView
        recyclerView = findViewById(R.id.rvGuardianHistory)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = GuardianHistoryAdapter(emptyList())
        recyclerView.adapter = adapter

        // Load and display history
        updateHistoryList()
    }

    /**
     * Fetch and display guardian history entries
     */
    private fun updateHistoryList() {
        val historyList = dbHelper.getGuardianHistoryForUser()
        adapter.updateData(historyList)
    }
}

/**
 * Adapter for displaying guardian history entries in RecyclerView
 */
class GuardianHistoryAdapter(private var historyList: List<Pair<String, String>>) :
    RecyclerView.Adapter<GuardianHistoryAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTimestamp: TextView = itemView.findViewById(R.id.tvHistoryTimestamp)
        val tvAction: TextView = itemView.findViewById(R.id.tvHistoryAction)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_guardian_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (timestamp, action) = historyList[position]
        holder.tvTimestamp.text = timestamp
        holder.tvAction.text = action
    }

    override fun getItemCount(): Int = historyList.size

    /**
     * Update the adapter with new history data
     * @param newHistoryList The updated list of history entries
     */
    fun updateData(newHistoryList: List<Pair<String, String>>) {
        historyList = newHistoryList
        notifyDataSetChanged()
    }
}