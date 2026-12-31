# Needora — Disaster Relief & Preparedness Android App

[![Android APK Build](https://github.com/sanjana25bscit/mock/actions/workflows/android-apk.yml/badge.svg)](https://github.com/sanjana25bscit/mock/actions/workflows/android-apk.yml)

A complete native Android application built with **Kotlin**, **Jetpack Compose**, and **Material 3** using a crisp **blue and white** disaster-management design. Needora brings together live disaster alerts, verified shelters, safety playbooks, interactive awareness quizzes, emergency checklists, prioritized relief requests, in-app notifications, and full offline local persistence.

---

## Key Features

### Launch, Onboarding & Authentication
- **Splash Screen (`SplashScreen.kt`)**: Blue-and-white cold-start theming (`values-v31/themes.xml`) and animated Jetpack Compose splash with a custom shield-heart vector emblem, breathing halo, tagline, progress bar, and smooth transition into the app.
- **3-Slide Onboarding (`OnboardingScreen.kt`)**: Swipeable guide covering **Disaster Prevention**, **Disaster Preparedness**, and **Relief Request Prioritization**, persisted via `OnboardingPreferences.kt` and replayable from **Profile**.
- **Authentication (`AuthScreen.kt`, `AuthManager.kt`, `AuthValidator.kt`)**: Functional **Login**, **Registration**, and **Logout** flow with per-field validation, password visibility toggles, per-user salted SHA-256 local storage, and logout confirmation dialog.
  - **Seeded demo login:** `sanjana@needora.app` / `Needora@123` (tap the demo card on Sign In to autofill).

### Core Disaster Management & 5-Tab Navigation
Bottom navigation (`NeedoraNavGraph.kt`) provides instant switching across **Home**, **Relief Board**, **Learn**, **Activities**, and **Profile** with live badges:
- **Home Dashboard (`HomeScreen.kt`)**: Personalized greeting, notification bell with unread badge, live disaster monitor hero card (**Request SOS** / **View Alerts**), summary KPIs, 4×2 quick-action grid, disaster category carousel, latest alerts, active relief requests card, preparedness resources carousel, and nearby open shelters.
- **Relief Request Prioritization Board (`ReliefBoardScreen.kt`)**:
  - 4-level classification: **Critical** (red, 4/4 bars), **High** (orange, 3/4 bars), **Medium** (blue, 2/4 bars), and **Low** (green, 1/4 bars) calculated from **Urgency × Importance** (`Score 1–10`).
  - **Grouped vs. Ranked** view toggle, search bar, and multi-filters by priority level, request type, and status.
  - Live **Adjust Priority** dialog, **Dispatch** / **Resolve** workflow actions, and shortcuts to **Shelters** and **Hotlines**.
- **Relief Request Lifecycle (`ReliefRequestFormScreen.kt`, `ReliefRequestDetailScreen.kt`)**:
  - Validated request form for **Medical Help**, **Shelter**, **Food & Water**, **Rescue / SOS**, and **Power Support** with missing-detail detection, live readiness footer, auto-scroll incomplete summary banner, and mandatory situation details for **Critical/Rescue** requests.
  - Full CRUD viewing, edit mode, delete confirmation, direct caller dial, and interactive 4-stage status tracker (**`Submitted` → `In Review` → `Dispatched` → `Resolved`**) with timestamped **Activity Timeline**.
- **Disaster Categories & Illustrated Guides (`LearnScreen.kt`, `DisasterCategoryDetailScreen.kt`, `SafetyIllustrations.kt`)**:
  - Dedicated **Flood**, **Earthquake**, **Cyclone**, **Fire**, and **Landslide** playbooks with warning signs, during/after steps, essential kit chips, and one-tap helpline dial.
  - 6 **Illustrated Prevention & Safety Guides** using custom Compose `Canvas` artwork with search & category filters.
- **Interactive Emergency Checklist (`ChecklistScreen.kt`)**: Animated completion ring, per-category progress bars (**Water & Food**, **First Aid & Meds**, **IDs & Contacts**, **Tools & Safety**), status/group filters, custom item add/delete, **Check all**, and **Reset** confirmation.
- **Quizzes, Drills & Performance Summary (`ActivitiesScreen.kt`, `QuizScreen.kt`)**:
  - **3 Multi-Question Awareness Quizzes** (*Flood & Cyclone Safety*, *Earthquake & Landslide*, *Fire & First-Aid Basics*) with instant answer validation, explanations, score ring, and full **Answer Review**.
  - **4 Preparedness Drills** with scenario validation, points/XP, and attempt tracking.
  - **Summary Tab** with overall completion ring, XP earned, accuracy %, quiz/drill breakdown, and answer-key dialog.
  - **Feed Tab** combining persisted activity logs, alerts, requests, and saved shelters.
- **Live Alerts, Shelters & Hotlines (`AlertsScreen.kt`, `AlertDetailScreen.kt`, `SheltersScreen.kt`, `ShelterDetailScreen.kt`, `HelpScreen.kt`)**: Full search/filtering, occupancy progress bars, bookmarks, one-tap dial (`112`, `108`, `1077`, `101`), and `TopAppBar` back navigation across pushed screens.
- **In-App Notifications (`NotificationsScreen.kt`)**: Unread bell badge, filter chips (**All**, **Unread**, **Awareness**, **Requests**, **Reminders**), auto-dismissing slide-down banner, automatic triggers on request submission/status updates, deep-link routing, **Read all**, and a **Send Preparedness Check Reminder** button.
- **Profile & Progress (`ProfileScreen.kt`)**: Profile hero card with overall completion ring & XP badge, saved progress bars, completed activities list, editable **User Details & Safety ID** dialog with validation, dark navy theme toggle, onboarding replay, reset progress dialog, and logout confirmation.

### Persistent Offline Local Storage
All user state survives app restarts offline via `SharedPreferences` + JSON:
- `AuthManager.kt` — registered accounts (salted SHA-256) & active session
- `OnboardingPreferences.kt` — onboarding completion state
- `ChecklistPreferences.kt` — checked essentials & custom checklist items
- `LearningProgressPreferences.kt` — quiz scores & answer maps, drill results, read guides, reviewed playbooks, activity logs, saved shelters, and dark theme preference
- `LocalDataStore.kt` — user profile / Safety ID, relief requests with full status history (collision-safe ID sequencing), and in-app notifications

---

## Tech Stack & Project Configuration

| Setting | Value |
| --- | --- |
| Application ID / Namespace | `com.needora.app` |
| Minimum SDK | `24` (Android 7.0) |
| Compile / Target SDK | `37.1` / `37` |
| Gradle Wrapper | `9.9.4` |
| Android Gradle Plugin | `9.5.3` |
| Kotlin / Compose Compiler | `2.2.10` |
| Jetpack Compose BOM | `2026.11.01` |
| Material 3 / Extended Icons | Material 3 + `1.7.8` |
| Navigation Compose | `2.10.2` |
| Java Bytecode Target | `17` |

---

## Project Structure

```text
.github/workflows/
  android-apk.yml          # GitHub Actions CI: test, build & upload debug APK artifact
apk/
  README.md                # Local APK build & adb install guide
app/src/main/java/com/needora/app/
  NeedoraApplication.kt
  MainActivity.kt
  model/
    NeedoraModels.kt
  data/
    AuthManager.kt
    AuthValidator.kt
    ChecklistPreferences.kt
    LearningProgressPreferences.kt
    LocalDataStore.kt
    NeedoraRepository.kt
    OnboardingPreferences.kt
    ReliefRequestValidator.kt
  ui/
    theme/ (Color.kt, Type.kt, Theme.kt)
    viewmodel/NeedoraViewModel.kt
    navigation/NeedoraNavGraph.kt
    components/
      NeedoraComponents.kt
      SafetyIllustrations.kt
    screens/
      SplashScreen.kt
      OnboardingScreen.kt
      AuthScreen.kt
      HomeScreen.kt
      ReliefBoardScreen.kt
      ReliefRequestFormScreen.kt
      ReliefRequestDetailScreen.kt
      LearnScreen.kt
      DisasterCategoryDetailScreen.kt
      ChecklistScreen.kt
      ActivitiesScreen.kt
      QuizScreen.kt
      NotificationsScreen.kt
      ProfileScreen.kt
      AlertsScreen.kt
      AlertDetailScreen.kt
      SheltersScreen.kt
      ShelterDetailScreen.kt
      HelpScreen.kt
app/src/test/java/com/needora/app/
  AuthValidatorTest.kt
  NeedoraViewModelTest.kt
  ReliefRequestValidatorTest.kt
app/src/androidTest/java/com/needora/app/
  ExampleInstrumentedTest.kt
```

---

## Build, Test & Install

Open the project root in **Android Studio**, let Gradle sync, and click **Run ▶**.

From the command line (Windows PowerShell):

```powershell
.\gradlew.bat clean lintDebug testDebugUnitTest assembleDebug exportDebugApk
```

Generated installable APK paths (ignored by Git via `*.apk`):
- `apk/needora-debug.apk`
- `app/build/outputs/apk/debug/app-debug.apk`

Install onto a connected Android device with USB debugging enabled:

```powershell
adb install -r apk\needora-debug.apk
adb shell am start -n com.needora.app/.MainActivity
```

---

## GitHub Actions CI & APK Artifact

Every push or pull request to `main` (and manual **workflow_dispatch**) triggers [`.github/workflows/android-apk.yml`](.github/workflows/android-apk.yml), which:
1. Checks out the repository and sets up JDK 21, Android SDK, and Gradle caching.
2. Runs `./gradlew testDebugUnitTest --no-daemon`.
3. Builds and exports `./gradlew assembleDebug exportDebugApk --no-daemon`.
4. Uploads the installable **`needora-debug-apk`** artifact (`apk/needora-debug.apk`, retained for 30 days) and **`unit-test-reports`**.

To download the APK from GitHub: open **Actions → Android APK Build → latest run → Artifacts → `needora-debug-apk`**.
