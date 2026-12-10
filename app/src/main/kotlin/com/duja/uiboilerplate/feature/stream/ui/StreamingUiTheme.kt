package com.duja.uiboilerplate.feature.stream.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Builder-pattern theme kit for the new Kotlin inline streaming UI.
 * Mirrors res/values/colors.xml + streaming_fragment.xml tints.
 * No XML inflation — every function builds a View in code.
 */
object StreamingUiTheme {

    // --- colors (from colors.xml + screenshot proof) ---
    const val BLACK = Color.BLACK
    const val WHITE = Color.WHITE
    const val APP_BLUE = 0xFF6ACDFF.toInt()
    const val HALF_CLEAR_BLACK = 0x80000000.toInt()
    const val GREEN_SET = 0xFF00E114.toInt()      // top-grid green pills (Club/Web/Match/1080)
    const val RED_UNSET = 0xFFE53935.toInt()      // RTMP YT red pill (not set)
    const val GREEN_MIC_AF = 0xCC00FF00.toInt()   // EIGHTY_CLEAR_GREEN (Mic/AF on)
    const val GOLD_BUY = 0xFFB88600.toInt()       // Buy Credit gold
    const val SCORE_BG_TOP = 0xFF2A1B4E.toInt()
    const val SCORE_BG_BOTTOM = 0xFF1B2A6B.toInt()
    const val DIVIDER_WHITE_27 = 0x44FFFFFF

    /**
     * PREVIEW ONLY: temporarily show the normally-hidden views
     * (Ext Cam + bitrate log) so their look can be judged.
     * Flip to false when wiring real state (Ext Cam=GONE, bitrate alpha 0 idle).
     */
    const val PREVIEW_SHOW_HIDDEN_VIEWS = false

    /** Sample bitrate-log lines mirroring updateBitrateLog() output format. */
    const val PREVIEW_BITRATE_SAMPLE = "Connected\n4.231 Mbps\n3.987 Mbps\nRetrying..."

    // --- fonts: explicit Roboto (same family/weights as old Material UI) ---
    // Grid pills: Material button default = Roboto Medium (XML sets no textStyle).
    // GO LIVE / chips / badges / credit: XML textStyle="bold" -> Roboto Bold.
    val ROBOTO_MEDIUM: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    val ROBOTO_BOLD: Typeface = Typeface.create("sans-serif", Typeface.BOLD)

    fun dp(c: Context, v: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), c.resources.displayMetrics).toInt()

    fun sp(c: Context, v: Int): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v.toFloat(), c.resources.displayMetrics)

    /** Rounded pill background used by every grid button. */
    fun pillBg(fill: Int, stroke: Int = Color.WHITE, strokeDp: Int = 1, radiusDp: Int = 20): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(fill)
            setStroke(strokeDp, stroke)
            cornerRadius = radiusDp * 3f // set in px approx; caller passes dp-scaled view so keep round
        }

    /** Small top-grid pill: "Club ▼" etc. Clicks disabled in preview (layout+colors only). */
    fun gridPill(c: Context, text: String, fill: Int, textColor: Int, wDp: Int, hDp: Int = 40): TextView =
        TextView(c).apply {
            this.text = text
            setTextColor(textColor)
            textSize = 12f
            typeface = ROBOTO_MEDIUM // Material button default weight (old FABs: no textStyle in XML)
            gravity = Gravity.CENTER
            isClickable = false
            isFocusable = false
            background = pillBg(fill)
            layoutParams = LinearLayout.LayoutParams(dp(c, wDp), dp(c, hDp)).apply {
                marginEnd = dp(c, 6)
            }
            setPadding(dp(c, 6), 0, dp(c, 6), 0)
        }

    /** Bottom control chip: "Mic" / "AF" with leading icon (mirrors XML MaterialButton iconGravity=textStart). */
    fun chip(c: Context, text: String, fill: Int, textColor: Int, iconRes: Int = 0): TextView =
        TextView(c).apply {
            this.text = text
            setTextColor(textColor)
            textSize = 12f
            typeface = ROBOTO_BOLD // XML textStyle="bold" on Mic/AF/Ext buttons
            gravity = Gravity.CENTER
            isClickable = false
            isFocusable = false
            background = pillBg(fill, radiusDp = 16)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(c, 32)
            ).apply { marginEnd = dp(c, 4) }
            setPadding(dp(c, 12), 0, dp(c, 12), 0)
            if (iconRes != 0) {
                val d = androidx.core.content.ContextCompat.getDrawable(c, iconRes)?.mutate()
                d?.setTint(textColor)
                val sz = dp(c, 15)
                d?.setBounds(0, 0, sz, sz)
                setCompoundDrawablesRelative(d, null, null, null)
                compoundDrawablePadding = dp(c, 3)
            }
        }

    /** Thin white divider used inside the Overlay pill. */
    fun divider(c: Context): View = View(c).apply {
        setBackgroundColor(DIVIDER_WHITE_27)
        layoutParams = LinearLayout.LayoutParams(dp(c, 1), LinearLayout.LayoutParams.MATCH_PARENT)
    }

    /** Black camera placeholder (no camera in preview). */
    fun cameraPlaceholder(c: Context): View = View(c).apply {
        setBackgroundColor(0xFFADD8E6.toInt()) // light blue preview backdrop (no camera yet)
        layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        )
    }

    fun creditBox(c: Context): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        setColor(HALF_CLEAR_BLACK)
        cornerRadius = 4f
    }
}
