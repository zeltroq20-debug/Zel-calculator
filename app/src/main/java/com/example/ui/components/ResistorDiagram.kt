package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.domain.ResistorMode
import com.example.ui.theme.ZalTheme

@Composable
fun ResistorDiagram(
    mode: ResistorMode,
    count: Int,
    modifier: Modifier = Modifier,
) {
    val zalColors = ZalTheme.colors
    val wireColor = MaterialTheme.colorScheme.onSurfaceVariant
    val bodyColor = zalColors.resistanceContainer
    val borderColor = zalColors.resistance
    val safeCount = count.coerceIn(1, 5)

    Surface(
        color = zalColors.subtleSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, zalColors.cardBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (mode == ResistorMode.SERIES) 74.dp else 104.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            val stroke = 3.5f
            if (mode == ResistorMode.SERIES) {
                val midY = size.height / 2f
                val step = size.width / safeCount
                val boxW = (step * 0.54f).coerceAtMost(86f)
                val boxH = 34f

                drawLine(wireColor, Offset(0f, midY), Offset(size.width, midY), strokeWidth = stroke)
                drawCircle(borderColor, radius = 6f, center = Offset(6f, midY))
                drawCircle(borderColor, radius = 6f, center = Offset(size.width - 6f, midY))

                for (i in 0 until safeCount) {
                    val cx = step * i + step / 2f
                    val topLeft = Offset(cx - boxW / 2f, midY - boxH / 2f)
                    drawRoundRect(
                        color = bodyColor,
                        topLeft = topLeft,
                        size = Size(boxW, boxH),
                        cornerRadius = CornerRadius(8f, 8f),
                    )
                    drawRoundRect(
                        color = borderColor,
                        topLeft = topLeft,
                        size = Size(boxW, boxH),
                        cornerRadius = CornerRadius(8f, 8f),
                        style = Stroke(width = 3f),
                    )
                }
            } else {
                val leftX = size.width * 0.16f
                val rightX = size.width * 0.84f
                val midY = size.height / 2f
                val topPad = 14f
                val usableH = (size.height - topPad * 2f).coerceAtLeast(24f)
                val gap = if (safeCount == 1) 0f else usableH / (safeCount - 1)
                val boxW = (size.width * 0.34f).coerceAtMost(120f)
                val boxH = (if (safeCount >= 4) 22f else 28f)

                drawLine(wireColor, Offset(0f, midY), Offset(leftX, midY), strokeWidth = stroke)
                drawLine(wireColor, Offset(rightX, midY), Offset(size.width, midY), strokeWidth = stroke)
                drawCircle(borderColor, radius = 6f, center = Offset(6f, midY))
                drawCircle(borderColor, radius = 6f, center = Offset(size.width - 6f, midY))

                val firstY = if (safeCount == 1) midY else topPad
                val lastY = if (safeCount == 1) midY else topPad + usableH
                if (safeCount > 1) {
                    drawLine(wireColor, Offset(leftX, firstY), Offset(leftX, lastY), strokeWidth = stroke)
                    drawLine(wireColor, Offset(rightX, firstY), Offset(rightX, lastY), strokeWidth = stroke)
                }

                for (i in 0 until safeCount) {
                    val y = if (safeCount == 1) midY else topPad + gap * i
                    drawLine(wireColor, Offset(leftX, y), Offset(rightX, y), strokeWidth = stroke)
                    val cx = size.width / 2f
                    val topLeft = Offset(cx - boxW / 2f, y - boxH / 2f)
                    drawRoundRect(
                        color = bodyColor,
                        topLeft = topLeft,
                        size = Size(boxW, boxH),
                        cornerRadius = CornerRadius(6f, 6f),
                    )
                    drawRoundRect(
                        color = borderColor,
                        topLeft = topLeft,
                        size = Size(boxW, boxH),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 2.8f),
                    )
                }
            }
        }
    }
}
