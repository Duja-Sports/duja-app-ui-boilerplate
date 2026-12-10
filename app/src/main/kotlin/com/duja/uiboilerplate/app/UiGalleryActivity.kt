package com.duja.uiboilerplate.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.res.Configuration
import com.duja.uiboilerplate.core.ui.SheetDialog
import com.duja.uiboilerplate.core.ui.UiTheme
import com.duja.uiboilerplate.feature.account.AccountSheet
import com.duja.uiboilerplate.feature.auth.LoginScreen
import com.duja.uiboilerplate.feature.ble.BlePickerSheet
import com.duja.uiboilerplate.feature.ble.ScoreSourceSheet
import com.duja.uiboilerplate.feature.onboarding.OnboardingScreen
import com.duja.uiboilerplate.feature.onboarding.SystemCheckScreen
import com.duja.uiboilerplate.feature.playcricket.ClubPickerSheet
import com.duja.uiboilerplate.feature.playcricket.MatchPickerSheet
import com.duja.uiboilerplate.feature.playcricket.VerificationSheet
import com.duja.uiboilerplate.feature.resolution.ResolutionSheet
import com.duja.uiboilerplate.feature.resolution.SpeedTestSheet
import com.duja.uiboilerplate.feature.stream.ui.StreamUiState
import com.duja.uiboilerplate.feature.stream.ui.StreamingDialogs
import com.duja.uiboilerplate.feature.stream.ui.StreamingScreen
import com.duja.uiboilerplate.feature.youtube.LinkedPanel
import com.duja.uiboilerplate.feature.youtube.ScheduleProgressSheet
import com.duja.uiboilerplate.feature.youtube.StreamUrlSheet

/** Compose gallery host — index + 30+ routes, dialogs declarative. */
class UiGalleryActivity : ComponentActivity() {

    data class Entry(val route: String, val label: String)

