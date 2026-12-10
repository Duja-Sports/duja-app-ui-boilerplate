package com.duja.uiboilerplate.feature.youtube

import android.content.Context
import android.graphics.Color
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * Shared StreamUrlDialog field styling (styledLabel/styledSubtitle/
 * styleEditText/createFieldWithCopy) — layout only: eye toggles the
 * masked/revealed text visually; clipboard copy is logic-phase.
 */
object StreamUrlFields {

    fun label(c: Context, text: String): TextView = TextView(c).apply {
        this.text = text
        setTextColor(UiTheme.SHEET_TEXT_SEC)
        textSize = 14f
        typeface = UiTheme.ROBOTO_BOLD
        setPadding(0, UiTheme.dp(c, 10), 0, UiTheme.dp(c, 4))
    }

    fun subtitle(c: Context, text: String): TextView = TextView(c).apply {
        this.text = text
        setTextColor(UiTheme.SHEET_TEXT_DIM)
        textSize = 13f
        setPadding(0, 0, 0, UiTheme.dp(c, 10))
    }

    fun mask(value: String): String =
        if (value.length <= 4) value else "●".repeat(value.length - 4) + value.takeLast(4)

    /**
     * EditText + 👁 button row. [plainValue] non-null & [masked]=true shows
     * masked text first; eye tap toggles masked<->plain (icon 👁‍🗨 when revealed).
     * Disabled (Linked mode URL) renders text in dim colour.
     */
    fun fieldWithEye(
        c: Context,
        hint: String = "",
        plainValue: String? = null,
        masked: Boolean = true,
        enabled: Boolean = true,
        uriInput: Boolean = false
    ): LinearLayout {
        val edit = EditText(c).apply {
            this.hint = hint
            setTextColor(if (enabled) 0xEEFFFFFF.toInt() else UiTheme.SHEET_TEXT_DIM)
            setHintTextColor(0x44FFFFFF)
            textSize = 15f
            typeface = UiTheme.ROBOTO_CONDENSED
            background = UiTheme.roundedBg(c, 0x15FFFFFF, 8)
            setPadding(UiTheme.dp(c, 10), UiTheme.dp(c, 10), UiTheme.dp(c, 10), UiTheme.dp(c, 10))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or
                if (uriInput) InputType.TYPE_TEXT_VARIATION_URI else 0
            isEnabled = enabled
            if (plainValue != null) setText(if (masked) mask(plainValue) else plainValue)
        }
        val eye = TextView(c).apply {
            text = "👁"
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER
            background = UiTheme.roundedBg(c, 0x22FFFFFF, 8)
            setPadding(UiTheme.dp(c, 8), UiTheme.dp(c, 8), UiTheme.dp(c, 8), UiTheme.dp(c, 8))
            layoutParams = LinearLayout.LayoutParams(-2, -1).apply { marginStart = UiTheme.dp(c, 6) }
            isClickable = true
        }
        var revealed = !masked
        eye.setOnClickListener {
            if (plainValue != null && masked) {
                revealed = !revealed
                edit.setText(if (revealed) plainValue else mask(plainValue))
                eye.text = if (revealed) "👁‍🗨" else "👁"
                edit.setSelection(edit.text.length)
            }
        }
        return LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(edit, LinearLayout.LayoutParams(0, -2, 1f))
            addView(eye)
        }
    }
}
