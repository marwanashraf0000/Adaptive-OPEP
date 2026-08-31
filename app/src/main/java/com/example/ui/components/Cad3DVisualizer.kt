package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun Cad3DVisualizer(
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    // Parametric geometry sliders
    var diameterY by remember { mutableFloatStateOf(22.0f) }
    var diameterX by remember { mutableFloatStateOf(12.0f) }
    var deviceLength by remember { mutableFloatStateOf(120.0f) }
    var valveAperturePercent by remember { mutableFloatStateOf(50.0f) }

    val areaY = (PI * (diameterY / 2.0) * (diameterY / 2.0)).toFloat()
    val areaX = (PI * (diameterX / 2.0) * (diameterX / 2.0)).toFloat()
    val areaRatio = areaY / areaX

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cad_3d_visualizer_container"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = BentoSurface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BentoSageContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ViewInAr,
                            contentDescription = "CAD Visualizer",
                            tint = BentoForestGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (lang == AppLanguage.ENGLISH) "3D CAD & Flow Geometry" else "المجسم الهندسي وتدفق الهواء",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = BentoTextDark
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(BentoSageContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "FDM / PETG",
                        color = BentoDarkForest,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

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
                },
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Cutaway Render", fontSize = 11.5.sp, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium, color = if (selectedTab == 0) BentoDarkForest else BentoTextSecondary) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Exploded CAD", fontSize = 11.5.sp, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium, color = if (selectedTab == 1) BentoDarkForest else BentoTextSecondary) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Interactive Schematics", fontSize = 11.5.sp, fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Medium, color = if (selectedTab == 2) BentoDarkForest else BentoTextSecondary) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Parametric Tuning", fontSize = 11.5.sp, fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Medium, color = if (selectedTab == 3) BentoDarkForest else BentoTextSecondary) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (selectedTab) {
                0 -> {
                    // Cutaway 3D CAD Render view
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(1.dp, BentoBorder, RoundedCornerShape(18.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.cad_cutaway_render_1788197837968),
                                contentDescription = "3D CAD Cutaway Render",
                                modifier = Modifier.fillMaxWidth(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .background(BentoDarkForest.copy(alpha = 0.85f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Cross-Section View: Airway, P1/P2 Taps, OPEP Rocker, Servo Valve",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        CadCalloutList(lang = lang)
                    }
                }
                1 -> {
                    // Exploded Assembly Technical CAD View
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(1.dp, BentoBorder, RoundedCornerShape(18.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.cad_exploded_view_1788197851356),
                                contentDescription = "Technical CAD Exploded Assembly",
                                modifier = Modifier.fillMaxWidth(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .background(BentoDarkForest.copy(alpha = 0.85f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Exploded View: 10 Removable Modular Subassemblies & Silicone Gaskets",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        ModulesList(lang = lang)
                    }
                }
                2 -> {
                    // Interactive Canvas Schematic with Streamlines
                    InteractiveCadSchematic(
                        diameterY = diameterY,
                        diameterX = diameterX,
                        valvePos = valveAperturePercent,
                        lang = lang
                    )
                }
                3 -> {
                    // Parametric Dimension Control
                    ParametricControlPanel(
                        diameterY = diameterY,
                        diameterX = diameterX,
                        deviceLength = deviceLength,
                        valvePos = valveAperturePercent,
                        areaY = areaY,
                        areaX = areaX,
                        areaRatio = areaRatio,
                        onDiameterYChange = { diameterY = it },
                        onDiameterXChange = { diameterX = it },
                        onDeviceLengthChange = { deviceLength = it },
                        onValvePosChange = { valveAperturePercent = it },
                        lang = lang
                    )
                }
            }
        }
    }
}

@Composable
fun InteractiveCadSchematic(
    diameterY: Float,
    diameterX: Float,
    valvePos: Float,
    lang: AppLanguage
) {
    val infiniteTransition = rememberInfiniteTransition(label = "airflow_flow")
    val flowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "streamline_phase"
    )

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(Color(0xFF0C1914), RoundedCornerShape(18.dp))
                .border(1.dp, BentoBorder, RoundedCornerShape(18.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                val w = size.width
                val h = size.height
                val midY = h / 2f

                // Outer Shell Profile
                val topPath = Path().apply {
                    moveTo(10f, midY - 35f)
                    lineTo(w * 0.18f, midY - 35f)
                    lineTo(w * 0.32f, midY - 38f)
                    lineTo(w * 0.45f, midY - 18f)
                    lineTo(w * 0.58f, midY - 36f)
                    lineTo(w * 0.78f, midY - 36f)
                    lineTo(w - 10f, midY - 32f)
                }

                val bottomPath = Path().apply {
                    moveTo(10f, midY + 35f)
                    lineTo(w * 0.18f, midY + 35f)
                    lineTo(w * 0.32f, midY + 38f)
                    lineTo(w * 0.45f, midY + 18f)
                    lineTo(w * 0.58f, midY + 36f)
                    lineTo(w * 0.78f, midY + 36f)
                    lineTo(w - 10f, midY + 32f)
                }

                // Draw walls
                drawPath(topPath, color = BentoSageContainer, style = Stroke(width = 3.dp.toPx()))
                drawPath(bottomPath, color = BentoSageContainer, style = Stroke(width = 3.dp.toPx()))

                // Sensor Tap P1
                val p1X = w * 0.28f
                drawLine(
                    color = BentoSkyAccent,
                    start = Offset(p1X, midY - 37f),
                    end = Offset(p1X, midY - 65f),
                    strokeWidth = 3.dp.toPx()
                )
                drawCircle(color = BentoSkyAccent, radius = 5.dp.toPx(), center = Offset(p1X, midY - 65f))

                // Sensor Tap P2
                val p2X = w * 0.45f
                drawLine(
                    color = BentoSkyAccent,
                    start = Offset(p2X, midY - 18f),
                    end = Offset(p2X, midY - 65f),
                    strokeWidth = 3.dp.toPx()
                )
                drawCircle(color = BentoSkyAccent, radius = 5.dp.toPx(), center = Offset(p2X, midY - 65f))

                // Differential Pressure ΔP connector bridge
                drawLine(
                    color = BentoForestGreen,
                    start = Offset(p1X, midY - 65f),
                    end = Offset(p2X, midY - 65f),
                    strokeWidth = 2.dp.toPx()
                )

                // Main Pressure Port
                val pMainX = w * 0.65f
                drawLine(
                    color = BentoAmberAccent,
                    start = Offset(pMainX, midY - 36f),
                    end = Offset(pMainX, midY - 60f),
                    strokeWidth = 3.dp.toPx()
                )

                // OPEP Rocking Oscillation Element
                val opepX = w * 0.62f
                val rockAngle = sin(flowPhase * 2 * PI).toFloat() * 12f
                drawRoundRect(
                    color = BentoCoralAccent,
                    topLeft = Offset(opepX - 8f, midY - 22f + rockAngle),
                    size = Size(16f, 44f),
                    cornerRadius = CornerRadius(4f, 4f)
                )

                // Adaptive Rotary Valve Aperture
                val valveX = w * 0.78f
                val restriction = (valvePos / 100f) * 26f
                drawRoundRect(
                    color = BentoSageContainer,
                    topLeft = Offset(valveX - 4f, midY - 36f),
                    size = Size(8f, restriction),
                    cornerRadius = CornerRadius(2f, 2f)
                )
                drawRoundRect(
                    color = BentoSageContainer,
                    topLeft = Offset(valveX - 4f, midY + 36f - restriction),
                    size = Size(8f, restriction),
                    cornerRadius = CornerRadius(2f, 2f)
                )

                // Isolated Electronics Enclosure (Top)
                drawRoundRect(
                    color = BentoDarkForest,
                    topLeft = Offset(w * 0.25f, 10f),
                    size = Size(w * 0.45f, 28f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 1.5.dp.toPx())
                )

                // Animated Streamline particles
                for (stream in 0..4) {
                    val streamY = midY - 18f + (stream * 9f)
                    val particleX = 20f + ((flowPhase + stream * 0.2f) % 1f) * (w - 40f)
                    drawCircle(
                        color = BentoSkyAccent.copy(alpha = 0.85f),
                        radius = 2.5.dp.toPx(),
                        center = Offset(particleX, streamY)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.7f))
                    .fillMaxWidth()
                    .padding(vertical = 4.dp, horizontal = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Text("1. Mouthpiece", fontSize = 10.sp, color = Color.White)
                    Text("2. Y-Section", fontSize = 10.sp, color = BentoSkyAccent)
                    Text("3. X-Throat", fontSize = 10.sp, color = BentoSkyAccent)
                    Text("4. OPEP Chamber", fontSize = 10.sp, color = BentoCoralAccent)
                    Text("5. Valve", fontSize = 10.sp, color = BentoSageContainer)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Physics Fluid Mechanics: P₁ (Wide Section Y) vs P₂ (Narrow Section X) generates differential pressure ΔP. Flow Q is calculated via continuity A₁V₁ = A₂V₂ & Bernoulli calibrated relation.",
            style = MaterialTheme.typography.bodySmall,
            color = BentoTextSecondary
        )
    }
}

@Composable
fun ParametricControlPanel(
    diameterY: Float,
    diameterX: Float,
    deviceLength: Float,
    valvePos: Float,
    areaY: Float,
    areaX: Float,
    areaRatio: Float,
    onDiameterYChange: (Float) -> Unit,
    onDiameterXChange: (Float) -> Unit,
    onDeviceLengthChange: (Float) -> Unit,
    onValvePosChange: (Float) -> Unit,
    lang: AppLanguage
) {
    Column {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSageContainer.copy(alpha = 0.5f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "CAD Parametric Geometry Calculator",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = BentoDarkForest
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Section Y (A₁): ${String.format("%.1f", areaY)} mm² (Ø ${diameterY.toInt()}mm)", fontSize = 12.sp, color = BentoTextDark)
                    Text("Section X (A₂): ${String.format("%.1f", areaX)} mm² (Ø ${diameterX.toInt()}mm)", fontSize = 12.sp, color = BentoTextDark)
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Area Ratio (A₁/A₂): ${String.format("%.2f", areaRatio)}", fontWeight = FontWeight.Bold, color = BentoForestGreen, fontSize = 13.sp)
                    Text("Nominal Wall: 2.8 mm", fontSize = 12.sp, color = BentoTextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Sliders
        ParametricSlider(
            label = "Wide Section Diameter Y (Ø mm)",
            value = diameterY,
            range = 18f..28f,
            unit = "mm",
            onValueChange = onDiameterYChange
        )

        ParametricSlider(
            label = "Narrow Section Diameter X (Ø mm)",
            value = diameterX,
            range = 8f..16f,
            unit = "mm",
            onValueChange = onDiameterXChange
        )

        ParametricSlider(
            label = "Total Housing Length",
            value = deviceLength,
            range = 100f..150f,
            unit = "mm",
            onValueChange = onDeviceLengthChange
        )

        ParametricSlider(
            label = "Adaptive Valve Aperture Restriction",
            value = valvePos,
            range = 0f..100f,
            unit = "%",
            onValueChange = onValvePosChange
        )
    }
}

@Composable
fun ParametricSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    unit: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 12.5.sp, color = BentoTextDark, fontWeight = FontWeight.Medium)
            Text("${String.format("%.1f", value)} $unit", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = BentoForestGreen)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = BentoForestGreen,
                activeTrackColor = BentoForestGreen,
                inactiveTrackColor = BentoBorder
            )
        )
    }
}

