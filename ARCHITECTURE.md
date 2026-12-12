# TravelWise Android

TravelWise uses native Android views written in Kotlin. The launch, onboarding and account screens use Android layout units. Trip screens use the reference catalog’s geometry, images and glyph outlines.

## Source map

| Package | Responsibility |
| --- | --- |
| `ui.components` | Common text, buttons, surfaces, spacing, system bars and window insets |
| `ui.motion` | Directional page entrances and system animation preferences |
| `onboarding` | Launch artwork and the three pages described by `OnboardingStep` |
| `account` | Sample sign-in, verification, registration and recovery forms, plus their navigation and session state |
| `trips.data` | Pack indexing, bitmap caching, decoding and typed design layers and actions |
| `trips.ui` | Scaled native layouts, accessible glyph text, scroll anchors and the five-tab bar |
| `trips` | Trip activity, current location and back history |

## Screen ownership

`MainActivity` waits for both the photo decode and the launch animation before revealing onboarding. Restoring an activity skips the launch sequence. An onboarding step describes the resources for a page. All three use the same layout and report actions to the activity.

`AccountForm` builds the common header, text fields, notices and buttons. The page builders in `SignInPages.kt`, `VerificationPages.kt` and `PasswordPages.kt` compose those controls. `AccountSession` owns the route history and sample account state. The passkey, Apple and email interactions reproduce Spark’s local demo. Non-secret drafts and navigation survive process recreation. A changed sample password lives in the activity’s ViewModel while the process is alive.

## Trip rendering

The index in `app/src/main/assets/trips/catalog.json` identifies the light and dark byte ranges for each screen in `screens.twpack`. The pack must remain uncompressed in the APK so the reader can seek directly to the requested frame. `TripCatalog` loads that frame and its photos on a background dispatcher. `TripDesignDecoder` translates it into native layer and action models.

`TripViewport` fits the frame between Android system bars and the tab bar. Text uses exported glyph paths for visual fidelity while exposing native text and button semantics. Scroll positions are stored in design units so restoration works after resizing. The overflow menu exposes links from the source footer.

`TripActivity` handles open, back, scroll, URL and timed actions. Each history entry carries its screen, tab, theme override and scroll positions. Navigating cancels the preceding load and timer. Tab ID ranges in `TripNavigation.kt` belong to this catalog export.

## Motion and verification

On a fresh launch, the loading icon shows for at least five seconds while photos load, followed by the branded launch screen for at least ten seconds. The mark flips and returns every 1.25 seconds, and the dots complete an orbit every 2.5 seconds. Both stages count visible time and use static artwork when animations are disabled. Forward and back navigation slide in opposite directions. Tab changes fade. The system animator duration scale controls playback, including immediate navigation when animations are disabled.

Use a full JDK 21 and the Android SDK configured by `local.properties`. Build with `./gradlew :app:assembleDebug`. Run `./gradlew :app:connectedDebugAndroidTest` with an emulator connected to exercise sign-in recovery, trip research, saving, wallets and back-stack restoration.

## Local Android API connection

Start the Travel Wise API on host port 8000. Android emulator debug builds use the host loopback alias `http://10.0.2.2:8000`. On Android 17 or newer, allow Nearby devices when prompted for local network access. Release builds use the configured production HTTPS URL.
