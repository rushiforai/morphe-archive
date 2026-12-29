# Shima+ patches

**App:** Shima+ Dynamic Island (`com.piyush.island`) · **0.7.0** · versionCode `18`
· **0.5.1** · versionCode `9` (kept supported) · minSdk 32 / targetSdk 36 ·
compileSdk 37.

**Bundle:** XAPK, base + `config.mdpi` only. There are no ABI splits and no native
libraries at all (`lib/` is absent); the base APK has a single `classes.dex`
(4,041,544 bytes, 3,834 classes in 0.7.0; 3,297 classes in 0.5.1).

**Signer (SHA-256):** `eebb863d29141f9157d3c50b47d05d1eb8a734d0c46781b9e3d015b71b751d1d`
(the v3.0 app certificate, identical on 0.5.1 and 0.7.0). Android 17 builds also
carry v3.2 hybrid classical/PQC signers; 0.7.0 and 0.5.1 carry the *same* two
hybrid certificates, so they identify the distribution pipeline rather than the
app and are deliberately not pinned.

## Patches

| Patch | Default | Toggle key | What it does |
|---|---|---|---|
| **Bypass PairIP** | ✅ | — | Asserts the PairIP licence anchors exist, restores `com.piyush.island.App` as the Application, drops `LicenseActivity`/`CHECK_LICENSE`, and kills the licence **and trial** checks. |
| **Unlock Pro** | ✅ | `shimaUnlockPro` | 0.7.0: forces the Pro state store to status `0` and the lifetime plan at construction and on every update. 0.5.1: forces all ten `contains("pro_unlock")` checks to true. |
| **Remove ads** | ✅ | — | Defensive: no ad SDK ships; disables any ad-init provider and strips ad/attribution permissions should one appear. |
| **Disable trackers** | ✅ | — | Defensive: no telemetry SDK ships; adds the official opt-out flags, disables Google measurement components if declared, and strips install-referrer. |
| **Morphe settings** | ✅ | — | Adds the Morphe settings activity/provider and launcher long-press shortcut. No FAB is shown on the main screen. |
| **Debloat** | ✅ | — | Removes storage/Bluetooth permissions capped below minSdk 32 and disables Google DataTransport plus the exported baseline-profile receiver. |

## Protection map (recon of 0.7.0)

### PairIP ("lite", unchanged from 0.5.1)

- `com.pairip.application.Application` **extends** `com.piyush.island.App` and calls
  `LicenseClient.checkLicense(context)` in `attachBaseContext`.
- The `com.pairip.licensecheck` package is bundled (`LicenseClient`, `TrialClient`,
  `LicenseContentProvider`, `LicenseActivity`, `TrialStatus`, …; 47 classes).
- There is **no** `VMRunner`, `SignatureCheck` or `StartupLauncher`, and **no**
  `libpairipcore.so`; nothing is virtualised. `killPairIpFull()` still clears the
  licence entry points, and the patch now runs `requirePairIpLicenseCheck()` first so
  a moved anchor fails the build instead of silently bypassing nothing.

### Premium

0.7.0 has **two** Play products instead of 0.5.1's single lifetime purchase:

| Product | Type | Plan enum |
|---|---|---|
| `pro_unlock` | in-app (lifetime) | `LIFETIME` |
| `pro_monthly` | subscription | `MONTHLY` |

- The signed purchase JSON lives in SharedPreferences `"island_pro"` and is sealed
  with **HMAC-SHA256** using AndroidKeyStore key `"island.pro.seal"`; the
  `"signature"` value and, for monthly plans, a `"confirmed"` timestamp are covered.
  Editing the prefs therefore cannot forge Pro.
- 0.7.0 centralises the decision in a Pro state store (`Li͂;` in this build):
  an int status (`0` = owned, `4096` = no purchase, `65536` = expired/suspect
  monthly) and a `StateFlow<Plan?>`. `isPro()` has **31 call sites** and the Pro UI
  observes the plan state.
