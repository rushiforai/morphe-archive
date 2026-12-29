## 1.6.0 (2026-12-29)

- Added support for **JumpJump VPN 3.6.6** (`versionCode 366`) alongside **3.6.5** (`365`).
- Replaced hardcoded `libgojni.so` offsets in **Verify bypass & no timeout** and **Custom package name** with dynamic ELF + Go `.gopclntab` symbol resolution and instruction-signature lookup for `ProxyService.checkRunTimeRoutine`. Fixed a Go `GCData` corruption bug (`9 → 1,117` pointer bits) by embedding the cert summary and package name inline right after `ret`/`bx lr` inside `(*CertInfo).String` and `x_sdk/utils.getPackageName`, leaving `.rodata`, `.data.rel.ro`, `.gopclntab`, `.noptrdata`, and `.data` untouched (`gcdata bits: 9 → 9`).
- Replaced hardcoded obfuscated `vpn/service/h` method/field names in **Unlock features & strip prompts**, **Quick Settings tile**, **VPN status notification**, and `stopVpn` reflection with signature-based resolution across `3.6.5` and `3.6.6`.
- Added auto-detected `libapp.so` offset profiles (`3.6.5` and `3.6.6`) for **Clean Home & Settings UI** and **Hide Account section**.
- Generalized **MOD version label** description and the **Mod info** dialog header so both display the installed host version dynamically (e.g. `3.6.6 MOD`).
- Fixed first-launch language selection so **Skip onboarding screens** matches the phone's default locale (instead of forcing English), and updated **Mod info**, `HomeBadge`, and VPN notification copy to follow JumpJump's in-app language changes live.
- Added a prominent **Telegram channel (`@naxworks`)** banner card near the top of **Mod info** (highlighted when update checks fail) and a dynamic Telegram launcher shortcut.
- Added **`armeabi-v7a` (32-bit ARM)** support for **JumpJump VPN 3.6.6** across `GoElfResolver`, **Verify bypass & no timeout**, **Custom package name**, **Clean Home & Settings UI**, and **Hide Account section** (handling dual ARM32 LLD `.gopclntab` text bases and Go ABI0 stack stubs).
- Trimmed bundled `geosite.dat` from `8.29 MiB` to `1.11 MiB` (retaining `ir`, `private`, `ads`, and `category-ads`; removing duplicate `CATEGORY-IR` and unused categories) and updated Xray ad-blocking to include `geosite:category-ads` alongside `geosite:ads`.
- Hardened `IranRoutingRewriter` for Xray & Sing-box: accurate catch-all detection (including JumpJump's split `proxy-tcp`/`proxy-udp` `port: "0-65535"` Xray rules and appending when Sing-box has no catch-all), per-entry deduplication across split rules, `regexp:` case preservation, per-node error isolation, `IPOnDemand` preserved for Xray, and verified `transform(transform(config)) == transform(config)`.
- Hardened **Custom DNS & LAN bypass** with `parseCanonicalIpv4Dns` (rejects unspecified, loopback, link-local, multicast, reserved/broadcast, and leading-zero octets before deduplication).
- Added optional **Low-RAM & performance tuning** patch (`default = false`). Kept `GOGC`/`GOMEMLIMIT`/`GOMAXPROCS` defaults blank after confirming Go `1.26.12` Android `c-shared` startup passes `envv=NULL` to `runtime.goenvs_unix()`; `EnableImpeller=false` (Skia) remains opt-in (N=5 median on SD855: `561 → 485 ms` cold start and `-6` threads, at `+19.3 MiB` RSS and `+21.8%` CPU ticks).
- Hardened **VPN status notification** (`lookupEgressIp` option, default `true`, no raw IP/city in Logcat) with a thread-safe `VpnNotificationReceiver.Controller` (shared `AtomicInteger` op generation invalidated on both `Stop` and `Restart`, synchronized final check + start, cancellable stale callbacks, single-shot `PendingResult.finish()`, and abort on 5s monotonic timeout without spawning a duplicate service).
- Hardened **Quick Settings tile** with atomic cross-process state (`files/jj_vpn_state`, independent of the notification patch), combined with own-service liveness and `TRANSPORT_VPN`, live `NetworkCallback`, `TileService.requestListeningState()`, and `1200ms` rapid-tap debounce.
- Non-VPN debloat & safety pass: replaced `WebSettings.getDefaultUserAgent` with a static `Build.*` UA string, removed `WorkManager`/`Room`/`EmojiCompat`/`Picasso`/`ActionBroadcastReceiver` and `flutter_inappwebview_android` (including all 5 manifest activities), stubbed `FirebaseAnalytics` and `Crashlytics` (added `didCrashOnPreviousExecution: false`, kept `didReinitializeFirebaseCore` & `getPluginConstantsForFirebaseApp` intact) while keeping **Firebase Remote Config** (`jj_xconfig_urls`) alive, kept `webview_flutter` (CAPTCHA/Privacy/Terms), `share_plus`, and `NOTICES.Z`, replaced the ad PNG stub with a valid 68 B transparent `RGBA(0,0,0,0)` PNG, disabled `FileLogger`, `adxServiceStart`, and `apiCallLoggerStart`, upgraded `StartupHelper.scrubResiduals()` to `SCRUB_VERSION = 3` (adding `no_backup/androidx.work.workdb*` + lifecycle cleanup of Dart's `last_app.log` on `onActivityStopped`/`onDestroy`), and added `DexDependencyResolver` (11-category root-reachability BFS + inheritance closure, rescuing 200 transitive deps incl. `org.apache.tika` for `file_picker`; restored the 4 `org/apache/tika/` metadata/MIME resources, `51 KiB` compressed). Result on `3.6.6`: `62,806` of `83,026` classes removed (`-75.6%`, 1 DEX dropped vs `1.5.0`), `0` broken `superclass`/`interface` refs, `126.88 MiB` (`arm64`) / `118.01 MiB` (`armv7`).
- Throttled `HomeBadge` `PixelCopy` checks (buffer reuse, drag skip, 600 ms touch throttle, pause on focus loss) and fixed `MOD` pill visibility after auto-returning from `Connecting...` to Connected Home.
- Added `scripts/repack_deflated.py` (`extractNativeLibs=true` + deflate-6 `.so`, `zipalign -f -P 16 4`, hardened AXML `<application>` parser, mandatory `--keystore`/`--ks-alias`/`--expected-sha256` with `env:` passwords and no debug keystore fallback).

## 1.5.0 (2026-12-26)

- Added **VPN status notification** patch: silent persistent v2rayNG-style notification showing the **real exit IP**, **localized country/city location** (6 languages), winning node protocol, elapsed timer, tap-to-open, **Stop** and **Restart** actions, plus Android 13+ `POST_NOTIFICATIONS` permission & one-time prompt.
- Added routing patch options in Morphe Manager: toggle ad-domain blocking (`blockAds`), add custom direct domains (`customDirectDomains`), and add custom blocked domains (`customBlockedDomains`), plus duplicate-safe sing-box rule injection.
- Expanded Android 13+ tunnel exclusions to cover CGNAT/Tailscale (`100.64.0.0/10`), link-local (`169.254.0.0/16`), and multicast/mDNS/Cast (`224.0.0.0/4`) alongside RFC1918 LAN subnets.
- Localized Quick Settings tile status labels (`Connected` / `Disconnected` / `Connecting…`) in all 6 languages.
- Upgraded the Iran app bypass preset to safely merge newly added defaults for existing Bypass VPN users without overwriting custom edits.
- Refreshed Mod Info dialog with crisp vector GitHub & Telegram icons, installed patches list, once-per-version release notes, and `MOD ↑` / `MOD •` indicators.

# Changelog

[فارسی](CHANGELOG.fa.md) · [Installation](README.md) · [Technical history through 1.4.0](docs/release-history.md)

## [1.4.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.3.1...v1.4.0) (2026-12-25)

Choose two tunnel DNS servers and access your LAN on Android 13+. The Iran preset grew from 21 to 48 apps. New routing rules send Iranian domains, Iranian IPs and private addresses outside the VPN and block listed ad domains.

Mod Info moved to a centered dialog. Removing unused libraries and replacing routing data saved 32.4 MiB in the measured build. Fixed crashes during disconnect and version lookup.

## [1.3.1](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.3.0...v1.3.1) (2026-12-24)

Kept the original launcher name by default and corrected the APKM download information.

## [1.3.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.2.2...v1.3.0) (2026-12-24)

Added a custom icon and package name for side-by-side installation.

## [1.2.2](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.2.1...v1.2.2) (2026-12-24)

Fixed a false disconnect warning on first launch and refreshed the MOD button and info panel.

## [1.2.1](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.2.0...v1.2.1) (2026-12-23)

Restricted the MOD button to Home and removed the experimental theme picker.

## [1.2.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.3...v1.2.0) (2026-12-23)

Added a top-bar MOD button and four experimental themes.

## [1.1.3](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.2...v1.1.3) (2026-12-23)

Synced the update indicator and added a one-tap link to Morphe.

## [1.1.2](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.1...v1.1.2) (2026-12-23)

Mod Info began following the per-app language on Android 13+.

## [1.1.1](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.0...v1.1.1) (2026-12-23)

Added a shortcut to Morphe Manager for updates and made the MOD label interactive.

## [1.1.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.0.0...v1.1.0) (2026-12-23)

Added GitHub release checks and shortened the in-app notes.

## 1.0.0 (2026-12-23)

First Morphe release for JumpJump 3.6.5, with localized notes, launcher shortcuts, a Quick Settings tile, server filtering and optional account hiding.
