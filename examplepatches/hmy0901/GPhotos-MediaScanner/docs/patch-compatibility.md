# Patch Compatibility Instructions

## 1. Zero-Conflict Coexistence with `rushiranpise/morphe-patches`

`IndependentMediaScannerPatch` (`patches-1.0.0.mpp`) is designed from the ground up to coexist with all Google Photos patches in `https://github.com/rushiranpise/morphe-patches`:

- **`Enable DCIM folders backup control` (`DcimBackupControlPatch`)**
- **`Fix DCIM folder classification` (`DcimFolderClassificationPatch`)**
- **`GmsCore support` (`GmsCoreSupportPatch`)**
- **`Spoof features` (`SpoofFeaturesPatch`)**
- **`Change package name` (`Change package name`)**
- **`AMOLED dark theme` (`AmoledDarkThemePatch`)**
- **`Custom branding` (`CustomBrandingPatch`)**

---

## 2. Supported Patching Workflows

### Workflow 1: Combined Patching in a Single Session (Recommended)
Load both `rushiranpise/morphe-patches` (`patches-1.23.1.mpp`) and `patches-1.0.0.mpp` in Morphe Manager or Morphe Patcher against an unpatched `com.google.android.apps.photos` APK:
- Execution order is order-independent:
  - Applying `rushiranpise` patches first and `Independent media scanner` second (**Configuration D**) succeeds with zero conflicts.
  - Applying `Independent media scanner` first and `rushiranpise` patches second (**Configuration E**) produces the exact same functional bytecode hooks with zero conflicts.

### Workflow 2: Layering Onto an Already-Patched Morphe Google Photos APK
Because `IndependentMediaScannerPatch` declares `compatibleWith` for both `com.google.android.apps.photos` and `app.morphe.android.apps.photos`, and uses an isolated extension archive (`extensions/gphotos-mediascanner.mpe`) and Java namespace (`app.morphe.extension.gphotos.mediascanner.*`), you can also apply `patches-1.0.0.mpp` directly on top of an already-patched Morphe Google Photos APK (`app.morphe.android.apps.photos`).

---

## 3. How DCIM Classification and Backup Control Interact with the Scanner

1. **`/DCIM/Camera` vs. `/DCIM/<OtherFolder>`**:
   - Files discovered by `IndependentMediaScannerPatch` inside `/storage/emulated/0/DCIM/Camera/` have `_data` set to `/storage/emulated/0/DCIM/Camera/<filename>` and `bucket_display_name = "Camera"`.
   - `PhotosDcimFolderPatch.fixInCameraFolder` (from `DcimFolderClassificationPatch`) inspects the builder's filepath (`_data`) and marks only `/DCIM/Camera` items as `inCameraFolder = true`.
   - Files discovered inside `/storage/emulated/0/DCIM/Dashcam/`, `/DCIM/Screenshots/`, or `/DCIM/100ANDRO/` are marked `inCameraFolder = false`, so they appear as separate device folders in Google Photos' "Collections -> On this device" tab rather than being falsely merged into the Camera roll.
2. **Per-Folder Backup Toggle**:
   - With `Enable DCIM folders backup control` enabled, each non-Camera DCIM subfolder discovered by the scanner can be toggled on or off for cloud backup independently in Google Photos settings.
