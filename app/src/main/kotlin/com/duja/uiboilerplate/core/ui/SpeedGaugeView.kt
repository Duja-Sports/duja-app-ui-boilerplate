package com.duja.uiboilerplate.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Compose SpeedGauge: 240° sweep from 150°, segmented red->orange->yellow->green,
 * ticks 0..30 step 5, needle + centre dot. Pure Canvas, paints hoisted.
 */
@Composable
fun SpeedGauge(
    value: Float = 0f,
    modifier: Modifier = Modifier.size(220.dp),
    maxValue: Float = 30f,
) {
    val measurer = rememberTextMeasurer()
    val stops = remember {
        listOf(Color(0xFFFF5252), Color(0xFFFF9800), Color(0xFFFFC107), Color(0xFF4CAF50))
    }
    fun lerp(frac: Float): Color {
        val f = frac.coerceIn(0f, 1f) * (stops.size - 1)
        val i = f.toInt().coerceAtMost(stops.size - 2)
        val t = f - i
        val a = stops[i]; val b = stops[i + 1]
        return Color(
            red = a.red * (1 - t) + b.red * t,
            green = a.green * (1 - t) + b.green * t,
            blue = a.blue * (1 - t) + b.blue * t,
        )
    }
    Canvas(modifier = modifier) {
        val startAngle = 150f
        val sweep = 240f
        val stroke = 8.dp.toPx()
        val r = minOf(size.width / 2f - 14.dp.toPx(), size.height / 1.5f).coerceAtLeast(10.dp.toPx())
        val cx = size.width / 2f
        val cy = 9.dp.toPx() + r
        // bg arc
        drawArc(
            color = Color(0x22FFFFFF), startAngle = startAngle, sweepAngle = sweep,
            useCenter = false, topLeft = Offset(cx - r, cy - r),
            size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
        // segmented progress
        val filled = (value.coerceIn(0f, maxValue) / maxValue) * sweep
        var a = startAngle
        while (a < startAngle + filled) {
            val seg = minOf(3f, startAngle + filled - a)
            drawArc(
                color = lerp((a - startAngle) / sweep), startAngle = a, sweepAngle = seg,
                useCenter = false, topLeft = Offset(cx - r, cy - r),
                size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
                style = Stroke(stroke, cap = StrokeCap.Butt)
            )
            a += 4f
        }
        // ticks + labels
        for (tick in 0..30 step 5) {
            val ang = Math.toRadians((startAngle + tick / maxValue * sweep).toDouble())
            val r1 = r + stroke / 2 + 2.dp.toPx()
            val r2 = r1 + 4.dp.toPx()
            drawLine(
                Color(0x55FFFFFF),
                Offset(cx + (r1 * cos(ang)).toFloat(), cy + (r1 * sin(ang)).toFloat()),
                Offset(cx + (r2 * cos(ang)).toFloat(), cy + (r2 * sin(ang)).toFloat()),
                strokeWidth = 1.5.dp.toPx()
            )
            val rl = r2 + 7.dp.toPx()
            drawText(
                measurer, tick.toString(),
                topLeft = Offset(
                    cx + (rl * cos(ang)).toFloat() - 8.dp.toPx(),
                    cy + (rl * sin(ang)).toFloat() - 4.dp.toPx()
                )
            )
        }
        // needle + dot
        val nAng = Math.toRadians((startAngle + value.coerceIn(0f, maxValue) / maxValue * sweep).toDouble())
        drawLine(
            Color(0xDDFFFFFF),
            Offset(cx, cy),
            Offset(cx + ((r - 4.dp.toPx()) * cos(nAng)).toFloat(), cy + ((r - 4.dp.toPx()) * sin(nAng)).toFloat()),
            strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round
        )
        drawCircle(Color.White, radius = 3.dp.toPx(), center = Offset(cx, cy))
    }
}
