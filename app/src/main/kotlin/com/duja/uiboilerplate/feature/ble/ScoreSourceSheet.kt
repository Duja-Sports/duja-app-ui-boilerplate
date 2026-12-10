package com.duja.uiboilerplate.feature.ble

import android.app.Activity
import android.app.Dialog
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import com.duja.uiboilerplate.core.ui.SheetKit
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * ScoreSourceDialog rebuilt in Kotlin, layout only.
 * Radios: No Score / Web / Bluetooth (350ms dispatch in old = close + chain
 * to BLE picker; here BLE tap dismisses and calls [onBleChosen]).
 * No prefs saved in this phase. Same layout both orientations; CANCEL pill
 * sits top-right in the header (Match/Club style), status line under it.
 */
object ScoreSourceSheet {

    enum class Option(val title: String, val desc: String) {
        NONE("No Score", "No live scoring is available for streaming"),
        WEB("Web", "Updates team scores every 3 minutes using the Play-Cricket web widget"),
        BLE(
            "Bluetooth",
            "Provides instant ball-by-ball updates via Bluetooth. Requires a Duja Scoreboard or Duja Dongle (available on our website). Play-Cricket Scorer App must connect to the Duja Scoreboard or Dongle using the \"External Scoreboard\" option."
        )
    }

    fun show(
        act: Activity,
        selected: Option = Option.NONE,
        bleDeviceName: String? = null,
        ukRestricted: Boolean = false,
        onBleChosen: () -> Unit = {}
    ): Dialog {
        val c = act
        val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        var dlg: Dialog? = null
        val root = SheetKit.sheetRoot(c, padDp = 14)
        root.addView(
            SheetKit.headerTitleCancel(c, "SELECT LIVE SCORING SOURCE") { dlg?.dismiss() }
        )

        val status = TextView(c).apply {
            text = statusText(selected, bleDeviceName)
            setTextColor(0x994CAF50.toInt())
            textSize = 12f
            setPadding(0, UiTheme.dp(c, 8), 0, UiTheme.dp(c, 8))
        }
        root.addView(status)

        val group = RadioGroup(c).apply {
            orientation = LinearLayout.VERTICAL
            background = UiTheme.roundedBg(c, UiTheme.SURFACE, 10)
            setPadding(UiTheme.dp(c, 8), UiTheme.dp(c, 6), UiTheme.dp(c, 8), UiTheme.dp(c, 6))
        }
        Option.entries.forEach { opt ->
            val restricted = ukRestricted && opt != Option.NONE
            group.addView(RadioButton(c).apply {
                tag = opt
                text = spanned(c, opt, restricted)
                textSize = 15f
                buttonTintList = android.content.res.ColorStateList.valueOf(UiTheme.SHEET_GREEN)
                // Tighter rows (user): 6dp vertical padding -> 12dp gap between
                // options (was 24dp with 12dp top+bottom padding each side).
                setPadding(UiTheme.dp(c, 12), UiTheme.dp(c, 6), UiTheme.dp(c, 8), UiTheme.dp(c, 6))
                isChecked = opt == selected
                isEnabled = !restricted
                if (restricted) alpha = 0.5f
            }, RadioGroup.LayoutParams(-1, -2))
        }

        val scroll = ScrollView(c).apply {
            isVerticalScrollBarEnabled = true
            addView(group)
        }
        // Max-height cap 78% (portrait) / 56% (landscape): shrink after measure.
        // Cap: fraction of screen, but leave room for pads + header (title +
        // top-right Cancel) + status line so the whole dialog fits short
        // screens (720p) without clipping.
        val hDp = c.resources.configuration.screenHeightDp.coerceAtLeast(320)
        val capFrac = if (landscape) 0.56f else 0.78f
        val capDp = minOf(hDp * capFrac, (hDp - 128).toFloat()).coerceAtLeast(180f)
        val capPx = UiTheme.dp(c, capDp.toInt())
        scroll.layoutParams = LinearLayout.LayoutParams(-1, -2)
        root.addView(scroll)

        group.setOnCheckedChangeListener { rg, _ ->
            var opt: Option? = null
            for (i in 0 until rg.childCount) {
                val rb = rg.getChildAt(i) as? RadioButton ?: continue
                if (rb.isChecked) { opt = rb.tag as? Option; break }
            }
            if (opt == null) return@setOnCheckedChangeListener
            status.text = statusText(opt, bleDeviceName)
            status.setTextColor(UiTheme.SHEET_GREEN)
            if (opt == Option.BLE && !ukRestricted) {
                dlg?.dismiss()
                onBleChosen()
            }
        }

        val widthRatio = if (landscape) 0.78f else 0.94f
        val dlgShown = SheetKit.show(act, root, widthRatio).also { dlg = it }
        root.post {
            val h = minOf(group.measuredHeight, capPx)
            if (h > 0) {
                scroll.layoutParams = LinearLayout.LayoutParams(-1, h)
                root.requestLayout()
            }
        }
        return dlgShown
    }

    private fun statusText(opt: Option, bleDeviceName: String?): String = when (opt) {
        Option.NONE -> "✓ No Score"
        Option.WEB -> "✓ Web"
        Option.BLE -> if (bleDeviceName != null) "✓ Bluetooth · $bleDeviceName"
                      else "✓ Bluetooth · No device connected"
    }

    private fun spanned(c: android.content.Context, opt: Option, restricted: Boolean): SpannableStringBuilder {
        val sb = SpannableStringBuilder()
        sb.append(opt.title)
        sb.setSpan(StyleSpan(Typeface.BOLD), 0, opt.title.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        sb.setSpan(ForegroundColorSpan(Color.WHITE), 0, opt.title.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        sb.setSpan(RelativeSizeSpan(1.08f), 0, opt.title.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        val descStart = sb.length
        sb.append("\n" + opt.desc)
        sb.setSpan(ForegroundColorSpan(UiTheme.SHEET_TEXT_SEC), descStart, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        sb.setSpan(RelativeSizeSpan(0.87f), descStart, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        if (restricted) {
            val ukStart = sb.length
            sb.append("   UK Only")
            sb.setSpan(StyleSpan(Typeface.BOLD), ukStart, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            sb.setSpan(ForegroundColorSpan(0xFFFF5252.toInt()), ukStart, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            sb.setSpan(RelativeSizeSpan(0.85f), ukStart, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return sb
    }
}
