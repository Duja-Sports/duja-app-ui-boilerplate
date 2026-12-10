package com.duja.uiboilerplate.feature.stream.ui

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

/**
 * Preview-only host (no camera, no scorebug) to screenshot-compare
 * the new Kotlin inline UI against the current XML streaming screen.
 * Exported so it can be launched on the Medium_Phone emulator via adb.
 *
 * Rotation mirrors the old app (StreamingFragment.toggleOrientationMode):
 *  - Menu pill tap  -> requestedOrientation (USER_LANDSCAPE / USER_PORTRAIT),
 *    the window really rotates, onConfigurationChanged rebuilds the other branch.
 *  - Physical turn  -> onConfigurationChanged rebuilds from the DEVICE
 *    orientation (no sticky override — earlier bug: forceLandscape survived
 *    rotation and kept rendering the portrait branch sideways).
 */
class StreamingUiPreviewActivity : AppCompatActivity() {

    /** Branch currently on screen; always synced from the real device config. */
    private var shownLandscape: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideSystemBars()
        shownLandscape =
            resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        setContentView(buildRoot())
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    @Suppress("DEPRECATION")
    private fun hideSystemBars() {
        window?.decorView?.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Real device rotation wins — rebuild from the new config, no override.
        shownLandscape = newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE
        setContentView(buildRoot())
    }

    private fun buildRoot(): FrameLayout {
        return FrameLayout(this).apply {
            setBackgroundColor(0xFFADD8E6.toInt())
            // Buttons open their dialogs (ALL-UI-FIRST phase): taps show sheets
            // only — no state/network/camera logic. Menu opens the Menu sheet;
            // its Switch row still toggles the real orientation after confirm.
            addView(
                StreamingScreenView.build(
                    this@StreamingUiPreviewActivity,
                    StreamUiState.demo(),
                    shownLandscape,
                    onMenuClick = {
                        StreamingDialogs.showMenu(
                            this@StreamingUiPreviewActivity,
                            isPortrait = !shownLandscape
                        ) {
                            val targetLandscape = !shownLandscape
                            requestedOrientation = if (targetLandscape) {
                                ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
                            } else {
                                ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
                            }
                            // onConfigurationChanged will fire and rebuild the matching branch.
                        }
                    },
                    onClubClick = { StreamingDialogs.showClub(this@StreamingUiPreviewActivity) },
                    onScoreClick = { StreamingDialogs.showScore(this@StreamingUiPreviewActivity) },
                    onMatchClick = { StreamingDialogs.showMatch(this@StreamingUiPreviewActivity) },
                    onStreamClick = { StreamingDialogs.showStream(this@StreamingUiPreviewActivity) },
                    onResolutionClick = { StreamingDialogs.showResolution(this@StreamingUiPreviewActivity) },
                    onExitClick = { StreamingDialogs.showExitConfirm(this@StreamingUiPreviewActivity) },
                    onOverlayCentreClick = { StreamingDialogs.showThemePicker(this@StreamingUiPreviewActivity) }
                ),
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
                )
            )
        }
    }
}
