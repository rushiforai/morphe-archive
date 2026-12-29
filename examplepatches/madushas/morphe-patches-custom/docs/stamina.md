# Stamina patches

**App:** Stamina (`com.shuowang.stamina`) · **version 1.24.2** · versionCode `41` ·
minSdk 29 / targetSdk 36 · **split bundle** (`.apks`: base + `arm64-v8a` + 8 locale
and 5 density splits).

**Signer (SHA-256):** `59b07a8a60f81864b3992f4d30d5c6aa581f8b8c7e96708cee159802e41d7a31`
(DN `CN=Android, OU=Android, O=Google Inc.`) — APK Signature Scheme v3 only, plus a
Google Play SourceStamp.

Stamina is an Expo SDK 58 / React Native / Hermes app. Almost all business logic
lives in the Hermes bundle (`assets/index.android.bundle`, bytecode v99); the dex is
R8-obfuscated except for manifest components and a few library surfaces (PairIP,
the Facebook RN bridge, PostHog session replay, RevenueCat). Runtime config is the
plaintext `assets/app.config` asset read by `expo-constants`.

## Patches

| Patch | Default | What it does |
|---|---|---|
| **Bypass PairIP license check** | ✅ | Restores `com.shuowang.stamina.MainApplication` as the Application class and neutralises PairIP's licence/paywall/shutdown paths, so the app runs after Morphe re-signs it. |
| **Disable trackers** | ✅ | Disables Facebook auto events, manual event logging and advertiser-ID collection, neutralises PostHog session replay, points PostHog at a closed host, removes advertising-ID/AdServices/install-referrer permissions, and freezes Expo OTA updates. |
| **Debloat unused components** | ✅ | Disables the unused Amazon IAP fallback receiver/activity and drops `SYSTEM_ALERT_WINDOW`. Keeps `DETECT_SCREEN_CAPTURE` (expo-screen-capture requires it at startup). |
| **Morphe settings** | ✅ | Adds the shared native-themed Morphe settings screen (`HostMorpheSettingsActivity`) and launcher long-press `Morphe settings` shortcut. Stamina's settings UI is React Native JS with no native layout to inject a row into, so no FAB is shown on the main screen. Includes Telegram updates, pause, backup/restore and diagnostics. |

## PairIP

Stamina ships the **license-check-only** PairIP variant: `com.pairip.application.Application`
subclasses the real `MainApplication` and calls `LicenseClient.checkLicense(context)`
from `attachBaseContext`. There is no `VMRunner` / `SignatureCheck` /
`StartupLauncher` DEX VM and no `libpairipcore.so` in any split. The patch uses the
shared `pairIPManifestPatch` + `killPairIpFull` primitives: manifest class swap,
`LicenseActivity` and `CHECK_LICENSE` removal, `licenseCheckState = LOCAL_CHECK_OK`,
`performLocalInstallerCheck` forced true, repeated background checks off, and the
local error-dialog/shutdown paths no-oped. `requirePairIpLicenseCheck` fails the
build if any anchor disappears.

## Telemetry

- **Facebook (react-native-fbsdk-next):** manifest meta-data force
  `AutoLogAppEventsEnabled`, `AdvertiserIDCollectionEnabled` and `AutoInitEnabled`
  off; the login/share activities and token receivers are disabled; the RN bridge's
  event methods, user-data setters and advertiser/anonymous ID getters are no-oped.
  SDK initialisation is kept on purpose — removing it has hung other RN apps at the
  splash (see `docs/runna.md`).
- **PostHog:** every native session-replay `@ReactMethod` is no-oped (promises are
  resolved so JS never waits), and `posthogHost` in `assets/app.config` is rewritten
  to `http://127.0.0.1:9` so uploads/flags/surveys fail immediately. The API key is
  left intact because call sites call `.capture` on the client; blanking the key
  makes `usePostHog()` return null and is riskier.
- **Residual:** PostHog capture code itself lives in Hermes bytecode, so events can
  still be queued locally; they cannot leave the device with the closed host. Clerk
  telemetry (`clerk-telemetry.com`) and Mapbox telemetry are untouched.

## Expo OTA updates

`expo.modules.updates.ENABLED` is set to `false` and
`expo.modules.updates.EXPO_UPDATES_CHECK_ON_LAUNCH` to `NEVER`. No code-signing
certificate is configured in the app, so a production EAS update could replace the
embedded JS bundle (and the edited `app.config`) on the next launch. The trade-off:
the app stays on its embedded 1.24.2 bundle.

## Not implemented: premium unlock

Subscription state is server-authoritative: RevenueCat entitlements (`pro`,
`free_trial`) on the client plus `api.joinstamina.com` trial/plan endpoints under
Clerk auth. Forcing `isSubscribed`/`accessKind` in the Hermes bundle would only hide
paywalls locally, desync from the backend and could break trial-start logic. Per the
recon report, no honest client-only premium patch is shipped.

## Verification

- Static: bundle build, `verifyBundle`, and a `morphe patch` apply against the
  1.24.2 `.apks` with the default patch set; the output manifest, `app.config`
  and dex were inspected for each change.
- Device (Android 15): patched build launches to the welcome screen with no
  black screen or fatal log; the `morphe_settings` launcher shortcut targets
  `HostMorpheSettingsActivity`.
- The shared menu controller attaches no FAB on the main screen; the launcher
  shortcut is the entry point for this React Native host.
