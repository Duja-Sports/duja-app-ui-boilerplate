package com.duja.uiboilerplate.app

import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.duja.uiboilerplate.core.ui.UiTheme
import com.duja.uiboilerplate.feature.auth.LoginScreen
import com.duja.uiboilerplate.feature.onboarding.OnboardingScreen
import com.duja.uiboilerplate.feature.onboarding.SystemCheckScreen
import com.duja.uiboilerplate.feature.stream.ui.StreamUiState
import com.duja.uiboilerplate.feature.stream.ui.StreamingDialogs
import com.duja.uiboilerplate.feature.stream.ui.StreamingScreenView

/**
 * Preview-only gallery host for the ALL-UI-FIRST phase (layout only, no logic).
 * Index lists every screen; hardware Back returns to the index.
 * Launch a route directly for screenshot checks:
 *   adb shell am start -n .../.app.UiGalleryActivity --es target login
 * Dialogs are hosted from the streaming preview (route "streaming") or their
 * own "dialog:*" routes once wired.
 */
class UiGalleryActivity : AppCompatActivity() {

    private var route: String = ROUTE_INDEX
    private var activeDialog: android.app.Dialog? = null
    /** Nav bar shows only for interactive browsing (no `--es target` launch). */
    private var navEnabled: Boolean = true

    // Auto-play (nav-bar Play/Pause): advance one entry every 1s, looping.
    private val navHandler = Handler(Looper.getMainLooper())
    private var autoPlay = false
    private var navPlayBtn: TextView? = null
    private val autoPlayRunnable = object : Runnable {
        override fun run() {
            if (!autoPlay || route == ROUTE_INDEX) return
            goTo((entryIndex() + 1) % entries.size)
            navHandler.postDelayed(this, 1000)
        }
    }

    private fun setAutoPlay(on: Boolean) {
        autoPlay = on
        navHandler.removeCallbacks(autoPlayRunnable)
        if (on) navHandler.postDelayed(autoPlayRunnable, 1000)
        navPlayBtn?.text = if (on) "Pause" else "Play"
    }

    private data class Entry(val route: String, val label: String)

