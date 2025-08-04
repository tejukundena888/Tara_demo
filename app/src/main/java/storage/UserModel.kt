package com.example.tara.models

/**
 * 🧑 UserModel
 * -----------------------------------------------------------------------------
 * This is a data class representing a user in the Tāra app.
 * It stores the essential user information, including:
 *  - username (unique identifier for the account)
 *  - password (stored as plain text here for simplicity; should be hashed in production)
 *  - isAnonymous (whether the user is an anonymous user or identified user)
 *
 * The UserModel is mainly used when retrieving data from the database and
 * passing it between activities or features in the app.
 */
data class UserModel(

    /**
     * 🔹 The unique username of the user.
     * For anonymous accounts, this might be auto-generated or user-chosen.
     * This is the **PRIMARY KEY** in the users table.
     */
    val username: String,

    /**
     * 🔹 The password associated with this account.
     * ❗ NOTE: In production apps, always store passwords in a **secure, hashed format**
     * instead of plain text for security reasons.
     */
    val password: String,

    /**
     * 🔹 Boolean flag indicating whether this account is anonymous.
     * - true  → Anonymous user (restricted features, e.g., no guardian access)
     * - false → Identified user (full feature access)
     */
    val isAnonymous: Boolean
)
