package com.riyaz.rsssmarttime.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import java.time.LocalDateTime

private val Context.smartActionDataStore by preferencesDataStore(name = "smarttime_actions")

class SmartActionStore(private val context: Context) {
    private val key = stringPreferencesKey("actions")
    val actions: Flow<List<SmartAction>> = context.smartActionDataStore.data.map { decode(it[key].orEmpty()) }

    suspend fun save(actions: List<SmartAction>) {
        context.smartActionDataStore.edit { it[key] = encode(actions) }
    }

    private fun encode(actions: List<SmartAction>): String = actions.joinToString("\n") { a ->
        val steps = a.steps.joinToString(";") { s ->
            listOf(s.id, s.type.name, escape(s.label), s.enabled, escape(s.payload)).joinToString("|")
        }
        listOf(a.id, escape(a.title), a.triggerAt, a.repeatRule.name,
            a.customDays.joinToString(",") { it.name }, a.enabled, a.status.name,
            a.notifyOneHourBefore, a.notifyOneHourMinutes, a.notifyTenMinutesBefore,
            a.notifyTenMinutes, a.updatedAtMillis, escape(a.deviceId), steps).joinToString("~")
    }

    private fun decode(raw: String): List<SmartAction> = raw.lineSequence().mapNotNull { line ->
        runCatching {
            val p = line.split("~", limit = 14)
            if (p.size < 8) return@runCatching null
            val modern = p.size >= 14
            val days = p[4].takeIf { it.isNotBlank() }?.split(",")?.map { DayOfWeek.valueOf(it) }?.toSet() ?: emptySet()
            val stepField = p[if (modern) 13 else 7]
            val steps = stepField.takeIf { it.isNotBlank() }?.split(";")?.mapNotNull { rawStep ->
                val s = rawStep.split("|", limit = 5)
                if (s.size >= 4) SmartActionStep(
                    s[0].toLong(), ActionType.valueOf(s[1]), unescape(s[2]), s[3].toBoolean(),
                    if (s.size == 5) unescape(s[4]) else ""
                ) else null
            } ?: emptyList()
            SmartAction(
                p[0].toLong(), unescape(p[1]), LocalDateTime.parse(p[2]), RepeatRule.valueOf(p[3]),
                days, steps, p[5].toBoolean(), ExecutionStatus.valueOf(p[6]),
                if (modern) p[7].toBoolean() else true,
                if (modern) p[8].toInt().coerceIn(1, 1440) else 60,
                if (modern) p[9].toBoolean() else true,
                if (modern) p[10].toInt().coerceIn(1, 1440) else 10,
                if (modern) p[11].toLongOrNull() ?: System.currentTimeMillis() else System.currentTimeMillis(),
                if (modern) unescape(p[12]) else ""
            )
        }.getOrNull()
    }.toList()

    private fun escape(v: String) = v.replace("\\", "\\\\").replace("|", "\\|").replace("~", "\\~")
    private fun unescape(v: String) = v.replace("\\~", "~").replace("\\|", "|").replace("\\\\", "\\")
}