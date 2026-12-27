# TubeStream — Stremio inside YouTube (Morphe Patch)

Developer notes for the patch. Install steps are in the [main README](../README.md). The released patch bundle is about 0.7 MB.

## Configuration
- **Entry Placement:** Top-Left Logo Tap (Recommended — zero visual change; keeps YouTube, Premium, or any custom Morphe logo intact)
- **Player Mode:** Media3 ExoPlayer (Recommended — MKV, HLS, proxyHeaders, multi-audio, .srt/.vtt + external player handoff)
- **Overlay Buttons:** Reuses YouTube CC, Settings gear, Back, Next, Fullscreen & ripples
- **JSON Parser:** Android built-in org.json (0 KB)
- **Target YouTube Version:** `21.35.448`
- **Manifest Encryption:** `Enabled (Android Keystore AES-256-GCM)`
- **Cleartext HTTP:** `Accepted (http:// addon and stream addresses are allowed; use https:// where possible)`

## Update-Safe Tips
1. Always patch with the **same signing keystore** in Morphe Manager so your addons, collections, and watch progress persist across updates.
2. Periodically tap **Settings → Export backup (JSON)** to save an extra copy via Android's file picker.
3. Uses a single unobfuscated `MainActivity` lifecycle hook (walking YouTube superclasses if inherited) plus a pure programmatic Media3 `SurfaceView` player and `Throwable` guards — zero fragile string fingerprints or XML layout lookups.

## Build & Add to Morphe Manager
1. Push this repository to GitHub at `https://github.com/Rashedul0103/nuvio-in-youtube`.
2. Open the **Actions** tab and wait for **Build and Publish Morphe Patch Bundle** to publish a `.mpp` release.
3. On an Android 10+ phone, open **Morphe Manager → Settings → Patch Sources → Add Source** and enter:
   `Rashedul0103/nuvio-in-youtube`
4. Keep official `MorpheApp/morphe-patches` enabled alongside it.
5. Select YouTube `21.35.448` (full APK, not split APKM/XAPK), keep your official patches checked, enable **Stremio inside YouTube**, and tap **Patch**.
