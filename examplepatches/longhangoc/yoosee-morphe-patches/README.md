<h1 align="center">Yoosee Morphe Patches</h1>

<p align="center">
  Morphe patches for Yoosee (<code>com.yoosee</code>) with ad &amp; promo blocking, UI cleanup, camera enhancements, privacy hardening, fast startup, Morphe MicroG-RE support, and a bilingual in-app Mod Settings menu.
</p>

<p align="center">
  <a href="https://github.com/longhangoc/yoosee-morphe-patches/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/longhangoc/yoosee-morphe-patches?display_name=tag&label=Release&style=for-the-badge"></a>
  <a href="https://github.com/longhangoc/yoosee-morphe-patches"><img alt="Total downloads" src="https://img.shields.io/github/downloads/longhangoc/yoosee-morphe-patches/total?label=Downloads&style=for-the-badge"></a>
  <a href="https://morphe.software/add-source?github=longhangoc/yoosee-morphe-patches"><img alt="Add to Morphe" src="https://img.shields.io/badge/Morphe-Add%20Source-00A8FF?style=for-the-badge"></a>
  <a href="https://github.com/longhangoc/yoosee-morphe-patches"><img alt="GitHub stars" src="https://img.shields.io/github/stars/longhangoc/yoosee-morphe-patches?style=social"></a>
</p>

## Overview

Yoosee Morphe Patches is a public Morphe source for Yoosee (<code>com.yoosee</code> <code>6.48.1</code>). It removes third-party ads, first-party promotional banners and popups, expired Cloud/4G badges, camera watermarks, background telemetry, and startup ad SDK overhead — while adding **Morphe MicroG-RE** support for Google Sign-In.

Every feature can be toggled individually from the built-in **Yoosee Mod Settings** (`Cài đặt Yoosee Mod`) dialog inside the app's *Me* / Settings screen, styled to match Yoosee's native UI and automatically localized in **Vietnamese &amp; English**.

## Included Patches

### Ad &amp; Promotion Blocking

Remove both third-party ad networks (AdMob, AppLovin, Pangle, TopOn, Bigo) and Yoosee's internal marketing banners, floating widgets, and fullscreen dialogs.

<details>
  <summary><code>Block Yoosee Ads</code></summary>

  Intercepts ad slot resolution in <code>GwAdManager.getPositionId(GwellAdType)</code> to block Splash, Banner, and Floating Banner ads. Rewarded video ads (<code>GwellAdType.INTEGRAL_INCENTIVE_AD_TYPE</code>) are controlled separately and remain enabled by default so optional reward flows still work.

  Also hides the H5 / Mall tab (<code>GwAdManager.isShowH5Ad()</code> and <code>ll_mall</code>) and the <code>FreeAdButton</code> widget.
</details>

<details>
  <summary><code>Block Yoosee Promo Banners &amp; Popups</code></summary>

  Clears first-party promotional content served by <code>NoticeMgrApiImpl</code> (<code>SystemMessage</code>) without affecting camera alarm notifications:

  - <strong>List banners:</strong> home device list (top &amp; bottom), <em>Me</em> page carousel, event page, and monitor event/float banners.
  - <strong>Single &amp; floating promos:</strong> corner floating promo icons (e.g., annual plan badges) and main head banners.
  - <strong>Fullscreen popups:</strong> AI upsell, community, and gift promotion dialogs (<code>getMainNotice</code>, <code>getPushMainNotice</code>).
</details>

### UI Cleanup &amp; Camera Experience

<details>
  <summary><code>Clean Yoosee UI</code></summary>

  Declutters the main screens while keeping core camera controls intact:

  - Hides expired/inactive Cloud &amp; 4G badges (<code>Expired</code> / <code>Inactive</code>) on every camera card via <code>DeviceFunctionView</code>.
  - Collapses promotional cards on the <em>Me</em> tab (Equity Services, My Orders, SVIP, and Coins).
  - Optional toggle (off by default) to hide the top-right support / AI assistant headset icon.
  - Stops automatic clipboard scanning on app foreground (<code>ClipboardContentProcessor</code>) and suppresses spurious <code>Operation failed(10901050)</code> toasts.
</details>

