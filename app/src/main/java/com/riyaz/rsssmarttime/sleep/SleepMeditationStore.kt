package com.riyaz.rsssmarttime.sleep

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sleepDataStore by preferencesDataStore(name = "smarttime_sleep")

class SleepMeditationStore(private val context: Context) {
    private val sessionsKey = stringPreferencesKey("sessions")

    val sessions: Flow<List<SleepMeditationSession>> = context.sleepDataStore.data.map { prefs ->
        prefs[sessionsKey].orEmpty().lineSequence().mapNotNull { decode(it) }.toList()
    }

    suspend fun save(sessions: List<SleepMeditationSession>) {
        context.sleepDataStore.edit { it[sessionsKey] = sessions.joinToString("\n", transform = ::encode) }
    }

    private fun encode(s: SleepMeditationSession) = listOf(
        s.id, s.title.replace("|", " "), s.durationMinutes, s.presetId,
        s.guided, s.fadeInSeconds, s.fadeOutSeconds, s.updatedAtMillis
    ).joinToString("|")

    private fun decode(raw: String): SleepMeditationSession? = runCatching {
        val p = raw.split("|", limit = 8)
        if (p.size < 8) return null
        SleepMeditationSession(
            id = p[0].toLong(),
            title = p[1],
            durationMinutes = p[2].toInt().coerceIn(1, 180),
            presetId = p[3],
            guided = p[4].toBoolean(),
            fadeInSeconds = p[5].toInt().coerceIn(0, 60),
            fadeOutSeconds = p[6].toInt().coerceIn(0, 120),
            updatedAtMillis = p[7].toLongOrNull() ?: System.currentTimeMillis()
        )
    }.getOrNull()
}
