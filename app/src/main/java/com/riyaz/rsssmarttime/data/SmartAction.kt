package com.riyaz.rsssmarttime.data

import java.time.DayOfWeek
import java.time.LocalDateTime

enum class ActionType { NOTIFICATION, START_TIMER, START_SLEEP_MEDITATION, OPEN_APP, SEND_SMS, RING, VIBRATE, SILENT_OR_DND }
enum class RepeatRule { ONCE, DAILY, WEEKDAYS, WEEKENDS, WEEKLY, CUSTOM }
enum class ExecutionStatus { SCHEDULED, RUNNING, COMPLETED, FAILED, DISABLED }

data class SmartActionStep(
    val id: Long,
    val type: ActionType,
    val label: String,
    val enabled: Boolean = true,
    val payload: String = ""
)

data class SmartAction(
    val id: Long,
    val title: String,
    val triggerAt: LocalDateTime,
    val repeatRule: RepeatRule = RepeatRule.ONCE,
    val customDays: Set<DayOfWeek> = emptySet(),
    val steps: List<SmartActionStep>,
    val enabled: Boolean = true,
    val status: ExecutionStatus = ExecutionStatus.SCHEDULED,
    val notifyOneHourBefore: Boolean = true,
    val notifyOneHourMinutes: Int = 60,
    val notifyTenMinutesBefore: Boolean = true,
    val notifyTenMinutes: Int = 10,
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val deviceId: String = ""
)