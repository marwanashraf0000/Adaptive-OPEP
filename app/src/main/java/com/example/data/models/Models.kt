package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val mode: String = "ADAPTIVE", // "FIXED" or "ADAPTIVE"
    val targetPressureMin: Float = 10f,
    val targetPressureMax: Float = 20f,
    val totalBreaths: Int = 0,
    val meanPressure: Float = 0f,
    val peakPressure: Float = 0f,
    val meanFlow: Float = 0f,
    val peakFlow: Float = 0f,
    val totalVolumeLiters: Float = 0f,
    val meanOscillationFreq: Float = 0f,
    val meanOscillationAmp: Float = 0f,
    val meanAdaptationTimeMs: Float = 0f,
    val meanPressureError: Float = 0f,
    val timeInTargetPercent: Float = 0f,
    val experimentId: String? = null,
    val notes: String = ""
) {
    val formattedDate: String
        get() = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))
}

@Entity(tableName = "breath_records")
data class BreathRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val breathIndex: Int,
    val peakPressure: Float,
    val meanPressure: Float,
    val peakFlow: Float,
    val meanFlow: Float,
    val expiratoryVolume: Float,
    val durationSeconds: Float,
    val pressureError: Float,
    val adaptationTimeMs: Float,
    val overshootPercent: Float,
    val valveResponsePercent: Float,
    val oscillationFrequency: Float,
    val oscillationAmplitude: Float,
    val oscillationStability: Float,
    val isAdaptive: Boolean = true
)

@Entity(tableName = "calibrations")
data class CalibrationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val version: String,
    val dateTimestamp: Long = System.currentTimeMillis(),
    val modelType: String = "BERNOULLI_EMPIRICAL", // "BERNOULLI_EMPIRICAL", "POLYNOMIAL", "POWER"
    val areaY: Float = 380.13f, // mm^2 (diameter ~22mm)
    val areaX: Float = 113.10f, // mm^2 (diameter ~12mm)
    val coeffA: Float = 1.0f,
    val coeffB: Float = 0.5f,
    val coeffC: Float = 0.0f,
    val dischargeCoeffCd: Float = 0.92f,
    val rSquared: Float = 0.985f,
    val rmse: Float = 0.12f,
    val maxError: Float = 0.28f,
    val notes: String = "Laboratory lung-simulator reference characterization"
) {
    val formattedDate: String
        get() = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(dateTimestamp))
}

@Entity(tableName = "experiments")
data class ExperimentEntity(
    @PrimaryKey val experimentId: String,
    val dateTimestamp: Long = System.currentTimeMillis(),
    val title: String,
    val controllerType: String = "CLOSED_LOOP_PID", // "FIXED", "RULE_BASED", "CLOSED_LOOP_PID", "AI_PREDICTIVE"
    val simulatorResistance: Float = 20f, // cmH2O/(L/s)
    val simulatorCompliance: Float = 0.05f, // L/cmH2O
    val expiratoryFlowProfile: String = "Sinusoidal-Exp",
    val breathingPattern: String = "12 bpm, I:E 1:2",
    val targetRangeMin: Float = 10f,
    val targetRangeMax: Float = 20f,
    val valveConfig: String = "Rotary 0-90°",
    val opepConfig: String = "Rocker 12-16 Hz",
    val status: String = "COMPLETED", // "CONFIGURED", "RUNNING", "COMPLETED"
    val notes: String = ""
)

@Entity(tableName = "rmt_sessions")
data class RmtSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val exerciseType: String, // "DIAPHRAGMATIC", "PURSED_LIP", "PACED_OPEP"
    val durationSeconds: Int,
    val totalCycles: Int,
    val completed: Boolean = true,
    val selfReportedRpe: Int = 3, // Borg scale 1-10
    val notes: String = ""
)

data class LiveTelemetryPacket(
    val timestamp: Double,
    val pressure: Float, // cmH2O
    val p1: Float, // cmH2O (wider section Y)
    val p2: Float, // cmH2O (constriction X)
    val deltaP: Float, // P1 - P2
    val estimatedFlow: Float, // L/s
    val valvePosition: Float, // 0 - 100 %
    val targetPressure: Float,
    val oscillationFrequency: Float, // Hz
    val oscillationAmplitude: Float, // cmH2O
    val battery: Int, // %
    val breathPhase: String = "EXHALATION", // "INHALATION", "EXHALATION", "REST"
    val breathCount: Int = 0,
    val expiratoryVolume: Float = 0f, // Liters in current breath
    val rawOscillationSignal: Float = 0f,
    val isSimulated: Boolean = false,
    val hasFault: Boolean = false,
    val faultMessage: String? = null
)
