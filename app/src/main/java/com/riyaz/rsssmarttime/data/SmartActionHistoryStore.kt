package com.riyaz.rsssmarttime.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.smartActionHistoryDataStore by preferencesDataStore(name = "smarttime_action_history")

data class SmartActionExecutionRecord(
    val id: Long,
    val actionId: Long,
    val actionTitle: String,
    val stepId: Long,
    val stepLabel: String,
    val status: ExecutionStatus,
    val message: String,
    val executedAtMillis: Long
)

class SmartActionHistoryStore(private val context: Context) {
    private val key = stringPreferencesKey("records")

    val records: Flow<List<SmartActionExecutionRecord>> =
        context.smartActionHistoryDataStore.data.map { decode(it[key].orEmpty()) }

    suspend fun append(record: SmartActionExecutionRecord) {
        context.smartActionHistoryDataStore.edit { prefs ->
            val current = decode(prefs[key].orEmpty())
            prefs[key] = encode((current + record).sortedByDescending { it.executedAtMillis }.take(100))
        }
    }

    suspend fun clear() {
        context.smartActionHistoryDataStore.edit { it.remove(key) }
    }

    private fun encode(records: List<SmartActionExecutionRecord>) =
        records.joinToString("\n") {
            listOf(
                it.id, it.actionId, escape(it.actionTitle), it.stepId, escape(it.stepLabel),
                it.status.name, escape(it.message), it.executedAtMillis
            ).joinToString("|")
        }

    private fun decode(raw: String): List<SmartActionExecutionRecord> =
        raw.lineSequence().mapNotNull { line ->
            runCatching {
                val p = splitEscaped(line)
                if (p.size != 8) return@runCatching null
                SmartActionExecutionRecord(
                    p[0].toLong(), p[1].toLong(), p[2], p[3].toLong(), p[4],
                    ExecutionStatus.valueOf(p[5]), p[6], p[7].toLong()
                )
            }.getOrNull()
        }.toList()

    private fun escape(v: String) = v.replace("\\", "\\\\").replace("|", "\\|").replace("\n", "\\n")
    private fun splitEscaped(v: String): List<String> {
        val out = mutableListOf<String>()
        val current = StringBuilder()
        var escaped = false
        for (c in v) {
            if (escaped) {
                current.append(if (c == 'n') '\n' else c)
                escaped = false
            } else if (c == '\\') {
                escaped = true
            } else if (c == '|') {
                out += current.toString()
                current.clear()
            } else current.append(c)
        }
        if (escaped) current.append('\\')
        out += current.toString()
        return out
    }
}
