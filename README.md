# Duja App UI Boilerplate

Standalone Android starter extracted from `app-live-cricket-android`'s programmatic UI kit
(`app/src/main/kotlin/...`). Zero business logic, zero secrets, zero Firebase — just the
visual system every future Duja app can reuse.

## What's inside (32 files, package `com.duja.uiboilerplate`)

| Area | Files |
|---|---|
| Core theme kit | `core/ui/UiTheme.kt`, `SheetKit.kt`, `EntryScaffold.kt`, `SpeedGaugeView.kt` |
| Gallery + preview hosts | `app/UiGalleryActivity.kt`, `feature/stream/ui/StreamingUiPreviewActivity.kt` |
| Entry | `feature/onboarding/OnboardingScreen.kt`, `SystemCheckScreen.kt`, `feature/auth/LoginScreen.kt` |
| Streaming | `feature/stream/ui/` (ScreenView, Top/BottomControls, ZoomRail, Scorebug, Dialogs, UiTheme, CreditExit, State) |
| Sheets | `playcricket/` (Club/Match/Verification), `youtube/` (StreamUrl, Linked, YtRtmp, Custom, Fields, Schedule), `ble/` (Picker, ScoreSource), `resolution/` (Resolution, SpeedTest), `account/` (AccountSheet) |
| Launcher | `MainActivity.kt` (EntryScaffold demo → Gallery / Streaming preview) |

Resources bundled: `DujaSheetDialog` + `DujaSportsCricket` themes, palette, all drawables
referenced by the kit, launcher icons, app strings.

## Use it

1. Copy this folder as the `app/` of a new project (or clone and rename
   `com.duja.uiboilerplate` → your `applicationId`).
2. `MainActivity` is the launcher — it routes to the gallery.
3. Browse every screen: run the app → **Open UI Gallery** → tap any row.
   Rotate the device — every screen has portrait + landscape branches.
4. Copy-paste individual pieces (`UiTheme`, `SheetKit`, `EntryScaffold`,
   any `*Sheet`/`*Screen`) — they only depend on AndroidX + Material.

## adb shortcuts (gallery deep-links)

```bash
# Gallery index
adb shell am start -n com.duja.uiboilerplate/.app.UiGalleryActivity
# One screen, e.g. login
adb shell am start -n com.duja.uiboilerplate/.app.UiGalleryActivity --es target login
# Streaming preview (all buttons wired to dialogs)
adb shell am start -n com.duja.uiboilerplate/.feature.stream.ui.StreamingUiPreviewActivity
```

## Tests

```bash
./gradlew :app:testDebugUnitTest   # 9 JVM tests: StreamUiState + gallery state contracts
./gradlew :app:assembleDebug       # builds app-debug.apk
```

No `keystore.properties`, no `DUJA_SECRETS_DIR`, no `google-services.json` needed.
