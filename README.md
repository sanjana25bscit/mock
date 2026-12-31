# Needora — Native Android App

A native Android application built with **Kotlin**, **Jetpack Compose**, and **Material 3** for discovering and booking everyday home and local services.

## Project Configuration

| Setting | Value |
| --- | --- |
| Application ID / Namespace | `com.needora.app` |
| Minimum SDK | `24` (Android 7.0) |
| Compile / Target SDK | `37.1` / `37` |
| Gradle | `9.9.4` |
| Android Gradle Plugin | `9.5.3` |
| Kotlin / Compose Plugin | `2.2.10` |
| Compose BOM | `2026.11.01` |
| Navigation Compose | `2.10.2` |
| Java Bytecode Target | `17` |

## Screens & Features

- **Splash Screen:** Relief-support themed cold-start (`values-v31/themes.xml`) and animated Jetpack Compose splash screen featuring a custom shield-heart vector emblem, breathing halo, app name, tagline, progress indicator, and smooth crossfade/scale transition into the app.
- **Home:** Location header, search shortcut, promotional hero banner, 8 service categories grid, and popular featured services.
- **Explore:** Live search by service or provider, category filter chips, sort options (`Recommended`, `Top Rated`, `Lowest Price`, `Nearest`), and favorites toggle.
- **Service Details & Booking:** Verified provider overview, checklist of included items, interactive date and time-slot picker, transparent pricing bar, and instant booking confirmation.
- **Bookings:** Tabbed view (`Upcoming`, `Completed`, `Cancelled`), confirmation banner, cancel confirmation dialog, and one-tap rebooking.
- **Profile:** Member summary, booking/saved stats, light/dark theme toggle, saved address, and version info.

## Project Structure

```text
app/src/main/java/com/needora/app/
  NeedoraApplication.kt
  MainActivity.kt
  model/NeedoraModels.kt
  data/NeedoraRepository.kt
  ui/
    theme/ (Color.kt, Type.kt, Theme.kt)
    viewmodel/NeedoraViewModel.kt
    navigation/NeedoraNavGraph.kt
    components/NeedoraComponents.kt
    screens/ (Home, Explore, ServiceDetail, Bookings, Profile)
app/src/test/java/com/needora/app/NeedoraViewModelTest.kt
app/src/androidTest/java/com/needora/app/ExampleInstrumentedTest.kt
```

## Build & Run

Open the root folder in **Android Studio**, let Gradle sync, and run on an emulator or physical device.

From the command line:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```
