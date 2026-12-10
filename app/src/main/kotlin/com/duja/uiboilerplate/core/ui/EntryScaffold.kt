package com.duja.uiboilerplate.core.ui

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import com.duja.uiboilerplate.R

/**
 * Strategy — shared entry-screen scaffold (identical in OnBoardingActivity
 * and SystemCheckActivity): brand block + scrollable content card on top,
 * pinned bottom bar. Portrait = stacked; landscape = brand left (0.42) /
 * content right (0.58) split. Content width capped at 420dp.
 */
object EntryScaffold {

    fun build(
        c: Context,
        isLandscape: Boolean,
        compact: Boolean,
        title: String,
        description: String,
        topContent: View?,
        bottomContent: View?,
        pinBottom: Boolean = true,
        brandEmphasis: Boolean = false
    ): View {
        val padH = if (isLandscape) 20 else if (compact) 18 else 24
        val padV = if (isLandscape) 12 else if (compact) 12 else 20
        val contentW = contentWidth(c, padH)
        val brand = brandPanel(c, isLandscape, compact, title, description, brandEmphasis)

        return if (isLandscape) {
            LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                background = UiTheme.entryGradientBg()
                setPadding(UiTheme.dp(c, padH), UiTheme.dp(c, padV), UiTheme.dp(c, padH), UiTheme.dp(c, padV))
                // left brand scroll (weight 0.42)
                val leftScroll = ScrollView(c).apply {
                    isFillViewport = true
                    addView(LinearLayout(c).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER_VERTICAL
                        addView(brand.apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { gravity = Gravity.CENTER_HORIZONTAL }
                        })
                    })
                }
                addView(leftScroll, LinearLayout.LayoutParams(0, -1, 0.42f))
                // right content+bottom scroll (weight 0.58), vertically centred
                val rightW = rightPaneWidth(c, padH)
                val rightCol = LinearLayout(c).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER_HORIZONTAL
                    topContent?.let {
                        it.layoutParams = LinearLayout.LayoutParams(rightW, -2)
                        addView(it)
                    }
                    bottomContent?.let {
                        it.layoutParams = LinearLayout.LayoutParams(rightW, -2).apply {
                            topMargin = UiTheme.dp(c, 8)
                        }
                        addView(it)
                    }
                }
                val rightScroll = ScrollView(c).apply {
                    isFillViewport = true
                    addView(LinearLayout(c).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER_VERTICAL
                        addView(rightCol.apply {
                            layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                                gravity = Gravity.CENTER_HORIZONTAL
                            }
                            setPadding(0, 0, 0, 0)
                        })
                    })
                }
                addView(rightScroll, LinearLayout.LayoutParams(0, -1, 0.58f))
            }
        } else {
            LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                background = UiTheme.entryGradientBg()
                setPadding(UiTheme.dp(c, padH), UiTheme.dp(c, padV), UiTheme.dp(c, padH), UiTheme.dp(c, padV))
                val topScroll = ScrollView(c).apply {
                    isFillViewport = true
                    isVerticalScrollBarEnabled = false
                    val col = LinearLayout(c).apply {
                        orientation = LinearLayout.VERTICAL
                        // Vertically centred in the fill-viewport scroll area
                        // (matches old captures: brand+card centred, button pinned).
                        gravity = Gravity.CENTER_VERTICAL
                        addView(brand.apply {
                            layoutParams = LinearLayout.LayoutParams(contentW, -2).apply {
                                gravity = Gravity.CENTER_HORIZONTAL
                            }
                        })
                        topContent?.let {
                            it.layoutParams = LinearLayout.LayoutParams(contentW, -2).apply {
                                gravity = Gravity.CENTER_HORIZONTAL
                            }
                            addView(it)
                        }
                        if (!pinBottom) bottomContent?.let {
                            it.layoutParams = LinearLayout.LayoutParams(contentW, -2).apply {
                                gravity = Gravity.CENTER_HORIZONTAL
                                topMargin = UiTheme.dp(c, 8)
                            }
                            addView(it)
                        }
                    }
                    addView(col)
                }
                addView(topScroll, LinearLayout.LayoutParams(-1, 0, 1f))
                if (pinBottom) bottomContent?.let {
                    it.layoutParams = LinearLayout.LayoutParams(contentW, -2).apply {
                        gravity = Gravity.CENTER_HORIZONTAL
                        topMargin = UiTheme.dp(c, 8)
                    }
                    addView(it)
                }
            }
        }
    }

    private fun brandPanel(
        c: Context, isLandscape: Boolean, compact: Boolean, title: String, description: String,
        emphasis: Boolean = false
    ): LinearLayout {
        // Emphasis (splash/welcome): bigger logo/type so the brand fills the
        // screen instead of floating small in empty space (user request).
        val logoH = when {
            emphasis && isLandscape -> 128
            emphasis && compact -> 120
            emphasis -> 168
            isLandscape -> 84
            compact -> 88
            else -> 112
        }
        val titleSp = when {
            emphasis && isLandscape -> 26f
            emphasis && compact -> 26f
            emphasis -> 30f
            isLandscape -> 20f
            compact -> 21f
            else -> 24f
        }
        val descSp = when {
            emphasis && isLandscape -> 14f
            emphasis -> 15f
            isLandscape -> 12.5f
            compact -> 13f
            else -> 13.5f
        }
        return LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            addView(ImageView(c).apply {
                setImageResource(R.drawable.logo_duja_transparent)
                scaleType = ImageView.ScaleType.FIT_CENTER
                layoutParams = LinearLayout.LayoutParams(
                    UiTheme.dp(c, logoH * 880 / 680), UiTheme.dp(c, logoH)
                ).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    bottomMargin = UiTheme.dp(c, when {
                        emphasis && isLandscape -> 16
                        emphasis -> 20
                        isLandscape -> 10
                        compact -> 8
                        else -> 14
                    })
                }
            })
            addView(UiTheme.brandTitle(c, title, titleSp).apply {
                setPadding(0, 0, 0, UiTheme.dp(c, if (isLandscape) 4 else 6))
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                }
            })
            addView(UiTheme.brandDescription(c, description, descSp).apply {
                layoutParams = LinearLayout.LayoutParams(-2, -2).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    bottomMargin = UiTheme.dp(c, when {
                        emphasis && isLandscape -> 0
                        emphasis -> 24
                        isLandscape -> 0
                        compact -> 14
                        else -> 20
                    })
                }
            })
        }
    }

    private fun contentWidth(c: Context, padHDp: Int): Int {
        val screenW = c.resources.displayMetrics.widthPixels
        return minOf(UiTheme.dp(c, 420), screenW - 2 * UiTheme.dp(c, padHDp))
    }

    private fun rightPaneWidth(c: Context, padHDp: Int): Int {
        val screenW = c.resources.displayMetrics.widthPixels
        val pane = (screenW - 2 * UiTheme.dp(c, padHDp)) * 58 / 100
        return minOf(UiTheme.dp(c, 420), pane)
    }
}
