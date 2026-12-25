package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.local.EventEntity

object FightAlertScheduler {

    fun scheduleAlert(context: Context, event: EventEntity, leadMinutes: Int) {
        FightAlertReceiver.ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val leadLabel = when (leadMinutes) {
            1440 -> "24 hours"
            60 -> "1 hour"
            15 -> "15 minutes"
            else -> "$leadMinutes min"
        }

        val intent = Intent(context, FightAlertReceiver::class.java).apply {
            putExtra(FightAlertReceiver.EXTRA_EVENT_ID, event.id)
            putExtra(FightAlertReceiver.EXTRA_TITLE, "IT'S TIME: ${event.name}")
            putExtra(
                FightAlertReceiver.EXTRA_BODY,
                "Starts in $leadLabel • ${event.mainCardEt} • Watch on ${event.watchPrimary}. Main Event: ${event.mainEventHeadline}",
            )
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            event.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val triggerAt = (event.eventEpochMillis - leadMinutes * 60_000L)
            .coerceAtLeast(System.currentTimeMillis() + 60_000L)

        // Uses standard inexact idle-safe alarm (no privileged SCHEDULE_EXACT_ALARM needed)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            pendingIntent,
        )
    }

    fun cancelAlert(context: Context, eventId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, FightAlertReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            eventId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun sendInstantPreview(context: Context, event: EventEntity) {
        FightAlertReceiver.showNotification(
            context = context,
            title = "IT'S TIME: ${event.name}",
            body = "Main card ${event.mainCardEt} • Watch: ${event.watchPrimary} • ${event.mainEventHeadline}",
            notificationId = event.id.hashCode() + 7,
        )
    }
}
