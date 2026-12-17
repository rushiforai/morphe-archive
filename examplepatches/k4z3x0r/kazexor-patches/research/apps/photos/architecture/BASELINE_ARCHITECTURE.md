# Google Photos — Clean REA Architecture Baseline

- **Package:** `com.google.android.apps.photos`
- **Baseline Version:** `8.4.0.1038368332` (versionCode `52841733`)
- **Base APK SHA-256:** `1771d384d9ec1e61e082dcb67491191aafdc76868331d2fc499cc48a63b1e512`
- **SDK Range:** minSdk `None` · targetSdk `37`
- **DEX / Splits:** `9` DEX files · `4` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.google.android.apps.photos.PhotosRoot_Application`
- **Launchable Activity:** `com.google.android.apps.photos.home.HomeActivity`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 74,296 |
| Total Methods | 346,222 |
| Total Fields | 329,506 |
| App-Package Classes | 1,608 |
| Obfuscated Classes (heuristic) | 71,752 (96.58%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 325 / 64 / 54 / 16 |
| Native Libraries (.so) | 10 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `defpackage` | 71,177 |
| `com.google.android` | 1,469 |
| `j$.util.stream` | 202 |
| `androidx.media.filterfw` | 146 |
| `androidx.media.filterpacks` | 123 |
| `j$.nio.file` | 114 |
| `org.chromium.support_lib_boundary` | 82 |
| `j$.util` | 79 |
| `org.chromium.net` | 69 |
| `androidx.camera.camera2` | 61 |
| `com.google.vr` | 44 |
| `j$.time` | 38 |
| `j$.time.chrono` | 38 |
| `j$.time.format` | 37 |
| `j$.util.concurrent` | 34 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `libnative.so` | `arm64-v8a` | 59101.0 | 40 |
| `libsqlite3x.so` | `arm64-v8a` | 1749.9 | 1 |
| `liboliveoil.so` | `arm64-v8a` | 83.8 | 11 |
| `libgraphics-core.so` | `arm64-v8a` | 71.7 | 3 |
| `libfilterframework_jni.so` | `arm64-v8a` | 67.6 | 23 |
| `libnative_crash_handler_jni.so` | `arm64-v8a` | 51.7 | 5 |
| `libcamerax_image_processing_util_jni.so` | `arm64-v8a` | 37.3 | 8 |
| `libmedia3EffectJNI.so` | `arm64-v8a` | 18.6 | 1 |
| `libandroidx.graphics.path.so` | `arm64-v8a` | 10.0 | 1 |
| `libdatastore_shared_counter.so` | `arm64-v8a` | 9.4 | 4 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `LOW`
- **Patch Kotlin Files Audited:** `13`
- **Referenced Host Classes Matched:** `3/3`
- **Missing Unique Classes:** `0`
