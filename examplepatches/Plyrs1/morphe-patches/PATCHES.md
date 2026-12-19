# Patches

> Generated from `patches-list.json` — **v1.6.0-dev.15** (`dev`) · **42 patches** across **10 apps** · back to [README](README.md)

---

## Android Auto (com.google.android.projection.gearhead)

**Supported versions:** `17.7.663654-release`

| Patch | Details |
|---|---|
| **Allow sideloaded apps** | Bypasses Play Store installation checks, allowing sideloaded third-party apps to appear and run on the Android Auto car head unit. |

---

## E-Ujian Browser (com.doovera.eujianbrowser)

**Supported versions:** `3.1.3`

| Patch | Details |
|---|---|
| **Allow System UI** | Allows the status bar and navigation bar to remain visible during the exam. |
| **Background Persistence (WakeLock + Foreground Service)** | Keeps the exam process alive in the background using a WakeLock-backed foreground Service. Prevents OS from killing the exam when backgrounded or screen turns off. Service restarts automatically via START_STICKY if killed. |
| **Bypass App Blacklist Scan** | Skips the pre-exam scan that blocks exam start if blacklisted apps (AnyDesk, TeamViewer, screen recorders, floating apps) are installed, and launches the exam directly without overlay/DND/ringer prompts. |
| **Bypass DND Detection** | Allows the exam to run with Do Not Disturb mode enabled. |
| **Bypass Multi-Window Detection** | Disables split-screen detection so the exam continues normally in split-screen mode. |
| **Bypass PiP Detection** | Allows the exam to continue when entered into Picture-in-Picture mode. |
| **Bypass Silent Mode Detection** | Allows the exam to run with the device on silent or vibrate. |
| **Bypass Startup Security Checks** | Skips environment, VM, emulator, hook, and cloner detection in SplashActivity. Allows the app to run on emulators, rooted devices, and virtual environments. |
| **Disable Clipboard Guard** | Prevents the app from wiping the clipboard on exam start and when copying text. |
| **Disable Focus Loss Alarm** | Prevents the delayed alarm triggered when the exam window loses focus. |
| **Disable Overlay Guard** | Stops the OverlayGuard system window and foreground-recovery loop on focus loss. |
| **Disable Touch Obscurity Detection** | Removes the overlay-touch detection that fires an alarm when another window partially covers the exam. |
| **Disable Violation Alarm** | Suppresses the max-volume alarm tone and vibration triggered on any exam security violation. |
| **Disable onPause Alarm** | Prevents the alarm from triggering when the exam activity is paused or backgrounded. |
| **Manifest: Background Persistence Permissions** | Adds WAKE_LOCK, FOREGROUND_SERVICE, and FOREGROUND_SERVICE_SPECIAL_USE permissions, registers ExamKeepAliveService, and removes lockTaskMode/excludeFromRecents from ExamActivity. |
| **Remove Auto-Pin App** | Disables automatic screen pinning / lock task mode so the app is not pinned to the screen. |
| **Remove Screenshot Protection** | Removes FLAG_SECURE so screenshots and screen recording work normally during the exam. |
| **Suppress WebView Exam Events** | Injects a JavaScript monkeypatch into the exam WebView on every page load that freezes the Page Visibility API (document.hidden, document.visibilityState, document.hasFocus) and silently drops blur/visibilitychange/focusout event listeners. This prevents the web-side exam platform from detecting when the browser loses focus or is backgrounded. |

---

## GajiHub (com.gajihub.app)

**Supported versions:** `2.0.19` `2.0.18` `2.0.17` `2.0.14` `2.0.4`

| Patch | Details |
|---|---|
| **Bypass Mock Location** | Bypasses mock location and emulator detection in GajiHub by neutralizing Location.isFromMockProvider() flags in React Native location bridges, forcing Build.TYPE user checks to true, and disabling emulator detection in RNDeviceInfo. |
| **Disable Remote Updates** | Disables OTA JavaScript bundle updates, version queries, Revopush differential patching, update dialogs, and hard-locks runtime bundle loading to the APK's local assets in GajiHub. |
| **Disable Telemetry** | Disables third-party telemetry, crash reporting, and tracking services in GajiHub. Suppresses Sentry native SDK initialization, OneSignal analytics and device tracking, neutralizes root detection telemetry, and disables Sentry/Firebase background providers. |
| **Live Tracking Controls** | Adds Pause/Resume and Force Submit buttons plus pushed location count to the live tracking notification. |
| **Persistent Live Tracking** | Auto-reposts the live tracking notification if dismissed on Android 14+, restarts the JS worker if the foreground service stays alive but tracking stalls, and automatically recovers live tracking when GajiHub is reopened after strict battery optimization or the OS stops the background service. |
| **Replace Google Maps API Key** | Replaces com.google.android.geo.API_KEY in AndroidManifest.xml with a user-supplied Google Maps API key so map tiles load on non-root re-signed APKs.<br><sub>Options: Google Maps API Key</sub> |