- `ProRecheckJob` re-queries Play **only for a monthly subscription**; there is no
  Shima server and no server-side entitlement. The app's own privacy policy states
  there is no Shima server, and the dex contains no OkHttp/Retrofit/HTTP client for
  entitlement checks.

### Ads, telemetry and attribution

0.7.0 ships **no ad SDK and no analytics/attribution SDK**. Verified absent:
AdMob/GMS Ads, AppLovin, Unity Ads, ironSource, Vungle, Pangle/ByteDance, Mintegral,
Chartboost, InMobi, Facebook Audience Network, Adjust, AppsFlyer, Singular, Kochava,
Branch, Firebase Analytics/Crashlytics, Sentry, Amplitude, PostHog, CleverTap,
Mixpanel, Segment, OneSignal, Braze, Airship, Datadog, Bugsnag and Instabug.

The only transport-shaped code is the **Google DataTransport** runtime
(`transport-runtime 3.1.8`, `transport-backend-cct`, four classes) pulled in
transitively. Nothing in the dex references `TransportFactory` or
`TransportRuntime` outside the transport package itself, so it has no producer;
the Debloat patch disables its manifest components. Play Billing 8.3.0, Play
in-app update 2.1.0, Play review 2.0.2 and Shizuku are functional components, not
trackers.

### Manifest surface

- Exported: `MainActivity` (launcher), `IslandTileService` (QS tile, bound by
  `BIND_QUICK_SETTINGS_TILE`), `SystemEventsReceiver` (boot/package-replaced),
  `ShizukuProvider` (requires `INTERACT_ACROSS_USERS_FULL`), and
  `ProfileInstallReceiver` (exported with `DUMP`; disabled by Debloat).
- Non-exported services: accessibility, notification listener, keep-alive,
  watchdog, Pro recheck, billing proxy activities, Play Core dialog activity.
- 0.7.0 added the `CAMERA` (Mirror), `READ_CALENDAR` (Calendar Pro),
  `SET_ALARM` (quick timer) and Shizuku permissions; no permissions were removed
  since 0.5.1.
- `WRITE_EXTERNAL_STORAGE` (maxSdk 28) and `BLUETOOTH` (maxSdk 30) can never be
  granted on minSdk 32. `READ_EXTERNAL_STORAGE` is only an aapt-*implied*
  permission from `WRITE_EXTERNAL_STORAGE`, not a declaration.

### 0.5.1 → 0.7.0

- 537 classes added, 4 removed (mostly obfuscated inner classes). Play Billing stayed
  at 8.3.0; PairIP kept the same lite shape.
- New app surface: notifications on the island, Pro Calendar/Touch light/Find lyrics,
  Mirror gesture, Shizuku brightness, sleep/timer UI, Typography.
- New Pro infrastructure: monthly product, plan enum, central Pro state store,
  signed `"confirmed"` timestamp and `ProRecheckJob`. This is why the 0.5.1
  membership-check approach no longer unlocks 0.7.0: only two `contains("pro_unlock")`
  sites remain, and neither is the feature gate.

## Unlock Pro

**0.7.0 (state path).** The patch resolves the plan enum from the `"pro_monthly"` /
`"pro_unlock"` literals, then finds the Pro store structurally (the class that
constructs the `"island_pro"` preferences store, exposes a boolean getter and an
`(I)V` updater). It makes four edits:

1. constructor: force the status register to `0` before it is stored;
2. constructor: force the plan state to the `LIFETIME` enum value;
3. updater: force the incoming status to `0`;
4. updater: force the plan state to `LIFETIME` before it is written.

Every feature gate and the Pro screen then read a consistent "Pro, lifetime" state.
The signed purchase blob, the HMAC key and Google Play's purchase flow are untouched;
no server entitlement is fabricated because none exists.

**0.5.1 (legacy path).** When the plan enum is absent, the original scan runs: each
`const-string "pro_unlock"` followed by `contains(...)` + `move-result` is replaced
with `const/4 vX, 0x1` (10 sites).

## Debloat

- Removes `WRITE_EXTERNAL_STORAGE` and `BLUETOOTH` only when `maxSdkVersion` is below
  the lowest supported minSdk (32); a live permission is kept and logged.
