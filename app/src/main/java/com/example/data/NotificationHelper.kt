package com.example.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.concurrent.atomic.AtomicInteger

enum class AlertCategory {
    DEPOSIT,
    CHAT,
    BIRTHDAY,
    MARKET,
    SYSTEM
}

data class InAppAlert(
    val id: Long = System.nanoTime(),
    val category: AlertCategory,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

object NotificationHelper {
    private const val CHANNEL_DEPOSITS = "wampa_deposits"
    private const val CHANNEL_CHAT = "wampa_chat"
    private const val CHANNEL_BIRTHDAY = "wampa_birthday"
    private val nextId = AtomicInteger(1000)

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_DEPOSITS,
                    "Deposits & Approvals",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Alerts for deposit proofs and Admin approvals" },
                NotificationChannel(
                    CHANNEL_CHAT,
                    "Messages & Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Alerts for new community and direct chat messages" },
                NotificationChannel(
                    CHANNEL_BIRTHDAY,
                    "Birthday Circle Payouts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Reminders for upcoming birthday circles and payout releases" }
            )
            channels.forEach { manager.createNotificationChannel(it) }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showSystemNotification(
        context: Context,
        category: AlertCategory,
        title: String,
        message: String
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val channelId = when (category) {
            AlertCategory.DEPOSIT -> CHANNEL_DEPOSITS
            AlertCategory.CHAT -> CHANNEL_CHAT
            AlertCategory.BIRTHDAY -> CHANNEL_BIRTHDAY
            else -> CHANNEL_DEPOSITS
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getActivity(context, 0, launchIntent, pendingFlags)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(
                if (category == AlertCategory.DEPOSIT || category == AlertCategory.BIRTHDAY) {
                    NotificationCompat.PRIORITY_HIGH
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                }
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        try {
            NotificationManagerCompat.from(context).notify(nextId.incrementAndGet(), builder.build())
        } catch (_: SecurityException) {
            // Permission revoked mid-session; in-app toast alert still displays cleanly
        }
    }
}
