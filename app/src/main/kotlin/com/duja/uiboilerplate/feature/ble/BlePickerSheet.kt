package com.duja.uiboilerplate.feature.ble

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duja.uiboilerplate.core.ui.HeaderTitleCancel
import com.duja.uiboilerplate.core.ui.SheetDivider
import com.duja.uiboilerplate.core.ui.SheetListRow

object BlePickerSheet {
    enum class State { SCANNING, FOUND, EMPTY }

    @Composable
    fun Content(state: State = State.FOUND, onDismiss: () -> Unit = {}) {
        Column {
            HeaderTitleCancel("Select Scoreboard", onDismiss)
            Spacer(Modifier.height(8.dp))
            SheetDivider()
            when (state) {
                State.SCANNING -> {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(8.dp))
                        Text("Scanning for BLE devices...", color = Color.White, fontSize = 13.sp)
                    }
                }
                State.EMPTY -> Text("No BLE devices found", color = Color.White, fontSize = 13.sp)
                State.FOUND -> {
                    Text("Tap a device to connect to scoreboard", color = Color(0xAAFFFFFF), fontSize = 12.sp)
                    SheetListRow("Duja Scoreboard 01", onClick = {})
                    SheetListRow("Duja Dongle A4:CF", onClick = {})
                }
            }
        }
    }
}

object ScoreSourceSheet {
    enum class Option(val title: String, val desc: String) {
        NONE("No Score", "Stream without overlays"),
        WEB("Web Score", "Link via Play-Cricket web"),
        BLE("Bluetooth", "Duja Bluetooth scoreboards"),
    }

    @Composable
    fun Content(selected: Option = Option.NONE, onPick: (Option) -> Unit = {}) {
        Column {
            Text("Score source", color = Color.White, fontSize = 15.sp)
            Spacer(Modifier.height(12.dp))
            Option.entries.forEach { o ->
                SheetListRow(
                    (if (o == selected) "✓ " else "   ") + o.title + " — " + o.desc,
                    onClick = { onPick(o) }
                )
            }
        }
    }
}

@Composable
fun ScoreSourceContent() {
    ScoreSourceSheet.Content()
}
