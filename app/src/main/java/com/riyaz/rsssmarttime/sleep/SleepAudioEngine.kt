package com.riyaz.rsssmarttime.sleep

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class SleepAudioEngine {
    private var track: AudioTrack? = null
    private var job: Job? = null

    fun play(preset: SleepAudioPreset, durationMinutes: Int, fadeInSeconds: Int, fadeOutSeconds: Int, scope: CoroutineScope) {
        stop()
        val sampleRate = 22050
        val bufferSamples = sampleRate / 4
        val buffer = ShortArray(bufferSamples)
        val audio = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(buffer.size * 2 * 4)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        track = audio
        audio.play()
        val totalSeconds = durationMinutes.coerceIn(1, 180) * 60
        val fadeIn = fadeInSeconds.coerceAtLeast(0)
        val fadeOut = fadeOutSeconds.coerceAtLeast(0)
        job = scope.launch(Dispatchers.Default) {
            var elapsed = 0.0
            while (isActive && elapsed < totalSeconds) {
                val remaining = totalSeconds - elapsed
                val gain = when {
                    fadeIn > 0 && elapsed < fadeIn -> (elapsed / fadeIn).toFloat()
                    fadeOut > 0 && remaining < fadeOut -> (remaining / fadeOut).toFloat()
                    else -> 1f
                }.coerceIn(0f, 1f) * preset.volume
                for (i in buffer.indices) {
                    val t = elapsed + i.toDouble() / sampleRate
                    val a = sin(2.0 * PI * preset.toneHz * t)
                    val b = if (preset.secondaryToneHz > 0) sin(2.0 * PI * preset.secondaryToneHz * t) * 0.35 else 0.0
                    buffer[i] = ((a + b) * 0.5 * gain * Short.MAX_VALUE).toInt().toShort()
                }
                audio.write(buffer, 0, buffer.size)
                elapsed += buffer.size.toDouble() / sampleRate
            }
            stopInternal()
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        stopInternal()
    }

    private fun stopInternal() {
        runCatching { track?.pause() }
        runCatching { track?.flush() }
        runCatching { track?.release() }
        track = null
    }

    fun isPlaying(): Boolean = track?.playState == AudioTrack.PLAYSTATE_PLAYING
}
