# tracker-neutralizer

Morphe patches that strip trackers out of Android apps. Both patches are universal (they
work on any app) and find analytics, attribution, crash reporting and advertising SDKs by
their class names:

- **Remove tracker components** removes the SDKs' services, receivers and providers from
  the manifest, and writes a report to the patch log listing every tracker in the app and
  what happened to it.
- **Disable tracker SDKs** turns off the SDKs that run inside the app's own process, which
  removing components cannot stop.

[![Add to Morphe](.github/assets/add-to-morphe.svg)](https://morphe.software/add-source?github=miercolesv/tracker-neutralizer)

## Using it

1. Add this source to Morphe Manager (button above), or import the `.mpp` from the latest
   release.
2. Pick the app and enable **Remove tracker components** and **Disable tracker SDKs**.
   Universal patches are off by default in Morphe, so they have to be ticked by hand.
3. Patch, then open the patch log to read the reports.

Turn on the **Report only** option to see which trackers an app contains without changing
anything.

## What it removes, and what it can't

Manifest components (services, broadcast receivers, content providers) of trackers on the
removal list are deleted, so the system can no longer start them: background upload
services, install-referrer and campaign receivers, auto-init providers.

Left in place, and listed in the report:

- **Activities**: the app or the SDK may open them with `startActivity`, which would crash
  if they were gone.
- **JobScheduler services**: `JobScheduler.schedule()` throws for a missing service.
- **SDKs that are not trackers in practice** (login, share, maps, push, payments, consent,
  support chat, video players): only reported.

Many SDKs have no components at all and run inside the app's own process from
`Application.onCreate`. Removing components does not stop those: **Disable tracker SDKs**
does (below). Trackers neither patch handles are marked **STILL ACTIVE** in the report.

## Disable tracker SDKs

Apps shrink their SDKs with R8, which keeps SDK class names but renames or removes most
methods (`FirebaseCrashlytics.recordException` becomes `b(Throwable)`). So each rule
matches methods by class, parameter types and return type, never by method name, and
changes them to fail the way the SDK itself does when offline:

| Tracker | What is changed |
| --- | --- |
| AppsFlyer | The SDK's implementation (obfuscated, but it extends the public `AppsFlyerLib` and keeps its method names) no longer sends sessions, launches, in-app events, ad revenue or uninstall tokens, and drops the phone number, emails and partner data apps hand it. `isStopped()` reports the SDK as stopped. Deep links, purchase validation and `init` are left alone |
| E-goi Tracker | `EGTracker` no longer builds or sends event requests |
| comScore | `Analytics.start`/`notify*` and `StreamingAnalytics` playback measurement return at once, so the native measurement core never starts |
| Firebase Crashlytics (public API) | Every void method of `FirebaseCrashlytics` (log, recordException, custom keys, user ID, `setCrashlyticsCollectionEnabled`) returns at once, matched by type because R8 may rename them. The app can no longer turn collection back on over the manifest switch |
| Adobe Experience Platform | Every `Networking` implementation answers requests with `callback.call(null)`, the SDK's own "request failed" result: no configuration download, analytics, Edge or Campaign traffic |
| Snowplow | `Tracker` drops events before they are queued |
| Firebase Crashlytics | `DataCollectionArbiter` always reports collection as off, so crash reports stay on the device |
| Facebook app events | `AppEventQueue` builds no upload request; the flush skips the batch |
| Advertising ID (`AdvertisingIdClient`) | Lookups throw `IOException`, which every caller already handles |

### Tracker endpoints

When an app renames an SDK completely (Spotify ships Branch and Crashlytics internals
under obfuscated `p.*` names, and merges unrelated classes into them), its URL strings
are what survives. Every string constant that is a full URL on a known tracker host is
pointed at `https://127.0.0.1:1` with its path kept, so connections are refused at once and
the SDK handles it as being offline:

`api2.branch.io`, `api.branch.io`, `sb.scorecardresearch.com`,
`segment-data-us-east.zqtk.net` (comScore), `app-measurement.com` (Firebase Analytics),
`www.google-analytics.com`, `ssl.google-analytics.com`,
`firebase-settings.crashlytics.com`, `crashlyticsreports-pa.googleapis.com`,
`aps-webhandler.appsflyer.com`.

Bare host names are left alone (apps may compare them), and so is every host an app needs
to work: login (Facebook), push (E-goi push), payments and fraud checks (Stripe, Ravelin).
Endpoints built at run time from remote configuration (Adobe, Snowplow collectors) are
handled by the rules above instead.

### Manifest switches

It also sets the SDKs' own manifest switches, each only when the app's code contains the
key: `firebase_analytics_collection_deactivated=true` (Firebase/Google Analytics off for
good, even if the app calls `setAnalyticsCollectionEnabled(true)`),
`google_analytics_adid_collection_enabled=false`,
`firebase_crashlytics_collection_enabled=false`, and Facebook's
`AutoLogAppEventsEnabled`/`AdvertiserIDCollectionEnabled=false`.

Rules are checked against real app builds, d8 accepting every patched DEX:

| App | Trackers handled |
| --- | --- |
| Ryanair 3.244.1 | Adobe, Snowplow, Firebase Analytics, Crashlytics, Facebook, Google Analytics, advertising ID |
| MB WAY 2.36.0 | AppsFlyer, E-goi, Firebase Analytics, Crashlytics, Facebook, advertising ID |
| Spotify 9.2.6 | comScore, Branch, Crashlytics, Facebook switches, advertising ID (heavily obfuscated) |
| Circuit Go 2.0.0 | Firebase Analytics, Crashlytics, advertising ID |

Not handled: first-party telemetry (an app's own analytics, such as Spotify's event
sender, is different in every app and not a universal patch's job) and fraud-detection
SDKs needed for payments (Ravelin).
A rule that finds nothing in an app is reported as "not in this app". Other SDKs (Adjust,
Branch, Sentry, Amplitude...) need an app that ships them to write and check a rule
against.

Apps with anti-tamper protection (banking and payment apps often use Play Integrity, root
detection or an app shield) may refuse to run once re-signed. That happens with any
patch, and these patches do not try to get around it.

Example report (Ryanair 3.244.1, both patches):

```
Adobe Experience Cloud: 701 classes - 2 component(s) removed; its in-app code is turned off by "Disable tracker SDKs"
    removed receiver com.adobe.marketing.mobile.campaignclassic.internal.CampaignClassicPushBroadcastReceiver
    removed service com.adobe.marketing.mobile.ExtensionDiscoveryService
    kept    activity com.adobe.marketing.mobile.campaignclassic.internal.CampaignClassicPushTrackerActivity (activity, may be started from code)
Google CrashLytics: 337 classes - no component to remove; runs inside the app, turned off by "Disable tracker SDKs"
Snowplow: 178 classes - no component to remove; runs inside the app, turned off by "Disable tracker SDKs"
Google Tag Manager: 32 classes - 1 component(s) removed; its code can still run inside the app
Removed 5 component(s) of 3 tracker(s); 12 tracker(s) found in 1263 ms.
```

## Tracker list

`patches/src/main/resources/trackers/signatures.tsv` holds 562 class-name signatures from
the [Exodus Privacy](https://exodus-privacy.eu.org) tracker database, as bundled in
[TrackerControl](https://github.com/OxfordHCC/tracker-control-android) (GPLv3). The
`remove` column marks the signatures whose components are removed; the set is chosen in
`tools/import_tracker_signatures.py` (`REMOVE_NAMES`). Matches stop at name boundaries, so
`com.inmobi` (the InMobi ad SDK) does not match `com.inmobile` (InAuth's device security
SDK); `EXTRA_SIGNATURES` adds the few prefixes that relied on matching part of a word. To
refresh the list:

```sh
python3 tools/import_tracker_signatures.py <tracker-control>/app/src/main/res/values/arrays.xml
```

## Patches

<!-- PATCHES_START -->
> **[v1.3.1](https://github.com/miercolesv/tracker-neutralizer/releases/tag/v1.3.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **0 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Universal**](PATCHES.md#universal) | 2 | — | — |
<!-- PATCHES_END -->

## Building

```sh
tools/setup_build_env.sh ~/morphe-build      # patcher, Gradle plugin source, Android SDK
export ANDROID_HOME=~/morphe-build/android-sdk
./gradlew -PmorphePluginSource=$HOME/morphe-build/morphe-patches-gradle-plugin :patches:buildAndroid
```

`setup_build_env.sh` builds morphe-patcher from source into `~/.m2` (the Morphe package
registry needs a token) and installs `tools/maven-mirror.init.gradle.kts`, which sends
Maven Central requests to Google's mirror when Maven Central rate-limits the build.

Patch an APK on a computer (what Morphe Manager does on the phone):

```sh
./gradlew -PmorphePluginSource=... :runner:run \
  --args="patches/build/libs/patches-<version>.mpp app.apk out.apk key.p12 <alias> <password>"
```

## Tools

- `tools/tracker_survey.py <apk>`: lists the trackers with code in an APK and the manifest
  components that belong to them (needs `pip install androguard`).
- `tools/patch_app.sh <mpp> <app.apk | split-folder> <out> <key.p12> <alias> <password>`:
  patches an app on a computer; for a split app (unpacked .apkm/.xapk) it also re-signs
  every split with the same key and packs them into an `.apks` for SAI.
- `tools/package_census.py <apk>`: counts classes per package and lists analytics-looking
  URL strings, to find SDKs the Exodus list does not know.
- `tools/sdk_methods.py <apk> <class-regex>`: lists the methods an app's build kept in
  matching classes, to write and check `Disable tracker SDKs` rules.
- `tools/import_tracker_signatures.py`: rebuilds `signatures.tsv` from TrackerControl's
  list.
- `tools/setup_build_env.sh`, `tools/maven-mirror.init.gradle.kts`: local build setup.

## License

GPLv3. See `LICENSE` and `NOTICE`.
