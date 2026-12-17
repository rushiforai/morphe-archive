# Threads — Clean REA Architecture Baseline

- **Package:** `com.instagram.barcelona`
- **Baseline Version:** `459.0.0.50.69` (versionCode `512908289`)
- **Base APK SHA-256:** `d1c09211960cda3289c0e36597488d7ae806893d6651c4e2a37ff3984b260046`
- **SDK Range:** minSdk `None` · targetSdk `37`
- **DEX / Splits:** `20` DEX files · `2` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.instagram.barcelona.app.BarcelonaAppShell`
- **Launchable Activity:** `com.instagram.barcelona.mainactivity.BarcelonaActivity`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 154,748 |
| Total Methods | 559,461 |
| Total Fields | 516,925 |
| App-Package Classes | 8,089 |
| Obfuscated Classes (heuristic) | 133,703 (86.4%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 107 / 75 / 59 / 10 |
| Native Libraries (.so) | 87 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `X` | 133,628 |
| `com.instagram.api` | 2,519 |
| `com.meta.hatch` | 2,143 |
| `com.instagram.barcelona` | 1,907 |
| `com.meta.maps` | 644 |
| `com.facebook.rsys` | 628 |
| `com.facebook.wearable` | 580 |
| `com.crossapp.graphql` | 526 |
| `com.google.android` | 454 |
| `com.facebook.messenger` | 419 |
| `com.instagram.direct` | 316 |
| `com.facebook.assistant` | 307 |
| `com.facebook.cameracore` | 287 |
| `com.instagram.basel` | 286 |
| `org.webrtc` | 269 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `libstartup.so` | `arm64-v8a` | 20387.2 | 39 |
| `libarmerged.so` | `arm64-v8a` | 19477.0 | 1 |
| `libmsysmerged.so` | `arm64-v8a` | 9878.4 | 1 |
| `libscrollmerged.so` | `arm64-v8a` | 5775.8 | 40 |
| `libthreadsmerged.so` | `arm64-v8a` | 3971.1 | 4 |
| `libcompphotomerged.so` | `arm64-v8a` | 2189.7 | 1 |
| `libtigonmoq.so` | `arm64-v8a` | 1344.6 | 1 |
| `libheramerged.so` | `arm64-v8a` | 903.3 | 40 |
| `libearlystartup.so` | `arm64-v8a` | 797.8 | 1 |
| `libvoicemsgmerged.so` | `arm64-v8a` | 780.4 | 17 |
| `libhatch.so` | `arm64-v8a` | 706.2 | 1 |
| `librtcmerged.so` | `arm64-v8a` | 553.5 | 1 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `LOW`
- **Patch Kotlin Files Audited:** `3`
- **Referenced Host Classes Matched:** `4/4`
- **Missing Unique Classes:** `0`
