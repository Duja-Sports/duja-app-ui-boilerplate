package com.duja.uiboilerplate

import com.duja.uiboilerplate.feature.account.AccountSheet
import com.duja.uiboilerplate.feature.ble.BlePickerSheet
import com.duja.uiboilerplate.feature.onboarding.OnboardingScreen
import com.duja.uiboilerplate.feature.onboarding.SystemCheckScreen
import com.duja.uiboilerplate.feature.playcricket.ClubPickerSheet
import com.duja.uiboilerplate.feature.resolution.SpeedTestSheet
import com.duja.uiboilerplate.feature.stream.ui.StreamUiState
import com.duja.uiboilerplate.feature.youtube.ScheduleProgressSheet
import com.duja.uiboilerplate.feature.youtube.StreamUrlSheet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure-JVM contracts for the ported UI kit (no device needed).
 * Mirrors the gallery's expected routes/states so regressions fail fast.
 */
class BoilerplateUiTest {

    @Test
    fun streamState_demoMatchesGalleryDefaults() {
        val s = StreamUiState.demo()
        assertEquals("Club ▼", s.clubLabel)
        assertEquals("Web ▼", s.scoreLabel)
        assertEquals("Match ▼", s.matchLabel)
        assertEquals("RTMP YT ▼", s.streamLabel)
        assertEquals("1080 ▼", s.resolutionLabel)
        assertEquals("1.0x", s.zoomLabel)
        assertTrue(s.clubReady)
        assertTrue(s.scoreReady)
        assertTrue(s.matchReady)
    }

    @Test
    fun onboarding_variantsCoverGalleryRoutes() {
        val variants = OnboardingScreen.Variant.values().map { it.name }.toSet()
        assertTrue(variants.containsAll(setOf("MISSING", "DENIED", "SPLASH")))
    }

    @Test
    fun systemCheck_statesCoverGalleryRoutes() {
        val states = SystemCheckScreen.State.values().map { it.name }.toSet()
        assertTrue(
            states.containsAll(
                setOf("LOADING", "NO_INTERNET", "BLUETOOTH_OFF", "LOCATION_OFF")
            )
        )
    }

    @Test
    fun clubSheet_statesCoverGalleryRoutes() {
        val states = ClubPickerSheet.State.values().map { it.name }.toSet()
        assertTrue(states.containsAll(setOf("INITIAL", "RESULTS_DEMO", "GEO_LOCKED")))
    }

    @Test
    fun bleSheet_statesCoverGalleryRoutes() {
        val states = BlePickerSheet.State.values().map { it.name }.toSet()
        assertTrue(states.containsAll(setOf("SCANNING", "FOUND", "EMPTY")))
    }

    @Test
    fun streamSheet_modesCoverGalleryRoutes() {
        val modes = StreamUrlSheet.Mode.values().map { it.name }.toSet()
        assertTrue(modes.containsAll(setOf("LINKED", "CUSTOM")))
    }

    @Test
    fun accountSheet_variantsCoverGalleryRoutes() {
        val variants = AccountSheet.Variant.values().map { it.name }.toSet()
        assertTrue(variants.containsAll(setOf("GUEST", "SIGNEDIN")))
    }

    @Test
    fun speedSheet_stateCoversGalleryRoute() {
        val states = SpeedTestSheet.State.values().map { it.name }.toSet()
        assertTrue(states.contains("COMPLETE"))
    }

    @Test
    fun scheduleSheet_stateCoversGalleryRoute() {
        val states = ScheduleProgressSheet.State.values().map { it.name }.toSet()
        assertTrue(states.contains("SUCCESS"))
    }
}
