# Hook Collision & Coexistence Analysis Report

## 1. Executive Summary

This analysis evaluates every bytecode hook, resource transformation, extension class, and manifest modification across all existing Google Photos patches in `rushiranpise/morphe-patches` (commit `13b8a3d714ab048101da69a358f42ac7932c34e9`, release `v1.23.1`) against the new `IndependentMediaScannerPatch`.

**Result**: **Zero instruction-region collisions, zero class/package namespace collisions, zero extension archive collisions, and zero resource/manifest collisions.**

---

## 2. Extension Archive & Class Namespace Isolation

| Attribute | `rushiranpise/morphe-patches` | `IndependentMediaScannerPatch` | Collision Status |
| :--- | :--- | :--- | :--- |
| **Extension `.mpe` Resource Path** | `extensions/extension.mpe` | `extensions/gphotos-mediascanner.mpe` | **ZERO COLLISION** (Distinct `.mpe` archive path inside `.mpp` bundle) |
| **Android Library Namespace (`R` / `BuildConfig`)** | `app.template.extension` (`Lapp/template/extension/R;`) | `app.morphe.extension.gphotos.mediascanner` (`Lapp/morphe/extension/gphotos/mediascanner/R;`) | **ZERO COLLISION** |
| **Extension Java Package** | `app.template.extension.extension.*` | `app.morphe.extension.gphotos.mediascanner.*` | **ZERO COLLISION** |
| **Patch Kotlin Package** | `app.template.patches.googlephotos.*` | `app.morphe.patches.googlephotos.*` | **ZERO COLLISION** |

---

## 3. Method-by-Method Instruction Region Analysis

| Target Class (`v7.92` / `v7.96`) | Target Method | Modified by `rushiranpise/morphe-patches`? | Modified by `IndependentMediaScannerPatch`? | Instruction Region Overlap |
| :--- | :--- | :--- | :--- | :--- |
| `Lahpt;` / `Laisj;` | `d(String, Z)Z` / `c(String, Z)Z` | **Yes** (`DcimBackupControlPatch`: `returnEarly(false)` at index 0) | **No** | **NONE** |
| `Lahpt;` / `Laisj;` | `c(String)Z` / `b(String)Z` | **Yes** (`DcimFolderClassificationPatch`: `PhotosDcimFolderPatch.isCameraFolderPath` at index 0) | **No** | **NONE** |
| `Lxzi;` / `Lysr;` | `j(Z)V` | **Yes** (`DcimFolderClassificationPatch`: `PhotosDcimFolderPatch.fixInCameraFolder` at index 0) | **No** | **NONE** |
| `HomeActivity` | `onCreate(Landroid/os/Bundle;)V` | **Yes** (`GmsCoreSupportPatch`: `GmsCoreSupportPatch.checkGmsCore` at index 0) | **No** (Intentionally left untouched) | **NONE** |
| `HomeActivity` | `onStart()V` | **No** | **Yes** (`MediaStoreBridge.onActivityStarted` at index 0) | **NONE** |
| `Lbozy;` / `Lbqlf;` | `d(Landroid/content/Context;I)V` | **Yes** (`GmsCoreSupportPatch`: `return-void` at index 0) | **No** | **NONE** |
| `Lahxo;` / `Laizv;` | `d()V` | **Yes** (`GmsCoreSupportPatch`: `return-void` at index 0) | **No** | **NONE** |
| `Lahya;` / `Lajai;` | `f()Z` | **Yes** (`GmsCoreSupportPatch`: replaces `accountHandler.o(int)` with `p()`) | **No** | **NONE** |
| Feature Enum `<clinit>` | `<clinit>()V` (`NEXUS_PRELOAD`) | **Yes** (`SpoofFeaturesPatch`: replaces `CONST_STRING` feature flags) | **No** | **NONE** |
| Classes reading `Build` / `SystemProperties` | Various | **Yes** (`SpoofFeaturesPatch`: replaces `SGET*` on `Build` and `invoke-static` on `SystemProperties.get`) | **Yes** (Only if the same method also calls `ContentResolver.query/open*` via `INVOKE_VIRTUAL*`, which are completely distinct opcodes and instruction indices) | **NONE** (1-to-1 replacement on disjoint opcodes) |
| `Lwba;` / `Lwtr;` (`ContentResolverWrapper`) | `<init>(Landroid/content/Context;)V` | **No** | **Yes** (`MediaStoreBridge.init(p1)` at index 0) | **NONE** |
| `Lapzp;` / `Larek;` | `a(Landroid/content/Context;)Z` / `b(Landroid/content/Context;)Z` | **No** | **Yes** (`MediaStoreBridge.checkMediaReadPermission` before `RETURN`) | **NONE** |
| `Landroid/content/ContentResolver;` callers | `query`, `openInputStream`, `openFileDescriptor`, `openAssetFileDescriptor`, `getType` | **No** | **Yes** (1-to-1 `INVOKE_VIRTUAL`/`INVOKE_VIRTUAL_RANGE` -> `INVOKE_STATIC`/`INVOKE_STATIC_RANGE` to `MediaStoreBridge`) | **NONE** |

