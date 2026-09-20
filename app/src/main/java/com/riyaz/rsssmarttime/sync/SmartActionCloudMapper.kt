package com.riyaz.rsssmarttime.sync

import com.riyaz.rsssmarttime.data.ActionType
import com.riyaz.rsssmarttime.data.ExecutionStatus
import com.riyaz.rsssmarttime.data.RepeatRule
import com.riyaz.rsssmarttime.data.SmartAction
import com.riyaz.rsssmarttime.data.SmartActionStep
import java.time.DayOfWeek
import java.time.LocalDateTime

object SmartActionCloudMapper {
    fun toDocument(action: SmartAction, deviceId: String, updatedAtMillis: Long = System.currentTimeMillis()) =
        CloudSyncDocument(
            id = action.id.toString(),
            collection = SyncCollections.SMART_ACTIONS,
            payload = mapOf(
                "id" to action.id,
                "title" to action.title,
                "triggerAt" to action.triggerAt.toString(),
                "repeatRule" to action.repeatRule.name,
                "customDays" to action.customDays.map(DayOfWeek::name),
                "enabled" to action.enabled,
                "status" to action.status.name,
                "notifyOneHourBefore" to action.notifyOneHourBefore,
                "notifyOneHourMinutes" to action.notifyOneHourMinutes,
                "notifyTenMinutesBefore" to action.notifyTenMinutesBefore,
                "notifyTenMinutes" to action.notifyTenMinutes,
                "steps" to action.steps.map { step ->
                    mapOf(
                        "id" to step.id,
                        "type" to step.type.name,
                        "label" to step.label,
                        "enabled" to step.enabled,
                        "payload" to step.payload
                    )
                }
            ),
            updatedAtMillis = action.updatedAtMillis,
            deviceId = if (action.deviceId.isBlank()) deviceId else action.deviceId
        )

    fun fromDocument(document: CloudSyncDocument): SmartAction? = runCatching {
        val p = document.payload
        @Suppress("UNCHECKED_CAST")
        val rawDays = p["customDays"] as? List<*> ?: emptyList<Any>()
        @Suppress("UNCHECKED_CAST")
        val rawSteps = p["steps"] as? List<*> ?: emptyList<Any>()
        val steps = rawSteps.mapNotNull { raw ->
            val map = raw as? Map<*, *> ?: return@mapNotNull null
            SmartActionStep(
                id = (map["id"] as? Number)?.toLong() ?: return@mapNotNull null,
                type = ActionType.valueOf(map["type"] as String),
                label = map["label"] as? String ?: "",
                enabled = map["enabled"] as? Boolean ?: true,
                payload = map["payload"] as? String ?: ""
            )
        }
        SmartAction(
            id = (p["id"] as? Number)?.toLong() ?: document.id.toLong(),
            title = p["title"] as? String ?: "",
            triggerAt = LocalDateTime.parse(p["triggerAt"] as String),
            repeatRule = RepeatRule.valueOf(p["repeatRule"] as String),
            customDays = rawDays.mapNotNull { (it as? String)?.let(DayOfWeek::valueOf) }.toSet(),
            steps = steps,
            enabled = p["enabled"] as? Boolean ?: true,
            status = ExecutionStatus.valueOf(p["status"] as String),
            notifyOneHourBefore = p["notifyOneHourBefore"] as? Boolean ?: true,
            notifyOneHourMinutes = (p["notifyOneHourMinutes"] as? Number)?.toInt()?.coerceIn(1, 1440) ?: 60,
            notifyTenMinutesBefore = p["notifyTenMinutesBefore"] as? Boolean ?: true,
            notifyTenMinutes = (p["notifyTenMinutes"] as? Number)?.toInt()?.coerceIn(1, 1440) ?: 10,
            updatedAtMillis = document.updatedAtMillis,
            deviceId = document.deviceId
        )
    }.getOrNull()
}
