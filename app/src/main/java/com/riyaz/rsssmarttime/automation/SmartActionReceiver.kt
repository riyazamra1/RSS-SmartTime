package com.riyaz.rsssmarttime.automation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class SmartActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val actionId = intent.getLongExtra(SmartActionScheduler.EXTRA_ACTION_ID, -1L)
        if (actionId == -1L) return
        Log.i("RSSSmartTime", "Smart Action trigger received: $actionId")
        // Execution is intentionally separated from scheduling.
        // The next layer will load the persisted action, validate capabilities,
        // execute each enabled step, and record individual results.
    }
}
