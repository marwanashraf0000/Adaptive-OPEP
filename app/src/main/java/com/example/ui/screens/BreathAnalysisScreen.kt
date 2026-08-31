package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.BreathRecordEntity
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
import kotlin.math.abs

@Composable
fun BreathAnalysisScreen(
    lang: AppLanguage,
    breaths: List<BreathRecordEntity>,
    targetPressure: Float = 15f
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var expandedBreathId by remember { mutableStateOf<Long?>(null) }

    // First 5 vs Last 5 Breaths calculation
    val first5 = breaths.take(5)
    val last5 = if (breaths.size > 5) breaths.takeLast(5) else emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("breath_analysis_screen")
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
                        text = if (lang == AppLanguage.ENGLISH) "Breath-by-Breath Analytics" else "تحليل الأنفاس الفردية",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = BentoTextDark
                    )
                    Text(
                        text = "Total Logged: ${breaths.size} Exhalations",
                        fontSize = 12.sp,
                        color = BentoForestGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(BentoSageContainer)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Target: ${targetPressure.toInt()} cmH₂O",
                        color = BentoDarkForest,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bento Tab Row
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
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Breath Cards", fontSize = 12.sp, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium, color = if (selectedTab == 0) BentoDarkForest else BentoTextSecondary) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Performance Change (1st 5 vs Last 5)", fontSize = 12.sp, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium, color = if (selectedTab == 1) BentoDarkForest else BentoTextSecondary) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedTab == 0) {
            if (breaths.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No exhalations recorded yet. Start a live session to analyze breaths.",
                        color = BentoTextSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(breaths.reversed()) { breath ->
                        val isExpanded = expandedBreathId == breath.id
                        BreathCardItem(
                            breath = breath,
                            targetPressure = targetPressure,
                            isExpanded = isExpanded,
                            onToggle = {
                                expandedBreathId = if (isExpanded) null else breath.id
                            },
                            lang = lang
                        )
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        } else {
            // First 5 vs Last 5 Breaths Comparison Screen
            PerformanceChangeView(
                first5 = first5,
                last5 = last5,
                lang = lang
            )
        }
    }
}

@Composable
fun BreathCardItem(
    breath: BreathRecordEntity,
    targetPressure: Float,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    lang: AppLanguage
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .testTag("breath_card_${breath.breathIndex}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = BentoSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(BentoSageContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#${breath.breathIndex}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = BentoDarkForest
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Breath #${breath.breathIndex} (${String.format("%.1f", breath.durationSeconds)}s)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = BentoTextDark
                        )
                        Text(
                            text = "P_mean: ${String.format("%.1f", breath.meanPressure)} cmH₂O | Flow_peak: ${String.format("%.2f", breath.peakFlow)} L/s",
                            fontSize = 11.5.sp,
                            color = BentoTextSecondary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val pErr = breath.pressureError
                    val isLowErr = pErr < 2.0f
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (isLowErr) BentoSageContainer else BentoCoralContainer)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Err: ${String.format("%.1f", pErr)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLowErr) BentoDarkForest else BentoCoralText
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = BentoTextSecondary
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(BentoBorder)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BreathDetailPill("Peak Pressure", "${String.format("%.1f", breath.peakPressure)} cmH₂O", BentoCoralAccent)
                        BreathDetailPill("Mean Flow", "${String.format("%.2f", breath.meanFlow)} L/s", BentoSkyAccent)
                        BreathDetailPill("Exp Volume", "${String.format("%.2f", breath.expiratoryVolume)} L", BentoForestGreen)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BreathDetailPill("Adapt Time", "${breath.adaptationTimeMs.toInt()} ms", BentoLavenderAccent)
                        BreathDetailPill("Overshoot", "${String.format("%.1f", breath.overshootPercent)}%", if (breath.overshootPercent < 15f) BentoForestGreen else BentoCoralAccent)
                        BreathDetailPill("Valve Mean", "${breath.valveResponsePercent.toInt()}%", BentoAmberAccent)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BreathDetailPill("Oscillation Freq", "${String.format("%.1f", breath.oscillationFrequency)} Hz", BentoSkyAccent)
                        BreathDetailPill("Oscillation Amp", "${String.format("%.2f", breath.oscillationAmplitude)} cmH₂O", BentoLavenderAccent)
                        BreathDetailPill("Stability Index", "${(breath.oscillationStability * 100).toInt()}%", BentoForestGreen)
                    }
                }
            }
        }
    }
}

@Composable
fun BreathDetailPill(title: String, value: String, color: Color) {
    Column {
        Text(title, fontSize = 10.sp, color = BentoTextSecondary)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun PerformanceChangeView(
    first5: List<BreathRecordEntity>,
    last5: List<BreathRecordEntity>,
    lang: AppLanguage
) {
    if (first5.isEmpty() || last5.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Requires at least 6 recorded breaths to compute performance change.",
                color = BentoTextSecondary,
                fontSize = 13.sp
            )
        }
        return
    }

    val f5MeanP = first5.map { it.meanPressure }.average().toFloat()
    val l5MeanP = last5.map { it.meanPressure }.average().toFloat()

    val f5MeanFlow = first5.map { it.meanFlow }.average().toFloat()
    val l5MeanFlow = last5.map { it.meanFlow }.average().toFloat()

    val f5MeanVol = first5.map { it.expiratoryVolume }.average().toFloat()
    val l5MeanVol = last5.map { it.expiratoryVolume }.average().toFloat()

    val f5MeanDur = first5.map { it.durationSeconds }.average().toFloat()
    val l5MeanDur = last5.map { it.durationSeconds }.average().toFloat()

    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = AppStrings.breathPerformanceChange(lang),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = BentoDarkForest
                )
                Text(
                    text = "Objective telemetry comparison of initial 5 exhalations vs final 5 exhalations without subjective fatigue presumption.",
                    fontSize = 11.5.sp,
                    color = BentoTextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                ChangeRow("Mean Expiratory Pressure", f5MeanP, l5MeanP, "cmH₂O")
                ChangeRow("Mean Expiratory Flow", f5MeanFlow, l5MeanFlow, "L/s")
                ChangeRow("Mean Expiratory Volume", f5MeanVol, l5MeanVol, "L")
                ChangeRow("Mean Expiratory Duration", f5MeanDur, l5MeanDur, "s")
            }
        }
    }
}

@Composable
fun ChangeRow(metric: String, v1: Float, v2: Float, unit: String) {
    val delta = v2 - v1
    val deltaPercent = if (v1 > 0) (delta / v1) * 100f else 0f

    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(metric, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = BentoTextDark)
            Text(
                text = "${if (delta >= 0) "+" else ""}${String.format("%.1f", deltaPercent)}%",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (abs(deltaPercent) < 10f) BentoForestGreen else BentoAmberAccent
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("First 5: ${String.format("%.2f", v1)} $unit", fontSize = 11.sp, color = BentoTextSecondary)
            Text("Last 5: ${String.format("%.2f", v2)} $unit", fontSize = 11.sp, color = BentoForestGreen, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .height(1.dp)
                .background(BentoBorder)
        )
    }
}
