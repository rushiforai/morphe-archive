# GUIDE_GMS.md — MicroG RE & GMS Core Integration Guide

Reference specification for AI coding agents implementing or maintaining MicroG RE / GMS Core support in `morphe-patches`.

## 1. Supported MicroG Targets

| Property | `MicroG.MICROG_8` (Default) | `MicroG.MICROG_7` (Legacy) |
| --- | --- | --- |
| Option value | `"8"` | `"7"` |
| Package name | `app.morphe.android.gms` | `app.revanced.android.gms` |
| Vendor / account type | `app.morphe` | `app.revanced` |
| C2DM prefix | `app.morphe.android.c2dm` | `app.revanced.android.c2dm` |
| Push token store | `app.morphe.android.gms.appid` | `com.google.android.gms.appid` |
| Download URL | `https://morphe.software/microg` | `https://github.com/MorpheApp/MicroG-RE/releases` |

Selection is exposed via `microGVersionOption` (key: `"microGVersion"`, default: `"8"`). Always read the active target through `selectedMicroG`.

### Manifest Rules
- Never leave `app.revanced.android.*` permissions/actions in the manifest when targeting `MICROG_8` (MicroG RE may treat them as a signal that the app requires v7).
- `USED_MICROG_META_DATA` (`app.revanced.MICROG_PACKAGE_NAME`) is intentionally written with `microG.packageName` for compatibility with MicroG tooling.
- Spoofing metadata injected by `microGManifestSpoofPatch`:
  - `${microG.packageName}.SPOOFED_PACKAGE_NAME` = original package name
  - `${microG.packageName}.SPOOFED_PACKAGE_SIGNATURE` = lowercase SHA-1 hex (no colons)
  - `app.revanced.MICROG_PACKAGE_NAME` = `${microG.packageName}`
- Package visibility `<queries>` are declared once by `microGStartupPatch` for `com.google.android.gms` and all `MicroG.entries`.

---

## 2. Module Layout & Dependency Graph

### Patches (`patches/src/main/kotlin/com/nth/patches/shared/misc/microg/`)

```text
microGExtensionPatch (extends extensions/extension.mpe, binds MicroG getters via returnEarly)
  └── microGStartupPatch (declares MicroGStartupProvider + <queries>)
        └── microGManifestSpoofPatch (injects spoofing meta-data + rewrites c2dm)
              ├── microGAuthPatch (full GMS string rewrite + availability bypass + requireGmsCoreForMaps)
              │     └── microGSupportPatch(compatibility)
              └── getCredentialGmsCoreSignInPatch (CredentialManager hook + FCM rename + package redirect)
                    └── credentialManagerMicroGSupportPatch(compatibility)

playServicesCredentialProviderPatch (standalone: disables framework & Play Services CredentialProvider routing)
```

| File | Responsibility |
| --- | --- |
| `MicroGConstants.kt` | `MicroG` enum, `microGVersionOption`, `selectedMicroG`, `FIREBASE_TOKEN_STORE`, `USED_MICROG_META_DATA`, `MICROG_APP_CONFIGS`, `MicroGRoutes`. |
| `Fingerprints.kt` | All GMS availability, Maps SDK, and `androidx.credentials` fingerprints. Never declare `Fingerprint` objects inside patch files. |
| `MicroGAuthPatch.kt` | `microGExtensionPatch`, `microGStartupPatch`, `microGManifestSpoofPatch`, `microGAuthPatch`, `microGSupportPatch(...)`. |
| `RequireGmsCoreForMaps.kt` | Activates only when `Lcom/google/android/gms/maps/GoogleMapOptions;` exists. Guards Maps init via `PackageManager.checkSignatures(pkg, pkg)` and updates unavailable message. |
| `CredentialManagerMicroGPatch.kt` | `bindGmsCoreSignInTypes()`, `renameCloudMessagingToGmsCore()`, `redirectGmsPackageToGmsCore()`, `getCredentialGmsCoreSignInPatch`, `credentialManagerMicroGSupportPatch(...)`. |
| `PlayServicesCredentialProviderPatch.kt` | Forces `isAvailableOnDevice()` → `false` for framework `CredentialManager` and forces `onGetCredential` Play Services routing check result to `0x0`. |

### Extensions (`extensions/extension/src/main/kotlin/com/nth/patches/extension/microg/`)

