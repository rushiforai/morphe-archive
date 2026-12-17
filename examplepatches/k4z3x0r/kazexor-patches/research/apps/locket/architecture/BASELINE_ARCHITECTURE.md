# Locket Widget — Clean REA Architecture Baseline

- **Package:** `com.locket.Locket`
- **Baseline Version:** `2.5.0` (versionCode `678`)
- **Base APK SHA-256:** `15192388f032542b72219b7238adce4df1ab5cc96d16c7e1b74f1d286479212a`
- **SDK Range:** minSdk `None` · targetSdk `36`
- **DEX / Splits:** `3` DEX files · `3` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.locket.app.LocketApplication`
- **Launchable Activity:** `unknown`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 23,843 |
| Total Methods | 102,779 |
| Total Fields | 88,513 |
| App-Package Classes | 48 |
| Obfuscated Classes (heuristic) | 17,986 (75.44%) |
| Priority Java Decompiled | 34 (errors: 0) |
| Priority Smali Disassembled | 34 (errors: 0) |
| Activities / Services / Receivers / Providers | 57 / 12 / 10 / 3 |
| Native Libraries (.so) | 5 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `defpackage` | 17,296 |
| `com.google.android` | 4,770 |
| `com.appsflyer.internal` | 367 |
| `io.sentry` | 231 |
| `io.sentry.android` | 154 |
| `androidx.camera.camera2` | 61 |
| `okhttp3` | 51 |
| `okhttp3.internal.http2` | 49 |
| `okhttp3.internal.platform` | 43 |
| `io.sentry.protocol` | 41 |
| `org.chromium.support_lib_boundary` | 41 |
| `org.chromium.net` | 38 |
| `com.google.firebase` | 33 |
| `androidx.camera.video` | 26 |
| `com.appsflyer` | 25 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `libbarhopper_v3.so` | `arm64-v8a` | 4830.8 | 8 |
| `libimage_processing_util_jni.so` | `arm64-v8a` | 31.8 | 8 |
| `libandroidx.graphics.path.so` | `arm64-v8a` | 9.7 | 1 |
| `libdatastore_shared_counter.so` | `arm64-v8a` | 6.9 | 4 |
| `libsurface_util_jni.so` | `arm64-v8a` | 4.8 | 1 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `HIGH`
- **Patch Kotlin Files Audited:** `180`
- **Referenced Host Classes Matched:** `12/74`
- **Missing Unique Classes:** `51`

### Missing / Renamed Class Symbols to Review
- `K6.f`
- `com.amplitude.reactnative.AmplitudeReactNativeModule`
- `com.appsflyer.reactnative.RNAppsFlyerModule`
- `com.facebook.react.bridge.Callback`
- `com.facebook.react.bridge.Promise`
- `com.facebook.react.bridge.ReactMethod`
- `com.facebook.react.bridge.ReadableMap`
- `com.facebook.react.modules.intent.IntentModule`
- `com.google.firebase.analytics.FirebaseAnalytics`
- `com.google.firebase.crashlytics.FirebaseCrashlytics`
- `com.google.firebase.sessions.FirebaseSessionsRegistrar`
- `com.google.firebase.sessions.SessionLifecycleService`
- `com.locket.Locket.Ads.NimbusAdsModule`
- `com.locket.Locket.Analytics.AnalyticsModule`
- `com.locket.Locket.AppUpdateModule`
- `com.locket.Locket.BackdropColor.BackdropColorModule`
- `com.locket.Locket.CameraConfig.CameraConfigModule`
- `com.locket.Locket.CameraDebug.CameraDebugModule`
- `com.locket.Locket.ChromeRamp.ChromeRampViewManager`
- `com.locket.Locket.ColorFill.ColorFillViewManager`
- `com.locket.Locket.DailyReminder.DailyReminderModule`
- `com.locket.Locket.G`
- `com.locket.Locket.MainActivity`
- `com.locket.Locket.MainApplication`
- `com.locket.Locket.Modules.ChangeIconModule`
- `com.locket.Locket.NotificationHandler`
- `com.locket.Locket.NotificationWorker`
- `com.locket.Locket.VideoTransformer`
- `com.locket.Locket.Volume.VolumeButtonModule`
- `com.margelo.nitro.camera.CapturePhotoSettings`
