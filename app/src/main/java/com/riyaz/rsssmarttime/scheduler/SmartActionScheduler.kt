package com.riyaz.rsssmarttime.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.riyaz.rsssmarttime.automation.SmartActionReceiver
import com.riyaz.rsssmarttime.data.SmartAction
import java.time.ZoneId

enum class ScheduleResult {
    SCHEDULED,
    DISABLED,
    EXACT_ALARM_PERMISSION_REQUIRED,
    TARGET_IN_PAST
}

class SmartActionScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(action: SmartAction): ScheduleResult {
        if (!action.enabled) return ScheduleResult.DISABLED
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            return ScheduleResult.EXACT_ALARM_PERMISSION_REQUIRED
        }
        if (action.triggerAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() <= System.currentTimeMillis()) {
            return ScheduleResult.TARGET_IN_PAST
        }
        if (action.notifyOneHourBefore) scheduleStage(action, NotificationStage.ONE_HOUR, action.notifyOneHourMinutes.toLong())
        if (action.notifyTenMinutesBefore) scheduleStage(action, NotificationStage.TEN_MINUTES, action.notifyTenMinutes.toLong())
        scheduleStage(action, NotificationStage.TARGET, 0L)
        return ScheduleResult.SCHEDULED
    }

    private fun scheduleStage(action: SmartAction, stage: NotificationStage, beforeMinutes: Long) {
        val millis = if (stage == NotificationStage.TARGET) {
            action.triggerAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        } else {
            action.triggerAt.minusMinutes(beforeMinutes).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
        if (millis <= System.currentTimeMillis()) return
        val intent = Intent(context, SmartActionReceiver::class.java)
            .putExtra(SmartActionReceiver.EXTRA_ACTION_ID, action.id)
            .putExtra(SmartActionReceiver.EXTRA_NOTIFICATION_STAGE, stage.name)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode(action.id, stage),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending)
    }

    fun cancel(actionId: Long) {
        NotificationStage.values().forEach { stage ->
            val pending = PendingIntent.getBroadcast(
                context,
                requestCode(actionId, stage),
                Intent(context, SmartActionReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pending)
            pending.cancel()
        }
    }

    private fun requestCode(id: Long, stage: NotificationStage): Int =
        (id xor (stage.ordinal.toLong() + 1)).hashCode()

    private enum class NotificationStage { ONE_HOUR, TEN_MINUTES, TARGET }
}
