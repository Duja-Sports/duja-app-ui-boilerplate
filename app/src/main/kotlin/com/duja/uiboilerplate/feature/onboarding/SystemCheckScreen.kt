package com.duja.uiboilerplate.feature.onboarding

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.duja.uiboilerplate.R
import com.duja.uiboilerplate.core.ui.EntryScaffold
import com.duja.uiboilerplate.core.ui.UiTheme

/**
 * Strategy (preview states) — SystemCheckActivity rebuilt in Kotlin, layout only.
 * LOADING (spinner card) · NO_INTERNET (no skip) · BLUETOOTH_OFF / LOCATION_OFF
 * (with Skip). Blocking header = state title + "Resolve to continue streaming.".
 * No probes/navigation in this phase.
 */
object SystemCheckScreen {

    enum class State(val cardTitle: String, val cardBody: String, val buttonLabel: String, val showSkip: Boolean) {
        LOADING("System Check", "Verifying network and Bluetooth.", "Fix Issue", false),
        NO_INTERNET("No Internet", "Check Wi-Fi or mobile data and try again.", "Network Settings", false),
        BLUETOOTH_OFF("Bluetooth Off", "Required for Duja Scoreboards & Dongle overlays.", "Bluetooth Settings", true),
        LOCATION_OFF("Location Off", "Needed for Bluetooth scoreboards on this Android version.", "Location Settings", true)
    }

    fun build(c: Context, isLandscape: Boolean, state: State = State.NO_INTERNET): View {
        val compact = !isLandscape && c.resources.configuration.screenHeightDp <= 720
        val headerTitle = if (state == State.LOADING) "Duja Cricket" else state.cardTitle
        val headerDesc = if (state == State.LOADING) "Checking connection & devices..." else "Resolve to continue streaming."
        val card = statusCard(c, isLandscape, compact, state)
        val bottom = bottomBar(c, isLandscape, compact, state)
        // Portrait (user, same as OnBoarding): buttons flow under the card,
        // not pinned low at the bottom of the screen.
        return EntryScaffold.build(
            c, isLandscape, compact, headerTitle, headerDesc, card, bottom,
            pinBottom = isLandscape
        )
    }

    private fun statusCard(c: Context, isLandscape: Boolean, compact: Boolean, state: State): LinearLayout {
        val small = compact || isLandscape
        val pad = if (small) 14 else 18
        val badge = if (compact) 38 else 42
        val iconSz = if (compact) 20 else 22
        return LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = UiTheme.cardBg(c, if (small) 16 else 20)
            setPadding(UiTheme.dp(c, pad), UiTheme.dp(c, pad), UiTheme.dp(c, pad), UiTheme.dp(c, pad))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = UiTheme.dp(c, if (isLandscape) 12 else if (compact) 8 else 16)
            }
            // badge: spinner while LOADING, tinted icon when blocking
            val badgeView = FrameLayout(c).apply {
                layoutParams = FrameLayout.LayoutParams(UiTheme.dp(c, badge), UiTheme.dp(c, badge)).apply {
                    marginEnd = UiTheme.dp(c, 12)
                }
                if (state == State.LOADING) {
                    background = UiTheme.roundedBg(c, 0x226ACDFF, 12)
                    addView(ProgressBar(c).apply {
                        indeterminateDrawable?.setTint(UiTheme.CYAN)
                        layoutParams = FrameLayout.LayoutParams(
                            UiTheme.dp(c, iconSz), UiTheme.dp(c, iconSz)
                        ).apply { gravity = Gravity.CENTER }
                    })
                } else {
                    val (iconRes, tint, bg) = when (state) {
                        State.NO_INTERNET -> Triple(R.drawable.ic_perm_wifi, UiTheme.SOFT_RED, 0x24F44336)
                        State.BLUETOOTH_OFF -> Triple(R.drawable.ic_perm_bluetooth, 0xFF38BDF8.toInt(), 0x2438BDF8)
                        State.LOCATION_OFF -> Triple(R.drawable.ic_perm_location, UiTheme.AMBER, 0x24FFA726)
                        State.LOADING -> Triple(0, 0, 0) // unreachable
                    }
                    background = UiTheme.roundedBg(c, bg, 12)
                    addView(UiTheme.tintedIcon(c, iconRes, tint, iconSz).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            UiTheme.dp(c, iconSz), UiTheme.dp(c, iconSz)
                        ).apply { gravity = Gravity.CENTER }
                    })
                }
            }
            addView(badgeView)
            addView(LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                addView(TextView(c).apply {
                    text = state.cardTitle
                    setTextColor(Color.WHITE)
                    textSize = if (compact) 14.5f else 15.5f
                    typeface = UiTheme.ROBOTO_BOLD
                })
                addView(TextView(c).apply {
                    text = state.cardBody
                    setTextColor(UiTheme.TEXT_MUTED)
                    textSize = if (compact) 12f else 13f
                    setPadding(0, UiTheme.dp(c, 3), 0, 0)
                    setLineSpacing(UiTheme.dp(c, 2).toFloat(), 1.05f)
                })
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
    }

    private fun bottomBar(c: Context, isLandscape: Boolean, compact: Boolean, state: State): LinearLayout {
        val small = compact || isLandscape
        return LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            val primary = UiTheme.primaryButton(
                c, state.buttonLabel, UiTheme.GRADIENT_BLUE, UiTheme.GRADIENT_PURPLE,
                textSp = if (small) 15f else 16f,
                minHeightDp = if (small) 48 else 54,
                padVDp = if (small) 11 else 14
            ).apply {
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = UiTheme.dp(c, if (isLandscape) 8 else if (compact) 8 else 10)
                }
                if (state == State.LOADING) visibility = View.INVISIBLE
            }
            addView(primary)
            if (state.showSkip) {
                addView(UiTheme.ghostButton(
                    c, "Skip",
                    textSp = if (small) 14f else 15f,
                    minHeightDp = if (small) 42 else 48,
                    padVDp = if (small) 9 else 12
                ).apply { layoutParams = LinearLayout.LayoutParams(-1, -2) })
            }
        }
    }
}
