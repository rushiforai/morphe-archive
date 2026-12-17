# Netflix — Clean REA Architecture Baseline

- **Package:** `com.netflix.mediaclient`
- **Baseline Version:** `9.95.0 build 3 74836` (versionCode `74836`)
- **Base APK SHA-256:** `d81a052df2e7451a1fb7d6bc59aa491cc4da72d48c4e43260bb522216ebbdcd2`
- **SDK Range:** minSdk `None` · targetSdk `37`
- **DEX / Splits:** `6` DEX files · `3` split APKs · ABIs `arm64-v8a`
- **Application Class:** `o.ApplicationC17538htV`
- **Launchable Activity:** `com.netflix.mediaclient.ui.launch.UIWebViewActivity`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 79,263 |
| Total Methods | 327,402 |
| Total Fields | 221,128 |
| App-Package Classes | 816 |
| Obfuscated Classes (heuristic) | 75,260 (94.95%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 99 / 22 / 14 / 6 |
| Native Libraries (.so) | 12 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `o` | 48,789 |
| `com.google.mediapipe` | 1,055 |
| `com.google.protobuf` | 736 |
| `com.netflix.mediaclient` | 718 |
| `o.C18766ibZ` | 420 |
| `o.C19338igb` | 420 |
| `com.google.android` | 355 |
| `io.reactivex.internal` | 314 |
| `o.C19784ije` | 299 |
| `o.C19927ijf` | 298 |
| `o.C18608iaR` | 201 |
| `o.C19125ieR` | 201 |
| `o.C20605irQ` | 193 |
| `o.C20512irL` | 192 |
| `o.C21157itM` | 187 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `libmediapipe_tasks_jni.so` | `arm64-v8a` | 15596.8 | 40 |
| `libcronet.155.0.8059.16.so` | `arm64-v8a` | 7170.9 | 1 |
| `libsqlcipher.so` | `arm64-v8a` | 2061.5 | 1 |
| `libbc75.so` | `arm64-v8a` | 1641.8 | 1 |
| `libbugsnag-ndk.so` | `arm64-v8a` | 1127.7 | 1 |
| `libavif_android.so` | `arm64-v8a` | 848.2 | 11 |
| `libimage_processing_util_jni.so` | `arm64-v8a` | 31.8 | 8 |
| `libbugsnag-plugin-android-anr.so` | `arm64-v8a` | 13.3 | 3 |
| `libdatastore_shared_counter.so` | `arm64-v8a` | 10.1 | 4 |
| `libandroidx.graphics.path.so` | `arm64-v8a` | 9.9 | 1 |
| `libbugsnag-root-detection.so` | `arm64-v8a` | 8.5 | 3 |
| `libsurface_util_jni.so` | `arm64-v8a` | 4.8 | 1 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `HIGH`
- **Patch Kotlin Files Audited:** `66`
- **Referenced Host Classes Matched:** `10/16`
- **Missing Unique Classes:** `4`

### Missing / Renamed Class Symbols to Review
- `com.netflix.cl.Logger`
- `o.lfH`
- `o.ovI`
- `org.json.JSONObject`
