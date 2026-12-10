package com.duja.uiboilerplate.feature.stream.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Compose streaming screen: portrait stacked, landscape top-centre bar.
 * Light-blue backdrop (no camera in preview).
 */
@Composable
fun StreamingScreen(
    s: StreamUiState,
    isLandscape: Boolean,
    onMenuClick: (() -> Unit)? = null,
    onClubClick: (() -> Unit)? = null,
    onScoreClick: (() -> Unit)? = null,
    onMatchClick: (() -> Unit)? = null,
    onStreamClick: (() -> Unit)? = null,
    onResolutionClick: (() -> Unit)? = null,
    onExitClick: (() -> Unit)? = null,
    onOverlayCentreClick: (() -> Unit)? = null,
) {
    Box(Modifier.fillMaxSize().background(Color(0xFFADD8E6))) {
        if (isLandscape) {
            Column(Modifier.fillMaxSize().padding(8.dp)) {
                Row(
                    Modifier.align(Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StreamingTopGrid(
                        s, onMenuClick, onClubClick, onScoreClick,
                        onMatchClick, onStreamClick, onResolutionClick
                    )
                    Spacer(Modifier.width(8.dp))
                    StreamingUiTheme.GoLiveCluster(s)
                }
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ExitChip(onExitClick)
                    Spacer(Modifier.width(8.dp))
                    StreamingBottomRow(s, true, onOverlayCentreClick)
                    Spacer(Modifier.weight(1f))
                    CreditBox(s)
                }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(12.dp)) {
                Box(Modifier.align(Alignment.End)) {
                    StreamingTopGrid(
                        s, onMenuClick, onClubClick, onScoreClick,
                        onMatchClick, onStreamClick, onResolutionClick
                    )
                }
                Spacer(Modifier.weight(1f))
                Row(
                    Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StreamingBottomRow(s, false, onOverlayCentreClick)
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Box(Modifier.align(Alignment.Bottom)) { ExitChip(onExitClick) }
                    Spacer(Modifier.weight(1f))
                    CreditBox(s)
                    Spacer(Modifier.width(8.dp))
                    StreamingUiTheme.GoLiveCluster(s)
                }
            }
        }
    }
}