    companion object {
        const val ROUTE_INDEX = "index"
        val ENTRIES = listOf(
            Entry("onboarding_missing", "OnBoarding — missing perms"),
            Entry("onboarding_denied", "OnBoarding — permanently denied"),
            Entry("onboarding_splash", "OnBoarding — splash/welcome"),
            Entry("systemcheck_loading", "SystemCheck — loading"),
            Entry("systemcheck_nointernet", "SystemCheck — No Internet"),
            Entry("systemcheck_bluetooth", "SystemCheck — Bluetooth Off (+Skip)"),
            Entry("systemcheck_location", "SystemCheck — Location Off (+Skip)"),
            Entry("login", "Login"),
            Entry("streaming", "Streaming (dialog host)"),
            Entry("dialog_club", "Dialog — Club (initial)"),
            Entry("dialog_club_results", "Dialog — Club (DEMO results)"),
            Entry("dialog_club_geo", "Dialog — Club (geo-locked)"),
            Entry("dialog_match", "Dialog — Match"),
            Entry("dialog_score", "Dialog — Score source"),
            Entry("dialog_ble_scanning", "Dialog — BLE picker (scanning)"),
            Entry("dialog_ble_found", "Dialog — BLE picker (found)"),
            Entry("dialog_ble_empty", "Dialog — BLE picker (empty)"),
            Entry("dialog_stream_linked_guest", "Dialog — Stream URL · Linked (guest)"),
            Entry("dialog_stream_linked_signed", "Dialog — Stream URL · Linked (signed-in)"),
            Entry("dialog_stream_linked_nongoogle", "Dialog — Stream URL · Linked (non-Google)"),
            Entry("dialog_stream_ytrtmp", "Dialog — Stream URL · YouTube RTMP"),
            Entry("dialog_stream_custom", "Dialog — Stream URL · Custom RTMP"),
            Entry("dialog_resolution", "Dialog — Resolution"),
            Entry("dialog_speedtest", "Dialog — Speed Test (complete)"),
            Entry("dialog_account_guest", "Dialog — My Account (guest)"),
            Entry("dialog_account_signedin", "Dialog — My Account (signed-in)"),
            Entry("dialog_menu", "Dialog — Menu"),
            Entry("dialog_theme", "Dialog — Overlay Themes"),
            Entry("dialog_camsource", "Dialog — Camera source"),
            Entry("dialog_exit", "Dialog — Exit confirm"),
            Entry("dialog_verification", "Dialog — Verification"),
            Entry("dialog_schedule", "Dialog — Schedule progress (success)"),
            Entry("dialog_blocked", "Dialog — Live Streaming Blocked"),
            Entry("dialog_error", "Dialog — Scheduling Error"),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val startRoute = intent?.getStringExtra("target") ?: ROUTE_INDEX
        setContent {
            UiTheme.DujaTheme {
                Surface(Modifier.fillMaxSize(), color = Color.Black) {
                    var route by remember { mutableStateOf(startRoute) }
                    GalleryNav(route = route, onRoute = { route = it })
                }
            }
        }
    }
}

@Composable
private fun GalleryNav(route: String, onRoute: (String) -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val land = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    fun toggleOrientation() {
        (ctx as? android.app.Activity)?.requestedOrientation = if (land)
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
        else android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
    }
    if (route == UiGalleryActivity.ROUTE_INDEX) {
        GalleryIndex(onRoute)
        return
    }
    BackHandler { onRoute(UiGalleryActivity.ROUTE_INDEX) }
    // Dialog routes: streaming backdrop + dialog
    if (route.startsWith("dialog_")) {
        var open by remember(route) { mutableStateOf(true) }
        StreamingScreen(StreamUiState.demo(), land,
            onMenuClick = { onRoute("dialog_menu") },
            onClubClick = { onRoute("dialog_club") },
            onScoreClick = { onRoute("dialog_score") },
            onMatchClick = { onRoute("dialog_match") },
            onStreamClick = { onRoute("dialog_stream_ytrtmp") },
            onResolutionClick = { onRoute("dialog_resolution") },
            onExitClick = { onRoute("dialog_exit") },
            onOverlayCentreClick = { onRoute("dialog_theme") },
        )
        if (open) {
            val dismiss = { open = false; onRoute(UiGalleryActivity.ROUTE_INDEX) }
            when (route) {
                "dialog_club" -> SheetDialog(dismiss) { ClubPickerSheet.Content(ClubPickerSheet.State.INITIAL, "Demo Cricket Club") }
                "dialog_club_results" -> SheetDialog(dismiss) { ClubPickerSheet.Content(ClubPickerSheet.State.RESULTS_DEMO, "Demo Cricket Club") }
                "dialog_club_geo" -> SheetDialog(dismiss) { ClubPickerSheet.Content(ClubPickerSheet.State.GEO_LOCKED, null) }
                "dialog_match" -> SheetDialog(dismiss) { MatchPickerSheet.Content() }
                "dialog_score" -> SheetDialog(dismiss) { ScoreSourceSheet.Content() }
                "dialog_ble_scanning" -> SheetDialog(dismiss) { BlePickerSheet.Content(BlePickerSheet.State.SCANNING) }
                "dialog_ble_found" -> SheetDialog(dismiss) { BlePickerSheet.Content(BlePickerSheet.State.FOUND) }
                "dialog_ble_empty" -> SheetDialog(dismiss) { BlePickerSheet.Content(BlePickerSheet.State.EMPTY) }
                "dialog_stream_linked_guest" -> SheetDialog(dismiss) { StreamUrlSheet.Content(StreamUrlSheet.Mode.LINKED, LinkedPanel.LinkedState.GUEST) }
                "dialog_stream_linked_signed" -> SheetDialog(dismiss) { StreamUrlSheet.Content(StreamUrlSheet.Mode.LINKED, LinkedPanel.LinkedState.SIGNEDIN) }
                "dialog_stream_linked_nongoogle" -> SheetDialog(dismiss) { StreamUrlSheet.Content(StreamUrlSheet.Mode.LINKED, LinkedPanel.LinkedState.NONGOOGLE) }
                "dialog_stream_ytrtmp" -> SheetDialog(dismiss) { StreamUrlSheet.Content(StreamUrlSheet.Mode.YT_RTMP) }
                "dialog_stream_custom" -> SheetDialog(dismiss) { StreamUrlSheet.Content(StreamUrlSheet.Mode.CUSTOM) }
                "dialog_resolution" -> SheetDialog(dismiss) { ResolutionSheet.Content() }
                "dialog_speedtest" -> SheetDialog(dismiss) { SpeedTestSheet.Content(SpeedTestSheet.State.COMPLETE) }
                "dialog_account_guest" -> SheetDialog(dismiss) { AccountSheet.Content(AccountSheet.Variant.GUEST) }
                "dialog_account_signedin" -> SheetDialog(dismiss) { AccountSheet.Content(AccountSheet.Variant.SIGNEDIN) }
                "dialog_menu" -> StreamingDialogs.Menu(land, onDismiss = dismiss)
                "dialog_theme" -> StreamingDialogs.ThemePicker(onDismiss = dismiss)
                "dialog_camsource" -> StreamingDialogs.CameraSource(onDismiss = dismiss)
                "dialog_exit" -> StreamingDialogs.ExitConfirm(onDismiss = dismiss)
                "dialog_verification" -> SheetDialog(dismiss) { VerificationSheet.Content() }
                "dialog_schedule" -> SheetDialog(dismiss) { ScheduleProgressSheet.Content(ScheduleProgressSheet.State.SUCCESS) }
                "dialog_blocked" -> SheetDialog(dismiss) { ScheduleProgressSheet.Blocked() }
                "dialog_error" -> SheetDialog(dismiss) { ScheduleProgressSheet.Error() }
            }
        }
        return
    }
    Box(Modifier.fillMaxSize()) {
        when (route) {
            "onboarding_missing" -> OnboardingScreen.Content(OnboardingScreen.Variant.MISSING, land)
            "onboarding_denied" -> OnboardingScreen.Content(OnboardingScreen.Variant.DENIED, land)
            "onboarding_splash" -> OnboardingScreen.Content(OnboardingScreen.Variant.SPLASH, land)
            "systemcheck_loading" -> SystemCheckScreen.Content(SystemCheckScreen.State.LOADING, land)
            "systemcheck_nointernet" -> SystemCheckScreen.Content(SystemCheckScreen.State.NO_INTERNET, land)
            "systemcheck_bluetooth" -> SystemCheckScreen.Content(SystemCheckScreen.State.BLUETOOTH_OFF, land)
            "systemcheck_location" -> SystemCheckScreen.Content(SystemCheckScreen.State.LOCATION_OFF, land)
            "login" -> LoginScreen.Content(land)
            "streaming" -> StreamingScreen(StreamUiState.demo(), land)
            else -> GalleryIndex(onRoute)
        }
        // Bottom chrome on every detail screen: Index + Rotate (old wrapNav).
        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(Color(0x80101025)).padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DetailBarBtn("Index", Modifier.weight(1f)) { onRoute(UiGalleryActivity.ROUTE_INDEX) }
            Spacer(Modifier.width(4.dp))
            DetailBarBtn("⟳ Rotate", Modifier.weight(1f), onClick = { toggleOrientation() })
        }
    }
}

@Composable
private fun DetailBarBtn(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(8.dp)).background(Color(0x40FFFFFF))
            .clickable(onClick = onClick).padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GalleryIndex(onRoute: (String) -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val land = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    fun toggleOrientation() {
        (ctx as? android.app.Activity)?.requestedOrientation = if (land)
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
        else android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
    }
    Column(
        Modifier.fillMaxSize().background(Color.Black)
            .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Duja UI Gallery — Compose", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF4F6BFF))
                .clickable { toggleOrientation() }
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("⟳  Rotate screen (portrait / landscape)", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        UiGalleryActivity.ENTRIES.forEach { e ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x22FFFFFF))
                    .clickable { onRoute(e.route) }
                    .padding(14.dp)
            ) {
                Text(e.label, color = Color.White, fontSize = 15.sp)
            }
        }
    }
}

// Placeholder to keep old import graphs happy if referenced.
object ScheduleProgressSheetPlaceholder
