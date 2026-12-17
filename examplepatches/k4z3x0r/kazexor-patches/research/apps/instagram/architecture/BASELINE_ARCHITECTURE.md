# Instagram — Clean REA Architecture Baseline

- **Package:** `com.instagram.android`
- **Baseline Version:** `459.0.0.47.68` (versionCode `386513489`)
- **Base APK SHA-256:** `d12d15e633ce9d76ccf903eec5f950e99404c2ca28d62d8ac2c99b89e58c79d3`
- **SDK Range:** minSdk `None` · targetSdk `37`
- **DEX / Splits:** `32` DEX files · `1` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.instagram.app.InstagramAppShell`
- **Launchable Activity:** `unknown`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 259,111 |
| Total Methods | 906,664 |
| Total Fields | 860,075 |
| App-Package Classes | 8,958 |
| Obfuscated Classes (heuristic) | 235,540 (90.9%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 565 / 103 / 64 / 25 |
| Native Libraries (.so) | 16 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `X` | 235,435 |
| `com.instagram.api` | 2,586 |
| `com.meta.hatch` | 2,139 |
| `com.facebook.wearable` | 662 |
| `com.meta.maps` | 644 |
| `com.facebook.rsys` | 636 |
| `com.google.android` | 626 |
| `com.crossapp.graphql` | 526 |
| `com.instagram.direct` | 498 |
| `com.facebook.messenger` | 420 |
| `com.instagram.creation` | 383 |
| `com.instagram.basel` | 316 |
| `com.facebook.assistant` | 315 |
| `com.facebook.cameracore` | 293 |
| `com.facebook.traffic` | 276 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `libc++_shared.so` | `arm64-v8a` | 430.4 | 0 |
| `libbreakpad.so` | `arm64-v8a` | 295.3 | 1 |
| `libfbunwindstack.so` | `arm64-v8a` | 275.0 | 0 |
| `libsuperpack-jni.so` | `arm64-v8a` | 253.2 | 2 |
| `libgraphics-core.so` | `arm64-v8a` | 207.4 | 3 |
| `libarcore_sdk_jni.so` | `arm64-v8a` | 114.5 | 40 |
| `libarcore_sdk_c.so` | `arm64-v8a` | 66.5 | 2 |
| `libsuperattic.so` | `arm64-v8a` | 65.5 | 1 |
| `libimage_processing_util_jni.so` | `arm64-v8a` | 28.3 | 6 |
| `libunwindstack_binary.so` | `arm64-v8a` | 10.4 | 0 |
| `libdatastore_shared_counter.so` | `arm64-v8a` | 10.1 | 4 |
| `libandroidx.graphics.path.so` | `arm64-v8a` | 9.7 | 1 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `MEDIUM`
- **Patch Kotlin Files Audited:** `25`
- **Referenced Host Classes Matched:** `4/5`
- **Missing Unique Classes:** `1`

### Missing / Renamed Class Symbols to Review
- `X.xxx`
