# Tinder — Clean REA Architecture Baseline

- **Package:** `com.tinder`
- **Baseline Version:** `17.47.0` (versionCode `17470025`)
- **Base APK SHA-256:** `264b4d8503c8f6c3b02859362c888300451f9223f802b022b37e017adb2d5be0`
- **SDK Range:** minSdk `None` · targetSdk `36`
- **DEX / Splits:** `9` DEX files · `3` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.tinder.application.ReleaseTinderApplication`
- **Launchable Activity:** `unknown`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 80,374 |
| Total Methods | 361,182 |
| Total Fields | 296,488 |
| App-Package Classes | 10,895 |
| Obfuscated Classes (heuristic) | 55,841 (69.48%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 224 / 19 / 21 / 8 |
| Native Libraries (.so) | 17 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `defpackage` | 51,295 |
| `com.google.android` | 3,677 |
| `com.facebook.ads` | 3,445 |
| `com.tinder.generated` | 2,414 |
| `com.tinder.library` | 2,242 |
| `ads_mobile_sdk` | 2,026 |
| `kotlin.reflect.jvm` | 1,575 |
| `com.tinder.api` | 1,574 |
| `com.mtch.coe` | 1,448 |
| `com.facetec.sdk` | 1,046 |
| `com.tinder.feature` | 888 |
| `com.tinder.profile` | 695 |
| `com.appsflyer.internal` | 359 |
| `com.tinder.proto` | 314 |
| `app.rive.runtime` | 288 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `librive-android.so` | `arm64-v8a` | 5828.1 | 40 |
| `libLiteRt.so` | `arm64-v8a` | 5497.8 | 40 |
| `libopencv_core.so` | `arm64-v8a` | 4120.0 | 0 |
| `libFaceMeSDK.so` | `arm64-v8a` | 3808.5 | 0 |
| `libopencv_imgproc.so` | `arm64-v8a` | 3514.9 | 0 |
| `libcoreface.so` | `arm64-v8a` | 2271.3 | 0 |
| `libPhoenixAndroid.so` | `arm64-v8a` | 1885.6 | 0 |
| `libe788.so` | `arm64-v8a` | 1542.6 | 1 |
| `libc++_shared.so` | `arm64-v8a` | 1262.6 | 0 |
| `libomp.so` | `arm64-v8a` | 942.4 | 0 |
| `libsentry.so` | `arm64-v8a` | 866.9 | 0 |
| `liblitert_jni.so` | `arm64-v8a` | 516.9 | 30 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `LOW`
- **Patch Kotlin Files Audited:** `3`
- **Referenced Host Classes Matched:** `5/5`
- **Missing Unique Classes:** `0`
