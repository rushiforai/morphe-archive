# Khalti

- Package: `com.khalti`
- Play Store ID: `com.khalti`
- Analyzed version: 3.48.01 (261211164)
- minSdk 32, targetSdk 36
- Distribution: XAPK (base + ABI/density/locale splits)
- Type: Flutter app - business logic is AOT Dart in `libapp.so`; patches below only reach the Android shell
- High-security: yes (licensed PSP wallet). Re-signing breaks Play Integrity and can put accounts at risk.

## Patches

| Patch | Target | Hook | Status |
|---|---|---|---|
| Disable PairIP license check | `Lcom/pairip/licensecheck/LicenseClient;->checkLicense(Landroid/content/Context;)V` | `returnEarly()` | implemented |
| Disable Sentry telemetry | `Lio/sentry/SentryOptions;->setDsn(Ljava/lang/String;)V` | `returnEarly()` | implemented |
| Disable CleverTap lifecycle tracking | `Lcom/clevertap/android/sdk/Application;->onCreate()V` | remove `registerActivityLifecycleCallbacks` | implemented |
| Disable Firebase Analytics collection | `AndroidManifest.xml` metadata | `firebase_analytics_collection_enabled=false`, `google_analytics_automatic_screen_reporting_enabled=false` | implemented |
| Disable Crashlytics collection | `AndroidManifest.xml` metadata | `firebase_crashlytics_collection_enabled=false` | implemented |
| Disable AppMeasurement components | `AndroidManifest.xml` components | `AppMeasurementReceiver`/`Service`/`JobService` `enabled=false` | implemented |
| Remove Sentry manifest providers | `AndroidManifest.xml` providers | remove `SentryPerformanceProvider` and `SentryNdkPreloadProvider` | implemented |

## Not patchable

| Candidate | Why |
|---|---|
| SSL pinning | No pins in the shell; Dart-side pinning in `libapp.so` is unreachable from smali |
| Play Integrity / App Check | Verdict is server-side; a re-signed APK cannot pass |
| Ads | No ad SDK present |
| Premium / feature gates | Server or Dart only; no native entitlement field |
| Root / emulator bypass | Dex only reports the flags into telemetry; enforcement is Dart AOT |
| FirebaseInitProvider | Disabling it stops every Firebase product, including push notifications |

## Notes

- PairIP patch only removes the local anti-tamper gate; Khalti's account, KYC and transaction checks are server-side.
- CleverTap, Firebase, Crashlytics, AppMeasurement and Sentry patches are optional and off by default.
- Disabling Crashlytics or Sentry stops crash reporting; CleverTap in-app notifications may stop when its lifecycle tracking is disabled.
- The smali tree was regenerated per dex file; `com/khalti/` contains only `MainActivity`.
