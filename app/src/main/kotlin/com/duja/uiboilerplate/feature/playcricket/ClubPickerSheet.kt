package com.duja.uiboilerplate.feature.playcricket

import android.app.Activity
import android.app.Dialog
import android.content.res.Configuration
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.duja.uiboilerplate.core.ui.SheetKit
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * ClubSelectionDialog rebuilt in Kotlin, layout only. QWERTY keyboard is the only input (keys append).
 * States INITIAL/RESULTS_DEMO/GEO_LOCKED. Portrait stacked; landscape split 0.54 keypad / 0.45 results.
 */
object ClubPickerSheet {

    enum class State { INITIAL, RESULTS_DEMO, GEO_LOCKED }

    fun show(
        act: Activity,
        state: State = State.INITIAL,
        currentClub: String? = "Demo Cricket Club"
    ): Dialog {
        val c = act
        val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        if (state == State.GEO_LOCKED) return showGeoLocked(act)

        var dlg: Dialog? = null
        val searchField = EditText(c).apply {
            hint = "Search club…"
            textSize = 20f
            typeface = UiTheme.ROBOTO_CONDENSED_BOLD
            setTextColor(0xEEFFFFFF.toInt())
            setHintTextColor(0x44FFFFFF)
            background = UiTheme.roundedBg(c, 0x15FFFFFF, 8)
            setPadding(UiTheme.dp(c, 10), UiTheme.dp(c, 6), UiTheme.dp(c, 10), UiTheme.dp(c, 6))
            isSingleLine = true
            setShowSoftInputOnFocus(false)
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = UiTheme.dp(c, 5) }
        }

        fun key(label: String, sp: Float = 16f): android.view.View {
            // Space key: draw a centred bar (the U+2423 glyph's ink sits on the
            // baseline in Roboto and never aligns with the letters).
            if (label == "␣") {
                return android.widget.FrameLayout(c).apply {
                    background = UiTheme.roundedBg(c, 0x22FFFFFF, 6)
                    isClickable = true
                    setOnClickListener { searchField.append(" ") }
                    addView(android.view.View(c).apply {
                        background = UiTheme.roundedBg(c, android.graphics.Color.WHITE, 2)
                        layoutParams = android.widget.FrameLayout.LayoutParams(
                            UiTheme.dp(c, 18), UiTheme.dp(c, 3)
                        ).apply { gravity = Gravity.CENTER }
                    })
                }
            }
            return TextView(c).apply {
            text = label
            setTextColor(android.graphics.Color.WHITE)
            textSize = sp
            if (label == "␣" || label == "⌫") includeFontPadding = false
            typeface = UiTheme.ROBOTO_BOLD
            gravity = Gravity.CENTER
            background = UiTheme.roundedBg(c, 0x22FFFFFF, 6)
            isClickable = true
            setOnClickListener {
                when (label) {
                    "⌫" -> {
                        val t = searchField.text.toString()
                        if (t.isNotEmpty()) searchField.setText(t.dropLast(1))
                        searchField.setSelection(searchField.text.length)
                    }
                    "␣" -> {
                        searchField.append(" ")
                    }
                    else -> searchField.append(label)
                }
            }
            }
        }

