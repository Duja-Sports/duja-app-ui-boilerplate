package com.duja.uiboilerplate.feature.youtube

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duja.uiboilerplate.core.ui.HeaderTitleCancel
import com.duja.uiboilerplate.core.ui.SheetDivider
import com.duja.uiboilerplate.core.ui.UiTheme

object LinkedPanel {
    enum class LinkedState { GUEST, SIGNEDIN, NONGOOGLE }

    @Composable
    fun Content(state: LinkedState, onSchedule: () -> Unit = {}) {
        Column {
            when (state) {
                LinkedState.GUEST -> {
                    Text("Sign in with Google to automatically create YouTube broadcasts, generate stream keys, and link them to your selected match.", color = Color(0xAAFFFFFF), fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {}) { Text("Sign in with Google") }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {}) { Text("Open YouTube Studio") }
                }
                LinkedState.NONGOOGLE -> {
                    Text("⚠ Linked YouTube is only available for Google sign-in.", color = UiTheme.COrange, fontSize = 13.sp)
                }
                LinkedState.SIGNEDIN -> {
                    Text("Connecting to YouTube Data API and managing your live broadcast", color = Color(0xAAFFFFFF), fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onSchedule) { Text("📡  Schedule Stream") }
                }
            }
        }
    }
}

object YtRtmpPanel {
    @Composable
    fun Content() {
        Column {
            Text("Stream URL", color = Color.White, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text("rtmp://a.youtube.com/live2", color = Color(0xAAFFFFFF), fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Text("Stream Key", color = Color.White, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text("••••••••", color = Color(0xAAFFFFFF), fontSize = 13.sp)
        }
    }
}

object CustomPanel {
    @Composable
    fun Content() {
        var url by remember { mutableStateOf("") }
        var key by remember { mutableStateOf("") }
        Column {
            OutlinedTextField(url, { url = it }, label = { Text("RTMP URL") })
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(key, { key = it }, label = { Text("Stream Key") })
        }
    }
}

object StreamUrlFields {
    @Composable
    fun Content() {
        YtRtmpPanel.Content()
    }
}

object StreamUrlSheet {
    enum class Mode { LINKED, YT_RTMP, CUSTOM }

    @Composable
    fun Content(
        mode: Mode = Mode.YT_RTMP,
        linkedState: LinkedPanel.LinkedState = LinkedPanel.LinkedState.GUEST,
        onDismiss: () -> Unit = {},
    ) {
        var current by remember { mutableStateOf(mode) }
        Column {
            HeaderTitleCancel("Stream URL", onDismiss)
            Spacer(Modifier.height(8.dp))
            SheetDivider()
            Column {
                Mode.entries.forEach { m ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = current == m, onClick = { current = m })
                        Text(m.name, color = Color.White, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            when (current) {
                Mode.LINKED -> LinkedPanel.Content(linkedState)
                Mode.YT_RTMP -> YtRtmpPanel.Content()
                Mode.CUSTOM -> CustomPanel.Content()
            }
        }
    }
}

@Composable
fun StreamUrlContent(mode: StreamUrlSheet.Mode, linked: LinkedPanel.LinkedState) {
    StreamUrlSheet.Content(mode, linked)
}

object ScheduleProgressSheet {
    enum class State { IN_PROGRESS, SUCCESS, ERROR }

    @Composable
    fun Content(state: State = State.SUCCESS, onDismiss: () -> Unit = {}) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            HeaderTitleCancel("Schedule", onDismiss)
            Spacer(Modifier.height(8.dp))
            SheetDivider()
            when (state) {
                State.IN_PROGRESS -> Text("Please Wait...", color = Color.White)
                State.SUCCESS -> {
                    Text("✓ Scheduled", color = UiTheme.CGreen, fontSize = 16.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Powered by Cloudflare", color = Color(0xAAFFFFFF), fontSize = 12.sp)
                }
                State.ERROR -> Text("Scheduling Error", color = UiTheme.CRed, fontSize = 16.sp)
            }
        }
    }

    @Composable
    fun Blocked(accountLabel: String? = null, onDismiss: () -> Unit = {}) {
        Column {
            HeaderTitleCancel("Live Streaming Blocked", onDismiss)
            Spacer(Modifier.height(8.dp))
            Text(
                "Club/Match selection is currently available only in the UK.",
                color = Color.White, fontSize = 13.sp
            )
        }
    }

    @Composable
    fun Error(message: String = "Failed to schedule stream. Please try again.", onDismiss: () -> Unit = {}) {
        Column {
            HeaderTitleCancel("Scheduling Error", onDismiss)
            Spacer(Modifier.height(8.dp))
            Text(message, color = Color.White, fontSize = 13.sp)
        }
    }
}
