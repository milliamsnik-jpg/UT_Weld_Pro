package ru.utweldpro.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.unit.dp
import ru.utweldpro.geometry.WeldResult
import kotlin.math.max

@Composable
fun WeldDiagram(result: WeldResult, thicknessMm: Double, grooveWidthMm: Double?) {
    Canvas(Modifier.fillMaxWidth().height(260.dp)) {
        val pad = 28f
        val scaleY = (size.height - 2 * pad) / thicknessMm.toFloat()
        val spanX = result.tracks.flatMap { it.points }.maxOf { kotlin.math.abs(it.xMm) }.toFloat().coerceAtLeast(60f)
        val scaleX = (size.width - 2 * pad) / (2f * spanX)
        val scale = minOf(scaleX, scaleY * 1.8f)
        val cx = size.width / 2f
        val top = pad
        val bottom = top + thicknessMm.toFloat() * scale
        val left = cx - spanX * scale
        val right = cx + spanX * scale

        // Основной металл
        drawRect(color = androidx.compose.ui.graphics.Color(0xFFE5E7EB), topLeft = Offset(left, top), size = androidx.compose.ui.geometry.Size(right-left, bottom-top))
        drawRect(color = androidx.compose.ui.graphics.Color(0xFF334155), topLeft = Offset(left, top), size = androidx.compose.ui.geometry.Size(right-left, bottom-top), style = Stroke(2f))

        // Условная симметричная V-разделка
        val halfGroove = ((grooveWidthMm ?: 0.0).toFloat() / 2f) * scale
        val rootY = bottom - thicknessMm.toFloat() * scale * 0.08f
        val groove = Path().apply {
            moveTo(cx - halfGroove, top)
            lineTo(cx, rootY)
            lineTo(cx + halfGroove, top)
        }
        drawPath(groove, androidx.compose.ui.graphics.Color(0xFFB45309), style = Stroke(3f))

        // Лучи с двух сторон; это геометрическая иллюстрация траекторий
        val colors = listOf(androidx.compose.ui.graphics.Color(0xFF2563EB), androidx.compose.ui.graphics.Color(0xFFDC2626))
        result.tracks.forEachIndexed { index, track ->
            val path = Path()
            track.points.forEachIndexed { pointIndex, p ->
                val x = cx + p.xMm.toFloat() * scale
                val y = top + p.zMm.toFloat() * scale
                if (pointIndex == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, colors[index % colors.size], style = Stroke(width = 3.5f))
        }

        drawIntoCanvas { canvas ->
            val paint = android.graphics.Paint().apply {
                color = android.graphics.Color.DKGRAY
                textSize = 12f
                isAntiAlias = true
            }
            canvas.nativeCanvas.drawText("Схематическая траектория лучей", pad, size.height - 8f, paint)
        }
    }
}
