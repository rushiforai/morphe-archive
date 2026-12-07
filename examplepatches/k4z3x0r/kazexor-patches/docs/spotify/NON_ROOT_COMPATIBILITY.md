# Spotify X0R — Non-Root Production Compatibility Architecture & Verification

## 1. Non-Root Production Guarantee

Every single one of the **44 Spotify X0R patches** is engineered from the ground up to install and run normally on **stock, locked-bootloader, non-rooted Android devices (Android 8.0 API 26 through Android 17 API 37)** with:

- **Zero** root (`su`, Magisk, KernelSU, APatch) requirement
- **Zero** external hooking frameworks (LSPosed, Xposed, Frida, Zygisk)
- **Zero** privileged helper apps, system partition writes, or SELinux modifications
- **Zero** runtime ADB or computer connection needed
- **Zero** legacy `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE` permissions (uses Android Storage Access Framework `ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT` for JSON backups and `.ttf`/`.otf` custom fonts)

## 2. Static Compile-Time & Test-Time Enforcement

`patches/src/test/kotlin/app/zaxor/patches/spotify/SpotifyExtensionSyncTest.kt` fails `:patches:test` immediately if any Java extension file or Kotlin patch file under `extensions/spotify` or `patches/.../spotify` introduces:
- Root/shell tokens (`su -c`, `/system/bin/su`, `Runtime.getRuntime().exec`)
- DRM / piracy / paywall / ad-bypass / security-bypass tokens (`ProductStateProto`, `AccountAttributes`, `MuteAudioAds`, `DisableAdBreaks`, `HidePlayerAds`, `HideAdViews`, `HideAdSections`, `BlockPopupAds`, `HidePremiumTab`, `PlayerAdCards`, `allowAudioPlaybackCapture`, `ALLOW_CAPTURE_BY_NONE`, `CertificatePinner`, `HostnameVerifier`, `libpmshim`, `RootBypass`, `SignatureSpoof`, `EmulatorBypass`, `disallowTogglingShuffleReasons`, `disallowPeekingNextReasons`)
- Hardcoded obfuscated `Lp/*` class descriptors

In addition, `:patches:checkAndroidApi` (`AnimalSniffer` against Android API 26 signatures after D8 desugaring) verifies zero post-API-26 unguarded JDK/Android calls.

## 3. Android 13–17 Platform Hardening

| Platform Behavior | How Spotify X0R Complies |
|---|---|
| Android 13+ `Context.RECEIVER_NOT_EXPORTED` requirement | `SpotifyPlaybackExtras.registerNoisyGuard()` branches on `Build.VERSION.SDK_INT >= 33` and passes `Context.RECEIVER_NOT_EXPORTED`. |
| Android 14–15+ SAF scoped storage | `SpotifySettingsActivity` uses `Intent.ACTION_CREATE_DOCUMENT` / `Intent.ACTION_OPEN_DOCUMENT` for `.json` backup/restore and `.ttf`/`.otf` font loading. |
| Android 11+ package visibility for Android Auto hosts | `AndroidAutoSupportPatch` (opt-in) declares targeted `<queries>` (`androidx.car.app.CarAppService`, `android.media.browse.MediaBrowserService`) with zero broad `QUERY_ALL_PACKAGES`. |
| Side-by-side coexistence with stock Spotify | `ChangePackageNamePatch` rewrites package ID, custom `<permission>` declarations/references, non-prefixed authorities (e.g., `com.spotify.mobile.android.mediaapi`), and `@string/` authorities in `res/values/strings.xml`, and `SpotifyRuntime.registerDynamicShortcut()` scopes its shortcut intent via `intent.setPackage(context.getPackageName())`. |
| Crash resilience without root log access | `SpotifyRuntime.initCrashGuard()` tracks consecutive early exits (<8s) and auto-enables **CrashGuard Safe Mode** on strike 3 so the user can always recover cleanly in-app. |

## 4. Genuine Non-Root Verification Summary

- **Genuine Non-Root Android 12 Environment (`127.0.0.1:16544`, `ASUS_AI2205_A`, `ro.build.tags=release-keys`, `ro.debuggable=0`, `su` absent)**:
  - Verified clean sideload installation, `cmd package compile -m verify -f` ART DEX verification, cold launch, Cosmos `PlayerBridge` runtime attachment (`cx51`), localized `ShortcutManager` dynamic shortcut registration, cold-start deep link `zaxor-spotify://settings`, pure VI/EN Control Hub & 3-way language switching, diacritic-free search, **10/10** interactive sub-modals, atomic toggle persistence across `am force-stop`, lifecycle torture, and 0 fatal/VerifyError/ANR/WindowLeaked logcat audit across **Config B (All-43 on `com.spotify.music`)** and **Config A (Default-23 on `com.spotify.music`)**.
- **Physical ARM64 Hardware Verification (`49d8c506`, Xiaomi 12T Pro `22081212G`, Android 15 SDK 35, 120Hz AMOLED)**:
  - Verified side-by-side clone installation of **Config C (All-44, `com.spotify.music.x0r`)** alongside pre-existing `com.spotify.music` (`9.2.4.2659`, verified 100% untouched before & after), ARM64 ART verification, floating `X0R` pill rendering on `SpotifyMainActivity`, all **10/10** interactive Studio modals, Cosmos `PlayerBridge` attachment, and disk-verified `SharedPreferences` persistence (root-assisted diagnostic only; runtime uses zero root).
- **Exact APK SHA-256 bindings and pass/fail evidence**: see [`TEST_RESULTS.md`](TEST_RESULTS.md).
