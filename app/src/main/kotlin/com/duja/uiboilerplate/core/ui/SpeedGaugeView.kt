package com.duja.uiboilerplate.core.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/**
 * SpeedGaugeView (MiniGaugeView/GaugeView replica), draw-only static preview:
 * 240° sweep from 150°, segmented red->orange->yellow->green progress,
 * ticks 0..30 step5, needle + centre dot. Value is preview state only.
 */
class SpeedGaugeView(
    c: Context,
    var value: Float = 0f,
    private val strokeDp: Float = 8f,
    private val dotRadiusDp: Float = 3f,
    private val needleWidthDp: Float = 2f
) : View(c) {

    private val maxValue = 30f
    private val startAngle = 150f
    private val sweep = 240f

    private fun lerpColor(frac: Float): Int {
        val stops = intArrayOf(
            0xFFFF5252.toInt(), 0xFFFF9800.toInt(), 0xFFFFC107.toInt(), 0xFF4CAF50.toInt()
        )
        val f = frac.coerceIn(0f, 1f) * (stops.size - 1)
        val i = f.toInt().coerceAtMost(stops.size - 2)
        val t = f - i
        fun ch(col: Int, shift: Int) = ((col shr shift) and 0xFF).toFloat()
        val r = (ch(stops[i], 16) * (1 - t) + ch(stops[i + 1], 16) * t).toInt()
        val g = (ch(stops[i], 8) * (1 - t) + ch(stops[i + 1], 8) * t).toInt()
        val b = (ch(stops[i], 0) * (1 - t) + ch(stops[i + 1], 0) * t).toInt()
        return Color.rgb(r, g, b)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val d = resources.displayMetrics.density
        fun dp(v: Float) = v * d
        val stroke = dp(strokeDp)
        val labelSpace = dp(9f)
        // 240° arc vertical extent = 1.5r (top point to 150° endpoints at +0.5r).
        val r = minOf(
            width / 2f - dp(14f),
            (height - 2 * labelSpace) / 1.5f
        ).coerceAtLeast(dp(10f))
        val cx = width / 2f
        val cy = labelSpace + r
        val rect = RectF(cx - r, cy - r, cx + r, cy + r)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
            color = 0x22FFFFFF
        }
        canvas.drawArc(rect, startAngle, sweep, false, bgPaint)

        // segmented progress, 3° segments with 1° gaps
        val filled = (value.coerceIn(0f, maxValue) / maxValue) * sweep
        var a = startAngle
        while (a < startAngle + filled) {
            val segSweep = minOf(3f, startAngle + filled - a)
            val segPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                strokeCap = Paint.Cap.BUTT
                color = lerpColor((a - startAngle) / sweep)
            }
            canvas.drawArc(rect, a, segSweep, false, segPaint)
            a += 4f
        }

        // ticks + labels 0..30 step 5
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x55FFFFFF
            strokeWidth = dp(1.5f)
            textSize = dp(8f)
            textAlign = Paint.Align.CENTER
        }
        for (tick in 0..30 step 5) {
            val ang = Math.toRadians((startAngle + tick / maxValue * sweep).toDouble())
            val r1 = r + stroke / 2 + dp(2f)
            val r2 = r1 + dp(4f)
            canvas.drawLine(
                cx + (r1 * cos(ang)).toFloat(), cy + (r1 * sin(ang)).toFloat(),
                cx + (r2 * cos(ang)).toFloat(), cy + (r2 * sin(ang)).toFloat(), tickPaint
            )
            val rl = r2 + dp(7f)
            canvas.drawText(
                tick.toString(),
                cx + (rl * cos(ang)).toFloat(),
                cy + (rl * sin(ang)).toFloat() + dp(3f),
                tickPaint
            )
        }

        // needle + centre dot
        val nAng = Math.toRadians((startAngle + value.coerceIn(0f, maxValue) / maxValue * sweep).toDouble())
        val needlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xDDFFFFFF.toInt()
            strokeWidth = dp(needleWidthDp)
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(cx, cy, cx + ((r - dp(4f)) * cos(nAng)).toFloat(), cy + ((r - dp(4f)) * sin(nAng)).toFloat(), needlePaint)
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(cx, cy, dp(dotRadiusDp), dotPaint)
    }
}
