package com.example.alarmtest

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medName = intent.getStringExtra("med_name") ?: "موعد الدواء"

        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            action = "com.example.alarmtest.ACTION_START_ALARM_SERVICE"
            putExtra("med_name", medName)
        }

        ContextCompat.startForegroundService(context, serviceIntent)
    }
}
