package com.riyaz.rsssmarttime.automation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class SmartActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val actionId = intent.getLongExtra(EXTRA_ACTION_ID, -1L)
        if (actionId == -1L) return
        val stage = intent.getStringExtra(EXTRA_NOTIFICATION_STAGE) ?: return
        Log.i("RSSSmartTime", "Smart Action $stage trigger received: $actionId")
        // Notification UI and actual action execution are implemented separately.
        // There is intentionally no persistent notification before the one-hour window.
    }

    companion object {
        const val EXTRA_ACTION_ID = "smart_action_id"
        const val EXTRA_NOTIFICATION_STAGE = "smart_action_notification_stage"
    }
}