<details>
  <summary><code>Yoosee Camera &amp; Player Enhancements</code></summary>

  - <strong>Remove Yoosee watermark:</strong> returns an empty watermark filter in <code>WaterMarkConfig</code> so camera snapshots and recordings stay clean.
  - <strong>Keep screen awake:</strong> applies <code>FLAG_KEEP_SCREEN_ON</code> automatically on live monitor and playback screens.
  - <strong>Allow screenshots everywhere:</strong> clears <code>FLAG_SECURE</code> across activities via <code>ActivityLifecycleCallbacks</code>.
  - <strong>Hardware Video Decoding &amp; QPlayer:</strong> Hardware Decode hooks <code>DebugApiImpl.getEncodeDecodeOption()</code> (read by <code>LivePlayer</code> &amp; <code>SDPlaybackPlayer</code>) for smoother playback and lower CPU/heat; QPlayer syncs with <code>DebugKeyValueKit</code>.
</details>

### Privacy &amp; Performance

Reduce startup delay, RAM usage, battery drain, and unnecessary analytics uploads.

<details>
  <summary><code>Block Yoosee Ad &amp; Sensors Tracking</code></summary>

  Stops periodic ad telemetry uploads (<code>GwAdManager.uploadAdData()</code>), SensorsData event tracking (<code>SensorsDataAPI.track(String, JSONObject)</code>), Firebase Analytics events (<code>FirebaseAnalytics.logEvent(String, Bundle)</code>), and Tencent Bugly crash report initialization (<code>CrashReport.initCrashReport(...)</code>).
</details>

<details>
  <summary><code>Yoosee Fast Start</code></summary>

  Optimizes cold launch speed and memory usage:

  - Removes 5 third-party ad/telemetry auto-init entries from <code>AndroidManifest.xml</code> (<code>AppLovinInitProvider</code>, <code>VungleProvider</code>, <code>BigoAdsProvider</code>, <code>FlyProvider</code>, and Unity <code>AdsSdkInitializer</code>) that normally run before <code>Application.onCreate()</code>.
  - Removes the forced <code>500ms</code> splash screen hold in <code>LogoActivityVM</code>.
  - Skips <code>GwAdSdk.init(Context, GwAdConfig)</code> when ad blocking and fast startup are enabled.
</details>

<details>
  <summary><code>Disable Yoosee App Updates</code></summary>

  Blocks in-app update checks and update dialogs in <code>AppUpdateApiImpl</code> (<code>checkAppUpdate</code>, <code>appUpdateWithAppUpdateDialog</code>, <code>shouldCheckNeedUpdate</code>) so updates do not overwrite the patched APK.
</details>

### Settings &amp; Google Services

<details>
  <summary><code>Yoosee Mod Settings</code></summary>

  Required base patch that initializes <code>SharedPreferences("morphe_yoosee_mod")</code> in <code>YooseeApplication.onCreate()</code>, adds a native-styled <strong>Yoosee Mod Settings</strong> row (with current mod version <code>v1.4.2</code>) right above <em>About</em> in <code>SettingFrag</code> (plus a fallback long-press shortcut on the Settings gear icon), opens a full-screen Yoosee-native settings page with custom blue pill switches and <code>@longhangoc</code> GitHub credits, and automatically translates Yoosee's internal Chinese <strong>Debug</strong> screen (<code>ComposeDebugActivity</code>, its <code>CommonDialogX</code> Restart/Relogin dialogs, and legacy <code>DebugActivity</code>) into <strong>Vietnamese &amp; English</strong> following the app locale.

  All <strong>20 toggles</strong> inside the dialog (saved instantly on switch):

  - <strong>Ads &amp; Promotions</strong>
    - Block ads (Splash &amp; Banner) — default: <code>ON</code>
    - Hide promo banners &amp; floating icons — default: <code>ON</code>
    - Block fullscreen promo popups — default: <code>ON</code>
    - Hide H5 / Mall tab — default: <code>ON</code>
    - Hide "Remove Ads" button (<code>FreeAdButton</code>) — default: <code>ON</code>
    - Block rewarded video ads — default: <code>OFF</code>
  - <strong>UI Cleanup</strong>
    - Hide "Expired" / "Inactive" badges — default: <code>ON</code>
    - Declutter Me tab (Equity Services, Orders, SVIP, Coins) — default: <code>ON</code>
    - Hide support headset icon — default: <code>OFF</code>
  - <strong>Camera &amp; Player</strong>
    - Remove Yoosee watermark — default: <code>ON</code>
    - Keep screen awake while viewing — default: <code>ON</code>
    - Hardware video decoding (<code>DebugApiImpl.getEncodeDecodeOption()</code>) — defaults to device behavior (ON on 64-bit, OFF on 32-bit-only)
    - Use QPlayer engine (<code>enable_q_player</code>) — synced with Yoosee player config
  - <strong>Privacy &amp; System</strong>
    - Fast start (skip 500ms splash hold &amp; ad SDK init on launch) — default: <code>ON</code>
    - Disable in-app updates — default: <code>ON</code>
    - Allow screenshots everywhere (clear <code>FLAG_SECURE</code>) — default: <code>ON</code>
    - Block ad telemetry uploads — default: <code>ON</code>
    - Block SensorsData tracking — default: <code>ON</code>
    - Block background tracking (Firebase &amp; Bugly) — default: <code>ON</code>
    - Hide error <code>10901050</code> &amp; disable startup clipboard auto-scan — default: <code>ON</code>

  Also includes automatic <strong>Vietnamese &amp; English</strong> localization for both Mod Settings and the internal Debug page, a native <strong>MicroG-RE status row</strong>, quick actions for Yoosee's internal <code>ComposeDebugActivity</code> (<strong>Debug</strong>), <strong>Reset</strong>, one-tap <strong>Restart</strong> in the top bar, and clickable <strong>About &amp; GitHub</strong> credit rows (<code>@longhangoc</code>).
