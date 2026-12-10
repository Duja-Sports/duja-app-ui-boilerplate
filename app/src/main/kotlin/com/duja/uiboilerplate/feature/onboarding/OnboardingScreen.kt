package com.duja.uiboilerplate.feature.onboarding

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.duja.uiboilerplate.R
import com.duja.uiboilerplate.core.ui.EntryScaffold
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * Strategy (preview variants) — OnBoardingActivity rebuilt in Kotlin, layout only.
 * SPLASH (~450ms welcome, no card/button) · MISSING perms (Required chips,
 * Allow Permissions) · DENIED (Denied chips, Open App Settings orange gradient).
 * Portrait = stacked scroll + pinned bottom; landscape = split via EntryScaffold.
 * No permission requests / navigation in this phase.
 */
object OnboardingScreen {

    enum class Variant { SPLASH, MISSING, DENIED }

    private data class PermRow(
        val icon: Int, val accent: Int, val badgeBg: Int, val title: String, val subtitle: String
    )

    private val ROWS = listOf(
        PermRow(R.drawable.ic_usb_camera, UiTheme.CYAN, 0x246ACDFF, "Camera", "Live match video"),
        PermRow(R.drawable.ic_mic_on, 0xFFB388FF.toInt(), 0x268B5CF6, "Microphone", "Match & commentary audio"),
        PermRow(R.drawable.ic_perm_bluetooth, 0xFF38BDF8.toInt(), 0x2438BDF8, "Nearby Devices", "Duja Bluetooth scoreboards"),
        PermRow(R.drawable.ic_perm_location, UiTheme.AMBER, 0x24FFA726, "Location", "Bluetooth scan on this Android"),
        PermRow(R.drawable.ic_perm_storage, 0xFF66BB6A.toInt(), 0x244CAF50, "Storage", "Save recordings locally")
    )

    fun build(c: Context, isLandscape: Boolean, variant: Variant = Variant.MISSING): View {
        val compact = !isLandscape && c.resources.configuration.screenHeightDp <= 720
        val title = when (variant) {
            Variant.SPLASH -> "Welcome to Duja Sports Cricket"
            else -> "Permissions Required"
        }
        val description = when (variant) {
            Variant.SPLASH -> "Let's get you set up"
            Variant.DENIED -> "Enable denied permissions in App Settings."
            else -> "Needed to stream video, audio, and scoreboards."
        }
        val card = if (variant == Variant.SPLASH) null else permissionCard(c, isLandscape, compact, variant == Variant.DENIED)
        val bottom = bottomBar(c, isLandscape, compact, variant)
        // Portrait (user): button flows under the card (not pinned low);
        // splash gets the emphasised brand block to fill the screen.
        return EntryScaffold.build(
            c, isLandscape, compact, title, description, card, bottom,
            pinBottom = isLandscape, brandEmphasis = variant == Variant.SPLASH
        )
    }

    private fun permissionCard(c: Context, isLandscape: Boolean, compact: Boolean, denied: Boolean): LinearLayout {
        val small = compact || isLandscape
        val radius = if (small) 16 else 20
        val padH = if (small) 13 else 16
        val padV = if (small) 10 else 13
        val badge = if (small) 36 else 40
        val icon = if (small) 18 else 20
        val titleSp = if (small) 14f else 15f
        val subSp = if (small) 12f else 12.5f
        // Preview shows the 3 runtime rows (Camera/Mic/Nearby); Location/Storage
        // rows exist in ROWS for pre-API31/legacy states, unused in preview.
        val rows = ROWS.take(3)
        return LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            background = UiTheme.cardBg(c, radius)
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = UiTheme.dp(c, if (isLandscape) 12 else if (compact) 8 else 16)
            }
            rows.forEachIndexed { idx, row ->
                if (idx > 0) addView(View(c).apply {
                    setBackgroundColor(UiTheme.DIVIDER)
                    layoutParams = LinearLayout.LayoutParams(-1, UiTheme.dp(c, 1)).apply {
                        marginStart = UiTheme.dp(c, 66); marginEnd = UiTheme.dp(c, 14)
                    }
                })
                addView(LinearLayout(c).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(UiTheme.dp(c, padH), UiTheme.dp(c, padV), UiTheme.dp(c, padH), UiTheme.dp(c, padV))
                    addView(UiTheme.iconBadge(c, row.icon, row.badgeBg, row.accent, badge, if (small) 10 else 12, icon).apply {
                        layoutParams = (layoutParams as FrameLayout.LayoutParams).apply {
                            marginEnd = UiTheme.dp(c, 12)
                        }
                    })
                    val texts = LinearLayout(c).apply {
                        orientation = LinearLayout.VERTICAL
                        addView(TextView(c).apply {
                            text = row.title
                            setTextColor(Color.WHITE)
                            textSize = titleSp
                            typeface = UiTheme.ROBOTO_BOLD
                        })
                        addView(TextView(c).apply {
                            text = row.subtitle
                            setTextColor(UiTheme.TEXT_MUTED)
                            textSize = subSp
                            setPadding(0, UiTheme.dp(c, 1), 0, 0)
                        })
                    }
                    addView(texts, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = UiTheme.dp(c, 8) })
                    addView(
                        if (denied) UiTheme.statusChip(c, "Denied", 0x22F44336, UiTheme.SOFT_RED)
                        else UiTheme.statusChip(c, "Required", 0x16FFFFFF, UiTheme.TEXT_SECONDARY)
                    )
                })
            }
        }
    }

    private fun bottomBar(c: Context, isLandscape: Boolean, compact: Boolean, variant: Variant): LinearLayout {
        val small = compact || isLandscape
        return LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            val denied = variant == Variant.DENIED
            val (from, to) = if (denied) UiTheme.GRADIENT_ORANGE_FROM to UiTheme.GRADIENT_ORANGE_TO
                             else UiTheme.GRADIENT_BLUE to UiTheme.GRADIENT_PURPLE
            val button = UiTheme.primaryButton(
                c,
                if (denied) "Open App Settings" else "Allow Permissions",
                from, to,
                textSp = if (small) 15f else 16f,
                minHeightDp = if (small) 48 else 54,
                padVDp = if (small) 11 else 14
            ).apply {
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = UiTheme.dp(c, if (isLandscape) 6 else if (compact) 6 else 10)
                }
            }
            addView(button)
            // privacy footer: shield + text, centred
            addView(LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL or Gravity.CENTER_HORIZONTAL
                setPadding(UiTheme.dp(c, 8), UiTheme.dp(c, 2), UiTheme.dp(c, 8), UiTheme.dp(c, 2))
                addView(UiTheme.tintedIcon(c, R.drawable.ic_perm_shield, UiTheme.CYAN, 13).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        UiTheme.dp(c, 13), UiTheme.dp(c, 13)
                    ).apply { marginEnd = UiTheme.dp(c, 6) }
                })
                addView(TextView(c).apply {
                    text = "Only used while streaming or pairing"
                    setTextColor(UiTheme.TEXT_MUTED)
                    textSize = 11.5f
                })
            })
            if (variant == Variant.SPLASH) visibility = View.INVISIBLE
        }
    }
}
