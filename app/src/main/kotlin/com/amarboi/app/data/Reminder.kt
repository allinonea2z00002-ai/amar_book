package com.amarboi.app.data

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.amarboi.app.R
import java.util.Calendar

/** স্মার্ট রিমাইন্ডার: প্রতিদিন নির্দিষ্ট সময়ে "পড়ার সময় হয়েছে!" নোটিফিকেশন। */
object ReminderScheduler {
    const val ACTION_REMIND = "com.amarboi.app.ACTION_REMIND"
    const val CHANNEL_ID = "amarboi_remind"
    private const val REQUEST_CODE = 9101

    fun schedule(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pendingIntent(context)
        am.cancel(pi)
        if (!enabled) return
        val trigger = nextTriggerMillis(hour, minute)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (am.canScheduleExactAlarms()) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
                }
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
            }
        } catch (_: Exception) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
        }
    }

    fun testNow(context: Context) {
        showNotification(context)
    }

    private fun nextTriggerMillis(hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply { action = ACTION_REMIND }
        return PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showNotification(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "পড়ার রিমাইন্ডার", NotificationManager.IMPORTANCE_DEFAULT
            )
            nm.createNotificationChannel(channel)
        }
        val openIntent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?.let {
                PendingIntent.getActivity(
                    context, 0, it,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            }
        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_book)
            .setContentTitle("পড়ার সময় হয়েছে!")
            .setContentText("আজকের পড়া শুরু করুন — আপনার বই অপেক্ষা করছে।")
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .build()
        nm.notify(9101, notif)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ReminderScheduler.ACTION_REMIND) return
        ReminderScheduler.showNotification(context)
        // আগামীকালের জন্য আবার সময় ঠিক করা
        val prefs = context.getSharedPreferences("amarboi_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("reminder_enabled", false)) {
            ReminderScheduler.schedule(
                context, true,
                prefs.getInt("reminder_hour", 19),
                prefs.getInt("reminder_minute", 0)
            )
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != android.content.Intent.ACTION_BOOT_COMPLETED) return
        val prefs = context.getSharedPreferences("amarboi_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("reminder_enabled", false)) {
            ReminderScheduler.schedule(
                context, true,
                prefs.getInt("reminder_hour", 19),
                prefs.getInt("reminder_minute", 0)
            )
        }
    }
}
