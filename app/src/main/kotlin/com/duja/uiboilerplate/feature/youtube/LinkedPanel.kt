package com.duja.uiboilerplate.feature.youtube

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.duja.uiboilerplate.core.ui.SheetKit
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * Strategy panel — YouTube Linked mode (StreamUrlDialog Mode A), layout only.
 * GUEST: explainer + red Sign In. NONGOOGLE: warning + red Sign Out (confirm).
 * SIGNEDIN: account/channel/match lines, Schedule Stream (opens progress
 * sheet visual), Switch/Reconnect row, disabled masked Stream URL field.
 */
object LinkedPanel {

    enum class LinkedState { GUEST, SIGNEDIN, NONGOOGLE }

    fun build(c: Context, state: LinkedState, onSchedule: () -> Unit = {}): View {
        val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        when (state) {
            LinkedState.GUEST -> {
                col.addView(StreamUrlFields.subtitle(
                    c,
                    "Automatically creates a YouTube broadcast, generates a stream key, and links it. Note: Your account must have a YouTube channel with live streaming enabled at studio.youtube.com"
                ))
                col.addView(notSignedInBody(c))
            }
            LinkedState.NONGOOGLE -> {
                col.addView(StreamUrlFields.subtitle(
                    c,
                    "Automatically creates a YouTube broadcast, generates a stream key, and links it. Note: Your account must have a YouTube channel with live streaming enabled at studio.youtube.com"
                ))
                col.addView(TextView(c).apply {
                    text = "⚠ Linked YouTube is only available for Google sign-in."
                    setTextColor(UiTheme.SHEET_ORANGE)
                    textSize = 14f
                    typeface = UiTheme.ROBOTO_BOLD
                    setPadding(0, UiTheme.dp(c, 8), 0, UiTheme.dp(c, 12))
                })
                col.addView(actionBtn(c, "Sign Out", UiTheme.SHEET_RED) {
                    if (c is Activity) SheetKit.confirm(
                        c, "Sign Out", "Are you sure you want to sign out?",
                        positive = "Sign Out", negative = "Cancel"
                    )
                })
            }
            LinkedState.SIGNEDIN -> {
                col.addView(line(c, "✓ Demo User (demo@dujasports.uk)", UiTheme.SHEET_GREEN, 13f, bottom = 3))
                col.addView(line(c, "✅ YouTube permissions granted", UiTheme.SHEET_GREEN, 13f, bottom = 8))
                col.addView(line(c, "📺  Channel: Duja Sports (@dujasports)", UiTheme.SHEET_GREEN, 13f, bottom = 8))
                col.addView(line(c, "🏏  Demo Team 1 vs Demo Team 6", UiTheme.SHEET_GREEN, 14f, bottom = 8))
                col.addView(TextView(c).apply {
                    text = "📡  Schedule Stream"
                    setTextColor(Color.WHITE)
                    textSize = 14f
                    typeface = UiTheme.ROBOTO_BOLD
                    gravity = Gravity.CENTER
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    background = UiTheme.roundedBg(c, UiTheme.SHEET_BLUE, 10)
                    setPadding(UiTheme.dp(c, 14), UiTheme.dp(c, 10), UiTheme.dp(c, 14), UiTheme.dp(c, 10))
                    layoutParams = LinearLayout.LayoutParams(-1, -2)
                    isClickable = true
                    setOnClickListener { onSchedule() }
                })
                val row = LinearLayout(c).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiTheme.dp(c, 8) }
                }
                row.addView(secondaryBtn(c, "Switch Channel").apply {
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                })
                row.addView(secondaryBtn(c, "Reconnect YouTube").apply {
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = UiTheme.dp(c, 8) }
                })
                col.addView(row)
                col.addView(StreamUrlFields.label(c, "Stream URL"))
                col.addView(StreamUrlFields.fieldWithEye(
                    c,
                    plainValue = "rtmp://a.rtmp.youtube.com/live2/xY7kQ2mP9wZ4",
                    masked = true, enabled = false
                ))
            }
        }
        return col
    }

    private fun notSignedInBody(c: Context): View = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        addView(TextView(c).apply {
            text = "Sign in with Google to automatically create YouTube broadcasts, generate stream keys, and link them to your selected match."
            setTextColor(UiTheme.SHEET_TEXT_SEC)
            textSize = 14f
            setPadding(0, 0, 0, UiTheme.dp(c, 10))
        })
        addView(actionBtn(c, "Sign In with Google", 0xFFDB4437.toInt()) { })
    }

    private fun actionBtn(c: Context, text: String, bg: Int, onClick: () -> Unit): TextView =
        TextView(c).apply {
            this.text = text
            setTextColor(Color.WHITE)
            textSize = 14f
            typeface = UiTheme.ROBOTO_BOLD
            gravity = Gravity.CENTER
            background = UiTheme.roundedBg(c, bg, 10)
            setPadding(UiTheme.dp(c, 16), UiTheme.dp(c, 8), UiTheme.dp(c, 16), UiTheme.dp(c, 8))
            layoutParams = LinearLayout.LayoutParams(-2, -2)
            isClickable = true
            setOnClickListener { onClick() }
        }

    private fun secondaryBtn(c: Context, text: String): TextView = TextView(c).apply {
        this.text = text
        setTextColor(Color.WHITE)
        textSize = 13f
        typeface = UiTheme.ROBOTO_BOLD
        gravity = Gravity.CENTER
        maxLines = 1
        ellipsize = android.text.TextUtils.TruncateAt.END
        background = UiTheme.roundedBg(c, 0x22FFFFFF, 10, 0x38FFFFFF, 1)
        setPadding(UiTheme.dp(c, 10), UiTheme.dp(c, 9), UiTheme.dp(c, 10), UiTheme.dp(c, 9))
    }

    private fun line(c: Context, text: String, color: Int, sp: Float, bottom: Int): TextView =
        TextView(c).apply {
            this.text = text
            setTextColor(color)
            textSize = sp
            setPadding(0, 0, 0, UiTheme.dp(c, bottom))
        }
}
