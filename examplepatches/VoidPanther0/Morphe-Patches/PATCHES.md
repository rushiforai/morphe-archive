# Patches

> Generated from `patches-list.json` — **v1.3.0** (`main`) · **60 patches** across **9 apps** · back to [README](README.md)

---

## eSewa (com.f1soft.esewa)

**Supported versions:** `4.9.1.5`

| Patch | Details |
|---|---|
| **Allow app data backup** | Sets android:allowBackup to true so the app's data can be backed up. This lowers security, and modern Android ignores adb backup for most apps. |
| **Bypass root detection** | Makes the client-side root check return false, so the root detection dialog is not shown. Play Integrity verdicts are evaluated server-side and are unaffected. |
| **Disable Facebook SDK auto-init** | Turns off automatic Facebook SDK initialization. Facebook login will not work. |
| **Disable Firebase Analytics collection at app start** | Passes false to FirebaseAnalytics.setAnalyticsCollectionEnabled in AppController.onCreate so Firebase stops collecting analytics. |
| **Disable Firebase Analytics tracker events** | Drops events sent through the Firebase Analytics tracker. |
| **Disable Plotline tracking** | Drops events sent to Plotline. Plotline in-app messages and flows may stop working. |
| **Disable VPN detection** | Makes the client-side VPN check return false, so the blocking VPN dialog is not shown. |
| **Disable all analytics** | Drops every event before it reaches the trackers. Plotline messaging and Facebook tracking also stop. |
| **Disable app update prompt** | Makes the update check report that no update is required, ignoring the server response. |
| **Disable crash reporting** | Stops Timber-forwarded non-fatal errors from reaching Crashlytics. Fatal crash upload is handled by Crashlytics itself and is not disabled. |
| **Enable Chucker network inspector** | Forces the Chucker network inspector on, so requests and responses can be inspected in the app. |
| **Enable app debugging** | Adds android:debuggable to the application so a debugger can attach. The app may refuse to run on secure builds, and this is detectable server-side. |
| **Force dark theme** | Forces the app into night mode regardless of the selected theme. |
| **Unredact HTTP logs** | Stops adding header names to the HTTP logging redaction set. This exposes tpin, token and Authorization values in logs and is a security risk. |

---

## Hamro Nepali Keyboard (com.hamrokeyboard)

**Supported versions:** `5.4.4`

| Patch | Details |
|---|---|
| **Disable Hamro Keyboard AppMeasurement components** | Disables the Google Analytics AppMeasurement receiver and services, so queued events are not uploaded. |
| **Disable Hamro Keyboard Crashlytics collection** | Disables Crashlytics collection through manifest metadata; crash reporting stops. |
| **Disable Hamro Keyboard Firebase Analytics collection** | Disables Firebase Analytics collection and automatic screen reporting through manifest metadata. |
| **Disable MiniApp browser banner ads** | Forces the MiniAppBrowser banner-ad disable flag to true so the ad container stays hidden. Server-side subscription state is unaffected. |

---

## Hamro Patro (com.hamropatro)

**Supported versions:** `10.7.34`

| Patch | Details |
|---|---|
| **Bypass update prompt** | Skips the deep-link update prompt by forcing the parsed version code to zero before it is compared. The server can still reject old clients. |
| **Close interstitial ad activity** | Finishes the interstitial ad activity as soon as it starts, using its own null-creative exit path. Interstitials that grant a reward will not grant it. |
| **Close roadblock ad activity** | Finishes the roadblock ad activity as soon as it starts. Content gated behind a roadblock may stay locked, so verify the app after applying it. |
| **Disable ads** | Blocks creatives returned by Hamro Patro's own ad fulfilment client, so Hamro-hosted banners, native and interstitial ads have nothing to render. Ad SDKs bundled in the app may still show their own ads. |
| **Disable all ad placements** | Returns an empty ad unit for every Hamro Patro ad placement, covering the banner, fullscreen, native and roadblock getters at once. Rewarded and ad-for-content flows stop working, and hardcoded ad units are not covered. |
| **Disable app data backup** | Sets allowBackup to false, so app data is not included in Android backups. |
| **Disable legacy Google Analytics hits** | Drops every legacy Google Analytics (GA v3) hit sent through Tracker.send. Google Tag Manager tags that use the same tracker also stop. |
| **Drop Firebase Analytics events** | Drops every Firebase Analytics event before it is logged. Firebase Auth, Messaging and Crashlytics are left alone. |
| **Hide profileable flag** | Removes the profileable flag, so shell tools cannot profile the app. |
| **Skip onboarding** | Treats onboarding as already completed, so the onboarding activity finishes instead of showing its screens. |
| **Unexport live activity** | Sets LiveActivitySingle exported to false. It has no intent filter, so same-app explicit intents still reach it. |
| **Unexport splash activity** | Sets SplashActivity exported to false. It has no intent filter, so same-app explicit intents still reach it. |

