# FolderSync

Package `dk.tacit.android.foldersync.lite`, supported target `4.17.0` (APKM, versionCode
`2020100219`, minSdk 29).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/foldersync/`](../../patches/src/main/kotlin/dev/hyzor/patches/foldersync/).

| Patch | Default | What it does |
|---|---|---|
| Unlock Premium | on | Reports the lite build as the paid version and turns off its ads, unlocking the premium UI plus the webhook and automation options. The account and folder-pair limits were already unlimited in the lite build. |
| Disable tracking | on | Stops Firebase Analytics, Crashlytics and Sentry reporting, removes the advertising-ID and Play install-referrer permissions, and skips Google's ad-consent form and ad requests. |

## Port notes

This is a port of [arandomhooman/hoomans-morphe-patches](https://github.com/arandomhooman/hoomans-morphe-patches)'
4.9.3 / 4.12.0 patch. The 4.14.0 build kept the shape the patch depends on. Note the split
package: the two edited classes (`VersionFeaturesConfig`, `AppPreferenceManager`) are in
`dk.tacit.foldersync.services`, while the consumer that rebuilds the config,
`AppLiteVersionFeatures`, is in the Android subpackage
`dk.tacit.android.foldersync.services`.

4.17.0 changed three things the patch depends on:

- `VersionFeaturesConfig` lost its `maxAccounts` / `maxFolderPairs` `int` fields (the lite
  build's unlimited caps are now hard-coded `Int.MAX_VALUE` values in the list view models
  and the class's `hashCode`/`toString`) and gained two premium booleans. The constructor is
  now `(VersionIdentifier;ZZZ)V` and stores `b = isPaidVersion`, `c = webhooksAllowed`, and
  `d = automationAllowed`.
- `AppPreferenceManager.getPremiumVersionPurchased()Z` was obfuscated to `p()Z`. The real
  fingerprint therefore omits the method name and anchors on the class, the no-arg `Z`
  signature and the `"premium_version"` key. `tools/verify_fingerprints.py` pins `p` by exact
  name only as a fast pre-check; a future obfuscation change will show up there first.
- Both config construction sites are still in `AppLiteVersionFeatures`: the seed passes the
  preference getter three times, and the `PreferenceState` collector passes its premium
  boolean (`h` in this build) three times.

`Compatibility` now declares `minSdk = 29`. Morphe 2.5.0 prints an `ERROR` (without failing
the apply) when an `AppTarget` omits it and the APK declares a higher minimum.

The tested artifact is the APKMirror APKM (`base.apk` plus `arm64-v8a`, `480` and `640` dpi
splits, versionCode `2020100219`). Morphe merges the four modules into one APK, patches that,
and writes a single signed APK.

The **Disable tracking** patch is original to this bundle; its manifest flag list is adapted
from the Solid Explorer telemetry patches in
[BholeyKaBhakt/android-patches-xtra](https://github.com/BholeyKaBhakt/android-patches-xtra)
(GPLv3). The app labels the two switches **Crash reporting** and **Usage Analytics**; the
patch forces both off and removes the ad-tracking permissions and consent form.

## How the app decides you are premium

FolderSync keeps the decision on the device in one data class,
`dk.tacit.foldersync.services.VersionFeaturesConfig`:

```text
a: VersionIdentifier   build flavour (GOOGLE_PLAY_FREE in this APK)
b: boolean             isPaidVersion     <- the main premium gate
c: boolean             webhooksAllowed   <- folder-pair webhooks
d: boolean             automationAllowed <- the Automation screen
```

`maxAccounts`, `maxFolderPairs` and `updateAnnouncement` appear in the class's `toString`
with literal values (`Int.MAX_VALUE`, `Int.MAX_VALUE`, `null`); they are not fields any more,
so there is nothing to unlock for the lite build's account/pair limits.

Field `b` is read by the dashboard, the account and folder-pair lists, both folder-pair
detail screens, `AppViewModel`, `AutomationViewModel` and the Settings screen's version row
(`LicenseKeyManagerKt`). The **About sheet header is the exception**: `AboutViewModel` builds
its app name from `AppPreferenceManager.p()` directly, not from the config, so it is the
preference hook's visible surface. Field `c` gates the folder-pair webhook option in the
v1/v2 `FolderPairDetailsViewModel`s; field `d` gates automation in `AutomationManagerImpl`
and `AutomationViewModel`. The ad manager also does not use the config: `AdManagerAdMob.c/e`
check `AppPreferenceManager.p()` directly. `MainViewModel$checkBillingState$1` reads
`config.b` only to decide whether to enqueue a `LoadInterstitial` event, so both hooks matter
for ads.

The live part is what makes a single preference hook insufficient. `AppLiteVersionFeatures`
seeds a `MutableStateFlow` with a config built from three `p()` calls, then collects
`AppPreferenceManager`'s `PreferenceState` flow and rebuilds the config with
`new VersionFeaturesConfig(old.a, h, h, h)`. The Play Billing coroutine reports a non-owner
as `setPremiumVersionPurchased(false)`, which pushes a fresh `PreferenceState` and rebuilds
the config with every flag false. Forcing only the preference getter would therefore be
undone a moment after startup.

The patch forces the constructor's boolean arguments (`p2`, `p3`, `p4`) instead, so every
config the app builds — the seed and each rebuild — has all three flags `true`. It also
forces the preference getter to `true` for the direct readers. Only the client-side decision
changes; anything FolderSync's backend verifies is untouched.

## Telemetry, tracking and ads

The Privacy section of the Settings screen has two switches, plus a link to the ad-consent
form:

- **Crash reporting** is the `"send_error_reports"` preference (default `true`).
  `FolderSync.onCreate` passes it to `AppErrorReportingManager.a(Z)`, which calls Firebase
  Crashlytics' collection setter; `AppLoggingManager.FileLoggingTree` also forwards
  `SEVERE` log records through the same path when the preference is on.
- **Usage Analytics** is the `"send_analytics"` preference (default `true`). In 4.17.0 the
  injected analytics manager (`dk.tacit.foldersync.analytics.NoopAnalyticsManager`) is an empty
  class with no methods, so the switch is cosmetic; Firebase Analytics is separately pinned
  off by the manifest (`firebase_analytics_collection_enabled=false`).
- **Sentry** is embedded (`SentryContextProvider`, `SentryPerformanceProvider`,
  `SentryNdkPreloadProvider`) but the app never calls `Sentry.init`, so the SDK is dormant.
- **Ads** are driven by `AdManagerAdMob`. `MainActivity.B` calls `AdManagerAdMob.d` to show
  the Google UMP consent form at startup; `c` and `e` request ads after checking the
  `consent_status` preference. The manifest asks for
  `com.google.android.gms.permission.AD_ID` and
  `com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE` for ad and install
  attribution.

The **Disable tracking** patch pins the Firebase/Google Analytics flags off, disables the
Sentry providers, removes the two ad-tracking permissions, forces the Crash reporting switch
off, makes the Usage Analytics row read off, and returns before the consent form and both
ad-request paths. The ad consent form is advertising consent rather than telemetry, but with
ad requests gone it has nothing left to consent to; skipping it also removes the first-start
dialog.

## What the patch changes

| Patch | Class | Method | Change |
|---|---|---|---|
| Unlock Premium | `VersionFeaturesConfig` | `<init>(VersionIdentifier;ZZZ)V` | prepend `const/4 p2, 0x1`, `const/4 p3, 0x1`, `const/4 p4, 0x1` |
| Unlock Premium | `AppPreferenceManager` | `p()Z` | prepend `const/4 v0, 0x1` / `return v0` |
| Disable tracking | `AndroidManifest.xml` | — | force the Firebase/GA flags off, remove `AD_ID` and the install-referrer permission, disable the three Sentry providers |
| Disable tracking | `AppPreferenceManager` | `q()Z` | prepend `const/4 v0, 0x0` / `return v0` |
| Disable tracking | `AppErrorReportingManager` | `a(Z)V` | prepend `const/4 p1, 0x0` |
| Disable tracking | both `SettingsViewModel`s | `e()Ljava/util/ArrayList;` | replace the `getBoolean("send_analytics", …)` result with `false` |
| Disable tracking | `AdManagerAdMob` | `d(...)`, `c(Activity)`, `e(Activity)` | `return-void` at entry |

The constructor fingerprint pins all three `iput-boolean` stores (`b`, `c`, `d`), so a field
reshuffle fails the patch instead of forcing the wrong boolean. The getter injection is
verifier-safe: `v0` is an existing local (`.locals 2`), and the original `SharedPreferences`
body is left behind as dead code after the injected `return`.

The tracking hooks only silence reporters and ad requests. The Crashlytics hook overwrites
its argument rather than returning early, so the original body still runs its "disable
collection" path and tells an instance that was already created to stop. The Usage Analytics
replacement is needed because the preference is read inline in both settings-list builders;
the manager itself is a no-op in this build, so the visible toggle is cosmetic but should not
claim analytics is on. Both `SettingsViewModel.e()` builders are patched because 4.17.0 keeps
the legacy settings screen and the Compose one.

## Known issues and limits

- The patch is client-side only. A server-side entitlement check would still win; none is
  known to exist for these flags.
- The Play Billing client does not work on an emulator without Play (`BillingClient: In-app
  billing API version 3 is not supported on this device`). `AppLiteVersionFeatures` then takes
  its no-billing fallback and writes the current `p()` value back into the preference, which
  is exactly the path the constructor hook has to survive. A Pixel 9 on Android 17 with the
  Play Store reports the same error from the stock `BillingClient`, so the purchase callback is
  not reachable on current devices and the constructor-only check is the closest available
  substitute.
- Forcing `c` and `d` is correct for this build: the lite app constructs both from the same
  premium preference, so a paid install would also pass `true` for them.
- `p()` is obfuscated. The fingerprint survives the rename by matching the key string, but
  the offline pre-check in `tools/verify_fingerprints.py` has to keep the `p` name updated.
- The **Disable tracking** patch removes ads for free users as part of removing ad tracking.
  The premium purchase (`GooglePlayBillingService`) and every sync provider are untouched.
- The **Usage Analytics** and **GDPR Consent** rows remain in Settings. Usage Analytics is
  forced to read off; the GDPR Consent link does nothing because the UMP form is disabled.
  Crashlytics still initialises (its startup log is unavoidable), but the collection switch
  is forced off, so nothing is uploaded; Firebase Analytics logs `Analytics storage consent
  denied`.
- Firebase Remote Config, Firebase Installations and the Play update check still reach Google.
  They are functional infrastructure, not user analytics; this patch deliberately does not
  remove `INTERNET` or break remote-config flags. A fully offline mode would be a separate
  internet-removal patch.

## First-run onboarding

A fresh install walks an onboarding flow and then, on the stock build, a **Google UMP consent
dialog**; **Disable tracking** removes the dialog entirely because `AdManagerAdMob.d` returns
before the form is built (see *Telemetry, tracking and ads*). Both paths were completed on the
stock and patched 4.17.0 builds before the dashboard checks.

The dashboard is the landing screen and needs no account: the About sheet, the Automation tab
and a local folder pair are all reachable from it.

FILL: the onboarding pages and the UMP dialog's exact buttons were not recorded by title; the
next clean install on 4.17.0 should list them (and confirm the dialog is still absent on the
patched build).

## Verification

Static checks on 4.17.0 (`2020100219`), 2026-12-01:

- `tools/verify_fingerprints.py` resolves all nine anchors (two premium, seven tracking)
  against the stock APKM.
- Bundle `patches-1.12.1.mpp` built with JDK 21 (the rebased dev line builds as
  `1.12.2-dev.1` and produces the same patched APK); Morphe Desktop 2.5.0 applies it to the
  stock APKM with `--validate`; the default set (Unlock Premium + Disable tracking) changes 6
  of 24,934 classes, and the tracking-only apply changes 5. Both match every fingerprint
  exactly once.
- The patched DEX was disassembled with apktool. `VersionFeaturesConfig.<init>` begins with
  `const/4 p2, 0x1`, `const/4 p3, 0x1`, `const/4 p4, 0x1` before the three `iput-boolean`
  stores, and `AppPreferenceManager.p()` is `const/4 v0, 0x1; return v0`.
- Tracking hooks in the same DEX: `AppPreferenceManager.q()` returns `0`;
  `AppErrorReportingManager.a(Z)` starts with `const/4 p1, 0x0`; `AdManagerAdMob.d/c/e`
  begin with `return-void`; both `SettingsViewModel.e()` builders load `const/16 … 0x0` in
  place of the `getBoolean("send_analytics", …)` result.
- The rewritten classes were stripped from their original DEX and exist only in the new DEX
  Morphe wrote, so there is no duplicate class definition.
- The manifest has `firebase_data_collection_default_enabled`, the Firebase Analytics,
  Crashlytics and Sessions flags, and the GA ad/SSA-ID flags all off; `AD_ID` and the Play
  install-referrer permission are gone; the three Sentry providers have
  `android:enabled="false"`.
- The output is signed by the project key
  (`07c15a6321fd80eafe963933d590453d83ef28f64a7cb9cde65c421831ecc21a`) and still declares
  `dk.tacit.android.foldersync.lite` `4.17.0` (`2020100219`, minSdk 29, targetSdk 37).

Device runs on 2026-12-01.

**Android 16 x86_64 API 36 emulator** (`sdk_gphone64_x86_64`):

- Fresh install of the patched APK (the emulator's old 4.14.0 build was signed with a
  different key, so it was uninstalled first). Onboarding completed; no fatal exception.
- **About sheet** (gear): header reads `FolderSync (Premium)`, version `4.17.0`
  (`screenshots/12-settings.png`). This is the forced `AppPreferenceManager.p()` read.
- **Dashboard**: no ad, no upgrade or purchase text. The app pid's `logcat` contains no
  AdMob/ad-request lines, only `BillingClient: In-app billing API version 3 is not supported
  on this device`.
- **Automation tab**: licensed content with **Add Event**, no `PremiumVersionWidget`
  (`screenshots/13-automation.png`), so `automationAllowed` is true.
- **Webhooks**: created a local folder pair and opened **Webhooks → Add webhook**; the full
  editor (name, URL, POST/GET, trigger event, **Webhook parameters**) is available instead of
  a paywall (`screenshots/25-pair-webhooks.png`, `26-add-webhook.png`), so
  `webhooksAllowed` is true.
- The no-billing fallback writes the forced getter value back into the preference, so this
  run does not isolate the constructor hook; the constructor-only check below does.

**Pixel 9, Android 17 (API 37)**, stock FolderSync not installed:

- Installed the premium-only 4.17.0 APK fresh; onboarding and the UMP consent dialog
  completed. This is the pre-tracking build used to test the premium hooks.
- About sheet: `FolderSync (Premium)` / `4.17.0`; dashboard: no ad or upgrade banner.
- Automation tab: licensed with **Add Event**.
- **Real sync**: created a local two-way folder pair (`Download` ↔ `Documents`), pushed a
  `fs-test.txt` into `Download`, and tapped **Sync**. The file appeared in `Documents` and
  `MediaScannerConnection` logged the scan, so the patched app's actual sync path works.
- **Play Billing**: the device has the Play Store, but FolderSync's `BillingClient` still logs
  `In-app billing API version 3 is not supported on this device` on Android 17, so the real
  purchase callback that writes `premium_version = false` could not be exercised here either.

**Tracking build (Pixel 9, fresh data).** The default set (Unlock Premium + Disable tracking)
was installed after clearing app data:

- Onboarding finished **without the Google consent dialog**: `AdManagerAdMob.d` returns
  before the UMP form (`screenshots/physical/41-final-dashboard.png`).
- Settings → Privacy shows **Crash reporting** and **Usage Analytics** both off
  (`screenshots/physical/43-final-privacy.png`).
- About sheet still reads `FolderSync (Premium)` / `4.17.0`; the premium state is unaffected.
- **Real sync** still works: a `track-test.txt` in `Download` appeared in `Documents` after
  **Sync**, and `MediaScannerConnection` logged the scan
  (`screenshots/physical/48-final-sync.png`).
- `logcat` contains `FA: Analytics storage consent denied; will not get app instance id`,
  no consent/ad-request lines, and no fatal exception. Crashlytics' initialisation line still
  appears, but its collection switch is the forced-false hook above.

**Constructor-only check (physical device).** To exercise the state that callback would
produce, a temporary build with the preference hook removed was installed after clearing app
data (the default preference is `false`):

| Build (fresh data) | About sheet header | Automation tab |
|---|---|---|
| constructor hook only | `FolderSync` (preference really false) | licensed, **Add Event**, no upgrade widget |
| full patch reapplied over that data | `FolderSync (Premium)` | licensed |

The first row is the important one: `AboutViewModel` reads the preference directly and saw
`false`, while the Automation tab read `VersionFeaturesConfig.b = true` through the
constructor injection. The temporary source change was reverted and the final APK rebuilt;
that premium-only APK's SHA-256 is still
`d0a843605a5c814e8d70ad9a25c777fafd3d489c02a877941c26cd01a7d453be`. The tracking patch was
added afterwards; the combined default-set APK is
`fb8e9cb1f3631e829184eca8ddcffa12a7f43710a3c217ba054a3f7087722c61`.

Not exercised: the purchase screen (there is no purchase row in the premium state), more
than two accounts or folder pairs (the limits are hard-coded `Int.MAX_VALUE` in the list view
models), a cloud-provider sync (the syncs above are local storage only), a Play-enabled
purchase callback on either device, re-enabling Crash reporting (the hook keeps it off), and
the GDPR Consent row (its form is disabled, so the link is inert).
