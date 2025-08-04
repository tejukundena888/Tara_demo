
package com.example.tara.storage

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import storage.SharedPrefsHelper
import java.text.SimpleDateFormat
import java.util.*

/**
/**
 * UserScopedDBHelper - UNIFIED VERSION
 * --------------------------------------------------
 * Centralized SQLite database helper for the Tāra app.
 * All feature data is scoped to the currently logged-in user's username
 * (retrieved from SharedPrefsHelper).
 *
 * Features handled:
 * - Letters (with reminders)
 * - Mood Journal
 * - Check-Ins
 * - Guardian Alerts
 * - Guardian Requests
 * - Guardian Connections
 * - Guardian Rules
 * - Guardian History
 *
 * The goal is to maintain a single, unified data source for all
 * features, reducing redundancy and ensuring consistent access control.
*/
 */
class UserScopedDBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    // Currently logged-in user's username (scopes all queries)
    private val currentUser: String = SharedPrefsHelper.getUsername(context)

    override fun onCreate(db: SQLiteDatabase) {

        /**
         * Called when the database is first created.
         * Defines the schema for all required tables in the app.
         */
        // // ---------------- Letters table ----------------
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS letters (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL,
                timestamp TEXT NOT NULL,
                content TEXT NOT NULL,
                request_code INTEGER,
                timeMillis INTEGER
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_letters_username ON letters(username)")

        // Mood Journal table
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS mood_journal (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL,
                mood TEXT NOT NULL,
                note TEXT,
                timestamp TEXT NOT NULL
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_mood_journal_username ON mood_journal(username)")

        // Check-Ins table
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS check_ins (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL,
                mood TEXT NOT NULL,
                date TEXT NOT NULL
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_check_ins_username ON check_ins(username)")

        // Guardian Alerts table
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS guardian_alerts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                owner_username TEXT NOT NULL,
                message TEXT NOT NULL,
                timestamp TEXT NOT NULL,
                is_read INTEGER DEFAULT 0
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_guardian_alerts_owner ON guardian_alerts(owner_username)")

        // Guardian Requests table
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS guardian_requests (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                owner_username TEXT NOT NULL,
                sender_username TEXT NOT NULL,
                recipient_username TEXT NOT NULL,
                status TEXT NOT NULL,
                timestamp TEXT NOT NULL
            )
        """)

        // MAIN Guardians table - UNIFIED SOURCE for all guardian data
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS guardians (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                owner_username TEXT NOT NULL,
                guardian_username TEXT NOT NULL,
                timestamp TEXT NOT NULL,
                status TEXT NOT NULL DEFAULT 'active'
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_guardians_owner ON guardians(owner_username)")

        // Guardian Connections table (backward compatibility)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS guardian_connections (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user TEXT NOT NULL,
                guardian TEXT NOT NULL
            )
        """)

        // Guardian Rules table
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS guardian_rules (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL,
                rule_text TEXT NOT NULL
            )
        """)

        // Guardian History table
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS guardian_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL,
                action_text TEXT NOT NULL,
                timestamp TEXT NOT NULL
            )
        """)
    }
    /**
     * Called when upgrading the database version.
     * Used here to ensure schema changes are applied without breaking old data.
     */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 14) {
            try {
                // Add missing columns if they don't already exist
                db.execSQL("ALTER TABLE guardian_requests ADD COLUMN owner_username TEXT DEFAULT ''")
                db.execSQL("ALTER TABLE guardian_requests ADD COLUMN timestamp TEXT DEFAULT ''")
                db.execSQL("ALTER TABLE guardian_history ADD COLUMN timestamp TEXT DEFAULT ''")
                db.execSQL("ALTER TABLE guardians ADD COLUMN status TEXT DEFAULT 'active'")
            } catch (e: Exception) {
                // Columns might already exist, ignore
            }
                 // Ensure guardians table exists
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS guardians (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    owner_username TEXT NOT NULL,
                    guardian_username TEXT NOT NULL,
                    timestamp TEXT NOT NULL,
                    status TEXT NOT NULL DEFAULT 'active'
                )
            """)
        }
    }

    // Helper function to get current timestamp
    private fun getCurrentTimestamp(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    }



    // =========================================================
    // ================= GUARDIAN FEATURE METHODS ==============
    // =========================================================

    /**
     * Fetch list of active guardians for the current user.
     */

    fun getGuardiansForUser(): List<String> {
        val guardians = mutableListOf<String>()
        readableDatabase.rawQuery(
            "SELECT guardian_username FROM guardians WHERE owner_username = ? AND status = 'active' ORDER BY timestamp DESC",
            arrayOf(currentUser)
        ).use { cursor ->
            while (cursor.moveToNext()) {
                guardians.add(cursor.getString(0))
            }
        }
        return guardians
    }

    /**
     * Get the total number of active guardians for the current user.
     */
    fun getGuardianCount(): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM guardians WHERE owner_username = ? AND status = 'active'",
            arrayOf(currentUser)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }
    /**
     * Get list of users for whom the current user is a guardian.
     */
    fun getUsersIAmGuardianFor(): List<String> {
        val users = mutableListOf<String>()
        readableDatabase.rawQuery(
            "SELECT owner_username FROM guardians WHERE guardian_username = ? AND status = 'active'",
            arrayOf(currentUser)
        ).use { cursor ->
            while (cursor.moveToNext()) {
                users.add(cursor.getString(0))
            }
        }
        return users
    }
    /**
     * Add a guardian for the current user (if not already active).
     */
    fun addGuardian(guardianUsername: String): Boolean {
        // Check if guardian relationship already exists
        val exists = readableDatabase.rawQuery(
            "SELECT 1 FROM guardians WHERE owner_username = ? AND guardian_username = ? AND status = 'active'",
            arrayOf(currentUser, guardianUsername)
        ).use { cursor ->
            cursor.moveToFirst()
        }

        if (exists) {
            return true
        }
// Insert new guardian relationship
        val values = ContentValues().apply {
            put("owner_username", currentUser)
            put("guardian_username", guardianUsername)
            put("timestamp", getCurrentTimestamp())
            put("status", "active")
        }
        return writableDatabase.insert("guardians", null, values) != -1L
    }

    /**
     * Mark a guardian as removed for the current user.
     */
    fun removeGuardian(guardianUsername: String): Boolean {
        val values = ContentValues().apply {
            put("status", "removed")
        }
        return writableDatabase.update(
            "guardians",
            values,
            "owner_username = ? AND guardian_username = ? AND status = 'active'",
            arrayOf(currentUser, guardianUsername)
        ) > 0
    }

    // ---------------- Letters ----------------
    fun insertLetter(timestamp: String, content: String, requestCode: Int? = null, timeMillis: Long? = null): Boolean {
        return try {
            val values = ContentValues().apply {
                put("username", currentUser)
                put("timestamp", timestamp)
                put("content", content)
                requestCode?.let { put("request_code", it) }
                timeMillis?.let { put("timeMillis", it) }
            }
            writableDatabase.insert("letters", null, values) != -1L
        } catch (e: Exception) {
            false
        }
    }
    /**
     * Retrieve all letters for the current user (latest first).
     */
    fun getLetters(): List<Pair<String, String>> {
        val list = mutableListOf<Pair<String, String>>()
        readableDatabase.rawQuery(
            "SELECT timestamp, content FROM letters WHERE username = ? ORDER BY id DESC",
            arrayOf(currentUser)
        ).use { cursor ->
            while (cursor.moveToNext()) list.add(cursor.getString(0) to cursor.getString(1))
        }
        return list
    }
    /**
     * Retrieve all letters count  for the current user (latest first).
     */
    fun getLettersCountForUser(): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM letters WHERE username = ?",
            arrayOf(currentUser)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    // ---------------- Mood Journal ----------------
    fun insertMoodJournalEntry(mood: String, note: String, timestamp: String): Boolean {
        return try {
            val values = ContentValues().apply {
                put("username", currentUser)
                put("mood", mood)
                put("note", note)
                put("timestamp", timestamp)
            }
            writableDatabase.insert("mood_journal", null, values) != -1L
        } catch (e: Exception) {
            false
        }
    }
    /**
     * Retrieve all mood journal entries for the current user (latest first).
     */
    fun getMoodJournalEntries(): List<Triple<String, String, String>> {
        val list = mutableListOf<Triple<String, String, String>>()
        readableDatabase.rawQuery(
            "SELECT mood, note, timestamp FROM mood_journal WHERE username = ? ORDER BY id DESC",
            arrayOf(currentUser)
        ).use { cursor ->
            while (cursor.moveToNext()) list.add(Triple(cursor.getString(0), cursor.getString(1), cursor.getString(2)))
        }
        return list
    }
// =========================================================
    // ================= CHECK-IN METHODS ======================
    // =========================================================


    fun insertCheckIn(mood: String, date: String): Boolean {
        return try {
            val values = ContentValues().apply {
                put("username", currentUser)
                put("mood", mood)
                put("date", date)
            }
            writableDatabase.insert("check_ins", null, values) != -1L
        } catch (e: Exception) {
            false
        }
    }
    /**
     * Retrieve all check-ins for the current user (latest first).
     */
    fun getCheckIns(): List<Pair<String, String>> {
        val list = mutableListOf<Pair<String, String>>()
        readableDatabase.rawQuery(
            "SELECT mood, date FROM check_ins WHERE username = ? ORDER BY id DESC",
            arrayOf(currentUser)
        ).use { cursor ->
            while (cursor.moveToNext()) list.add(cursor.getString(0) to cursor.getString(1))
        }
        return list
    }

    // ---------------- Guardian Alerts ----------------
    fun insertGuardianAlertForRecipient(recipient: String, timestamp: String, message: String): Boolean {
        return try {
            val values = ContentValues().apply {
                put("owner_username", recipient)
                put("timestamp", timestamp)
                put("message", message)
                put("is_read", 0)
            }
            writableDatabase.insert("guardian_alerts", null, values) != -1L
        } catch (e: Exception) {
            false
        }
    }

    fun getGuardianAlerts(): List<Pair<String, String>> {
        val list = mutableListOf<Pair<String, String>>()
        readableDatabase.rawQuery(
            "SELECT timestamp, message FROM guardian_alerts WHERE owner_username = ? ORDER BY id DESC",
            arrayOf(currentUser)
        ).use { cursor ->
            while (cursor.moveToNext()) list.add(cursor.getString(0) to cursor.getString(1))
        }
        return list
    }

    fun getUnreadAlertsForUser(): List<Triple<Int, String, String>> {
        val alerts = mutableListOf<Triple<Int, String, String>>()
        readableDatabase.rawQuery(
            """
            SELECT id, message, timestamp 
            FROM guardian_alerts 
            WHERE owner_username = ? AND is_read = 0
            ORDER BY timestamp DESC
            """,
            arrayOf(currentUser)
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                val message = cursor.getString(cursor.getColumnIndexOrThrow("message"))
                val timestamp = cursor.getString(cursor.getColumnIndexOrThrow("timestamp"))
                alerts.add(Triple(id, message, timestamp))
            }
        }
        return alerts
    }

    fun markAlertAsRead(alertId: Int) {
        val values = ContentValues().apply {
            put("is_read", 1)
        }
        writableDatabase.update(
            "guardian_alerts",
            values,
            "id = ? AND owner_username = ?",
            arrayOf(alertId.toString(), currentUser)
        )
    }

    // ---------------- Guardian History ----------------
    fun addGuardianHistory(action: String): Boolean {
        return try {
            val values = ContentValues().apply {
                put("username", currentUser)
                put("action_text", action)
                put("timestamp", getCurrentTimestamp())
            }
            writableDatabase.insert("guardian_history", null, values) != -1L
        } catch (e: Exception) {
            false
        }
    }

    fun getGuardianHistory(): List<String> {
        val list = mutableListOf<String>()
        readableDatabase.rawQuery(
            "SELECT action_text FROM guardian_history WHERE username = ? ORDER BY id DESC",
            arrayOf(currentUser)
        ).use { cursor ->
            while (cursor.moveToNext()) list.add(cursor.getString(0))
        }
        return list
    }

    fun addGuardianAlertHistory(username: String, guardian: String, message: String, timestamp: String): Boolean {
        return try {
            val values = ContentValues().apply {
                put("username", username)
                put("action_text", "Alert sent to $guardian: $message")
                put("timestamp", timestamp)
            }
            writableDatabase.insert("guardian_history", null, values) != -1L
        } catch (e: Exception) {
            false
        }
    }

    fun getGuardianHistoryForUser(): List<Pair<String, String>> {
        val historyList = mutableListOf<Pair<String, String>>()
        readableDatabase.rawQuery(
            "SELECT timestamp, action_text FROM guardian_history WHERE username = ? ORDER BY id DESC",
            arrayOf(currentUser)
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val timestamp = cursor.getString(0)
                val message = cursor.getString(1)
                historyList.add(Pair(timestamp, message))
            }
        }
        return historyList
    }

    // ---------------- Guardian Rules ----------------
    fun addGuardianRule(ruleText: String): Boolean {
        return try {
            val values = ContentValues().apply {
                put("username", currentUser)
                put("rule_text", ruleText)
            }
            writableDatabase.insert("guardian_rules", null, values) != -1L
        } catch (e: Exception) {
            false
        }
    }

    fun getGuardianRules(): List<String> {
        val rules = mutableListOf<String>()
        readableDatabase.rawQuery(
            "SELECT rule_text FROM guardian_rules WHERE username = ? ORDER BY id DESC",
            arrayOf(currentUser)
        ).use { cursor ->
            while (cursor.moveToNext()) rules.add(cursor.getString(0))
        }
        return rules
    }

    fun deleteGuardianRule(ruleText: String): Boolean {
        return try {
            writableDatabase.delete(
                "guardian_rules",
                "username = ? AND rule_text = ?",
                arrayOf(currentUser, ruleText)
            ) > 0
        } catch (e: Exception) {
            false
        }
    }

    // ---------------- Guardian Requests ----------------
    fun sendGuardianRequest(sender: String, recipient: String): Boolean {
        return try {
            val values = ContentValues().apply {
                put("owner_username", sender)
                put("sender_username", sender)
                put("recipient_username", recipient)
                put("status", "pending")
                put("timestamp", getCurrentTimestamp())
            }
            writableDatabase.insert("guardian_requests", null, values) != -1L
        } catch (e: Exception) {
            false
        }
    }

    fun getPendingGuardianRequests(recipient: String): List<Triple<Int, String, String>> {
        val list = mutableListOf<Triple<Int, String, String>>()
        readableDatabase.rawQuery(
            "SELECT id, sender_username, status FROM guardian_requests WHERE recipient_username = ? AND status = 'pending'",
            arrayOf(recipient)
        ).use { cursor ->
            while (cursor.moveToNext()) list.add(Triple(cursor.getInt(0), cursor.getString(1), cursor.getString(2)))
        }
        return list
    }

    fun getPendingRequestsCount(): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM guardian_requests WHERE recipient_username = ? AND status = 'pending'",
            arrayOf(currentUser)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    fun updateGuardianRequestStatus(requestId: Int, newStatus: String): Boolean {
        return try {
            val values = ContentValues().apply { put("status", newStatus) }
            writableDatabase.update(
                "guardian_requests",
                values,
                "id = ?",
                arrayOf(requestId.toString())
            ) > 0
        } catch (e: Exception) {
            false
        }
    }

    // ---------------- Backward Compatibility ----------------
    fun addGuardianConnection(user: String, guardian: String): Boolean {
        return try {
            val values = ContentValues().apply {
                put("user", user)
                put("guardian", guardian)
            }
            writableDatabase.insert("guardian_connections", null, values) != -1L
        } catch (e: Exception) {
            false
        }
    }

    fun getGuardianConnections(): List<String> {
        val list = mutableListOf<String>()
        readableDatabase.rawQuery(
            "SELECT guardian FROM guardian_connections WHERE user = ?",
            arrayOf(currentUser)
        ).use { cursor ->
            while (cursor.moveToNext()) list.add(cursor.getString(0))
        }
        return list
    }

    fun getAcceptedGuardians(): List<String> {
        return getGuardiansForUser()
    }

    companion object {
        private const val DATABASE_NAME = "tara_scoped.db"
        private const val DATABASE_VERSION = 14
    }
}
