package com.riyaz.rsssmarttime.automation

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.riyaz.rsssmarttime.data.ActionType
import com.riyaz.rsssmarttime.data.ExecutionStatus
import com.riyaz.rsssmarttime.data.SmartActionExecutionRecord
import com.riyaz.rsssmarttime.data.SmartActionHistoryStore
import com.riyaz.rsssmarttime.data.SmartActionStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SmartActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val actionId = intent.getLongExtra(EXTRA_ACTION_ID, -1L)
        if (actionId == -1L) return
        val stage = intent.getStringExtra(EXTRA_NOTIFICATION_STAGE) ?: NotificationStage.TARGET.name
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appContext = context.applicationContext
                val store = SmartActionStore(appContext)
                val history = SmartActionHistoryStore(appContext)
                val action = store.actions.first().firstOrNull { it.id == actionId } ?: return@launch

                if (stage == NotificationStage.ONE_HOUR.name || stage == NotificationStage.TEN_MINUTES.name) {
                    val reminderMinutes = if (stage == NotificationStage.ONE_HOUR.name) action.notifyOneHourMinutes else action.notifyTenMinutes
                    val ok = showNotification(context, action.title, "Scheduled in " + reminderMinutes + " minutes.")
                    if (!ok) history.append(SmartActionExecutionRecord(System.currentTimeMillis(), action.id, action.title, 0L, "Reminder notification", ExecutionStatus.FAILED, "Notification permission is not granted.", System.currentTimeMillis()))
                    return@launch
                }

                store.save(store.actions.first().map {
                    if (it.id == actionId) it.copy(status = ExecutionStatus.RUNNING, updatedAtMillis = System.currentTimeMillis()) else it
                })

                val enabledSteps = action.steps.filter { it.enabled }
                var allSucceeded = enabledSteps.isNotEmpty()
                for (step in enabledSteps) {
                    val result = when (step.type) {
                        ActionType.NOTIFICATION -> {
                            val ok = showNotification(context, action.title, step.payload.ifBlank { action.title })
                            if (ok) ExecutionStatus.COMPLETED to "Notification delivered." else ExecutionStatus.FAILED to "Notification permission is not granted."
                        }
                        else -> ExecutionStatus.FAILED to "This action type is not implemented yet."
                    }
                    if (result.first == ExecutionStatus.FAILED) allSucceeded = false
                    history.append(SmartActionExecutionRecord(System.currentTimeMillis(), action.id, action.title, step.id, step.label, result.first, result.second, System.currentTimeMillis()))
                }

                val status = if (allSucceeded) ExecutionStatus.COMPLETED else ExecutionStatus.FAILED
                store.save(store.actions.first().map {
                    if (it.id == actionId) it.copy(status = status, updatedAtMillis = System.currentTimeMillis()) else it
                })
            } finally {
                pending.finish()
            }
        }
    }

    private fun showNotification(context: Context, title: String, message: String): Boolean {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "Smart Actions", NotificationManager.IMPORTANCE_HIGH))
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return false
        NotificationManagerCompat.from(context).notify(title.hashCode(), NotificationCompat.Builder(context, CHANNEL_ID).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(title).setContentText(message).setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).build())
        return true
    }

    companion object {
        const val EXTRA_ACTION_ID = "smart_action_id"
        const val EXTRA_NOTIFICATION_STAGE = "smart_action_notification_stage"
        private const val CHANNEL_ID = "smart_actions"
    }

    private enum class NotificationStage { ONE_HOUR, TEN_MINUTES, TARGET }
}