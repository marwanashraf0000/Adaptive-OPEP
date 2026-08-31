package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
import kotlinx.coroutines.delay

@Composable
fun RmtTrainingScreen(
    lang: AppLanguage,
    onSaveRmtSession: (exerciseType: String, durationSec: Int, cycles: Int, rpe: Int) -> Unit
) {
    var selectedExercise by remember { mutableStateOf("DIAPHRAGMATIC") }
    var isPacerRunning by remember { mutableStateOf(false) }
    var currentCycle by remember { mutableIntStateOf(0) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var currentPhase by remember { mutableStateOf("IN_HALE") }
    var phaseTimer by remember { mutableIntStateOf(4) }
    var selectedRpe by remember { mutableIntStateOf(3) }

    val scrollState = rememberScrollState()

    // Breathing Pacer Clock Coroutine
    LaunchedEffect(isPacerRunning, currentPhase, phaseTimer) {
        if (isPacerRunning) {
            delay(1000L)
            elapsedSeconds++
            if (phaseTimer > 1) {
                phaseTimer--
            } else {
                when (currentPhase) {
                    "IN_HALE" -> {
                        currentPhase = "HOLD"
                        phaseTimer = 2
                    }
                    "HOLD" -> {
                        currentPhase = "EX_HALE"
                        phaseTimer = 6
                    }
                    "EX_HALE" -> {
                        currentPhase = "REST"
                        phaseTimer = 2
                        currentCycle++
                    }
                    "REST" -> {
                        currentPhase = "IN_HALE"
                        phaseTimer = 4
                    }
                }
            }
        }
    }

    val pacerScale = when (currentPhase) {
        "IN_HALE" -> 1.0f - (phaseTimer.toFloat() / 4f) * 0.4f
        "HOLD" -> 1.0f
        "EX_HALE" -> 0.6f + (phaseTimer.toFloat() / 6f) * 0.4f
        else -> 0.6f
    }

    val phaseLabel = when (currentPhase) {
        "IN_HALE" -> if (lang == AppLanguage.ENGLISH) "IN-HALE (Diaphragm Down)" else "شهيق عميق (تمدد الحجاب الحاجز)"
        "HOLD" -> if (lang == AppLanguage.ENGLISH) "HOLD" else "حبس النفس"
        "EX_HALE" -> if (lang == AppLanguage.ENGLISH) "EX-HALE into AEROPIK (OPEP)" else "زفير مع ذبذبة الجهاز"
        else -> if (lang == AppLanguage.ENGLISH) "REST" else "استراحة"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
            .testTag("rmt_training_screen")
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
                        text = AppStrings.respiratoryMuscleTraining(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = BentoTextDark
                    )
                    Text(
                        text = "Guided Diaphragmatic & Airway Clearance",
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
                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = BentoForestGreen, modifier = Modifier.size(20.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Exercise Selection Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedExercise == "DIAPHRAGMATIC",
                onClick = { selectedExercise = "DIAPHRAGMATIC" },
                label = { Text("Diaphragmatic", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                shape = RoundedCornerShape(100.dp),
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BentoDarkForest,
                    selectedLabelColor = Color.White,
                    containerColor = BentoSurface,
                    labelColor = BentoTextDark
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedExercise == "DIAPHRAGMATIC",
                    borderColor = BentoBorder
                )
            )

            FilterChip(
                selected = selectedExercise == "PURSED_LIP",
                onClick = { selectedExercise = "PURSED_LIP" },
                label = { Text("Pursed-Lip", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                shape = RoundedCornerShape(100.dp),
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BentoDarkForest,
                    selectedLabelColor = Color.White,
                    containerColor = BentoSurface,
                    labelColor = BentoTextDark
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedExercise == "PURSED_LIP",
                    borderColor = BentoBorder
                )
            )

            FilterChip(
                selected = selectedExercise == "PACED_OPEP",
                onClick = { selectedExercise = "PACED_OPEP" },
                label = { Text("Paced OPEP", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                shape = RoundedCornerShape(100.dp),
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BentoDarkForest,
                    selectedLabelColor = Color.White,
                    containerColor = BentoSurface,
                    labelColor = BentoTextDark
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedExercise == "PACED_OPEP",
                    borderColor = BentoBorder
                )
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Visual Metronome Pacer Bento Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(
                            when (currentPhase) {
                                "EX_HALE" -> BentoSageContainer
                                "IN_HALE" -> BentoSkyContainer
                                else -> BentoOliveContainer
                            }
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = phaseLabel,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = when (currentPhase) {
                            "EX_HALE" -> BentoDarkForest
                            "IN_HALE" -> BentoSkyText
                            else -> BentoOliveText
                        },
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    when (currentPhase) {
                                        "EX_HALE" -> BentoForestGreen.copy(alpha = 0.25f * pacerScale)
                                        "IN_HALE" -> BentoSkyAccent.copy(alpha = 0.25f * pacerScale)
                                        else -> BentoLavenderAccent.copy(alpha = 0.2f)
                                    },
                                    Color.Transparent
                                )
                            )
                        )
                        .border(
                            (3 * pacerScale).dp,
                            when (currentPhase) {
                                "EX_HALE" -> BentoForestGreen
                                "IN_HALE" -> BentoSkyAccent
                                else -> BentoBorder
                            },
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$phaseTimer",
                            fontSize = 46.sp,
                            fontWeight = FontWeight.Black,
                            color = BentoTextDark
                        )
                        Text(
                            text = "Seconds",
                            fontSize = 11.sp,
                            color = BentoTextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Text("Completed Cycles: $currentCycle", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BentoForestGreen)
                    Text("Elapsed: ${elapsedSeconds / 60}m ${elapsedSeconds % 60}s", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BentoSkyAccent)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { isPacerRunning = !isPacerRunning },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_toggle_pacer"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPacerRunning) BentoAmberAccent else BentoDarkForest,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(if (isPacerRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPacerRunning) "Pause Pacer" else "Start Exercise", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            isPacerRunning = false
                            onSaveRmtSession(selectedExercise, elapsedSeconds, currentCycle, selectedRpe)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_finish_rmt"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BentoSageContainer,
                            contentColor = BentoDarkForest
                        )
                    ) {
                        Text("Finish & Log", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Self-Reported Borg Dyspnea / RPE Scale Rating (1-10)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Self-Reported Difficulty (Borg RPE)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = BentoTextDark
                    )
                    Text(
                        text = "RPE: $selectedRpe / 10",
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = BentoForestGreen
                    )
                }

                Slider(
                    value = selectedRpe.toFloat(),
                    onValueChange = { selectedRpe = it.toInt() },
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = BentoForestGreen,
                        activeTrackColor = BentoForestGreen,
                        inactiveTrackColor = BentoBorder
                    ),
                    modifier = Modifier.testTag("slider_borg_rpe")
                )

                Text(
                    text = when (selectedRpe) {
                        in 1..2 -> "1-2: Very Easy (Restful)"
                        in 3..4 -> "3-4: Moderate (Comfortable training zone)"
                        in 5..6 -> "5-6: Somewhat Hard"
                        in 7..8 -> "7-8: Hard (Heavy expiratory effort)"
                        else -> "9-10: Maximum Exertion"
                    },
                    fontSize = 11.5.sp,
                    color = BentoTextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Medical Educational Diagram & Anatomy Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.School, contentDescription = null, tint = BentoDarkForest, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Respiratory Mechanics & Diaphragm Training",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = BentoTextDark
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.respiratory_training_1788197865441),
                        contentDescription = "Respiratory Training Anatomy",
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "The lungs are passive elastic structures without skeletal muscle fibers. Diaphragmatic inspiration pulls down the thoracic floor, while positive expiratory pressure (OPEP) recruits abdominal and intercostal muscle tone and prevents dynamic airway collapse during exhalation.",
                    fontSize = 11.5.sp,
                    color = BentoTextSecondary,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