        val leftPanel = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                UiTheme.dp(c, if (landscape) 4 else 6), UiTheme.dp(c, 4),
                UiTheme.dp(c, if (landscape) 6 else 10), UiTheme.dp(c, 8)
            )
            addView(searchField)
            addView(TextView(c).apply {
                text = "SEARCH"
                setTextColor(android.graphics.Color.WHITE)
                textSize = 13f
                typeface = UiTheme.ROBOTO_BOLD
                gravity = Gravity.CENTER
                background = UiTheme.roundedBg(c, 0xFF4CAF50.toInt(), 8)
                setPadding(UiTheme.dp(c, 8), UiTheme.dp(c, 12), UiTheme.dp(c, 8), UiTheme.dp(c, 12))
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = UiTheme.dp(c, 5) }
                isClickable = true
                setOnClickListener {
                    val q = searchField.text.toString()
                    if (q.equals("DEMO", ignoreCase = true)) {
                        dlg?.dismiss()
                        show(act, State.RESULTS_DEMO, currentClub)
                    }
                }
            })
            addView(TextView(c).apply {
                text = "Type 3+ characters and tap Search"
                setTextColor(UiTheme.SHEET_TEXT_DIM)
                textSize = 10f
                setPadding(0, 0, 0, UiTheme.dp(c, 4))
            })
            // QWERTY keyboard (user request): letter rows with centred
            // indentation + wide space bar and backspace on the bottom row.
            // Responsive key height from available dialog height (not fixed
            // dp per device): portrait reserves space for the results panel
            // below the keypad; landscape fits the left panel exactly.
            // Landscape uses the real available height (heightPixels/density
            // minus status bar, like SheetKit window sizing) — screenHeightDp
            // is density-bucket based and under-reads on some devices (Galaxy),
            // leaving empty space under the keypad. Reserve trimmed and cap
            // raised (46 -> 54dp) so taller screens fill the panel:
            // 360dp tall -> ~38dp keys, 384dp -> ~44dp, taller -> 54dp cap.
            val screenHDp = c.resources.configuration.screenHeightDp.coerceAtLeast(320)
            val innerHDp = (screenHDp - 24) * 0.95f - 24
            val keyHeightDp = if (!landscape) {
                (((innerHDp - 128 - 170 - 20) / 4).toInt()).coerceIn(30, 40)
            } else {
                val dm = c.resources.displayMetrics
                val statusPx = c.resources.getIdentifier(
                    "status_bar_height", "dimen", "android"
                ).let { if (it > 0) c.resources.getDimensionPixelSize(it) else 0 }
                val availHDp = (dm.heightPixels - statusPx) / dm.density
                val landInnerHDp = availHDp * 0.95f - 24
                (((landInnerHDp - 120 - 20) / 4).toInt()).coerceIn(28, 54)
            }
            fun keyLp(weight: Float) = LinearLayout.LayoutParams(
                0, UiTheme.dp(c, keyHeightDp), weight
            ).apply {
                val sideMargin = if (landscape) 1.5f else 2.5f
                marginStart = UiTheme.dpF(c, sideMargin)
                marginEnd = UiTheme.dpF(c, sideMargin)
                topMargin = UiTheme.dpF(c, 2.5f)
                bottomMargin = UiTheme.dpF(c, 2.5f)
            }
            fun spacer(weight: Float) = android.view.View(c).apply {
                layoutParams = LinearLayout.LayoutParams(0, UiTheme.dp(c, keyHeightDp), weight)
            }
            fun letterRow(labels: List<String>, startSpacer: Float, endSpacer: Float) {
                val row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
                if (startSpacer > 0f) row.addView(spacer(startSpacer))
                labels.forEach { label ->
                    row.addView(key(label).apply { layoutParams = keyLp(1f) })
                }
                if (endSpacer > 0f) row.addView(spacer(endSpacer))
                addView(row)
            }
            letterRow(listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"), 0f, 0f)
            letterRow(listOf("A", "S", "D", "F", "G", "H", "J", "K", "L"), 0.5f, 0.5f)
            letterRow(listOf("Z", "X", "C", "V", "B", "N", "M"), 1.5f, 1.5f)
            // Bottom row: wide space bar + backspace.
            val bottomRow = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
            bottomRow.addView(spacer(0.5f))
            bottomRow.addView(key("␣", 22f).apply { layoutParams = keyLp(6.5f) })
            bottomRow.addView(key("⌫", 22f).apply { layoutParams = keyLp(2.5f) })
            bottomRow.addView(spacer(0.5f))
            addView(bottomRow)
        }

        val rightPanel = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 4), UiTheme.dp(c, 14), UiTheme.dp(c, 6))
            val header = LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(TextView(c).apply {
                    text = if (state == State.RESULTS_DEMO) "RESULTS — 1 FOUND" else "SEARCH CLUB"
                    setTextColor(android.graphics.Color.WHITE)
                    textSize = 13f
                    typeface = UiTheme.ROBOTO_BOLD
                    letterSpacing = 0.10f
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                })
                addView(TextView(c).apply {
                    text = "CANCEL"
                    setTextColor(UiTheme.SHEET_TEXT_SEC)
                    textSize = 11f
                    gravity = Gravity.CENTER
                    background = UiTheme.roundedBg(c, 0x22FFFFFF, 8)
                    setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 9), UiTheme.dp(c, 14), UiTheme.dp(c, 9))
                    isClickable = true
                    setOnClickListener { dlg?.dismiss() }
                })
            }
            addView(header)
            addView(SheetKit.divider(c, bottomMarginDp = 6).apply {
                layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { topMargin = UiTheme.dp(c, 6) }
            })
            if (currentClub != null) {
                addView(SheetKit.greenBanner(c, "✓ $currentClub").apply {
                    textSize = 11f
                    setPadding(UiTheme.dp(c, 8), UiTheme.dp(c, 8), UiTheme.dp(c, 8), UiTheme.dp(c, 8))
                    layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = UiTheme.dp(c, 8) }
                })
            }
            if (state == State.RESULTS_DEMO) {
                addView(SheetKit.listRow(c, "Demo Cricket Club") { dlg?.dismiss() })
                addView(SheetKit.divider(c))
            } else {
                addView(TextView(c).apply {
                    text = "Search for a club using\nthe keyboard on the left"
                    setTextColor(UiTheme.SHEET_TEXT_DIM)
                    textSize = 12f
                    gravity = Gravity.CENTER_HORIZONTAL
                    setPadding(0, UiTheme.dp(c, 30), 0, 0)
                })
            }
        }

        val root = SheetKit.sheetRoot(c, padDp = 12, horizontal = landscape)
        if (landscape) {
            root.addView(leftPanel, LinearLayout.LayoutParams(0, -1, 0.54f))
            root.addView(android.view.View(c).apply {
                setBackgroundColor(0x18FFFFFF)
                layoutParams = LinearLayout.LayoutParams(UiTheme.dp(c, 1), -1).apply {
                    marginStart = UiTheme.dp(c, 4); marginEnd = UiTheme.dp(c, 4)
                }
            })
            root.addView(rightPanel, LinearLayout.LayoutParams(0, -1, 0.45f))
        } else {
            val scroll = ScrollView(c).apply {
                isVerticalScrollBarEnabled = false
                addView(leftPanel)
            }
            root.addView(scroll, LinearLayout.LayoutParams(-1, -2))
            root.addView(android.view.View(c).apply {
                setBackgroundColor(0x18FFFFFF)
                layoutParams = LinearLayout.LayoutParams(-1, UiTheme.dp(c, 1)).apply {
                    marginStart = UiTheme.dp(c, 4); marginEnd = UiTheme.dp(c, 4)
                }
            })
            root.addView(rightPanel, LinearLayout.LayoutParams(-1, 0, 1f))
        }
        val widthRatio = if (landscape) 0.92f else 0.95f
        return SheetKit.show(act, root, widthRatio, 0.95f).also { dlg = it }
    }

    private fun showGeoLocked(act: Activity): Dialog {
        val c = act
        val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        var dlg: Dialog? = null
        val root = SheetKit.sheetRoot(c, padDp = 18)
        root.addView(LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(SheetKit.title(c, "SELECT CLUB").apply {
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            })
            addView(TextView(c).apply {
                text = "CANCEL"
                setTextColor(UiTheme.SHEET_TEXT_SEC)
                textSize = 11f
                gravity = Gravity.CENTER
                background = UiTheme.roundedBg(c, 0x22FFFFFF, 8)
                setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 9), UiTheme.dp(c, 14), UiTheme.dp(c, 9))
                isClickable = true
                setOnClickListener { dlg?.dismiss() }
            })
        })
        root.addView(SheetKit.divider(c, bottomMarginDp = 16).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { topMargin = UiTheme.dp(c, 8) }
        })
        val scroll = ScrollView(c).apply {
            isVerticalScrollBarEnabled = false
            addView(LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                addView(TextView(c).apply {
                    text = "Club/Match selection is currently available only in the UK.\n\nIf you need support for your scoring platform, please contact live@dujasports.uk. You can still stream without a match using 'No Score' (no overlays) with 1 match credit per day streaming. Custom overlays are coming soon."
                    setTextColor(0xFFFF6B6B.toInt())
                    textSize = 15f
                    typeface = UiTheme.ROBOTO_BOLD
                    setLineSpacing(UiTheme.dp(c, 4).toFloat(), 1f)
                    setPadding(0, 0, 0, UiTheme.dp(c, 20))
                })
                addView(TextView(c).apply {
                    text = "CONTACT"
                    setTextColor(android.graphics.Color.WHITE)
                    textSize = 13f
                    typeface = UiTheme.ROBOTO_BOLD
                    gravity = Gravity.CENTER
                    background = UiTheme.roundedBg(c, 0x22FFFFFF, 8)
                    setPadding(UiTheme.dp(c, 20), UiTheme.dp(c, 10), UiTheme.dp(c, 20), UiTheme.dp(c, 10))
                    layoutParams = LinearLayout.LayoutParams(-2, -2).apply { gravity = Gravity.CENTER_HORIZONTAL }
                    isClickable = true
                })
            })
        }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val widthRatio = if (landscape) 0.92f else 0.95f
        return SheetKit.show(act, root, widthRatio, 0.95f).also { dlg = it }
    }
}
