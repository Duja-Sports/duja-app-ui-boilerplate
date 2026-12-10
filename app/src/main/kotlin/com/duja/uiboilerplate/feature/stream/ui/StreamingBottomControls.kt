package com.duja.uiboilerplate.feature.stream.ui

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Bottom control row: icons on AF/Mic (ic_focus / ic_mic_on, as in XML).
 * Order differs by orientation (XML constraints):
 *  - Portrait:  AF · Mic · [◀ Overlay ▶]
 *  - Landscape: [◀ Overlay ▶] · Mic · AF
 * Ext Cam present but GONE (shown only when a USB camera is connected),
 * No listeners — layout + colors only.
 */
object StreamingBottomControls {

    fun overlayPill(c: Context, onCentreClick: (() -> Unit)? = null): LinearLayout {
        return LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isClickable = false
            background = StreamingUiTheme.pillBg(StreamingUiTheme.HALF_CLEAR_BLACK, 0x66FFFFFF, 1, 16)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, StreamingUiTheme.dp(c, 32)
            )
            val prev = TextView(c).apply {
                text = "◀"
                setTextColor(Color.WHITE)
                textSize = 14f
                gravity = Gravity.CENTER
                setPadding(StreamingUiTheme.dp(c, 8), 0, StreamingUiTheme.dp(c, 8), 0)
            }
            val mid = TextView(c).apply {
                text = "Overlay"
                setTextColor(Color.WHITE)
                textSize = 12f
                typeface = StreamingUiTheme.ROBOTO_BOLD
                gravity = Gravity.CENTER
                setPadding(StreamingUiTheme.dp(c, 7), 0, StreamingUiTheme.dp(c, 7), 0)
                if (onCentreClick != null) {
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { onCentreClick() }
                }
            }
            val next = TextView(c).apply {
                text = "▶"
                setTextColor(Color.WHITE)
                textSize = 14f
                gravity = Gravity.CENTER
                setPadding(StreamingUiTheme.dp(c, 8), 0, StreamingUiTheme.dp(c, 8), 0)
            }
            addView(prev)
            addView(StreamingUiTheme.divider(c))
            addView(mid)
            addView(StreamingUiTheme.divider(c))
            addView(next)
        }
    }

    /** Full bottom row. Icons mirror XML: AF=ic_focus, Mic=ic_mic_on.
     * Ext Cam (USB) is present but GONE — positioned before AF in portrait,
     * after AF in landscape, exactly like the XML constraints. */
    fun bottomRow(
        c: Context, s: StreamUiState, isLandscape: Boolean = false,
        onOverlayCentreClick: (() -> Unit)? = null
    ): LinearLayout {
        val extCam = StreamingUiTheme.chip(
            c, "Ext Cam", StreamingUiTheme.HALF_CLEAR_BLACK, Color.WHITE,
            iconRes = com.duja.uiboilerplate.R.drawable.ic_usb_camera
        ).apply {
            visibility = if (StreamingUiTheme.PREVIEW_SHOW_HIDDEN_VIEWS) {
                android.view.View.VISIBLE // preview: show to judge look
            } else {
                android.view.View.GONE // production: shown only when USB camera connected
            }
            contentDescription = "Toggle External USB Camera"
        }
        val afChip = StreamingUiTheme.chip(
            c, s.focusLabel, StreamingUiTheme.GREEN_MIC_AF, Color.BLACK,
            iconRes = com.duja.uiboilerplate.R.drawable.ic_focus
        )
        val micChip = StreamingUiTheme.chip(
            c, s.micLabel, StreamingUiTheme.GREEN_MIC_AF, Color.BLACK,
            iconRes = com.duja.uiboilerplate.R.drawable.ic_mic_on
        )
        val pill = overlayPill(c, onOverlayCentreClick)
        return LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isClickable = false
            if (isLandscape) {
                // layout-land: pill(start) -> Mic -> AF -> ExtCam(end)
                pill.apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = StreamingUiTheme.dp(c, 4) }
                afChip.apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = StreamingUiTheme.dp(c, 4) }
                extCam.apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = 0 }
                addView(pill)
                addView(micChip)
                addView(afChip)
                addView(extCam)
            } else {
                // layout (portrait): ExtCam -> AF -> Mic -> pill(end, above GO LIVE)
                pill.apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = 0 }
                addView(extCam)
                addView(afChip)
                addView(micChip)
                addView(pill)
            }
        }
    }
}
