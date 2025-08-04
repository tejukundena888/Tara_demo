package com.example.tara

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.tara.storage.UserScopedDBHelper

/**
 * GuardianRulesActivity
 * --------------------------------------------------
 * Lets the current user:
 *  - View their guardian rules
 *  - Add new guardian rules
 *  - Delete unwanted rules
 * this is just to maintain and remember what kind of rules we would like to set with the guardian
 * All rules are stored per-user in UserScopedDBHelper.
 */
class GuardianRulesActivity : AppCompatActivity() {

    private lateinit var dbHelper: UserScopedDBHelper
    private lateinit var etRule: EditText
    private lateinit var btnAddRule: Button
    private lateinit var listViewRules: ListView
    private lateinit var rulesAdapter: ArrayAdapter<String>
    private var rulesList = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guardian_rules)

        // Initialize DB helper (current user is automatically scoped inside it)
        dbHelper = UserScopedDBHelper(this)

        // Bind views
        etRule = findViewById(R.id.etRule)
        btnAddRule = findViewById(R.id.btnAddRule)
        listViewRules = findViewById(R.id.listViewGuardianRules)

        // Load saved rules from the DB for the logged-in user
        rulesList = dbHelper.getGuardianRules().toMutableList()

        // Set up adapter
        rulesAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, rulesList)
        listViewRules.adapter = rulesAdapter

        // Add new rule
        btnAddRule.setOnClickListener {
            val ruleText = etRule.text.toString().trim()
            if (ruleText.isNotEmpty()) {
                if (dbHelper.addGuardianRule(ruleText)) { // ✅ only ruleText now
                    rulesList.add(0, ruleText) // add at top
                    rulesAdapter.notifyDataSetChanged()
                    etRule.text.clear()
                    Toast.makeText(this, "Rule added", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Failed to add rule", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please enter a rule", Toast.LENGTH_SHORT).show()
            }
        }

        // Long click to delete rule
        listViewRules.setOnItemLongClickListener { _, _, position, _ ->
            val ruleToDelete = rulesList[position]
            if (dbHelper.deleteGuardianRule(ruleToDelete)) { // ✅ only ruleText now
                rulesList.removeAt(position)
                rulesAdapter.notifyDataSetChanged()
                Toast.makeText(this, "Rule deleted", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Failed to delete rule", Toast.LENGTH_SHORT).show()
            }
            true
        }
    }
}
