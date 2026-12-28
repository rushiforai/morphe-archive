# FolderSync

Package `dk.tacit.android.foldersync.lite`, supported target `4.17.0` (APKM, versionCode
`2020100219`, minSdk 29).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/foldersync/`](../../patches/src/main/kotlin/dev/hyzor/patches/foldersync/).

Both patches are on by default. The lite build's account and folder-pair limits are already unlimited.

## Port notes

*Unlock Premium* is a port of
[arandomhooman/hoomans-morphe-patches](https://github.com/arandomhooman/hoomans-morphe-patches)' 4.9.3 /
4.12.0 patch. *Disable tracking* is original to this bundle; its manifest flag list is adapted from
[BholeyKaBhakt/android-patches-xtra](https://github.com/BholeyKaBhakt/android-patches-xtra) (GPLv3).

- **Split package:** `VersionFeaturesConfig` and `AppPreferenceManager` are in
  `dk.tacit.foldersync.services`, while `AppLiteVersionFeatures`, which rebuilds the config, is in
  `dk.tacit.android.foldersync.services`.
- **4.17.0 changed the constructor** to `(VersionIdentifier;ZZZ)V`: the `int` caps are gone and there are
  two more premium booleans.
- **`getPremiumVersionPurchased()Z` became `p()Z`.** The fingerprint omits the name and anchors on the
  class, the no-arg `Z` signature and the `"premium_version"` key; only `tools/verify_fingerprints.py` pins
  `p`.
- The tested artifact is the APKMirror APKM (base plus arm64-v8a, 480 and 640 dpi splits).

## How the app decides you are premium

FolderSync keeps the decision on the device in one data class,
`dk.tacit.foldersync.services.VersionFeaturesConfig`:

```text
a: VersionIdentifier   build flavour (GOOGLE_PLAY_FREE in this APK)
b: boolean             isPaidVersion     <- the main premium gate
c: boolean             webhooksAllowed   <- folder-pair webhooks
d: boolean             automationAllowed <- the Automation screen
```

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

The ad-consent form is advertising consent rather than telemetry, but with ad requests gone it has nothing
left to consent to; skipping it also removes the first-start dialog.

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

The constructor fingerprint pins all three `iput-boolean` stores, so a field reshuffle fails the patch
instead of forcing the wrong boolean. The Crashlytics hook overwrites its argument rather than returning
early, so the original body still tells an existing instance to stop. The Usage Analytics replacement is in
both `SettingsViewModel.e()` builders because 4.17.0 keeps the legacy settings screen and the Compose one.

## Known issues and limits

- The patch is client-side only. No server-side check is known for these flags.
- **The purchase callback can't be reached.** `BillingClient` logs `In-app billing API version 3 is not
  supported on this device` on an emulator and also on a Pixel 9 with the Play Store.
  `AppLiteVersionFeatures` then writes the current `p()` value back into the preference.
- *Disable tracking* also removes ads for free users. The purchase and every sync provider are untouched.
- The **Usage Analytics** and **GDPR Consent** rows remain in Settings: the first always reads off, the
  second does nothing.
- Crashlytics still initialises, but its collection switch is forced off.
- Firebase Remote Config, Firebase Installations and the Play update check still reach Google. They are
  functional infrastructure; a fully offline mode would be a separate patch.

## First-run onboarding

A fresh install walks an onboarding flow and then, on the stock build, a Google UMP consent dialog, which
**Disable tracking** removes. It lands on the dashboard and needs no account: the About sheet, the
Automation tab and a local folder pair are all reachable from there.

FILL: the onboarding pages and the UMP dialog's exact buttons were not recorded by title; the next clean
install on 4.17.0 should list them.

## Verification

4.17.0, 2026-12-01, Morphe Desktop 2.5.0, default set applied with `--validate`: 6 of 24,934 classes
changed, and every hook was confirmed in the patched DEX and manifest. Run on an Android 16 x86_64 emulator
(premium) and on a physical Pixel 9 with Android 17 (premium alone, then the default set on fresh data):

- No fatal exception. The About sheet reads `FolderSync (Premium)` / `4.17.0`; the dashboard has no ad or
  upgrade text.
- The Automation tab shows **Add Event**, and **Webhooks → Add webhook** opens the full editor.
- A real local two-way sync copied a file between two folders, with and without the tracking patch.
- With *Disable tracking*: no Google consent dialog, both Privacy switches off, `FA: Analytics storage
  consent denied` and no ad-request lines in `logcat`.
- **Constructor hook alone** (a temporary build without the preference hook, on fresh data): the About
  sheet read plain `FolderSync`, while the Automation tab was still licensed. The constructor hook therefore
  holds when the preference is really false, which is the state the purchase callback would produce.

Not exercised: a Play purchase callback, the purchase screen, more than two accounts or folder pairs, and a
cloud-provider sync.

`tools/device_test.py` on a physical Pixel 9 (Android 17, 2026-12-27, the installed 4.17.0 build) passes: the
About sheet says **FolderSync (Premium)**, Analytics reports itself disabled and the ad permissions are gone.
The flow never taps **Sync all**, which would copy the user's files. The unpatched app was not rerun, because
that would erase the app's data.
