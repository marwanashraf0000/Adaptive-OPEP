package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.SessionEntity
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
import com.example.ui.theme.BentoOliveMuted
import com.example.ui.theme.BentoOliveText
import com.example.ui.theme.BentoSageContainer
import com.example.ui.theme.BentoSkyAccent
import com.example.ui.theme.BentoSkyContainer
import com.example.ui.theme.BentoSkyText
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoTextDark
import com.example.ui.theme.BentoTextMuted
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary

@Composable
fun HomeDashboardScreen(
    lang: AppLanguage,
    isResearcherMode: Boolean,
    onModeChange: (Boolean) -> Unit,
    batteryLevel: Int,
    recentSessions: List<SessionEntity>,
    onStartSession: (isAdaptive: Boolean) -> Unit,
    onNavigateTo: (String) -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
            .testTag("home_dashboard_screen")
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Bento Header Bar (Device status & Mode Selector)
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(BentoForestGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AEROPIK ESP32-9A4F",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = BentoTextDark
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color.White.copy(alpha = 0.7f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.BatteryChargingFull,
                                contentDescription = "Battery",
                                tint = BentoForestGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$batteryLevel%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BentoDarkForest
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Mode Toggle Bar (User Mode vs Researcher Mode)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isResearcherMode,
                        onClick = { onModeChange(false) },
                        label = {
                            Text(
                                text = AppStrings.userMode(lang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chip_user_mode"),
                        shape = RoundedCornerShape(100.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BentoSageContainer,
                            selectedLabelColor = BentoDarkForest,
                            containerColor = Color.White.copy(alpha = 0.5f),
                            labelColor = BentoTextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if (!isResearcherMode) BentoForestGreen.copy(alpha = 0.3f) else BentoBorder,
                            selectedBorderColor = BentoForestGreen.copy(alpha = 0.5f),
                            enabled = true,
                            selected = !isResearcherMode
                        )
                    )

                    FilterChip(
                        selected = isResearcherMode,
                        onClick = { onModeChange(true) },
                        label = {
                            Text(
                                text = AppStrings.researcherMode(lang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chip_researcher_mode"),
                        shape = RoundedCornerShape(100.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BentoSkyContainer,
                            selectedLabelColor = BentoSkyText,
                            containerColor = Color.White.copy(alpha = 0.5f),
                            labelColor = BentoTextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if (isResearcherMode) BentoSkyAccent.copy(alpha = 0.3f) else BentoBorder,
                            selectedBorderColor = BentoSkyAccent.copy(alpha = 0.5f),
                            enabled = true,
                            selected = isResearcherMode
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // BENTO MAIN GRID SECTION
        // Hero Green Bento Card: Adaptive OPEP Session Launch & Target Status
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSageContainer),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoForestGreen.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.45f))
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Air,
                            contentDescription = null,
                            tint = BentoDarkForest,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color.White.copy(alpha = 0.35f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "TARGET ADHERENCE 95%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BentoDarkForest
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (lang == AppLanguage.ENGLISH) "Adaptive OPEP Flow" else "التحكم التكيفي في الزفير",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoForestGreen,
                    letterSpacing = 1.sp
                )

                Text(
                    text = "15.4 cmH₂O",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    color = BentoDarkForest,
                    letterSpacing = (-1).sp
                )

                Text(
                    text = if (lang == AppLanguage.ENGLISH)
                        "Closed-loop PID valve response maintains target 10-20 cmH₂O"
                    else "تحكم مغلق مستمر للحفاظ على نطاق الضغط 10-20 سم ماء",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = BentoDarkForest.copy(alpha = 0.85f),
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Bento progress indicator
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color.Black.copy(alpha = 0.08f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.95f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(BentoForestGreen)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onStartSession(true) },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("btn_start_adaptive_session"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BentoForestGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (lang == AppLanguage.ENGLISH) "Adaptive OPEP" else "بدء متكيف",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    OutlinedButton(
                        onClick = { onStartSession(false) },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("btn_start_fixed_session"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BentoDarkForest),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, BentoForestGreen)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.ENGLISH) "Fixed Baseline" else "مقاومة ثابتة",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bento 3-Tile Telemetry Row (Coral, Sky Blue, Lavender)
        Text(
            text = if (lang == AppLanguage.ENGLISH) "REAL-TIME TELEMETRY TILES" else "بيانات القياس الحالية",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = BentoTextMuted,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Bento Coral Tile (Pressure)
            BentoSmallTile(
                containerColor = BentoCoralContainer,
                accentColor = BentoCoralAccent,
                textColor = BentoCoralText,
                icon = Icons.Default.Speed,
                value = "15.4",
                unit = "cmH₂O",
                label = AppStrings.expiratoryPressure(lang),
                modifier = Modifier.weight(1f)
            )

            // Bento Sky Blue Tile (Estimated Flow)
            BentoSmallTile(
                containerColor = BentoSkyContainer,
                accentColor = BentoSkyAccent,
                textColor = BentoSkyText,
                icon = Icons.Default.Air,
                value = "2.35",
                unit = "L/s",
                label = AppStrings.estimatedFlow(lang),
                modifier = Modifier.weight(1f)
            )

            // Bento Lavender Tile (Oscillations)
            BentoSmallTile(
                containerColor = BentoLavenderContainer,
                accentColor = BentoLavenderAccent,
                textColor = BentoLavenderText,
                icon = Icons.Default.Waves,
                value = "14.6",
                unit = "Hz",
                label = AppStrings.oscillationFrequency(lang),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bento Wide Olive Tile: Weekly Active Streak & Protocol Waveform
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BentoOliveContainer),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "WEEKLY OPEP PROTOCOL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoOliveText,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = if (lang == AppLanguage.ENGLISH) "Consistent 7-Day Dynamic Flow" else "الالتزام الأسبوعي المستمر",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BentoTextDark
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(BentoForestGreen)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ACTIVE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bento Visualizer Bar Columns
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    val heights = listOf(0.6f, 0.85f, 0.4f, 0.75f, 1.0f, 0.65f, 0.5f)
                    val activeDays = listOf(true, true, false, true, true, false, false)

                    heights.forEachIndexed { idx, frac ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(fraction = frac)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (activeDays[idx]) BentoForestGreen else BentoOliveMuted.copy(alpha = 0.5f)
                                )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bento Amber Feature Card: RMT Breathing Metronome Quick Trigger
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateTo("rmt") },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BentoAmberContainer),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoAmberAccent.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(BentoAmberAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(BentoAmberAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FitnessCenter,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = if (lang == AppLanguage.ENGLISH) "Respiratory Muscle Training" else "تدريب عضلات الزفير",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = BentoAmberText
                        )
                        Text(
                            text = "Diaphragmatic & Pursed-Lip Pacer Ready",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = BentoAmberAccent
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = BentoAmberAccent
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bento Navigation Tiles (Modules)
        Text(
            text = if (lang == AppLanguage.ENGLISH) "PLATFORM MODULE TILES" else "أقسام المنصة",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = BentoTextMuted,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BentoModuleNavCard(
                title = if (lang == AppLanguage.ENGLISH) "Breath Analysis" else "تحليل الأنفاس",
                desc = "Waveform & Peak Metrics",
                icon = Icons.Default.Analytics,
                containerColor = BentoSurface,
                onClick = { onNavigateTo("breaths") },
                modifier = Modifier.weight(1f)
            )

            BentoModuleNavCard(
                title = if (lang == AppLanguage.ENGLISH) "3D CAD Model" else "المجسم الهندسي",
                desc = "Venturi Throat & Tolerances",
                icon = Icons.Default.ViewInAr,
                containerColor = BentoSurface,
                onClick = { onNavigateTo("cad") },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BentoModuleNavCard(
                title = if (lang == AppLanguage.ENGLISH) "Fixed vs Adaptive" else "مقارنة ثبات الضغط",
                desc = "Condition A vs B Stats",
                icon = Icons.Default.Science,
                containerColor = BentoSurface,
                onClick = { onNavigateTo("comparison") },
                modifier = Modifier.weight(1f)
            )

            BentoModuleNavCard(
                title = if (lang == AppLanguage.ENGLISH) "Adherence History" else "سجل الالتزام",
                desc = "7-Day Longitudinal Log",
                icon = Icons.Default.CalendarMonth,
                containerColor = BentoSurface,
                onClick = { onNavigateTo("analytics") },
                modifier = Modifier.weight(1f)
            )
        }

        if (isResearcherMode) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BentoModuleNavCard(
                    title = if (lang == AppLanguage.ENGLISH) "Flow Calibration" else "معايرة تدفق ΔP",
                    desc = "Discharge Coeff Cd Curve",
                    icon = Icons.Default.Build,
                    containerColor = BentoSkyContainer.copy(alpha = 0.5f),
                    onClick = { onNavigateTo("calibration") },
                    modifier = Modifier.weight(1f)
                )

                BentoModuleNavCard(
                    title = if (lang == AppLanguage.ENGLISH) "AI & ML Model" else "الذكاء الاصطناعي",
                    desc = "Predicted vs Measured",
                    icon = Icons.Default.Speed,
                    containerColor = BentoLavenderContainer.copy(alpha = 0.5f),
                    onClick = { onNavigateTo("ml") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun BentoSmallTile(
    containerColor: Color,
    accentColor: Color,
    textColor: Color,
    icon: ImageVector,
    value: String,
    unit: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.5f))
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                lineHeight = 22.sp
            )

            Text(
                text = unit,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )

            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = textColor.copy(alpha = 0.8f),
                maxLines = 1
            )
        }
    }
}

@Composable
fun BentoModuleNavCard(
    title: String,
    desc: String,
    icon: ImageVector,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.7f))
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BentoForestGreen,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = BentoTextDark
            )
            Text(
                text = desc,
                fontSize = 11.sp,
                color = BentoTextSecondary,
                lineHeight = 15.sp
            )
        }
    }
}
