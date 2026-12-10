package com.duja.uiboilerplate.core.ui

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat

/**
 * Builder-pattern shared theme kit for the new Kotlin inline UI.
 * Entry-screen palette + gradient from OnBoardingActivity/SystemCheckActivity;
 * sheet palette (#101025 family) from StyledAlertDialog — see SheetKit.
 * No XML inflation anywhere.
 */
object UiTheme {

    // --- entry-screen palette (OnBoardingActivity TOKENS) ---
    const val BLACK = Color.BLACK
    const val WHITE = Color.WHITE
    const val CARD_BG = 0xE612172B.toInt()
    const val CARD_STROKE = 0x22FFFFFF
    const val DIVIDER = 0x14FFFFFF
    const val TEXT_PRIMARY = 0xFFFFFFFF.toInt()
    const val TEXT_SECONDARY = 0xFFB0BBD1.toInt()
    const val TEXT_MUTED = 0xFF8390AC.toInt()
    const val CYAN = 0xFF6ACDFF.toInt()
    const val BLUE = 0xFF4F6BFF.toInt()
    const val PURPLE = 0xFF8B3DFF.toInt()
    const val SOFT_RED = 0xFFFF8A80.toInt()
    const val AMBER = 0xFFFFB74D.toInt()
    const val GRADIENT_BLUE = BLUE
    const val GRADIENT_PURPLE = PURPLE
    const val GRADIENT_ORANGE_FROM = 0xFFEA580C.toInt()
    const val GRADIENT_ORANGE_TO = 0xFFD97706.toInt()

    // --- sheet palette (StyledAlertDialog) ---
    const val SHEET_BG = 0xFF101025.toInt()
    const val SURFACE = 0x15FFFFFF
    const val SURFACE_MED = 0x22FFFFFF
    const val SURFACE_HI = 0x33FFFFFF
    const val SHEET_TEXT = 0xFFFFFFFF.toInt()
    const val SHEET_TEXT_SEC = 0xAAFFFFFF.toInt()
    const val SHEET_TEXT_DIM = 0x77FFFFFF
    const val SHEET_GREEN = 0xFF4CAF50.toInt()
    const val SHEET_ORANGE = 0xFFFF9800.toInt()
    const val SHEET_RED = 0xFFF44336.toInt()
    const val SHEET_BLUE = 0xFF1A73E8.toInt()