- Disables `TransportBackendDiscovery`, `JobInfoSchedulerService`,
  `AlarmManagerSchedulerBroadcastReceiver` (no DataTransport producer) and
  `ProfileInstallReceiver` (the startup profile install uses
  `ProfileInstallerInitializer`, not this exported shell/Debug receiver).
- Components are disabled, not deleted, so every manifest reference stays resolvable.

## Verification

In the patch worktree (static only; no device was used):

- `./gradlew :patches:compileKotlin :patches:compileTestKotlin --no-daemon` → success.
- `./gradlew :patches:test --tests '*Shima*' --no-daemon` → 13 tests, all pass;
  full `:patches:test` → success.
- `./gradlew :patches:generatePatchesList :patches:buildAndroid --no-daemon` →
  `patches-1.3.3.mpp`, SHA-256
  `369d0a86b88267c955f1371d2972dc3132ad721f512c364a8b76650afc40aee5`.
- `./gradlew :patches:verifyBundle --no-daemon` (separate invocation) → 209 patches,
  payloads, catalogue and SHA-256 verified.
- Static apply with `morphe-desktop.jar` on the 0.7.0 XAPK, all six Shima patches:
  `Bypass PairIP`, `Debloat`, `Disable trackers`, `Morphe settings`, `Remove ads`,
  `Unlock Pro` applied; Pro log `forced edits=4/4`.
- Static apply on the genuine 0.5.1 XAPK: all six applied; Pro log
  `legacy pro_unlock checks forced: 10 (of 10 found)`.
- Re-decode of the patched 0.7.0 APK: application is `com.piyush.island.App`;
  `LicenseActivity`/`CHECK_LICENSE` are gone; `LicenseClient.initializeLicenseCheck`
  sets `LOCAL_CHECK_OK` and returns; the four Pro edits are present; DataTransport
  and profile receiver are `enabled="false"`; the analytics opt-out meta-data is
  present.
- Signed with `apksigner` (PKCS12 `Morphe.p12`, alias `morphe`): 0.7.0 output SHA-256
  `2090ab31bbc541acd62352b979e068a71fe48c8980c3761207a472f1ff7161c0`;
  0.5.1 output SHA-256
  `5d4fa66a52ad7bac944ab0f2aa5c11ddc987783b86886064b7bd6afcd51fa4eb`;
  `apksigner verify` exits 0 for both.

## Device smoke verification

- Signed 0.7.0 build installed and launched on Android 15: main UI reached with
  no PairIP/licence dialog, crash, ANR or FATAL log.
- Shima Pro settings shows "Everything is unlocked. Thank you!" without a
  purchase; the `morphe_settings` launcher shortcut targets
  `HostMorpheSettingsActivity`, and no Morphe FAB is shown on the main screen.

## Limitations

- The 0.5.1 build remains static-only (the 0.7.0 build was device-smoke-tested).
- The Pro unlock is local. A real monthly subscription's renewal still goes through
  Google Play; the patch simply keeps the local state at "lifetime Pro". There is no
  server entitlement to validate or fake.
- The signed test APK uses the Morphe test key, not Shima's key, so it cannot update
  an installed Play build; it needs a fresh install.
- The Morphe settings extension is verified as bundled and wired in the manifest,
  not visually on a device.

## Fixture warning

The file `pdb_patch-host-verification/fixtures/shima-0.5.1-partial.xapk` is **not
Shima**. Its `base.apk` is `com.fitbit.FitbitMobile`
`5.11.1.health-mobile-1104134730-1009077909` (versionCode 1104134730, SHA-256
`c3ae85c5a5252e49f159a47ea8d4a1ef9a213551d03ddc89b468d99eb67404a9`). Do not use it
to validate Shima or to infer its dex counts, telemetry or Pro gates. The
recon and verification above were made against genuine APKPure XAPKs kept outside
the repository.

## Legal note

These patches are for interoperability and personal use on devices you own. Shima+
is a paid app with in-app purchases; unlocking Pro does not grant access to any
server-side entitlement and does not modify the developer's store listing.
