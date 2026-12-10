package com.duja.uiboilerplate.feature.youtube

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * Strategy panel — YouTube RTMP mode (StreamUrlDialog Mode B), layout only.
 * Server spinner (x/a/y/b.rtmp.youtube.com, dropdown bg #1A1A35) + masked
 * Stream Key field with eye.
 */
object YtRtmpPanel {

    val SERVERS = listOf(
        "x.rtmp.youtube.com", "a.rtmp.youtube.com",
        "y.rtmp.youtube.com", "b.rtmp.youtube.com"
    )

    fun build(c: Context): View {
        val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        col.addView(StreamUrlFields.subtitle(
            c, "Manually enter the YouTube RTMP server and stream key from YouTube Studio → Go Live → Stream Settings"
        ))
        col.addView(StreamUrlFields.label(c, "YouTube Server"))
        col.addView(serverSpinner(c))
        col.addView(StreamUrlFields.label(c, "Stream Key"))
        col.addView(StreamUrlFields.fieldWithEye(c, hint = "Enter stream key", plainValue = "", masked = true))
        return col
    }

    private fun serverSpinner(c: Context): Spinner {
        val adapter = object : ArrayAdapter<String>(c, android.R.layout.simple_spinner_item, SERVERS) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
                rowView(c, getItem(position) ?: "", dropdown = false)

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View =
                rowView(c, getItem(position) ?: "", dropdown = true)
        }
        return Spinner(c).apply {
            this.adapter = adapter
            background = UiTheme.roundedBg(c, 0x15FFFFFF, 8)
            setPadding(UiTheme.dp(c, 12), UiTheme.dp(c, 12), UiTheme.dp(c, 12), UiTheme.dp(c, 12))
            layoutParams = LinearLayout.LayoutParams(-1, -2)
        }
    }

    private fun rowView(c: Context, text: String, dropdown: Boolean): TextView = TextView(c).apply {
        this.text = text
        setTextColor(0xEEFFFFFF.toInt())
        textSize = 14f
        gravity = Gravity.CENTER_VERTICAL
        if (dropdown) {
            setBackgroundColor(0xFF1A1A35.toInt())
            setPadding(UiTheme.dp(c, 12), UiTheme.dp(c, 10), UiTheme.dp(c, 12), UiTheme.dp(c, 10))
        }
    }
}
