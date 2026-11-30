package com.feroz.jarvis

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private var tts: TextToSpeech? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
        layout.addView(title); layout.addView(status); layout.addView(listen)
        setContentView(layout)
    }
    private fun listenNow() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Sir, kahiye")
        }
        try { startActivityForResult(intent, 10) } catch (_: Exception) {
            status.text = "Voice recognition available nahi hai."
        }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 10 && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            status.text = "Aapne kaha: $spoken"
            val reply = when {
                spoken.contains("youtube", true) -> { openPackage("com.google.android.youtube"); "YouTube khol raha hoon." }
                spoken.contains("whatsapp", true) -> { openPackage("com.whatsapp"); "WhatsApp khol raha hoon." }
                spoken.contains("camera", true) -> { startActivity(Intent("android.media.action.IMAGE_CAPTURE")); "Camera khol raha hoon." }
                else -> "Sir, abhi main YouTube, WhatsApp aur Camera khol sakta hoon."
            }
            status.text = reply
            tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
        }
    }
    private fun openPackage(name: String) {
        packageManager.getLaunchIntentForPackage(name)?.let { startActivity(it) }
            ?: run { status.text = "Ye app phone mein install nahi hai." }
    }
    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) tts?.language = Locale("hi", "IN")
    }
    override fun onDestroy() { tts?.shutdown(); super.onDestroy() }
}
