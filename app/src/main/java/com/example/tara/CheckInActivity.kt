package com.example.tara

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CheckInActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_check_in)

        findViewById<Button>(R.id.btnSafe).setOnClickListener {
            Toast.makeText(this, "Feeling Safe", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnNumb).setOnClickListener {
            Toast.makeText(this, "Feeling Numb", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnOverwhelmed).setOnClickListener {
            Toast.makeText(this, "Feeling Overwhelmed", Toast.LENGTH_SHORT).show()
        }
    }
}
