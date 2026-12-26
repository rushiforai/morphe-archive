# Universal MicroG Morphe Patches

**Made by Awesome Vaibhav**

Universal Morphe patches that redirect Google Play Services to MicroG / GmsCore so compatible apps (including R8/ProGuard-obfuscated apps) work without official Google Play Services.

## Quick Add to Morphe

[**Tap here to add to Morphe**](https://morphe.software/add-source?github=awesome-vaibhav-07/universal-microg-morphe-patches)

Or manually add this repository URL as a patch source in Morphe:
`https://github.com/awesome-vaibhav-07/universal-microg-morphe-patches`

## Included Patches (`patches-1.0.5.mpp`)

- **Redirect Play Services to MicroG**
  - Supports **MicroG-RE / ReVanced** (`app.revanced`), **Morphe GmsCore** (`app.morphe`), **Standard MicroG** (`org.microg`), or any custom vendor/package name.
  - Redirects `com.google.android.gms`, `com.google.android.c2dm`, `content://` authority URIs, and GMS permissions/actions/authorities across `const-string`, static field initializers, `AndroidManifest.xml`, and `res/values/strings.xml`.
  - Adds `<queries>` entry for MicroG on Android 11+.
  - **Provide Original app certificate:** Auto-extracts the original APK signing certificate SHA-1 into `SPOOFED_PACKAGE_SIGNATURE` (or accepts a custom SHA-1).
  - **Play Services Availability Bypass:** Stubs `GooglePlayServicesUtilLight.isGooglePlayServicesAvailable()` and `ensurePlayServicesAvailable()`, including R8/ProGuard-optimized builds.
  - **Android 8.0+ Account Picker Loop Fix:** Patches `GoogleAccountManager.getAccountByName(String)` with a fallback to `new Account(accountName, vendorGroupId)` when `AccountManager.getAccountsByType()` returns empty.
- **Spoof install source** (standalone patch)
  - Spoofs `PackageManager.getInstallerPackageName`, `InstallSourceInfo.get*PackageName`, `InstallSourceInfo.getPackageSource` (`PACKAGE_SOURCE_STORE`), and `PackageInstaller.SessionInfo` getters to impersonate **Google Play Store** (`com.android.vending`), Samsung Galaxy Store, Huawei AppGallery, Amazon Appstore, Xiaomi GetApps, F-Droid, or a custom store package.

## Source Code
- [`AccountManagerFallbackPatch.java`](src/io/github/universalmicrog/patches/all/misc/microg/AccountManagerFallbackPatch.java)
- [`SpoofInstallSourcePatchKt.java`](src/io/github/universalmicrog/patches/all/misc/microg/SpoofInstallSourcePatchKt.java)

## Manual Installation
1. Download `patches-1.0.5.mpp` from [Releases](../../releases) or `releases/`.
2. Load `patches-1.0.5.mpp` in Morphe.
3. Select your target APK (original/unpatched recommended for automatic certificate extraction) and apply the patches.

## Author
**Awesome Vaibhav** ([@awesome-vaibhav-07](https://github.com/awesome-vaibhav-07))
