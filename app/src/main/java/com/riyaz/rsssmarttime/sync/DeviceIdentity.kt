package com.riyaz.rsssmarttime.sync

import android.content.Context
import android.provider.Settings

class DeviceIdentity(context: Context) {
    private val appContext = context.applicationContext

    val id: String
        get() = Settings.Secure.getString(
            appContext.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown-device"
}
