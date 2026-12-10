package com.duja.uiboilerplate.feature.youtube

import android.app.Activity
import android.app.Dialog
import android.content.res.Configuration
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.duja.uiboilerplate.core.ui.SheetKit
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * Schedule progress sheet (non-cancelable, radios hidden hiding behind it in
 * old app) rebuilt in Kotlin, layout only. SUCCESS = all steps ✅ green,
 * branch row, SAVE+CLOSE. IN_PROGRESS = 🔄 grey steps. ERROR = ❌ + CANCEL.
 * Port/landscape share this builder; landscape splits steps (0.72) / note (0.28).
 */
object ScheduleProgressSheet {

    enum class State { IN_PROGRESS, SUCCESS, ERROR }

    private const val NOTE =
        "ℹ️  Requires YouTube scope to create and manage live broadcasts on your channel — no videos are uploaded; only live-stream metadata is written."

    fun show(act: Activity, state: State = State.SUCCESS): Dialog {
        val c = act
        val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        var dlg: Dialog? = null
        val root = SheetKit.sheetRoot(c, padDp = 20)
        root.addView(SheetKit.title(c, "SCHEDULING YOUTUBE STREAM", 13f).apply {
            setPadding(0, 0, 0, UiTheme.dp(c, 4))
        })
        root.addView(TextView(c).apply {
            text = "Connecting to YouTube Data API and managing your live broadcast"
            setTextColor(UiTheme.SHEET_TEXT_DIM)
            textSize = 11f
            setPadding(0, 0, 0, UiTheme.dp(c, 14))
        })
        root.addView(SheetKit.divider(c))
        root.addView(View(c).apply { layoutParams = LinearLayout.LayoutParams(-1, UiTheme.dp(c, 10)) })

        val stepsCol = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        if (state == State.IN_PROGRESS) {
            stepsCol.addView(step(c, "🔄 Connecting to YouTube...", UiTheme.SHEET_TEXT_DIM))
            stepsCol.addView(step(c, "🔄 Checking for existing stream for this match...", UiTheme.SHEET_TEXT_DIM))
            stepsCol.addView(step(c, "🔄 Preparing live stream (RTMP key)...", UiTheme.SHEET_TEXT_DIM))
            stepsCol.addView(step(c, "🔄 Binding broadcast to stream...", UiTheme.SHEET_TEXT_DIM))
            stepsCol.addView(step(c, "🔄 Finalising stream details...", UiTheme.SHEET_TEXT_DIM))
        } else {
            val done = UiTheme.SHEET_GREEN
            stepsCol.addView(step(c, "✅ Connecting to YouTube...", done))
            stepsCol.addView(step(c, "✅ Checking for existing stream for this match...", done))
            stepsCol.addView(step(c, "   ↳ ✅ No existing stream — creating new broadcast", done, indentDp = 16))
            stepsCol.addView(step(c, "✅ Preparing live stream (RTMP key)...", done))
            stepsCol.addView(step(c, "✅ Binding broadcast to stream...", done))
            if (state == State.SUCCESS) {
                stepsCol.addView(step(c, "✅ Finalising stream details...", done))
            } else {
                stepsCol.addView(step(c, "❌ Finalising stream details...", UiTheme.SHEET_RED))
            }
        }

        val note = TextView(c).apply {
            text = NOTE
            setTextColor(UiTheme.SHEET_TEXT_DIM)
            textSize = 10f
        }

        // Steps area scrolls on short screens (e.g. 720p phones) so the
        // SAVE/CLOSE bar below stays visible instead of clipping off-screen.
        val scrollBody = android.widget.ScrollView(c).apply {
            if (landscape) {
                val row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
                row.addView(stepsCol, LinearLayout.LayoutParams(0, -2, 0.72f))
                row.addView(note, LinearLayout.LayoutParams(0, -2, 0.28f).apply { marginStart = UiTheme.dp(c, 18) })
                addView(row)
            } else {
                val col = LinearLayout(c).apply {
                    orientation = LinearLayout.VERTICAL
                    addView(stepsCol)
                    addView(note.apply {
                        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiTheme.dp(c, 14) }
                    })
                }
                addView(col)
            }
        }
        root.addView(scrollBody, LinearLayout.LayoutParams(-1, 0, 1f))

