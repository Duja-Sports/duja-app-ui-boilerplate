package com.duja.uiboilerplate.feature.stream.ui

import android.app.Activity
import com.duja.uiboilerplate.core.ui.SheetKit
import com.duja.uiboilerplate.feature.account.AccountSheet
import com.duja.uiboilerplate.feature.ble.BlePickerSheet
import com.duja.uiboilerplate.feature.ble.ScoreSourceSheet
import com.duja.uiboilerplate.feature.playcricket.ClubPickerSheet
import com.duja.uiboilerplate.feature.playcricket.MatchPickerSheet
import com.duja.uiboilerplate.feature.resolution.ResolutionSheet
import com.duja.uiboilerplate.feature.resolution.SpeedTestSheet
import com.duja.uiboilerplate.feature.youtube.LinkedPanel
import com.duja.uiboilerplate.feature.youtube.StreamUrlSheet

/**
 * Command pattern — every streaming button maps to exactly one sheet here.
 * UI-only phase: sheets show/dismiss; the only outward action is the Menu
 * orientation toggle (real requestedOrientation, as in old preview).
 * Theme names are the real assets theme display names.
 */
object StreamingDialogs {

    val THEME_NAMES = listOf(
        "Duja Classic", "Crimson & Pitch Green", "Magenta & Cobalt",
        "Royal Blue & Crimson", "Crimson & Electric Blue", "Electric Lime & Charcoal",
        "Frost White & Violet", "Indigo & White", "Cobalt & Emerald",
        "Maroon, Orange & Navy"
    )

    fun showClub(act: Activity) =
        ClubPickerSheet.show(act, ClubPickerSheet.State.INITIAL, "Demo Cricket Club")

    fun showMatch(act: Activity) = MatchPickerSheet.show(act)

    fun showScore(act: Activity): android.app.Dialog =
        ScoreSourceSheet.show(act, ScoreSourceSheet.Option.NONE) {
            BlePickerSheet.show(act, BlePickerSheet.State.FOUND)
        }

    fun showStream(act: Activity) =
        StreamUrlSheet.show(act, StreamUrlSheet.Mode.YT_RTMP, LinkedPanel.LinkedState.GUEST)

    fun showResolution(act: Activity) = ResolutionSheet.show(act)

    fun showThemePicker(act: Activity, activeIndex: Int = 0): android.app.Dialog {
        val labels = THEME_NAMES.mapIndexed { idx, name ->
            if (idx == activeIndex) "✓ $name" else "   $name"
        }
        val portrait = act.resources.configuration.orientation ==
            android.content.res.Configuration.ORIENTATION_PORTRAIT
        return SheetKit.items(act, "Overlay Themes", labels, widthRatio = if (portrait) 0.90f else 0.50f) { }
    }

    fun showCameraSource(act: Activity): android.app.Dialog {
        val portrait = act.resources.configuration.orientation ==
            android.content.res.Configuration.ORIENTATION_PORTRAIT
        return SheetKit.items(
            act, "Select Camera Source", listOf("✓ Phone Back Camera"),
            widthRatio = if (portrait) 0.90f else 0.50f
        ) { }
    }

    fun showExitConfirm(act: Activity, onYes: () -> Unit = {}): android.app.Dialog =
        SheetKit.confirm(act, "Exit", "Are you sure you want to exit?", "Yes", "No") { onYes() }

    fun showMenu(act: Activity, isPortrait: Boolean, onToggleOrientation: () -> Unit): android.app.Dialog {
        val orientationLabel = if (isPortrait) "Switch to Landscape" else "Switch to Portrait"
        // Guest menu (signed-in drops the two sign-in rows — logic phase binds real state)
        val items = listOf(orientationLabel, "Speed Test", "My Account", "Sign in with Google", "Sign in with Apple")
        return SheetKit.items(act, "MENU", items, widthRatio = if (isPortrait) 0.90f else 0.50f, topRightCancel = true) { which ->
            when (items[which]) {
                "Speed Test" -> SpeedTestSheet.show(act)
                "My Account" -> AccountSheet.show(act, AccountSheet.Variant.GUEST)
                orientationLabel -> {
                    val target = orientationLabel.removePrefix("Switch to ")
                    SheetKit.confirm(
                        act, "Change Orientation",
                        "Are you sure you want to change to $target?",
                        positive = "Yes", negative = "No"
                    ) { onToggleOrientation() }
                }
                else -> { /* sign-in flows are logic-phase */ }
            }
        }
    }
}
