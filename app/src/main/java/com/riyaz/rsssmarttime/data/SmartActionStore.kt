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

    val actions: Flow<List<SmartAction>> = context.smartActionDataStore.data.map { prefs ->
        decode(prefs[key].orEmpty())
    }

    suspend fun save(actions: List<SmartAction>) {
        context.smartActionDataStore.edit { prefs -> prefs[key] = encode(actions) }
    }

    private fun encode(actions: List<SmartAction>): String = actions.joinToString("\n") { action ->
        val steps = action.steps.joinToString(";") { step ->
            listOf(step.id, step.type.name, escape(step.label), step.enabled).joinToString("|")
        }
        listOf(
            action.id, escape(action.title), action.triggerAt.toString(),
            action.repeatRule.name, action.customDays.joinToString(",") { it.name },
            action.enabled, action.status.name,
            action.notifyOneHourBefore, action.notifyOneHourMinutes,
            action.notifyTenMinutesBefore, action.notifyTenMinutes, steps
        ).joinToString("~")
    }

    private fun decode(raw: String): List<SmartAction> = raw.lineSequence().mapNotNull { line ->
        runCatching {
            val parts = line.split("~", limit = 14)
            if (parts.size < 8) return@runCatching null
            val days = parts[4].takeIf { it.isNotBlank() }?.split(",")
                ?.map { DayOfWeek.valueOf(it) }?.toSet() ?: emptySet()
            val modern = parts.size >= 14
            val stepsField = parts[if (modern) 13 else 7]
            val steps = stepsField.takeIf { it.isNotBlank() }?.split(";")?.mapNotNull { encoded ->
                val s = encoded.split("|", limit = 4)
                if (s.size == 4) SmartActionStep(
                    s[0].toLong(), ActionType.valueOf(s[1]), unescape(s[2]), s[3].toBoolean()
                ) else null
            } ?: emptyList()

            SmartAction(
                id = parts[0].toLong(),
                title = unescape(parts[1]),
                triggerAt = LocalDateTime.parse(parts[2]),
                repeatRule = RepeatRule.valueOf(parts[3]),
                customDays = days,
                steps = steps,
                enabled = parts[5].toBoolean(),
                status = ExecutionStatus.valueOf(parts[6]),
                notifyOneHourBefore = if (modern) parts[7].toBoolean() else true,
                notifyOneHourMinutes = if (modern) parts[8].toInt().coerceIn(1, 1440) else 60,
                notifyTenMinutesBefore = if (modern) parts[9].toBoolean() else true,
                notifyTenMinutes = if (modern) parts[10].toInt().coerceIn(1, 1440) else 10,
                updatedAtMillis = if (modern) parts[11].toLongOrNull() ?: System.currentTimeMillis() else System.currentTimeMillis(),
                deviceId = if (modern) unescape(parts[12]) else ""
            )
        }.getOrNull()
    }.toList()

    private fun escape(value: String): String =
        value.replace("\\", "\\\\").replace("|", "\\|").replace("~", "\\~")

    private fun unescape(value: String): String =
        value.replace("\\~", "~").replace("\\|", "|").replace("\\\\", "\\")
}