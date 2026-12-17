# Duolingo — Clean REA Architecture Baseline

- **Package:** `com.duolingo`
- **Baseline Version:** `6.108.3` (versionCode `2514`)
- **Base APK SHA-256:** `2bffd094fdbcfaa8e0f1878190dd237b2d2c9d581384f3d80956b7a3513e2e2f`
- **SDK Range:** minSdk `None` · targetSdk `36`
- **DEX / Splits:** `10` DEX files · `2` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.duolingo.core.DuoApp`
- **Launchable Activity:** `unknown`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 94,742 |
| Total Methods | 432,282 |
| Total Fields | 378,243 |
| App-Package Classes | 10,623 |
| Obfuscated Classes (heuristic) | 62,710 (66.19%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 504 / 20 / 24 / 12 |
| Native Libraries (.so) | 30 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `defpackage` | 52,011 |
| `com.google.android` | 7,925 |
| `com.facebook.ads` | 3,739 |
| `com.duolingo.core` | 3,435 |
| `com.duolingo.data` | 3,194 |
| `com.bytedance.sdk` | 2,789 |
| `com.duolingo.feature` | 1,576 |
| `com.moloco.sdk` | 1,280 |
| `com.ironsource.adqualitysdk` | 1,094 |
| `com.unity3d.ads` | 1,090 |
| `com.unity3d.services` | 1,058 |
| `com.ironsource` | 926 |
| `com.vungle.ads` | 715 |
| `com.bytedance.adsdk` | 571 |
| `com.iab.omid` | 464 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `libil2cpp.so` | `arm64-v8a` | 47606.0 | 1 |
| `libonnxruntime.so` | `arm64-v8a` | 33406.9 | 8 |
| `libunity.so` | `arm64-v8a` | 22390.1 | 1 |
| `librive.so` | `arm64-v8a` | 8541.3 | 0 |
| `librive-android.so` | `arm64-v8a` | 5963.0 | 40 |
| `libUberchordAudio.so` | `arm64-v8a` | 1316.7 | 0 |
| `libc++_shared.so` | `arm64-v8a` | 1262.6 | 0 |
| `libsigner.so` | `arm64-v8a` | 1118.3 | 2 |
| `librlottie.so` | `arm64-v8a` | 676.2 | 0 |
| `libmain.so` | `arm64-v8a` | 591.8 | 40 |
| `lib_burst_generated.so` | `arm64-v8a` | 460.9 | 0 |
| `libtt_ugen_layout.so` | `arm64-v8a` | 430.3 | 1 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `LOW`
- **Patch Kotlin Files Audited:** `3`
- **Referenced Host Classes Matched:** `8/8`
- **Missing Unique Classes:** `0`
