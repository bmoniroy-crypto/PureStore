package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.model.ScreenshotPreview
import com.example.data.model.ScreenshotStyle
import com.example.ui.theme.PureStoreExtras

@Composable
fun ScreenshotGalleryCard(
    preview: ScreenshotPreview,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(210.dp)
            .height(270.dp),
        color = preview.surfaceColor,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, PureStoreExtras.colors.hairlineBorder),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Subtle mock window chrome
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(preview.accentColor.copy(alpha = 0.65f))
                )
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(preview.accentColor.copy(alpha = 0.35f))
                )
                Spacer(Modifier.width(4.dp))
                Box(
                    Modifier
                        .height(5.dp)
                        .width(44.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(preview.accentColor.copy(alpha = 0.18f))
                )
            }

            // Custom handcrafted editorial app wireframe art
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.55f))
            ) {
                EditorialPreviewCanvas(
                    style = preview.style,
                    accent = preview.accentColor,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column {
                Text(
                    text = preview.caption,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = preview.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EditorialPreviewCanvas(
    style: ScreenshotStyle,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.padding(12.dp)) {
        val w = size.width
        val h = size.height
        val soft = accent.copy(alpha = 0.2f)
        val mid = accent.copy(alpha = 0.45f)

        when (style) {
            ScreenshotStyle.JOURNAL -> {
                drawRoundRect(color = accent, topLeft = Offset(0f, 0f), size = Size(w * 0.55f, 12f), cornerRadius = CornerRadius(6f))
                drawRoundRect(color = soft, topLeft = Offset(0f, 26f), size = Size(w * 0.85f, 7f), cornerRadius = CornerRadius(4f))
                drawRoundRect(color = soft, topLeft = Offset(0f, 44f), size = Size(w, 7f), cornerRadius = CornerRadius(4f))
                drawRoundRect(color = soft, topLeft = Offset(0f, 62f), size = Size(w * 0.72f, 7f), cornerRadius = CornerRadius(4f))
                drawRoundRect(color = mid, topLeft = Offset(0f, h * 0.46f), size = Size(w, h * 0.34f), cornerRadius = CornerRadius(14f))
                drawLine(color = Color.White.copy(alpha = 0.7f), start = Offset(16f, h * 0.58f), end = Offset(w * 0.6f, h * 0.58f), strokeWidth = 6f, cap = StrokeCap.Round)
                drawLine(color = Color.White.copy(alpha = 0.55f), start = Offset(16f, h * 0.69f), end = Offset(w * 0.78f, h * 0.69f), strokeWidth = 5f, cap = StrokeCap.Round)
            }
            ScreenshotStyle.PIXEL_WORLD -> {
                val cols = 6
                val rows = 6
                val cellW = w / cols
                val cellH = h / rows
                val pattern = listOf(
                    1, 1, 0, 0, 1, 1,
                    1, 2, 0, 1, 0, 1,
                    0, 0, 3, 0, 0, 0,
                    1, 0, 0, 0, 2, 1,
                    1, 1, 2, 0, 1, 1,
                    1, 1, 1, 2, 1, 1
                )
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val color = when (pattern[r * cols + c]) {
                            1 -> soft
                            2 -> mid
                            3 -> accent
                            else -> accent.copy(alpha = 0.08f)
                        }
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(c * cellW + 3f, r * cellH + 3f),
                            size = Size(cellW - 6f, cellH - 6f),
                            cornerRadius = CornerRadius(6f)
                        )
                    }
                }
            }
            ScreenshotStyle.CANVAS_STUDIO -> {
                drawCircle(color = soft, radius = w * 0.38f, center = Offset(w * 0.35f, h * 0.38f))
                drawCircle(color = mid, radius = w * 0.28f, center = Offset(w * 0.65f, h * 0.55f))
                val path = Path().apply {
                    moveTo(w * 0.1f, h * 0.8f)
                    cubicTo(w * 0.35f, h * 0.2f, w * 0.6f, h * 0.9f, w * 0.92f, h * 0.25f)
                }
                drawPath(path, color = accent, style = Stroke(width = 7f, cap = StrokeCap.Round))
            }
            ScreenshotStyle.WEATHER_CARD -> {
                drawCircle(color = mid, radius = w * 0.16f, center = Offset(w * 0.32f, h * 0.26f))
                drawRoundRect(color = accent, topLeft = Offset(w * 0.18f, h * 0.26f), size = Size(w * 0.54f, h * 0.18f), cornerRadius = CornerRadius(24f))
                val chartPath = Path().apply {
                    moveTo(0f, h * 0.78f)
                    lineTo(w * 0.22f, h * 0.65f)
                    lineTo(w * 0.45f, h * 0.72f)
                    lineTo(w * 0.7f, h * 0.56f)
                    lineTo(w, h * 0.62f)
                }
                drawPath(chartPath, color = accent, style = Stroke(width = 5f, cap = StrokeCap.Round))
                drawLine(color = soft, start = Offset(0f, h * 0.86f), end = Offset(w, h * 0.86f), strokeWidth = 4f)
            }
            ScreenshotStyle.LEDGER -> {
                val heights = listOf(0.8f, 0.52f, 0.68f, 0.38f)
                heights.forEachIndexed { idx, frac ->
                    val y = h * (0.12f + idx * 0.22f)
                    drawRoundRect(color = soft, topLeft = Offset(0f, y), size = Size(w, 18f), cornerRadius = CornerRadius(9f))
                    drawRoundRect(color = if (idx == 0) accent else mid, topLeft = Offset(0f, y), size = Size(w * frac, 18f), cornerRadius = CornerRadius(9f))
                }
            }
            ScreenshotStyle.WAVEFORM -> {
                val bars = 14
                val step = w / bars
                val amplitudes = listOf(0.2f, 0.38f, 0.65f, 0.42f, 0.88f, 0.55f, 0.94f, 0.6f, 0.48f, 0.76f, 0.35f, 0.5f, 0.28f, 0.18f)
                amplitudes.forEachIndexed { idx, amp ->
                    val barH = h * 0.72f * amp
                    drawLine(
                        color = if (idx % 2 == 0) accent else mid,
                        start = Offset(idx * step + step / 2f, (h - barH) / 2f),
                        end = Offset(idx * step + step / 2f, (h + barH) / 2f),
                        strokeWidth = step * 0.48f,
                        cap = StrokeCap.Round
                    )
                }
            }
            ScreenshotStyle.TIMELINE -> {
                drawLine(color = mid, start = Offset(14f, 8f), end = Offset(14f, h - 8f), strokeWidth = 4f)
                val rows = 4
                for (i in 0 until rows) {
                    val y = h * (0.16f + i * 0.22f)
                    drawCircle(color = if (i == 0) accent else mid, radius = 9f, center = Offset(14f, y))
                    drawRoundRect(color = soft, topLeft = Offset(34f, y - 10f), size = Size(w * (0.65f - (i % 2) * 0.15f), 20f), cornerRadius = CornerRadius(8f))
                }
            }
            ScreenshotStyle.MINIMAL_GRID -> {
                val gap = 10f
                val cardW = (w - gap) / 2f
                val cardH = (h - gap) / 2f
                drawRoundRect(color = accent, topLeft = Offset(0f, 0f), size = Size(cardW, cardH), cornerRadius = CornerRadius(12f))
                drawRoundRect(color = soft, topLeft = Offset(cardW + gap, 0f), size = Size(cardW, cardH), cornerRadius = CornerRadius(12f))
                drawRoundRect(color = mid, topLeft = Offset(0f, cardH + gap), size = Size(cardW, cardH), cornerRadius = CornerRadius(12f))
                drawRoundRect(color = soft, topLeft = Offset(cardW + gap, cardH + gap), size = Size(cardW, cardH), cornerRadius = CornerRadius(12f))
            }
        }
    }
}
