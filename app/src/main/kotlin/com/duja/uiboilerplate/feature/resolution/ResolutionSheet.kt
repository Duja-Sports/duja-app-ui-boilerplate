package com.duja.uiboilerplate.feature.resolution

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duja.uiboilerplate.core.ui.HeaderTitleCancel
import com.duja.uiboilerplate.core.ui.SheetDivider
import com.duja.uiboilerplate.core.ui.SpeedGauge
import com.duja.uiboilerplate.core.ui.UiTheme

object ResolutionSheet {
    @Composable
    fun Content(selected: Int = 0, gaugeValue: Float = 0f, onDismiss: () -> Unit = {}) {
        var sel by remember { mutableIntStateOf(selected) }
        val options = listOf("Auto (Best) ▼", "1080p", "720p", "480p")
        Column {
            HeaderTitleCancel("Resolution", onDismiss)
            Spacer(Modifier.height(8.dp))
            SheetDivider()
            options.forEachIndexed { idx, label ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = sel == idx, onClick = { sel = idx })
                    Text(label, color = Color.White, fontSize = 14.sp)
                }
            }
            SpeedGauge(gaugeValue)
        }
    }
}

@Composable
fun ResolutionContent() {
    ResolutionSheet.Content()
}

object SpeedTestSheet {
    enum class State { RUNNING, COMPLETE }

    @Composable
    fun Content(state: State = State.COMPLETE, onDismiss: () -> Unit = {}) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            HeaderTitleCancel("Speed Test", onDismiss)
            Spacer(Modifier.height(8.dp))
            SheetDivider()
            if (state == State.RUNNING) {
                CircularProgressIndicator()
                Spacer(Modifier.height(8.dp))
                Text("Mbps  ↑ Upload", color = Color.White)
            } else {
                SpeedGauge(22f)
                Spacer(Modifier.height(8.dp))
                Text("44.1 Mbps — Excellent for Full HD", color = UiTheme.CGreen, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Button(onClick = {}) { Text("↻ Retest") }
            }
        }
    }
}
