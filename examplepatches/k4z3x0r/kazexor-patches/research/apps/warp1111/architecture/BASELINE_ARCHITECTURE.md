# 1.1.1.1 WARP — Clean REA Architecture Baseline

- **Package:** `com.cloudflare.onedotonedotonedotone`
- **Baseline Version:** `6.38.12` (versionCode `5722`)
- **Base APK SHA-256:** `605a432c2bfb0d351920bd007ee4d97b4f72c386ddc0a4890dc6834ab87c3f92`
- **SDK Range:** minSdk `None` · targetSdk `36`
- **DEX / Splits:** `2` DEX files · `3` split APKs · ABIs `arm64-v8a`
- **Application Class:** `com.cloudflare.app.App`
- **Launchable Activity:** `com.cloudflare.app.presentation.main.SplashActivity`

## Codebase & Obfuscation Metrics

| Metric | Value |
|---|---|
| Total Classes | 24,470 |
| Total Methods | 74,214 |
| Total Fields | 51,402 |
| App-Package Classes | 2,934 |
| Obfuscated Classes (heuristic) | 649 (2.65%) |
| Priority Java Decompiled | 120 (errors: 0) |
| Priority Smali Disassembled | 60 (errors: 0) |
| Activities / Services / Receivers / Providers | 40 / 13 / 9 / 6 |
| Native Libraries (.so) | 9 |

## Top Package Modules

| Package Prefix | Classes |
|---|---:|
| `com.google.android` | 3,821 |
| `com.cloudflare.app` | 2,793 |
| `com.google.common` | 1,944 |
| `io.reactivex.internal` | 1,467 |
| `com.google.firebase` | 961 |
| `com.android.dx` | 598 |
| `uniffi.warp_mobile` | 479 |
| `androidx.datastore.preferences` | 393 |
| `kotlinx.coroutines.flow` | 358 |
| `zendesk.classic.messaging` | 321 |
| `zendesk.support.request` | 278 |
| `com.android.billingclient` | 273 |
| `androidx.core.view` | 263 |
| `androidx.appcompat.widget` | 263 |
| `androidx.constraintlayout.core` | 247 |

## Top Native Libraries

| Library | ABI | Size (KB) | JNI Exports |
|---|---|---:|---:|
| `libwarp_mobile.so` | `arm64-v8a` | 30304.8 | 2 |
| `libnativetunnel.so` | `arm64-v8a` | 6246.7 | 3 |
| `libcrashlytics-common.so` | `arm64-v8a` | 738.1 | 0 |
| `libtun2socks.so` | `arm64-v8a` | 210.6 | 2 |
| `libcrashlytics.so` | `arm64-v8a` | 191.0 | 1 |
| `libcrashlytics-handler.so` | `arm64-v8a` | 181.6 | 1 |
| `libjnidispatch.so` | `arm64-v8a` | 172.4 | 40 |
| `libtraceroute.so` | `arm64-v8a` | 95.9 | 2 |
| `libcrashlytics-trampoline.so` | `arm64-v8a` | 9.4 | 0 |

## Patch Compatibility Baseline (Static Symbol Cross-Reference)

- **Risk Rating:** `LOW`
- **Patch Kotlin Files Audited:** `3`
- **Referenced Host Classes Matched:** `6/6`
- **Missing Unique Classes:** `0`
