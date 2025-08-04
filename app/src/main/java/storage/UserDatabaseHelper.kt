package com.example.tara.storage

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * UserDatabaseHelper
 * ------------------
 * SQLite database for the Tāra App.
 *I have used 2 different ones just to avoid crashes as i have lost all the files and
 * stuggled in the last minute luckyly by using the horizontal prototype.
 * Handles:
 *  1. User accounts (identified or anonymous)
 *  2. Letters storage
 *  3. Guardian connections
 *  4. Guardian requests
 *  5. Guardian alert history
 *
 * Each section has clearly separated CRUD operations.
 */
class UserDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        // Database info
        private const val DATABASE_NAME = "tara_app.db"
        private const val DATABASE_VERSION = 5 // increment when schema changes

        // Table names
        private const val TABLE_USERS = "users"
        private const val TABLE_LETTERS = "letters"
        private const val TABLE_GUARDIANS = "guardians"
        private const val TABLE_GUARDIAN_REQUESTS = "guardian_requests"
        private const val TABLE_GUARDIAN_HISTORY = "guardian_history"

        // User table columns
        private const val COL_USERNAME = "username"
        private const val COL_PASSWORD = "password"
        private const val COL_IS_ANONYMOUS = "is_anonymous"

        // Letters table columns
        private const val COL_LETTER_ID = "id"
        private const val COL_LETTER_USER = "username"
        private const val COL_LETTER_CONTENT = "content"
        private const val COL_LETTER_TYPE = "type"

        // Guardians table columns
        private const val COL_OWNER = "owner_username"
        private const val COL_GUARDIAN = "guardian_username"
        private const val COL_STATUS = "status"

        // Guardian requests table columns
        private const val COL_REQ_ID = "id"
        private const val COL_SENDER = "sender"
        private const val COL_RECEIVER = "receiver"
        private const val COL_REQ_STATUS = "status"

        // Guardian history table columns
        private const val COL_HISTORY_ID = "id"
        private const val COL_HISTORY_USER = "username"
        private const val COL_HISTORY_GUARDIAN = "guardian"
        private const val COL_HISTORY_MESSAGE = "message"
        private const val COL_HISTORY_TIMESTAMP = "timestamp"
    }

    /**
     * Creates all required tables for the Tāra app.
     */
    override fun onCreate(db: SQLiteDatabase) {
        // User accounts table
        db.execSQL("""
            CREATE TABLE $TABLE_USERS (
                $COL_USERNAME TEXT PRIMARY KEY,
                $COL_PASSWORD TEXT NOT NULL,
                $COL_IS_ANONYMOUS INTEGER NOT NULL
            )
        """)

        // Letters table
        db.execSQL("""
            CREATE TABLE $TABLE_LETTERS (
                $COL_LETTER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_LETTER_USER TEXT NOT NULL,
                $COL_LETTER_CONTENT TEXT NOT NULL,
                $COL_LETTER_TYPE TEXT NOT NULL,
                FOREIGN KEY($COL_LETTER_USER) REFERENCES $TABLE_USERS($COL_USERNAME)
            )
        """)

        // Guardians table
        db.execSQL("""
            CREATE TABLE $TABLE_GUARDIANS (
                $COL_OWNER TEXT NOT NULL,
                $COL_GUARDIAN TEXT NOT NULL,
                $COL_STATUS TEXT NOT NULL,
                FOREIGN KEY($COL_OWNER) REFERENCES $TABLE_USERS($COL_USERNAME),
                FOREIGN KEY($COL_GUARDIAN) REFERENCES $TABLE_USERS($COL_USERNAME)
            )
        """)

        // Guardian requests table
        db.execSQL("""
            CREATE TABLE $TABLE_GUARDIAN_REQUESTS (
                $COL_REQ_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_SENDER TEXT,
                $COL_RECEIVER TEXT,
                $COL_REQ_STATUS TEXT
            )
        """)

        // Guardian history table
        db.execSQL("""
            CREATE TABLE $TABLE_GUARDIAN_HISTORY (
                $COL_HISTORY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_HISTORY_USER TEXT NOT NULL,
                $COL_HISTORY_GUARDIAN TEXT NOT NULL,
                $COL_HISTORY_MESSAGE TEXT NOT NULL,
                $COL_HISTORY_TIMESTAMP TEXT NOT NULL,
                FOREIGN KEY($COL_HISTORY_USER) REFERENCES $TABLE_USERS($COL_USERNAME),
                FOREIGN KEY($COL_HISTORY_GUARDIAN) REFERENCES $TABLE_USERS($COL_USERNAME)
            )
        """)
    }

    /**
     * Handles database upgrades by recreating tables.
     * This approach wipes all data — for production, use ALTER TABLE instead.
     */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_GUARDIAN_HISTORY")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_GUARDIAN_REQUESTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_GUARDIANS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_LETTERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // ---------------- USER FUNCTIONS ----------------

    /**
     * Inserts a new user into the database.
     */
    fun insertUser(username: String, password: String, isAnonymous: Boolean): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USERNAME, username)
            put(COL_PASSWORD, password)
            put(COL_IS_ANONYMOUS, if (isAnonymous) 1 else 0)
        }
        val result = db.insert(TABLE_USERS, null, values)
        db.close()
        return result != -1L
    }

    /**
     * Checks if a username already exists in the database.
     */
    fun userExists(username: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT 1 FROM $TABLE_USERS WHERE $COL_USERNAME=?",
            arrayOf(username)
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        db.close()
        return exists
    }

    /**
     * Validates user credentials and account type.
     */
    fun validateUser(username: String, password: String, isAnonymous: Boolean): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT 1 FROM $TABLE_USERS WHERE $COL_USERNAME=? AND $COL_PASSWORD=? AND $COL_IS_ANONYMOUS=?",
            arrayOf(username, password, if (isAnonymous) "1" else "0")
        )
        val valid = cursor.moveToFirst()
        cursor.close()
        db.close()
        return valid
    }

    /**
     * Checks if a user account is anonymous.
     */
    fun isUserAnonymous(username: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_IS_ANONYMOUS FROM $TABLE_USERS WHERE $COL_USERNAME=?",
            arrayOf(username)
        )
        var isAnon = false
        if (cursor.moveToFirst()) {
            isAnon = cursor.getInt(0) == 1
        }
        cursor.close()
        db.close()
        return isAnon
    }

    // ---------------- LETTER FUNCTIONS ----------------

    /**
     * Returns the number of letters a user has.
     */
    fun getLettersCountForUser(username: String): Int {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_LETTERS WHERE $COL_LETTER_USER = ?",
            arrayOf(username)
        )
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        db.close()
        return count
    }

    // ---------------- GUARDIAN FUNCTIONS ----------------

    /**
     * Retrieves all accepted guardians for a user.
     */
    fun getGuardiansForUser(username: String): List<String> {
        val list = mutableListOf<String>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_GUARDIANS,
            arrayOf(COL_GUARDIAN),
            "$COL_OWNER = ? AND $COL_STATUS = ?",
            arrayOf(username, "accepted"),
            null, null, null
        )
        while (cursor.moveToNext()) {
            list.add(cursor.getString(0))
        }
        cursor.close()
        db.close()
        return list
    }

    /**
     * Sends a guardian request from one user to another.
     */
    fun sendGuardianRequest(sender: String, receiver: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_SENDER, sender)
            put(COL_RECEIVER, receiver)
            put(COL_REQ_STATUS, "pending")
        }
        val result = db.insert(TABLE_GUARDIAN_REQUESTS, null, values)
        db.close()
        return result != -1L
    }

    // ---------------- GUARDIAN HISTORY ----------------

    /**
     * Adds a guardian alert to history.
     */
    fun addGuardianAlertHistory(username: String, guardian: String, message: String, timestamp: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_HISTORY_USER, username)
            put(COL_HISTORY_GUARDIAN, guardian)
            put(COL_HISTORY_MESSAGE, message)
            put(COL_HISTORY_TIMESTAMP, timestamp)
        }
        val result = db.insert(TABLE_GUARDIAN_HISTORY, null, values)
        db.close()
        return result != -1L
    }

    /**
     * Retrieves guardian alert history for a user.
     * Returns: List of (timestamp, message) pairs.
     */
    fun getGuardianHistoryForUser(username: String): List<Pair<String, String>> {
        val historyList = mutableListOf<Pair<String, String>>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_HISTORY_TIMESTAMP, $COL_HISTORY_MESSAGE FROM $TABLE_GUARDIAN_HISTORY WHERE $COL_HISTORY_USER = ? ORDER BY $COL_HISTORY_ID DESC",
            arrayOf(username)
        )
        while (cursor.moveToNext()) {
            val timestamp = cursor.getString(0)
            val message = cursor.getString(1)
            historyList.add(Pair(timestamp, message))
        }
        cursor.close()
        db.close()
        return historyList
    }

    /**
     * Wrapper for adding history (for cleaner calls elsewhere).
     */
    fun insertGuardianHistory(username: String, guardian: String, message: String, timestamp: String): Boolean {
        return addGuardianAlertHistory(username, guardian, message, timestamp)
    }
}
