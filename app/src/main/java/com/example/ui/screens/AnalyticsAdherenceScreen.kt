package com.example.ui.screens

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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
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
import com.example.ui.components.ScientificWaveformChart
import com.example.ui.localization.AppLanguage
import com.example.ui.theme.BentoAmberAccent
import com.example.ui.theme.BentoAmberContainer
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCoralAccent
import com.example.ui.theme.BentoCoralContainer
import com.example.ui.theme.BentoDarkForest
import com.example.ui.theme.BentoForestGreen
import com.example.ui.theme.BentoLavenderAccent
import com.example.ui.theme.BentoLavenderContainer
import com.example.ui.theme.BentoOliveContainer
import com.example.ui.theme.BentoSageContainer
import com.example.ui.theme.BentoSkyAccent
import com.example.ui.theme.BentoSkyContainer
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoTextDark
import com.example.ui.theme.BentoTextMuted
import com.example.ui.theme.BentoTextSecondary

@Composable
fun AnalyticsAdherenceScreen(
    lang: AppLanguage
) {
    val scrollState = rememberScrollState()
    var selectedTab by remember { mutableIntStateOf(0) }

    // Demo longitudinal trends
    val pressureStabilityTrend = listOf(2.8f, 2.4f, 2.1f, 1.8f, 1.4f, 1.2f, 1.1f)
    val flowConsistencyTrend = listOf(1.8f, 2.0f, 2.1f, 2.3f, 2.35f, 2.4f, 2.42f)
    val adherencePercentTrend = listOf(70f, 85f, 90f, 88f, 95f, 100f, 96f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
            .testTag("analytics_adherence_screen")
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
                        text = if (lang == AppLanguage.ENGLISH) "Longitudinal Trends & Adherence" else "التحليلات الزمنية والالتزام",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = BentoTextDark
                    )
                    Text(
                        text = "Weekly Protocol Tracking & Consistency Metrics",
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
                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = BentoForestGreen, modifier = Modifier.size(20.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Adherence Weekly Heatmap
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "7-Day Protocol Completion",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = BentoTextDark
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(BentoSageContainer)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "92% Adherent",
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = BentoDarkForest
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    val completions = listOf(true, true, true, false, true, true, true)

                    days.forEachIndexed { index, day ->
                        val done = completions[index]
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(day, fontSize = 11.sp, color = BentoTextSecondary, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (done) BentoSageContainer else BentoOliveContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                if (done) {
                                    Text("✓", color = BentoDarkForest, fontWeight = FontWeight.Black, fontSize = 15.sp)
                                } else {
                                    Text("—", color = BentoTextMuted, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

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
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Pressure Stability", fontSize = 11.sp, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium, color = if (selectedTab == 0) BentoDarkForest else BentoTextSecondary) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Flow Capacity", fontSize = 11.sp, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium, color = if (selectedTab == 1) BentoDarkForest else BentoTextSecondary) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Adherence Trend", fontSize = 11.sp, fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Medium, color = if (selectedTab == 2) BentoDarkForest else BentoTextSecondary) })
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            0 -> {
                ScientificWaveformChart(
                    title = "Pressure Error Reduction Over Time (Days)",
                    points = pressureStabilityTrend,
                    unit = "cmH₂O",
                    lineColor = BentoForestGreen,
                    minY = 0f,
                    maxY = 4f,
                    currentValue = 1.1f
                )
            }
            1 -> {
                ScientificWaveformChart(
                    title = "Mean Expiratory Flow Capacity (Days)",
                    points = flowConsistencyTrend,
                    unit = "L/s",
                    lineColor = BentoSkyAccent,
                    minY = 1f,
                    maxY = 3.5f,
                    currentValue = 2.42f
                )
            }
            2 -> {
                ScientificWaveformChart(
                    title = "Protocol Adherence Rate (% Sessions)",
                    points = adherencePercentTrend,
                    unit = "%",
                    lineColor = BentoLavenderAccent,
                    minY = 50f,
                    maxY = 100f,
                    currentValue = 96f
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Longitudinal Descriptive Stats Summary
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Longitudinal Performance Summary", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = BentoDarkForest)
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total OPEP Sessions: 14", fontSize = 12.sp, color = BentoTextDark, fontWeight = FontWeight.SemiBold)
                    Text("RMT Muscle Sessions: 8", fontSize = 12.sp, color = BentoTextDark, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Mean Pressure Error: 1.2 cmH₂O", fontSize = 12.sp, color = BentoForestGreen, fontWeight = FontWeight.Bold)
                    Text("Oscillation Stability: 91%", fontSize = 12.sp, color = BentoSkyAccent, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
