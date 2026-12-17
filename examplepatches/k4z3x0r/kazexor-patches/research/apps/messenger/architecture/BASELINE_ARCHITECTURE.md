# Messenger — Clean REA Architecture Baseline

- **Package:** `com.facebook.orca`
- **Baseline Version:** `590.0.0.61.199` (versionCode `348023597`)
- **Base APK SHA-256:** `332b80b0de078f2cf3b500568a32f72cfccfd027da6b457ca31320debaa7ad1e`
- **SDK Range:** minSdk `None` · targetSdk `37`
- **DEX / Splits:** `19` DEX files · `0` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.facebook.messenger.app.MessengerApplication`
- **Launchable Activity:** `unknown`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 181,753 |
| Total Methods | 609,769 |
| Total Fields | 625,195 |
| App-Package Classes | 18,186 |
| Obfuscated Classes (heuristic) | 155,546 (85.58%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 580 / 118 / 85 / 22 |
| Native Libraries (.so) | 14 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `X` | 155,468 |
| `com.facebook.messaging` | 6,785 |
| `com.meta.hatch` | 2,071 |
| `com.facebook.xapp` | 1,589 |
| `com.facebook.rsys` | 724 |
| `com.facebook.inspiration` | 644 |
| `com.facebook.ipc` | 615 |
| `com.facebook.wearable` | 601 |
| `com.meta.maps` | 598 |
| `com.crossapp.graphql` | 526 |
| `com.google.android` | 502 |
| `com.facebook.payments` | 388 |
| `com.mapbox.mapboxsdk` | 361 |
| `com.facebook.common` | 326 |
| `com.facebook.cameracore` | 285 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `libc++_shared.so` | `arm64-v8a` | 446.0 | 0 |
| `libmsgrquicksnapfireworks.so` | `arm64-v8a` | 392.3 | 1 |
| `libfbunwindstack.so` | `arm64-v8a` | 340.4 | 0 |
| `libsuperpack-jni.so` | `arm64-v8a` | 293.6 | 2 |
| `libgraphics-core.so` | `arm64-v8a` | 207.4 | 3 |
| `libbreakpad.so` | `arm64-v8a` | 160.7 | 1 |
| `libimage_processing_util_jni.so` | `arm64-v8a` | 28.3 | 6 |
| `libdistract-config.so` | `arm64-v8a` | 15.7 | 1 |
| `libunwindstack_binary.so` | `arm64-v8a` | 15.7 | 0 |
| `libappcomponentfactory-jni.so` | `arm64-v8a` | 15.2 | 1 |
| `libbreakpad_cpp_helper.so` | `arm64-v8a` | 11.9 | 0 |
| `libdextricks-early.so` | `arm64-v8a` | 11.0 | 1 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `HIGH`
- **Patch Kotlin Files Audited:** `120`
- **Referenced Host Classes Matched:** `103/115`
- **Missing Unique Classes:** `12`

### Missing / Renamed Class Symbols to Review
- `OADER_PKG.AlarmBasedUploadService`
- `OADER_PKG.Analytics2UploadService`
- `OADER_PKG.HighPriUploadRetryReceiver`
- `OADER_PKG.LollipopUploadService`
- `OGGER_PKG.GooglePlayUploadService`
- `OGGER_PKG.service.LollipopUploadSafeService`
- `X.28X`
- `X.6YH`
- `X.9LB`
- `X.A2m`
- `X.xxx`
- `org.json.JSONObject`
