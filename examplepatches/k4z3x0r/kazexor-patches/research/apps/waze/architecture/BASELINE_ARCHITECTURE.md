# Waze — Clean REA Architecture Baseline

- **Package:** `com.waze`
- **Baseline Version:** `5.30.0.0` (versionCode `1030761`)
- **Base APK SHA-256:** `3036155ecbab6c8c2aac938ad1ca50b6328b08a1f729f999c049fc822b7bca44`
- **SDK Range:** minSdk `None` · targetSdk `37`
- **DEX / Splits:** `10` DEX files · `4` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.waze.mobile.WazeMobileApplication`
- **Launchable Activity:** `unknown`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 62,603 |
| Total Methods | 481,034 |
| Total Fields | 260,143 |
| App-Package Classes | 19,397 |
| Obfuscated Classes (heuristic) | 26,617 (42.52%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 61 / 20 / 16 / 5 |
| Native Libraries (.so) | 8 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `androidx.compose.foundation` | 3,979 |
| `com.waze.jni` | 3,834 |
| `androidx.compose.material3` | 3,428 |
| `androidx.compose.ui` | 3,312 |
| `k.a` | 2,133 |
| `androidx.camera.camera2` | 1,983 |
| `com.google.android` | 1,708 |
| `com.waze.car_lib` | 1,536 |
| `androidx.media3.exoplayer` | 1,513 |
| `androidx.compose.material` | 1,368 |
| `androidx.camera.core` | 1,074 |
| `androidx.compose.runtime` | 1,074 |
| `com.waze.ui` | 937 |
| `com.waze.main_screen` | 928 |
| `com.google.firebase` | 841 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `libwaze.so` | `arm64-v8a` | 68744.4 | 40 |
| `libcrashlytics-common.so` | `arm64-v8a` | 5239.8 | 0 |
| `libcrashlytics.so` | `arm64-v8a` | 3100.1 | 1 |
| `libogg_opus_encoder.so` | `arm64-v8a` | 625.7 | 16 |
| `libcamerax_image_processing_util_jni.so` | `arm64-v8a` | 37.3 | 8 |
| `libcrashlytics-handler.so` | `arm64-v8a` | 26.8 | 1 |
| `libcrashlytics-trampoline.so` | `arm64-v8a` | 20.9 | 0 |
| `libandroidx.graphics.path.so` | `arm64-v8a` | 10.0 | 1 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `LOW`
- **Patch Kotlin Files Audited:** `3`
- **Referenced Host Classes Matched:** `3/3`
- **Missing Unique Classes:** `0`
