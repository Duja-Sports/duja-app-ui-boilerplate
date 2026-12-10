package com.duja.uiboilerplate.feature.auth

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import com.duja.uiboilerplate.R
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * LoginActivity rebuilt in Kotlin, layout only (solid black, no gradient).
 * Portrait: logo stacked over Google/Apple/Guest in a fill-viewport ScrollView.
 * Landscape: logo left (0.38), buttons right (0.62). Compact = height <= 760dp.
 * No sign-in flows in this phase — buttons are visual only.
 */
object LoginScreen {

    fun build(c: Context, isLandscape: Boolean): View {
        val compact = !isLandscape && c.resources.configuration.screenHeightDp <= 760
        val pad = if (compact) 20 else 32
        val logoSize = if (isLandscape) 200 else if (compact) 168 else 220
        val contentWidthDp = if (isLandscape) 300
            else (c.resources.configuration.screenWidthDp - 72).coerceIn(220, 300)

        val brand = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(ImageView(c).apply {
                setImageResource(R.mipmap.ic_launcher)
                scaleType = ImageView.ScaleType.FIT_CENTER
                layoutParams = LinearLayout.LayoutParams(
                    UiTheme.dp(c, logoSize), UiTheme.dp(c, logoSize)
                ).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    bottomMargin = UiTheme.dp(c, if (isLandscape) 0 else if (compact) 20 else 32)
                }
            })
        }

        val content = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(UiTheme.dp(c, 16), UiTheme.dp(c, 8), UiTheme.dp(c, 16), UiTheme.dp(c, 8))
            addView(styledButton(c, "Sign in with Google", true, contentWidthDp, R.drawable.google_logo, null))
            addView(appleButton(c, contentWidthDp))
            addView(styledButton(c, "Continue as Guest", false, contentWidthDp, 0, null))
            addView(TextView(c).apply {
                text = "Guest mode requires login every time you open the app.\nGoogle or Apple Sign-In will remember you."
                textSize = 12f
                setTextColor(0x88FFFFFF.toInt())
                gravity = Gravity.CENTER
                setPadding(0, UiTheme.dp(c, 20), 0, 0)
            })
        }

        return if (isLandscape) {
            LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                setBackgroundColor(Color.BLACK)
                setPadding(UiTheme.dp(c, pad), UiTheme.dp(c, pad), UiTheme.dp(c, pad), UiTheme.dp(c, pad))
                addView(brand, LinearLayout.LayoutParams(0, -1, 0.38f))
                val scroll = ScrollView(c).apply {
                    isFillViewport = true
                    addView(content.apply {
                        layoutParams = android.view.ViewGroup.LayoutParams(-1, -2)
                    })
                }
                addView(scroll, LinearLayout.LayoutParams(0, -1, 0.62f))
            }
        } else {
            val root = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Color.BLACK)
                setPadding(UiTheme.dp(c, pad), UiTheme.dp(c, pad), UiTheme.dp(c, pad), UiTheme.dp(c, pad))
                gravity = Gravity.CENTER_VERTICAL
                addView(brand)
                addView(content)
            }
            ScrollView(c).apply {
                isFillViewport = true
                setBackgroundColor(Color.BLACK)
                addView(root, android.view.ViewGroup.LayoutParams(-1, -2))
            }
        }
    }

    private fun styledButton(
        c: Context, text: String, isPrimary: Boolean, widthDp: Int, iconRes: Int, tintList: ColorStateList?
    ): MaterialButton = MaterialButton(c).apply {
        this.text = text
        isAllCaps = true
        textSize = 15f
        if (isPrimary) {
            backgroundTintList = ColorStateList.valueOf(Color.WHITE)
            setTextColor(Color.BLACK)
            if (iconRes != 0) {
                icon = androidx.core.content.ContextCompat.getDrawable(c, iconRes)
                iconTint = tintList
                iconGravity = MaterialButton.ICON_GRAVITY_TEXT_START
            }
        } else {
            backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
            setTextColor(Color.WHITE)
            strokeColor = ColorStateList.valueOf(Color.WHITE)
            strokeWidth = 2 // raw px, exactly as old code
        }
        setPadding(UiTheme.dp(c, 24), UiTheme.dp(c, 14), UiTheme.dp(c, 24), UiTheme.dp(c, 14))
        cornerRadius = UiTheme.dp(c, 12)
        layoutParams = LinearLayout.LayoutParams(UiTheme.dp(c, widthDp), -2).apply {
            bottomMargin = UiTheme.dp(c, 12)
            gravity = Gravity.CENTER_HORIZONTAL
        }
    }

    private fun appleButton(c: Context, widthDp: Int): MaterialButton = styledButton(
        c, "Sign in with Apple", true, widthDp, R.drawable.apple_logo,
        ColorStateList.valueOf(Color.BLACK)
    )
}
