package com.riyaz.rsssmarttime.sleep

enum class SleepAudioType { MEDITATION, MUSIC, NATURE, NOISE }

data class SleepAudioPreset(
    val id: String,
    val name: String,
    val type: SleepAudioType,
    val description: String,
    val toneHz: Double,
    val secondaryToneHz: Double = 0.0,
    val volume: Float = 0.12f,
    val loopable: Boolean = true
)

data class SleepMeditationSession(
    val id: Long,
    val title: String,
    val durationMinutes: Int,
    val presetId: String,
    val guided: Boolean = false,
    val fadeInSeconds: Int = 8,
    val fadeOutSeconds: Int = 30,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

object BuiltInSleepPresets {
    val all = listOf(
        SleepAudioPreset("sleep-ambient", "Deep Ambient", SleepAudioType.MUSIC, "Soft layered tones for winding down.", 174.61, 261.63),
        SleepAudioPreset("sleep-piano", "Soft Piano", SleepAudioType.MUSIC, "Gentle bell-like harmonics.", 220.0, 329.63),
        SleepAudioPreset("sleep-rain", "Night Rain", SleepAudioType.NATURE, "Steady, low-energy rain texture.", 92.5, 138.75),
        SleepAudioPreset("sleep-ocean", "Calm Ocean", SleepAudioType.NATURE, "Slow wave-like ambience.", 73.42, 110.0),
        SleepAudioPreset("sleep-brown", "Brown Noise", SleepAudioType.NOISE, "Deep, soft noise for sleep.", 55.0, 82.5),
        SleepAudioPreset("sleep-breath", "Breathing Meditation", SleepAudioType.MEDITATION, "Slow tones paced for relaxed breathing.", 196.0, 293.66)
    )

    fun find(id: String): SleepAudioPreset? = all.firstOrNull { it.id == id }
}
