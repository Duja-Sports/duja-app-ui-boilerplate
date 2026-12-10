package com.duja.uiboilerplate.feature.stream.ui

import androidx.compose.runtime.Composable
import com.duja.uiboilerplate.core.ui.ConfirmDialog
import com.duja.uiboilerplate.core.ui.ItemsDialog

/** Compose command map — every streaming button maps to one sheet. */
object StreamingDialogs {

    val THEME_NAMES = listOf(
        "Duja Classic", "Crimson & Pitch Green", "Magenta & Cobalt",
        "Royal Blue & Crimson", "Crimson & Electric Blue", "Electric Lime & Charcoal",
        "Frost White & Violet", "Indigo & White", "Cobalt & Emerald",
        "Maroon, Orange & Navy"
    )

    @Composable
    fun ThemePicker(activeIndex: Int = 0, onDismiss: () -> Unit, onPick: (Int) -> Unit = {}) {
        val labels = THEME_NAMES.mapIndexed { idx, name ->
            if (idx == activeIndex) "✓ $name" else "   $name"
        }
        ItemsDialog("Overlay Themes", labels, onItem = onPick, onDismiss = onDismiss)
    }

    @Composable
    fun CameraSource(onDismiss: () -> Unit) {
        ItemsDialog("Select Camera Source", listOf("✓ Phone Back Camera"), onItem = {}, onDismiss = onDismiss)
    }

    @Composable
    fun ExitConfirm(onDismiss: () -> Unit, onYes: () -> Unit = {}) {
        ConfirmDialog("Exit", "Are you sure you want to exit?", "Yes", "No", onPositive = onYes, onDismiss = onDismiss)
    }

    @Composable
    fun Menu(
        isPortrait: Boolean,
        onDismiss: () -> Unit,
        onToggleOrientation: () -> Unit = {},
        onSpeedTest: () -> Unit = {},
        onAccount: () -> Unit = {},
    ) {
        val orientationLabel = if (isPortrait) "Switch to Landscape" else "Switch to Portrait"
        val items = listOf(orientationLabel, "Speed Test", "My Account", "Sign in with Google", "Sign in with Apple")
        ItemsDialog("MENU", items, topRightCancel = true, onDismiss = onDismiss, onItem = { which ->
            when (items[which]) {
                "Speed Test" -> onSpeedTest()
                "My Account" -> onAccount()
                orientationLabel -> onToggleOrientation()
            }
        })
    }
}