    val ROBOTO_MEDIUM: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    val ROBOTO_BOLD: Typeface = Typeface.create("sans-serif", Typeface.BOLD)
    val ROBOTO_CONDENSED: Typeface = Typeface.create("sans-serif-condensed", Typeface.NORMAL)
    val ROBOTO_CONDENSED_BOLD: Typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)

    fun dp(c: Context, v: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), c.resources.displayMetrics).toInt()

    fun dpF(c: Context, v: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.resources.displayMetrics).toInt()

    /** Entry-screen vertical gradient: black 0-44% -> #060914 76% -> #0C1124 100%. */
    fun entryGradientBg(): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(BLACK, 0xFF060914.toInt(), 0xFF0C1124.toInt())
    )

    fun roundedBg(c: Context, fill: Int, radiusDp: Int, strokeColor: Int = 0, strokeDp: Int = 0): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(fill)
            cornerRadius = dpF(c, radiusDp.toFloat()).toFloat()
            if (strokeDp > 0) setStroke(dp(c, strokeDp), strokeColor)
        }

    fun cardBg(c: Context, radiusDp: Int): GradientDrawable =
        roundedBg(c, CARD_BG, radiusDp, CARD_STROKE, 1)

    fun gradientBg(c: Context, from: Int, to: Int, radiusDp: Int): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(from, to)).apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpF(c, radiusDp.toFloat()).toFloat()
            setStroke(dp(c, 1), 0x33FFFFFF)
        }

    fun ripple(c: Context, bg: GradientDrawable, rippleColor: Int = 0x38FFFFFF): RippleDrawable =
        RippleDrawable(ColorStateList.valueOf(rippleColor), bg, null)

    /** Primary gradient CTA (OnBoarding/SystemCheck): bold white, elevation 4dp. */
    fun primaryButton(
        c: Context, text: String, from: Int, to: Int,
        textSp: Float = 16f, minHeightDp: Int = 54, padVDp: Int = 14
    ): AppCompatButton = AppCompatButton(c).apply {
        this.text = text
        isAllCaps = false
        setTextColor(WHITE)
        textSize = textSp
        typeface = ROBOTO_BOLD
        letterSpacing = 0.01f
        gravity = Gravity.CENTER
        minimumHeight = dp(c, minHeightDp)
        setPadding(dp(c, 24), dp(c, padVDp), dp(c, 24), dp(c, padVDp))
        background = ripple(c, gradientBg(c, from, to, 14))
        elevation = dpF(c, 4f).toFloat()
    }

    /** Ghost secondary button (SystemCheck "Skip"). */
    fun ghostButton(
        c: Context, text: String,
        textSp: Float = 15f, minHeightDp: Int = 48, padVDp: Int = 12
    ): AppCompatButton = AppCompatButton(c).apply {
        this.text = text
        isAllCaps = false
        setTextColor(TEXT_SECONDARY)
        textSize = textSp
        typeface = ROBOTO_BOLD
        gravity = Gravity.CENTER
        minimumHeight = dp(c, minHeightDp)
        setPadding(dp(c, 24), dp(c, padVDp), dp(c, 24), dp(c, padVDp))
        background = ripple(
            c, roundedBg(c, 0x14FFFFFF, 14, 0x2AFFFFFF, 1), rippleColor = 0x22FFFFFF
        )
    }

    /** Tinted icon badge used by permission/status rows (square, rounded, tinted fill). */
    fun iconBadge(
        c: Context, iconRes: Int, badgeColor: Int, iconTint: Int,
        boxDp: Int = 40, cornerDp: Int = 12, iconDp: Int = 20
    ): FrameLayout = FrameLayout(c).apply {
        background = roundedBg(c, badgeColor, cornerDp)
        layoutParams = FrameLayout.LayoutParams(dp(c, boxDp), dp(c, boxDp))
        addView(tintedIcon(c, iconRes, iconTint, iconDp).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply { gravity = Gravity.CENTER }
        })
    }

    fun tintedIcon(c: Context, res: Int, tint: Int, sizeDp: Int): ImageView = ImageView(c).apply {
        setImageDrawable(ContextCompat.getDrawable(c, res)?.mutate()?.apply { setTint(tint) })
        scaleType = ImageView.ScaleType.FIT_CENTER
        layoutParams = FrameLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp))
    }

    /** Small status chip ("Required" / "Denied") — pill bg, bold 10.5sp. */
    fun statusChip(c: Context, text: String, bgColor: Int, textColor: Int): TextView = TextView(c).apply {
        this.text = text
        setTextColor(textColor)
        textSize = 10.5f
        typeface = ROBOTO_BOLD
        gravity = Gravity.CENTER
        background = roundedBg(c, bgColor, 100)
        setPadding(dp(c, 8), dpF(c, 3.5f), dp(c, 8), dpF(c, 3.5f))
    }

    fun divider(c: Context, color: Int = DIVIDER, heightDp: Int = 1): View = View(c).apply {
        setBackgroundColor(color)
        layoutParams = android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT, dp(c, heightDp)
        )
    }

    /** Centered title text used by entry brand blocks. */
    fun brandTitle(c: Context, text: String, textSp: Float): TextView = TextView(c).apply {
        this.text = text
        setTextColor(TEXT_PRIMARY)
        textSize = textSp
        typeface = ROBOTO_BOLD
        letterSpacing = -0.01f
        gravity = Gravity.CENTER
    }

    fun brandDescription(c: Context, text: String, textSp: Float): TextView = TextView(c).apply {
        this.text = text
        setTextColor(TEXT_SECONDARY)
        this.textSize = textSp
        gravity = Gravity.CENTER
        maxWidth = dp(c, 320)
        setLineSpacing(dp(c, 2).toFloat(), 1.05f)
    }
}