@Composable
fun CadCalloutList(lang: AppLanguage) {
    val items = listOf(
        "Module A: Removable standard 22mm mouthpiece with smooth internal taper",
        "Module B: Flow section Y (Ø22mm) with orthogonal P1 differential pressure tap",
        "Module C: Constriction section X (Ø12mm) with P2 tap for Venturi ΔP estimation",
        "Module D: OPEP Oscillation Chamber with interchangeable rocking mechanical flapper",
        "Module E: Main OPEP dynamic pressure sensing tap with silicone tubing guide",
        "Module F: Adaptive rotary resistance valve driven by micro-servo horn linkage",
        "Module I & J: Isolated upper enclosure separating ESP32 & battery from respiratory moisture"
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { item ->
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .padding(top = 5.dp)
                        .size(6.dp)
                        .background(BentoForestGreen, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item,
                    fontSize = 11.5.sp,
                    color = BentoTextDark,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun ModulesList(lang: AppLanguage) {
    val specs = listOf(
        "3D Printing Material" to "PETG (Rigid structural body, 100% infill for airtight walls)",
        "Gaskets & Seals" to "Flexible TPU / Silicone O-rings in recessed gland grooves",
        "Fasteners" to "M2.5 & M3 Stainless Steel socket cap screws with brass heat-set inserts",
        "Actuator Interface" to "Micro Servo bracket with 0-90° calibrated aperture rotation",
        "Airflow Path" to "Mouthpiece → Y → X → OPEP Rocker → Tap → Valve → 22mm Outlet"
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        specs.forEach { (title, desc) ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = BentoSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BentoDarkForest)
                    Text(desc, fontSize = 11.sp, color = BentoTextSecondary)
                }
            }
        }
    }
}