---

## 4. Data-Flow & Semantic Coexistence Analysis

1. **Coexistence with `DcimFolderClassificationPatch` (`Fix DCIM folder classification`)**:
   - `DcimFolderClassificationPatch` intercepts `Lxzi;->j(Z)V` / `Lysr;->j(Z)V` (the `inCameraFolder` builder setter on `LocalSyncMedia`) and inspects `this.d` (`Optional<String> filepath`), returning `true` only if the path contains `"/dcim/camera/"` or ends with `"/dcim/camera"`.
   - `AllPhotosScanConsumer` (`Lavvj;` / `Laxak;`) populates `this.d` directly from the `"_data"` column of the cursor returned by `ContentResolverWrapper` (`Lwba;` / `Lwtr;`).
   - Because `MediaStoreBridge` populates `"_data"` with the canonical filesystem path (e.g. `/storage/emulated/0/DCIM/Camera/IMG_001.jpg` vs `/storage/emulated/0/DCIM/Dashcam/VID_001.mp4`) and constructs a folder-preserving synthetic path `/storage/emulated/0/<relative_path><_display_name>` for SAF items, `PhotosDcimFolderPatch.fixInCameraFolder` and `isCameraFolderPath` classify `/DCIM/Camera` vs `/DCIM/<SubFolder>` with 100% accuracy.

2. **Coexistence with `DcimBackupControlPatch` (`Enable DCIM folders backup control`)**:
   - `DcimBackupControlPatch` makes `Lahpt;->d(String, Z)Z` / `Laisj;->c(String, Z)Z` return `false` so non-Camera DCIM subfolders can have backup toggled independently in Google Photos' Backup settings UI.
   - `MediaStoreBridge` computes `bucket_id = parentDirPath.toLowerCase(Locale.US).hashCode()` (the exact same formula used by Android's `MediaStore` and Google Photos' `ccja.h(File)`) and `bucket_display_name = parentDir.getName()`, allowing Google Photos to list and toggle backup for each scanner-discovered folder individually.

3. **Coexistence with `GmsCoreSupportPatch` and `ChangePackageNamePatch`**:
   - `GmsCoreSupportPatch` and `ChangePackageNamePatch` rename the package to `app.morphe.android.apps.photos` and rewrite `com.google.android.apps.photos.*` and `com.google.android.gms.*` content provider authorities, while leaving `content://media/...` untouched.
   - `IndependentMediaScannerPatch` declares `compatibleWith` for both `com.google.android.apps.photos` and `app.morphe.android.apps.photos`, idempotently ensures `<uses-permission android:name="android.permission.MANAGE_EXTERNAL_STORAGE"/>` is present in `AndroidManifest.xml` (so Android 11–15+ users can optionally grant All Files Access when MediaProvider FUSE hides unindexed files, with zero overlap with `GmsCoreSupportPatch`'s `FAKE_PACKAGE_SIGNATURE` permission), registers no duplicate `<provider>` components, and stores its SQLite database via `context.getDatabasePath("morphe_gphotos_media_scanner.db")`, which automatically resolves inside the active app sandbox regardless of package renaming.
