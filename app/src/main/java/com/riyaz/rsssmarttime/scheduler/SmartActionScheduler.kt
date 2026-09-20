package com.riyaz.rsssmarttime.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.riyaz.rsssmarttime.data.SmartAction
import com.riyaz.rsssmarttime.automation.SmartActionReceiver
import java.time.ZoneId

class SmartActionScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(action: SmartAction) {
        if (!action.enabled) return
        val trigger = action.triggerAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (trigger <= System.currentTimeMillis()) return
        val intent = Intent(context, SmartActionReceiver::class.java)
            .putExtra(SmartActionReceiver.EXTRA_ACTION_ID, action.id)
        val pending = PendingIntent.getBroadcast(
            context, action.id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) return
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
    }

    fun cancel(actionId: Long) {
        val intent = Intent(context, SmartActionReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, actionId.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pending)
        pending.cancel()
    }
}
