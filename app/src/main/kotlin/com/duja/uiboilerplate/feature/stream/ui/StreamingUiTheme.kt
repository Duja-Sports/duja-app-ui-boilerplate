package com.duja.uiboilerplate.feature.stream.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Compose streaming theme kit — same colors as old StreamingUiTheme. */
object StreamingUiTheme {
    val GREEN_SET = Color(0xFF00E114)
    val RED_UNSET = Color(0xFFE53935)
    val GREEN_MIC_AF = Color(0xCC00FF00)
    val GOLD_BUY = Color(0xFFB8860B)
    val HALF_CLEAR_BLACK = Color(0x80000000)

    @Composable
    fun GridPill(text: String, ready: Boolean, onClick: (() -> Unit)? = null) {
        val fill = if (ready) GREEN_SET else RED_UNSET
        val fg = if (ready) Color.Black else Color.White
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(fill)
                .clickable(enabled = onClick != null, onClick = { onClick?.invoke() })
                .padding(horizontal = 6.dp, vertical = 10.dp)
                .width(90.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text, color = fg, fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
        }
    }

    @Composable
    fun MenuPill(onClick: (() -> Unit)? = null) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .clickable(enabled = onClick != null, onClick = { onClick?.invoke() })
                .padding(horizontal = 6.dp, vertical = 10.dp)
                .width(90.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Menu ▼", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }

    @Composable
    fun Chip(text: String, fill: Color, fg: Color) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(fill)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text, color = fg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }

    @Composable
    fun GoLiveCluster(s: StreamUiState) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .width(120.dp)
                    .height(72.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (s.isLive) "■\nSTOP" else "▶\nGO LIVE",
                    color = Color.Black, fontSize = 22.sp,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun StreamingTopGrid(
    s: StreamUiState,
    onMenuClick: (() -> Unit)? = null,
    onClubClick: (() -> Unit)? = null,
    onScoreClick: (() -> Unit)? = null,
    onMatchClick: (() -> Unit)? = null,
    onStreamClick: (() -> Unit)? = null,
    onResolutionClick: (() -> Unit)? = null,
) {
    Column {
        Row {
            StreamingUiTheme.GridPill(s.clubLabel, s.clubReady, onClubClick)
            Spacer(Modifier.width(6.dp))
            StreamingUiTheme.GridPill(s.scoreLabel, s.scoreReady, onScoreClick)
            Spacer(Modifier.width(6.dp))
            StreamingUiTheme.MenuPill(onMenuClick)
        }
        Spacer(Modifier.height(8.dp))
        Row {
            StreamingUiTheme.GridPill(s.matchLabel, s.matchReady, onMatchClick)
            Spacer(Modifier.width(6.dp))
            StreamingUiTheme.GridPill(s.streamLabel, s.streamReady, onStreamClick)
            Spacer(Modifier.width(6.dp))
            StreamingUiTheme.GridPill(s.resolutionLabel, true, onResolutionClick)
        }
    }
}

@Composable
fun StreamingBottomRow(
    s: StreamUiState,
    isLandscape: Boolean = false,
    onOverlayCentreClick: (() -> Unit)? = null,
) {
    val pill = @Composable {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x80000000))
                .clickable(enabled = onOverlayCentreClick != null, onClick = { onOverlayCentreClick?.invoke() })
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("◀", color = Color.White, fontSize = 14.sp)
            Spacer(Modifier.width(7.dp))
            Text("Overlay", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(7.dp))
            Text("▶", color = Color.White, fontSize = 14.sp)
        }
    }
    if (isLandscape) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            pill()
            Spacer(Modifier.width(4.dp))
            StreamingUiTheme.Chip(s.micLabel, StreamingUiTheme.GREEN_MIC_AF, Color.Black)
            Spacer(Modifier.width(4.dp))
            StreamingUiTheme.Chip(s.focusLabel, StreamingUiTheme.GREEN_MIC_AF, Color.Black)
        }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StreamingUiTheme.Chip(s.focusLabel, StreamingUiTheme.GREEN_MIC_AF, Color.Black)
            Spacer(Modifier.width(4.dp))
            StreamingUiTheme.Chip(s.micLabel, StreamingUiTheme.GREEN_MIC_AF, Color.Black)
            Spacer(Modifier.width(4.dp))
            pill()
        }
    }
}

@Composable
fun CreditBox(s: StreamUiState) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0x80000000))
            .padding(6.dp)
    ) {
        Text("Match Credit : ${s.credits}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(StreamingUiTheme.GOLD_BUY)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Buy Credit", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ExitChip(onClick: (() -> Unit)? = null) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x80000000))
            .clickable(enabled = onClick != null, onClick = { onClick?.invoke() })
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("Exit", color = Color.White, fontSize = 13.sp)
    }
}
