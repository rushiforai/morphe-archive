# Supported Google Photos Versions

## 1. Version-Agnostic Patch Compatibility (`v1.1.0+`)

Starting in **`v1.1.0`**, `GPhotos-MediaScanner` declares **version-agnostic compatibility (`version = null`, zero hard version lock)** for both:
- `com.google.android.apps.photos` (original Google Photos)
- `app.morphe.android.apps.photos` (Morphe renamed coexistence package)

All bytecode fingerprints use version-resilient structural signatures, Android framework calls, and string/constant anchors rather than hardcoded obfuscated class or method names. Optional hooks (such as hardcoded `209715200L` size-limit checks when a build uses server-side flags) fall back gracefully without failing the patch.

### Primary Verified Baseline

| Version Name | Version Code | Package Name(s) Supported | Target SDK / Min SDK | Supported ABIs | Verification Level |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`7.92.0.977185651` (`7.92.x`)** | `52372370` | `com.google.android.apps.photos`, `app.morphe.android.apps.photos` | `minSdk 24`, `targetSdk 37` | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` | **Primary verified baseline** — physical **FYT L6315 UIS7862 (Android 10)** USB video discovery & cloud backup + API 29/35 emulators + 5-config matrix (`A..E`) |
| **`7.96.0.996044120`** | `52514927` | `com.google.android.apps.photos`, `app.morphe.android.apps.photos` | `minSdk 24`, `targetSdk 37` | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` | Full static DEX analysis, combined bytecode patching, and fingerprint verification |
| **Any Compatible Version (`version = null`)** | Any | `com.google.android.apps.photos`, `app.morphe.android.apps.photos` | `minSdk 24+` | Universal | Structural & string-anchored fingerprints (`ContentResolverWrapper`, framework `Context.getContentResolver()`, `HomeActivity.onStart/onResume`, optional 200 MiB literal bypass) |

---

## 2. Supported Android Platform Versions

| Android Version | API Level | Discovery & Integration Mechanism | Notes |
| :--- | :--- | :--- | :--- |
| **Android 10 (Q)** | **API 29** | Direct filesystem traversal + SAF DocumentTree + `wtr.n`/`byjh.b` `"_data"` file-path bridge + `wtx.a()` inline `sortOrder LIMIT` | **Primary real-world target** — verified on both Android 10 (API 29) emulator (`sqlite3 3.22.0`) and physical **FYT L6315 UIS7862** head unit (USB external storage video discovery & actual Google Photos cloud backup confirmed PASS) |
| **Android 11–12L (R/S)** | **API 30–32** | Direct filesystem traversal + SAF DocumentTree + Android 11+ `Bundle` queryArgs (`android:query-arg-sql-*`) + `relative_path` support | Supports scoped storage `Bundle` queries and `generation_modified` tracking |
| **Android 13–15+ (T/U/V)** | **API 33–36** | Granular media permissions (`READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO`) + Direct filesystem traversal + SAF DocumentTree + `Bundle` queryArgs | Automatically checks both API 33+ granular media permissions and legacy storage permissions |
