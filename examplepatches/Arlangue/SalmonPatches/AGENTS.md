# AGENTS.md

Guidance for coding agents working in this repository.

## What this is

A **Morphe** patch bundle (v1.1.0) with two patches for the Google Street View Android app
(`com.google.android.street`, tested on `2.0.0.484371618`, versionCode `66899`, arm64-v8a):

1. `Fix Photo Sphere save` - saves captured Photo Spheres to public storage.
2. `Open local Photo Spheres without sign-in` - lets local captures be opened from the profile
   tab without a Google account.

The bundle is built as a `.mpp` file and applied by Morphe Manager/CLI, or used to build a
pre-patched APK.

## Problem and root cause

On Android 14 (API 34) the installed Street View app targets API 33. After a Photo Sphere is
captured, the stitched panorama is rendered into app-private storage:

```
/data/user/0/com.google.android.street/files/PANO_<sessionId>.jpg
```

At capture completion the app creates an empty destination file in public storage via
`grb.i(name)`:

```
/sdcard/Pictures/panoramas/PANO_<sessionId>.jpg   (0 bytes)
```

The actual copy is done later in `gud.run()` (class descriptor `Lgud;`, method `run()V`,
originally in `classes.dex`, `smali/gud.smali` around line 1479) at stitching progress >= 100.
The copy block is guarded by:

```smali
iget-object v0, p0, Lgud;->i:Lref;
const-string v5, "android.permission.WRITE_EXTERNAL_STORAGE"
invoke-interface {v0, v5}, Lref;->f(Ljava/lang/String;)Z
move-result v0
if-eqz v0, :cond_3
```

`Lref;->f` checks the runtime permission. On Android 11+ (targetSdk >= 30) the permission is
denied/no-op, so the branch jumps over the copy. Result: the public file stays 0 bytes and the
real stitched file stays private. This is exactly what the four 2025 files in
`/sdcard/Pictures/panoramas/` were before the fix.

## Fix

Patch `Fix Photo Sphere save` in
`patches/src/main/kotlin/app/streetview/patches/photosphere/`:

- `PhotoSphereSavePermissionFingerprint.kt` matches `Lgud;->run()V` with four ordered filters:
  `string("android.permission.WRITE_EXTERNAL_STORAGE")`, `methodCall(Lref;->f(String)Z)`,
  `opcode(MOVE_RESULT)`, `opcode(IF_EQZ)` (both `MatchAfterImmediately`).
- `FixPhotoSphereSavePatch.kt` replaces the matched `IF_EQZ` (index `instructionMatches[3]`)
  with `nop`. The copy block now always runs at 100% progress. The earlier progress guard
  (`fyb.d >= 100`) and null check on the destination URI remain intact.
- Do **not** patch `rev.f()` globally: it is also used to decide whether runtime permissions
  need to be requested. Making it always true would stop camera/location prompts on a fresh
  install. Do not change the destination to app-private storage: the source and destination
  filenames collide, and the user needs the image in public `Pictures/panoramas`.
- The copy uses `ContentResolver.openOutputStream(Uri.fromFile(dest))`. On Android 14 this works
  because the app created/owns the destination file via the File API; no storage permission is
  needed. Verified on the device (see below).

## Second patch: open local Photo Spheres without sign-in

After the save fix, a real capture was written to
`/sdcard/Pictures/panoramas/PANO_20261222_124618_1.jpg` (7,503,151 bytes) and appeared in the
profile tab. Tapping it did nothing for a signed-out user: the "your content" profile fragment
`syf` places a full-screen `content_scrim` view over the local cards. `syf`'s account observer
`sxz.a(Optional)` sets that scrim VISIBLE when the account Optional is empty, and `syf.o()`
does the same when local items exist but the account is empty. The scrim's click listener only
shows the "sign in" toast and swallows every tap on the Photo Sphere card.

Patch `Open local Photo Spheres without sign-in` in
`patches/src/main/kotlin/app/streetview/patches/profile/`:

- `SignedOutProfileScrimObserverFingerprint` matches the signed-out branch of `Lsxz;->a(Object)V`
  (two `Lsyf;->ao` field reads, then `const/4`, then `View.setVisibility`). The `const/4 v0, 0x0`
  is replaced with `const/16 v0, 0x8` (GONE).
