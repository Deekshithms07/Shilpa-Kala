package com.shilpakala.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.shilpakala.app.ui.theme.*

@Composable
fun AppLogo(modifier: Modifier = Modifier.size(48.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val scale = w / 120f
        
        // Translate to match SVG transform(60, 65)
        val centerX = 60f * scale
        val centerY = 65f * scale

        // Dark Green Base: <rect x="-35" y="25" width="70" height="20" rx="10" fill="#15803d" />
        drawRoundRect(
            color = Green800,
            topLeft = Offset(centerX - 35f * scale, centerY + 25f * scale),
            size = Size(70f * scale, 20f * scale),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f * scale)
        )

        // Wood Trim: <rect x="-25" y="15" width="50" height="15" rx="7.5" fill="#f59e0b" />
        drawRoundRect(
            color = Yellow600, // Reusing Yellow600 for f59e0b approximately
            topLeft = Offset(centerX - 25f * scale, centerY + 15f * scale),
            size = Size(50f * scale, 15f * scale),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(7.5f * scale)
        )

        // Red Body Oval: <ellipse cx="0" cy="-10" rx="36" ry="32" fill="#dc2626" />
        drawOval(
            color = Red600,
            topLeft = Offset(centerX - 36f * scale, centerY - 10f * scale - 32f * scale),
            size = Size(72f * scale, 64f * scale)
        )

        // Wood Neck: <rect x="-12" y="-45" width="24" height="12" rx="6" fill="#f59e0b" />
        drawRoundRect(
            color = Yellow600,
            topLeft = Offset(centerX - 12f * scale, centerY - 45f * scale),
            size = Size(24f * scale, 12f * scale),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f * scale)
        )

        // Yellow Head: <circle cx="0" cy="-60" r="22" fill="#eab308" />
        drawCircle(
            color = Yellow600,
            radius = 22f * scale,
            center = Offset(centerX, centerY - 60f * scale)
        )

        // Head highlight
        val headHighlightPath = Path().apply {
            arcTo(
                rect = Rect(
                    centerX - 12f * scale,
                    centerY - 74f * scale,
                    centerX + 12f * scale,
                    centerY - 50f * scale
                ),
                startAngleDegrees = 200f,
                sweepAngleDegrees = 100f,
                forceMoveTo = false
            )
        }
        drawPath(
            path = headHighlightPath,
            color = Color.White.copy(alpha = 0.7f),
            style = Stroke(width = 3f * scale)
        )
        
        // Body highlight
        val bodyHighlightPath = Path().apply {
            arcTo(
                rect = Rect(
                    centerX - 24f * scale,
                    centerY - 32f * scale,
                    centerX + 24f * scale,
                    centerY + 16f * scale
                ),
                startAngleDegrees = 210f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
        }
        drawPath(
            path = bodyHighlightPath,
            color = Color.White.copy(alpha = 0.5f),
            style = Stroke(width = 4f * scale)
        )
    }
}
