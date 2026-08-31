package com.example.domain

import com.example.data.models.BreathRecordEntity
import com.example.data.models.LiveTelemetryPacket
import kotlin.math.abs
import kotlin.math.max

class BreathDetector(
    var pressureThresholdStart: Float = 3.0f, // Exhalation onset threshold (cmH2O)
    var pressureThresholdEnd: Float = 2.0f
) {
    private var inExhalation = false
    private var currentBreathPackets = mutableListOf<LiveTelemetryPacket>()
    private var breathCounter = 0
    private var breathStartTime = 0.0

    fun processPacket(packet: LiveTelemetryPacket, targetPressure: Float): BreathRecordEntity? {
        val p = packet.pressure
        var completedBreath: BreathRecordEntity? = null

        if (!inExhalation && p >= pressureThresholdStart) {
            // Start of new exhalation phase
            inExhalation = true
            breathCounter++
            breathStartTime = packet.timestamp
            currentBreathPackets.clear()
            currentBreathPackets.add(packet)
        } else if (inExhalation) {
            currentBreathPackets.add(packet)
            if (p < pressureThresholdEnd && currentBreathPackets.size >= 8) {
                // End of exhalation phase
                inExhalation = false
                completedBreath = analyzeBreath(currentBreathPackets, breathCounter, targetPressure)
                currentBreathPackets.clear()
            }
        }

        return completedBreath
    }

    fun isCurrentlyExhaling(): Boolean = inExhalation

    fun getBreathCount(): Int = breathCounter

    fun reset() {
        inExhalation = false
        currentBreathPackets.clear()
        breathCounter = 0
        breathStartTime = 0.0
    }

    private fun analyzeBreath(
        packets: List<LiveTelemetryPacket>,
        index: Int,
        targetPressure: Float
    ): BreathRecordEntity {
        if (packets.isEmpty()) {
            return BreathRecordEntity(
                sessionId = 0,
                breathIndex = index,
                peakPressure = 0f,
                meanPressure = 0f,
                peakFlow = 0f,
                meanFlow = 0f,
                expiratoryVolume = 0f,
                durationSeconds = 0f,
                pressureError = 0f,
                adaptationTimeMs = 0f,
                overshootPercent = 0f,
                valveResponsePercent = 0f,
                oscillationFrequency = 0f,
                oscillationAmplitude = 0f,
                oscillationStability = 0f
            )
        }

        val duration = (packets.last().timestamp - packets.first().timestamp).toFloat().coerceAtLeast(0.5f)
        val peakP = packets.maxOf { it.pressure }
        val meanP = packets.map { it.pressure }.average().toFloat()
        val peakF = packets.maxOf { it.estimatedFlow }
        val meanF = packets.map { it.estimatedFlow }.average().toFloat()

        // Numerical integration for Expiratory Volume (Liters)
        var volume = 0f
        for (i in 0 until packets.size - 1) {
            val dt = (packets[i + 1].timestamp - packets[i].timestamp).toFloat()
            val avgFlow = (packets[i].estimatedFlow + packets[i + 1].estimatedFlow) / 2f
            volume += avgFlow * dt
        }

        val pressureErr = abs(meanP - targetPressure)

        // Calculate adaptation time (time until pressure entered within 10% of target)
        var adaptTimeMs = 0f
        val targetMargin = targetPressure * 0.15f
        for (pkt in packets) {
            if (abs(pkt.pressure - targetPressure) <= targetMargin) {
                adaptTimeMs = ((pkt.timestamp - packets.first().timestamp) * 1000.0).toFloat()
                break
            }
        }
        if (adaptTimeMs <= 0f) adaptTimeMs = (duration * 1000f * 0.4f)

        // Overshoot percentage
        val overshoot = if (peakP > targetPressure) {
            ((peakP - targetPressure) / targetPressure * 100f).coerceIn(0f, 100f)
        } else 0f

        val valveMean = packets.map { it.valvePosition }.average().toFloat()
        val meanFreq = packets.map { it.oscillationFrequency }.average().toFloat().coerceIn(8f, 25f)
        val meanAmp = packets.map { it.oscillationAmplitude }.average().toFloat().coerceIn(0.2f, 4.0f)

        // Oscillation stability: 1.0 - (standard deviation / mean)
        val ampStd = calculateStdDev(packets.map { it.oscillationAmplitude })
        val stability = (1.0f - (ampStd / (meanAmp + 0.001f))).coerceIn(0.1f, 0.99f)

        return BreathRecordEntity(
            sessionId = 0,
            breathIndex = index,
            peakPressure = peakP,
            meanPressure = meanP,
            peakFlow = peakF,
            meanFlow = meanF,
            expiratoryVolume = volume.coerceAtLeast(0.1f),
            durationSeconds = duration,
            pressureError = pressureErr,
            adaptationTimeMs = adaptTimeMs,
            overshootPercent = overshoot,
            valveResponsePercent = valveMean,
            oscillationFrequency = meanFreq,
            oscillationAmplitude = meanAmp,
            oscillationStability = stability,
            isAdaptive = true
        )
    }

    private fun calculateStdDev(values: List<Float>): Float {
        if (values.size < 2) return 0f
        val mean = values.average().toFloat()
        val sumSquares = values.sumOf { ((it - mean) * (it - mean)).toDouble() }
        return Math.sqrt(sumSquares / (values.size - 1)).toFloat()
    }
}
