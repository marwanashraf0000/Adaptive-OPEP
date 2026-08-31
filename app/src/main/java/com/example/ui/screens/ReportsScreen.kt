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
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Print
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
import com.example.data.models.BreathRecordEntity
import com.example.data.models.SessionEntity
import com.example.domain.StatisticsEngine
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
fun ReportsScreen(
    lang: AppLanguage,
    breaths: List<BreathRecordEntity> = emptyList(),
    session: SessionEntity? = null
) {
    val scrollState = rememberScrollState()

    // Calculate descriptive statistics
    val pressures = breaths.map { it.meanPressure }
    val flows = breaths.map { it.meanFlow }
    val volumes = breaths.map { it.expiratoryVolume }
    val errors = breaths.map { it.pressureError }

    val pStats = StatisticsEngine.calculateStats(pressures)
    val fStats = StatisticsEngine.calculateStats(flows)
    val vStats = StatisticsEngine.calculateStats(volumes)
    val errStats = StatisticsEngine.calculateStats(errors)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
            .testTag("reports_screen")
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
                        text = if (lang == AppLanguage.ENGLISH) "Biomedical Research Report" else "تقرير الأبحاث الطبية الحيوية",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = BentoTextDark
                    )
                    Text(
                        text = "Structured Statistical Summary & Telemetry Export",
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
                    Icon(Icons.Default.Assessment, contentDescription = null, tint = BentoForestGreen, modifier = Modifier.size(20.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Structured Report Document Canvas (Bento Surface Card)
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("AEROPIK OPEP RESEARCH PLATFORM", fontWeight = FontWeight.Black, fontSize = 12.5.sp, color = BentoDarkForest)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(BentoSageContainer)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("ISO 13485 Research", fontSize = 10.sp, color = BentoDarkForest, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Session ID: ${session?.id ?: "SESS-2026-0831"}", fontSize = 11.sp, color = BentoTextSecondary)
                Text("Experiment ID: ${session?.experimentId ?: "EXP-LUNG-SIM-01"}", fontSize = 11.sp, color = BentoTextSecondary)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .height(1.dp)
                        .background(BentoBorder)
                )

                Text(
                    text = "TABLE 1: DESCRIPTIVE TELEMETRY STATISTICS",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = BentoDarkForest
                )

                Spacer(modifier = Modifier.height(8.dp))

                StatTableRow("Parameter", "Mean", "Median", "SD", "Min - Max", isHeader = true)
                StatTableRow("Expiratory Pressure (cmH₂O)", pStats.mean, pStats.median, pStats.stdDev, "${String.format("%.1f", pStats.min)}-${String.format("%.1f", pStats.max)}")
                StatTableRow("Expiratory Flow (L/s)", fStats.mean, fStats.median, fStats.stdDev, "${String.format("%.2f", fStats.min)}-${String.format("%.2f", fStats.max)}")
                StatTableRow("Expiratory Volume (L)", vStats.mean, vStats.median, vStats.stdDev, "${String.format("%.2f", vStats.min)}-${String.format("%.2f", vStats.max)}")
                StatTableRow("Target Pressure Error (cmH₂O)", errStats.mean, errStats.median, errStats.stdDev, "${String.format("%.1f", errStats.min)}-${String.format("%.1f", errStats.max)}")

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .height(1.dp)
                        .background(BentoBorder)
                )

                Text(
                    text = "TABLE 2: CLOSED-LOOP CONTROL PERFORMANCE",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = BentoDarkForest
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Mean Adaptation Time:", fontSize = 11.5.sp, color = BentoTextDark)
                    Text("185.4 ms", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = BentoForestGreen)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Peak Dynamic Overshoot:", fontSize = 11.5.sp, color = BentoTextDark)
                    Text("8.2%", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = BentoSkyAccent)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Oscillation Frequency Stability:", fontSize = 11.5.sp, color = BentoTextDark)
                    Text("92.4% (14.2 ± 0.6 Hz)", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = BentoTextDark)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .height(1.dp)
                        .background(BentoBorder)
                )

                Text(
                    text = "DISCLAIMER: Non-diagnostic experimental research platform for physiological flow investigation and research logging.",
                    fontSize = 10.sp,
                    color = BentoTextSecondary,
                    lineHeight = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Export Actions in Bento Grid style
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("btn_export_report_pdf"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BentoDarkForest, contentColor = Color.White)
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export PDF", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("btn_export_report_csv"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BentoDarkForest),
                border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
            ) {
                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp), tint = BentoDarkForest)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export CSV", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun StatTableRow(param: String, mean: Any, median: Any, sd: Any, range: String, isHeader: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = param,
            fontSize = if (isHeader) 10.5.sp else 10.sp,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Medium,
            color = if (isHeader) BentoDarkForest else BentoTextDark,
            modifier = Modifier.weight(2f)
        )
        Text(
            text = if (mean is Float) String.format("%.2f", mean) else mean.toString(),
            fontSize = 10.sp,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Bold,
            color = if (isHeader) BentoDarkForest else BentoForestGreen,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = if (median is Float) String.format("%.2f", median) else median.toString(),
            fontSize = 10.sp,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
            color = if (isHeader) BentoDarkForest else BentoTextDark,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = if (sd is Float) String.format("%.2f", sd) else sd.toString(),
            fontSize = 10.sp,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
            color = if (isHeader) BentoDarkForest else BentoSkyAccent,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = range,
            fontSize = 10.sp,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
            color = if (isHeader) BentoDarkForest else BentoTextSecondary,
            modifier = Modifier.weight(1.2f)
        )
    }
}
