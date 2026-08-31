package com.example.domain

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class ClosedLoopController(
    var controllerType: ControllerType = ControllerType.CLOSED_LOOP_PID,
    var targetPressure: Float = 15.0f, // cmH2O
    var kp: Float = 1.8f,
    var ki: Float = 0.45f,
    var kd: Float = 0.15f
) {
    enum class ControllerType {
        FIXED_RESISTANCE,
        RULE_BASED,
        CLOSED_LOOP_PID,
        AI_PREDICTIVE
    }

    private var integralError = 0f
    private var lastError = 0f
    private var lastTime = 0.0
    private var currentValvePosition = 45f // 0% (wide open, min resistance) to 100% (restricted, max resistance)

    fun reset() {
        integralError = 0f
        lastError = 0f
        lastTime = 0.0
        currentValvePosition = when (controllerType) {
            ControllerType.FIXED_RESISTANCE -> 45f
            else -> 45f
        }
    }

    /**
     * Updates the closed-loop controller step.
     * Returns the newly calculated valve position (0.0 to 100.0%)
     */
    fun update(
        currentPressure: Float,
        currentFlow: Float,
        timestamp: Double,
        simulatorResistance: Float = 20f
    ): Float {
        val dt = if (lastTime == 0.0) 0.05f else (timestamp - lastTime).toFloat().coerceIn(0.01f, 0.2f)
        lastTime = timestamp

        val error = targetPressure - currentPressure

        when (controllerType) {
            ControllerType.FIXED_RESISTANCE -> {
                // Fixed aperture, does not adjust dynamically to flow or pressure variance
                currentValvePosition = 45.0f
            }
            ControllerType.RULE_BASED -> {
                // Tiered threshold adaptation
                val step = when {
                    error > 4.0f -> 6.0f   // Pressure too low -> close valve to increase backpressure
                    error > 1.5f -> 2.5f
                    error < -4.0f -> -6.0f // Pressure too high -> open valve to reduce backpressure
                    error < -1.5f -> -2.5f
                    else -> 0f
                }
                currentValvePosition = (currentValvePosition + step).coerceIn(10f, 90f)
            }
            ControllerType.CLOSED_LOOP_PID -> {
                // Proportional-Integral-Derivative feedback controller
                integralError = (integralError + error * dt).coerceIn(-30f, 30f)
                val derivative = (error - lastError) / dt
                lastError = error

                val outputDelta = (kp * error) + (ki * integralError) + (kd * derivative)
                currentValvePosition = (currentValvePosition + outputDelta * 0.4f).coerceIn(5f, 95f)
            }
            ControllerType.AI_PREDICTIVE -> {
                // Predictive feedforward compensation based on estimated flow derivative & simulator compliance
                integralError = (integralError + error * dt).coerceIn(-20f, 20f)
                val derivative = (error - lastError) / dt
                lastError = error

                // AI predicted resistance compensation
                val flowCompensation = if (currentFlow > 1.5f) (currentFlow - 1.5f) * -3.0f else (1.5f - currentFlow) * 2.0f
                val baseline = (kp * 0.9f * error) + (ki * integralError) + (kd * derivative) + flowCompensation
                currentValvePosition = (currentValvePosition + baseline * 0.5f).coerceIn(10f, 90f)
            }
        }

        return currentValvePosition
    }

    fun getCurrentValvePosition(): Float = currentValvePosition
}
