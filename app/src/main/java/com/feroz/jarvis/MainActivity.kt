package com.feroz.jarvis

import android.app.Activity
import android.content.pm.PackageManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.AlarmClock
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 33)
        }
        tts = TextToSpeech(this, this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 64, 32, 32)
            setBackgroundColor(0xFF06152B.toInt())
        }
        val title = TextView(this).apply {
            text = "J.A.R.V.I.S."
            textSize = 30f
            setTextColor(0xFF48C7FF.toInt())
        }
        status = TextView(this).apply {
            text = "Namaste Sir. Main taiyaar hoon."
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 32, 0, 32)
        }
        val listen = Button(this).apply {
            text = "Bolo, JARVIS"
            setOnClickListener { listenNow() }
        }
        layout.addView(title)
        layout.addView(status)
        layout.addView(listen)
        setContentView(layout)
    }

    private fun listenNow() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Sir, kahiye")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        }
        try {
            startActivityForResult(intent, 10)
        } catch (_: Exception) {
            respond("Voice recognition available nahi hai.")
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 10) return
        if (resultCode != RESULT_OK) {
            respond("Awaaz samajh nahi aayi. Dobara koshish karein.")
            return
        }

        val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS).orEmpty()
        val spoken = results.joinToString(" ").lowercase(Locale.ROOT)
        status.text = "Aapne kaha: $spoken"

        val reply = when {
            spoken.contains("alarm") || spoken.contains("अलार्म") -> scheduleFromVoice(spoken, false)
            spoken.contains("reminder") || spoken.contains("याद दिला") ||
                spoken.contains("रिमाइंडर") -> scheduleFromVoice(spoken, true)
            spoken.contains("youtube") || spoken.contains("यूट्यूब") ->
                openPackage("com.google.android.youtube", "YouTube")
            spoken.contains("whatsapp") || spoken.contains("व्हाट्सएप") ||
                spoken.contains("व्हाट्सऐप") || spoken.contains("वाट्सएप") ->
                openPackage("com.whatsapp", "WhatsApp")
            spoken.contains("camera") || spoken.contains("कैमरा") -> {
                try {
                    startActivity(Intent("android.media.action.IMAGE_CAPTURE"))
                    "Camera khol raha hoon."
                } catch (_: Exception) {
                    "Camera open nahi ho paaya."
                }
            }
            else -> "Sir, YouTube kholo, WhatsApp kholo, Camera kholo, ya 7 baje alarm lagao boliye."
        }
        respond(reply)
    }

    private fun scheduleFromVoice(spoken: String, isReminder: Boolean): String {
        val timeMatch = Regex("(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?").find(spoken)
        val hindiHourMatch = Regex("(\\d{1,2})\\s*(?:baje|बजे)").find(spoken)
        val match = timeMatch ?: hindiHourMatch
        if (match == null) return "Sir, time samajh nahi aaya. Misal ke taur par 7 baje alarm lagao boliye."

        var hour = match.groupValues[1].toIntOrNull() ?: return "Time samajh nahi aaya."
        val minute = match.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
        if (hour !in 0..23 || minute !in 0..59) return "Sir, sahi time boliye."
        val afternoon = spoken.contains("pm") || spoken.contains("shaam") ||
            spoken.contains("शाम") || spoken.contains("raat") || spoken.contains("रात")
        val morning = spoken.contains("am") || spoken.contains("subah") || spoken.contains("सुबह")
        if (hour in 1..11 && afternoon) hour += 12
        if (hour == 12 && morning) hour = 0

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }

        val label = if (isReminder) {
            spoken.replace(Regex("(reminder|रिमाइंडर|याद दिलाना|याद दिला)"), "")
                .replace(Regex("\\d{1,2}(:\\d{2})?\\s*(am|pm|baje|बजे)?"), "")
                .trim().ifBlank { "Aapka reminder" }
        } else "JARVIS Alarm"

        val timeText = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
        return try {
            if (isReminder) {
                val minutesUntil = ((calendar.timeInMillis - System.currentTimeMillis()) / 60000L)
                    .toInt().coerceAtLeast(1)
                val timerIntent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                    putExtra(AlarmClock.EXTRA_LENGTH, minutesUntil * 60)
                    putExtra(AlarmClock.EXTRA_MESSAGE, label)
                    putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                }
                startActivity(timerIntent)
                "Reminder ke liye Clock khol diya hai. Wahan Save ya Start dabaiye."
            } else {
                val alarmIntent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                    putExtra(AlarmClock.EXTRA_HOUR, hour)
                    putExtra(AlarmClock.EXTRA_MINUTES, minute)
                    putExtra(AlarmClock.EXTRA_MESSAGE, "JARVIS Alarm")
                    putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                }
                startActivity(alarmIntent)
                "Clock mein $timeText alarm bhar diya hai. Ab Save dabaiye."
            }
        } catch (_: Exception) {
            "Sir, phone ki Clock app nahi khul paayi."
        }
    }

    private fun respond(message: String) {
        status.text = message
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    private fun openPackage(packageName: String, appName: String): String {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        return if (launchIntent != null) {
            try {
                startActivity(launchIntent)
                "$appName khol raha hoon."
            } catch (_: Exception) {
                "$appName open nahi ho paaya."
            }
        } else {
            "$appName phone mein install nahi hai."
        }
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) tts?.language = Locale("hi", "IN")
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}
