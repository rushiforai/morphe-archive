# Troubleshooting Guide

## 1. Known Issue: Main Page Freezes After Changing Backup Folder Settings (`v1.0.0-beta.1`)

### Symptom
After changing backup folder settings (toggling device folders for backup) and navigating back to the Google Photos main page, the application UI may freeze / become unresponsive.

### Workaround
1. Open Android's recent tasks switcher (Recents).
2. Swipe away / remove Google Photos from recent tasks.
3. Reopen Google Photos. Normal UI responsiveness and cloud backup resume immediately.

### Status
The root cause is **not yet confirmed**. This behavior is intentionally preserved untouched in `v1.0.0-beta.1` to keep the real-device-verified working baseline intact for future debugging. If you can capture an ADB `logcat` or ANR trace (`/data/anr/`) when this occurs, please attach it to the corresponding GitHub Issue.

---

## 2. Newly Added Photos or Videos Do Not Appear Immediately

### Cause
Either Google Photos has not been granted storage permissions, or the files live in a custom directory outside the default scan roots (`DCIM`, `Pictures`, `Movies`, standard USB/SD volume roots).

### Resolution
1. Verify runtime permissions via ADB or Android Settings:
   ```bash
   # Android 10 (API 29)
   adb shell pm grant app.morphe.android.apps.photos android.permission.READ_EXTERNAL_STORAGE

   # Android 13+ (API 33+)
   adb shell pm grant app.morphe.android.apps.photos android.permission.READ_MEDIA_IMAGES
   adb shell pm grant app.morphe.android.apps.photos android.permission.READ_MEDIA_VIDEO
   ```
2. If your media is in a custom directory (e.g., `/storage/usb0/DVR`), add it and trigger an immediate scan:
   ```bash
   adb shell am broadcast -a app.morphe.gphotos.ACTION_RESCAN -p app.morphe.android.apps.photos --es add_root "/storage/usb0/DVR" --ez full_scan true
   ```
   Or persist custom paths in `/sdcard/DCIM/.morphe_scanner_roots.txt` (one absolute directory path per line).
3. Check scanner logs in Logcat:
   ```bash
   adb logcat -d -s MorpheMediaScanner:*
   ```

---

## 3. Files Are Ignored During Scan (`skippedInvalid`)

### Cause
To prevent crashes or corrupt thumbnails in Google Photos, the scanner rejects:
- Files smaller than `32` bytes (0-byte or stub files).
- Temporary or in-progress downloads ending with `.tmp`, `.part`, `.crdownload`, `.temp`, or starting with `.` / `.pending-`.
- Non-DCIM folders containing a `.nomedia` file.
- Files whose binary container header does not match a valid image or video signature and cannot be decoded by Android's `BitmapFactory` or `MediaMetadataRetriever`.

### Resolution
- If a non-DCIM folder has a `.nomedia` file that you want indexed, remove the `.nomedia` file and broadcast `app.morphe.gphotos.ACTION_RESCAN`. *(Note: inside `/DCIM/`, stray `.nomedia` files are automatically bypassed so camera and dashcam media remain visible.)*

---

## 4. Non-Camera DCIM Subfolders Are Still Grouped Under "Camera"

### Cause
Google Photos natively groups all `/DCIM/*` subfolders into the Camera roll unless the `Fix DCIM folder classification` patch (`DcimFolderClassificationPatch` from `rushiranpise/morphe-patches`) is also applied.

### Resolution
Ensure both `Independent media scanner` AND `Fix DCIM folder classification` + `Enable DCIM folders backup control` are selected when patching the APK.

---

## 5. App Fails to Sign In or Prompt for Backup Account

### Cause
A renamed Google Photos package (`app.morphe.android.apps.photos`) requires ReVanced / Morphe GmsCore (`app.revanced.android.gms`) to authenticate Google accounts.

### Resolution
Install MicroG / GmsCore (`app.revanced.android.gms`, e.g., `v7.2.1` or newer), sign in to your Google account inside MicroG Settings, and restart Google Photos.
