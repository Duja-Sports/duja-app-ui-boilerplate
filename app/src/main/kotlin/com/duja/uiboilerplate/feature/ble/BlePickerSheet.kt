package com.duja.uiboilerplate.feature.ble

import android.app.Activity
import android.app.Dialog
import android.content.res.Configuration
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.duja.uiboilerplate.core.ui.SheetKit
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * BleDeviceSelectionDialog rebuilt in Kotlin, layout only.
 * States: SCANNING (spinner + text) · FOUND (rows) · EMPTY ("No BLE devices found").
 * RESCAN (shown after scan) re-shows SCANNING visually — no real scan this phase.
 * Row tap dismisses (silent connect is logic-phase).
 */
object BlePickerSheet {

    enum class State { SCANNING, FOUND, EMPTY }

    fun show(
        act: Activity,
        state: State = State.FOUND,
        devices: List<String> = listOf("DUJA_SPORTS_SCORE_DONGLE (0A:1B:2C:3D:4E:5F)")
    ): Dialog {
        val c = act
        val landscape = c.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val root = SheetKit.sheetRoot(c, padDp = 16)
        root.addView(SheetKit.title(c, "SELECT BLE DEVICE").apply {
            setPadding(0, 0, 0, UiTheme.dp(c, 4))
        })
        root.addView(TextView(c).apply {
            text = "Tap a device to connect to scoreboard"
            setTextColor(UiTheme.SHEET_TEXT_DIM)
            textSize = 11f
            setPadding(0, 0, 0, UiTheme.dp(c, 16))
        })

        var dlg: Dialog? = null
        if (state == State.SCANNING) {
            root.addView(ProgressBar(c).apply {
                indeterminateDrawable?.setTint(UiTheme.SHEET_ORANGE)
                layoutParams = LinearLayout.LayoutParams(-1, UiTheme.dp(c, 48))
            })
        }

        when (state) {
            State.SCANNING, State.EMPTY -> root.addView(TextView(c).apply {
                text = if (state == State.SCANNING) "Scanning for BLE devices..." else "No BLE devices found"
                setTextColor(UiTheme.SHEET_TEXT_SEC)
                textSize = 13f
                gravity = Gravity.CENTER
                setPadding(0, UiTheme.dp(c, 32), 0, UiTheme.dp(c, 32))
                layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
            })
            State.FOUND -> {
                val list = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
                devices.forEachIndexed { idx, label ->
                    if (idx > 0) list.addView(SheetKit.divider(c))
                    list.addView(SheetKit.listRow(c, label) { dlg?.dismiss() }.apply {
                        textSize = 14f
                        setPadding(
                            UiTheme.dp(c, 12), UiTheme.dp(c, 16),
                            UiTheme.dp(c, 12), UiTheme.dp(c, 16)
                        )
                    })
                }
                root.addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
            }
        }

        val bottom = LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
            setPadding(0, UiTheme.dp(c, 16), 0, 0)
        }
        if (state != State.SCANNING) {
            bottom.addView(SheetKit.sheetButton(
                c, "RESCAN", UiTheme.SHEET_TEXT, UiTheme.SURFACE_MED, 12f, bold = true,
                padHDp = 16, padVDp = 8
            ) {
                dlg?.dismiss()
                show(act, State.SCANNING, devices)
            }.apply {
                layoutParams = LinearLayout.LayoutParams(-2, -2).apply { marginEnd = UiTheme.dp(c, 12) }
            })
        }
        bottom.addView(SheetKit.cancelPill(c, "CANCEL") { dlg?.dismiss() }.apply {
            textSize = 12f
            setPadding(UiTheme.dp(c, 16), UiTheme.dp(c, 8), UiTheme.dp(c, 16), UiTheme.dp(c, 8))
        })
        root.addView(bottom)

        val (wR, hR) = if (landscape) 0.70f to 0.72f else 0.95f to 0.60f
        return SheetKit.show(act, root, wR, hR).also { dlg = it }
    }
}
