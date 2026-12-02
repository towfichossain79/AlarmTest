package com.example.alarmtest

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                updateStatus("تم منح صلاحية الإشعارات.")
            } else {
                updateStatus("تم رفض صلاحية الإشعارات؛ قد لا يظهر التنبيه.")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        val scheduleButton: Button = findViewById(R.id.scheduleAlarmButton)
        val permissionButton: Button = findViewById(R.id.checkPermissionsButton)

        requestNeededPermissions()

        permissionButton.setOnClickListener {
            requestNeededPermissions()
        }

        scheduleButton.setOnClickListener {
            scheduleTestAlarmIn10Seconds()
        }
    }

    private fun requestNeededPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intent)
            }
        }
    }

    private fun scheduleTestAlarmIn10Seconds() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAtMillis = System.currentTimeMillis() + 10_000L

        val intent = Intent(this, AlarmReceiver::class.java).apply {
            action = "com.example.alarmtest.ACTION_TRIGGER_ALARM"
            putExtra("med_name", "دواء التجربة - قرص واحد")
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                updateStatus("يرجى تفعيل صلاحية المنبهات الدقيقة أولاً.")
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                return
            }

            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )

            updateStatus("تم ضبط منبه تجريبي بعد 10 ثوانٍ...")
            Toast.makeText(this, "سيعمل المنبه بعد 10 ثوانٍ", Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            updateStatus("تعذر ضبط المنبه الدقيق: ${e.message}")
        }
    }

    private fun updateStatus(message: String) {
        statusText.text = message
    }
}
