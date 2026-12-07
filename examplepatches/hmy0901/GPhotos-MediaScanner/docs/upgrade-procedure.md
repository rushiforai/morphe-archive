# Upgrade Procedure

## 1. Upgrading the Patch Bundle or Google Photos APK

When upgrading to a newer version of Google Photos or a newer release of `patches-*.mpp`:

1. **Build or Download the New `.mpp` Bundle**:
   - Run `./gradlew buildAndroid` to produce `patches/build/libs/patches-<version>.mpp` (or use the prebuilt bundle in `release/`).
   - Verify the SHA-256 hash against `release/SHA256SUMS.txt`.
2. **Patch the New Google Photos APK**:
   - In Morphe Manager (or Morphe Patcher), select the new target Google Photos APK.
   - Apply the same patch set (`Independent media scanner` + `rushiranpise/morphe-patches` Google Photos patches) and sign with the **same keystore** used for your previous installation.
3. **Install In-Place (`adb install -r` or Morphe Manager Update)**:
   - Installing over the existing `app.morphe.android.apps.photos` package preserves the app's private data directory (`/data/data/app.morphe.android.apps.photos/databases/morphe_gphotos_media_scanner.db` and `SharedPreferences` `morphe_gphotos_media_scanner_prefs`).
   - All existing synthetic MediaStore `_id` mappings, `generation_modified` counters, custom scan roots, and SAF persisted URI permissions are preserved automatically without re-indexing or re-uploading already backed-up media.

---

## 2. Rebuilding from Source

To rebuild the `.mpp` bundle from source after pulling repository updates:

```powershell
# Windows PowerShell
.\build-release.ps1
```
or
```bash
# Linux / macOS / Git Bash
./build-release.sh
```

This runs `./gradlew buildAndroid test generatePatchesList --no-daemon`, validates all 19 automated test scenarios, copies the verified `.mpp` bundle to `release/`, and updates `release/SHA256SUMS.txt` and `release/build-manifest.json`.
