# Facebook — Clean REA Architecture Baseline

- **Package:** `com.facebook.katana`
- **Baseline Version:** `590.1.0.55.111` (versionCode `708024990`)
- **Base APK SHA-256:** `18739b87227485ff304bd488e54cbacd430625995182cd61ae444560c143b208`
- **SDK Range:** minSdk `None` · targetSdk `37`
- **DEX / Splits:** `35` DEX files · `7` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.facebook.katana.app.FacebookApplication`
- **Launchable Activity:** `unknown`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 285,082 |
| Total Methods | 960,949 |
| Total Fields | 856,327 |
| App-Package Classes | 17,918 |
| Obfuscated Classes (heuristic) | 259,251 (90.94%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 1095 / 146 / 114 / 31 |
| Native Libraries (.so) | 18 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `X` | 259,169 |
| `com.meta.hatch` | 2,062 |
| `com.facebook.messaging` | 1,605 |
| `com.facebook.xapp` | 933 |
| `com.facebook.inspiration` | 922 |
| `com.facebook.ipc` | 658 |
| `com.facebook.rsys` | 649 |
| `com.facebook.messaginginblue` | 639 |
| `com.meta.maps` | 598 |
| `com.google.android` | 562 |
| `com.facebook.composer` | 547 |
| `com.crossapp.graphql` | 531 |
| `com.facebook.traffic` | 415 |
| `com.facebook.feed` | 397 |
| `com.facebook.common` | 385 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `d.libhelium.so` | `arm64-v8a` | 141698.6 | 40 |
| `libhelium_standalone.dex.so` | `arm64-v8a` | 2121.0 | 0 |
| `libc++_shared.so` | `arm64-v8a` | 402.9 | 0 |
| `libsuperpack-jni.so` | `arm64-v8a` | 386.6 | 2 |
| `libfbunwindstack.so` | `arm64-v8a` | 261.5 | 0 |
| `libgraphics-core.so` | `arm64-v8a` | 207.4 | 3 |
| `libbreakpad.so` | `arm64-v8a` | 145.7 | 1 |
| `libsuperattic.so` | `arm64-v8a` | 64.5 | 1 |
| `libimage_processing_util_jni.so` | `arm64-v8a` | 28.3 | 6 |
| `libachilles-jni.so` | `arm64-v8a` | 18.7 | 1 |
| `libappcomponentfactory-jni.so` | `arm64-v8a` | 10.7 | 1 |
| `libunwindstack_binary.so` | `arm64-v8a` | 10.6 | 0 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `LOW`
- **Patch Kotlin Files Audited:** `3`
- **Referenced Host Classes Matched:** `5/5`
- **Missing Unique Classes:** `0`
