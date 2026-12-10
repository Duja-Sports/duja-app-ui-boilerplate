package com.duja.uiboilerplate.feature.stream.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat

/**
 * Bottom-left credit box + Exit. Static preview (no Buy/Refresh wiring).
 */
object StreamingCreditExit {

    fun creditBox(c: Context, s: StreamUiState): LinearLayout {
        return LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.START
            isClickable = false
            background = StreamingUiTheme.creditBox(c)
            setPadding(
                StreamingUiTheme.dp(c, 6), StreamingUiTheme.dp(c, 6),
                StreamingUiTheme.dp(c, 6), StreamingUiTheme.dp(c, 6)
            )
            val label = TextView(c).apply {
                text = "Match Credit : ${s.credits}"
                setTextColor(Color.WHITE)
                textSize = 13f
                typeface = StreamingUiTheme.ROBOTO_BOLD
                gravity = Gravity.START
            }
            val row = LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                val buy = TextView(c).apply {
                    text = "Buy Credit"
                    setTextColor(Color.BLACK)
                    textSize = 12f
                    typeface = StreamingUiTheme.ROBOTO_BOLD
                    gravity = Gravity.CENTER
                    // XML: LinearLayout bg=@drawable/bg_buy_credit (solid #B8860B, r16)
                    background = ContextCompat.getDrawable(c, com.duja.uiboilerplate.R.drawable.bg_buy_credit)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, StreamingUiTheme.dp(c, 30)
                    )
                    setPadding(StreamingUiTheme.dp(c, 12), 0, StreamingUiTheme.dp(c, 12), 0)
                }
                // XML: ImageView 30dp, padding 6dp, src=@drawable/ic_refresh,
                // bg=@drawable/bg_refresh_btn (oval #44000000, stroke #66FFFFFF), marginStart 6dp.
                val refresh = ImageView(c).apply {
                    setImageDrawable(ContextCompat.getDrawable(c, com.duja.uiboilerplate.R.drawable.ic_refresh))
                    background = ContextCompat.getDrawable(c, com.duja.uiboilerplate.R.drawable.bg_refresh_btn)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    contentDescription = "Refresh Credits"
                    isClickable = false
                    isFocusable = false
                    setPadding(
                        StreamingUiTheme.dp(c, 6), StreamingUiTheme.dp(c, 6),
                        StreamingUiTheme.dp(c, 6), StreamingUiTheme.dp(c, 6)
                    )
                    layoutParams = LinearLayout.LayoutParams(
                        StreamingUiTheme.dp(c, 30), StreamingUiTheme.dp(c, 30)
                    ).apply { marginStart = StreamingUiTheme.dp(c, 6) }
                }
                addView(buy)
                addView(refresh)
            }.apply {
                // assign params explicitly (layoutParams is null before addView)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = StreamingUiTheme.dp(c, 4) }
            }
            addView(label)
            addView(row)
        }
    }

    fun exitChip(c: Context, onClick: (() -> Unit)? = null): TextView = TextView(c).apply {
        text = "Exit"
        setTextColor(Color.WHITE)
        textSize = 13f
        gravity = Gravity.CENTER
        isClickable = false
        background = StreamingUiTheme.pillBg(StreamingUiTheme.HALF_CLEAR_BLACK, Color.WHITE, 1, 16)
        layoutParams = FrameLayout.LayoutParams(StreamingUiTheme.dp(c, 72), StreamingUiTheme.dp(c, 32))
        if (onClick != null) {
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
    }
}
