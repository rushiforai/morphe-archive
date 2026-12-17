# Reddit — Clean REA Architecture Baseline

- **Package:** `com.reddit.frontpage`
- **Baseline Version:** `2026.50.0` (versionCode `2650001`)
- **Base APK SHA-256:** `862256ef1e56d1929fde38c86285f00ec9edcc256a0a76c3a936af0deca36aac`
- **SDK Range:** minSdk `None` · targetSdk `36`
- **DEX / Splits:** `11` DEX files · `4` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.reddit.frontpage.FrontpageApplication`
- **Launchable Activity:** `unknown`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 102,311 |
| Total Methods | 443,544 |
| Total Fields | 418,821 |
| App-Package Classes | 31,763 |
| Obfuscated Classes (heuristic) | 70,069 (68.49%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 60 / 17 / 16 / 6 |
| Native Libraries (.so) | 4 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `defpackage` | 62,314 |
| `com.reddit.mod` | 3,377 |
| `com.reddit.data` | 2,561 |
| `com.reddit.auth` | 1,639 |
| `com.reddit.matrix` | 1,370 |
| `com.reddit.feeds` | 1,355 |
| `com.reddit.postdetail` | 1,020 |
| `org.matrix.android` | 1,014 |
| `com.reddit.domain` | 998 |
| `com.google.android` | 961 |
| `com.reddit.screen` | 863 |
| `com.reddit.ads` | 694 |
| `com.reddit.screens` | 686 |
| `com.reddit.comments` | 680 |
| `com.reddit.notification` | 617 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `libcronet.155.0.8059.16.so` | `arm64-v8a` | 7170.9 | 1 |
| `libreddit-ndk.so` | `arm64-v8a` | 23.4 | 1 |
| `libdatastore_shared_counter.so` | `arm64-v8a` | 10.1 | 4 |
| `libandroidx.graphics.path.so` | `arm64-v8a` | 9.9 | 1 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `LOW`
- **Patch Kotlin Files Audited:** `3`
- **Referenced Host Classes Matched:** `4/4`
- **Missing Unique Classes:** `0`
