package com.duja.uiboilerplate.feature.stream.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Bottom scorebug bar (viewer broadcast layer replica, static demo data).
 * Portrait: full-width bar under preview. Landscape: same bar, bottom edge.
 * Demo values match live screenshot: Demo Team 1 107-3 (10.0) vs Demo Team 6 106 (8.3).
 */
object StreamingScorebug {

    private fun cell(c: Context, top: String, bottom: String, weight: Float, topColor: Int = Color.WHITE, bottomSize: Float = 20f): LinearLayout {
        return LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight)
            setBackgroundColor(StreamingUiTheme.SCORE_BG_BOTTOM)
            val t = TextView(c).apply {
                text = top
                setTextColor(topColor)
                textSize = 13f
                typeface = StreamingUiTheme.ROBOTO_BOLD
                gravity = Gravity.CENTER
                paintFlags = 0
                includeFontPadding = false
            }
            val b = TextView(c).apply {
                text = bottom
                setTextColor(Color.WHITE)
                textSize = bottomSize
                typeface = StreamingUiTheme.ROBOTO_BOLD
                gravity = Gravity.CENTER
                paintFlags = 0
                includeFontPadding = false
            }
            addView(t)
            addView(b)
            setPadding(StreamingUiTheme.dp(c, 4), StreamingUiTheme.dp(c, 4), StreamingUiTheme.dp(c, 4), StreamingUiTheme.dp(c, 6))
        }
    }

    fun bar(c: Context): LinearLayout {
        return LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isClickable = false
            val live = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setBackgroundColor(StreamingUiTheme.SCORE_BG_TOP)
                addView(TextView(c).apply {
                    text = "LIVE"
                    setTextColor(Color.RED)
                    textSize = 13f
                    typeface = StreamingUiTheme.ROBOTO_BOLD
                    gravity = Gravity.CENTER
                })
                addView(TextView(c).apply {
                    text = "Demo League\nDemo Match"
                    setTextColor(Color.WHITE)
                    textSize = 11f
                    gravity = Gravity.CENTER
                })
                setPadding(StreamingUiTheme.dp(c, 4), StreamingUiTheme.dp(c, 4), StreamingUiTheme.dp(c, 4), StreamingUiTheme.dp(c, 4))
            }
            addView(live)
            addView(cell(c, "Demo Team 1", "107-3 (10.0)", 1.4f))
            addView(cell(c, "Demo Team 6", "106 (8.3)", 1.4f))
        }
    }
}