---

## IME Pay (com.swifttechnology.imepay)

**Supported versions:** `3.3.4`

| Patch | Details |
|---|---|
| **Disable IME Pay AppMeasurement components** | Disables the Google Analytics AppMeasurement receiver and services, so queued events are not uploaded. |
| **Disable IME Pay Crashlytics collection** | Disables Crashlytics collection through manifest metadata; crash reporting stops. |
| **Disable IME Pay Firebase Analytics collection** | Disables Firebase Analytics collection and automatic screen reporting through manifest metadata. |

---

## Khalti (com.khalti)

**Supported versions:** `3.48.01`

| Patch | Details |
|---|---|
| **Disable AppMeasurement components** | Disables the Google Analytics AppMeasurement receiver and services, so queued events are not uploaded. |
| **Disable CleverTap lifecycle tracking** | Stops CleverTap from registering activity lifecycle callbacks; CleverTap in-app notifications may stop working. |
| **Disable Crashlytics collection** | Disables Crashlytics collection through manifest metadata; crash reporting stops. |
| **Disable Firebase Analytics collection** | Disables Firebase Analytics collection and automatic screen reporting through manifest metadata. |
| **Disable PairIP license check** | Disables the local PairIP license check; server-side checks are unaffected. |
| **Disable Sentry telemetry** | Drops the Sentry DSN so events and crash reports are not uploaded. |
| **Remove Sentry manifest providers** | Removes Sentry's manifest providers, disabling app-start performance instrumentation and NDK crash capture. |

---

## MeroShare (com.meroshare.app)

**Supported versions:** `2.0.5`

| Patch | Details |
|---|---|
| **Bypass certificate pinning** | Disables the client-side OkHttp certificate pinning check. Server-side checks are unaffected. |
| **Disable MeroShare AppMeasurement components** | Disables the Google Analytics AppMeasurement receiver and services, so queued events are not uploaded. |
| **Disable MeroShare Crashlytics collection** | Disables Crashlytics collection through manifest metadata; crash reporting stops. |
| **Disable MeroShare Firebase Analytics collection** | Disables Firebase Analytics collection and automatic screen reporting through manifest metadata. |

---

## Nagarik App (com.yajtech.nagarikapp)

**Supported versions:** `2.0.112`

| Patch | Details |
|---|---|
| **Add InAppWebView FileProvider** | Declares the InAppWebView file provider the plugin already expects, using the existing provider_paths resource. Without it, camera capture in the WebView file chooser fails. |
| **Allow screenshots** | Clears the FLAG_SECURE constant used by screen_protector, so the app can be screenshotted and recorded. This exposes any screen the app marked as protected, including identity documents. |
| **Bypass RootBeer root check** | Makes the RootBeer root check always return false. |
| **Bypass safe_device root check** | Makes the safe_device isJailBroken check always return false. |
| **Disable Crashlytics crash reporting** | Adds firebase_crashlytics_collection_enabled=false to the manifest. Crash reporting stops, so crashes are no longer sent to Crashlytics. |
| **Disable Firebase Analytics collection metadata** | Adds firebase_analytics_collection_enabled=false to the manifest so the Analytics SDK does not collect at startup. This is separate from the event-logging patch. |
| **Disable Firebase Analytics event logging** | Drops events sent through FirebaseAnalytics.logEvent. |
| **Hide developer options and USB debugging status** | Reports developer options and USB debugging as disabled to the safe_device plugin. This only hides the status from the app; the system settings are unchanged. |
| **Hide root detection details** | Makes the safe_device root, emulator and su-path detail checks return false. This hides entries from the app's root report; it does not make the device unrooted. |
| **Ignore mock location flag** | Reports locations as not coming from a mock provider. This changes only the flag the app reads; the location request itself is untouched. |

---

## Ncell App (com.mventus.ncell.activity)

**Supported versions:** `8.4.0.0`

| Patch | Details |
|---|---|
| **Bypass Ncell certificate pinning** | Skips installation of the OkHttp certificate pinner built from the React Native pin config. Server-side checks are unaffected. |
| **Disable Ncell AppMeasurement components** | Disables the Google Analytics AppMeasurement receiver and services, so queued events are not uploaded. |
| **Disable Ncell Firebase Analytics collection** | Disables Firebase Analytics collection and automatic screen reporting by overriding the existing manifest metadata. |
| **Disable Ncell Firebase Performance collection** | Disables Firebase Performance monitoring collection by overriding the existing manifest metadata. |

---

## Nepal Telecom (shirantech.android.nepaltelecom)

**Supported versions:** `4.0.50`

| Patch | Details |
|---|---|
| **Disable Nepal Telecom AppMeasurement components** | Disables the Google Analytics AppMeasurement receiver and services, so queued events are not uploaded. |
| **Disable Nepal Telecom Firebase Analytics collection** | Disables Firebase Analytics collection and automatic screen reporting through manifest metadata. |

---
