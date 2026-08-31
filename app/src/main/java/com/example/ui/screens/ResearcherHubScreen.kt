package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.CalibrationEntity
import com.example.data.models.ExperimentEntity
import com.example.data.models.LiveTelemetryPacket
import com.example.domain.ClosedLoopController
import com.example.ui.localization.AppLanguage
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
import com.example.ui.theme.BentoOliveContainer
import com.example.ui.theme.BentoSageContainer
import com.example.ui.theme.BentoSkyAccent
import com.example.ui.theme.BentoSkyContainer
import com.example.ui.theme.BentoSkyText
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoTextDark
import com.example.ui.theme.BentoTextMuted
import com.example.ui.theme.BentoTextSecondary

@Composable
fun ResearcherHubScreen(
    lang: AppLanguage,
    experiments: List<ExperimentEntity>,
    calibrations: List<CalibrationEntity>,
    recentPackets: List<LiveTelemetryPacket>,
    onSaveExperiment: (ExperimentEntity) -> Unit,
    onSaveCalibration: (CalibrationEntity) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()

    // Experiment config state
    var expId by remember { mutableStateOf("EXP-LUNG-SIM-04") }
    var simResistance by remember { mutableFloatStateOf(20f) }
    var simCompliance by remember { mutableFloatStateOf(0.05f) }
    var controllerChoice by remember { mutableStateOf(ClosedLoopController.ControllerType.CLOSED_LOOP_PID) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("researcher_hub_screen")
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Bento Header Card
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
                        text = "Biomedical Engineering Hub",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = BentoTextDark
                    )
                    Text(
                        text = "Protocol Automation, ΔP Calibration & Raw Packets",
                        fontSize = 11.5.sp,
                        color = BentoTextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(BentoSageContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Science, contentDescription = null, tint = BentoForestGreen, modifier = Modifier.size(20.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = BentoForestGreen,
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = BentoForestGreen,
                    height = 3.dp
                )
            }
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Protocols", fontSize = 11.5.sp, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium, color = if (selectedTab == 0) BentoDarkForest else BentoTextSecondary) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("ΔP Calibration", fontSize = 11.5.sp, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium, color = if (selectedTab == 1) BentoDarkForest else BentoTextSecondary) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Raw Telemetry", fontSize = 11.5.sp, fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Medium, color = if (selectedTab == 2) BentoDarkForest else BentoTextSecondary) })
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            0 -> {
                // Experiment Protocol Manager Tab
                Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState)) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = BentoSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Configure Scientific Trial", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = BentoDarkForest)
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = expId,
                                onValueChange = { expId = it },
                                label = { Text("Experiment ID") },
                                modifier = Modifier.fillMaxWidth().testTag("input_exp_id"),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BentoForestGreen,
                                    focusedLabelColor = BentoForestGreen,
                                    unfocusedBorderColor = BentoBorder
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = simResistance.toString(),
                                    onValueChange = { simResistance = it.toFloatOrNull() ?: 20f },
                                    label = { Text("Raw (cmH₂O/(L/s))") },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BentoForestGreen,
                                        focusedLabelColor = BentoForestGreen,
                                        unfocusedBorderColor = BentoBorder
                                    )
                                )
                                OutlinedTextField(
                                    value = simCompliance.toString(),
                                    onValueChange = { simCompliance = it.toFloatOrNull() ?: 0.05f },
                                    label = { Text("Compliance (L/cmH₂O)") },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BentoForestGreen,
                                        focusedLabelColor = BentoForestGreen,
                                        unfocusedBorderColor = BentoBorder
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text("Controller Algorithm:", fontSize = 12.sp, color = BentoTextSecondary, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { controllerChoice = ClosedLoopController.ControllerType.FIXED_RESISTANCE },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (controllerChoice == ClosedLoopController.ControllerType.FIXED_RESISTANCE) BentoAmberContainer else Color.Transparent,
                                        contentColor = BentoTextDark
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (controllerChoice == ClosedLoopController.ControllerType.FIXED_RESISTANCE) BentoAmberAccent else BentoBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Fixed", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { controllerChoice = ClosedLoopController.ControllerType.CLOSED_LOOP_PID },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (controllerChoice == ClosedLoopController.ControllerType.CLOSED_LOOP_PID) BentoSageContainer else Color.Transparent,
                                        contentColor = BentoDarkForest
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (controllerChoice == ClosedLoopController.ControllerType.CLOSED_LOOP_PID) BentoForestGreen else BentoBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("PID Loop", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { controllerChoice = ClosedLoopController.ControllerType.AI_PREDICTIVE },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (controllerChoice == ClosedLoopController.ControllerType.AI_PREDICTIVE) BentoSkyContainer else Color.Transparent,
                                        contentColor = BentoSkyText
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (controllerChoice == ClosedLoopController.ControllerType.AI_PREDICTIVE) BentoSkyAccent else BentoBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("AI Predict", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    onSaveExperiment(
                                        ExperimentEntity(
                                            experimentId = expId,
                                            title = "Lung Simulator Trial - $expId",
                                            controllerType = controllerChoice.name,
                                            simulatorResistance = simResistance,
                                            simulatorCompliance = simCompliance,
                                            status = "COMPLETED"
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_save_protocol"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoDarkForest, contentColor = Color.White)
                            ) {
                                Text("Save & Run Protocol", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Saved Experiment Runs", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = BentoTextDark)
                    Spacer(modifier = Modifier.height(8.dp))

                    experiments.forEach { exp ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = BentoSurface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(exp.experimentId, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BentoDarkForest)
                                    Text("Controller: ${exp.controllerType} | Raw: ${exp.simulatorResistance}", fontSize = 11.sp, color = BentoTextSecondary)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(BentoSageContainer)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text("READY", fontSize = 10.sp, color = BentoDarkForest, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
            1 -> {
                // Flow Calibration Screen
                Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState)) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = BentoSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("ΔP vs Reference Flow Calibration", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = BentoDarkForest)
                            Text("Model: Q = Cd * A₂ * sqrt(2ΔP / (rho * (1 - (A₂/A₁)²)))", fontSize = 11.sp, color = BentoTextSecondary)

                            Spacer(modifier = Modifier.height(12.dp))

                            // Calibration Curve Canvas
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .background(Color(0xFF0C1914), RoundedCornerShape(14.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                                    val w = size.width
                                    val h = size.height

                                    // Calibration Curve Q vs ΔP
                                    val path = androidx.compose.ui.graphics.Path()
                                    path.moveTo(0f, h)
                                    for (i in 0..100) {
                                        val frac = i / 100f
                                        val x = frac * w
                                        val deltaP = frac * 4.0f
                                        val flow = kotlin.math.sqrt(deltaP) * 1.8f
                                        val y = h - (flow / 4.0f * h)
                                        path.lineTo(x, y)
                                    }

                                    drawPath(path, color = BentoForestGreen, style = Stroke(width = 2.5.dp.toPx()))

                                    // Measured reference points
                                    val pts = listOf(0.5f to 1.25f, 1.0f to 1.82f, 2.0f to 2.55f, 3.2f to 3.20f)
                                    pts.forEach { (dpVal, fVal) ->
                                        val px = (dpVal / 4.0f) * w
                                        val py = h - (fVal / 4.0f * h)
                                        drawCircle(color = BentoSkyAccent, radius = 4.dp.toPx(), center = Offset(px, py))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("R² Goodness: 0.988", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BentoForestGreen)
                                Text("Cd: 0.924", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BentoSkyAccent)
                                Text("RMSE: 0.08 L/s", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BentoTextDark)
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    onSaveCalibration(
                                        CalibrationEntity(
                                            version = "CALIB-v2.1",
                                            dischargeCoeffCd = 0.924f,
                                            rSquared = 0.988f,
                                            rmse = 0.08f,
                                            notes = "Laboratory reference pneumotach calibration"
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_save_calibration"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoDarkForest, contentColor = Color.White)
                            ) {
                                Text("Commit New Calibration Curve", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
            2 -> {
                // Raw Telemetry Packets Log
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Immutable Raw Packet Stream", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = BentoTextDark)
                        OutlinedButton(
                            onClick = { },
                            shape = RoundedCornerShape(100.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(14.dp), tint = BentoDarkForest)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export CSV", fontSize = 11.sp, color = BentoDarkForest, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(recentPackets.takeLast(30).reversed()) { pkt ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = BentoSurface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("T: ${String.format("%.2f", pkt.timestamp)}s", fontSize = 10.5.sp, color = BentoTextSecondary)
                                    Text("P: ${String.format("%.1f", pkt.pressure)}", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = BentoTextDark)
                                    Text("ΔP: ${String.format("%.2f", pkt.deltaP)}", fontSize = 10.5.sp, color = BentoForestGreen)
                                    Text("Q: ${String.format("%.2f", pkt.estimatedFlow)} L/s", fontSize = 10.5.sp, color = BentoSkyAccent)
                                    Text("V: ${pkt.valvePosition.toInt()}%", fontSize = 10.5.sp, color = BentoAmberAccent)
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(20.dp)) }
                    }
                }
            }
        }
    }
}
