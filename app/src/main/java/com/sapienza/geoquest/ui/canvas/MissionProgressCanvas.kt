
package com.sapienza.geoquest.ui.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

@Composable
fun MissionProgressCanvas(
    totalSteps: Int,
    completedSteps: Int
) {
    val safeTotal = totalSteps.coerceAtLeast(0)
    val safeCompleted = completedSteps.coerceIn(0, safeTotal)

    val currentStep = (safeCompleted + 1).coerceAtMost(safeTotal)

    val completedColor = Color(0xFF66E6A5)
    val currentColor = Color(0xFF4F7CFF)
    val pendingColor = Color.White.copy(alpha = 0.12f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier.size(180.dp)
        ) {
            if (safeTotal > 0) {
                val strokeWidth = 14f
                val diameter = size.minDimension - strokeWidth
                val topLeft = Offset(
                    (size.width - diameter) / 2f,
                    (size.height - diameter) / 2f
                )

                val segmentSweep = 360f / safeTotal
                val gap = minOf(5f, segmentSweep * 0.15f)

                for (index in 0 until safeTotal) {
                    val color = when {
                        index < safeCompleted -> completedColor
                        index == safeCompleted && safeCompleted < safeTotal -> currentColor
                        else -> pendingColor
                    }

                    drawArc(
                        color = color,
                        startAngle = -90f + index * segmentSweep + gap / 2f,
                        sweepAngle = segmentSweep - gap,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(
                            width = strokeWidth,
                            cap = StrokeCap.Round
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (safeTotal > 0 && safeCompleted == safeTotal) {
                "COMPLETED"
            } else {
                "STEP $currentStep / $safeTotal"
            },
            color = if (safeTotal > 0 && safeCompleted == safeTotal) {
                completedColor
            } else {
                Color.White
            },
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "$safeCompleted of $safeTotal steps completed",
            color = Color.White.copy(alpha = 0.65f),
            fontSize = 14.sp
        )
    }
}
