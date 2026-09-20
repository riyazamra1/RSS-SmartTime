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
                val store = SmartActionStore(context.applicationContext)
                val actions = store.actions.first()
                val action = actions.firstOrNull { it.id == actionId } ?: return@launch
                if (stage == NotificationStage.ONE_HOUR.name || stage == NotificationStage.TEN_MINUTES.name) {
                    showNotification(context, action.title, if (stage == NotificationStage.ONE_HOUR.name) "Scheduled in 1 hour." else "Scheduled in 10 minutes.")
                    return@launch
                }
                store.save(actions.map { if (it.id == actionId) it.copy(status = ExecutionStatus.RUNNING, updatedAtMillis = System.currentTimeMillis()) else it })
                var success = true
                action.steps.filter { it.enabled }.forEach { step ->
                    when (step.type) {
                        ActionType.NOTIFICATION -> showNotification(context, action.title, step.payload.ifBlank { action.title })
                        else -> success = false
                    }
                }
                val status = if (success && action.steps.any { it.enabled }) ExecutionStatus.COMPLETED else ExecutionStatus.FAILED
                store.save(store.actions.first().map { if (it.id == actionId) it.copy(status = status, updatedAtMillis = System.currentTimeMillis()) else it })
            } finally { pending.finish() }
        }
    }

    private fun showNotification(context: Context, title: String, message: String) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "Smart Actions", NotificationManager.IMPORTANCE_HIGH))
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
        NotificationManagerCompat.from(context).notify(
            title.hashCode(),
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()
        )
    }

    companion object {
        const val EXTRA_ACTION_ID = "smart_action_id"
        const val EXTRA_NOTIFICATION_STAGE = "smart_action_notification_stage"
        private const val CHANNEL_ID = "smart_actions"
    }

    private enum class NotificationStage { ONE_HOUR, TEN_MINUTES, TARGET }
}
