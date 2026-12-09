# Messenger Morphe Patches

## Overview
- Morphe patch bundle targeting **Messenger** (`com.facebook.orca`) `589.0.0.118.98` (standalone APK).
- Structure mirrors `facebook-morphe-patches` under package `app.msgpatches`.
- 6 default-on patches:
  - `Remove QuickSnap` (`messenger/quicksnap/RemoveQuickSnapPatch.kt`)
  - `Hide inbox and thread promotions` (`messenger/ads/promotions/HidePromotionsPatch.kt`)
  - `Hide business and marketing ads` (`messenger/ads/marketing/HideMarketingAdsPatch.kt`)
  - `Block ad telemetry` (`messenger/ads/telemetry/BlockAdTelemetryPatch.kt`)
  - `Disable Audience Network` (`messenger/ads/audiencenetwork/DisableAudienceNetworkPatch.kt`)
  - `Install beside Meta's apps` (`messenger/coexist/InstallBesideMetaAppsPatch.kt`, sharing `app.justalurker.*` permission prefix with `facebook-morphe-patches`)

## Build & Validation
- Android SDK is configured in `local.properties` (`E:\AndroidSDK`).
- Build patches:
  ```powershell
  .\gradlew.bat buildAndroid --no-daemon
  ```
- Validate with Morphe Desktop CLI (`--validate`) against `apks/com.facebook.orca_589.0.0.118.98-347826075_minAPI28(arm64-v8a)(nodpi)_apkmirror.com.apk`.
- Check `apks/`, `*.apk`, `*.apkm`, `morphe-signing.key`, `local.properties` are never committed.
