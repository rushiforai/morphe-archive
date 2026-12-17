# Booking — Clean REA Architecture Baseline

- **Package:** `com.booking`
- **Baseline Version:** `71.8` (versionCode `32253`)
- **Base APK SHA-256:** `a2366e7d337bb63bc952a6c53188e70051d3a1f9a2147ffa3efb684a9767f02b`
- **SDK Range:** minSdk `None` · targetSdk `37`
- **DEX / Splits:** `17` DEX files · `2` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.booking.BookingApplication`
- **Launchable Activity:** `com.booking.startup.HomeActivity`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 177,580 |
| Total Methods | 683,921 |
| Total Fields | 876,504 |
| App-Package Classes | 114,033 |
| Obfuscated Classes (heuristic) | 3,991 (2.25%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 311 / 36 / 26 / 9 |
| Native Libraries (.so) | 12 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `com.google.android` | 14,523 |
| `com.booking.apollo` | 10,756 |
| `com.stripe.android` | 8,708 |
| `com.booking.flights` | 6,898 |
| `com.booking.type` | 6,056 |
| `com.booking.cars` | 5,369 |
| `com.booking.identity` | 5,241 |
| `com.booking.attractions` | 4,709 |
| `com.booking.rides` | 4,681 |
| `com.booking.saba` | 3,961 |
| `com.booking.bookingprocess` | 3,309 |
| `com.booking.payment` | 2,693 |
| `com.booking.android` | 2,371 |
| `com.booking.postbooking` | 2,208 |
| `kotlin.reflect.jvm` | 2,176 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `libconscrypt_jni.so` | `arm64-v8a` | 2804.2 | 1 |
| `libd124.so` | `arm64-v8a` | 1362.9 | 1 |
| `libleveldb_wrapper.so` | `arm64-v8a` | 1237.2 | 30 |
| `libTMXProfiling-8.0-93-jni.so` | `arm64-v8a` | 1189.4 | 1 |
| `liba440.so` | `arm64-v8a` | 776.2 | 1 |
| `libembrace-native.so` | `arm64-v8a` | 615.2 | 1 |
| `libbb7cbb.so` | `arm64-v8a` | 69.2 | 1 |
| `libfp.so` | `arm64-v8a` | 52.5 | 8 |
| `libimage_processing_util_jni.so` | `arm64-v8a` | 28.3 | 6 |
| `libandroidx.graphics.path.so` | `arm64-v8a` | 9.9 | 1 |
| `libdatastore_shared_counter.so` | `arm64-v8a` | 6.9 | 4 |
| `libsurface_util_jni.so` | `arm64-v8a` | 4.7 | 1 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `LOW`
- **Patch Kotlin Files Audited:** `3`
- **Referenced Host Classes Matched:** `7/7`
- **Missing Unique Classes:** `0`
