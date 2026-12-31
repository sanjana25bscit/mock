# Needora Debug APK

Run from the repository root to generate a fresh, installable debug APK:

```powershell
.\gradlew.bat clean assembleDebug exportDebugApk
```

Outputs:
- `apk/needora-debug.apk` (convenience copy — ignored by Git via `*.apk`)
- `app/build/outputs/apk/debug/app-debug.apk`

Install onto a connected Android device with USB debugging enabled:

```powershell
adb install -r apk\needora-debug.apk
adb shell am start -n com.needora.app/.MainActivity
```
