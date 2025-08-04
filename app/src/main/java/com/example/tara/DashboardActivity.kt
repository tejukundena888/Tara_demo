package com.example.tara

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.tara.adapter.ImageSliderAdapter

/**
 * DashboardActivity
 * -----------------
 * This is the landing screen shown after the splash screen.
 * It acts as a welcome page with:
 *  1. An image slider to display motivational/introductory slides.
 *  2. A "Create Account" button to start the registration process.
 *  3. A "Login" button to go to the login screen.
 *
 * Users can choose to either register or log in from here.
 */
class DashboardActivity : AppCompatActivity() {

    // ViewPager2 for image slider (swipeable intro images)
    private lateinit var viewPager: ViewPager2

    // List of drawable resource IDs for the image slider
    private val imageList = listOf(
        R.drawable.slide_peace,    // Slide 1: Peace theme
        R.drawable.slide_connect,  // Slide 2: Connection theme
        R.drawable.slide_reflect   // Slide 3: Reflection theme
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Hide the ActionBar for a cleaner, full-screen look
        supportActionBar?.hide()

        // Set the layout for the dashboard screen
        setContentView(R.layout.activity_dashboard)

        /** -------------------------
         *  IMAGE SLIDER SETUP
         *  -------------------------
         *  Uses ViewPager2 to allow swiping through images horizontally.
         *  The ImageSliderAdapter handles displaying images in the slider.
         */
        viewPager = findViewById(R.id.viewPagerImages)
        viewPager.adapter = ImageSliderAdapter(imageList)

        /** -------------------------
         *  BUTTON: CREATE ACCOUNT
         *  -------------------------
         *  Navigates the user to the AccountCreationActivity.
         *  This is where the user can register for a new account
         *  (either Identified or Anonymous).
         */
        findViewById<Button>(R.id.btnCreateAccount).setOnClickListener {
            startActivity(Intent(this, AccountCreationActivity::class.java))
        }

        /** -------------------------
         *  BUTTON: LOGIN
         *  -------------------------
         *  Navigates the user to the LoginActivity to enter credentials
         *  and access their existing account.
         */
        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}
