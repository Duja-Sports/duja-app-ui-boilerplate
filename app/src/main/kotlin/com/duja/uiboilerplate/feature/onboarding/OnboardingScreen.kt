package com.duja.uiboilerplate.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duja.uiboilerplate.core.ui.EntryCard
import com.duja.uiboilerplate.core.ui.EntryScaffold
import com.duja.uiboilerplate.core.ui.UiTheme

object OnboardingScreen {
    enum class Variant { SPLASH, MISSING, DENIED }

    @Composable
    fun Content(variant: Variant = Variant.MISSING, isLandscape: Boolean = false, compact: Boolean = false) {
        val title = if (variant == Variant.SPLASH) "Welcome to Duja Sports Cricket" else "Permissions Required"
        val desc = when (variant) {
            Variant.SPLASH -> "Let's get you set up"
            Variant.DENIED -> "Enable denied permissions in App Settings."
            else -> "Needed to stream video, audio, and scoreboards."
        }
        EntryScaffold(
            title, desc, isLandscape = isLandscape, compact = compact,
            brandEmphasis = variant == Variant.SPLASH, pinBottom = isLandscape,
            topContent = {
                if (variant != Variant.SPLASH) PermissionCard(variant == Variant.DENIED)
            },
            bottomContent = {
                Column {
                    UiTheme.PrimaryButton(
                        if (variant == Variant.DENIED) "Open App Settings" else "Allow Permissions",
                        onClick = {}, Modifier.fillMaxWidth()
                    )
                    if (variant == Variant.SPLASH) Spacer(Modifier.height(0.dp))
                }
            }
        )
    }

    @Composable
    private fun PermissionCard(denied: Boolean) {
        val rows = listOf(
            Triple("Camera", "Live match video", UiTheme.CTextSecondary),
            Triple("Microphone", "Match & commentary audio", UiTheme.CTextSecondary),
            Triple("Nearby Devices", "Duja Bluetooth scoreboards", UiTheme.CTextSecondary),
        )
        EntryCard {
            Column {
                rows.forEachIndexed { idx, (t, s, _) ->
                    if (idx > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x14FFFFFF)))
                    Row(
                        Modifier.padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
                                .background(Color(0x246ACDFF)),
                            contentAlignment = Alignment.Center
                        ) { Text("◉", color = Color(0xFF6ACDFF), fontSize = 16.sp) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(t, color = Color.White, fontSize = 14.sp)
                            Text(s, color = UiTheme.CTextSecondary, fontSize = 12.sp)
                        }
                        UiTheme.StatusChip(
                            if (denied) "Denied" else "Required",
                            if (denied) Color(0x24F44336) else Color(0x246ACDFF),
                            if (denied) Color(0xFFFF8A80) else Color(0xFF6ACDFF)
                        )
                    }
                }
            }
        }
    }
}

object SystemCheckScreen {
    enum class State(val cardTitle: String, val cardBody: String, val buttonLabel: String, val showSkip: Boolean) {
        LOADING("System Check", "Verifying network and Bluetooth.", "Fix Issue", false),
        NO_INTERNET("No Internet", "Check Wi-Fi or mobile data and try again.", "Network Settings", false),
        BLUETOOTH_OFF("Bluetooth Off", "Required for Duja Scoreboards & Dongle overlays.", "Bluetooth Settings", true),
        LOCATION_OFF("Location Off", "Needed for Bluetooth scoreboards on this Android version.", "Location Settings", true)
    }

    @Composable
    fun Content(state: State = State.NO_INTERNET, isLandscape: Boolean = false, compact: Boolean = false) {
        val headerTitle = if (state == State.LOADING) "Duja Cricket" else state.cardTitle
        val headerDesc = if (state == State.LOADING) "Checking connection & devices..." else "Resolve to continue streaming."
        EntryScaffold(
            headerTitle, headerDesc, isLandscape = isLandscape, compact = compact, pinBottom = isLandscape,
            topContent = {
                EntryCard {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                        if (state == State.LOADING) {
                            CircularProgressIndicator(color = Color(0xFF6ACDFF), modifier = Modifier.size(24.dp))
                        } else {
                            Box(
                                Modifier.size(42.dp).clip(RoundedCornerShape(12.dp))
                                    .background(Color(0x24F44336)),
                                contentAlignment = Alignment.Center
                            ) { Text("⚠", fontSize = 20.sp) }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(state.cardTitle, color = Color.White, fontSize = 15.sp)
                            Text(state.cardBody, color = UiTheme.CTextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            },
            bottomContent = {
                Column {
                    UiTheme.PrimaryButton(state.buttonLabel, onClick = {}, Modifier.fillMaxWidth())
                    if (state.showSkip) {
                        Spacer(Modifier.height(8.dp))
                        UiTheme.GhostButton("Skip", onClick = {}, Modifier.fillMaxWidth())
                    }
                }
            }
        )
    }
}