- `LocalItemsProfileScrimFingerprint` matches the second `Lsyf;->ao` read in `Lsyf;->o()V` and
  its `setVisibility` call. The call is changed from `{v0, v6}` (v6 = 0, VISIBLE) to
  `{v0, v7}` (v7 = 8, GONE).
- The sign-in header stays in place; only the blocking scrim is hidden. Verified on device:
  `content_scrim` is absent from the profile UI hierarchy, and tapping the thumbnail opens
  `com.google.android.apps.dragonfly.activities.immersive.ImmersiveActivity` with the Photo
  Sphere viewer (compass mode, share, delete, publish UI) and no sign-in prompt.

## Verified on device

Device: Xiaomi `22101316G` (`ruby`), Android 14 / SDK 34, arm64-v8a, non-rooted.

Test method: a temporary debug-only patch (now removed) registered an exported receiver in the
app process. It created a 65536-byte fake `PANO_TEST_<ts>.jpg` in app `files/`, then sent the
real local broadcast `com.google.android.apps.lightcycle.stitching_progress` with a synthetic
`StitchingProgress` at 100%. This runs the real chain
`gwq.onReceive -> grb.i() -> gue.a() -> gud.run()`.

Results with `android.permission.WRITE_EXTERNAL_STORAGE` **denied** on both builds:

| Build | Source after | Destination after |
| --- | --- | --- |
| Control (debug patch only, no fix) | exists, 65536 bytes | exists, **0 bytes** |
| Patched (fix + debug patch) | deleted | exists, **65536 bytes** |

Logcat evidence (patched):

```
StreetViewSaveTest: RESULT mode=broadcast writePermission=false
  source=/data/user/0/com.google.android.street/files/PANO_TEST_...jpg exists=false size=0
  dest=/storage/emulated/0/Pictures/panoramas/PANO_TEST_...jpg exists=true size=65536
```

Final clean APK was checked to contain no `SaveTestReceiver`/`app/streetview/extension`
classes, and `gud.smali` has `nop` at the permission branch. The test APK was installed over
with the clean APK; the clean app launches normally.

## Deliverables

- `dist/streetview-photosphere-fix.mpp` - final Morphe patch bundle (v1.1.0, patches
  "Fix Photo Sphere save" and "Open local Photo Spheres without sign-in", both enabled by
  default).
- `dist/streetview-2.0.0.484371618-patched.apk` - clean merged, patched (both patches) and
  signed APK.
- `dist/streetview-2.0.0.484371618.apks` - original split bundle (base + arm64 + fr + xxhdpi)
  for patching inside Morphe Manager.
- The `.mpp` and `.apks` are also in the phone's `/sdcard/Download/`.
- The local source "Street View Patches" in Morphe Manager on the phone was updated to v1.1.0
  (the old v1.0.0 duplicate was deleted; Sources shows 6 sources, one Street View Patches).

Original APKs pulled from the phone are in `apk/`:
`street-base.apk`, `street-arm64.apk`, `street-fr.apk`, `street-xxhdpi.apk`.

## Build and test commands

Requirements: JDK 17+ (JDK 25 used here), Android SDK at
`C:\Users\Viiv\AppData\Local\Android\Sdk` (already in `local.properties`).

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-25.0.5.1'
.\gradlew.bat buildAndroid --no-daemon
# output: patches/build/libs/patches-1.0.0.mpp
```

Optional patch list JSON:

```powershell
.\gradlew.bat generatePatchesList --no-daemon
```

Apply with Morphe CLI (`work/morphe-cli.jar`, downloaded from Morphe Desktop v2.8.0 release):

```powershell
java -jar work\morphe-cli.jar list-patches --patches=dist\streetview-photosphere-fix.mpp
java -jar work\morphe-cli.jar patch --unsigned `
  -p dist\streetview-photosphere-fix.mpp -o work\street-patched-final-unsigned.apk `
  work\street-merged.apk
