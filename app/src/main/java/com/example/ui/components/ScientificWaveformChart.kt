package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoForestGreen
import com.example.ui.theme.BentoSageContainer
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoTextDark
import com.example.ui.theme.BentoTextMuted
import com.example.ui.theme.BentoTextSecondary

@Composable
fun ScientificWaveformChart(
    title: String,
    points: List<Float>,
    unit: String,
    lineColor: Color = BentoForestGreen,
    minY: Float = 0f,
    maxY: Float = 30f,
    targetMin: Float? = null,
    targetMax: Float? = null,
    currentValue: Float? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("scientific_chart_${title.replace(" ", "_").lowercase()}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = BentoSurface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = BentoTextDark
                )
                if (currentValue != null) {
                    Text(
                        text = String.format("%.2f %s", currentValue, unit),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = lineColor
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .padding(top = 8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val rangeY = (maxY - minY).coerceAtLeast(1f)

                    // Draw grid lines
                    val gridLines = 4
                    for (i in 0..gridLines) {
                        val yPos = height - (i.toFloat() / gridLines) * height

                        drawLine(
                            color = BentoBorder,
                            start = Offset(0f, yPos),
                            end = Offset(width, yPos),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )
                    }

                    // Target band shading if applicable
                    if (targetMin != null && targetMax != null) {
                        val targetTop = height - ((targetMax - minY) / rangeY * height)
                        val targetBottom = height - ((targetMin - minY) / rangeY * height)
                        val bandHeight = targetBottom - targetTop

                        drawRect(
                            color = BentoSageContainer.copy(alpha = 0.45f),
                            topLeft = Offset(0f, targetTop),
                            size = Size(width, bandHeight)
                        )
                    }

                    if (points.size >= 2) {
                        val path = Path()
                        val fillPath = Path()

                        val stepX = width / (points.size - 1).toFloat()

                        points.forEachIndexed { index, value ->
                            val clamped = value.coerceIn(minY, maxY)
                            val normalizedY = (clamped - minY) / rangeY
                            val x = index * stepX
                            val y = height - (normalizedY * height)

                            if (index == 0) {
                                path.moveTo(x, y)
                                fillPath.moveTo(x, height)
                                fillPath.lineTo(x, y)
                            } else {
                                path.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                        }

                        fillPath.lineTo(width, height)
                        fillPath.close()

                        // Gradient fill underneath curve
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    lineColor.copy(alpha = 0.25f),
                                    lineColor.copy(alpha = 0.0f)
                                )
                            )
                        )

                        // Main signal trace line
                        drawPath(
                            path = path,
                            color = lineColor,
                            style = Stroke(
                                width = 2.5.dp.toPx(),
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        )
                    }
                }
            }

            // Legend labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${minY.toInt()} $unit",
                    style = MaterialTheme.typography.labelSmall,
                    color = BentoTextSecondary
                )
                Text(
                    text = "Time (Real-time Stream)",
                    style = MaterialTheme.typography.labelSmall,
                    color = BentoTextMuted
                )
                Text(
                    text = "${maxY.toInt()} $unit",
                    style = MaterialTheme.typography.labelSmall,
                    color = BentoTextSecondary
                )
            }
        }
    }
}
