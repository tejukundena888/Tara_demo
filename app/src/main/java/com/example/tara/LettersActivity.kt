package com.example.tara

import android.Manifest
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.tara.storage.UserScopedDBHelper
import com.example.tara.utils.SoundHelper
import java.text.SimpleDateFormat
import java.util.*

class LettersActivity : AppCompatActivity() {

    // UI components
    private lateinit var editLetterText: EditText
    private lateinit var btnSaveLetter: Button
    private lateinit var btnSelectDate: Button
    private lateinit var btnSelectTime: Button
    private lateinit var textSavedLetters: TextView

    // Date/time for reminder
    private var selectedDateTime: Calendar = Calendar.getInstance()

    // Database helper
    private lateinit var dbHelper: UserScopedDBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_letters)

        dbHelper = UserScopedDBHelper(this)

        // Link UI elements
        editLetterText = findViewById(R.id.editLetterText)
        btnSaveLetter = findViewById(R.id.btnSaveLetter)
        btnSelectDate = findViewById(R.id.btnSelectDate)
        btnSelectTime = findViewById(R.id.btnSelectTime)
        textSavedLetters = findViewById(R.id.textSavedLetters)

        // Request necessary permissions
        requestNotificationPermission()
        requestExactAlarmPermission()
        requestBatteryOptimizationExemption()

        // Date picker
        btnSelectDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    selectedDateTime.set(Calendar.YEAR, year)
                    selectedDateTime.set(Calendar.MONTH, month)
                    selectedDateTime.set(Calendar.DAY_OF_MONTH, day)
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }


        // Time picker
        btnSelectTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    selectedDateTime.set(Calendar.HOUR_OF_DAY, hour)
                    selectedDateTime.set(Calendar.MINUTE, minute)
                    selectedDateTime.set(Calendar.SECOND, 0)
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                true
            ).show()
        }

        // Save letter & schedule reminder
        btnSaveLetter.setOnClickListener {
            val content = editLetterText.text.toString().trim()
            if (content.isEmpty()) {
                Toast.makeText(this, "Please enter a letter", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(selectedDateTime.time)

            val requestCode = (System.currentTimeMillis() and 0xFFFFFFF).toInt()

            // Save to DB
            dbHelper.insertLetter(timestamp, content)

            // Schedule notification
            scheduleLetterReminderPublic(selectedDateTime.timeInMillis, content, requestCode)
            SoundHelper.playSound(this, R.raw.save_sound) // Play save sound

            Toast.makeText(this, "Letter saved & reminder set", Toast.LENGTH_SHORT).show()
            editLetterText.text.clear()
            updateSavedLetters()
        }

        updateSavedLetters()
    }

    /** Updates list of saved letters */
    private fun updateSavedLetters() {
        val letters = dbHelper.getLetters()
        textSavedLetters.text = if (letters.isEmpty()) {
            "No letters yet..."
        } else {
            letters.joinToString("\n\n") { "${it.first}:\n${it.second}" }
        }
    }

    /** Public method so BootReceiver or others can call */
    fun scheduleLetterReminderPublic(timeInMillis: Long, content: String, requestCode: Int) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, LetterNotificationReceiver::class.java).apply {
            putExtra("letter_content", content)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
                } else {
                    Toast.makeText(this, "Exact alarm permission not granted", Toast.LENGTH_SHORT).show()
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
            }
        } catch (se: SecurityException) {
            Toast.makeText(this, "Permission denied to schedule alarm", Toast.LENGTH_SHORT).show()
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }

    private fun requestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
            }
        }
    }

    private fun requestBatteryOptimizationExemption() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = getSystemService(PowerManager::class.java)
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            }
        }
    }

}
