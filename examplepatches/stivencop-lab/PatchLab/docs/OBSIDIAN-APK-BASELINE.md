# Obsidian 1.15.1 APK / XAPK Baseline

- **Generated:** 2026-12-06T03:48:34.345991Z
- **Source File:** `Obsidian_1.15.1.xapk` (Google Drive ID `10P0h3h49LgLvt6bvCP_yuiC38Nw-qZWc`, immutable reference preserved)
- **Exact Size:** `17,728,286` bytes (Verified MATCH)
- **SHA-256:** `f9731112d5feac4ae0fe5b8b00526ff8953f1c28c7cb226f5caaec8eccdd3533` (Verified MATCH)
- **MD5:** `347d014e83b213084b59fd88e3f33ecf` (Verified MATCH)
- **Package:** `md.obsidian`
- **versionName:** `1.15.1`
- **versionCode:** `404`
- **minSdkVersion / targetSdkVersion / compileSdkVersion:** `23` / `36` / `36`
- **Original Signer #1 Certificate SHA-256:** `f6eec988e36eed4e9165b5b4bf2083ec1b1cf26611fabb01db4d4aa75735d999` (RSA-4096, v1+v2+v3+SourceStamp)

## XAPK Split Structure

| Component | Size (bytes) | SHA-256 | Role |
|---|---:|---|---|
| `md.obsidian.apk` | 17,164,499 | `fa232d233517b8f7a2c470e3048abe08565f7c0e5b4359ed9650cf8e69906d9b` | Base DEX (`classes.dex`, `classes2.dex`), Capacitor WebView assets (`assets/public/*`), manifest & resources |
| `config.arm64_v8a.apk` | 455,251 | `f1a1a1bb83afc09941984f6d2d6ad9aa74469491d3d75de85f86de56d59e6689` | Native JNI libs (`libfs.so` 386,768B, `libandroidx.graphics.path.so`, `libdatastore_shared_counter.so`) |
| `config.es.apk` | 37,273 | `6998a18db1d156d3f125a63ecb1eaf4f40528a0c3fa739acb3e672a2096a7585` | Spanish locale resources |
| `config.xxhdpi.apk` | 57,754 | `37a4bd81401d845ec907de8b5502cda5f461fb336fb689727be4fc7bbfbb94c4` | Display density resources |

## Morphe Patcher Compatibility
- Confirmed natively supported by **Morphe Patcher 2.4.0** via `ApkFileType.XAPK` (`SplitArchive`).
- `morphe-cli patch --validate --verify-with-sdk` unpacks the XAPK, merges splits preserving `lib/arm64-v8a/libfs.so`, patches DEX + `assets/public/index.html` + `AndroidManifest.xml`, verifies 4 DEX files across 11,548 classes, and outputs a single installable signed APK (`13,404,880` bytes).