| File | Responsibility |
| --- | --- |
| `MicroG.kt` | Runtime config getters rewritten at patch time by `microGExtensionPatch`. Checks installation via `AccountManager.authenticatorTypes` (no `QUERY_ALL_PACKAGES` needed). |
| `MicroGStartupProvider.kt` | `ContentProvider` (`initOrder = Int.MAX_VALUE`, `exported = false`). Runs `StalePushTokens` and registers `MissingMicroGNotice` when `MicroG.isOnlyOtherInstalled(ctx)` is `true`. |
| `StalePushTokens.kt` | Tracks MicroG `firstInstallTime` in `nth_microg` prefs; on change, removes only keys containing `"|T|"` from `MicroG.pushTokenStore()` and commits before saving the new timestamp. |
| `MissingMicroGNotice.kt` | `ActivityLifecycleCallbacks` showing a one-time AlertDialog with **Download** / **Not now** when only the other MicroG version is installed. |
| `MicroGDialogStyle.kt` | Material 3 / Monet dynamic color dialog styling (API 34+, API 31+, fallback hex). |
| `GmsCoreSignIn.kt` | `androidx.credentials` bridge: calls `AccountManager.getAuthTokenByFeatures(...)`, decodes JWT claims, builds obfuscated credential object via marker `toString()` reflection, invokes callback with `Result` wrapper. |

---

## 3. Agent Rules When Adding or Updating App Support

### Architectural Constraints
1. **No reverse coupling**: Files in `shared/misc/microg/` must **never** import app-specific `COMPATIBILITY_*` constants.
2. **Per-app config**: Register every supported app package in `MICROG_APP_CONFIGS` keyed by its **original** package name with lowercase SHA-1 signing certificate hex (no separators).
3. **Co-location**: Place each app's MicroG patch file in `com.nth.patches.<appName>.microg.<App>MicroGSupportPatch.kt`.
4. **Fingerprint isolation**: Keep all new GMS/MicroG/Credential fingerprints in `shared/misc/microg/Fingerprints.kt` (or app feature `*Fingerprints.kt` if app-specific).

### Choosing the Right Factory Function

- **Standard Play Services / Google Sign-In / Maps / FCM**:
  ```kotlin
  package com.nth.patches.myapp.microg

  import com.nth.patches.myapp.shared.COMPATIBILITY_MYAPP
  import com.nth.patches.shared.misc.microg.microGSupportPatch

  val myAppMicroGSupportPatch = microGSupportPatch(COMPATIBILITY_MYAPP)
  ```
- **Apps using `androidx.credentials` (`serverClientId`) + FCM only**:
  ```kotlin
  package com.nth.patches.myapp.microg

  import com.nth.patches.myapp.shared.COMPATIBILITY_MYAPP
  import com.nth.patches.shared.misc.microg.credentialManagerMicroGSupportPatch

  val myAppMicroGSupportPatch = credentialManagerMicroGSupportPatch(COMPATIBILITY_MYAPP)
  ```
- **If `androidx.credentials` still routes to OS / Play Services provider**: add `dependsOn(playServicesCredentialProviderPatch)` to the app patch.

### Obtaining Original APK SHA-1
```powershell
keytool -printcert -jarfile path\to\app.apk
# or
apksigner verify --print-certs path\to\app.apk
```
Convert SHA-1 to lowercase hex without `:`.

---

## 4. Verification

```powershell
./gradlew.bat buildAndroid --no-daemon
```
Confirm all of the following succeed with no warnings in `com.nth.patches.extension.microg`:
1. `:extensions:extension:compileReleaseKotlin`
2. `:extensions:extension:minifyReleaseWithR8` & `:extensions:extension:syncExtension`
3. `:patches:compileKotlin`
4. `:patches:desugarPatchesClasses` & `:patches:checkAndroidApi` (AnimalSniffer API 26)
5. `:patches:buildAndroid` (produces `patches/build/libs/patches-*.mpp`)

---

## 5. Attribution & License (GPL-3.0-only)

MicroG v8+ support, `MicroG`, `MicroGStartupProvider`, `StalePushTokens`, `MissingMicroGNotice`, `MicroGDialogStyle`, `RequireGmsCoreForMaps`, `GmsCoreSignIn`, `CredentialManagerMicroGPatch`, and `PlayServicesCredentialProviderPatch` are ported/adapted under **`GPL-3.0-only`** from:
- `hxreborn/morphe-patches` — https://github.com/hxreborn/morphe-patches (Copyright © 2026 hxreborn)
- `MorpheApp/morphe-patches` — https://github.com/MorpheApp/morphe-patches (Copyright (C) 2026 Morphe)
- `MorpheApp/MicroG-RE` — https://github.com/MorpheApp/MicroG-RE

Preserve GPL-3.0 copyright/attribution headers when modifying or copying these files.
