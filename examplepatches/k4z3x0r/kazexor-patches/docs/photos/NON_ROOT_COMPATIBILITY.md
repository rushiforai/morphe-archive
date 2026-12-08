# Google Photos X0R — Non-Root Compatibility Proof

1. **Zero Root & Zero Special Privileges:**
   - Verified on genuine unrooted Android 12 (`ASUS_AI2205_A`, `SDK=32`, `which su -> NO_SU`) and physical Xiaomi 12T Pro Android 15 (`SDK=35`, `arm64-v8a`, side-by-side alongside Google-signed stock `com.google.android.apps.photos` `8.2.1.1030128190`).
   - Enforced at unit-test time by `PhotosExtensionSyncTest`: zero references to `su`, `magisk`, `lsposed`, `xposed`, `Runtime.exec`, `ProcessBuilder`, `HiddenApiBypass`, `SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, or `MANAGE_EXTERNAL_STORAGE`.
2. **Side-by-Side Coexistence Without Root Mount:**
   - Enabling `Install beside stock Photos (Clone)` (`com.google.android.apps.photos.x0r`) renames the manifest package, every declared permission, every declared `<provider>` authority (including Locked Folder `mars` and MLKit/Chime providers), task affinities, and internal DEX literals so it installs cleanly alongside preinstalled system Google Photos without touching stock user data.
3. **Non-Root Google Sign-In:**
   - Enabling `GmsCore / MicroG-RE support` routes Play Services IPC to `app.revanced.android.gms` (MicroG-RE) and pairs with `Fix selected account persistence` so non-root users can sign into Google Photos without root or system-signature spoofing.
   - Without MicroG-RE, local gallery viewing, AMOLED Pure Black, Viewer Brightness Boost, OLED Night Dimmer, Lossless EXIF/GPS Scrubber, and DCIM controls all work 100% offline.
4. **Scoped Storage & Safe File Operations:**
   - Lossless JPEG EXIF scrubbing and JSON backup import/export run strictly through Android's Storage Access Framework (`ACTION_OPEN_DOCUMENT` / `ACTION_CREATE_DOCUMENT`).
   - Cache cleaning operates strictly inside `context.getCacheDir()` / `context.getExternalCacheDir()` with `LinkOption.NOFOLLOW_LINKS` symlink guards.
