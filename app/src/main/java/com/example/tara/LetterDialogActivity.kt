package com.example.tara

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

/**
 * LetterDialogActivity
 * --------------------
 * This activity is launched to display a pop-up dialog when a saved letter reminder is triggered.
 * It shows the letter's content and allows the user to either:
 *  - Open the LettersActivity to view/manage letters.
 *  - Ignore and close the dialog.
 *
 * The content of the letter is passed through the intent using the key "letter_content".
 */
class LetterDialogActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Retrieve the letter content from the Intent extras
        // If not found, default to "No content available."
        val letterContent = intent.getStringExtra("letter_content") ?: "No content available."

        /**
         * Create and show an AlertDialog to display the letter content.
         * - Title: "Letter Reminder"
         * - Message: The letter's text
         * - Positive Button ("Open"): Navigates to LettersActivity
         * - Negative Button ("Ignore"): Closes the dialog
         */
        AlertDialog.Builder(this)
            .setTitle("Letter Reminder") // Dialog title
            .setMessage(letterContent)   // Show the letter content
            .setPositiveButton("Open") { _, _ ->
                // ✅ Navigate to LettersActivity when "Open" is clicked
                startActivity(Intent(this, LettersActivity::class.java))
                finish() // Close this dialog activity
            }
            .setNegativeButton("Ignore") { dialog, _ ->
                // ❌ Simply close the dialog and end the activity
                dialog.dismiss()
                finish()
            }
            .setCancelable(false) // Prevent dismissing with back button or outside touch
            .show() // Display the dialog
    }
}
