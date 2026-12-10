package com.duja.uiboilerplate

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import android.content.res.Configuration
import com.duja.uiboilerplate.app.UiGalleryActivity
import com.duja.uiboilerplate.core.ui.EntryCard
import com.duja.uiboilerplate.core.ui.EntryScaffold
import com.duja.uiboilerplate.core.ui.UiTheme
import com.duja.uiboilerplate.feature.stream.ui.StreamingUiPreviewActivity

/** Compose launcher: EntryScaffold demo → Gallery / Streaming preview. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UiTheme.DujaTheme {
                Surface(Modifier.fillMaxSize(), color = Color.Black) {
                    val land = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
                    EntryScaffold(
                        title = "Duja UI Boilerplate",
                        description = "Programmatic Compose UI kit — theme, sheets, entry scaffold, streaming preview. Pick a destination to verify the port.",
                        isLandscape = land,
                        topContent = {
                            EntryCard {
                                Column {
                                    Text(
                                        "Theme: UiTheme · Sheets: SheetKit · Scaffold: EntryScaffold",
                                        color = Color.White
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "32 screens/sheets ported (onboarding, login, streaming, playcricket, youtube, ble, resolution, account).",
                                        color = UiTheme.CTextSecondary
                                    )
                                }
                            }
                        },
                        bottomContent = {
                            Column {
                                UiTheme.PrimaryButton(
                                    "Open UI Gallery",
                                    onClick = { startActivity(Intent(this@MainActivity, UiGalleryActivity::class.java)) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(10.dp))
                                UiTheme.GhostButton(
                                    "Open Streaming Preview",
                                    onClick = { startActivity(Intent(this@MainActivity, StreamingUiPreviewActivity::class.java)) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}