</details>

<details>
  <summary><code>GmsCore support</code> <em>(on by default)</em></summary>

  Redirects Google Play Services &amp; Google Sign-In to <strong>Morphe MicroG-RE</strong> (<code>app.morphe.android.gms</code>) with signature spoofing using the verified original Yoosee SHA-1 (<code>e93f3b95893e95674539c033f012746e019465be</code>):

  - Routes Android 14+ (API 34+) AndroidX <code>CredentialManager</code> from the OS framework provider to <code>CredentialProviderPlayServicesImpl</code> so <code>GetSignInWithGoogleOption</code> binds to MicroG-RE's <code>IdentitySignInService</code>.
  - Bypasses <code>GoogleSignatureVerifier</code> and checks MicroG-RE availability in <code>GooglePlayServicesUtilLight</code>.
  - Hooks both Google Sign-In entry points (<code>com.jwkj.account.compose.thirdlogin.GoogleLoginStrategy</code> and <code>com.jwkj.impl_third.strategy.GoogleLoginStrategy</code>) to show a localized prompt with a direct link to download <a href="https://github.com/MorpheApp/MicroG-RE/releases/latest">Morphe MicroG-RE</a> if it is not installed.
  - Configurable <strong>Package name</strong> option (default: <code>app.morphe.com.yoosee</code> to install alongside the official app).
  - Rewrites GMS/C2DM permissions (including <code>com.yoosee.push.permission.MESSAGE</code>), actions, authorities, and <code>content://</code> URIs to avoid duplicate permission conflicts when installed alongside the official app.
</details>

## Supported Version

| App | Package | Target Version | Latest Mod Version |
| --- | --- | --- | --- |
| Yoosee | <code>com.yoosee</code> | <code>6.48.1</code> | <code>v1.4.2</code> |

## Install

Add this repository as a Morphe source:

- [Open in Morphe](https://morphe.software/add-source?github=longhangoc/yoosee-morphe-patches)
- Or manually add `https://github.com/longhangoc/yoosee-morphe-patches`

You can also download the latest prebuilt `.mpp` bundle directly from the [Releases](https://github.com/longhangoc/yoosee-morphe-patches/releases/latest) page and apply it with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager.

## Notes

- To use Google Sign-In in the patched app, install [Morphe MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases/latest) (`app.morphe.android.gms`) and sign in to your Google account there first. If it is missing, tapping Google Sign-In will display a prompt to download it.
- Both **Yoosee Mod Settings** (`Cài đặt Yoosee Mod`) and the internal **Debug** screen automatically switch between **Vietnamese** and **English** based on the app's language setting.
- Toggles save instantly; tap **Restart app** (`Khởi động lại app`) in the dialog footer to apply changes immediately.
- Server-verified paid features (Cloud Storage, AI subscriptions, Play Billing) cannot be unlocked client-side.

## Build

Requires **JDK 21+** and the **Android SDK** (`ANDROID_HOME`).

Build the Android patch bundle:

```bash
./gradlew :patches:buildAndroid
```

On Windows PowerShell:

```powershell
.\gradlew.bat :patches:buildAndroid
```

Regenerate patch metadata:

```bash
./gradlew generatePatchesList
```

Generated outputs:

- `patches/build/libs/*.mpp`
- `patches-list.json`
- `patches-bundle.json`

## License

Released under the [GNU General Public License v3.0](LICENSE).
