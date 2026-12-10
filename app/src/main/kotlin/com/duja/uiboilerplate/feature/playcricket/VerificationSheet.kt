package com.duja.uiboilerplate.feature.playcricket

import android.app.Activity
import android.app.Dialog
import android.content.res.Configuration
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.duja.uiboilerplate.core.ui.SheetKit
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * PlayCricketVerificationDialog rebuilt in Kotlin, layout only.
 * Auto-triggered in old app (403 / challenge) — never opened by a button;
 * shown from gallery/preview here. WebView area = white placeholder with
 * dark loading overlay ("Please Wait...") — no page load in this phase.
 * Bg #0E111A (differs from sheet #101025), radius 16.
 */
object VerificationSheet {

    fun show(act: Activity): Dialog {
        val c = act
        val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        var dlg: Dialog? = null
        val root = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            background = UiTheme.roundedBg(c, 0xFF0E111A.toInt(), 16)
            setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 14), UiTheme.dp(c, 14), UiTheme.dp(c, 14))
        }
        root.addView(LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, UiTheme.dp(c, 8))
            addView(LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                addView(SheetKit.title(c, "Connecting to play-cricket", 13f, 0.08f))
                addView(TextView(c).apply {
                    text = ""
                    setTextColor(UiTheme.SHEET_TEXT_DIM)
                    textSize = 10f
                    setPadding(0, UiTheme.dp(c, 2), 0, 0)
                })
            })
            addView(TextView(c).apply {
                text = "CANCEL"
                setTextColor(UiTheme.SHEET_TEXT_SEC)
                textSize = 11f
                gravity = Gravity.CENTER
                background = UiTheme.roundedBg(c, 0x22FFFFFF, 8)
                setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 8), UiTheme.dp(c, 14), UiTheme.dp(c, 8))
                isClickable = true
                setOnClickListener { dlg?.dismiss() }
            })
        })
        root.addView(LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, UiTheme.dp(c, 4), 0, UiTheme.dp(c, 8))
            addView(ProgressBar(c).apply {
                indeterminateDrawable?.setTint(UiTheme.SHEET_ORANGE)
                layoutParams = LinearLayout.LayoutParams(UiTheme.dp(c, 20), UiTheme.dp(c, 20))
            })
            addView(TextView(c).apply {
                text = "  Connecting... …"
                setTextColor(UiTheme.SHEET_TEXT_SEC)
                textSize = 11f
            })
        })
        root.addView(FrameLayout(c).apply {
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = UiTheme.dp(c, 4) }
            // white WebView placeholder (blank page in preview)
            addView(View(c).apply {
                setBackgroundColor(Color.WHITE)
                layoutParams = FrameLayout.LayoutParams(-1, -1)
            })
            // loading overlay
            addView(FrameLayout(c).apply {
                setBackgroundColor(0xFF0E111A.toInt())
                layoutParams = FrameLayout.LayoutParams(-1, -1)
                addView(TextView(c).apply {
                    text = "Please Wait..."
                    setTextColor(UiTheme.SHEET_TEXT_SEC)
                    textSize = 18f
                    typeface = UiTheme.ROBOTO_BOLD
                    gravity = Gravity.CENTER
                    layoutParams = FrameLayout.LayoutParams(-1, -1)
                })
            })
        })
        val (wR, hR) = if (landscape) 0.88f to 0.90f else 0.94f to 0.80f
        return SheetKit.show(act, root, wR, hR).also { dlg = it }
    }

    /** Timeout sub-dialog (non-cancelable): Connection Error / Try Again / Exit. */
    fun showTimeout(act: Activity, onTryAgain: () -> Unit = {}): Dialog = SheetKit.confirm(
        act, "Connection Error",
        "Not able to connect to Play-Cricket. Please check your internet connection and try again.",
        positive = "Try Again", negative = "Exit", cancelable = false
    ) { onTryAgain() }
}
