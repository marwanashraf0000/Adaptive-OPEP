package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.AppStrings
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCoralAccent
import com.example.ui.theme.BentoCoralContainer
import com.example.ui.theme.BentoCoralText
import com.example.ui.theme.BentoDarkForest
import com.example.ui.theme.BentoForestGreen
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TargetGaugeView(
    currentPressure: Float,
    targetMin: Float = 10f,
    targetMax: Float = 20f,
    maxGaugeRange: Float = 35f,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val animatedPressure by animateFloatAsState(
        targetValue = currentPressure.coerceIn(0f, maxGaugeRange),
        animationSpec = tween(durationMillis = 150),
        label = "pressure_gauge"
    )

    val targetStatus = when {
        currentPressure < targetMin -> TargetStatus.BELOW
        currentPressure > targetMax -> TargetStatus.ABOVE
        else -> TargetStatus.WITHIN
    }

    val (statusContainer, statusTextColor, statusText) = when (targetStatus) {
        TargetStatus.BELOW -> Triple(BentoSkyContainer, BentoSkyText, AppStrings.belowTarget(lang))
        TargetStatus.WITHIN -> Triple(BentoSageContainer, BentoDarkForest, AppStrings.withinTarget(lang))
        TargetStatus.ABOVE -> Triple(BentoCoralContainer, BentoCoralText, AppStrings.aboveTarget(lang))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("target_zone_gauge_card"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = BentoSurface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TARGET PRESSURE ZONE",
                    fontSize = 11.sp,
                    color = BentoTextMuted,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(statusContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("target_status_badge")
                ) {
                    Text(
                        text = statusText,
                        color = statusTextColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(220.dp, 130.dp)
                    .padding(top = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(200.dp, 200.dp)) {
                    val strokeWidth = 18.dp.toPx()
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                    // Arc goes from 140 degrees to 400 degrees (sweep = 260 deg)
                    val startAngle = 140f
                    val totalSweep = 260f

                    // Zone 1: Below Target (0 to targetMin)
                    val belowSweep = (targetMin / maxGaugeRange) * totalSweep
                    drawArc(
                        color = BentoSkyAccent.copy(alpha = 0.45f),
                        startAngle = startAngle,
                        sweepAngle = belowSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Zone 2: Target Range (targetMin to targetMax)
                    val withinSweep = ((targetMax - targetMin) / maxGaugeRange) * totalSweep
                    drawArc(
                        color = BentoForestGreen,
                        startAngle = startAngle + belowSweep,
                        sweepAngle = withinSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth)
                    )

                    // Zone 3: Above Target (targetMax to maxRange)
                    val aboveSweep = ((maxGaugeRange - targetMax) / maxGaugeRange) * totalSweep
                    drawArc(
                        color = BentoCoralAccent.copy(alpha = 0.7f),
                        startAngle = startAngle + belowSweep + withinSweep,
                        sweepAngle = aboveSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Draw Needle indicator
                    val currentFraction = (animatedPressure / maxGaugeRange).coerceIn(0f, 1f)
                    val needleAngleDeg = startAngle + (currentFraction * totalSweep)
                    val needleAngleRad = (needleAngleDeg * PI / 180.0).toFloat()

                    val centerX = size.width / 2f
                    val centerY = size.height / 2f
                    val needleLength = (size.width / 2f) - strokeWidth - 10.dp.toPx()

                    val needleEnd = Offset(
                        x = centerX + needleLength * cos(needleAngleRad),
                        y = centerY + needleLength * sin(needleAngleRad)
                    )

                    drawLine(
                        color = BentoDarkForest,
                        start = Offset(centerX, centerY),
                        end = needleEnd,
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    drawCircle(
                        color = BentoDarkForest,
                        radius = 6.dp.toPx(),
                        center = Offset(centerX, centerY)
                    )
                }

                Column(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = String.format("%.1f", animatedPressure),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = BentoTextDark
                    )
                    Text(
                        text = "cmH₂O",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextMuted
                    )
                }
            }

            // Target limits label
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "0 cmH₂O",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = BentoTextSecondary
                )
                Text(
                    text = "Protocol Target: ${targetMin.toInt()} - ${targetMax.toInt()} cmH₂O",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoForestGreen
                )
                Text(
                    text = "${maxGaugeRange.toInt()} cmH₂O",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = BentoTextSecondary
                )
            }
        }
    }
}

enum class TargetStatus {
    BELOW,
    WITHIN,
    ABOVE
}
