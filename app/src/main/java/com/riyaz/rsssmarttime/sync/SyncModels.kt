package com.riyaz.rsssmarttime.sync

data class CloudSyncDocument(
    val id: String,
    val collection: String,
    val payload: Map<String, Any?>,
    val updatedAtMillis: Long,
    val deviceId: String,
    val deleted: Boolean = false
)

enum class SyncState {
    SIGNED_OUT,
    IDLE,
    SYNCING,
    SYNCED,
    ERROR
}

object SyncCollections {
    const val SMART_ACTIONS = "smartActions"
    const val ALARMS = "alarms"
    const val TIMERS = "timers"
    const val WORLD_CLOCKS = "worldClocks"
    const val STOPWATCH_HISTORY = "stopwatchHistory"
    const val CLOCK_SETTINGS = "clockSettings"
    const val SLEEP_SCHEDULES = "sleepSchedules"
    const val WAKEUP_CHALLENGES = "wakeupChallenges"
    const val AUDIO_PRESETS = "audioPresets"
    const val AI_BRIEFINGS = "aiBriefings"
    const val SLEEP_MEDITATION_SESSIONS = "sleepMeditationSessions"
    const val APP_SETTINGS = "appSettings"
}
