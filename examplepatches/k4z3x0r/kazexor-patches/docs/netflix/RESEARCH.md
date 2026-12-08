# Netflix (`com.netflix.mediaclient`) — Engineering Research & Feature Parity Matrix

> **Target Verified Baseline:** `9.95.0 build 3 74918` (`netflix-9.95.0-74918.apks`, SHA-256 `CFF08A3063AE3D018F3E393B7EE6A8D44F0BA38B5960C6BFCE6B8FFA9023B362`, `minSdk = 28`, `arm64-v8a`)
> **Latest Official Stable Discovered:** `9.96.0 build 7 74946` / `build 10 74962` (listed as experimental targets in `NetflixConstants.kt`; structural hooks engineered for 9.88–9.96+ resilience)
> **Total Shipped Modular Patches:** **68 patches** (`67` synced features in `NetflixPatchFeature` + `NetflixSettingsMenuPatch`)

## 1. Upstream & Ecosystem Source Inventory

| Source Repository | License | Inspected State | Features Accounted For |
| :--- | :---: | :--- | :--- |
| `semicoloncolonel/mobile-morphe-patches` | GPL-3.0 | Full inspection | `BypassTamperProtection` (`libnfkill.so`), `AutoSkip`, `BackgroundPlayback`, `DisableAutoplay`, `DisablePauseTimeout`, `EnablePictureInPicture`, `KeepBrightness`, `HiddenCategories`, `RespectRotationLock` (**PORTED & IMPROVED**) |
| `k4z3x0r/kazexor-patches` (Original R&D) | GPL-3.0 | Current Wave 6 (`60` patches) | `SkipAds`, `HidePauseAds`, `RemoveNavTabs` (+ Games tab), `HideGamesRows` + `DeclutterHomeFeed` (LoMo + Compose Pinot), `AmoledDarkTheme`, `BlockTelemetry` (9.95+ `@Keep` `ErrorLogger`/`MonitoringLogger` + CLv2 `EnumC10835ekp` + Bugsnag `RootDetector`), `HideDeviceIdentifiers` (selective `Settings.Secure` + Wi-Fi/Cellular/VPN/GAID/Carrier), `UnlockCodecsAndHdr`, `OfflineDownloadTweaks`, `PlayerSwipeGestures`, `HorizontalSwipeSeek`, `PlayerTouchLock`, `WatchTimeGuard`, `NetflixAppLock` (BiometricPrompt API 29+), `PlayerABLoop`, `CinemaNightFilter` + OLED Blackout, `AudioVolumeBoost` + Night DRC, `CustomSubtitleStyle`, `ExpandedPlaybackSpeed`, `CustomHoldSpeed`, `CustomSeekStep`, `PreferredLanguage`, `UnlockCatalogLanguages`, `AutoSelectProfile`, `NetworkProxy`, `SanitizeShareLinks`, `AppRefreshRate`, `BlockUmaPopups`, `BlockPromoNotifications`, `HideRatingPrompt`, `DisableSmartDownloads`, `MuteFeedTrailers`, `SkipStartupSplash`, `DisableHapticFeedback`, `CustomControlsTimeout`, `PlayerOrientation`, `AllowScreenshots`, `BypassForcedUpdate`, `BypassSslPinning`, `EnableSplitScreen`, `CustomAppName`, `DisablePlayStoreUpdates` |

## 2. Explicit Scope & DRM Compliance Boundary

- **Preserved 100% Untouched:** Widevine L1/L3 CDM (`MediaDrm`), hardware-protected video surfaces (`SurfaceView.setSecure`), MSL/account authentication, subscription billing, and server-side entitlement checks.
- **Zero Root / Zero External Frameworks:** All 60 patches operate 100% within the standard Android application sandbox (API 28+ / Android 9–16).
