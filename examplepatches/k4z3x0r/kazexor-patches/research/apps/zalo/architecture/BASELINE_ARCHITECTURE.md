# Zalo — Clean REA Architecture Baseline

- **Package:** `com.zing.zalo`
- **Baseline Version:** `26.12.01` (versionCode `261201901`)
- **Base APK SHA-256:** `ed05c24edb0fc3ce3e752a9cf3ebe0bd6d89ab1bbbde47467f0b3857b5fa6b20`
- **SDK Range:** minSdk `None` · targetSdk `37`
- **DEX / Splits:** `6` DEX files · `2` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.zing.zalo.MainApplication`
- **Launchable Activity:** `unknown`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 54,030 |
| Total Methods | 257,115 |
| Total Fields | 280,647 |
| App-Package Classes | 5,860 |
| Obfuscated Classes (heuristic) | 38,420 (71.11%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 45 / 31 / 19 / 9 |
| Native Libraries (.so) | 44 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `defpackage` | 37,845 |
| `com.zing.zalo` | 5,814 |
| `org.bouncycastle.jcajce` | 2,026 |
| `org.bouncycastle.pqc` | 1,732 |
| `com.google.android` | 1,509 |
| `org.bouncycastle.crypto` | 1,002 |
| `org.bouncycastle.asn1` | 772 |
| `kotlinx.coroutines.flow` | 395 |
| `com.adtima.ads` | 360 |
| `org.bouncycastle.oer` | 315 |
| `org.bouncycastle.math` | 267 |
| `kotlinx.coroutines` | 145 |
| `org.bouncycastle.jce` | 131 |
| `kotlinx.coroutines.channels` | 121 |
| `org.bouncycastle.util` | 83 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `libavcodec.so` | `arm64-v8a` | 10886.0 | 0 |
| `libzrtc.so` | `arm64-v8a` | 8718.3 | 3 |
| `libzinstant.so` | `arm64-v8a` | 7123.5 | 1 |
| `libzalosqlite.so` | `arm64-v8a` | 5946.6 | 38 |
| `libznetwork.so` | `arm64-v8a` | 3846.8 | 34 |
| `libopus.so` | `arm64-v8a` | 3684.7 | 0 |
| `libzjxl.so` | `arm64-v8a` | 3593.8 | 19 |
| `libavfilter.so` | `arm64-v8a` | 3092.3 | 0 |
| `libcurl.so` | `arm64-v8a` | 2363.7 | 0 |
| `libzmedia.so` | `arm64-v8a` | 2358.9 | 15 |
| `libz3rdparty.so` | `arm64-v8a` | 2226.5 | 0 |
| `libcocos2dcpp.so` | `arm64-v8a` | 2191.2 | 30 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `MEDIUM`
- **Patch Kotlin Files Audited:** `153`
- **Referenced Host Classes Matched:** `184/194`
- **Missing Unique Classes:** `1`

### Missing / Renamed Class Symbols to Review
- `org.json.JSONObject`
