# Facebook Lite — Clean REA Architecture Baseline

- **Package:** `com.facebook.lite`
- **Baseline Version:** `542.0.0.7.103` (versionCode `517801948`)
- **Base APK SHA-256:** `ba68aa25f2b36c6ebce33ee78c4797a63f7fe3bc5650304b95c7ad43bff4fa96`
- **SDK Range:** minSdk `None` · targetSdk `36`
- **DEX / Splits:** `1` DEX files · `0` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.facebook.lite.ClientApplicationSplittedShell`
- **Launchable Activity:** `com.facebook.lite.MainActivity`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 787 |
| Total Methods | 3,297 |
| Total Fields | 3,637 |
| App-Package Classes | 78 |
| Obfuscated Classes (heuristic) | 709 (90.09%) |
| Priority Java Decompiled | 57 (errors: 0) |
| Priority Smali Disassembled | 57 (errors: 0) |
| Activities / Services / Receivers / Providers | 50 / 48 / 49 / 14 |
| Native Libraries (.so) | 2 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `X` | 706 |
| `com.facebook.lite` | 30 |
| `com.facebook.errorreporting` | 10 |
| `com.facebook.common` | 9 |
| `com.facebook.soloader` | 8 |
| `com.facebook.superpack` | 7 |
| `com.facebook.systrace` | 3 |
| `com.facebook.perf` | 2 |
| `com.facebook.appcomponentmanager` | 2 |
| `kotlin.coroutines.jvm` | 1 |
| `com.facebook.video` | 1 |
| `com.facebook.xzdecoder` | 1 |
| `com.facebook.analytics` | 1 |
| `redex` | 1 |
| `com.facebook.messaging` | 1 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `libsuperpack-jni.so` | `arm64-v8a` | 180.1 | 2 |
| `libbreakpad_cpp_helper.so` | `arm64-v8a` | 7.0 | 0 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `LOW`
- **Patch Kotlin Files Audited:** `10`
- **Referenced Host Classes Matched:** `2/2`
- **Missing Unique Classes:** `0`
