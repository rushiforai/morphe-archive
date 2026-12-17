# Google Maps — Clean REA Architecture Baseline

- **Package:** `com.google.android.apps.maps`
- **Baseline Version:** `26.49.00.1032234246` (versionCode `1068916962`)
- **Base APK SHA-256:** `6a1d9904b7bf92ba5007d04549bf65198bd19a16a937389d8a2de5d51f734527`
- **SDK Range:** minSdk `None` · targetSdk `37`
- **DEX / Splits:** `10` DEX files · `3` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.google.android.apps.gmm.base.app.GoogleMapsApplication`
- **Launchable Activity:** `com.google.android.maps.MapsActivity`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 72,696 |
| Total Methods | 369,303 |
| Total Fields | 346,354 |
| App-Package Classes | 2,166 |
| Obfuscated Classes (heuristic) | 69,660 (95.82%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 101 / 51 / 58 / 9 |
| Native Libraries (.so) | 19 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `defpackage` | 68,941 |
| `com.google.android` | 1,788 |
| `j$.util.stream` | 303 |
| `com.google.ar` | 259 |
| `j$.nio.file` | 104 |
| `j$.util` | 84 |
| `org.chromium.support_lib_boundary` | 82 |
| `org.chromium.net` | 70 |
| `androidx.camera.camera2` | 60 |
| `androidx.xr.arcore` | 53 |
| `androidx.appsearch.builtintypes` | 42 |
| `com.spotify.protocol` | 40 |
| `com.garmin.android` | 40 |
| `java.util.function` | 38 |
| `j$.util.concurrent` | 36 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `libgoogle3.so` | `arm64-v8a` | 37212.5 | 40 |
| `libelements.so` | `arm64-v8a` | 4913.9 | 8 |
| `libframesequence.so` | `arm64-v8a` | 277.5 | 1 |
| `libarcore_sdk_jni.so` | `arm64-v8a` | 148.4 | 40 |
| `libarcore_sdk_c.so` | `arm64-v8a` | 98.6 | 2 |
| `libnative_crash_handler_jni.so` | `arm64-v8a` | 51.8 | 5 |
| `libimage_processing_util_jni.so` | `arm64-v8a` | 37.3 | 8 |
| `libgmm-jni.so` | `arm64-v8a` | 18.3 | 1 |
| `libmappedcountercacheversionjni.so` | `arm64-v8a` | 18.3 | 4 |
| `libbase_native.so` | `arm64-v8a` | 18.2 | 1 |
| `libbridge_native.so` | `arm64-v8a` | 18.2 | 1 |
| `libclearcut_native.so` | `arm64-v8a` | 18.2 | 1 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `MEDIUM`
- **Patch Kotlin Files Audited:** `9`
- **Referenced Host Classes Matched:** `3/4`
- **Missing Unique Classes:** `1`

### Missing / Renamed Class Symbols to Review
- `io.grpc.Metadata`
