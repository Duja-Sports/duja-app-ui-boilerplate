package com.duja.uiboilerplate

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.duja.uiboilerplate.app.UiGalleryActivity
import com.duja.uiboilerplate.core.ui.EntryScaffold
import com.duja.uiboilerplate.core.ui.UiTheme
import com.duja.uiboilerplate.feature.stream.ui.StreamingUiPreviewActivity

/**
 * Boilerplate launcher: demonstrates [EntryScaffold] + [UiTheme] buttons and
 * routes into the ported gallery / streaming preview. This is the first screen
 * to check after creating a new app from this boilerplate.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(buildRoot(isLandscape()))
    }

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        setContentView(buildRoot(newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE))
    }

    private fun isLandscape(): Boolean =
        resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    private fun buildRoot(land: Boolean): android.view.View {
        val c = this

        val card = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            background = UiTheme.cardBg(c, 14)
            setPadding(UiTheme.dp(c, 16), UiTheme.dp(c, 16), UiTheme.dp(c, 16), UiTheme.dp(c, 16))
            addView(TextView(c).apply {
                text = "Theme: UiTheme · Sheets: SheetKit · Scaffold: EntryScaffold"
                setTextColor(UiTheme.TEXT_PRIMARY)
                textSize = 14f
                typeface = UiTheme.ROBOTO_BOLD
                setPadding(0, 0, 0, UiTheme.dp(c, 6))
            })
            addView(TextView(c).apply {
                text = "32 screens/sheets ported (onboarding, login, streaming, " +
                    "playcricket, youtube, ble, resolution, account)."
                setTextColor(UiTheme.TEXT_SECONDARY)
                textSize = 13f
            })
        }

        val bottom = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            addView(UiTheme.primaryButton(c, "Open UI Gallery", UiTheme.BLUE, UiTheme.PURPLE).apply {
                setOnClickListener {
                    startActivity(Intent(c, UiGalleryActivity::class.java))
                }
            })
            addView(UiTheme.ghostButton(c, "Open Streaming Preview").apply {
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = UiTheme.dp(c, 10)
                }
                setOnClickListener {
                    startActivity(Intent(c, StreamingUiPreviewActivity::class.java))
                }
            })
        }

        return EntryScaffold.build(
            c, land, compact = false,
            title = getString(R.string.boilerplate_welcome),
            description = getString(R.string.boilerplate_subtitle),
            topContent = card,
            bottomContent = bottom,
            pinBottom = true,
            brandEmphasis = true
        )
    }
}
