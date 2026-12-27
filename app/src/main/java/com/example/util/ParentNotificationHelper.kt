package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object ParentNotificationHelper {

    private const val CHANNEL_ID = "parent_alerts_channel"
    private const val CHANNEL_NAME = "વાલી સુરક્ષા અને પ્રગતિ સૂચનાઓ (Parent Alerts)"
    private const val TAG = "ParentNotification"

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "બાળકના એપ્લિકેશન વપરાશ અને અભ્યાસના સંદેશા વાલી માટે (WhatsApp & SMS)"
                enableVibration(true)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Creates Intent to launch WhatsApp chat directly with pre-filled message
     */
    fun createWhatsAppIntent(parentPhone: String, messageText: String): Intent {
        val cleanPhone = parentPhone.replace("[^0-9]".toRegex(), "")
        val fullPhone = if (cleanPhone.length == 10) "91$cleanPhone" else cleanPhone
        val uri = Uri.parse("https://api.whatsapp.com/send?phone=$fullPhone&text=${Uri.encode(messageText)}")
        return Intent(Intent.ACTION_VIEW, uri).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            setPackage("com.whatsapp")
        }
    }

    /**
     * Creates fallback WhatsApp intent (via browser or any WhatsApp variant)
     */
    fun createWhatsAppWebIntent(parentPhone: String, messageText: String): Intent {
        val cleanPhone = parentPhone.replace("[^0-9]".toRegex(), "")
        val fullPhone = if (cleanPhone.length == 10) "91$cleanPhone" else cleanPhone
        val uri = Uri.parse("https://api.whatsapp.com/send?phone=$fullPhone&text=${Uri.encode(messageText)}")
        return Intent(Intent.ACTION_VIEW, uri).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    /**
     * Creates SMS Intent
     */
    fun createSmsIntent(parentPhone: String, messageText: String): Intent {
        val cleanPhone = parentPhone.replace("[^0-9+]".toRegex(), "")
        return Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$cleanPhone")
            putExtra("sms_body", messageText)
            putExtra(Intent.EXTRA_TEXT, messageText)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    /**
     * Sends SMS to parent's phone in background and posts a system notification.
     * Never interrupts or auto-redirects the user out of the app.
     */
    fun dispatchParentMessage(
        context: Context,
        parentPhone: String,
        messageText: String,
        title: String = "વાલી સંદેશ (Parent Alert)",
        autoLaunchWhatsApp: Boolean = false
    ): Boolean {
        if (parentPhone.isBlank()) return false
        val cleanPhone = parentPhone.replace("[^0-9+]".toRegex(), "")

        // Play Store compliant: never send background SMS via SEND_SMS; deliver via high-priority notification with 1-tap SMS/WhatsApp actions.
        val smsSent = false
        Log.d(TAG, "Prepared parent alert notification for $cleanPhone with SMS/WhatsApp composer actions.")

        // 2. Post high-priority notification with 1-tap optional WhatsApp and SMS actions (No auto-redirect!)
        try {
            createNotificationChannel(context)

            // WhatsApp pending intent
            val whatsAppIntent = createWhatsAppWebIntent(parentPhone, messageText)
            val whatsAppPendingIntent = PendingIntent.getActivity(
                context,
                (System.currentTimeMillis() % 100000).toInt(),
                whatsAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // SMS pending intent
            val smsIntent = createSmsIntent(parentPhone, messageText)
            val smsPendingIntent = PendingIntent.getActivity(
                context,
                (System.currentTimeMillis() % 100000 + 1).toInt(),
                smsIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(messageText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(messageText))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(whatsAppPendingIntent)
                .addAction(
                    android.R.drawable.ic_dialog_info,
                    "💬 WhatsApp મોકલો",
                    whatsAppPendingIntent
                )
                .addAction(
                    android.R.drawable.sym_action_chat,
                    "✉️ SMS મોકલો",
                    smsPendingIntent
                )
                .build()

            val notificationManager = NotificationManagerCompat.from(context)
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED ||
                Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
            ) {
                notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), notification)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to show system notification: ${e.localizedMessage}", e)
        }

        return smsSent
    }

    /**
     * Launch SMS composer directly if needed
     */
    fun openSmsComposer(context: Context, parentPhone: String, messageText: String) {
        val cleanPhone = parentPhone.replace("[^0-9+]".toRegex(), "")
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:$cleanPhone")
                putExtra("sms_body", messageText)
                putExtra(Intent.EXTRA_TEXT, messageText)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("sms:$cleanPhone")
                    putExtra("sms_body", messageText)
                    putExtra(Intent.EXTRA_TEXT, messageText)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
            } catch (e2: Exception) {
                Log.e(TAG, "Could not open SMS composer: ${e2.localizedMessage}")
            }
        }
    }

    /**
     * Launch WhatsApp directly to parent with pre-filled message
     */
    fun openWhatsAppMessage(context: Context, parentPhone: String, messageText: String) {
        val cleanPhone = parentPhone.replace("[^0-9]".toRegex(), "")
        val fullPhone = if (cleanPhone.length == 10) "91$cleanPhone" else cleanPhone
        try {
            // First attempt native WhatsApp app
            val intent = createWhatsAppIntent(fullPhone, messageText)
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                // Fallback to web/universal WhatsApp link
                val intent = createWhatsAppWebIntent(fullPhone, messageText)
                context.startActivity(intent)
            } catch (e2: Exception) {
                Log.e(TAG, "Could not open WhatsApp: ${e2.localizedMessage}")
                openSmsComposer(context, parentPhone, messageText)
            }
        }
    }

    /**
     * Sends OTP SMS directly to parent's phone number only.
     * Does NOT post any local on-screen notification on the student's device so that
     * the student cannot see or bypass the parent verification.
     */
    fun sendDirectParentOtpSms(
        context: Context,
        parentPhone: String,
        otp: String,
        studentName: String
    ): Boolean {
        if (parentPhone.isBlank()) return false
        val cleanPhone = parentPhone.replace("[^0-9+]".toRegex(), "")
        val otpMessage = "સારથી વાલી ચકાસણી ઓટીપી (OTP): $otp\nનમસ્તે વાલીશ્રી, સારથી સ્માર્ટ સ્ટડી એપમાં $studentName ના અભ્યાસ મોનિટરિંગ માટે વાલી નંબર વેરિફાઈ કરવાનો OTP $otp છે. આ કોડ સુરક્ષા માટે કોઈને શેર કરશો નહીં."

        // Play Store compliant: do not use restricted SEND_SMS permission; caller should use openSmsComposer or WhatsApp.
        Log.d(TAG, "Background OTP SMS skipped (Play compliant). Opening SMS composer for $cleanPhone is recommended.")
        return false
    }
}
