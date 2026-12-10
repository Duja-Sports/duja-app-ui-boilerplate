package com.duja.uiboilerplate.feature.account

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duja.uiboilerplate.core.ui.HeaderTitleCancel
import com.duja.uiboilerplate.core.ui.SheetDivider

object AccountSheet {
    enum class Variant { GUEST, SIGNEDIN }

    @Composable
    fun Content(variant: Variant = Variant.GUEST, onDismiss: () -> Unit = {}) {
        val signedIn = variant == Variant.SIGNEDIN
        Column {
            HeaderTitleCancel("My Account", onDismiss)
            Spacer(Modifier.height(8.dp))
            SheetDivider()
            Text("Review your profile and subscription credits", color = Color(0xAAFFFFFF), fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            LabelValue("Login Mode:", if (signedIn) "Google Sign-In" else "Guest Mode")
            LabelValue("Name:", if (signedIn) "Demo User" else "Guest")
            Spacer(Modifier.height(8.dp))
            Button(onClick = onDismiss) { Text("Close") }
        }
    }

    @Composable
    private fun LabelValue(label: String, value: String) {
        Row {
            Text(label, color = Color(0x77FFFFFF), fontSize = 13.sp, modifier = Modifier.weight(1f))
            Text(value, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
        }
    }

    @Composable
    fun DeletingContent() {
        Column {
            Text("Deleting account…", color = Color.White, fontSize = 14.sp)
        }
    }
}
