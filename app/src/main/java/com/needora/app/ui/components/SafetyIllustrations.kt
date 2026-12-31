package com.needora.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun SafetyGuideIllustration(
    illustrationKey: String,
    modifier: Modifier = Modifier
) {
    val bgColors = when (illustrationKey) {
        "flood" -> listOf(Color(0xFFE0F2FE), Color(0xFFBAE6FD))
        "earthquake" -> listOf(Color(0xFFDBEAFE), Color(0xFFBFDBFE))
        "cyclone" -> listOf(Color(0xFFCFFAFE), Color(0xFFA5F3FC))
        "fire" -> listOf(Color(0xFFFEE2E2), Color(0xFFFECACA))
        "landslide" -> listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A))
        "firstaid" -> listOf(Color(0xFFE0F2FE), Color(0xFFDCEAFE))
        else -> listOf(Color(0xFFE8F1FC), Color(0xFFD0E3FA))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(bgColors))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            when (illustrationKey) {
                "flood" -> {
                    // Elevated safe ground
                    val ground = Path().apply {
                        moveTo(0f, h * 0.72f)
                        quadraticTo(w * 0.25f, h * 0.56f, w * 0.58f, h * 0.62f)
                        lineTo(w, h * 0.58f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(ground, color = Color(0xFF0B2A5B).copy(alpha = 0.14f))

                    // Safe house on high ground
                    val houseX = w * 0.56f
                    val houseY = h * 0.38f
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(houseX, houseY + h * 0.12f),
                        size = Size(w * 0.24f, h * 0.22f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    val roof = Path().apply {
                        moveTo(houseX - w * 0.03f, houseY + h * 0.14f)
                        lineTo(houseX + w * 0.12f, houseY)
                        lineTo(houseX + w * 0.27f, houseY + h * 0.14f)
                        close()
                    }
                    drawPath(roof, color = Color(0xFF1565C0))
                    drawRect(
                        color = Color(0xFF0284C7),
                        topLeft = Offset(houseX + w * 0.09f, houseY + h * 0.22f),
                        size = Size(w * 0.06f, h * 0.12f)
                    )

                    // Rain cloud
                    drawCircle(Color.White, radius = h * 0.14f, center = Offset(w * 0.24f, h * 0.26f))
                    drawCircle(Color.White, radius = h * 0.17f, center = Offset(w * 0.33f, h * 0.22f))
                    drawCircle(Color.White, radius = h * 0.12f, center = Offset(w * 0.42f, h * 0.27f))

                    // Rain drops
                    listOf(0.20f, 0.28f, 0.36f, 0.43f).forEach { rx ->
                        drawLine(
                            color = Color(0xFF0284C7).copy(alpha = 0.7f),
                            start = Offset(w * rx, h * 0.42f),
                            end = Offset(w * (rx - 0.03f), h * 0.56f),
                            strokeWidth = 4f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Layered flood waves
                    val wave1 = Path().apply {
                        moveTo(0f, h * 0.74f)
                        cubicTo(w * 0.25f, h * 0.64f, w * 0.55f, h * 0.84f, w, h * 0.70f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(wave1, color = Color(0xFF0284C7))

                    val wave2 = Path().apply {
                        moveTo(0f, h * 0.86f)
                        cubicTo(w * 0.30f, h * 0.78f, w * 0.68f, h * 0.94f, w, h * 0.82f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(wave2, color = Color(0xFF0B4F8A))
                }

                "earthquake" -> {
                    // Seismic wave rings
                    listOf(0.24f, 0.38f, 0.52f).forEachIndexed { idx, r ->
                        drawCircle(
                            color = Color(0xFF1565C0).copy(alpha = 0.22f - idx * 0.05f),
                            radius = h * r,
                            center = Offset(w * 0.50f, h * 0.56f),
                            style = Stroke(width = 3.5f)
                        )
                    }

                    // Sturdy protective table
                    drawRoundRect(
                        color = Color(0xFF1565C0),
                        topLeft = Offset(w * 0.28f, h * 0.46f),
                        size = Size(w * 0.44f, h * 0.11f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = Color(0xFF0B2A5B),
                        topLeft = Offset(w * 0.31f, h * 0.55f),
                        size = Size(w * 0.06f, h * 0.28f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = Color(0xFF0B2A5B),
                        topLeft = Offset(w * 0.63f, h * 0.55f),
                        size = Size(w * 0.06f, h * 0.28f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )

                    // Safe person crouch silhouette beneath table
                    drawCircle(Color.White, radius = h * 0.085f, center = Offset(w * 0.50f, h * 0.66f))
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.43f, h * 0.72f),
                        size = Size(w * 0.14f, h * 0.11f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )

                    // Ground seismic line
                    val quake = Path().apply {
                        moveTo(w * 0.06f, h * 0.85f)
                        lineTo(w * 0.22f, h * 0.85f)
                        lineTo(w * 0.27f, h * 0.78f)
                        lineTo(w * 0.33f, h * 0.90f)
                        lineTo(w * 0.38f, h * 0.85f)
                        lineTo(w * 0.94f, h * 0.85f)
                    }
                    drawPath(
                        path = quake,
                        color = Color(0xFF1565C0),
                        style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                "cyclone" -> {
                    val cx = w * 0.46f
                    val cy = h * 0.50f
                    // Swirling cyclone arcs
                    listOf(0.16f, 0.28f, 0.40f).forEachIndexed { idx, r ->
                        drawArc(
                            color = Color(0xFF0E7490).copy(alpha = 0.85f - idx * 0.18f),
                            startAngle = idx * 45f,
                            sweepAngle = 250f,
                            useCenter = false,
                            topLeft = Offset(cx - h * r, cy - h * r),
                            size = Size(h * r * 2f, h * r * 2f),
                            style = Stroke(width = 9f - idx * 1.5f, cap = StrokeCap.Round)
                        )
                    }
                    // Calm eye
                    drawCircle(Color.White, radius = h * 0.085f, center = Offset(cx, cy))

                    // Wind gusts on right
                    listOf(0.32f, 0.50f, 0.68f).forEachIndexed { idx, yFrac ->
                        val startX = w * (0.68f + idx * 0.03f)
                        drawLine(
                            color = Color(0xFF0284C7).copy(alpha = 0.75f),
                            start = Offset(startX, h * yFrac),
                            end = Offset(w * 0.92f, h * (yFrac - 0.04f)),
                            strokeWidth = 5f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                "fire" -> {
                    // Outer coral flame
                    val flame = Path().apply {
                        moveTo(w * 0.36f, h * 0.84f)
                        cubicTo(w * 0.18f, h * 0.76f, w * 0.18f, h * 0.48f, w * 0.36f, h * 0.24f)
                        cubicTo(w * 0.42f, h * 0.38f, w * 0.48f, h * 0.32f, w * 0.46f, h * 0.16f)
                        cubicTo(w * 0.60f, h * 0.38f, w * 0.58f, h * 0.76f, w * 0.36f, h * 0.84f)
                        close()
                    }
                    drawPath(flame, color = Color(0xFFDC2626))

                    // Inner warm amber core
                    val core = Path().apply {
                        moveTo(w * 0.36f, h * 0.82f)
                        cubicTo(w * 0.26f, h * 0.76f, w * 0.28f, h * 0.56f, w * 0.38f, h * 0.42f)
                        cubicTo(w * 0.46f, h * 0.56f, w * 0.48f, h * 0.76f, w * 0.36f, h * 0.82f)
                        close()
                    }
                    drawPath(core, color = Color(0xFFFBBF24))

                    // Safe green exit door sign on right
                    drawRoundRect(
                        color = Color(0xFF16A34A),
                        topLeft = Offset(w * 0.62f, h * 0.28f),
                        size = Size(w * 0.24f, h * 0.52f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    val arrow = Path().apply {
                        moveTo(w * 0.67f, h * 0.54f)
                        lineTo(w * 0.80f, h * 0.54f)
                        moveTo(w * 0.75f, h * 0.46f)
                        lineTo(w * 0.81f, h * 0.54f)
                        lineTo(w * 0.75f, h * 0.62f)
                    }
                    drawPath(
                        arrow,
                        color = Color.White,
                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                "landslide" -> {
                    // Hillside slope
                    val hill = Path().apply {
                        moveTo(0f, h * 0.18f)
                        lineTo(w * 0.64f, h * 0.88f)
                        lineTo(0f, h * 0.88f)
                        close()
                    }
                    drawPath(hill, color = Color(0xFFB45309))

                    val hillLight = Path().apply {
                        moveTo(0f, h * 0.38f)
                        lineTo(w * 0.50f, h * 0.88f)
                        lineTo(0f, h * 0.88f)
                        close()
                    }
                    drawPath(hillLight, color = Color(0xFFD97706).copy(alpha = 0.65f))

                    // Rolling rocks
                    drawCircle(Color(0xFF78350F), radius = h * 0.08f, center = Offset(w * 0.42f, h * 0.48f))
                    drawCircle(Color(0xFF92400E), radius = h * 0.06f, center = Offset(w * 0.52f, h * 0.60f))
                    drawCircle(Color(0xFF78350F), radius = h * 0.07f, center = Offset(w * 0.60f, h * 0.73f))

                    // Safe evacuation beacon on right flat zone
                    drawCircle(Color(0xFF1565C0).copy(alpha = 0.16f), radius = h * 0.20f, center = Offset(w * 0.80f, h * 0.50f))
                    drawCircle(Color(0xFF1565C0), radius = h * 0.12f, center = Offset(w * 0.80f, h * 0.50f))
                    drawCircle(Color.White, radius = h * 0.05f, center = Offset(w * 0.80f, h * 0.50f))
                }

                "firstaid" -> {
                    // Handle
                    drawRoundRect(
                        color = Color(0xFF1565C0),
                        topLeft = Offset(w * 0.39f, h * 0.20f),
                        size = Size(w * 0.22f, h * 0.14f),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 6f)
                    )
                    // Medical kit case
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.26f, h * 0.30f),
                        size = Size(w * 0.48f, h * 0.50f),
                        cornerRadius = CornerRadius(18f, 18f)
                    )
                    drawRoundRect(
                        color = Color(0xFF1565C0),
                        topLeft = Offset(w * 0.26f, h * 0.30f),
                        size = Size(w * 0.48f, h * 0.50f),
                        cornerRadius = CornerRadius(18f, 18f),
                        style = Stroke(width = 4f)
                    )
                    // Red medical cross
                    drawRoundRect(
                        color = Color(0xFFDC2626),
                        topLeft = Offset(w * 0.46f, h * 0.40f),
                        size = Size(w * 0.08f, h * 0.30f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = Color(0xFFDC2626),
                        topLeft = Offset(w * 0.38f, h * 0.50f),
                        size = Size(w * 0.24f, h * 0.10f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }

                else -> {
                    // Power outage flashlight + battery bars
                    val beam = Path().apply {
                        moveTo(w * 0.36f, h * 0.46f)
                        lineTo(w * 0.90f, h * 0.18f)
                        lineTo(w * 0.90f, h * 0.78f)
                        lineTo(w * 0.36f, h * 0.56f)
                        close()
                    }
                    drawPath(beam, color = Color(0xFFFBBF24).copy(alpha = 0.45f))
                    drawRoundRect(
                        color = Color(0xFF0B2A5B),
                        topLeft = Offset(w * 0.14f, h * 0.42f),
                        size = Size(w * 0.24f, h * 0.18f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawCircle(Color(0xFF3B82F6), radius = h * 0.05f, center = Offset(w * 0.25f, h * 0.51f))
                }
            }
        }
    }
}
