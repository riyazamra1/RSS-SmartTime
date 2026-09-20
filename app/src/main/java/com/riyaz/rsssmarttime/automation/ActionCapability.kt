package com.riyaz.rsssmarttime.automation

import android.content.Context
import com.riyaz.rsssmarttime.data.ActionType

data class ActionCapability(val type: ActionType, val supported: Boolean, val requiresUserAction: Boolean, val reason: String? = null)

class ActionCapabilityResolver(private val context: Context) {
    fun resolve(type: ActionType): ActionCapability = when (type) {
        ActionType.NOTIFICATION, ActionType.START_TIMER, ActionType.START_SLEEP_MEDITATION, ActionType.OPEN_APP, ActionType.RING, ActionType.VIBRATE ->
            ActionCapability(type, true, false)
        ActionType.SEND_SMS ->
            ActionCapability(type, true, true, "SMS delivery requires permission and may require user confirmation.")
        ActionType.SILENT_OR_DND ->
            ActionCapability(type, true, true, "Android DND/ringer controls require appropriate user permission and device support.")
    }
}