```

**Signing note:** the Morphe CLI's built-in signer fails on this machine with
`JCE cannot authenticate the provider BC` under JDK 25. Patch with `--unsigned`, then align and
sign with Android build-tools:

```powershell
$bt='C:\Users\Viiv\AppData\Local\Android\Sdk\build-tools\36.1.0'
& "$bt\zipalign.exe" -f -p 4 work\street-patched-final-unsigned.apk dist\streetview-2.0.0.484371618-patched.apk
& "$bt\apksigner.bat" sign --ks work\morphe.keystore --ks-pass pass:morphe123 `
  --key-pass pass:morphe123 --ks-key-alias Morphe --out dist\streetview-2.0.0.484371618-patched.apk `
  dist\streetview-2.0.0.484371618-patched.apk
```

`work/morphe.keystore` is a local test keystore (password `morphe123`, alias `Morphe`). The
phone's installed patched app uses this key; keep it to allow `adb install -r` updates.

Merging the original split APKs into `work/street-merged.apk` was done with APKEditor:

```powershell
java -jar work\APKEditor.jar m -i work\splits -o work\street-merged.apk
```

## Device / Morphe Manager notes

- No root on the phone. Installing a re-signed APK required uninstalling the original
  `com.google.android.street` (signature mismatch). This deleted the original app's private
  data. The four public 0-byte files from 2025 (`PANO_20251120_*`, `PANO_20251201_*`) were
  **not** deleted and remain in `/sdcard/Pictures/panoramas/`; they are 0 bytes and cannot be
  opened. Only `PANO_TEST_*` files created by the verification were removed. `dumpsys backup`
  showed only a 124-byte app-state backup for `com.google.android.street` (no photos), so the
  private stitched files are not recoverable from Android Auto Backup.
- **Do not delete the user's `PANO_*` files.** If the original app is ever reinstalled, do not
  uninstall it without backing up its private data first (`adb backup` may not work for
  targetSdk 33; root is not available). The real stitched files from pre-fix captures, if any,
  lived in app-private `files/`.
- MIUI blocks `adb install` until the screen is awake/unlocked and the "Installer via USB"
  dialog is accepted. "Se souvenir de mon choix" has been checked on this phone.
- UI automation helpers used during investigation: `work/ui.py` parses a `uiautomator dump`
  XML and prints text/desc/bounds/clickable. `adb exec-out screencap -p` screenshots are in
  `work/` if needed.
- To open a local `.mpp` in Morphe Manager on the phone:

```powershell
adb push dist\streetview-photosphere-fix.mpp /sdcard/Download/
adb shell content query --uri content://media/external/file --projection _id:_display_name
adb shell am start -a android.intent.action.VIEW -t application/vnd.ms-project `
  --grant-read-uri-permission -d content://media/external/file/<id> `
  -n app.morphe.manager/app.morphe.manager.MainActivity
```

## Repository layout

- `patches/src/main/kotlin/app/streetview/patches/photosphere/` - save fix fingerprint and patch.
- `patches/src/main/kotlin/app/streetview/patches/profile/` - profile scrim fingerprints and
  sign-in bypass patch.
- `patches/src/main/kotlin/app/streetview/patches/shared/Constants.kt` - compatibility
  (`com.google.android.street`, version `2.0.0.484371618`, versionCode `66899` ARM64).
- `patches/src/main/kotlin/util/PatchListGenerator.kt` - optional metadata generator.
- `extensions/extension/` - empty extension module kept from the template (the final patch is
  pure bytecode and does not call extension code).
- `apk/` - original APKs pulled from the phone.
- `dist/` - final deliverables.
- `work/` - investigation artifacts: jadx/apktool dumps, merged APK, test APKs, Morphe CLI,
  APKEditor, keystore, UI dumps, logs. Not part of the patch source.

## Bumping to another Street View version

The fingerprint anchors on obfuscated names (`Lgud;`, `Lref;`). For a new version, decompile
the APK (jadx + apktool) and confirm:

1. `Lgud;->run()V` still contains the `"android.permission.WRITE_EXTERNAL_STORAGE"` check
   followed by `Lref;->f(String)Z`, `move-result`, `if-eqz`.
2. The branch still guards the copy from internal `files/PANO_*.jpg` to public
   `Pictures/panoramas/PANO_*.jpg`.
3. Update `Constants.kt` target version/versionCode and re-run the device test if possible.
