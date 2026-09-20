package com.riyaz.rsssmarttime.automation

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.riyaz.rsssmarttime.data.SmartAction
import java.time.ZoneId

class SmartActionScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(action: SmartAction) {
        if (!action.enabled) return
        if (action.notifyOneHourBefore) {
            scheduleNotification(
                action,
                NotificationStage.ONE_HOUR,
                action.triggerAt.minusMinutes(action.notifyOneHourMinutes.toLong())
                    .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            )
        }
        if (action.notifyTenMinutesBefore) {
            scheduleNotification(
                action,
                NotificationStage.TEN_MINUTES,
                action.triggerAt.minusMinutes(action.notifyTenMinutes.toLong())
                    .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            )
        }
        scheduleExecution(action)
    }

    private fun scheduleNotification(action: SmartAction, stage: NotificationStage, millis: Long) {
        if (millis <= System.currentTimeMillis()) return
        val intent = Intent(context, SmartActionReceiver::class.java).apply {
            putExtra(SmartActionReceiver.EXTRA_ACTION_ID, action.id)
            putExtra(SmartActionReceiver.EXTRA_NOTIFICATION_STAGE, stage.name)
        }
        scheduleExact(intent, notificationRequestCode(action.id, stage), millis)
    }

    private fun scheduleExecution(action: SmartAction) {
        val millis = action.triggerAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (millis <= System.currentTimeMillis()) return
        val intent = Intent(context, SmartActionReceiver::class.java).apply {
            putExtra(SmartActionReceiver.EXTRA_ACTION_ID, action.id)
            putExtra(SmartActionReceiver.EXTRA_NOTIFICATION_STAGE, NotificationStage.TARGET.name)
        }
        scheduleExact(intent, action.id.hashCode(), millis)
    }

    private fun scheduleExact(intent: Intent, requestCode: Int, millis: Long) {
        val pending = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) return
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending)
    }

    fun cancel(actionId: Long) {
        NotificationStage.values().forEach { stage ->
            val intent = Intent(context, SmartActionReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context, notificationRequestCode(actionId, stage), intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pending)
            pending.cancel()
        }
        val executionIntent = Intent(context, SmartActionReceiver::class.java)
        val executionPending = PendingIntent.getBroadcast(
            context, actionId.hashCode(), executionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(executionPending)
        executionPending.cancel()
    }

    private fun notificationRequestCode(id: Long, stage: NotificationStage): Int =
        (id xor (stage.ordinal.toLong() + 1)).hashCode()

    enum class NotificationStage { ONE_HOUR, TEN_MINUTES, TARGET }
}