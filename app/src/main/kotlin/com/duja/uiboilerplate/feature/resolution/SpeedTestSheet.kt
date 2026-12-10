package com.duja.uiboilerplate.feature.resolution

import android.app.Activity
import android.app.Dialog
import android.content.res.Configuration
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.duja.uiboilerplate.core.ui.SheetKit
import com.duja.uiboilerplate.core.ui.SpeedGaugeView
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * SpeedTestDialog rebuilt in Kotlin, layout only (+ speed_test_dialog.xml).
 * Chrome matches ResolutionSheet (user request, both orientations):
 * SheetKit.sheetRoot, title left + Done/Cancel pill top-right, divider
 * under the header, sheet padding 16/16/16/12, wrap-content height (no
 * fixed-height window / scroll area — content fits both orientations).
 * Portrait: gauge stacked over full-width recommendation card (divider
 * between). Landscape: gauge left / card right with a full-height
 * vertical divider (running state: gauge only, centred).
 * COMPLETE = 44.1 Mbps / 1080p card / Done. RUNNING = 0.0 / Warming up / Cancel.
 * Only dp-based tweak: short landscape (<400dp tall) shrinks gauge + value.
 */
object SpeedTestSheet {

    enum class State { RUNNING, COMPLETE }

    fun show(act: Activity, state: State = State.COMPLETE): Dialog {
        val c = act
        val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val complete = state == State.COMPLETE
        val shortLand = landscape && c.resources.configuration.screenHeightDp < 400
        var dlg: Dialog? = null

        val root = SheetKit.sheetRoot(c, padDp = 16).apply {
            setPadding(
                UiTheme.dp(c, 16), UiTheme.dp(c, 16),
                UiTheme.dp(c, 16), UiTheme.dp(c, 12)
            )
        }
        root.addView(
            SheetKit.headerTitleCancel(
                c, "⚡ UPLOAD SPEED TEST",
                pillText = if (complete) "Done" else "Cancel"
            ) { dlg?.dismiss() }
        )
        root.addView(TextView(c).apply {
            text = "Powered by Cloudflare"
            setTextColor(0x55FFFFFF)
            textSize = 9f
            setPadding(0, UiTheme.dp(c, 2), 0, UiTheme.dp(c, 8))
        })
        root.addView(SheetKit.divider(c, bottomMarginDp = 8))

        val gaugeCol = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            addView(FrameLayout(c).apply {
                layoutParams = LinearLayout.LayoutParams(
                    UiTheme.dp(c, if (shortLand) 140 else 170),
                    UiTheme.dp(c, if (shortLand) 72 else 100)
                ).apply { gravity = Gravity.CENTER_HORIZONTAL }
                addView(SpeedGaugeView(c, if (complete) 30f else 0f, strokeDp = 10f, dotRadiusDp = 4f, needleWidthDp = 2.5f).apply {
                    layoutParams = FrameLayout.LayoutParams(-1, -1)
                })
            })
            addView(TextView(c).apply {
                text = if (complete) "44.1" else "0.0"
                setTextColor(Color.WHITE)
                textSize = if (shortLand) 26f else 32f
                typeface = UiTheme.ROBOTO_CONDENSED_BOLD
                gravity = Gravity.CENTER_HORIZONTAL
            })
            addView(TextView(c).apply {
                text = "Mbps  ↑ Upload"
                setTextColor(UiTheme.SHEET_TEXT_DIM)
                textSize = 10f
                gravity = Gravity.CENTER_HORIZONTAL
            })
            addView(TextView(c).apply {
                text = if (complete) "✅ Test complete" else "⏳ Warming up..."
                setTextColor(UiTheme.SHEET_TEXT_SEC)
                textSize = 10f
                gravity = Gravity.CENTER_HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiTheme.dp(c, 2) }
            })
            if (complete) addView(TextView(c).apply {
                text = "↻ Retest"
                setTextColor(0x88FFFFFF.toInt())
                textSize = 10f
                gravity = Gravity.CENTER
                background = UiTheme.roundedBg(c, UiTheme.SURFACE_MED, 12)
                setPadding(UiTheme.dp(c, 12), UiTheme.dp(c, 4), UiTheme.dp(c, 12), UiTheme.dp(c, 4))
                layoutParams = LinearLayout.LayoutParams(-2, -2).apply {
                    gravity = Gravity.CENTER_HORIZONTAL; topMargin = UiTheme.dp(c, 6)
                }
                isClickable = true
            })
        }

        val card = if (complete) LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = UiTheme.roundedBg(c, 0x18FFFFFF, 8)
            setPadding(UiTheme.dp(c, 10), UiTheme.dp(c, 12), UiTheme.dp(c, 10), UiTheme.dp(c, 12))
            addView(TextView(c).apply {
                text = "RECOMMENDED"
                setTextColor(0x66FFFFFF)
                textSize = 8f
                letterSpacing = 0.15f
                gravity = Gravity.CENTER_HORIZONTAL
            })
            addView(TextView(c).apply {
                text = "1080p"
                setTextColor(0xFF4CAF50.toInt())
                textSize = 28f
                typeface = UiTheme.ROBOTO_BOLD
                gravity = Gravity.CENTER_HORIZONTAL
            })
            addView(TextView(c).apply {
                text = "44.1 Mbps — Excellent for Full HD"
                setTextColor(0x99FFFFFF.toInt())
                textSize = 9f
                gravity = Gravity.CENTER_HORIZONTAL
            })
        } else null

        if (landscape) {
            val body = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
            body.addView(gaugeCol, LinearLayout.LayoutParams(0, -2, 1f))
            if (card != null) {
                body.addView(View(c).apply {
                    setBackgroundColor(SheetKit.DIVIDER_COLOR)
                    layoutParams = LinearLayout.LayoutParams(UiTheme.dp(c, 1), -1).apply {
                        marginStart = UiTheme.dp(c, 12); marginEnd = UiTheme.dp(c, 12)
                    }
                })
                body.addView(card, LinearLayout.LayoutParams(0, -2, 0.7f))
            }
            root.addView(body)
        } else {
            root.addView(gaugeCol)
            if (card != null) {
                root.addView(SheetKit.divider(c).apply {
                    layoutParams = (layoutParams as LinearLayout.LayoutParams).apply {
                        topMargin = UiTheme.dp(c, 12); bottomMargin = UiTheme.dp(c, 12)
                    }
                })
                root.addView(card)
            }
        }

        // Wrap-content height: dialog is only as tall as its content.
        return SheetKit.show(act, root, if (landscape) 0.72f else 0.92f).also { dlg = it }
    }
}