---

## Habitica (com.habitrpg.android.habitica)

**Supported versions:** `4.10.5` `4.11.2`

| Patch | Details |
|---|---|
| **Disable Google Services** | Disables Firebase Crashlytics, Performance Monitoring, Sessions, Installations, Remote Config network fetch, DataTransport telemetry pipeline, FCM push notifications, AdMob stub, and bypasses the privacy preferences dialog. Retains local Remote Config defaults for feature flags and preserves all Habitica API traffic. |
| **Instant Armoire Reward** | Grants free daily Armoire rolls without viewing ads or requiring a paid subscription. In versions with rewarded ads (&lt;= 4.10.5), bypasses video playback. In 4.11.2+, unlocks the subscriber free roll. |
| **Self-Hosted Server Support** | Always shows the custom server settings button on the login screen, enabling connection to self-hosted Habitica backends without a secret gesture. |

---

## Nusuk (com.moh.nusukapp)

**Supported versions:** `17.6.2`

| Patch | Details |
|---|---|
| **Bypass Integrity Check** | Removes the device integrity block that shows "For security reasons, Nusuk can't run on this device." and kills the process. Neutralizes the AppProtectionGuard lifecycle callbacks and the environment scanner. The app will then run on rooted devices, with USB debugging active, and with Developer Options enabled. |

---

## Pertaminiku (com.pertaminiku)

**Supported versions:** `1.0.2`

| Patch | Details |
|---|---|
| **Disable Licensing** | Bypasses PairIP license verification to prevent 'Something went wrong' errors on emulators and devices without Google Play. |
| **First Launch Credit** | Shows a one-time 'Patched with ❤️ by Plyrs' notification on first launch. |
| **Lifetime Premium** | Unlocks lifetime premium: removes watermark forever, disables ads, unlocks all templates. |

---

## Struk POM (com.garnesapps.strukpom)

**Supported versions:** `1.17.057`

| Patch | Details |
|---|---|
| **Disable Startup Permissions** | Suppresses indiscriminate startup requests for camera and storage permissions, and configures manifest for direct system camera capture. |
| **Hide Gift Button** | Hides the gift / donation button in the top action bar of the main menu. |
| **Remove All Ads** | Disables all AdMob preloading, bypasses interstitial ads, and auto-removes the watermark on receipt screens without user interaction. |

---

## Struk Pom / SPBU (com.ogestudio.strukpertamini)

**Supported versions:** `1.2.7`

| Patch | Details |
|---|---|
| **Bypass Review Dialog** | Bypasses the in-app review confirmation dialog when pressing Back on the Home screen, allowing immediate exit. |
| **Hide Premium Button** | Hides the Premium upgrade button from both the top action bar on the Home screen and the Settings menu. |
| **Remove Ads** | Removes all banner and interstitial ads by unlocking ad-free premium status and disabling AdMob loaders. |

---

## Timemark (com.oceangalaxy.camera.new)

**Supported versions:** `v10.0.346`

| Patch | Details |
|---|---|
| **Pro Unlock** | Enables local Pro membership checks; server-validated features may still require a subscription. |

---

## Y-Connect (jp.co.yamahamotor.yamahamotorcycleconnect.sccu)

**Supported versions:** `3.9.0`

| Patch | Details |
|---|---|
| **Enable Debuggable** | Sets android:debuggable="true" on the application element in AndroidManifest.xml. |
| **Inject Frida Gadget** | Embeds libfrida-gadget.so (arm64-v8a) and its config into the APK and loads it in SccuApplication.onCreate().<br><sub>Options: Frida Version, Local Frida Gadget Path, Listen Address, +2 more</sub> |
| **Optional Permissions** | Makes all blocking runtime permission checks optional so Y-Connect features remain usable when permissions are denied. |

---
