package com.riyaz.rsssmarttime.automation

import com.riyaz.rsssmarttime.data.ExecutionStatus
import com.riyaz.rsssmarttime.data.SmartAction
import com.riyaz.rsssmarttime.data.SmartActionStep

data class StepExecutionResult(val stepId: Long, val status: ExecutionStatus, val message: String)
data class SmartActionExecutionResult(val actionId: Long, val status: ExecutionStatus, val steps: List<StepExecutionResult>)

class SmartActionEngine(private val capabilityResolver: ActionCapabilityResolver) {
    fun validate(action: SmartAction): List<String> = action.steps.mapNotNull { step ->
        val capability = capabilityResolver.resolve(step.type)
        if (!capability.supported) step.label + ": unsupported on this device." else null
    }

    fun plan(action: SmartAction): SmartActionExecutionResult {
        val errors = validate(action)
        if (errors.isNotEmpty()) {
            return SmartActionExecutionResult(
                action.id,
                ExecutionStatus.FAILED,
                action.steps.mapIndexedNotNull { index, step ->
                    errors.getOrNull(index)?.let { StepExecutionResult(step.id, ExecutionStatus.FAILED, it) }
                }
            )
        }
        val steps = action.steps.filter(SmartActionStep::enabled).map { step ->
            val capability = capabilityResolver.resolve(step.type)
            StepExecutionResult(step.id, ExecutionStatus.SCHEDULED, capability.reason ?: "Ready for execution.")
        }
        return SmartActionExecutionResult(action.id, ExecutionStatus.SCHEDULED, steps)
    }
}