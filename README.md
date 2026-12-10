# Duja App UI Boilerplate — Compose

Standalone Android starter, now 100% Jetpack Compose. Zero business logic,
zero secrets, zero Firebase — just the visual system every future Duja app can reuse.

## What's inside (package `com.duja.uiboilerplate`)

| Area | Files |
|---|---|
| Core theme kit | `core/ui/UiTheme.kt` (DujaTheme + Primary/Ghost buttons), `SheetKit.kt` (SheetDialog/Confirm/Items), `EntryScaffold.kt`, `SpeedGaugeView.kt` (Canvas `SpeedGauge`) |
| Gallery + preview hosts | `app/UiGalleryActivity.kt`, `feature/stream/ui/StreamingUiPreviewActivity.kt` (both `ComponentActivity` + `setContent`) |
| Entry | `feature/onboarding/OnboardingScreen.kt` (Onboarding + SystemCheck), `feature/auth/LoginScreen.kt` |
| Streaming | `feature/stream/ui/` (StreamingScreen, StreamingUiTheme pills/chips/credit, ZoomRail, Scorebug, Dialogs, State) |
| Sheets | `playcricket/` (Club/Match/Verification), `youtube/StreamUrlSheet.kt` (StreamUrl + Linked/YtRtmp/Custom + Schedule), `ble/BlePickerSheet.kt` (Picker + ScoreSource), `resolution/ResolutionSheet.kt` (Resolution + SpeedTest), `account/AccountSheet.kt` |
| Launcher | `MainActivity.kt` (EntryScaffold demo → Gallery / Streaming preview) |

Resources bundled: `DujaSheetDialog` + `DujaSportsCricket` themes, palette, drawables, launcher icons, app strings.

## Use it

1. Copy this folder as the `app/` of a new project (or clone and rename
   `com.duja.uiboilerplate` → your `applicationId`).
2. `MainActivity` is the launcher — it routes to the gallery.
3. Browse every screen: run the app → **Open UI Gallery** → tap any row.
   Rotate the device — every screen reads `LocalConfiguration` for portrait/landscape.
4. Copy-paste individual `@Composable`s (`UiTheme`, `SheetKit`, `EntryScaffold`,
   any `*Sheet`/`*Screen`) — they only depend on Compose Material3 + AndroidX.

## adb shortcuts (gallery deep-links)

```bash
# Gallery index
adb shell am start -n com.duja.uiboilerplate/.app.UiGalleryActivity
# One screen, e.g. login
adb shell am start -S -n com.duja.uiboilerplate/.app.UiGalleryActivity --es target login
# Streaming preview (all buttons wired to dialogs)
adb shell am start -n com.duja.uiboilerplate/.feature.stream.ui.StreamingUiPreviewActivity
```

## Tests

```bash
./gradlew :app:testDebugUnitTest   # 9 JVM tests: StreamUiState + gallery state contracts
./gradlew :app:assembleDebug       # builds app-debug.apk
```

No `keystore.properties`, no `DUJA_SECRETS_DIR`, no `google-services.json` needed.
