package com.riyaz.rsssmarttime.automation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.riyaz.rsssmarttime.data.SmartActionStore
import com.riyaz.rsssmarttime.scheduler.SmartActionScheduler

class SmartActionBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val actions = SmartActionStore(context.applicationContext).actions.first()
                val scheduler = SmartActionScheduler(context.applicationContext)
                actions.filter { it.enabled }.forEach { action ->
                    scheduler.schedule(action)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
