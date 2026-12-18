# KazeXor REA Patch Compatibility Baseline Report

Generated: 2026-12-17 15:44 UTC

> Static cross-reference of KazeXor Kotlin patch class descriptors against each app's new stock APK DEX symbol table.
> **Note:** Static symbol presence is necessary but not sufficient for runtime compatibility; real-device validation is tracked separately.

| # | App | Baseline Version | Patch Files | Referenced Classes Matched | Missing Unique Classes | Risk |
|---:|---|---|---:|---:|---:|---|
| 1 | **1.1.1.1 WARP** | `6.38.12` | 3 | 7/7 | 0 | `LOW` |
| 2 | **Booking** | `71.8.1` | 3 | 11/12 | 1 | `MEDIUM` |
| 3 | **Duolingo** | `6.109.5` | 3 | 32/33 | 1 | `MEDIUM` |
| 4 | **Facebook** | `591.1.0.61.56` | 3 | 23/25 | 2 | `MEDIUM` |
| 5 | **Facebook Lite** | `543.0.0.6.108` | 10 | 4/4 | 0 | `LOW` |
| 6 | **Google Maps** | `26.50.01.1037654286` | 9 | 4/4 | 0 | `LOW` |
| 7 | **Google Photos** | `8.4.0.1038368332` | 13 | 3/3 | 0 | `LOW` |
| 8 | **Instagram** | `459.0.0.47.68` | 25 | 4/4 | 0 | `LOW` |
| 9 | **Locket Widget** | `2.5.2` | 180 | 16/71 | 8 | `HIGH` |
| 10 | **Messenger** | `590.0.0.61.199` | 120 | 109/109 | 0 | `LOW` |
| 11 | **Netflix** | `9.96.1 build 16 74920` | 66 | 11/11 | 0 | `LOW` |
| 12 | **Reddit** | `2026.50.0` | 3 | 8/8 | 0 | `LOW` |
| 13 | **SoundCloud** | `2026.12.04-release` | 3 | 27/27 | 0 | `LOW` |
| 14 | **Spotify** | `9.2.8.2987` | 23 | 15/15 | 0 | `LOW` |
| 15 | **Threads** | `459.0.0.50.69` | 3 | 18/21 | 3 | `MEDIUM` |
| 16 | **Tinder** | `17.47.0` | 3 | 18/18 | 0 | `LOW` |
| 17 | **Waze** | `5.30.0.0` | 3 | 8/8 | 0 | `LOW` |
| 18 | **Zalo** | `26.12.02` | 153 | 184/184 | 0 | `LOW` |

## Patches Flagged for Next-Phase Upgrade Review

### Booking (`com.booking` · `71.8.1`)
- Missing/renamed class reference: `com.facebook.appevents.AppEventsLogger`

### Duolingo (`com.duolingo` · `6.109.5`)
- Missing/renamed class reference: `com.appsflyer.AppsFlyerLib`

### Facebook (`com.facebook.katana` · `591.1.0.61.56`)
- Missing/renamed class reference: `com.facebook.ads.AudienceNetworkActivity`
- Missing/renamed class reference: `com.facebook.notifications.badging.AppBadgingInitializer`

### Locket Widget (`com.locket.Locket` · `2.5.2`)
- Missing/renamed class reference: `com.facebook.react.bridge.Promise`
- Missing/renamed class reference: `com.facebook.react.bridge.ReactMethod`
- Missing/renamed class reference: `com.facebook.react.bridge.ReadableMap`
- Missing/renamed class reference: `com.locket.Locket.CameraConfig.CameraConfigModule`
- Missing/renamed class reference: `com.locket.Locket.DailyReminder.DailyReminderModule`
- Missing/renamed class reference: `com.locket.Locket.NotificationHandler`
- Missing/renamed class reference: `com.margelo.nitro.core.Promise`
- Missing/renamed class reference: `io.invertase.firebase.storage.ReactNativeFirebaseStorageModule`

### Threads (`com.instagram.barcelona` · `459.0.0.50.69`)
- Missing/renamed class reference: `com.facebook.browser.lite.BrowserLiteActivity`
- Missing/renamed class reference: `com.facebook.browser.lite.BrowserLiteInMainProcessActivity`
- Missing/renamed class reference: `com.instagram.inappbrowser.activities.IgInAppBrowserActivity`

