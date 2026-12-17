# Spotify — Clean REA Architecture Baseline

- **Package:** `com.spotify.music`
- **Baseline Version:** `9.2.8.2987` (versionCode `149442989`)
- **Base APK SHA-256:** `dd1f38d118910fce573d271f65e7c8d904fc7e5e6b0d914339a72587e21fd116`
- **SDK Range:** minSdk `None` · targetSdk `37`
- **DEX / Splits:** `14` DEX files · `3` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.spotify.music.SpotifyApplication`
- **Launchable Activity:** `unknown`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 113,986 |
| Total Methods | 528,891 |
| Total Fields | 431,545 |
| App-Package Classes | 8,749 |
| Obfuscated Classes (heuristic) | 99,887 (87.63%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 94 / 37 / 34 / 11 |
| Native Libraries (.so) | 12 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `p` | 98,775 |
| `com.google.android` | 1,347 |
| `io.reactivex.rxjava3` | 1,225 |
| `com.spotify.campfire` | 763 |
| `com.spotify.messaging` | 731 |
| `com.fasterxml.jackson` | 352 |
| `androidx.car.app` | 313 |
| `app.rive.runtime` | 295 |
| `com.spotify.player` | 277 |
| `com.spotify.wrapped` | 260 |
| `com.spotify.extendedmetadata` | 255 |
| `app.rive.core` | 231 |
| `com.google.gson` | 195 |
| `com.spotify.playlist` | 194 |
| `com.spotify.playlist4` | 184 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `liborbit-jni-spotify.so` | `arm64-v8a` | 26022.6 | 2 |
| `librive-android.so` | `arm64-v8a` | 3864.6 | 40 |
| `libcomScore.so` | `arm64-v8a` | 1796.1 | 40 |
| `libc++_shared.so` | `arm64-v8a` | 1262.6 | 0 |
| `libcrashlytics-common.so` | `arm64-v8a` | 738.1 | 0 |
| `libcrashlytics.so` | `arm64-v8a` | 191.0 | 1 |
| `libcrashlytics-handler.so` | `arm64-v8a` | 181.6 | 1 |
| `libimage_processing_util_jni.so` | `arm64-v8a` | 28.3 | 6 |
| `libandroidx.graphics.path.so` | `arm64-v8a` | 9.7 | 1 |
| `libcrashlytics-trampoline.so` | `arm64-v8a` | 9.4 | 0 |
| `librootChecker.so` | `arm64-v8a` | 6.6 | 3 |
| `libsurface_util_jni.so` | `arm64-v8a` | 4.7 | 1 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `LOW`
- **Patch Kotlin Files Audited:** `23`
- **Referenced Host Classes Matched:** `15/15`
- **Missing Unique Classes:** `0`
