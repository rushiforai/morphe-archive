# Discord X0R (`com.discord`) — Upstream Research & Technical Architecture

## 1. Target Stable APK Verified Baseline

- **Package:** `com.discord`
- **Official Stable Version:** `356.11 - Stable` (`versionCode: 356011`, `minSdk: 26`, `arm64-v8a`)
- **APK Structure:** Split XAPK (`com.discord.apk` + `config.arm64_v8a.apk` + `config.en.apk` + `config.xxhdpi.apk`), `3` DEX files (`classes.dex`..`classes3.dex`) + `46,642,880 B` Hermes Bytecode v98 (`HBC98`) JS bundle (`assets/index.android.bundle`, `142,021` functions, 20-byte SHA-1 trailer)
- **Verified Official Signing Certificate SHA-256:** `3c39d23c910cc3a02d73ef935eb5e3866bb864f4d2e99a3501c586464f8bfa113`
- **APK Acquisition & Verification:** Official Discord stable release verified via `apksigner verify` and certificate fingerprint match prior to any patching.

## 2. Upstream Ecosystems Investigated (All Verified GPL-3.0)

| Upstream Repository | License | Scope Inspected | Key Engineering Insights Adopted / Improved |
| :--- | :--- | :--- | :--- |
| **Kevz-ozz/Bettercord-Patches** (`355.10 - Stable`, 170 patches) | GPL-3.0 | HBC98 parser/injector, `FileModule` bridge, native privacy/media/GIF hooks | Dynamic HBC98 prelude injection, `FileModule.moveFile` native<->JS promise bridge, `FastImageViewManager` GIF pause hook, `AudioPlayerModule.pauseCurrentPlayer` background media |
| **fyfixCOM/fifix** (`355.10 - Stable`, 191 patches) | GPL-3.0 | Hermes runtime modules, UI cleanup, voice/chat QOL | Zero-hardcoded-Metro-ID export matching strategy, voice call timers, message split pacing, snowflake decoding |
| **VenusIsJaded/Venus-Patches** (`351.11 - Stable`, 79 patches) | GPL-3.0 | `BackgroundMedia`, `NativeFileModule`, `Passkey` re-sign hint, HBC pinning | `FileModule.moveFile` prefix protocol, `RP ID cannot be validated` Passkey UX hint, OTA bundle pin pattern |
| **JAPofc/japatch** (`351.11 - Stable`, 99 patches) | GPL-3.0 | Native telemetry/Sentry/JankStats/AppsFlyer blockers | Native DEX structural neutering of Sentry, JankStats, InstallReferrer, and `AppsFlyerLib` |
| **lildanlid1/Cordly** (`351.11 - Stable`, 79 patches) | GPL-3.0 | AMOLED dark theme, privacy link cleaner, quiet replies | Quiet reply default, tracking param removal, OLED surface token overrides |

## 3. Core Architectural Upgrades Unique to Discord X0R

1. **Zero Hardcoded Metro Module IDs (Forward-Compatible to `356.11+`):**
   - Upstream Discord patchers frequently break on every minor version bump because they hardcode numeric Metro module IDs (e.g., `1149`, `5532`, `2068`).
   - Discord X0R's `bootstrap.js` wraps `global.__d` dynamically, discovers `NativeFileModule` (`moveFile` + `readAsset`/`fileExists`/`removeFile`), Flux dispatchers, message senders, and URL openers strictly by behavioral export signatures, and uses pure 7-bit ES5 ASCII syntax (zero BigInt literals) wrapped in an HBC98 fail-open `Catch` block!
2. **Dynamic HBC98 Bytecode Engine (`DiscordHbcEngine.kt`):**
   - Parses HBC98 headers, string tables, overflow string tables, and function headers dynamically (zero hardcoded file offsets!), strips/recomputes the exact 20-byte SHA-1 trailer, clears scratch registers `r10..r16`, applies proper 24-bit function size masking (`word0 and 0xffffff`), and performs atomic temp-file replacement inside `rawResourcePatch.finalize`.
3. **Pre-`ContentProvider` Early Lifecycle Hook (`attachBaseContext`):**
   - `MainApplication.attachBaseContext(Context)` runs before `SentryInitProvider.onCreate()`, and `DiscordSettings` initializes `APPLIED_FEATURES`/`BUILD_DEFAULTS` strictly above `static {}` so early telemetry blockers never throw `ExceptionInInitializerError` or leak cold-start events.
4. **Universal ARM64 + `x86_64` libhoudini Native Loading (`extractNativeLibs="true"`):**
   - Split-APK mergers default `extractNativeLibs="false"`, causing React Native `SoLoader`'s `DirectApkSoSource` to fail on translated `x86_64` hosts looking for `lib/x86_64`. Setting `android:extractNativeLibs="true"` resolves native DSO loading cleanly on both real ARM64 phones and non-root `x86_64` Android 12 devices.
5. **Strict Non-Root & Ethical Policy Boundary:**
   - Zero paid-Nitro / entitlement / stream-quality / soundboard / Spotify-premium bypasses.
   - Zero ToS-abuse account-risk features (`platformSpoof`, `silentEdit`, `silentDelete`, `bypassSlowmode`, `fakeDeafen`, `noTyping`, `noDelete`, `fastDeleteChannels`).
   - Enforced automatically by `DiscordExtensionSyncTest` on every build.
