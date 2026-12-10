package com.duja.uiboilerplate.feature.resolution

import android.app.Activity
import android.app.Dialog
import android.content.res.Configuration
import android.graphics.Color
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import com.duja.uiboilerplate.core.ui.SheetKit
import com.duja.uiboilerplate.core.ui.SpeedGaugeView
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * ResolutionDialog rebuilt in Kotlin, layout only (+ resolution_dialog.xml).
 * Chrome matches the other sheets (Match/Club style): SheetKit.sheetRoot,
 * title left + CANCEL pill top-right, divider under the header, sheet
 * padding 16/16/16/12, wrap-content height (no fixed-height window, no
 * scroll area — content fits both orientations at normal sizes).
 * Portrait: radios then speed block stacked (divider between).
 * Landscape: side-by-side with a full-height vertical divider.
 * Only dp-based tweak: short landscape (<400dp tall) shrinks radio padding,
 * the gauge and the speed value so the side-by-side body still fits.
 * Manual speed test (auto-start is commented out in old) — button is visual.
 */
object ResolutionSheet {

    fun show(act: Activity, selected: Int = 0, gaugeValue: Float = 0f): Dialog {
        val c = act
        val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val compactLand = landscape && c.resources.configuration.screenHeightDp < 400
        var dlg: Dialog? = null

        val root = SheetKit.sheetRoot(c, padDp = 16).apply {
            setPadding(
                UiTheme.dp(c, 16), UiTheme.dp(c, 16),
                UiTheme.dp(c, 16), UiTheme.dp(c, 12)
            )
        }
        root.addView(
            SheetKit.headerTitleCancel(c, "SELECT RESOLUTION") { dlg?.dismiss() }
        )
        root.addView(SheetKit.divider(c, bottomMarginDp = 8).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply {
                topMargin = UiTheme.dp(c, 8)
            }
        })

        val sectionLabel: (String) -> TextView = { text ->
            TextView(c).apply {
                this.text = text
                setTextColor(UiTheme.SHEET_TEXT_SEC)
                textSize = 11f
                typeface = UiTheme.ROBOTO_BOLD
                letterSpacing = 0.08f
            }
        }

        // Left: resolution radios + external-camera capture-res block.
        val left = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            val options = listOf(
                "1080p  Full HD · 7 Mbps" to 0xFF4CAF50.toInt(),
                "720p  HD · 4.5 Mbps" to 0xFFFFA726.toInt(),
                "480p  SD · 2.5 Mbps" to 0xFFFF7043.toInt(),
                "360p  Low · 1.2 Mbps" to 0xFFEF5350.toInt()
            )
            val group = RadioGroup(c).apply { orientation = LinearLayout.VERTICAL }
            options.forEachIndexed { idx, (label, tint) ->
                group.addView(RadioButton(c).apply {
                    text = label
                    setTextColor(0xEEFFFFFF.toInt())
                    textSize = 15f
                    buttonTintList = android.content.res.ColorStateList.valueOf(tint)
                    setPadding(
                        UiTheme.dp(c, 6),
                        UiTheme.dp(c, if (compactLand) 3 else 6), 0,
                        UiTheme.dp(c, if (compactLand) 3 else 6)
                    )
                    isChecked = idx == selected
                }, RadioGroup.LayoutParams(-1, -2))
            }
            addView(group)
            addView(sectionLabel("EXTERNAL CAMERA INPUT").apply {
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = UiTheme.dp(c, if (compactLand) 8 else 12)
                }
            })
            addView(TextView(c).apply {
                text = "Auto (Best) ▼"
                setTextColor(Color.WHITE)
                textSize = 13f
                background = UiTheme.roundedBg(c, 0x26FFFFFF, 8)
                setPadding(
                    UiTheme.dp(c, 10),
                    UiTheme.dp(c, if (compactLand) 5 else 8),
                    UiTheme.dp(c, 10),
                    UiTheme.dp(c, if (compactLand) 5 else 8)
                )
                layoutParams = LinearLayout.LayoutParams(-2, -2).apply { topMargin = UiTheme.dp(c, 6) }
                isClickable = true
                setOnClickListener {
                    SheetKit.items(
                        act, "External Camera Input Resolution",
                        listOf("✓ Auto (Best Match)", "   1920x1080 ▼", "   1280x720 ▼", "   640x480 ▼"),
                        widthRatio = if (landscape) 0.55f else 0.85f
                    ) { }
                }
            })
        }

        // Right: upload speed gauge block.
        val right = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            addView(sectionLabel("⚡ UPLOAD SPEED TEST").apply {
                layoutParams = LinearLayout.LayoutParams(-1, -2)
            })
            addView(FrameLayout(c).apply {
                layoutParams = LinearLayout.LayoutParams(
                    UiTheme.dp(c, if (compactLand) 120 else 150),
                    UiTheme.dp(c, if (compactLand) 64 else 85)
                ).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = UiTheme.dp(c, 8) }
                addView(SpeedGaugeView(c, gaugeValue, strokeDp = 8f, dotRadiusDp = 3f, needleWidthDp = 2f).apply {
                    layoutParams = FrameLayout.LayoutParams(-1, -1)
                })
            })
            addView(TextView(c).apply {
                text = if (gaugeValue > 0f) "%.1f".format(gaugeValue) else "--"
                setTextColor(Color.WHITE)
                textSize = if (compactLand) 24f else 30f
                typeface = UiTheme.ROBOTO_CONDENSED_BOLD
                gravity = Gravity.CENTER_HORIZONTAL
            })
            addView(TextView(c).apply {
                text = "Mbps  ↑ Upload"
                setTextColor(0x55FFFFFF)
                textSize = 11f
                gravity = Gravity.CENTER_HORIZONTAL
            })
            addView(TextView(c).apply {
                text = "↻ Start Test"
                setTextColor(0xFF212121.toInt())
                textSize = 14f
                gravity = Gravity.CENTER
                background = UiTheme.roundedBg(c, 0xFF8CBED6.toInt(), 10)
                setPadding(UiTheme.dp(c, 16), UiTheme.dp(c, 8), UiTheme.dp(c, 16), UiTheme.dp(c, 8))
                layoutParams = LinearLayout.LayoutParams(-2, -2).apply {
                    gravity = Gravity.CENTER_HORIZONTAL; topMargin = UiTheme.dp(c, 8)
                }
                isClickable = true
                // visual only: flips to Retest label (test runs in logic phase)
                setOnClickListener { text = "↻ Retest" }
            })
        }

        if (landscape) {
            val body = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
            body.addView(left, LinearLayout.LayoutParams(0, -2, 1f))
            body.addView(android.view.View(c).apply {
                setBackgroundColor(SheetKit.DIVIDER_COLOR)
                layoutParams = LinearLayout.LayoutParams(UiTheme.dp(c, 1), -1).apply {
                    marginStart = UiTheme.dp(c, 12); marginEnd = UiTheme.dp(c, 12)
                }
            })
            body.addView(right, LinearLayout.LayoutParams(0, -2, 0.85f))
            root.addView(body)
        } else {
            root.addView(left)
            root.addView(SheetKit.divider(c).apply {
                layoutParams = (layoutParams as LinearLayout.LayoutParams).apply {
                    topMargin = UiTheme.dp(c, 12); bottomMargin = UiTheme.dp(c, 12)
                }
            })
            root.addView(right)
        }

        // Wrap-content height: dialog is only as tall as its content.
        return SheetKit.show(act, root, if (landscape) 0.80f else 0.95f).also { dlg = it }
    }
}
