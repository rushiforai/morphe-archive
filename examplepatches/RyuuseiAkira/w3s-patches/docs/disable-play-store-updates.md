# Disable Play Store auto-updates

- **Patch name:** `Disable Play Store auto-updates`
- **Category:** `System`
- **Default:** `false` (off by default)
- **Runtime toggle:** Build-time only (`AndroidManifest.xml` + `classes*.dex`)
- **Dependency:** `pairipLicenseBypassPatch`
- **Source:** [`DisablePlayStoreUpdatesPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/update/DisablePlayStoreUpdatesPatch.kt)

## What It Does

Prevents Google Play Store from offering or silently installing an update that overwrites your patched W3Schools APK, while keeping W3Schools' internal version reporting (`App.getInfo()`, `W3SConfig.appBuild`, notification registration, and the Settings version footer) showing the genuine installed build number.

## How It Works

1. **Manifest capture & bump:**
   - During `execute`, reads and captures the stock `android:versionCode` integer from `AndroidManifest.xml`.
   - During `finalize`, rewrites `android:versionCode` in `AndroidManifest.xml` to `2147483647` (`Int.MAX_VALUE`) so Google Play always sees the installed package as newer than any store release.
2. **DEX `PackageInfo` spoofing:**
   - Injects two self-contained static helpers onto `Lcom/w3schools/app/MainActivity;` (pure-JDK dexlib2 injection—no extension module needed):
     - `akiraSpoofVersionCode(Landroid/content/pm/PackageInfo;)I` — returns the captured stock `versionCode` whenever `pkgInfo.packageName` equals `"com.w3schools.app.prod"`, or the real `pkgInfo.versionCode` for any other package.
     - `akiraSpoofVersionCodeLong(Landroid/content/pm/PackageInfo;)J` — returns `(long) originalVersionCode` for `"com.w3schools.app.prod"`, or `pkgInfo.getLongVersionCode()` for any other package.
   - Scans all DEX methods (excluding the two injected helper methods to avoid recursion) and rewrites `PackageInfo.versionCode` (`IGET`) and `PackageInfo.getLongVersionCode()` (`INVOKE_VIRTUAL` / `INVOKE_VIRTUAL_RANGE`) call sites bottom-up to route through the helpers.
