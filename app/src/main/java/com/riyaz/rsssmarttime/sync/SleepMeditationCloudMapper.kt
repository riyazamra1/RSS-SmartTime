package com.riyaz.rsssmarttime.sync

import com.riyaz.rsssmarttime.sleep.SleepMeditationSession

object SleepMeditationCloudMapper {
    fun toDocument(session: SleepMeditationSession, deviceId: String) = CloudSyncDocument(
        id = session.id.toString(),
        collection = SyncCollections.SLEEP_MEDITATION_SESSIONS,
        payload = mapOf(
            "id" to session.id,
            "title" to session.title,
            "durationMinutes" to session.durationMinutes,
            "presetId" to session.presetId,
            "guided" to session.guided,
            "fadeInSeconds" to session.fadeInSeconds,
            "fadeOutSeconds" to session.fadeOutSeconds
        ),
        updatedAtMillis = session.updatedAtMillis,
        deviceId = deviceId
    )

    fun fromDocument(document: CloudSyncDocument): SleepMeditationSession? = runCatching {
        val p = document.payload
        SleepMeditationSession(
            id = (p["id"] as? Number)?.toLong() ?: document.id.toLong(),
            title = p["title"] as? String ?: "Sleep Session",
            durationMinutes = (p["durationMinutes"] as? Number)?.toInt()?.coerceIn(1, 180) ?: 30,
            presetId = p["presetId"] as? String ?: "sleep-ambient",
            guided = p["guided"] as? Boolean ?: false,
            fadeInSeconds = (p["fadeInSeconds"] as? Number)?.toInt()?.coerceIn(0, 60) ?: 8,
            fadeOutSeconds = (p["fadeOutSeconds"] as? Number)?.toInt()?.coerceIn(0, 120) ?: 30,
            updatedAtMillis = document.updatedAtMillis
        )
    }.getOrNull()
}