    private val entries = listOf(
        Entry("onboarding_missing", "OnBoarding — missing perms"),
        Entry("onboarding_denied", "OnBoarding — permanently denied"),
        Entry("onboarding_splash", "OnBoarding — splash/welcome"),
        Entry("systemcheck_loading", "SystemCheck — loading"),
        Entry("systemcheck_nointernet", "SystemCheck — No Internet"),
        Entry("systemcheck_bluetooth", "SystemCheck — Bluetooth Off (+Skip)"),
        Entry("systemcheck_location", "SystemCheck — Location Off (+Skip)"),
        Entry("login", "Login"),
        Entry("streaming", "Streaming (dialog host)"),
        Entry("dialog_club", "Dialog — Club (initial)"),
        Entry("dialog_club_results", "Dialog — Club (DEMO results)"),
        Entry("dialog_club_geo", "Dialog — Club (geo-locked)"),
        Entry("dialog_match", "Dialog — Match"),
        Entry("dialog_score", "Dialog — Score source"),
        Entry("dialog_ble_scanning", "Dialog — BLE picker (scanning)"),
        Entry("dialog_ble_found", "Dialog — BLE picker (found)"),
        Entry("dialog_ble_empty", "Dialog — BLE picker (empty)"),
        Entry("dialog_stream_linked_guest", "Dialog — Stream URL · Linked (guest)"),
        Entry("dialog_stream_linked_signed", "Dialog — Stream URL · Linked (signed-in)"),
        Entry("dialog_stream_linked_nongoogle", "Dialog — Stream URL · Linked (non-Google)"),
        Entry("dialog_stream_ytrtmp", "Dialog — Stream URL · YouTube RTMP"),
        Entry("dialog_stream_custom", "Dialog — Stream URL · Custom RTMP"),
        Entry("dialog_resolution", "Dialog — Resolution"),
        Entry("dialog_speedtest", "Dialog — Speed Test (complete)"),
        Entry("dialog_account_guest", "Dialog — My Account (guest)"),
        Entry("dialog_account_signedin", "Dialog — My Account (signed-in)"),
        Entry("dialog_menu", "Dialog — Menu"),
        Entry("dialog_theme", "Dialog — Overlay Themes"),
        Entry("dialog_camsource", "Dialog — Camera source"),
        Entry("dialog_exit", "Dialog — Exit confirm"),
        Entry("dialog_verification", "Dialog — Verification"),
        Entry("dialog_schedule", "Dialog — Schedule progress (success)"),
        Entry("dialog_blocked", "Dialog — Live Streaming Blocked"),
        Entry("dialog_error", "Dialog — Scheduling Error")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intent?.getStringExtra("target")?.let { route = it }
        navEnabled = intent?.getStringExtra("target") == null
        // Screenshot helper: --es force landscape|portrait rotates the window
        // itself (emu rotate / user_rotation don't move this AVD reliably).
        when (intent?.getStringExtra("force")) {
            "landscape" -> requestedOrientation =
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
            "portrait" -> requestedOrientation =
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
        }
        // Back: screen/dialog -> index; at index -> default (exit activity).
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (route != ROUTE_INDEX) {
                    showRoute(ROUTE_INDEX)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
        setContentView(present())
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        setContentView(present())
    }

    override fun onDestroy() {
        navHandler.removeCallbacks(autoPlayRunnable)
        autoPlay = false
        super.onDestroy()
    }

    private fun isLandscape(): Boolean =
        resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    /** Content for the current route, with the browsing nav bar overlaid when enabled. */
    private fun present(): View {
        val content = buildCurrent()
        val known = entries.any { it.route == route }
        return if (navEnabled && route != ROUTE_INDEX && known) wrapNav(content) else content
    }

    private fun showRoute(r: String) {
        if (r == ROUTE_INDEX) setAutoPlay(false)
        activeDialog?.dismiss()
        activeDialog = null
        route = r
        setContentView(present())
    }

    private fun entryIndex(): Int {
        val i = entries.indexOfFirst { it.route == route }
        return if (i < 0) 0 else i
    }

    private fun goTo(i: Int) {
        val idx = i.coerceIn(entries.indices)
        showRoute(entries[idx].route)
    }

    /** Flip the real window orientation (screens rebuild portrait/landscape branch). */
    private fun toggleOrientation() {
        requestedOrientation = if (isLandscape()) {
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
        } else {
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
        }
    }

    /** Bottom browsing bar (50% transparent): label + << < Index > >> Play/Pause Rotate. */
    private fun wrapNav(content: View): View {
        val idx = entryIndex()
        val last = entries.lastIndex
        fun navBtn(text: String, desc: String, enabled: Boolean = true, onClick: () -> Unit): TextView =
            TextView(this).apply {
                this.text = text
                contentDescription = desc
                setTextColor(Color.WHITE)
                textSize = 12f
                typeface = UiTheme.ROBOTO_BOLD
                gravity = Gravity.CENTER
                background = UiTheme.roundedBg(this@UiGalleryActivity, 0x40FFFFFF, 8)
                setPadding(0, UiTheme.dp(this@UiGalleryActivity, 6), 0, UiTheme.dp(this@UiGalleryActivity, 6))
                alpha = if (enabled) 1f else 0.35f
                isClickable = true
                isFocusable = true
                setOnClickListener { if (enabled) onClick() }
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply {
                    marginStart = UiTheme.dp(this@UiGalleryActivity, 2)
                    marginEnd = UiTheme.dp(this@UiGalleryActivity, 2)
                }
            }
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0x80101025.toInt()) // 50% transparent sheet colour
            setPadding(
                UiTheme.dp(this@UiGalleryActivity, 6), UiTheme.dp(this@UiGalleryActivity, 3),
                UiTheme.dp(this@UiGalleryActivity, 6), UiTheme.dp(this@UiGalleryActivity, 4)
            )
            addView(TextView(this@UiGalleryActivity).apply {
                text = "${idx + 1} / ${entries.size} · ${entries[idx].label}"
                setTextColor(0xAAFFFFFF.toInt())
                textSize = 10f
                gravity = Gravity.CENTER_HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = UiTheme.dp(this@UiGalleryActivity, 2)
                }
            })
            addView(LinearLayout(this@UiGalleryActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(navBtn("<<", "First", idx > 0) { goTo(0) })
                addView(navBtn("<", "Prev", idx > 0) { goTo(idx - 1) })
                addView(navBtn("Index", "Index") { showRoute(ROUTE_INDEX) })
                addView(navBtn(">", "Next", idx < last) { goTo(idx + 1) })
                addView(navBtn(">>", "Last", idx < last) { goTo(last) })
                addView(navBtn(if (autoPlay) "Pause" else "Play", "Auto-play: switch entry every 1 second") {
                    setAutoPlay(!autoPlay)
                }.also { navPlayBtn = it })
                addView(navBtn("Rotate", "Rotate") { toggleOrientation() })
            })
        }
        return FrameLayout(this).apply {
            addView(content, FrameLayout.LayoutParams(-1, -1))
            addView(bar, FrameLayout.LayoutParams(-1, -2).apply { gravity = Gravity.BOTTOM })
        }
    }

    private fun buildCurrent(): View {
        val land = isLandscape()
        if (route.startsWith("dialog_")) {
            val backdrop = streamingView(land)
            // (Re)show after rotation settles: on relaunch the dialog may first
            // size with stale portrait metrics; config-change rebuild dismisses
            // that one and shows a correctly-sized dialog for the new config.
            // Delayed post lets rotation metrics settle before sizing.
            backdrop.postDelayed({
                activeDialog?.dismiss()
                activeDialog = showDialogRoute(route)
            }, 350)
            return backdrop
        }
        return when (route) {
            "onboarding_missing" -> OnboardingScreen.build(this, land, OnboardingScreen.Variant.MISSING)
            "onboarding_denied" -> OnboardingScreen.build(this, land, OnboardingScreen.Variant.DENIED)
            "onboarding_splash" -> OnboardingScreen.build(this, land, OnboardingScreen.Variant.SPLASH)
            "systemcheck_loading" -> SystemCheckScreen.build(this, land, SystemCheckScreen.State.LOADING)
            "systemcheck_nointernet" -> SystemCheckScreen.build(this, land, SystemCheckScreen.State.NO_INTERNET)
            "systemcheck_bluetooth" -> SystemCheckScreen.build(this, land, SystemCheckScreen.State.BLUETOOTH_OFF)
            "systemcheck_location" -> SystemCheckScreen.build(this, land, SystemCheckScreen.State.LOCATION_OFF)
            "login" -> LoginScreen.build(this, land)
            "streaming" -> streamingView(land)
            else -> indexView()
        }
    }

    /** Streaming preview with every button wired to its dialog (shared with preview activity callbacks). */
    private fun streamingView(land: Boolean): View {
        val toggleOrientation: () -> Unit = {
            requestedOrientation = if (!land) {
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
            } else {
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
            }
        }
        return StreamingScreenView.build(
            this, StreamUiState.demo(), land,
            onMenuClick = { StreamingDialogs.showMenu(this, isPortrait = !land, toggleOrientation) },
            onClubClick = { StreamingDialogs.showClub(this) },
            onScoreClick = { StreamingDialogs.showScore(this) },
            onMatchClick = { StreamingDialogs.showMatch(this) },
            onStreamClick = { StreamingDialogs.showStream(this) },
            onResolutionClick = { StreamingDialogs.showResolution(this) },
            onExitClick = { StreamingDialogs.showExitConfirm(this) },
            onOverlayCentreClick = { StreamingDialogs.showThemePicker(this) }
        )
    }

    private fun showDialogRoute(r: String): android.app.Dialog? = when (r) {
            "dialog_club" -> com.duja.uiboilerplate.feature.playcricket.ClubPickerSheet.show(
                this, com.duja.uiboilerplate.feature.playcricket.ClubPickerSheet.State.INITIAL, "Demo Cricket Club")
            "dialog_club_results" -> com.duja.uiboilerplate.feature.playcricket.ClubPickerSheet.show(
                this, com.duja.uiboilerplate.feature.playcricket.ClubPickerSheet.State.RESULTS_DEMO, "Demo Cricket Club")
            "dialog_club_geo" -> com.duja.uiboilerplate.feature.playcricket.ClubPickerSheet.show(
                this, com.duja.uiboilerplate.feature.playcricket.ClubPickerSheet.State.GEO_LOCKED, null)
            "dialog_match" -> StreamingDialogs.showMatch(this)
            "dialog_score" -> StreamingDialogs.showScore(this)
            "dialog_ble_scanning" -> com.duja.uiboilerplate.feature.ble.BlePickerSheet.show(
                this, com.duja.uiboilerplate.feature.ble.BlePickerSheet.State.SCANNING)
            "dialog_ble_found" -> com.duja.uiboilerplate.feature.ble.BlePickerSheet.show(
                this, com.duja.uiboilerplate.feature.ble.BlePickerSheet.State.FOUND)
            "dialog_ble_empty" -> com.duja.uiboilerplate.feature.ble.BlePickerSheet.show(
                this, com.duja.uiboilerplate.feature.ble.BlePickerSheet.State.EMPTY)
            "dialog_stream_linked_guest" -> com.duja.uiboilerplate.feature.youtube.StreamUrlSheet.show(
                this, com.duja.uiboilerplate.feature.youtube.StreamUrlSheet.Mode.LINKED,
                com.duja.uiboilerplate.feature.youtube.LinkedPanel.LinkedState.GUEST)
            "dialog_stream_linked_signed" -> com.duja.uiboilerplate.feature.youtube.StreamUrlSheet.show(
                this, com.duja.uiboilerplate.feature.youtube.StreamUrlSheet.Mode.LINKED,
                com.duja.uiboilerplate.feature.youtube.LinkedPanel.LinkedState.SIGNEDIN)
            "dialog_stream_linked_nongoogle" -> com.duja.uiboilerplate.feature.youtube.StreamUrlSheet.show(
                this, com.duja.uiboilerplate.feature.youtube.StreamUrlSheet.Mode.LINKED,
                com.duja.uiboilerplate.feature.youtube.LinkedPanel.LinkedState.NONGOOGLE)
            "dialog_stream_ytrtmp" -> StreamingDialogs.showStream(this)
            "dialog_stream_custom" -> com.duja.uiboilerplate.feature.youtube.StreamUrlSheet.show(
                this, com.duja.uiboilerplate.feature.youtube.StreamUrlSheet.Mode.CUSTOM)
            "dialog_resolution" -> StreamingDialogs.showResolution(this)
            "dialog_speedtest" -> com.duja.uiboilerplate.feature.resolution.SpeedTestSheet.show(
                this, com.duja.uiboilerplate.feature.resolution.SpeedTestSheet.State.COMPLETE)
            "dialog_account_guest" -> com.duja.uiboilerplate.feature.account.AccountSheet.show(
                this, com.duja.uiboilerplate.feature.account.AccountSheet.Variant.GUEST)
            "dialog_account_signedin" -> com.duja.uiboilerplate.feature.account.AccountSheet.show(
                this, com.duja.uiboilerplate.feature.account.AccountSheet.Variant.SIGNEDIN)
            "dialog_menu" -> StreamingDialogs.showMenu(this, isPortrait = !isLandscape()) { }
            "dialog_theme" -> StreamingDialogs.showThemePicker(this)
            "dialog_camsource" -> StreamingDialogs.showCameraSource(this)
            "dialog_exit" -> StreamingDialogs.showExitConfirm(this)
            "dialog_verification" -> com.duja.uiboilerplate.feature.playcricket.VerificationSheet.show(this)
            "dialog_schedule" -> com.duja.uiboilerplate.feature.youtube.ScheduleProgressSheet.show(
                this, com.duja.uiboilerplate.feature.youtube.ScheduleProgressSheet.State.SUCCESS)
            "dialog_blocked" -> com.duja.uiboilerplate.feature.youtube.ScheduleProgressSheet.showBlocked(this)
            "dialog_error" -> com.duja.uiboilerplate.feature.youtube.ScheduleProgressSheet.showError(this)
            else -> null
        }

    private fun indexView(): View {
        val dp = { v: Int -> (v * resources.displayMetrics.density).toInt() }
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            addView(TextView(this@UiGalleryActivity).apply {
                text = "Duja UI Gallery — layout only, no logic"
                setTextColor(0xFFFFFFFF.toInt())
                textSize = 18f
                typeface = com.duja.uiboilerplate.core.ui.UiTheme.ROBOTO_BOLD
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(0, 0, 0, dp(16))
            })
            // Rotate the whole gallery (every screen has portrait + landscape branches)
            addView(TextView(this@UiGalleryActivity).apply {
                text = "⟳  Rotate screen (portrait / landscape)"
                setTextColor(0xFFFFFFFF.toInt())
                textSize = 14f
                typeface = UiTheme.ROBOTO_BOLD
                gravity = Gravity.CENTER
                setPadding(dp(16), dp(12), dp(16), dp(12))
                background = UiTheme.roundedBg(this@UiGalleryActivity, 0xFF4F6BFF.toInt(), 10)
                isClickable = true
                isFocusable = true
                setOnClickListener { toggleOrientation() }
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
            })
            entries.forEach { e ->
                addView(TextView(this@UiGalleryActivity).apply {
                    text = e.label
                    setTextColor(0xFFFFFFFF.toInt())
                    textSize = 15f
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(16), dp(14), dp(16), dp(14))
                    background = com.duja.uiboilerplate.core.ui.UiTheme.roundedBg(
                        this@UiGalleryActivity, 0x22FFFFFF, 10
                    )
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        showRoute(e.route)
                    }
                }.apply {
                    layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
                })
            }
        }
        return ScrollView(this).apply {
            setBackgroundColor(0xFF000000.toInt())
            addView(col, ViewGroup.LayoutParams(-1, -2))
        }
    }

    companion object {
        const val ROUTE_INDEX = "index"
    }
}
