package com.duja.uiboilerplate.feature.stream.ui

/**
 * State pattern — single immutable snapshot driving the preview UI.
 * Matches docs/app.html tint rule: green 80% + black text = ready,
 * red 80% + white text = not set; Menu is always white.
 */
data class StreamUiState(
    val clubLabel: String = "Club ▼",
    val clubReady: Boolean = true,
    val scoreLabel: String = "Web ▼",
    val scoreReady: Boolean = true,
    val matchLabel: String = "Match ▼",
    val matchReady: Boolean = true,
    val streamLabel: String = "RTMP YT ▼",
    val streamReady: Boolean = false, // red in screenshot (no key set)
    val resolutionLabel: String = "1080 ▼",
    val credits: Long = 0,
    val zoomLabel: String = "1.0x",
    val micLabel: String = "Mic", // icon drawn via ic_mic_on compound drawable (no emoji)
    val focusLabel: String = "AF",
    val isLive: Boolean = false
) {
    companion object {
        /** Demo snapshot matching emulator screenshot (landscape, demo match). */
        fun demo(): StreamUiState = StreamUiState()
    }
}
