package com.example.tara

/**
 * GuardianRequest
 * ---------------
 * Data class representing a guardian request in the Tāra app.
 *
 * This is used for:
 *  - Sending requests from one user (sender) to another (receiver) to act as a guardian.
 *  - Tracking the request status (e.g., Pending, Accepted, Rejected).
 *  - Displaying requests in lists (e.g., "Incoming Requests", "Sent Requests").
 *
 * @property id        Unique ID for the request (from database).
 * @property sender    Username of the user sending the request.
 * @property receiver  Username of the user receiving the request.
 * @property status    Current status of the request (Pending / Accepted / Rejected).
 */
data class GuardianRequest(
    val id: Int,        // Unique request ID (usually from the DB primary key)
    val sender: String, // The user who sent the request
    val receiver: String, // The user who will receive/accept the request
    val status: String  // Request status ("Pending", "Accepted", "Rejected")
)
