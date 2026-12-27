package com.example.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.database.SarthiDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("ReminderReceiver", "Alarm or Boot Broadcast received! Action: ${intent.action}")

        // Reschedule on device reboot
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            if (StudyReminderManager.isRemindersEnabled(context)) {
                StudyReminderManager.scheduleDailyReminder(context)
            }
            return
        }

        // Only show if the user enabled study reminders
        val isEnabled = StudyReminderManager.isRemindersEnabled(context)
        if (!isEnabled) return

        val coroutineScope = CoroutineScope(Dispatchers.IO)
        coroutineScope.launch {
            try {
                val db = SarthiDatabase.getDatabase(context)
                val dao = db.sarthiDao()
                
                // Get today's day of week in Gujarati to match the schedule items
                val calendar = Calendar.getInstance()
                val dayOfWeekInt = calendar.get(Calendar.DAY_OF_WEEK)
                val dayNameGuj = when (dayOfWeekInt) {
                    Calendar.MONDAY -> "સોમવાર"
                    Calendar.TUESDAY -> "મંગળવાર"
                    Calendar.WEDNESDAY -> "બુધવાર"
                    Calendar.THURSDAY -> "ગુરૂવાર"
                    Calendar.FRIDAY -> "શુક્રવાર"
                    Calendar.SATURDAY -> "શનિવાર"
                    Calendar.SUNDAY -> "રવિવાર"
                    else -> "સોમવાર"
                }

                val schedules = dao.getScheduleForDay(dayNameGuj).first()
                showNotification(context, dayNameGuj, schedules)
            } catch (e: Exception) {
                Log.e("ReminderReceiver", "Error processing reminder database read", e)
            }
        }
    }

    private fun showNotification(
        context: Context, 
        dayName: String, 
        schedules: List<com.example.data.database.ScheduleItem>
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "sarthi_study_reminders"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "દૈનિક અભ્યાસ રીમાઇન્ડર (Daily Study Reminders)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "તમારા દૈનિક ટાઇમટેબલ મુજબ અભ્યાસ કરવા પ્રેરિત કરતું રીમાઇન્ડર"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Intent to open Main Activity
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
        )

        val title: String
        val contentText: String
        val bigStyle = NotificationCompat.InboxStyle()

        // Get app icon or fall back to system alarm icon
        val smallIconRes = try {
            com.example.R.mipmap.ic_launcher
        } catch (e: Exception) {
            android.R.drawable.ic_lock_idle_alarm
        }

        if (schedules.isNotEmpty()) {
            title = "📚 આજનું અભ્યાસ પત્રક ($dayName)"
            val activeSchedules = schedules.filter { !it.isCompleted }
            
            if (activeSchedules.isEmpty()) {
                contentText = "ખૂબ સરસ! આજના તમામ અભ્યાસ લક્ષ્યો પૂર્ણ થયા છે! 🎉"
                bigStyle.setSummaryText(contentText)
            } else {
                contentText = "આજે તમારા ${activeSchedules.size} લક્ષ્યો બાકી છે. મનોયોગથી અભ્યાસ શરૂ કરો!"
                bigStyle.setBigContentTitle("📚 આજનું અભ્યાસ પત્રક ($dayName)")
                activeSchedules.forEach {
                    bigStyle.addLine("• ${it.subject} (${it.timeSlot}): ${it.taskDescription}")
                }
            }
        } else {
            title = "✨ નવું આયોજન કરો"
            contentText = "આજે કોઈ અભ્યાસ આયોજન સેટ નથી. તમારો આજનો ટાઇમટેબલ સેટ કરો અને લક્ષ્યો સિદ્ધ કરો! 📚"
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(smallIconRes)
            .setContentTitle(title)
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (schedules.isNotEmpty() && schedules.any { !it.isCompleted }) {
            builder.setStyle(bigStyle)
        }

        notificationManager.notify(4242, builder.build())
    }
}
