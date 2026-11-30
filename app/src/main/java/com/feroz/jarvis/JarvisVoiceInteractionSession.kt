package com.feroz.jarvis

import android.content.Intent
import android.os.Bundle
import android.service.voice.VoiceInteractionSession

class JarvisVoiceInteractionSession(context: android.content.Context) : VoiceInteractionSession(context) {
    override fun onShow(args: Bundle?, showFlags: Int) {
        val launch = Intent(context, MainActivity::class.java).apply {
            putExtra("from_jarvis_assistant", true)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        startVoiceActivity(launch)
        hide()
    }
}
