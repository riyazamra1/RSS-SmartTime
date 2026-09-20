package com.riyaz.rsssmarttime.scheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class SmartActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_ACTION_ID, -1L)
        if (id != -1L) Log.i("RSSSmartTime", "Smart Action target trigger received: $id")
    }
    companion object { const val EXTRA_ACTION_ID = "smart_action_id" }
}
