package com.duja.uiboilerplate.feature.stream.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Factory pattern — builds the top control cluster.
 * Portrait: vertical 2-row grid pinned top-end.
 * Landscape: horizontal bar (2-row grid + GO LIVE + bitrate) centred top.
 * No click listeners in preview (layout + colors only).
 */
object StreamingTopControls {

    private fun pill(c: Context, s: StreamUiState, text: String, ready: Boolean, wDp: Int): TextView {
        val fill = if (ready) StreamingUiTheme.GREEN_SET else StreamingUiTheme.RED_UNSET
        val fg = if (ready) Color.BLACK else Color.WHITE
        return StreamingUiTheme.gridPill(c, text, fill, fg, wDp)
    }

    /** Two rows of pills: row1 Club/Web/Menu + row2 Match/Stream/Resolution. Menu pill is clickable (preview: toggles orientation).
     * Sizes/gaps mirror XML exactly: portrait 90/110/100dp pills, 40dp high, 6dp gaps, 8dp row gap;
     * landscape 32dp high, 4dp row gap (layout-land/). */
    fun gridRows(
        c: Context, s: StreamUiState, hDp: Int = 40,
        onMenuClick: (() -> Unit)? = null, rowGapDp: Int = 8,
        onClubClick: (() -> Unit)? = null, onScoreClick: (() -> Unit)? = null,
        onMatchClick: (() -> Unit)? = null, onStreamClick: (() -> Unit)? = null,
        onResolutionClick: (() -> Unit)? = null
    ): LinearLayout {
        val colW = mapOf("club" to 90, "score" to 110, "menu" to 100)
        val gap = 6
        return LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            isClickable = false
            isFocusable = false
            val row1 = LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(pill(c, s, s.clubLabel, s.clubReady, colW.getValue("club")).apply {
                    layoutParams.height = StreamingUiTheme.dp(c, hDp)
                    (layoutParams as LinearLayout.LayoutParams).marginEnd = StreamingUiTheme.dp(c, gap)
                    if (onClubClick != null) {
                        isClickable = true; isFocusable = true
                        setOnClickListener { onClubClick() }
                    }
                })
                addView(pill(c, s, s.scoreLabel, s.scoreReady, colW.getValue("score")).apply {
                    layoutParams.height = StreamingUiTheme.dp(c, hDp)
                    (layoutParams as LinearLayout.LayoutParams).marginEnd = StreamingUiTheme.dp(c, gap)
                    if (onScoreClick != null) {
                        isClickable = true; isFocusable = true
                        setOnClickListener { onScoreClick() }
                    }
                })
                // Menu is always white (forced in code, see app.html §5.2)
                addView(StreamingUiTheme.gridPill(c, "Menu ▼", Color.WHITE, Color.BLACK, colW.getValue("menu")).apply {
                    layoutParams.height = StreamingUiTheme.dp(c, hDp)
                    (layoutParams as LinearLayout.LayoutParams).marginEnd = 0
                    if (onMenuClick != null) {
                        isClickable = true
                        isFocusable = true
                        setOnClickListener { onMenuClick() }
                    }
                })
            }
            val row2 = LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(pill(c, s, s.matchLabel, s.matchReady, colW.getValue("club")).apply {
                    layoutParams.height = StreamingUiTheme.dp(c, hDp)
                    (layoutParams as LinearLayout.LayoutParams).marginEnd = StreamingUiTheme.dp(c, gap)
                    if (onMatchClick != null) {
                        isClickable = true; isFocusable = true
                        setOnClickListener { onMatchClick() }
                    }
                })
                addView(pill(c, s, s.streamLabel, s.streamReady, colW.getValue("score")).apply {
                    layoutParams.height = StreamingUiTheme.dp(c, hDp)
                    (layoutParams as LinearLayout.LayoutParams).marginEnd = StreamingUiTheme.dp(c, gap)
                    if (onStreamClick != null) {
                        isClickable = true; isFocusable = true
                        setOnClickListener { onStreamClick() }
                    }
                })
                addView(pill(c, s, s.resolutionLabel, true, colW.getValue("menu")).apply {
                    layoutParams.height = StreamingUiTheme.dp(c, hDp)
                    (layoutParams as LinearLayout.LayoutParams).marginEnd = 0
                    if (onResolutionClick != null) {
                        isClickable = true; isFocusable = true
                        setOnClickListener { onResolutionClick() }
                    }
                })
            }
            // NOTE: must assign LayoutParams explicitly — row1.layoutParams is null before
            // addView, so a "(layoutParams as? ...)?.bottomMargin = ..." cast is a silent no-op.
            row1.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = StreamingUiTheme.dp(c, rowGapDp) }
            addView(row1)
            addView(row2)
        }
    }

    /** GO LIVE button (white, bold, 22sp — runtime value set by updateStreamButtonUI()) +
     * bitrate log box present but alpha 0 idle (fades in when live), as in old XML. */
    fun goLiveCluster(c: Context, s: StreamUiState): LinearLayout {
        return LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isClickable = false
            isFocusable = false
            val goLive = TextView(c).apply {
                text = if (s.isLive) "■\nSTOP" else "▶\nGO LIVE"
                setTextColor(Color.BLACK)
                textSize = 22f // old runtime: updateStreamButtonUI() sets 22sp (XML declares 18sp)
                typeface = StreamingUiTheme.ROBOTO_BOLD
                gravity = Gravity.CENTER
                isClickable = false
                isFocusable = false
                background = StreamingUiTheme.pillBg(Color.WHITE, Color.WHITE, 2, 18)
                layoutParams = LinearLayout.LayoutParams(
                    StreamingUiTheme.dp(c, 120), StreamingUiTheme.dp(c, 72)
                )
            }
            val bitrate = TextView(c).apply {
                text = if (StreamingUiTheme.PREVIEW_SHOW_HIDDEN_VIEWS) StreamingUiTheme.PREVIEW_BITRATE_SAMPLE else ""
                setTextColor(Color.WHITE)
                textSize = 12f
                gravity = Gravity.BOTTOM or Gravity.START
                background = StreamingUiTheme.pillBg(StreamingUiTheme.HALF_CLEAR_BLACK, StreamingUiTheme.HALF_CLEAR_BLACK, 0, 2)
                layoutParams = LinearLayout.LayoutParams(
                    StreamingUiTheme.dp(c, 104), StreamingUiTheme.dp(c, 84)
                ).apply { marginStart = StreamingUiTheme.dp(c, 8) }
                setPadding(
                    StreamingUiTheme.dp(c, 5), StreamingUiTheme.dp(c, 5),
                    StreamingUiTheme.dp(c, 5), StreamingUiTheme.dp(c, 5)
                )
                alpha = if (StreamingUiTheme.PREVIEW_SHOW_HIDDEN_VIEWS) 1f else 0f // idle alpha 0; preview flag shows it
            }
            addView(goLive)
            addView(bitrate)
        }
    }

    /** Portrait placement: grid pinned top-end. Top gap reduced 32→8dp per user feedback
     * (old XML uses 32dp; landscape uses 5dp). End margin stays XML-exact 16dp. */
    fun portraitTopGrid(
        c: Context, s: StreamUiState, onMenuClick: (() -> Unit)? = null,
        onClubClick: (() -> Unit)? = null, onScoreClick: (() -> Unit)? = null,
        onMatchClick: (() -> Unit)? = null, onStreamClick: (() -> Unit)? = null,
        onResolutionClick: (() -> Unit)? = null
    ): FrameLayout {
        return FrameLayout(c).apply {
            isClickable = false
            addView(gridRows(
                c, s, 40, onMenuClick, 8,
                onClubClick, onScoreClick, onMatchClick, onStreamClick, onResolutionClick
            ).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.TOP or Gravity.END
                    topMargin = StreamingUiTheme.dp(c, 16)
                    marginEnd = StreamingUiTheme.dp(c, 16)
                }
            })
            // tv_bitrate_log (present; normally alpha 0 idle — fades in when live).
            // Preview flag shows it with sample lines. XML 140x84dp under grid
            // (top = 16+88+6 = 110dp after top-gap tweak), HALF_CLEAR_BLACK, white 12sp, maxLines 4.
            addView(TextView(c).apply {
                text = if (StreamingUiTheme.PREVIEW_SHOW_HIDDEN_VIEWS) StreamingUiTheme.PREVIEW_BITRATE_SAMPLE else ""
                setTextColor(Color.WHITE)
                textSize = 12f
                gravity = Gravity.TOP or Gravity.END
                maxLines = 4
                includeFontPadding = false
                background = StreamingUiTheme.pillBg(StreamingUiTheme.HALF_CLEAR_BLACK, StreamingUiTheme.HALF_CLEAR_BLACK, 0, 2)
                setPadding(
                    StreamingUiTheme.dp(c, 5), StreamingUiTheme.dp(c, 5),
                    StreamingUiTheme.dp(c, 5), StreamingUiTheme.dp(c, 5)
                )
                layoutParams = FrameLayout.LayoutParams(
                    StreamingUiTheme.dp(c, 140), StreamingUiTheme.dp(c, 84)
                ).apply {
                    gravity = Gravity.TOP or Gravity.END
                    topMargin = StreamingUiTheme.dp(c, 110)
                    marginEnd = StreamingUiTheme.dp(c, 16)
                }
                alpha = if (StreamingUiTheme.PREVIEW_SHOW_HIDDEN_VIEWS) 1f else 0f
                isClickable = false
                isFocusable = false
            })
        }
    }
}
