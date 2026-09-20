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
        context.smartActionDataStore.edit { prefs ->
            prefs[key] = encode(actions)
        }
    }

    private fun encode(actions: List<SmartAction>): String = actions.joinToString("\n") { action ->
        val steps = action.steps.joinToString(";") { step ->
            listOf(step.id, step.type.name, step.label.replace("\\", "\\\\").replace("|", "\\|"), step.enabled).joinToString("|")
        }
        listOf(
            action.id,
            action.title.replace("\\", "\\\\").replace("|", "\\|"),
            action.triggerAt.toString(),
            action.repeatRule.name,
            action.customDays.joinToString(",") { it.name },
            action.enabled,
            action.status.name,
            steps
        ).joinToString("~")
    }

    private fun decode(raw: String): List<SmartAction> = raw.lineSequence().mapNotNull { line ->
        runCatching {
            val parts = line.split("~", limit = 8)
            if (parts.size < 8) return@runCatching null
            val days = parts[4].takeIf { it.isNotBlank() }?.split(",")?.map { DayOfWeek.valueOf(it) }?.toSet() ?: emptySet()
            val steps = parts[7].takeIf { it.isNotBlank() }?.split(";")?.mapNotNull { encoded ->
                val s = encoded.split("|", limit = 4)
                if (s.size == 4) SmartActionStep(s[0].toLong(), ActionType.valueOf(s[1]), s[2].replace("\\|","|").replace("\\\\","\\"), s[3].toBoolean()) else null
            } ?: emptyList()
            SmartAction(
                id = parts[0].toLong(),
                title = parts[1].replace("\\|","|").replace("\\\\","\\"),
                triggerAt = LocalDateTime.parse(parts[2]),
                repeatRule = RepeatRule.valueOf(parts[3]),
                customDays = days,
                steps = steps,
                enabled = parts[5].toBoolean(),
                status = ExecutionStatus.valueOf(parts[6])
            )
        }.getOrNull()
    }.toList()
}
