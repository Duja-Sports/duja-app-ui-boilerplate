package com.duja.uiboilerplate.feature.playcricket

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duja.uiboilerplate.core.ui.GreenBanner
import com.duja.uiboilerplate.core.ui.HeaderTitleCancel
import com.duja.uiboilerplate.core.ui.SheetDivider
import com.duja.uiboilerplate.core.ui.SheetListRow

object ClubPickerSheet {
    enum class State { INITIAL, RESULTS_DEMO, GEO_LOCKED }

    @Composable
    fun Content(state: State = State.INITIAL, currentClub: String? = "Demo Cricket Club", onDismiss: () -> Unit = {}) {
        if (state == State.GEO_LOCKED) {
            GeoLockedContent()
            return
        }
        var query by remember { mutableStateOf("") }
        Column {
            HeaderTitleCancel("Select Club", onDismiss)
            Spacer(Modifier.height(8.dp))
            SheetDivider()
            if (currentClub != null) {
                GreenBanner("✓ Current: $currentClub")
                Spacer(Modifier.height(8.dp))
            }
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                label = { Text("Type 3+ characters and tap Search") },
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = {}) { Text("SEARCH") }
            Spacer(Modifier.height(8.dp))
            if (state == State.RESULTS_DEMO) {
                Text("RESULTS — 1 FOUND", color = Color.White, fontSize = 13.sp)
                SheetListRow("Demo Cricket Club", onClick = {})
            } else {
                Text("Search for a club using\nthe keyboard on the left", color = Color(0xAAFFFFFF), fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun ClubPickerContent(state: ClubPickerSheet.State, club: String?) {
    ClubPickerSheet.Content(state, club)
}

@Composable
private fun GeoLockedContent() {
    Column {
        Text("Club/Match selection is currently available only in the UK.", color = Color.White, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            "If you need support for your scoring platform, please contact live@dujasports.uk. You can still stream without a match using 'No Score'.",
            color = Color(0xAAFFFFFF), fontSize = 13.sp
        )
    }
}

object MatchPickerSheet {
    enum class Content { LIST, LOADING, EMPTY }

    @Composable
    fun Content(state: Content = Content.LIST, onDismiss: () -> Unit = {}) {
        Column {
            HeaderTitleCancel("Select Match", onDismiss)
            Spacer(Modifier.height(8.dp))
            SheetDivider()
            when (state) {
                Content.LOADING -> Text("  Connecting... …", color = Color.White)
                Content.EMPTY -> Text("No matches found", color = Color.White)
                Content.LIST -> {
                    SheetListRow("Demo League\nDemo Match", onClick = {})
                }
            }
        }
    }
}

@Composable
fun MatchPickerContent() {
    MatchPickerSheet.Content()
}

object VerificationSheet {
    @Composable
    fun Content(onDismiss: () -> Unit = {}) {
        Column {
            HeaderTitleCancel("Verification", onDismiss)
            Spacer(Modifier.height(8.dp))
            SheetDivider()
            var code by remember { mutableStateOf("") }
            OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Enter code") })
            Spacer(Modifier.height(8.dp))
            Button(onClick = onDismiss) { Text("SAVE") }
        }
    }

    @Composable
    fun Timeout(onTryAgain: () -> Unit = {}, onDismiss: () -> Unit = {}) {
        Column {
            Text("Please Wait...", color = Color.White, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            Button(onClick = { onDismiss(); onTryAgain() }) { Text("Try Again") }
        }
    }
}
