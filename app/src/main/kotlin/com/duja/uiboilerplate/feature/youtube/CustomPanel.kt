package com.duja.uiboilerplate.feature.youtube

import android.content.Context
import android.view.View
import android.widget.LinearLayout

/**
 * Strategy panel — Custom RTMP mode (StreamUrlDialog Mode C), layout only.
 * Full RTMP/RTMPS URL field (URI input variation), eye = copy-only visual.
 */
object CustomPanel {

    fun build(c: Context): View {
        val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        col.addView(StreamUrlFields.subtitle(
            c, "Enter the full RTMP or RTMPS URL from any streaming provider — Twitch, Facebook Live, custom servers, etc."
        ))
        col.addView(StreamUrlFields.label(c, "Server URL"))
        col.addView(StreamUrlFields.fieldWithEye(
            c,
            hint = "rtmp://server.example.com/live/streamkey",
            plainValue = null, masked = false, uriInput = true
        ))
        return col
    }
}
