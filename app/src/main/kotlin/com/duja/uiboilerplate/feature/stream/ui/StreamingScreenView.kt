package com.duja.uiboilerplate.feature.stream.ui

import android.content.Context
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout

/**
 * Strategy pattern — one composer, two layout strategies.
 * Portrait: stacked (top-end grid, right rail, bottom row AF·Mic·Overlay, credit; no scorebug).
 * Landscape: top-centre bar (grid + GO LIVE), bottom-left row, mid-left credit, right rail.
 * Camera/backdrop = light-blue placeholder (no camera in this preview phase).
 * Scorebug hidden in preview (viewer-only layer, see app.html § Ads & HUD).
 * Only Menu pill is clickable (toggles orientation); everything else is layout + colors only.
 */
object StreamingScreenView {

    private const val LIGHT_BLUE_BG = 0xFFADD8E6.toInt()

    fun build(
        c: Context,
        s: StreamUiState,
        isLandscape: Boolean,
        onMenuClick: (() -> Unit)? = null,
        onClubClick: (() -> Unit)? = null,
        onScoreClick: (() -> Unit)? = null,
        onMatchClick: (() -> Unit)? = null,
        onStreamClick: (() -> Unit)? = null,
        onResolutionClick: (() -> Unit)? = null,
        onExitClick: (() -> Unit)? = null,
        onOverlayCentreClick: (() -> Unit)? = null
    ): FrameLayout {
        return if (isLandscape) landscape(
            c, s, onMenuClick, onClubClick, onScoreClick, onMatchClick,
            onStreamClick, onResolutionClick, onExitClick, onOverlayCentreClick
        ) else portrait(
            c, s, onMenuClick, onClubClick, onScoreClick, onMatchClick,
            onStreamClick, onResolutionClick, onExitClick, onOverlayCentreClick
        )
    }

