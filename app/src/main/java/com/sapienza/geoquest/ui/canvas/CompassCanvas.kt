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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CompassCanvas(
    currentAngle: Float,
    targetAngle: Float?,
    tolerance: Float = 15f
) {
    val normalizedCurrent =
        ((currentAngle % 360f) + 360f) % 360f

    val normalizedTarget =
        targetAngle?.let {
            ((it % 360f) + 360f) % 360f
        }

    val difference =
        if (normalizedTarget != null) {
            val raw =
                abs(normalizedCurrent - normalizedTarget)

            minOf(
                raw,
                360f - raw
            )
        } else {
            null
        }

    val aligned =
        difference != null &&
                difference <= tolerance

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Canvas(
            modifier = Modifier.size(260.dp)
        ) {

            val center =
                Offset(
                    size.width / 2f,
                    size.height / 2f
                )

            val radius =
                size.minDimension / 2f - 10f

            drawCircle(
                color = Color.White.copy(alpha = 0.15f),
                radius = radius,
                style = Stroke(8f)
            )

            drawCircle(
                color =
                    if (aligned)
                        Color(0xFF66E6A5)
                    else
                        Color.White.copy(alpha = 0.08f),
                radius = radius - 8f,
                style = Stroke(2f)
            )

            for (degree in 0 until 360 step 10) {

                val angle =
                    Math.toRadians(
                        (degree - 90).toDouble()
                    )

                val major =
                    degree % 30 == 0

                val innerRadius =
                    if (major) {
                        radius - 25f
                    } else {
                        radius - 16f
                    }

                val outerRadius =
                    radius - 5f

                val start =
                    Offset(
                        center.x +
                                cos(angle).toFloat() *
                                innerRadius,
                        center.y +
                                sin(angle).toFloat() *
                                innerRadius
                    )

                val end =
                    Offset(
                        center.x +
                                cos(angle).toFloat() *
                                outerRadius,
                        center.y +
                                sin(angle).toFloat() *
                                outerRadius
                    )

                drawLine(
                    color =
                        if (major)
                            Color.White.copy(alpha = 0.9f)
                        else
                            Color.White.copy(alpha = 0.35f),
                    start = start,
                    end = end,
                    strokeWidth =
                        if (major) 4f else 2f
                )
            }

            if (normalizedTarget != null) {

                rotate(
                    degrees = normalizedTarget,
                    pivot = center
                ) {

                    drawLine(
                        color = Color(0xFFFFB347),
                        start = Offset(
                            center.x,
                            center.y + 35f
                        ),
                        end = Offset(
                            center.x,
                            center.y - radius + 38f
                        ),
                        strokeWidth = 7f
                    )

                    drawCircle(
                        color = Color(0xFFFFB347),
                        radius = 8f,
                        center = Offset(
                            center.x,
                            center.y - radius + 30f
                        )
                    )
                }
            }

            rotate(
                degrees = normalizedCurrent,
                pivot = center
            ) {

                drawLine(
                    color =
                        if (aligned)
                            Color(0xFF66E6A5)
                        else
                            Color(0xFF4F7CFF),
                    start = Offset(
                        center.x,
                        center.y + 28f
                    ),
                    end = Offset(
                        center.x,
                        center.y - radius + 35f
                    ),
                    strokeWidth = 9f
                )

                drawCircle(
                    color =
                        if (aligned)
                            Color(0xFF66E6A5)
                        else
                            Color(0xFF4F7CFF),
                    radius = 12f,
                    center = center
                )
            }

            drawCircle(
                color = Color.White,
                radius = 4f,
                center = center
            )
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text =
                if (aligned)
                    "ALIGNED"
                else
                    "${normalizedCurrent.toInt()}°",
            color =
                if (aligned)
                    Color(0xFF66E6A5)
                else
                    Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        if (difference != null) {

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text =
                    if (aligned)
                        "Target reached"
                    else
                        "${difference.toInt()}° from target",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 14.sp
            )
        }
    }
}