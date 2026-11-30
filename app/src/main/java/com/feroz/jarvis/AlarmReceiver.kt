package com.feroz.jarvis

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val label = intent.getStringExtra("label") ?: "JARVIS Alarm"
        val isReminder = intent.getBooleanExtra("isReminder", false)
        val channelId = "jarvis_alarm_channel"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "JARVIS Alarms and Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Scheduled JARVIS alarms and reminders"
                setSound(alarmSound, null)
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }

        val title = if (isReminder) "JARVIS Reminder" else "JARVIS Alarm"
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
                .setSound(alarmSound)
        }

        val notification = builder
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(label)
            .setAutoCancel(true)
            .build()
        manager.notify(if (isReminder) 202 else 101, notification)
    }
}
