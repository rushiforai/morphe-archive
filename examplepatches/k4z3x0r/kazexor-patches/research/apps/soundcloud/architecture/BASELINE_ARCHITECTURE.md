# SoundCloud — Clean REA Architecture Baseline

- **Package:** `com.soundcloud.android`
- **Baseline Version:** `2026.12.04-release` (versionCode `384070`)
- **Base APK SHA-256:** `d9796092210f847b8c1a54dd45b4ad395d0d81168cffad485f7d05539419eb4c`
- **SDK Range:** minSdk `None` · targetSdk `37`
- **DEX / Splits:** `8` DEX files · `1` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.soundcloud.android.app.RealSoundCloudApplication`
- **Launchable Activity:** `com.soundcloud.android.launcher.LauncherActivity`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 101,540 |
| Total Methods | 420,162 |
| Total Fields | 286,981 |
| App-Package Classes | 29,078 |
| Obfuscated Classes (heuristic) | 7,303 (7.19%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 137 / 22 / 31 / 15 |
| Native Libraries (.so) | 7 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `com.soundcloud.android` | 29,043 |
| `com.google.android` | 17,471 |
| `com.facebook.ads` | 3,454 |
| `androidx.compose.foundation` | 2,437 |
| `kotlin.reflect.jvm` | 2,381 |
| `androidx.compose.ui` | 2,193 |
| `com.google.firebase` | 2,149 |
| `com.google.common` | 1,959 |
| `io.reactivex.rxjava3` | 1,901 |
| `com.google.crypto` | 1,416 |
| `com.fasterxml.jackson` | 1,254 |
| `androidx.media3.exoplayer` | 1,085 |
| `androidx.glance.appwidget` | 942 |
| `com.onetrust.otpublishers` | 852 |
| `androidx.compose.runtime` | 840 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `librive-android.so` | `arm64-v8a` | 5479.4 | 40 |
| `libcomScore.so` | `arm64-v8a` | 1829.7 | 40 |
| `libc++_shared.so` | `arm64-v8a` | 1262.6 | 0 |
| `libsentry.so` | `arm64-v8a` | 749.1 | 0 |
| `libsentry-android.so` | `arm64-v8a` | 17.9 | 16 |
| `libdatastore_shared_counter.so` | `arm64-v8a` | 10.1 | 4 |
| `libandroidx.graphics.path.so` | `arm64-v8a` | 9.9 | 1 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `LOW`
- **Patch Kotlin Files Audited:** `3`
- **Referenced Host Classes Matched:** `11/11`
- **Missing Unique Classes:** `0`
