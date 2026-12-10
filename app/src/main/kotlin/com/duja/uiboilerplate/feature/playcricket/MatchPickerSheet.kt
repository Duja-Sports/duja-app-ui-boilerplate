package com.duja.uiboilerplate.feature.playcricket

import android.app.Activity
import android.app.Dialog
import android.content.res.Configuration
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.duja.uiboilerplate.core.ui.SheetKit
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * MatchSelectionDialog rebuilt in Kotlin, layout only.
 * Title SELECT MATCH + optional ✓ current banner + demo rows + Cancel.
 * LOADING/EMPTY states mirror old dynamic texts. No fetching this phase.
 */
object MatchPickerSheet {

    enum class Content { LIST, LOADING, EMPTY }

    val DEMO_MATCHES = listOf(
        "Demo Team 1 vs Demo Team 6",
        "Demo Team 2 vs Demo Team 7",
        "Demo Team 3 vs Demo Team 8",
        "Demo Team 4 vs Demo Team 9",
        "Demo Team 5 vs Demo Team 10"
    )

    fun show(
        act: Activity,
        currentMatch: String? = "Demo Team 1 vs Demo Team 6",
        matches: List<String> = DEMO_MATCHES,
        content: Content = Content.LIST
    ): Dialog {
        val c = act
        val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val root = SheetKit.sheetRoot(c, padDp = 16).apply {
            setPadding(
                UiTheme.dp(c, 16), UiTheme.dp(c, 16),
                UiTheme.dp(c, 16), UiTheme.dp(c, 12)
            )
        }
        var dlg: Dialog? = null
        // Header: title left + Cancel pill top-right (like Club picker, user request).
        root.addView(LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, UiTheme.dp(c, 8))
            addView(SheetKit.title(c, "SELECT MATCH").apply {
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
        if (currentMatch != null) {
            root.addView(SheetKit.greenBanner(c, "✓ $currentMatch").apply {
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = UiTheme.dp(c, 10)
                }
            })
        }
        root.addView(SheetKit.divider(c, bottomMarginDp = 8))

        when (content) {
            Content.LOADING -> {
                val wrap = LinearLayout(c).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER_HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
                    addView(ProgressBar(c).apply {
                        indeterminateDrawable?.setTint(UiTheme.SHEET_ORANGE)
                        layoutParams = LinearLayout.LayoutParams(-2, -2).apply {
                            gravity = Gravity.CENTER_HORIZONTAL
                            topMargin = UiTheme.dp(c, 24)
                        }
                    })
                }
                root.addView(wrap)
            }
            Content.EMPTY -> root.addView(TextView(c).apply {
                text = "No matches found"
                setTextColor(UiTheme.SHEET_TEXT_DIM)
                textSize = 13f
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(0, UiTheme.dp(c, 24), 0, UiTheme.dp(c, 24))
                layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
            })
            Content.LIST -> {
                val list = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
                matches.forEachIndexed { idx, name ->
                    if (idx > 0) list.addView(SheetKit.divider(c))
                    list.addView(SheetKit.listRow(c, name) { dlg?.dismiss() })
                }
                // Scrollable list so all matches are reachable on short screens.
                val scroll = android.widget.ScrollView(c).apply { addView(list) }
                root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
            }
        }

        val (wR, hR) = if (landscape) 0.90f to 0.92f else 0.95f to 0.88f
        return SheetKit.show(act, root, wR, hR).also { dlg = it }
    }
}
