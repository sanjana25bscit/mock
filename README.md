# Needora — Disaster Management & Relief App

A modern native Android application built with **Kotlin**, **Jetpack Compose**, and **Material 3** using a crisp **blue and white** disaster-management UI for live alerts, verified shelters, emergency hotlines, and relief requests.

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

- **Splash Screen:** Blue-and-white themed cold-start (`values-v31/themes.xml`) and animated Compose splash screen with shield-heart emblem, tagline, breathing halo, and smooth launch transition.
- **Onboarding Flow:** 3-slide swipeable guide covering **Disaster Prevention**, **Disaster Preparedness**, and **Relief Request Prioritization (P1/P2/P3)** with `SharedPreferences` persistence (`OnboardingPreferences.kt`), animated page indicators, `Skip` / `Back` / `Get Started` controls, and replay access from **Profile**.
- **Authentication (Login, Registration & Logout):** Salted SHA-256 local credential storage (`AuthManager.kt`) with per-field validation (`AuthValidator.kt`), password visibility toggles, demo account autofill (`sanjana@needora.app` / `Needora@123`), **Log Out** confirmation dialog inside **Profile**, and signed-out feedback banner on the login screen.
- **Home Dashboard:** Personalized greeting, live disaster monitor hero card (`Request SOS` & `View Alerts`), summary metrics (`Active Alerts`, `Open Shelters`, `Relief Requests`), 4×2 quick-action grid, top **Disaster Alerts**, live **Relief Requests** summary card with quick **Submit Request**, **Preparedness Resources** (kit readiness bar + offline guide carousel with step-by-step reader dialog), and nearby shelters.
- **Live Alerts & Alert Detail:** Search and filter advisories by severity (`Critical`, `Warning`, `Advisory`, `All Clear`), color-coded edge cards, recommended safety actions, official source badge, and quick jump to open shelters.
- **Safe Shelters & Shelter Detail:** Live occupancy progress bars, facility filter chips (`Open Now`, `Medical`, `Food & Water`, `Family Safe`), bookmarks, coordinator dial action, and one-tap **Request Shelter Spot**.
- **5-Tab Bottom Navigation:** Quick switching across **Home**, **Relief Board**, **Learn**, **Activities**, and **Profile** with live badges for active relief requests and critical alerts.
- **Disaster Categories & Playbooks:** Dedicated **Flood**, **Earthquake**, **Cyclone**, **Fire**, and **Landslide** cards on **Home** and **Learn** opening a full detail screen (`DisasterCategoryDetailScreen.kt`) with warning signs, step-by-step during/after guidance, essential kit chips, one-tap helpline dial, and relief request shortcut.
- **Relief Request Prioritization Board:** 4-level **Critical**, **High**, **Medium**, and **Low** classification (`ReliefBoardScreen.kt`) with color-coded edge strips, icon priority badges, 4-segment visual meter bars, live **Urgency × Importance** score (`Score/10`), **Grouped vs. Ranked** toggle, interactive **Adjust Priority** dialog, **Dispatch** / **Resolve** actions, and shortcuts to **Shelters** and **Hotlines**.
- **Request Submission, Viewing, Editing & Status Tracking:** Full CRUD workflow — submit via the validated form, tap any request card on **Home** or **Prioritization Board** to view (`ReliefRequestDetailScreen.kt`), edit all fields inline via edit mode (`ReliefRequestFormScreen.kt`), delete with confirmation, track progress across **`Submitted` → `In Review` → `Dispatched` → `Resolved`**, call the requester directly, and inspect the timestamped **Activity Timeline**.
- **Learn & Prepare:** Readiness score card, 6 **Illustrated Prevention & Safety Guides** (`SafetyIllustrations.kt`) with custom Compose vector artwork, plain-English prevention tips, numbered quick action steps, and an inline checklist preview.
- **Interactive Emergency Checklist:** Dedicated screen (`ChecklistScreen.kt`) with animated circular completion ring, per-category progress bars (`Water & Food`, `First Aid & Meds`, `IDs & Contacts`, `Tools & Safety`), status/group filters, custom item add/delete, **Check all**, **Reset** dialog, and persistent storage (`ChecklistPreferences.kt`).
- **Activities, Quizzes, Drills & Performance Summary:** 4-tab hub (`ActivitiesScreen.kt`) with **Quizzes** (`QuizScreen.kt` — 3 multi-question quizzes with instant validation, answer review & correct answers list, score ring & XP), **Drills** (4 scenario-based activities with attempt/status tracking), **Summary** (overall completion ring, XP score, quiz accuracy %, KPI tiles, per-quiz/drill breakdown & answer-key modal), and **Feed** (chronological alerts, requests, saved shelters & kit milestones).
- **Search & Multi-Filters:** Shared `NeedoraSearchField` and live filtering across **Disaster Categories** (`LearnScreen.kt` by keyword & risk badge), **Relief Requests & Priority Levels** (`ReliefBoardScreen.kt` by keyword/REQ ID/requester, priority level `Critical`/`High`/`Medium`/`Low`, request type, and status, with one-tap `Clear filters`), plus **Alerts** and **Shelters** search/filters.
- **Offline Local Persistence:** Full offline `SharedPreferences` + JSON persistence across `LocalDataStore.kt` (**user profile / Safety ID**, **relief requests with full status history**, and **in-app notifications**), `ChecklistPreferences.kt` (**emergency checklist & custom items**), and `LearningProgressPreferences.kt` (**quiz results & answer maps**, **drill attempts**, **read guides**, **reviewed playbooks**, **saved shelters**, **activity logs**, and **dark theme**). Automatically restores on launch with a **Reset saved progress** dialog in **Profile** and collision-safe request ID sequencing.
- **In-App Notifications:** Notification center (`NotificationsScreen.kt`) with Home bell unread badge, filters (`All`, `Unread`, `Awareness`, `Requests`, `Reminders`), live auto-dismissing slide-down banner (`InAppNotificationBanner`), automatic alerts on relief request submissions & status updates, **Read all**, dismiss/delete, deep-links to alerts/requests/quizzes/checklist, and a **Send Preparedness Check Reminder** trigger.
- **Profile & Progress Page:** Blue-and-white hero card with initials avatar, completion ring & XP badge, **Saved Progress** breakdown bars (quizzes, drills, guides/playbooks & go-bag checklist with `Saved locally` badge), **Completed Activities** list with scores & status badges, editable **User Details & Safety ID** dialog (name, phone, home location, blood group & emergency contact), dark navy theme toggle, onboarding replay, reset progress dialog, and logout confirmation.

## Project Structure

```text
app/src/main/java/com/needora/app/
  NeedoraApplication.kt
  MainActivity.kt
  model/NeedoraModels.kt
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
    screens/ (Splash, Onboarding, Auth, Home, ReliefBoard, ReliefRequestForm, ReliefRequestDetail, Learn, Activities, Quiz, Notifications, Profile, Checklist, DisasterCategoryDetail, Alerts, AlertDetail, Shelters, ShelterDetail, Help)
app/src/test/java/com/needora/app/
  AuthValidatorTest.kt
  NeedoraViewModelTest.kt
  ReliefRequestValidatorTest.kt
app/src/androidTest/java/com/needora/app/ExampleInstrumentedTest.kt
```

## Build & Run

Open the root folder in **Android Studio**, let Gradle sync, and run on an emulator or physical device.

From the command line:

```powershell
.\gradlew.bat clean testDebugUnitTest assembleDebug exportDebugApk
```

Generated installable APK paths (ignored by Git via `*.apk`):
- `apk/needora-debug.apk`
- `app/build/outputs/apk/debug/app-debug.apk`

Install onto a connected Android device with USB debugging enabled:

```powershell
adb install -r apk\needora-debug.apk
adb shell am start -n com.needora.app/.MainActivity
```
