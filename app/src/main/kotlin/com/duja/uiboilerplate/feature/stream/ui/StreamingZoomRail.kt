package com.duja.uiboilerplate.feature.stream.ui

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.duja.uiboilerplate.R

/**
 * Right-edge zoom rail: "1.0x" badge + vertical track.
 * Static preview (no slider interaction, no camera zoom wiring yet).
 */
object StreamingZoomRail {

    fun badge(c: Context, s: StreamUiState): TextView = TextView(c).apply {
        text = s.zoomLabel
        setTextColor(StreamingUiTheme.APP_BLUE)
        textSize = 12f
        typeface = StreamingUiTheme.ROBOTO_BOLD
        gravity = Gravity.CENTER
        isClickable = false
        setPadding(
            StreamingUiTheme.dp(c, 8), StreamingUiTheme.dp(c, 3),
            StreamingUiTheme.dp(c, 8), StreamingUiTheme.dp(c, 3)
        )
        background = StreamingUiTheme.pillBg(0xCC222222.toInt(), 0x66FFFFFF, 1, 12)
    }

    /**
     * Vertical track with the real zoom-thumb vector (ic_camera_zoom_thumb:
     * dark circle, cyan ring, magnifier + plus). The drawable's inner group is
     * counter-rotated -90deg for the old Material vertical slider, so rotate
     * the ImageView +90deg to present the magnifier handle upright (SE).
     * Blue segment fills from the bottom up to the thumb (static 1.0x preview).
     */
    fun track(c: Context, wDp: Int = 5, hDp: Int = 220): FrameLayout {
        val dp = { v: Int -> StreamingUiTheme.dp(c, v) }
        // Filled segment + thumb offset scale with track height (220dp default
        // geometry: 64dp fill, thumb 46dp from bottom; landscape passes 165dp).
        val fillHDp = (hDp * 64 / 220).coerceIn(8, hDp)
        val thumbBottomDp = hDp * 46 / 220
        return FrameLayout(c).apply {
            isClickable = false
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(hDp))
            // rail
            addView(android.view.View(c).apply {
                setBackgroundColor(Color.GRAY)
                layoutParams = FrameLayout.LayoutParams(dp(wDp), dp(hDp)).apply {
                    gravity = Gravity.CENTER
                }
            })
            // active (filled) segment, bottom -> thumb
            addView(android.view.View(c).apply {
                setBackgroundColor(StreamingUiTheme.APP_BLUE)
                layoutParams = FrameLayout.LayoutParams(dp(wDp), dp(fillHDp)).apply {
                    gravity = Gravity.CENTER_HORIZONTAL or Gravity.BOTTOM
                }
            })
            // thumb icon
            addView(ImageView(c).apply {
                setImageResource(R.drawable.ic_camera_zoom_thumb)
                scaleType = ImageView.ScaleType.FIT_CENTER
                rotation = 90f
                layoutParams = FrameLayout.LayoutParams(dp(36), dp(36)).apply {
                    gravity = Gravity.CENTER_HORIZONTAL or Gravity.BOTTOM
                    bottomMargin = dp(thumbBottomDp)
                }
            })
        }
    }

    /**
     * Pinned toward right edge; [endMarginDp] moves it left (portrait 32dp;
     * landscape 90dp after user request: moved right by 25% from 120dp).
     * [trackHeightDp] 220 default (portrait); landscape passes 165dp
     * (height reduced by 25% — kept at 75% — user request, landscape only).
     */
    fun pinnedRight(
        c: Context, s: StreamUiState, endMarginDp: Int = 20, trackHeightDp: Int = 220
    ): FrameLayout {
        return FrameLayout(c).apply {
            isClickable = false
            val col = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                isClickable = false
                addView(badge(c, s))
                addView(track(c, hDp = trackHeightDp))
            }
            addView(col.apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
                ).apply { gravity = Gravity.CENTER_VERTICAL or Gravity.END
                    marginEnd = StreamingUiTheme.dp(c, endMarginDp) }
            })
        }
    }
}