    private fun portrait(
        c: Context, s: StreamUiState, onMenuClick: (() -> Unit)?,
        onClubClick: (() -> Unit)?, onScoreClick: (() -> Unit)?,
        onMatchClick: (() -> Unit)?, onStreamClick: (() -> Unit)?,
        onResolutionClick: (() -> Unit)?, onExitClick: (() -> Unit)?,
        onOverlayCentreClick: (() -> Unit)?
    ): FrameLayout {
        val dp = { v: Int -> StreamingUiTheme.dp(c, v) }
        return FrameLayout(c).apply {
            setBackgroundColor(LIGHT_BLUE_BG)
            // camera placeholder (light blue)
            addView(StreamingUiTheme.cameraPlaceholder(c))
            // top-end 2-row grid
            addView(StreamingTopControls.portraitTopGrid(
                c, s, onMenuClick, onClubClick, onScoreClick,
                onMatchClick, onStreamClick, onResolutionClick
            ).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, dp(220)
                )
            })
            // right zoom rail
            addView(StreamingZoomRail.pinnedRight(c, s, endMarginDp = 32).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
                ).apply { topMargin = dp(210) ; bottomMargin = dp(190) }
            })
            // bottom row: AF · Mic · [◀ Overlay ▶] (above GO LIVE, XML: bottom-to-top of GO LIVE + 8dp)
            addView(StreamingBottomControls.bottomRow(c, s, onOverlayCentreClick = onOverlayCentreClick).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.BOTTOM or Gravity.END
                    bottomMargin = dp(144)
                    marginEnd = dp(12)
                }
            })
            // GO LIVE portrait bottom-end — XML: 120x72dp, TWO lines (▶ / GO LIVE), bottom margin 64.
            // Text 22sp: runtime override in updateStreamButtonUI() (XML declares 18sp).
            addView(android.widget.TextView(c).apply {
                text = "▶\nGO LIVE"
                setTextColor(android.graphics.Color.BLACK)
                textSize = 22f // runtime 22sp (updateStreamButtonUI), not XML 18sp
                typeface = StreamingUiTheme.ROBOTO_BOLD
                gravity = Gravity.CENTER
                maxLines = 2
                setLineSpacing(0f, 0.9f)
                background = StreamingUiTheme.pillBg(android.graphics.Color.WHITE, android.graphics.Color.WHITE, 2, 14)
                layoutParams = FrameLayout.LayoutParams(dp(120), dp(72)).apply {
                    gravity = Gravity.BOTTOM or Gravity.END
                    bottomMargin = dp(64)
                    marginEnd = dp(12)
                }
            })
            // Portrait bottom cluster (user layout):
            //  - Exit: bottom-left CORNER (12dp start / 12dp bottom).
            //  - Credit box: immediately LEFT of GO LIVE (same 64dp base as GO LIVE;
            //    end margin = 12 (GO LIVE end) + 120 (GO LIVE width) + 8 gap = 140dp).
            addView(StreamingCreditExit.creditBox(c, s).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.BOTTOM or Gravity.END
                    bottomMargin = dp(64)
                    marginEnd = dp(140)
                }
            })
            addView(StreamingCreditExit.exitChip(c, onExitClick).apply {
                layoutParams = (layoutParams as FrameLayout.LayoutParams).apply {
                    gravity = Gravity.BOTTOM or Gravity.START
                    bottomMargin = dp(24)
                    marginStart = dp(12)
                }
            })
        }
    }

    private fun landscape(
        c: Context, s: StreamUiState, onMenuClick: (() -> Unit)?,
        onClubClick: (() -> Unit)?, onScoreClick: (() -> Unit)?,
        onMatchClick: (() -> Unit)?, onStreamClick: (() -> Unit)?,
        onResolutionClick: (() -> Unit)?, onExitClick: (() -> Unit)?,
        onOverlayCentreClick: (() -> Unit)?
    ): FrameLayout {
        val dp = { v: Int -> StreamingUiTheme.dp(c, v) }
        return FrameLayout(c).apply {
            setBackgroundColor(LIGHT_BLUE_BG)
            addView(StreamingUiTheme.cameraPlaceholder(c))
            // top-centre bar: grid + GO LIVE + bitrate log (present, alpha 0 idle — as in old XML)
            val topBar = LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(StreamingTopControls.gridRows(
                    c, s, 32, onMenuClick, rowGapDp = 4,
                    onClubClick = onClubClick, onScoreClick = onScoreClick,
                    onMatchClick = onMatchClick, onStreamClick = onStreamClick,
                    onResolutionClick = onResolutionClick
                ))
                addView(StreamingTopControls.goLiveCluster(c, s).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { marginStart = dp(8) } // XML landscape: 8dp after grid
                })
            }
            addView(topBar.apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                    topMargin = dp(5) // XML layout-land top_controls_bar marginTop=5dp
                }
            })
            // credit mid-left
            addView(StreamingCreditExit.creditBox(c, s).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.CENTER_VERTICAL or Gravity.START
                    marginStart = dp(20)
                }
            })
            // Exit on the SAME line as the Overlay row, immediately left of the Overlay pill
            // (row baseline kept at 64dp; row start = 20 + 72 (Exit) + 8 gap = 100dp).
            addView(StreamingCreditExit.exitChip(c, onExitClick).apply {
                layoutParams = (layoutParams as FrameLayout.LayoutParams).apply {
                    gravity = Gravity.BOTTOM or Gravity.START
                    bottomMargin = dp(64)
                    marginStart = dp(20)
                }
            })
            // bottom-left control row on Exit's line (landscape order: Overlay · Mic · AF)
            addView(StreamingBottomControls.bottomRow(
                c, s, isLandscape = true, onOverlayCentreClick = onOverlayCentreClick
            ).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.BOTTOM or Gravity.START
                    bottomMargin = dp(64)
                    marginStart = dp(100)
                }
            })
            // right zoom rail (landscape only, user request): track height
            // reduced BY 25% (220 -> 165dp, i.e. keep 75%) and moved right
            // by 25% (end margin 120 -> 90dp). Portrait rail unchanged.
            addView(StreamingZoomRail.pinnedRight(c, s, endMarginDp = 90, trackHeightDp = 165))
        }
    }
}
