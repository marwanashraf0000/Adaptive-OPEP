package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.LiveTelemetryPacket
import com.example.ui.components.ScientificWaveformChart
import com.example.ui.components.TargetGaugeView
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.AppStrings
import com.example.ui.theme.BentoAmberAccent
import com.example.ui.theme.BentoAmberContainer
import com.example.ui.theme.BentoAmberText
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCoralAccent
import com.example.ui.theme.BentoCoralContainer
import com.example.ui.theme.BentoCoralText
import com.example.ui.theme.BentoDarkForest
import com.example.ui.theme.BentoForestGreen
import com.example.ui.theme.BentoLavenderAccent
import com.example.ui.theme.BentoLavenderContainer
import com.example.ui.theme.BentoLavenderText
import com.example.ui.theme.BentoOliveContainer
import com.example.ui.theme.BentoOliveText
import com.example.ui.theme.BentoSageContainer
import com.example.ui.theme.BentoSkyAccent
import com.example.ui.theme.BentoSkyContainer
import com.example.ui.theme.BentoSkyText
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoTextDark
import com.example.ui.theme.BentoTextMuted
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.theme.BioTargetAbove
import com.example.ui.theme.BioTargetBelow
import com.example.ui.theme.BioTargetWithin

@Composable
fun LiveSessionScreen(
    lang: AppLanguage,
    currentPacket: LiveTelemetryPacket?,
    pressureHistory: List<Float>,
    flowHistory: List<Float>,
    valveHistory: List<Float>,
    oscillationHistory: List<Float>,
    isSessionActive: Boolean,
    isAdaptive: Boolean,
    targetMin: Float,
    targetMax: Float,
    sessionDurationSeconds: Int,
    breathCount: Int,
    onStartSession: (Boolean) -> Unit,
    onPauseSession: () -> Unit,
    onStopSession: () -> Unit,
    onInjectFault: (faultType: String) -> Unit
) {
    val scrollState = rememberScrollState()

    val p = currentPacket?.pressure ?: 0f
    val flow = currentPacket?.estimatedFlow ?: 0f
    val deltaP = currentPacket?.deltaP ?: 0f
    val p1 = currentPacket?.p1 ?: 0f
    val p2 = currentPacket?.p2 ?: 0f
    val valvePos = currentPacket?.valvePosition ?: 45f
    val oscFreq = currentPacket?.oscillationFrequency ?: 14f
    val oscAmp = currentPacket?.oscillationAmplitude ?: 1.2f
    val volume = currentPacket?.expiratoryVolume ?: 0f
    val phase = currentPacket?.breathPhase ?: "REST"
    val faultMsg = currentPacket?.faultMessage

    val formattedTime = String.format("%02d:%02d", sessionDurationSeconds / 60, sessionDurationSeconds % 60)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
            .testTag("live_session_screen")
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Bento Session Mode & Status Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isAdaptive) AppStrings.adaptiveResistance(lang) else AppStrings.fixedResistance(lang),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = BentoDarkForest
                    )
                    Text(
                        text = if (isSessionActive) "Recording at 20 Hz Telemetry" else "Session Paused / Ready",
                        fontSize = 11.sp,
                        color = BentoTextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(if (isSessionActive) BentoSageContainer else BentoOliveContainer)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = formattedTime,
                        color = if (isSessionActive) BentoDarkForest else BentoTextSecondary,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }
            }
        }

        // Active Fault Banner if detected
        AnimatedVisibility(visible = faultMsg != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BentoCoralContainer),
                border = androidx.compose.foundation.BorderStroke(1.dp, BentoCoralAccent.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Fault",
                        tint = BentoCoralAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = faultMsg ?: "",
                        color = BentoCoralText,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Large Target Zone Gauge
        TargetGaugeView(
            currentPressure = p,
            targetMin = targetMin,
            targetMax = targetMax,
            maxGaugeRange = 35f,
            lang = lang
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Expiratory Phase Guidance Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = when (phase) {
                    "EXHALATION" -> BentoSageContainer
                    "INHALATION" -> BentoSkyContainer
                    else -> BentoOliveContainer
                }
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(
                                when (phase) {
                                    "EXHALATION" -> BentoForestGreen
                                    "INHALATION" -> BentoSkyAccent
                                    else -> BentoTextSecondary
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "BREATH PHASE: $phase",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp,
                        color = BentoTextDark
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color.White.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${AppStrings.breathCount(lang)}: $breathCount",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = BentoTextDark
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Live Bento Telemetry Matrix Row 1 (Pressure & Flow)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BentoSmallTile(
                containerColor = BentoCoralContainer,
                accentColor = BentoCoralAccent,
                textColor = BentoCoralText,
                icon = Icons.Default.Speed,
                value = String.format("%.1f", p),
                unit = "cmH₂O",
                label = AppStrings.expiratoryPressure(lang),
                modifier = Modifier.weight(1f)
            )

            BentoSmallTile(
                containerColor = BentoSkyContainer,
                accentColor = BentoSkyAccent,
                textColor = BentoSkyText,
                icon = Icons.Default.Air,
                value = String.format("%.2f", flow),
                unit = "L/s",
                label = AppStrings.estimatedFlow(lang),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Live Bento Telemetry Matrix Row 2 (Valve & Oscillation)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BentoSmallTile(
                containerColor = BentoAmberContainer,
                accentColor = BentoAmberAccent,
                textColor = BentoAmberText,
                icon = Icons.Default.Speed,
                value = String.format("%.0f", valvePos),
                unit = "%",
                label = AppStrings.valvePosition(lang),
                modifier = Modifier.weight(1f)
            )

            BentoSmallTile(
                containerColor = BentoLavenderContainer,
                accentColor = BentoLavenderAccent,
                textColor = BentoLavenderText,
                icon = Icons.Default.Waves,
                value = String.format("%.1f", oscFreq),
                unit = "Hz",
                label = AppStrings.oscillationFrequency(lang),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Real-Time Scientific Waveform 1: Pressure vs Time
        ScientificWaveformChart(
            title = "Expiratory Pressure vs Time",
            points = pressureHistory,
            unit = "cmH₂O",
            lineColor = BentoForestGreen,
            minY = 0f,
            maxY = 30f,
            targetMin = targetMin,
            targetMax = targetMax,
            currentValue = p
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Real-Time Scientific Waveform 2: Estimated Flow vs Time
        ScientificWaveformChart(
            title = "Estimated Flow vs Time (Bernoulli ΔP)",
            points = flowHistory,
            unit = "L/s",
            lineColor = BentoSkyAccent,
            minY = 0f,
            maxY = 4f,
            currentValue = flow
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Real-Time Scientific Waveform 3: Valve Position vs Time
        ScientificWaveformChart(
            title = "Adaptive Valve Position vs Time",
            points = valveHistory,
            unit = "%",
            lineColor = BentoAmberAccent,
            minY = 0f,
            maxY = 100f,
            currentValue = valvePos
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Real-Time Scientific Waveform 4: Oscillation Waveform
        ScientificWaveformChart(
            title = "High-Frequency OPEP Oscillation Waveform",
            points = oscillationHistory,
            unit = "cmH₂O",
            lineColor = BentoLavenderAccent,
            minY = -3f,
            maxY = 3f,
            currentValue = currentPacket?.rawOscillationSignal ?: 0f
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Session Control Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!isSessionActive) {
                Button(
                    onClick = { onStartSession(isAdaptive) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("btn_resume_session"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BentoForestGreen,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = AppStrings.startSession(lang), fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedButton(
                    onClick = onPauseSession,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("btn_pause_session"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BentoDarkForest),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, BentoForestGreen)
                ) {
                    Icon(Icons.Default.Pause, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = AppStrings.pauseSession(lang), fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = onStopSession,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("btn_stop_session"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BentoCoralAccent,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Default.Stop, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = AppStrings.stopSession(lang), fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Researcher Fault Injection Tools for Experimental Lab Testing
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BugReport, contentDescription = null, tint = BentoAmberAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Laboratory Fault Injection Testing", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BentoTextDark)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onInjectFault("NORMAL") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BentoTextDark),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
                    ) {
                        Text("Clear Faults", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onInjectFault("SENSOR") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BentoCoralAccent),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BentoCoralAccent)
                    ) {
                        Text("Sensor Fail", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onInjectFault("VALVE_STALL") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BentoAmberAccent),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BentoAmberAccent)
                    ) {
                        Text("Valve Stall", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