        if (state != State.IN_PROGRESS) {
            root.addView(SheetKit.divider(c).apply {
                layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { topMargin = UiTheme.dp(c, 14) }
            })
            val bar = LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(UiTheme.dp(c, 10), UiTheme.dp(c, 12), UiTheme.dp(c, 10), 0)
            }
            if (state == State.SUCCESS) {
                bar.addView(TextView(c).apply {
                    text = "SAVE"
                    setTextColor(Color.BLACK)
                    textSize = 14f
                    typeface = UiTheme.ROBOTO_BOLD
                    gravity = Gravity.CENTER
                    background = UiTheme.roundedBg(c, UiTheme.SHEET_GREEN, 10)
                    setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 11), UiTheme.dp(c, 14), UiTheme.dp(c, 11))
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = UiTheme.dp(c, 8) }
                    isClickable = true
                    setOnClickListener { dlg?.dismiss() }
                })
                bar.addView(closeBtn(c) { dlg?.dismiss() })
            } else {
                bar.addView(closeBtn(c, "CANCEL") { dlg?.dismiss() })
            }
            root.addView(bar)
        }

        val (wR, hR) = if (landscape) 0.94f to 0.94f else 0.95f to 0.88f
        return SheetKit.show(act, root, wR, hR, cancelable = false).also { dlg = it }
    }

    /** Blocked sub-dialog: 🚫 + title/body + Open YouTube Studio / Close. */
    fun showBlocked(act: Activity, accountLabel: String? = null): Dialog {
        val c = act
        var dlg: Dialog? = null
        val root = SheetKit.sheetRoot(c, padDp = 24)
        root.addView(TextView(c).apply {
            text = "🚫"
            textSize = 28f
            gravity = Gravity.CENTER_HORIZONTAL
        })
        root.addView(TextView(c).apply {
            text = "Live Streaming Blocked"
            setTextColor(Color.WHITE)
            textSize = 17f
            typeface = UiTheme.ROBOTO_BOLD
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, UiTheme.dp(c, 6), 0, UiTheme.dp(c, 8))
        })
        val who = if (accountLabel != null) "Your account for $accountLabel is blocked" else "Your account is blocked"
        val bodyText = TextView(c).apply {
            text = "$who from live streaming on YouTube.\n\nPlease ensure you have a YouTube channel for this account and that live streaming is enabled at studio.youtube.com.\n\nIt can take up to 24 hours for live streaming to be enabled after first activating it."
            setTextColor(UiTheme.SHEET_TEXT_SEC)
            textSize = 14f
            setLineSpacing(UiTheme.dp(c, 4).toFloat(), 1f)
        }
        // Body scrolls on short screens so buttons stay visible (720p phones).
        val bodyScroll = android.widget.ScrollView(c).apply { addView(bodyText) }
        root.addView(bodyScroll, LinearLayout.LayoutParams(-1, -2))
        val row = LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiTheme.dp(c, 16) }
        }
        row.addView(TextView(c).apply {
            text = "Open YouTube Studio"
            setTextColor(Color.WHITE)
            textSize = 13f
            typeface = UiTheme.ROBOTO_BOLD
            gravity = Gravity.CENTER
            background = UiTheme.roundedBg(c, UiTheme.SHEET_BLUE, 10)
            setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 12), UiTheme.dp(c, 14), UiTheme.dp(c, 12))
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            isClickable = true
            setOnClickListener { dlg?.dismiss() }
        })
        row.addView(TextView(c).apply {
            text = "Close"
            setTextColor(UiTheme.SHEET_TEXT_SEC)
            textSize = 13f
            gravity = Gravity.CENTER
            background = UiTheme.roundedBg(c, UiTheme.SURFACE_MED, 10)
            setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 12), UiTheme.dp(c, 14), UiTheme.dp(c, 12))
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = UiTheme.dp(c, 10) }
            isClickable = true
            setOnClickListener { dlg?.dismiss() }
        })
        root.addView(row)
        // Landscape: narrower than the 88% portrait width (user: too big in landscape).
        val wR = if (c.resources.configuration.orientation ==
            Configuration.ORIENTATION_LANDSCAPE) 0.52f else 0.88f
        val dlgShown = SheetKit.show(act, root, wR).also { dlg = it }
        capScrollHeight(c, root, bodyScroll, bodyText, fixedDp = 210)
        return dlgShown
    }

    /** Scheduling error sub-dialog. */
    fun showError(act: Activity, message: String = "Failed to schedule stream. Please try again."): Dialog {
        val c = act
        var dlg: Dialog? = null
        val root = SheetKit.sheetRoot(c, padDp = 24)
        root.addView(TextView(c).apply {
            text = "Scheduling Error"
            setTextColor(Color.WHITE)
            textSize = 17f
            typeface = UiTheme.ROBOTO_BOLD
        })
        val errBody = TextView(c).apply {
            text = message
            setTextColor(UiTheme.SHEET_TEXT_SEC)
            textSize = 14f
            setPadding(0, UiTheme.dp(c, 8), 0, UiTheme.dp(c, 16))
        }
        val errScroll = android.widget.ScrollView(c).apply { addView(errBody) }
        root.addView(errScroll, LinearLayout.LayoutParams(-1, -2))
        root.addView(TextView(c).apply {
            text = "Close"
            setTextColor(UiTheme.SHEET_TEXT_SEC)
            textSize = 13f
            gravity = Gravity.CENTER
            background = UiTheme.roundedBg(c, UiTheme.SURFACE_MED, 10)
            setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 12), UiTheme.dp(c, 14), UiTheme.dp(c, 12))
            layoutParams = LinearLayout.LayoutParams(-1, -2)
            isClickable = true
            setOnClickListener { dlg?.dismiss() }
        })
        val wR = if (c.resources.configuration.orientation ==
            Configuration.ORIENTATION_LANDSCAPE) 0.52f else 0.88f
        val dlgShown = SheetKit.show(act, root, wR).also { dlg = it }
        capScrollHeight(c, root, errScroll, errBody, fixedDp = 170)
        return dlgShown
    }

    /** Cap a body ScrollView so the whole dialog fits ~92% of screen height. */
    private fun capScrollHeight(
        c: android.content.Context, root: View, scroll: android.widget.ScrollView,
        body: View, fixedDp: Int
    ) {
        root.post {
            val availPx = c.resources.displayMetrics.heightPixels
            val capPx = ((availPx * 0.92f) - UiTheme.dp(c, fixedDp)).toInt()
                .coerceAtLeast(UiTheme.dp(c, 120))
            val h = minOf(body.measuredHeight, capPx)
            if (h > 0) {
                scroll.layoutParams = LinearLayout.LayoutParams(-1, h)
                root.requestLayout()
            }
        }
    }

    private fun step(c: android.content.Context, text: String, color: Int, indentDp: Int = 0): TextView =
        TextView(c).apply {
            this.text = text
            setTextColor(color)
            textSize = 12f
            setPadding(UiTheme.dp(c, indentDp), UiTheme.dp(c, 5), 0, UiTheme.dp(c, 5))
        }

    private fun closeBtn(c: android.content.Context, label: String = "CLOSE", onClick: () -> Unit): TextView =
        TextView(c).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 14f
            typeface = UiTheme.ROBOTO_BOLD
            gravity = Gravity.CENTER
            background = UiTheme.roundedBg(c, 0x22FFFFFF, 10, 0x38FFFFFF, 1)
            setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 11), UiTheme.dp(c, 14), UiTheme.dp(c, 11))
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            isClickable = true
            setOnClickListener { onClick() }
        }
}
