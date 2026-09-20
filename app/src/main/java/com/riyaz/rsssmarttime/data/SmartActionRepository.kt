package com.riyaz.rsssmarttime.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SmartActionRepository {
    private val _actions = MutableStateFlow<List<SmartAction>>(emptyList())
    val actions: StateFlow<List<SmartAction>> = _actions.asStateFlow()
    fun add(action: SmartAction) { _actions.value = (_actions.value + action).sortedBy { it.triggerAt } }
    fun setEnabled(id: Long, enabled: Boolean) {
        _actions.value = _actions.value.map { if (it.id == id) it.copy(enabled = enabled, status = if (enabled) ExecutionStatus.SCHEDULED else ExecutionStatus.DISABLED) else it }
    }
    fun delete(id: Long) { _actions.value = _actions.value.filterNot { it.id == id } }
}