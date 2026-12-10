package com.duja.uiboilerplate.feature.stream.ui

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration
import com.duja.uiboilerplate.core.ui.UiTheme
import com.duja.uiboilerplate.feature.playcricket.ClubPickerContent
import com.duja.uiboilerplate.feature.playcricket.ClubPickerSheet
import com.duja.uiboilerplate.feature.playcricket.MatchPickerContent
import com.duja.uiboilerplate.feature.resolution.ResolutionContent
import com.duja.uiboilerplate.feature.youtube.StreamUrlContent
import com.duja.uiboilerplate.feature.youtube.StreamUrlSheet
import com.duja.uiboilerplate.feature.youtube.LinkedPanel
import com.duja.uiboilerplate.core.ui.SheetDialog

/** Compose preview host — all buttons open sheets, Menu toggles orientation. */
class StreamingUiPreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UiTheme.DujaTheme {
                Surface(Modifier.fillMaxSize()) {
                    val land = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
                    var dialog: String? by remember { mutableStateOf<String?>(null) }
                    StreamingScreen(
                        StreamUiState.demo(), land,
                        onMenuClick = { dialog = "menu" },
                        onClubClick = { dialog = "club" },
                        onScoreClick = { dialog = "score" },
                        onMatchClick = { dialog = "match" },
                        onStreamClick = { dialog = "stream" },
                        onResolutionClick = { dialog = "resolution" },
                        onExitClick = { dialog = "exit" },
                        onOverlayCentreClick = { dialog = "theme" },
                    )
                    when (dialog) {
                        "menu" -> StreamingDialogs.Menu(land, onDismiss = { dialog = null },
                            onToggleOrientation = {
                                requestedOrientation = if (land)
                                    ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
                                else ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
                                dialog = null
                            })
                        "club" -> SheetDialog({ dialog = null }) {
                            ClubPickerContent(ClubPickerSheet.State.INITIAL, "Demo Cricket Club")
                        }
                        "match" -> SheetDialog({ dialog = null }) { MatchPickerContent() }
                        "stream" -> SheetDialog({ dialog = null }) {
                            StreamUrlContent(StreamUrlSheet.Mode.YT_RTMP, LinkedPanel.LinkedState.GUEST)
                        }
                        "resolution" -> SheetDialog({ dialog = null }) { ResolutionContent() }
                        "theme" -> StreamingDialogs.ThemePicker(onDismiss = { dialog = null })
                        "exit" -> StreamingDialogs.ExitConfirm(onDismiss = { dialog = null })
                        "score" -> SheetDialog({ dialog = null }) {
                            com.duja.uiboilerplate.feature.ble.ScoreSourceContent()
                        }
                    }
                }
            }
        }
    }
}
