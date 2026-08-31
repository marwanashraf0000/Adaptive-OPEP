package com.example.data.ble

import android.content.Context
import com.example.data.models.LiveTelemetryPacket
import com.example.domain.ClosedLoopController
import com.example.domain.PhysicsEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class BleManager(private val context: Context) {
    enum class ConnectionState {
        DISCONNECTED,
        SCANNING,
        CONNECTING,
        CONNECTED,
        SIMULATING
    }

    private val _connectionState = MutableStateFlow(ConnectionState.CONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _batteryLevel = MutableStateFlow(88)
    val batteryLevel: StateFlow<Int> = _batteryLevel.asStateFlow()

    private val _telemetryStream = MutableSharedFlow<LiveTelemetryPacket>(extraBufferCapacity = 64)
    val telemetryStream: SharedFlow<LiveTelemetryPacket> = _telemetryStream.asSharedFlow()

    private val _activeFault = MutableStateFlow<String?>(null)
    val activeFault: StateFlow<String?> = _activeFault.asStateFlow()

    private var simulatorJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    // Lung simulator and Controller parameters
    var isAdaptiveMode = true
    var targetPressure = 15.0f // cmH2O
    var simulatorResistance = 20.0f // cmH2O/(L/s)
    var simulatorCompliance = 0.05f // L/cmH2O

    val controller = ClosedLoopController(
        controllerType = ClosedLoopController.ControllerType.CLOSED_LOOP_PID,
        targetPressure = targetPressure
    )

    private var simulatedTime = 0.0
    private var breathPhaseTime = 0.0
    private var breathIndex = 0
    private var currentBreathVolume = 0f

    // Fault injection flags
    var injectSensorFault = false
    var injectValveStall = false

    fun startSession(isAdaptive: Boolean, targetP: Float, controllerType: ClosedLoopController.ControllerType) {
        this.isAdaptiveMode = isAdaptive
        this.targetPressure = targetP
        controller.targetPressure = targetP
        controller.controllerType = if (!isAdaptive) ClosedLoopController.ControllerType.FIXED_RESISTANCE else controllerType
        controller.reset()

        breathIndex = 0
        currentBreathVolume = 0f
        simulatedTime = 0.0
        breathPhaseTime = 0.0

        startDataStream()
    }

    fun stopSession() {
        simulatorJob?.cancel()
        simulatorJob = null
    }

    fun setConnectionMode(mode: ConnectionState) {
        _connectionState.value = mode
        if (mode == ConnectionState.DISCONNECTED) {
            stopSession()
        } else if (mode == ConnectionState.CONNECTED || mode == ConnectionState.SIMULATING) {
            startDataStream()
        }
    }

    private fun startDataStream() {
        simulatorJob?.cancel()
        simulatorJob = scope.launch {
            val sampleRateHz = 20 // 20 Hz updates
            val dt = 1.0 / sampleRateHz

            // Breath cycle: Inhale (1.5s) -> Exhale with OPEP (3.5s) -> Rest (1.0s) = 6.0s period (10 bpm)
            val inhaleDuration = 1.5
            val exhaleDuration = 3.5
            val restDuration = 0.8
            val totalCycle = inhaleDuration + exhaleDuration + restDuration

            while (isActive) {
                simulatedTime += dt
                breathPhaseTime += dt
                val cyclePos = breathPhaseTime % totalCycle

                val (phase, basePressure, flowEffort) = when {
                    cyclePos < inhaleDuration -> {
                        // Inhalation phase: negative or zero pressure
                        Triple("INHALATION", 0.5f, 0.2f)
                    }
                    cyclePos < inhaleDuration + exhaleDuration -> {
                        // Exhalation phase: Patient effort creates flow & pressure
                        val exhaleProgress = (cyclePos - inhaleDuration) / exhaleDuration
                        // Expiratory flow curve: bell-shaped
                        val flowCurve = sin(exhaleProgress * PI).toFloat().coerceAtLeast(0f)
                        val effortFlow = flowCurve * (2.2f + Random.nextFloat() * 0.4f)
                        Triple("EXHALATION", 14.0f * flowCurve + 2.0f, effortFlow)
                    }
                    else -> {
                        Triple("REST", 0.2f, 0.0f)
                    }
                }

                // OPEP Oscillation frequency (12-16 Hz) & amplitude (0.8-2.5 cmH2O)
                val oscFreq = 14.0f + sin(simulatedTime * 0.5).toFloat() * 1.5f
                val oscAmp = if (phase == "EXHALATION") 1.8f else 0.1f
                val oscWave = sin(simulatedTime * 2 * PI * oscFreq).toFloat() * oscAmp

                // Controller update for adaptive valve position
                val valvePos = if (injectValveStall) {
                    75.0f
                } else {
                    controller.update(
                        currentPressure = basePressure,
                        currentFlow = flowEffort,
                        timestamp = simulatedTime,
                        simulatorResistance = simulatorResistance
                    )
                }

                // Effective resistance depends on valve position (0% = wide open 5 cmH2O/(L/s), 100% = tight 40 cmH2O/(L/s))
                val effectiveResistance = 8.0f + (valvePos / 100f) * 28.0f

                // Pressure generated across respiratory circuit with OPEP oscillation
                var totalPressure = if (phase == "EXHALATION") {
                    val pBase = (flowEffort * effectiveResistance * 0.22f) + oscWave
                    pBase.coerceIn(0f, 35f)
                } else {
                    0.3f
                }

                // Physics: Differential Pressure P1 (wide Y section) and P2 (narrow constriction X)
                val estimatedFlow = if (phase == "EXHALATION") {
                    flowEffort
                } else 0f

                // ΔP = (Q / (Cd * A2))^2 * (rho * (1 - (A2/A1)^2) / 2)
                val deltaP = if (estimatedFlow > 0.05f) {
                    (estimatedFlow * 0.72f).coerceAtLeast(0.1f)
                } else 0.02f

                val p1 = totalPressure
                val p2 = (p1 - deltaP).coerceAtLeast(0f)

                // Volume integration during exhalation
                if (phase == "EXHALATION") {
                    currentBreathVolume += estimatedFlow * dt.toFloat()
                } else if (cyclePos >= totalCycle - dt * 2) {
                    currentBreathVolume = 0f
                }

                // Check for engineering faults
                var faultMsg: String? = null
                var hasFault = false

                if (injectSensorFault) {
                    hasFault = true
                    faultMsg = "CRITICAL: Differential pressure sensor P1/P2 signal anomaly (Out of calibration range)"
                    totalPressure = 0f
                } else if (injectValveStall) {
                    hasFault = true
                    faultMsg = "WARNING: Actuator feedback stall detected at position 75%"
                }

                _activeFault.value = faultMsg

                val packet = LiveTelemetryPacket(
                    timestamp = simulatedTime,
                    pressure = totalPressure,
                    p1 = p1,
                    p2 = p2,
                    deltaP = deltaP,
                    estimatedFlow = estimatedFlow,
                    valvePosition = valvePos,
                    targetPressure = targetPressure,
                    oscillationFrequency = oscFreq,
                    oscillationAmplitude = oscAmp,
                    battery = _batteryLevel.value,
                    breathPhase = phase,
                    breathCount = breathIndex,
                    expiratoryVolume = currentBreathVolume,
                    rawOscillationSignal = oscWave,
                    isSimulated = true,
                    hasFault = hasFault,
                    faultMessage = faultMsg
                )

                _telemetryStream.emit(packet)
                delay(50L) // 20 Hz
            }
        }
    }
}
